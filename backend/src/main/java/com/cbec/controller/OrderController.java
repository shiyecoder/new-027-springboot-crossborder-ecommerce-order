package com.cbec.controller;

import com.cbec.common.*;
import com.cbec.service.OrderService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 订单：列表、详情、同步、发货、完成
 */
@RestController
@RequestMapping("/api/order")
public class OrderController {

    @Resource
    private OrderService orderService;

    @GetMapping("/list")
    public Result<PageResult<Map<String, Object>>> list(@RequestParam Map<String, Object> q) {
        return Result.ok(orderService.page(q));
    }

    @GetMapping("/{id}")
    public Result<Map<String, Object>> detail(@PathVariable Long id) {
        return Result.ok(orderService.detail(id));
    }

    @GetMapping("/countries")
    public Result<List<String>> countries() {
        return Result.ok(orderService.countries());
    }

    @PostMapping("/sync")
    @OpLog(module = "订单", action = "同步订单")
    public Result<Map<String, Object>> sync(@RequestBody Map<String, Object> body) {
        Guard.require("OPERATOR", "ADMIN");
        Long shopId = body.get("shopId") == null ? null : Long.valueOf(String.valueOf(body.get("shopId")));
        if (shopId == null) {
            throw BizException.badRequest("请选择要同步的店铺");
        }
        String range = body.get("dateRange") == null ? null : String.valueOf(body.get("dateRange"));
        return Result.ok(orderService.sync(shopId, range));
    }

    @PutMapping("/{id}/ship")
    @OpLog(module = "订单", action = "发货")
    public Result<Void> ship(@PathVariable Long id, @RequestBody Map<String, String> body) {
        Guard.require("OPERATOR", "ADMIN");
        orderService.ship(id, body.get("carrier"), body.get("trackingNo"));
        return Result.ok();
    }

    @PutMapping("/{id}/complete")
    @OpLog(module = "订单", action = "标记完成")
    public Result<Void> complete(@PathVariable Long id) {
        Guard.require("OPERATOR", "ADMIN", "SERVICE");
        orderService.complete(id);
        return Result.ok();
    }
}
