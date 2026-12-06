package com.shy.db.spi.search.impl;

import com.shy.common.vo.SearchResultVO;
import com.shy.db.service.ActivityService;
import com.shy.db.spi.search.SearchContributorSpi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 活动域综合搜索贡献：活动标题搜索（mina/pc/admin）。
 * 综合搜索 SPI-ize 后由活动域提供本域搜索结果，kernel 分发器统一聚合。
 */
@Component
public class ActivitySearchContributor implements SearchContributorSpi {

    @Autowired
    private ActivityService activityService;

    @Override
    public void contributeMina(Integer shId, String keyword, Integer roleCode, List<SearchResultVO> sink) {
        // 搜活动
        sink.addAll(activityService.searchTitle(shId, keyword));
    }

    @Override
    public void contributePc(Integer shId, String keyword, List<SearchResultVO> sink) {
        sink.addAll(activityService.searchTitle(shId, keyword));
    }

    @Override
    public void contributeAdmin(Integer shId, String keyword, Integer searchType, List<SearchResultVO> sink) {
        // 2=活动
        if (searchType == null || searchType == 2) {
            sink.addAll(activityService.searchTitle(shId, keyword));
        }
    }

    @Override
    public Integer minaOrder() {
        // 原 mina 顺序：动态1 活动2 企业3 分支4 供求5 培训6 课堂7
        return 2;
    }

    @Override
    public Integer pcOrder() {
        // 原 pc 顺序：文章1 活动2 指南3 分支4 产品5
        return 2;
    }

    @Override
    public Integer adminOrder() {
        // 原 admin 顺序：会员1 文章2 活动3 指南4 产品5
        return 3;
    }
}
