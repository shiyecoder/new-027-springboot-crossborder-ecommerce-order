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
 * 物流：回传运单、轨迹同步、轨迹查询
 */
@Service
public class LogisticsService {

    @Resource
    private LogisticsMapper logisticsMapper;
    @Resource
    private LogisticsTrackMapper trackMapper;
    @Resource
    private UnifiedOrderMapper orderMapper;

    public PageResult<Map<String, Object>> page(Map<String, Object> q) {
        LambdaQueryWrapper<Logistics> w = new LambdaQueryWrapper<>();
        String carrier = Params.str(q, "carrier");
        String keyword = Params.str(q, "keyword");
        if (carrier != null) {
            w.eq(Logistics::getCarrier, carrier);
        }
        if (keyword != null) {
            w.like(Logistics::getTrackingNo, keyword);
        }
        w.orderByDesc(Logistics::getShipTime);
        Page<Logistics> p = logisticsMapper.selectPage(new Page<>(Params.page(q), Params.size(q)), w);

        Map<Long, UnifiedOrder> orders = p.getRecords().isEmpty() ? Collections.emptyMap()
                : orderMapper.selectList(new LambdaQueryWrapper<UnifiedOrder>()
                        .in(UnifiedOrder::getId, p.getRecords().stream()
                                .map(Logistics::getOrderId).collect(Collectors.toList())))
                .stream().collect(Collectors.toMap(UnifiedOrder::getId, o -> o, (a, b) -> a));

        List<Map<String, Object>> rows = p.getRecords().stream().map(l -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", l.getId());
            m.put("trackingNo", l.getTrackingNo());
            m.put("carrier", l.getCarrier());
            m.put("orderId", l.getOrderId());
            UnifiedOrder o = orders.get(l.getOrderId());
            m.put("orderNo", o == null ? "—" : o.getPlatformOrderNo());
            m.put("country", o == null ? "—" : o.getCountry());
            m.put("shipTime", l.getShipTime());
            m.put("lastStatus", l.getLastStatus());
            m.put("lastUpdate", l.getLastUpdate());
            return m;
        }).collect(Collectors.toList());
        return PageResult.of(rows, p.getTotal(), p.getCurrent(), p.getSize());
    }

    /** 回传物流：一个运单只能绑一个订单（规则 3.4-3） */
    @Transactional
    public Long create(Long orderId, String carrier, String trackingNo) {
        if (orderId == null || carrier == null || carrier.isBlank()
                || trackingNo == null || trackingNo.isBlank()) {
            throw BizException.badRequest("订单、承运商、运单号均为必填");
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

        LogisticsTrack t = new LogisticsTrack();
        t.setLogisticsId(l.getId());
        t.setTrackTime(LocalDateTime.now());
        t.setLocation("深圳");
        t.setDescription("已交承运商，等待航班");
        trackMapper.insert(t);

        UnifiedOrder upd = new UnifiedOrder();
        upd.setId(orderId);
        upd.setStatus(1);
        orderMapper.updateById(upd);
        return l.getId();
    }

    public List<LogisticsTrack> tracks(Long logisticsId) {
        return trackMapper.selectList(new LambdaQueryWrapper<LogisticsTrack>()
                .eq(LogisticsTrack::getLogisticsId, logisticsId)
                .orderByDesc(LogisticsTrack::getTrackTime));
    }

    public List<String> carriers() {
        return Arrays.asList("顺丰国际", "云途物流", "DHL Express", "燕文物流", "4PX 递四方");
    }
}
