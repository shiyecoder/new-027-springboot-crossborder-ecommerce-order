package com.cbec.controller;

import com.cbec.common.Result;
import com.cbec.service.FinanceService;
import com.cbec.service.StatService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

/**
 * 统计：五套看板 + 毛利分析
 */
@RestController
@RequestMapping("/api/stat")
public class StatController {

    @Resource
    private StatService statService;
    @Resource
    private FinanceService financeService;

    @GetMapping("/dashboard")
    public Result<Map<String, Object>> dashboard() {
        return Result.ok(statService.dashboard());
    }

    @GetMapping("/operator")
    public Result<Map<String, Object>> operator() {
        return Result.ok(statService.operator());
    }

    @GetMapping("/service")
    public Result<Map<String, Object>> service() {
        return Result.ok(statService.service());
    }

    @GetMapping("/declarant")
    public Result<Map<String, Object>> declarant() {
        return Result.ok(statService.declarant());
    }

    @GetMapping("/finance")
    public Result<Map<String, Object>> finance() {
        return Result.ok(statService.finance());
    }

    @GetMapping("/profit")
    public Result<Map<String, Object>> profit(@RequestParam Map<String, Object> q) {
        return Result.ok(financeService.profit(q));
    }
}
