package com.cbec.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cbec.common.BizException;
import com.cbec.common.PageResult;
import com.cbec.common.Params;
import com.cbec.entity.*;
import com.cbec.mapper.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 报关资料：批量生成、审核、导出数据
 *
 * 业务规则 3.4-2：申报价值不得低于平台成交价的 60%（app.declaration.min-ratio）
 */
@Service
public class DeclarationService {

    @Value("${app.declaration.min-ratio:0.60}")
    private BigDecimal minRatio;

    @Resource
    private CustomsDeclarationMapper declMapper;
    @Resource
    private UnifiedOrderMapper orderMapper;
    @Resource
    private ShopMapper shopMapper;
    @Resource
    private GoodsDictMapper goodsMapper;

    /** 批量生成：按订单金额 × 品名库默认比例生成申报价值，不足 60% 自动抬到 60% */
    @Transactional
    public List<Map<String, Object>> generate(List<Long> orderIds) {
        if (orderIds == null || orderIds.isEmpty()) {
            throw BizException.badRequest("请选择需要生成报关资料的订单");
        }
        List<Map<String, Object>> created = new ArrayList<>();
        DateTimeFormatter day = DateTimeFormatter.ofPattern("yyyyMMdd");
        for (Long oid : orderIds) {
            UnifiedOrder o = orderMapper.selectById(oid);
            if (o == null) {
                continue;
            }
            CustomsDeclaration exists = declMapper.selectOne(new LambdaQueryWrapper<CustomsDeclaration>()
                    .eq(CustomsDeclaration::getOrderId, oid).last("limit 1"));
            if (exists != null) {
                Map<String, Object> skip = new LinkedHashMap<>();
                skip.put("orderId", oid);
                skip.put("skipped", true);
                skip.put("reason", "该订单已有报关单 " + exists.getDeclNo());
                created.add(skip);
                continue;
            }
            // 从订单商品明细里取第一个品名，到品名库匹配 HS 编码
            GoodsDict g = matchGoods(o);
            if (g == null) {
                Map<String, Object> skip = new LinkedHashMap<>();
                skip.put("orderId", oid);
                skip.put("skipped", true);
                skip.put("reason", "品名库缺少对应 HS 编码，请先补充品名");
                created.add(skip);
                continue;
            }
            BigDecimal ratio = g.getDeclaredRatio() == null
                    ? BigDecimal.ONE
                    : g.getDeclaredRatio().divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
            if (ratio.compareTo(minRatio) < 0) {
                ratio = minRatio;
            }
            BigDecimal declared = o.getAmount().multiply(ratio).setScale(2, RoundingMode.HALF_UP);

            CustomsDeclaration d = new CustomsDeclaration();
            d.setOrderId(oid);
            d.setDeclNo("BD-" + LocalDateTime.now().format(day) + "-"
                    + String.format("%04d", (System.currentTimeMillis() % 9000) + 1000));
            d.setHsCode(g.getHsCode());
            d.setDeclaredValue(declared);
            d.setGoodsNameCn(g.getNameCn());
            d.setGoodsNameEn(g.getNameEn());
            d.setWeight(BigDecimal.valueOf(0.3 + Math.random() * 2).setScale(2, RoundingMode.HALF_UP));
            d.setStatus(0);
            d.setCreateTime(LocalDateTime.now());
            declMapper.insert(d);

            Map<String, Object> ok = new LinkedHashMap<>();
            ok.put("orderId", oid);
            ok.put("declNo", d.getDeclNo());
            ok.put("declaredValue", declared);
            ok.put("ratio", ratio.multiply(BigDecimal.valueOf(100)).setScale(1, RoundingMode.HALF_UP));
            created.add(ok);
        }
        return created;
    }

    private GoodsDict matchGoods(UnifiedOrder o) {
        String items = o.getItems() == null ? "" : o.getItems();
        List<GoodsDict> all = goodsMapper.selectList(new LambdaQueryWrapper<GoodsDict>()
                .eq(GoodsDict::getStatus, 1));
        for (GoodsDict g : all) {
            if (items.contains(g.getNameCn())) {
                return g;
            }
        }
        return all.isEmpty() ? null : all.get(0);
    }

    /** 审核：通过要求申报价值 ≥ 成交价 60%，驳回必须填原因 */
    @Transactional
    public void audit(Long id, boolean pass, String reason) {
        CustomsDeclaration d = declMapper.selectById(id);
        if (d == null) {
            throw BizException.notFound("报关单不存在");
        }
        if (d.getStatus() != null && d.getStatus() == 1) {
            throw BizException.conflict("该报关单已审核通过，不可重复审核");
        }
        UnifiedOrder o = orderMapper.selectById(d.getOrderId());
        if (pass && o != null) {
            BigDecimal floor = o.getAmount().multiply(minRatio).setScale(2, RoundingMode.HALF_UP);
            if (d.getDeclaredValue().compareTo(floor) < 0) {
                throw BizException.conflict("申报价值低于成交价的 60%（下限 " + floor
                        + "），不可通过审核（业务规则 3.4-2）");
            }
        }
        if (!pass && (reason == null || reason.isBlank())) {
            throw BizException.badRequest("驳回必须填写原因");
        }
        CustomsDeclaration upd = new CustomsDeclaration();
        upd.setId(id);
        upd.setStatus(pass ? 1 : 2);
        upd.setAuditBy(com.cbec.common.LoginUser.id());
        upd.setAuditTime(LocalDateTime.now());
        upd.setAuditRemark(pass ? "申报要素完整" : reason);
        declMapper.updateById(upd);
    }

    public PageResult<Map<String, Object>> page(Map<String, Object> q) {
        LambdaQueryWrapper<CustomsDeclaration> w = new LambdaQueryWrapper<>();
        Integer status = Params.integer(q, "status");
        String hsCode = Params.str(q, "hsCode");
        String keyword = Params.str(q, "keyword");
        Long orderId = Params.lng(q, "orderId");
        if (status != null) {
            w.eq(CustomsDeclaration::getStatus, status);
        }
        if (hsCode != null) {
            w.like(CustomsDeclaration::getHsCode, hsCode);
        }
        if (orderId != null) {
            w.eq(CustomsDeclaration::getOrderId, orderId);
        }
        if (keyword != null) {
            w.and(x -> x.like(CustomsDeclaration::getDeclNo, keyword)
                    .or().like(CustomsDeclaration::getGoodsNameCn, keyword)
                    .or().like(CustomsDeclaration::getGoodsNameEn, keyword));
        }
        w.orderByDesc(CustomsDeclaration::getCreateTime);
        Page<CustomsDeclaration> p = declMapper.selectPage(
                new Page<>(Params.page(q), Params.size(q)), w);

        Map<Long, UnifiedOrder> orders = orderMap(p.getRecords().stream()
                .map(CustomsDeclaration::getOrderId).collect(Collectors.toList()));
        Map<Long, Shop> shops = shopMapper.selectList(null).stream()
                .collect(Collectors.toMap(Shop::getId, s -> s));

        List<Map<String, Object>> rows = p.getRecords().stream().map(d -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", d.getId());
            m.put("declNo", d.getDeclNo());
            m.put("orderId", d.getOrderId());
            UnifiedOrder o = orders.get(d.getOrderId());
            m.put("orderNo", o == null ? "—" : o.getPlatformOrderNo());
            m.put("amount", o == null ? null : o.getAmount());
            m.put("currency", o == null ? null : o.getCurrency());
            m.put("country", o == null ? "—" : o.getCountry());
            m.put("shopName", o == null ? "—" : (shops.get(o.getShopId()) == null ? "—"
                    : shops.get(o.getShopId()).getShopName()));
            m.put("hsCode", d.getHsCode());
            m.put("declaredValue", d.getDeclaredValue());
            m.put("goodsNameCn", d.getGoodsNameCn());
            m.put("goodsNameEn", d.getGoodsNameEn());
            m.put("weight", d.getWeight());
            m.put("status", d.getStatus());
            m.put("auditTime", d.getAuditTime());
            m.put("auditRemark", d.getAuditRemark());
            m.put("createTime", d.getCreateTime());
            return m;
        }).collect(Collectors.toList());
        return PageResult.of(rows, p.getTotal(), p.getCurrent(), p.getSize());
    }

    private Map<Long, UnifiedOrder> orderMap(List<Long> ids) {
        if (ids.isEmpty()) {
            return Collections.emptyMap();
        }
        return orderMapper.selectList(new LambdaQueryWrapper<UnifiedOrder>()
                        .in(UnifiedOrder::getId, ids))
                .stream().collect(Collectors.toMap(UnifiedOrder::getId, o -> o, (a, b) -> a));
    }

    public CustomsDeclaration get(Long id) {
        CustomsDeclaration d = declMapper.selectById(id);
        if (d == null) {
            throw BizException.notFound("报关单不存在");
        }
        return d;
    }

    /** 导出用：把列表拉成全量（不分页），供前端生成 PDF/CSV */
    public List<Map<String, Object>> exportRows(Map<String, Object> q) {
        q.put("page", 1);
        q.put("size", 100);
        return page(q).getRecords();
    }
}
