package com.cbec.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cbec.common.BizException;
import com.cbec.common.PageResult;
import com.cbec.common.Params;
import com.cbec.entity.Shop;
import com.cbec.mapper.ShopMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * 店铺授权与同步状态
 */
@Service
public class ShopService {

    @Resource
    private ShopMapper shopMapper;

    public PageResult<Shop> page(Map<String, Object> q) {
        LambdaQueryWrapper<Shop> w = new LambdaQueryWrapper<>();
        String platform = Params.str(q, "platform");
        String country = Params.str(q, "country");
        Integer auth = Params.integer(q, "authStatus");
        String keyword = Params.str(q, "keyword");
        if (platform != null) {
            w.eq(Shop::getPlatform, platform);
        }
        if (country != null) {
            w.eq(Shop::getCountry, country);
        }
        if (auth != null) {
            w.eq(Shop::getAuthStatus, auth);
        }
        if (keyword != null) {
            w.and(x -> x.like(Shop::getShopName, keyword).or().like(Shop::getSellerId, keyword));
        }
        w.orderByDesc(Shop::getAuthStatus).orderByAsc(Shop::getId);
        long page = Params.page(q);
        long size = Params.size(q);
        return PageResult.of(shopMapper.selectPage(new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(page, size), w));
    }

    public Shop get(Long id) {
        Shop s = shopMapper.selectById(id);
        if (s == null) {
            throw BizException.notFound("店铺不存在");
        }
        return s;
    }

    /** 绑定店铺：卖家 ID 在同一平台下不可重复 */
    public Long bind(String platform, String shopName, String sellerId, String country,
                     String authCode, String remark) {
        if (platform == null || shopName == null || sellerId == null || country == null) {
            throw BizException.badRequest("平台、店铺名、卖家 ID、站点均为必填");
        }
        Long exists = shopMapper.selectCount(new LambdaQueryWrapper<Shop>()
                .eq(Shop::getPlatform, platform).eq(Shop::getSellerId, sellerId));
        if (exists != null && exists > 0) {
            throw BizException.conflict("该平台下已存在相同卖家 ID 的店铺");
        }
        Shop s = new Shop();
        s.setPlatform(platform);
        s.setShopName(shopName);
        s.setSellerId(sellerId);
        s.setCountry(country);
        s.setAuthStatus(authCode == null || authCode.isBlank() ? 0 : 1);
        s.setAuthExpireAt(LocalDateTime.now().toLocalDate().plusMonths(6));
        s.setRemark(remark);
        s.setLogo("/uploads/seed/shop/01.jpg");
        s.setCreateTime(LocalDateTime.now());
        shopMapper.insert(s);
        return s.getId();
    }

    /** 重新授权：未授权/已过期 → 已授权，并顺延到期日 6 个月 */
    public void reauth(Long id) {
        Shop s = get(id);
        Shop upd = new Shop();
        upd.setId(s.getId());
        upd.setAuthStatus(1);
        upd.setAuthExpireAt(LocalDateTime.now().toLocalDate().plusMonths(6));
        shopMapper.updateById(upd);
    }

    public void update(Long id, Shop body) {
        get(id);
        body.setId(id);
        shopMapper.updateById(body);
    }

    public void touchSync(Long id) {
        Shop upd = new Shop();
        upd.setId(id);
        upd.setLastSyncAt(LocalDateTime.now());
        shopMapper.updateById(upd);
    }
}
