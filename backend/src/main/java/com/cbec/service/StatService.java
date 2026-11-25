package com.cbec.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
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
 * 统计看板：管理员 / 运营 / 客服 / 报关员 / 财务 五套口径
 * 数据量不大（几百行），聚合在 Service 内完成；数据量增大后可改 XML 复杂 SQL
 */
@Service
public class StatService {

    @Resource
    private UnifiedOrderMapper orderMapper;
    @Resource
    private CustomsDeclarationMapper declMapper;
    @Resource
    private ServiceTicketMapper ticketMapper;
    @Resource
    private ShopMapper shopMapper;
    @Resource
    private ProfitRecordMapper profitMapper;
    @Resource
    private SettlementMapper settleMapper;
    @Resource
    private ExchangeRateMapper rateMapper;

    private long countOrder(Integer status) {
        LambdaQueryWrapper<UnifiedOrder> w = new LambdaQueryWrapper<>();
        if (status != null) {
            w.eq(UnifiedOrder::getStatus, status);
        }
        Long c = orderMapper.selectCount(w);
        return c == null ? 0 : c;
    }

    public Map<String, Object> dashboard() {
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime monthStart = LocalDate.now().withDayOfMonth(1).atStartOfDay();

        Map<String, Object> m = new LinkedHashMap<>();
        m.put("todayOrders", orderMapper.selectCount(new LambdaQueryWrapper<UnifiedOrder>()
                .ge(UnifiedOrder::getCreateTime, todayStart)));
        m.put("pendingOrders", countOrder(0));
        m.put("pendingDeclarations", declMapper.selectCount(new LambdaQueryWrapper<CustomsDeclaration>()
                .eq(CustomsDeclaration::getStatus, 0)));
        m.put("refundTickets", ticketMapper.selectCount(new LambdaQueryWrapper<ServiceTicket>()
                .eq(ServiceTicket::getType, 2).ne(ServiceTicket::getStatus, 2)));
        m.put("shopCount", shopMapper.selectCount(null));

        // 本月 GMV（折算人民币）
        Map<String, BigDecimal> rates = rateMapper.selectList(null).stream()
                .collect(Collectors.toMap(ExchangeRate::getCurrency, ExchangeRate::getRate, (a, b) -> a));
        List<UnifiedOrder> monthOrders = orderMapper.selectList(new LambdaQueryWrapper<UnifiedOrder>()
                .ge(UnifiedOrder::getCreateTime, monthStart));
        BigDecimal gmv = BigDecimal.ZERO;
        for (UnifiedOrder o : monthOrders) {
            BigDecimal r = rates.getOrDefault(o.getCurrency(), BigDecimal.valueOf(7));
            gmv = gmv.add(o.getAmount().multiply(r));
        }
        m.put("monthGmv", gmv.setScale(2, RoundingMode.HALF_UP));

        List<ProfitRecord> monthProfit = profitMapper.selectList(new LambdaQueryWrapper<ProfitRecord>()
                .eq(ProfitRecord::getSettleMonth, LocalDate.now().toString().substring(0, 7)));
        BigDecimal profit = BigDecimal.ZERO;
        BigDecimal revenue = BigDecimal.ZERO;
        for (ProfitRecord p : monthProfit) {
            profit = profit.add(p.getProfit());
            revenue = revenue.add(p.getRevenue());
        }
        m.put("monthProfit", profit.setScale(2, RoundingMode.HALF_UP));
        m.put("avgProfit", monthProfit.isEmpty() ? BigDecimal.ZERO
                : profit.divide(BigDecimal.valueOf(monthProfit.size()), 2, RoundingMode.HALF_UP));
        m.put("profitRate", revenue.compareTo(BigDecimal.ZERO) == 0 ? BigDecimal.ZERO
                : profit.multiply(BigDecimal.valueOf(100)).divide(revenue, 2, RoundingMode.HALF_UP));

        // 近 14 天单量
        List<Map<String, Object>> days = new ArrayList<>();
        for (int i = 13; i >= 0; i--) {
            LocalDate d = LocalDate.now().minusDays(i);
            Long c = orderMapper.selectCount(new LambdaQueryWrapper<UnifiedOrder>()
                    .ge(UnifiedOrder::getCreateTime, d.atStartOfDay())
                    .lt(UnifiedOrder::getCreateTime, d.plusDays(1).atStartOfDay()));
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("date", d.toString().substring(5));
            row.put("count", c == null ? 0 : c);
            days.add(row);
        }
        m.put("daySeries", days);

        // 店铺订单构成
        Map<Long, String> shops = shopMapper.selectList(null).stream()
                .collect(Collectors.toMap(Shop::getId, Shop::getShopName));
        Map<Long, Integer> byShop = new LinkedHashMap<>();
        for (UnifiedOrder o : monthOrders) {
            byShop.merge(o.getShopId(), 1, Integer::sum);
        }
        List<Map<String, Object>> shopPie = new ArrayList<>();
        for (Map.Entry<Long, Integer> e : byShop.entrySet()) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("name", shops.getOrDefault(e.getKey(), "—"));
            row.put("value", e.getValue());
            shopPie.add(row);
        }
        shopPie.sort((a, b) -> ((Integer) b.get("value")).compareTo((Integer) a.get("value")));
        m.put("shopPie", shopPie);

        // 目的国分布
        Map<String, Integer> byCountry = new LinkedHashMap<>();
        for (UnifiedOrder o : monthOrders) {
            byCountry.merge(o.getCountry(), 1, Integer::sum);
        }
        List<Map<String, Object>> countryList = new ArrayList<>();
        byCountry.forEach((k, v) -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("name", k);
            row.put("value", v);
            countryList.add(row);
        });
        countryList.sort((a, b) -> ((Integer) b.get("value")).compareTo((Integer) a.get("value")));
        m.put("countryDist", countryList);

        // 报关审核状态
        List<Map<String, Object>> declStatus = new ArrayList<>();
        String[] names = {"待审", "已通过", "已驳回"};
        for (int i = 0; i < 3; i++) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("name", names[i]);
            row.put("value", declMapper.selectCount(new LambdaQueryWrapper<CustomsDeclaration>()
                    .eq(CustomsDeclaration::getStatus, i)));
            declStatus.add(row);
        }
        m.put("declStatus", declStatus);

        // 订单状态分布
        List<Map<String, Object>> orderStatus = new ArrayList<>();
        String[] os = {"待处理", "已发货", "已签收", "退款中", "已退款"};
        for (int i = 0; i < 5; i++) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("name", os[i]);
            row.put("value", countOrder(i));
            orderStatus.add(row);
        }
        m.put("orderStatus", orderStatus);

        m.put("profitTrend", profitMapper.selectList(null).stream()
                .collect(Collectors.groupingBy(ProfitRecord::getSettleMonth,
                        TreeMap::new, Collectors.reducing(BigDecimal.ZERO, ProfitRecord::getProfit, BigDecimal::add)))
                .entrySet().stream().map(e -> {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("month", e.getKey());
                    row.put("profit", e.getValue());
                    return row;
                }).collect(Collectors.toList()));
        return m;
    }

    public Map<String, Object> operator() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("pendingOrders", countOrder(0));
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        m.put("todayOrders", orderMapper.selectCount(new LambdaQueryWrapper<UnifiedOrder>()
                .ge(UnifiedOrder::getCreateTime, todayStart)));
        m.put("expiredShops", shopMapper.selectCount(new LambdaQueryWrapper<Shop>()
                .eq(Shop::getAuthStatus, 2)));
        m.put("noDeclOrders", orderMapper.selectList(new LambdaQueryWrapper<UnifiedOrder>()
                .eq(UnifiedOrder::getStatus, 0)).size());

        List<Map<String, Object>> byShop = new ArrayList<>();
        Map<Long, Shop> shops = shopMapper.selectList(null).stream()
                .collect(Collectors.toMap(Shop::getId, s -> s));
        for (Shop s : shops.values()) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("shopId", s.getId());
            row.put("name", s.getShopName());
            row.put("platform", s.getPlatform());
            row.put("value", orderMapper.selectCount(new LambdaQueryWrapper<UnifiedOrder>()
                    .eq(UnifiedOrder::getShopId, s.getId())
                    .ge(UnifiedOrder::getCreateTime, todayStart)));
            byShop.add(row);
        }
        byShop.sort((a, b) -> ((Long) b.get("value")).compareTo((Long) a.get("value")));
        m.put("shopSeries", byShop);

        List<Map<String, Object>> statusList = new ArrayList<>();
        String[] os = {"待处理", "已发货", "已签收", "退款中", "已退款"};
        for (int i = 0; i < 5; i++) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("name", os[i]);
            row.put("value", countOrder(i));
            statusList.add(row);
        }
        m.put("orderStatus", statusList);
        m.put("expiredShopList", shopMapper.selectList(new LambdaQueryWrapper<Shop>()
                .eq(Shop::getAuthStatus, 2)));
        return m;
    }

    public Map<String, Object> service() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("pending", ticketMapper.selectCount(new LambdaQueryWrapper<ServiceTicket>()
                .eq(ServiceTicket::getStatus, 0)));
        m.put("handling", ticketMapper.selectCount(new LambdaQueryWrapper<ServiceTicket>()
                .eq(ServiceTicket::getStatus, 1)));
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        m.put("closedToday", ticketMapper.selectCount(new LambdaQueryWrapper<ServiceTicket>()
                .eq(ServiceTicket::getStatus, 2).ge(ServiceTicket::getCloseTime, todayStart)));
        m.put("refundPending", ticketMapper.selectCount(new LambdaQueryWrapper<ServiceTicket>()
                .eq(ServiceTicket::getType, 2).ne(ServiceTicket::getStatus, 2)));

        List<Map<String, Object>> byType = new ArrayList<>();
        String[] ts = {"咨询", "退款", "纠纷", "物流异常"};
        for (int i = 1; i <= 4; i++) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("name", ts[i - 1]);
            row.put("value", ticketMapper.selectCount(new LambdaQueryWrapper<ServiceTicket>()
                    .eq(ServiceTicket::getType, i)));
            byType.add(row);
        }
        m.put("typeDist", byType);
        m.put("recent", ticketMapper.selectList(new LambdaQueryWrapper<ServiceTicket>()
                .ne(ServiceTicket::getStatus, 2)
                .orderByDesc(ServiceTicket::getCreateTime).last("limit 6")));
        return m;
    }

    public Map<String, Object> declarant() {
        Map<String, Object> m = new LinkedHashMap<>();
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        m.put("pending", declMapper.selectCount(new LambdaQueryWrapper<CustomsDeclaration>()
                .eq(CustomsDeclaration::getStatus, 0)));
        m.put("passedToday", declMapper.selectCount(new LambdaQueryWrapper<CustomsDeclaration>()
                .eq(CustomsDeclaration::getStatus, 1).ge(CustomsDeclaration::getAuditTime, todayStart)));
        m.put("rejected", declMapper.selectCount(new LambdaQueryWrapper<CustomsDeclaration>()
                .eq(CustomsDeclaration::getStatus, 2)));

        List<CustomsDeclaration> monthDecls = declMapper.selectList(new LambdaQueryWrapper<CustomsDeclaration>()
                .ge(CustomsDeclaration::getCreateTime, LocalDate.now().withDayOfMonth(1).atStartOfDay()));
        BigDecimal total = BigDecimal.ZERO;
        for (CustomsDeclaration d : monthDecls) {
            total = total.add(d.getDeclaredValue());
        }
        m.put("monthDeclared", total.setScale(2, RoundingMode.HALF_UP));
        m.put("monthCount", monthDecls.size());

        List<Map<String, Object>> byCountry = new ArrayList<>();
        List<CustomsDeclaration> pending = declMapper.selectList(new LambdaQueryWrapper<CustomsDeclaration>()
                .eq(CustomsDeclaration::getStatus, 0));
        Map<Long, UnifiedOrder> orders = pending.isEmpty() ? Collections.emptyMap()
                : orderMapper.selectList(new LambdaQueryWrapper<UnifiedOrder>()
                        .in(UnifiedOrder::getId, pending.stream()
                                .map(CustomsDeclaration::getOrderId).collect(Collectors.toList())))
                .stream().collect(Collectors.toMap(UnifiedOrder::getId, o -> o, (a, b) -> a));
        Map<String, Integer> countryCount = new LinkedHashMap<>();
        for (CustomsDeclaration d : pending) {
            UnifiedOrder o = orders.get(d.getOrderId());
            countryCount.merge(o == null ? "其他" : o.getCountry(), 1, Integer::sum);
        }
        countryCount.forEach((k, v) -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("name", k);
            row.put("value", v);
            byCountry.add(row);
        });
        m.put("countryPending", byCountry);
        return m;
    }

    public Map<String, Object> finance() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("pendingSettlements", settleMapper.selectCount(new LambdaQueryWrapper<Settlement>()
                .eq(Settlement::getStatus, 0)));
        List<Settlement> diff = settleMapper.selectList(new LambdaQueryWrapper<Settlement>()
                .ne(Settlement::getStatus, 1));
        BigDecimal diffSum = BigDecimal.ZERO;
        for (Settlement s : diff) {
            diffSum = diffSum.add(s.getDiffAmount());
        }
        m.put("diffTotal", diffSum.setScale(2, RoundingMode.HALF_UP));
        Long expiredRates = rateMapper.selectCount(new LambdaQueryWrapper<ExchangeRate>()
                .eq(ExchangeRate::getStatus, 0));
        m.put("expiredRates", expiredRates);
        m.put("rateTotal", rateMapper.selectCount(null));
        m.put("diffList", diff);
        return m;
    }
}
