package com.cbec.controller;

import com.cbec.common.Result;
import com.cbec.entity.ExchangeRate;
import com.cbec.mapper.ExchangeRateMapper;
import com.cbec.service.AdminService;
import com.cbec.service.GoodsService;
import com.cbec.service.LogisticsService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.*;

/**
 * 公共字典与公告：登录后即可访问，供各角色下拉框与公告栏使用
 */
@RestController
@RequestMapping("/api")
public class CommonController {

    @Resource
    private GoodsService goodsService;
    @Resource
    private LogisticsService logisticsService;
    @Resource
    private AdminService adminService;
    @Resource
    private ExchangeRateMapper rateMapper;

    /** 业务字典：前端所有下拉框统一从这里取，避免各处硬编码 */
    @GetMapping("/dict/{type}")
    public Result<List<Map<String, Object>>> dict(@PathVariable String type) {
        List<Map<String, Object>> list = new ArrayList<>();
        switch (type) {
            case "orderStatus":
                list = dictOf("待处理", "已发货", "已签收", "退款中", "已退款");
                break;
            case "declStatus":
                list = dictOf("待审", "已通过", "已驳回");
                break;
            case "ticketType":
                list = dictOf("咨询", "退款", "纠纷", "物流异常");
                break;
            case "ticketStatus":
                list = dictOf("待处理", "处理中", "已关闭");
                break;
            case "settleStatus":
                list = dictOf("待核对", "已对平", "有差异");
                break;
            case "authStatus":
                list = dictOf("未授权", "已授权", "已过期");
                break;
            case "platform":
                list = dictOf("Amazon", "Shopee", "TikTok");
                break;
            case "country":
                list = dictOf("美国", "英国", "德国", "日本", "新加坡", "马来西亚", "巴西");
                break;
            case "category":
                for (String c : goodsService.categories()) {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("label", c);
                    m.put("value", c);
                    list.add(m);
                }
                break;
            case "carrier":
                for (String c : logisticsService.carriers()) {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("label", c);
                    m.put("value", c);
                    list.add(m);
                }
                break;
            case "currency":
                for (ExchangeRate r : rateMapper.selectList(null)) {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("label", r.getCurrency() + " " + r.getCurrencyName());
                    m.put("value", r.getCurrency());
                    list.add(m);
                }
                break;
            default:
                break;
        }
        return Result.ok(list);
    }

    private List<Map<String, Object>> dictOf(String... labels) {
        List<Map<String, Object>> list = new ArrayList<>();
        for (int i = 0; i < labels.length; i++) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("label", labels[i]);
            m.put("value", labels[i].equals("Amazon") || labels[i].equals("Shopee")
                    || labels[i].equals("TikTok") ? labels[i] : i);
            list.add(m);
        }
        return list;
    }

    @GetMapping("/notice/list")
    public Result<List<?>> noticeList() {
        return Result.ok(adminService.myNotices());
    }
}
