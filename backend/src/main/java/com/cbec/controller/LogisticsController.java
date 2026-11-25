package com.cbec.controller;

import com.cbec.common.*;
import com.cbec.entity.LogisticsTrack;
import com.cbec.service.LogisticsService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 物流：列表、回传运单、轨迹
 */
@RestController
@RequestMapping("/api/logistics")
public class LogisticsController {

    @Resource
    private LogisticsService logisticsService;

    @GetMapping("/list")
    public Result<PageResult<Map<String, Object>>> list(@RequestParam Map<String, Object> q) {
        return Result.ok(logisticsService.page(q));
    }

    @PostMapping
    @OpLog(module = "物流", action = "回传物流单号")
    public Result<Long> create(@RequestBody Map<String, Object> body) {
        Guard.require("OPERATOR", "ADMIN");
        Long orderId = body.get("orderId") == null ? null : Long.valueOf(String.valueOf(body.get("orderId")));
        return Result.ok(logisticsService.create(orderId,
                body.get("carrier") == null ? null : String.valueOf(body.get("carrier")),
                body.get("trackingNo") == null ? null : String.valueOf(body.get("trackingNo"))));
    }

    @GetMapping("/{id}/tracks")
    public Result<List<LogisticsTrack>> tracks(@PathVariable Long id) {
        return Result.ok(logisticsService.tracks(id));
    }
}
