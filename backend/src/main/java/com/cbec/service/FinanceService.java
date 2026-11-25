package com.cbec.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cbec.common.BizException;
import com.cbec.common.PageResult;
import com.cbec.common.Params;
import com.cbec.entity.*;
import com.cbec.mapper.*;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 财务：汇率、毛利、对账
 * 毛利 = 收入（按结算日汇率折算人民币）− 采购成本 − 头程运费
 */
@Service
public class FinanceService {

    @Resource
    private ExchangeRateMapper rateMapper;
    @Resource
    private ProfitRecordMapper profitMapper;
    @Resource
    private SettlementMapper settleMapper;
    @Resource
    private ShopMapper shopMapper;
    @Resource
    private UnifiedOrderMapper orderMapper;

    /* ---------------- 汇率 ---------------- */
    public PageResult<ExchangeRate> rates(Map<String, Object> q) {
        LambdaQueryWrapper<ExchangeRate> w = new LambdaQueryWrapper<>();
        String currency = Params.str(q, "currency");
        if (currency != null) {
            w.eq(ExchangeRate::getCurrency, currency);
        }
        w.orderByDesc(ExchangeRate::getEffectiveDate).orderByAsc(ExchangeRate::getCurrency);
        return PageResult.of(rateMapper.selectPage(new Page<>(Params.page(q), Params.size(q)), w));
    }

    /** 录入汇率：同币种同日只允许一条，旧的自动置为失效 */
    public void saveRate(ExchangeRate r) {
        if (r.getCurrency() == null || r.getRate() == null) {
            throw BizException.badRequest("币种与汇率必填");
        }
        if (r.getRate().compareTo(BigDecimal.ZERO) <= 0) {
            throw BizException.badRequest("汇率必须大于 0");
        }
        LocalDate day = r.getEffectiveDate() == null ? LocalDate.now() : r.getEffectiveDate();
        List<ExchangeRate> old = rateMapper.selectList(new LambdaQueryWrapper<ExchangeRate>()
                .eq(ExchangeRate::getCurrency, r.getCurrency()));
        for (ExchangeRate e : old) {
            ExchangeRate upd = new ExchangeRate();
            upd.setId(e.getId());
            upd.setStatus(0);
            rateMapper.updateById(upd);
        }
        r.setEffectiveDate(day);
        r.setStatus(1);
        r.setCreateTime(LocalDateTime.now());
        rateMapper.insert(r);
    }

    /** 取某币种最新生效汇率 */
    public BigDecimal rateOf(String currency) {
        List<ExchangeRate> list = rateMapper.selectList(new LambdaQueryWrapper<ExchangeRate>()
                .eq(ExchangeRate::getCurrency, currency)
                .orderByDesc(ExchangeRate::getEffectiveDate).last("limit 1"));
        if (list.isEmpty()) {
            return BigDecimal.valueOf(7.0);
        }
        return list.get(0).getRate();
    }

    /* ---------------- 毛利 ---------------- */
    public Map<String, Object> profit(Map<String, Object> q) {
        LambdaQueryWrapper<ProfitRecord> w = new LambdaQueryWrapper<>();
        String month = Params.str(q, "month");
        Long shopId = Params.lng(q, "shopId");
        if (month != null) {
            w.eq(ProfitRecord::getSettleMonth, month);
        }
        if (shopId != null) {
            w.eq(ProfitRecord::getShopId, shopId);
        }
        List<ProfitRecord> rows = profitMapper.selectList(w);
        Map<Long, Shop> shops = shopMapper.selectList(null).stream()
                .collect(Collectors.toMap(Shop::getId, s -> s));

        BigDecimal revenue = BigDecimal.ZERO;
        BigDecimal cost = BigDecimal.ZERO;
        BigDecimal freight = BigDecimal.ZERO;
        BigDecimal profit = BigDecimal.ZERO;
        Map<Long, Map<String, Object>> byShop = new LinkedHashMap<>();
        for (ProfitRecord p : rows) {
            revenue = revenue.add(p.getRevenue());
            cost = cost.add(p.getCost());
            freight = freight.add(p.getFreight());
            profit = profit.add(p.getProfit());
            Map<String, Object> s = byShop.computeIfAbsent(p.getShopId(), k -> {
                Map<String, Object> m = new LinkedHashMap<>();
                Shop shop = shops.get(k);
                m.put("shopId", k);
                m.put("shopName", shop == null ? "—" : shop.getShopName());
                m.put("orders", 0);
                m.put("revenue", BigDecimal.ZERO);
                m.put("freight", BigDecimal.ZERO);
                m.put("cost", BigDecimal.ZERO);
                m.put("profit", BigDecimal.ZERO);
                return m;
            });
            s.put("orders", (Integer) s.get("orders") + 1);
            s.put("revenue", ((BigDecimal) s.get("revenue")).add(p.getRevenue()));
            s.put("freight", ((BigDecimal) s.get("freight")).add(p.getFreight()));
            s.put("cost", ((BigDecimal) s.get("cost")).add(p.getCost()));
            s.put("profit", ((BigDecimal) s.get("profit")).add(p.getProfit()));
        }
        List<Map<String, Object>> shopRows = new ArrayList<>(byShop.values());
        for (Map<String, Object> s : shopRows) {
            BigDecimal rv = (BigDecimal) s.get("revenue");
            s.put("profitRate", rv.compareTo(BigDecimal.ZERO) == 0 ? BigDecimal.ZERO
                    : ((BigDecimal) s.get("profit")).multiply(BigDecimal.valueOf(100))
                    .divide(rv, 2, RoundingMode.HALF_UP));
        }
        shopRows.sort((a, b) -> ((BigDecimal) b.get("revenue")).compareTo((BigDecimal) a.get("revenue")));

        Map<String, Object> m = new LinkedHashMap<>();
        m.put("revenue", revenue.setScale(2, RoundingMode.HALF_UP));
        m.put("cost", cost.setScale(2, RoundingMode.HALF_UP));
        m.put("freight", freight.setScale(2, RoundingMode.HALF_UP));
        m.put("profit", profit.setScale(2, RoundingMode.HALF_UP));
        m.put("orders", rows.size());
        m.put("avgProfit", rows.isEmpty() ? BigDecimal.ZERO
                : profit.divide(BigDecimal.valueOf(rows.size()), 2, RoundingMode.HALF_UP));
        m.put("profitRate", revenue.compareTo(BigDecimal.ZERO) == 0 ? BigDecimal.ZERO
                : profit.multiply(BigDecimal.valueOf(100)).divide(revenue, 2, RoundingMode.HALF_UP));
        m.put("shops", shopRows);
        m.put("months", months());
        m.put("trend", trend());
        return m;
    }

    /** 近 6 个月毛利与毛利率 */
    public List<Map<String, Object>> trend() {
        List<Map<String, Object>> list = new ArrayList<>();
        LocalDate d = LocalDate.now().withDayOfMonth(1);
        for (int i = 5; i >= 0; i--) {
            String month = d.minusMonths(i).toString().substring(0, 7);
            List<ProfitRecord> rows = profitMapper.selectList(new LambdaQueryWrapper<ProfitRecord>()
                    .eq(ProfitRecord::getSettleMonth, month));
            BigDecimal revenue = BigDecimal.ZERO;
            BigDecimal profit = BigDecimal.ZERO;
            for (ProfitRecord p : rows) {
                revenue = revenue.add(p.getRevenue());
                profit = profit.add(p.getProfit());
            }
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("month", month);
            m.put("revenue", revenue.setScale(2, RoundingMode.HALF_UP));
            m.put("profit", profit.setScale(2, RoundingMode.HALF_UP));
            m.put("profitRate", revenue.compareTo(BigDecimal.ZERO) == 0 ? BigDecimal.ZERO
                    : profit.multiply(BigDecimal.valueOf(100)).divide(revenue, 2, RoundingMode.HALF_UP));
            list.add(m);
        }
        return list;
    }

    public List<String> months() {
        List<String> list = new ArrayList<>();
        LocalDate d = LocalDate.now().withDayOfMonth(1);
        for (int i = 5; i >= 0; i--) {
            list.add(d.minusMonths(i).toString().substring(0, 7));
        }
        return list;
    }

    /* ---------------- 对账 ---------------- */
    public PageResult<Map<String, Object>> settlements(Map<String, Object> q) {
        LambdaQueryWrapper<Settlement> w = new LambdaQueryWrapper<>();
        Long shopId = Params.lng(q, "shopId");
        String period = Params.str(q, "period");
        Integer status = Params.integer(q, "status");
        if (shopId != null) {
            w.eq(Settlement::getShopId, shopId);
        }
        if (period != null) {
            w.eq(Settlement::getPeriod, period);
        }
        if (status != null) {
            w.eq(Settlement::getStatus, status);
        }
        w.orderByDesc(Settlement::getPeriod).orderByAsc(Settlement::getShopId);
        Page<Settlement> p = settleMapper.selectPage(new Page<>(Params.page(q), Params.size(q)), w);
        Map<Long, Shop> shops = shopMapper.selectList(null).stream()
                .collect(Collectors.toMap(Shop::getId, s -> s));
        List<Map<String, Object>> rows = p.getRecords().stream().map(s -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", s.getId());
            m.put("settleNo", s.getSettleNo());
            m.put("shopId", s.getShopId());
            Shop shop = shops.get(s.getShopId());
            m.put("shopName", shop == null ? "—" : shop.getShopName());
            m.put("period", s.getPeriod());
            m.put("currency", s.getCurrency());
            m.put("platformAmount", s.getPlatformAmount());
            m.put("systemAmount", s.getSystemAmount());
            m.put("diffAmount", s.getDiffAmount());
            m.put("status", s.getStatus());
            m.put("createTime", s.getCreateTime());
            return m;
        }).collect(Collectors.toList());
        return PageResult.of(rows, p.getTotal(), p.getCurrent(), p.getSize());
    }

    public void check(Long id) {
        Settlement s = settleMapper.selectById(id);
        if (s == null) {
            throw BizException.notFound("结算单不存在");
        }
        Settlement upd = new Settlement();
        upd.setId(id);
        upd.setStatus(1);
        upd.setSystemAmount(s.getPlatformAmount());
        upd.setDiffAmount(BigDecimal.ZERO);
        settleMapper.updateById(upd);
    }
}
