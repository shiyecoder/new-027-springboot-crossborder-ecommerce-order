package com.cbec.controller;

import com.cbec.common.*;
import com.cbec.entity.Shop;
import com.cbec.service.ShopService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

/**
 * 店铺：列表、绑定、重新授权、编辑
 */
@RestController
@RequestMapping("/api/shop")
public class ShopController {

    @Resource
    private ShopService shopService;

    @GetMapping("/list")
    public Result<PageResult<Shop>> list(@RequestParam Map<String, Object> q) {
        return Result.ok(shopService.page(q));
    }

    @GetMapping("/{id}")
    public Result<Shop> get(@PathVariable Long id) {
        return Result.ok(shopService.get(id));
    }

    @PostMapping("/bind")
    @OpLog(module = "店铺", action = "绑定店铺")
    public Result<Long> bind(@RequestBody Map<String, String> body) {
        Guard.require("OPERATOR", "ADMIN");
        Long id = shopService.bind(body.get("platform"), body.get("shopName"), body.get("sellerId"),
                body.get("country"), body.get("authCode"), body.get("remark"));
        return Result.ok(id);
    }

    @PutMapping("/{id}/auth")
    @OpLog(module = "店铺", action = "重新授权")
    public Result<Void> reauth(@PathVariable Long id) {
        Guard.require("OPERATOR", "ADMIN");
        shopService.reauth(id);
        return Result.ok();
    }

    @PutMapping("/{id}")
    @OpLog(module = "店铺", action = "编辑店铺")
    public Result<Void> update(@PathVariable Long id, @RequestBody Shop shop) {
        Guard.require("OPERATOR", "ADMIN");
        shopService.update(id, shop);
        return Result.ok();
    }
}
