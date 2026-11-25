package com.cbec.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cbec.common.BizException;
import com.cbec.common.PageResult;
import com.cbec.common.Params;
import com.cbec.entity.GoodsDict;
import com.cbec.mapper.GoodsDictMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 品名库：中英文品名与 HS 编码映射，报关生成时按此匹配
 */
@Service
public class GoodsService {

    @Resource
    private GoodsDictMapper goodsMapper;

    public PageResult<GoodsDict> page(Map<String, Object> q) {
        LambdaQueryWrapper<GoodsDict> w = new LambdaQueryWrapper<>();
        String category = Params.str(q, "category");
        String hsCode = Params.str(q, "hsCode");
        String keyword = Params.str(q, "keyword");
        Integer status = Params.integer(q, "status");
        if (category != null) {
            w.eq(GoodsDict::getCategory, category);
        }
        if (hsCode != null) {
            w.like(GoodsDict::getHsCode, hsCode);
        }
        if (keyword != null) {
            w.and(x -> x.like(GoodsDict::getNameCn, keyword).or().like(GoodsDict::getNameEn, keyword));
        }
        if (status != null) {
            w.eq(GoodsDict::getStatus, status);
        }
        w.orderByAsc(GoodsDict::getId);
        return PageResult.of(goodsMapper.selectPage(
                new Page<>(Params.page(q), Params.size(q)), w));
    }

    public List<GoodsDict> all() {
        return goodsMapper.selectList(new LambdaQueryWrapper<GoodsDict>()
                .eq(GoodsDict::getStatus, 1).orderByAsc(GoodsDict::getId));
    }

    public void save(GoodsDict g) {
        if (g.getNameCn() == null || g.getNameEn() == null || g.getHsCode() == null) {
            throw BizException.badRequest("中英文品名与 HS 编码必填");
        }
        Long dup = goodsMapper.selectCount(new LambdaQueryWrapper<GoodsDict>()
                .eq(GoodsDict::getHsCode, g.getHsCode()));
        if (dup != null && dup > 0) {
            throw BizException.conflict("该 HS 编码已存在，请直接编辑");
        }
        if (g.getStatus() == null) {
            g.setStatus(1);
        }
        g.setCreateTime(LocalDateTime.now());
        goodsMapper.insert(g);
    }

    public void update(Long id, GoodsDict g) {
        if (goodsMapper.selectById(id) == null) {
            throw BizException.notFound("品名不存在");
        }
        g.setId(id);
        goodsMapper.updateById(g);
    }

    public List<String> categories() {
        return Arrays.asList("母婴服饰", "母婴用品", "家纺", "消费电子", "玩具", "家居", "箱包",
                "童装", "美妆工具", "宠物用品", "户外出行");
    }
}
