package com.cbec.controller;

import com.cbec.common.*;
import com.cbec.entity.ExchangeRate;
import com.cbec.service.FinanceService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

/**
 * 财务：汇率、对账（毛利在 /api/stat/profit）
 */
@RestController
@RequestMapping("/api/finance")
public class FinanceController {

    @Resource
    private FinanceService financeService;

    @GetMapping("/rates")
    public Result<PageResult<ExchangeRate>> rates(@RequestParam Map<String, Object> q) {
        return Result.ok(financeService.rates(q));
    }

    @PostMapping("/rates")
    @OpLog(module = "汇率", action = "录入汇率")
    public Result<Void> saveRate(@RequestBody ExchangeRate rate) {
        Guard.require("FINANCE", "ADMIN");
        financeService.saveRate(rate);
        return Result.ok();
    }

    @GetMapping("/settlements")
    public Result<PageResult<Map<String, Object>>> settlements(@RequestParam Map<String, Object> q) {
        return Result.ok(financeService.settlements(q));
    }

    @PutMapping("/settlements/{id}/check")
    @OpLog(module = "对账", action = "确认对平")
    public Result<Void> check(@PathVariable Long id) {
        Guard.require("FINANCE", "ADMIN");
        financeService.check(id);
        return Result.ok();
    }
}
