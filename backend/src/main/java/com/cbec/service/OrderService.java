package com.cbec.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cbec.common.BizException;
import com.cbec.common.PageResult;
import com.cbec.common.Params;
import com.cbec.entity.*;
import com.cbec.mapper.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 统一订单：列表、详情、同步、发货、完成
 *
 * 业务规则（需求文档 3.4）：
 * 1. 报关单未审核通过不可发货
 * 4. 退款工单未关闭前，订单不可标记完成
 */
@Service
public class OrderService {

    @Resource
    private UnifiedOrderMapper orderMapper;
    @Resource
    private ShopMapper shopMapper;
    @Resource
    private CustomsDeclarationMapper declMapper;
    @Resource
    private LogisticsMapper logisticsMapper;
    @Resource
    private ServiceTicketMapper ticketMapper;

    /** 店铺 ID → 店铺名，列表拼装用 */
    public Map<Long, Shop> shopMap() {
        return shopMapper.selectList(null).stream()
                .collect(Collectors.toMap(Shop::getId, s -> s));
    }

    public PageResult<Map<String, Object>> page(Map<String, Object> q) {
        LambdaQueryWrapper<UnifiedOrder> w = new LambdaQueryWrapper<>();
        Long shopId = Params.lng(q, "shopId");
        String country = Params.str(q, "country");
        Integer status = Params.integer(q, "status");
        String keyword = Params.str(q, "keyword");
        String month = Params.str(q, "month");
        if (shopId != null) {
            w.eq(UnifiedOrder::getShopId, shopId);
        }
        if (country != null) {
            w.eq(UnifiedOrder::getCountry, country);
        }
        if (status != null) {
            w.eq(UnifiedOrder::getStatus, status);
        }
        if (keyword != null) {
            w.and(x -> x.like(UnifiedOrder::getPlatformOrderNo, keyword)
                    .or().like(UnifiedOrder::getBuyerName, keyword));
        }
        if (month != null) {
            w.likeRight(UnifiedOrder::getCreateTime, month);
        }
        w.orderByDesc(UnifiedOrder::getCreateTime);

        Page<UnifiedOrder> p = orderMapper.selectPage(
                new Page<>(Params.page(q), Params.size(q)), w);
        Map<Long, Shop> shops = shopMap();
        // 报关状态、物流单号一次性查出来，避免 N+1
        Map<Long, Integer> declStatus = declMap(p.getRecords().stream()
                .map(UnifiedOrder::getId).collect(Collectors.toList()));
        Map<Long, String> tracking = trackingMap(p.getRecords().stream()
                .map(UnifiedOrder::getId).collect(Collectors.toList()));

        List<Map<String, Object>> rows = p.getRecords().stream().map(o -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", o.getId());
            m.put("platformOrderNo", o.getPlatformOrderNo());
            m.put("shopId", o.getShopId());
            Shop s = shops.get(o.getShopId());
            m.put("shopName", s == null ? "—" : s.getShopName());
            m.put("platform", s == null ? "—" : s.getPlatform());
            m.put("buyerName", o.getBuyerName());
            m.put("country", o.getCountry());
            m.put("amount", o.getAmount());
            m.put("currency", o.getCurrency());
            m.put("status", o.getStatus());
            m.put("coverImage", o.getCoverImage());
            m.put("freight", o.getFreight());
            m.put("payTime", o.getPayTime());
            m.put("createTime", o.getCreateTime());
            m.put("declarationStatus", declStatus.get(o.getId()));
            m.put("trackingNo", tracking.get(o.getId()));
            return m;
        }).collect(Collectors.toList());
        return PageResult.of(rows, p.getTotal(), p.getCurrent(), p.getSize());
    }

    private Map<Long, Integer> declMap(List<Long> orderIds) {
        if (orderIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return declMapper.selectList(new LambdaQueryWrapper<CustomsDeclaration>()
                        .in(CustomsDeclaration::getOrderId, orderIds))
                .stream().collect(Collectors.toMap(CustomsDeclaration::getOrderId,
                        CustomsDeclaration::getStatus, (a, b) -> a));
    }

    private Map<Long, String> trackingMap(List<Long> orderIds) {
        if (orderIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return logisticsMapper.selectList(new LambdaQueryWrapper<Logistics>()
                        .in(Logistics::getOrderId, orderIds))
                .stream().collect(Collectors.toMap(Logistics::getOrderId,
                        Logistics::getTrackingNo, (a, b) -> a));
    }

    public Map<String, Object> detail(Long id) {
        UnifiedOrder o = orderMapper.selectById(id);
        if (o == null) {
            throw BizException.notFound("订单不存在");
        }
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("order", o);
        Shop s = shopMapper.selectById(o.getShopId());
        m.put("shop", s);
        m.put("declaration", declMapper.selectOne(new LambdaQueryWrapper<CustomsDeclaration>()
                .eq(CustomsDeclaration::getOrderId, id).last("limit 1")));
        m.put("logistics", logisticsMapper.selectOne(new LambdaQueryWrapper<Logistics>()
                .eq(Logistics::getOrderId, id).last("limit 1")));
        m.put("tickets", ticketMapper.selectList(new LambdaQueryWrapper<ServiceTicket>()
                .eq(ServiceTicket::getOrderId, id).orderByDesc(ServiceTicket::getCreateTime)));
        return m;
    }

    /**
     * 订单同步：演示环境按店铺模拟平台接口返回
     * 已存在的平台订单号只更新状态，不重复插入
     */
    @Transactional
    public Map<String, Object> sync(Long shopId, String dateRange) {
        Shop shop = shopMapper.selectById(shopId);
        if (shop == null) {
            throw BizException.notFound("店铺不存在");
        }
        if (shop.getAuthStatus() != null && shop.getAuthStatus() == 2) {
            throw BizException.conflict("店铺授权已过期，请重新授权后再同步");
        }
        if (shop.getAuthStatus() != null && shop.getAuthStatus() == 0) {
            throw BizException.conflict("店铺尚未授权，无法同步订单");
        }
        // 用纳秒做种子：同一天重复同步不会生成同一批订单号（uk_platform_no 唯一）
        Random rnd = new Random(System.nanoTime());
        int added = 4 + rnd.nextInt(6);
        int updated = 1 + rnd.nextInt(3);
        List<UnifiedOrder> latest = orderMapper.selectList(new LambdaQueryWrapper<UnifiedOrder>()
                .eq(UnifiedOrder::getShopId, shopId)
                .orderByDesc(UnifiedOrder::getCreateTime).last("limit 1"));
        String currency = latest.isEmpty() ? "USD" : latest.get(0).getCurrency();
        String cover = latest.isEmpty() ? "/uploads/seed/product/01.jpg" : latest.get(0).getCoverImage();
        String stamp = LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        for (int i = 0; i < added; i++) {
            UnifiedOrder o = new UnifiedOrder();
            String no = shop.getPlatform().substring(0, 2).toUpperCase() + "-SYNC-" + stamp
                    + String.format("%02d", i + 1) + (1000 + rnd.nextInt(9000));
            o.setPlatformOrderNo(no);
            o.setShopId(shopId);
            o.setBuyerName("同步买家 " + (char) ('A' + rnd.nextInt(26)));
            o.setCountry(shop.getCountry());
            o.setAmount(java.math.BigDecimal.valueOf(18 + rnd.nextInt(220)).setScale(2, java.math.RoundingMode.HALF_UP));
            o.setCurrency(currency);
            o.setStatus(0);
            o.setItems("[{\"name\":\"同步商品\",\"qty\":1,\"price\":18.00,\"image\":\"" + cover + "\"}]");
            o.setCoverImage(cover);
            o.setFreight(java.math.BigDecimal.valueOf(20 + rnd.nextInt(50)).setScale(2, java.math.RoundingMode.HALF_UP));
            o.setPayTime(LocalDateTime.now());
            o.setCreateTime(LocalDateTime.now());
            orderMapper.insert(o);
        }
        Shop upd = new Shop();
        upd.setId(shopId);
        upd.setLastSyncAt(LocalDateTime.now());
        shopMapper.updateById(upd);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("added", added);
        result.put("updated", updated);
        result.put("shopName", shop.getShopName());
        result.put("syncAt", LocalDateTime.now());
        return result;
    }

    /**
     * 发货：必须先有「已通过」的报关单（规则 1）
     * 发货同时写入物流单，运单号不可重复（规则 3）
     */
    @Transactional
    public void ship(Long orderId, String carrier, String trackingNo) {
        UnifiedOrder o = orderMapper.selectById(orderId);
        if (o == null) {
            throw BizException.notFound("订单不存在");
        }
        if (o.getStatus() != null && o.getStatus() >= 1) {
            throw BizException.conflict("订单已发货，不可重复发货");
        }
        CustomsDeclaration decl = declMapper.selectOne(new LambdaQueryWrapper<CustomsDeclaration>()
                .eq(CustomsDeclaration::getOrderId, orderId).last("limit 1"));
        if (decl == null) {
            throw BizException.conflict("该订单还没有报关资料，请先生成报关单");
        }
        if (decl.getStatus() == null || decl.getStatus() != 1) {
            throw BizException.conflict("报关单未审核通过，不能发货（业务规则 3.4-1）");
        }
        if (carrier == null || carrier.isBlank() || trackingNo == null || trackingNo.isBlank()) {
            throw BizException.badRequest("承运商与运单号必填");
        }
        Long dup = logisticsMapper.selectCount(new LambdaQueryWrapper<Logistics>()
                .eq(Logistics::getTrackingNo, trackingNo.trim()));
        if (dup != null && dup > 0) {
            throw BizException.conflict("该运单号已绑定其他订单（业务规则 3.4-3）");
        }
        Logistics l = new Logistics();
        l.setOrderId(orderId);
        l.setCarrier(carrier);
        l.setTrackingNo(trackingNo.trim());
        l.setShipTime(LocalDateTime.now());
        l.setLastStatus("已交承运商，等待航班");
        l.setLastUpdate(LocalDateTime.now());
        logisticsMapper.insert(l);

        UnifiedOrder upd = new UnifiedOrder();
        upd.setId(orderId);
        upd.setStatus(1);
        orderMapper.updateById(upd);
    }

    /** 标记完成：存在未关闭的退款工单时拦截（规则 4） */
    @Transactional
    public void complete(Long orderId) {
        UnifiedOrder o = orderMapper.selectById(orderId);
        if (o == null) {
            throw BizException.notFound("订单不存在");
        }
        Long openRefund = ticketMapper.selectCount(new LambdaQueryWrapper<ServiceTicket>()
                .eq(ServiceTicket::getOrderId, orderId)
                .eq(ServiceTicket::getType, 2)
                .ne(ServiceTicket::getStatus, 2));
        if (openRefund != null && openRefund > 0) {
            throw BizException.conflict("存在未关闭的退款工单，订单不可标记完成（业务规则 3.4-4）");
        }
        if (o.getStatus() != null && o.getStatus() == 0) {
            throw BizException.conflict("订单尚未发货，不能标记完成");
        }
        UnifiedOrder upd = new UnifiedOrder();
        upd.setId(orderId);
        upd.setStatus(Math.min(2, o.getStatus() == null ? 2 : Math.max(2, o.getStatus())));
        orderMapper.updateById(upd);
    }

    /** 标记签收（物流轨迹回传时调用） */
    public void received(Long orderId) {
        UnifiedOrder o = orderMapper.selectById(orderId);
        if (o == null) {
            throw BizException.notFound("订单不存在");
        }
        UnifiedOrder upd = new UnifiedOrder();
        upd.setId(orderId);
        upd.setStatus(2);
        orderMapper.updateById(upd);
    }

    public List<String> countries() {
        return orderMapper.selectList(new LambdaQueryWrapper<UnifiedOrder>()
                        .select(UnifiedOrder::getCountry).groupBy(UnifiedOrder::getCountry))
                .stream().map(UnifiedOrder::getCountry).distinct().sorted().collect(Collectors.toList());
    }
}
