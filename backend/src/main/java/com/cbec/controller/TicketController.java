package com.cbec.controller;

import com.cbec.common.*;
import com.cbec.service.TicketService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

/**
 * 客服工单：列表、创建、处理/关闭
 */
@RestController
@RequestMapping("/api/ticket")
public class TicketController {

    @Resource
    private TicketService ticketService;

    @GetMapping("/list")
    public Result<PageResult<Map<String, Object>>> list(@RequestParam Map<String, Object> q) {
        return Result.ok(ticketService.page(q));
    }

    @PostMapping
    @OpLog(module = "工单", action = "创建工单")
    public Result<Map<String, Object>> create(@RequestBody Map<String, Object> body) {
        Guard.require("SERVICE", "ADMIN", "OPERATOR");
        Long orderId = body.get("orderId") == null ? null : Long.valueOf(String.valueOf(body.get("orderId")));
        Integer type = body.get("type") == null ? null : Integer.valueOf(String.valueOf(body.get("type")));
        return Result.ok(ticketService.create(orderId, type,
                body.get("content") == null ? null : String.valueOf(body.get("content"))));
    }

    @PutMapping("/{id}/handle")
    @OpLog(module = "工单", action = "处理工单")
    public Result<Void> handle(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Guard.require("SERVICE", "ADMIN");
        Integer status = body.get("status") == null ? null : Integer.valueOf(String.valueOf(body.get("status")));
        ticketService.handle(id, body.get("result") == null ? null : String.valueOf(body.get("result")), status);
        return Result.ok();
    }
}
