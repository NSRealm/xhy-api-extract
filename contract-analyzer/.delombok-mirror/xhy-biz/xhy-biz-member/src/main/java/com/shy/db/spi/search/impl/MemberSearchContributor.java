package com.shy.db.spi.search.impl;

import com.shy.common.vo.SearchResultVO;
import com.shy.db.service.MemberCompanyService;
import com.shy.db.spi.search.SearchContributorSpi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 会员域综合搜索贡献：企业搜索（mina）。
 * 综合搜索 SPI-ize 后由会员域提供本域搜索结果，kernel 分发器统一聚合。
 * 按条目类型拆分贡献者，保证各通道内条目顺序与原装配层实现一致。
 */
@Component
public class MemberSearchContributor implements SearchContributorSpi {

    @Autowired
    private MemberCompanyService memberCompanyService;

    @Override
    public void contributeMina(Integer shId, String keyword, Integer roleCode, List<SearchResultVO> sink) {
        // 搜企业
        sink.addAll(memberCompanyService.searchCompany(shId, keyword));
    }

    @Override
    public Integer minaOrder() {
        // 原 mina 顺序：动态1 活动2 企业3 分支4 供求5 培训6 课堂7
        return 3;
    }
}
