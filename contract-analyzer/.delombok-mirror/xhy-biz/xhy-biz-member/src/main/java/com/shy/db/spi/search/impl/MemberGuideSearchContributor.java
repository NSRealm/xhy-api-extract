package com.shy.db.spi.search.impl;

import com.shy.common.vo.SearchResultVO;
import com.shy.db.service.MemberGuideService;
import com.shy.db.spi.search.SearchContributorSpi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 会员域综合搜索贡献：会员指南搜索（pc/admin）。
 * 综合搜索 SPI-ize 后由会员域提供本域搜索结果，kernel 分发器统一聚合。
 */
@Component
public class MemberGuideSearchContributor implements SearchContributorSpi {

    @Autowired
    private MemberGuideService memberGuideService;

    @Override
    public void contributePc(Integer shId, String keyword, List<SearchResultVO> sink) {
        // 搜会员指南
        sink.addAll(memberGuideService.searchTitle(shId, keyword));
    }

    @Override
    public void contributeAdmin(Integer shId, String keyword, Integer searchType, List<SearchResultVO> sink) {
        // 8=会员指南
        if (searchType == null || searchType == 8) {
            sink.addAll(memberGuideService.searchTitle(shId, keyword));
        }
    }

    @Override
    public Integer pcOrder() {
        // 原 pc 顺序：文章1 活动2 指南3 分支4 产品5
        return 3;
    }

    @Override
    public Integer adminOrder() {
        // 原 admin 顺序：会员1 文章2 活动3 指南4 产品5
        return 4;
    }
}
