package com.cbec.controller;

import com.cbec.common.*;
import com.cbec.entity.GoodsDict;
import com.cbec.service.GoodsService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 品名库：列表、新增、编辑
 */
@RestController
@RequestMapping("/api/goods")
public class GoodsController {

    @Resource
    private GoodsService goodsService;

    @GetMapping("/list")
    public Result<PageResult<GoodsDict>> list(@RequestParam Map<String, Object> q) {
        return Result.ok(goodsService.page(q));
    }

    @GetMapping("/all")
    public Result<List<GoodsDict>> all() {
        return Result.ok(goodsService.all());
    }

    @PostMapping
    @OpLog(module = "品名", action = "新增品名")
    public Result<Void> save(@RequestBody GoodsDict goods) {
        Guard.require("OPERATOR", "DECLARANT", "ADMIN");
        goodsService.save(goods);
        return Result.ok();
    }

    @PutMapping("/{id}")
    @OpLog(module = "品名", action = "编辑品名")
    public Result<Void> update(@PathVariable Long id, @RequestBody GoodsDict goods) {
        Guard.require("OPERATOR", "DECLARANT", "ADMIN");
        goodsService.update(id, goods);
        return Result.ok();
    }
}
