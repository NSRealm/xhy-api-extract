package com.shy.db.spi.search.impl;

import com.shy.common.vo.SearchResultVO;
import com.shy.db.service.MemberService;
import com.shy.db.spi.search.SearchContributorSpi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 会员域综合搜索贡献：会员 ES 搜索（admin）。
 * 综合搜索 SPI-ize 后由会员域提供本域搜索结果，kernel 分发器统一聚合。
 */
@Component
public class MemberEsSearchContributor implements SearchContributorSpi {

    @Autowired
    private MemberService memberService;

    @Override
    public void contributeAdmin(Integer shId, String keyword, Integer searchType, List<SearchResultVO> sink) {
        // 9=会员（null 表示全量）
        if (searchType == null || searchType == 9) {
            sink.addAll(memberService.searchEs(shId, keyword));
        }
    }

    @Override
    public Integer adminOrder() {
        // 原 admin 顺序：会员1 文章2 活动3 指南4 产品5
        return 1;
    }
}
