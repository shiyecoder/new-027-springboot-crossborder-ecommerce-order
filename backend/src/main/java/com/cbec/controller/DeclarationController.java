package com.cbec.controller;

import com.cbec.common.*;
import com.cbec.entity.CustomsDeclaration;
import com.cbec.service.DeclarationService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 报关：批量生成、审核、列表、导出数据
 */
@RestController
@RequestMapping("/api/declaration")
public class DeclarationController {

    @Resource
    private DeclarationService declarationService;

    @GetMapping("/list")
    public Result<PageResult<Map<String, Object>>> list(@RequestParam Map<String, Object> q) {
        return Result.ok(declarationService.page(q));
    }

    @GetMapping("/export")
    public Result<List<Map<String, Object>>> export(@RequestParam Map<String, Object> q) {
        Guard.require("DECLARANT", "ADMIN");
        return Result.ok(declarationService.exportRows(q));
    }

    @GetMapping("/{id}")
    public Result<CustomsDeclaration> get(@PathVariable Long id) {
        return Result.ok(declarationService.get(id));
    }

    /** 批量生成：入参 orderIds[]，按品名库匹配 HS 编码并填充申报要素 */
    @PostMapping
    @OpLog(module = "报关", action = "生成报关资料")
    public Result<List<Map<String, Object>>> generate(@RequestBody Map<String, Object> body) {
        Guard.require("OPERATOR", "ADMIN", "DECLARANT");
        Object raw = body.get("orderIds");
        List<Long> ids = new ArrayList<>();
        if (raw instanceof List) {
            for (Object o : (List<?>) raw) {
                if (o != null) {
                    ids.add(Long.valueOf(String.valueOf(o)));
                }
            }
        }
        return Result.ok(declarationService.generate(ids));
    }

    @PutMapping("/{id}/audit")
    @OpLog(module = "报关", action = "审核报关单")
    public Result<Void> audit(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Guard.require("DECLARANT", "ADMIN");
        boolean pass = Boolean.TRUE.equals(body.get("pass"))
                || "true".equals(String.valueOf(body.get("pass")));
        String reason = body.get("reason") == null ? null : String.valueOf(body.get("reason"));
        declarationService.audit(id, pass, reason);
        return Result.ok();
    }
}
