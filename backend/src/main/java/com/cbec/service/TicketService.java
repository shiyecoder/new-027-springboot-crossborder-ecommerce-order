package com.cbec.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cbec.common.BizException;
import com.cbec.common.LoginUser;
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
 * 客服工单：创建、受理、关闭
 * 规则 3.4-4：退款工单关闭前订单不可标记完成（在 OrderService.complete 中校验）
 */
@Service
public class TicketService {

    @Resource
    private ServiceTicketMapper ticketMapper;
    @Resource
    private UnifiedOrderMapper orderMapper;
    @Resource
    private SysUserMapper userMapper;

    public PageResult<Map<String, Object>> page(Map<String, Object> q) {
        LambdaQueryWrapper<ServiceTicket> w = new LambdaQueryWrapper<>();
        Integer type = Params.integer(q, "type");
        Integer status = Params.integer(q, "status");
        Long orderId = Params.lng(q, "orderId");
        String keyword = Params.str(q, "keyword");
        if (type != null) {
            w.eq(ServiceTicket::getType, type);
        }
        if (status != null) {
            w.eq(ServiceTicket::getStatus, status);
        }
        if (orderId != null) {
            w.eq(ServiceTicket::getOrderId, orderId);
        }
        if (keyword != null) {
            w.and(x -> x.like(ServiceTicket::getTicketNo, keyword)
                    .or().like(ServiceTicket::getContent, keyword));
        }
        w.orderByAsc(ServiceTicket::getStatus).orderByDesc(ServiceTicket::getCreateTime);
        Page<ServiceTicket> p = ticketMapper.selectPage(new Page<>(Params.page(q), Params.size(q)), w);

        Map<Long, UnifiedOrder> orders = p.getRecords().isEmpty() ? Collections.emptyMap()
                : orderMapper.selectList(new LambdaQueryWrapper<UnifiedOrder>()
                        .in(UnifiedOrder::getId, p.getRecords().stream()
                                .filter(t -> t.getOrderId() != null)
                                .map(ServiceTicket::getOrderId).collect(Collectors.toList())))
                .stream().collect(Collectors.toMap(UnifiedOrder::getId, o -> o, (a, b) -> a));
        Map<Long, String> users = userMapper.selectList(null).stream()
                .collect(Collectors.toMap(SysUser::getId,
                        u -> u.getRealName() == null ? u.getUsername() : u.getRealName(), (a, b) -> a));

        List<Map<String, Object>> rows = p.getRecords().stream().map(t -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", t.getId());
            m.put("ticketNo", t.getTicketNo());
            m.put("orderId", t.getOrderId());
            UnifiedOrder o = t.getOrderId() == null ? null : orders.get(t.getOrderId());
            m.put("orderNo", o == null ? "—" : o.getPlatformOrderNo());
            m.put("buyerName", o == null ? "—" : o.getBuyerName());
            m.put("amount", o == null ? null : o.getAmount());
            m.put("currency", o == null ? null : o.getCurrency());
            m.put("type", t.getType());
            m.put("content", t.getContent());
            m.put("handlerName", t.getHandlerId() == null ? "—" : users.getOrDefault(t.getHandlerId(), "—"));
            m.put("result", t.getResult());
            m.put("status", t.getStatus());
            m.put("closeTime", t.getCloseTime());
            m.put("createTime", t.getCreateTime());
            return m;
        }).collect(Collectors.toList());
        return PageResult.of(rows, p.getTotal(), p.getCurrent(), p.getSize());
    }

    public Map<String, Object> create(Long orderId, Integer type, String content) {
        if (type == null || content == null || content.isBlank()) {
            throw BizException.badRequest("工单类型与问题描述必填");
        }
        if (orderId != null && orderMapper.selectById(orderId) == null) {
            throw BizException.notFound("关联订单不存在");
        }
        ServiceTicket t = new ServiceTicket();
        t.setOrderId(orderId);
        t.setTicketNo("GD-" + LocalDateTime.now().toString().substring(0, 10).replace("-", "")
                + "-" + String.format("%04d", (System.currentTimeMillis() % 9000) + 1000));
        t.setType(type);
        t.setContent(content);
        t.setStatus(0);
        t.setCreateTime(LocalDateTime.now());
        ticketMapper.insert(t);
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", t.getId());
        m.put("ticketNo", t.getTicketNo());
        return m;
    }

    @Transactional
    public void handle(Long id, String result, Integer status) {
        ServiceTicket t = ticketMapper.selectById(id);
        if (t == null) {
            throw BizException.notFound("工单不存在");
        }
        if (t.getStatus() != null && t.getStatus() == 2) {
            throw BizException.conflict("工单已关闭，不可再处理");
        }
        ServiceTicket upd = new ServiceTicket();
        upd.setId(id);
        upd.setHandlerId(LoginUser.id());
        upd.setResult(result);
        upd.setStatus(status == null ? 1 : status);
        if (upd.getStatus() == 2) {
            upd.setCloseTime(LocalDateTime.now());
        }
        ticketMapper.updateById(upd);

        // 退款工单关闭时把订单状态回写为已退款
        if (upd.getStatus() == 2 && t.getType() != null && t.getType() == 2 && t.getOrderId() != null) {
            UnifiedOrder o = new UnifiedOrder();
            o.setId(t.getOrderId());
            o.setStatus(4);
            orderMapper.updateById(o);
        }
    }
}
