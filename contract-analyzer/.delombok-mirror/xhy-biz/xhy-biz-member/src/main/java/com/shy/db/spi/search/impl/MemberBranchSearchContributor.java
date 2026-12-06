package com.shy.db.spi.search.impl;

import com.shy.common.vo.SearchResultVO;
import com.shy.db.service.ChamberBranchService;
import com.shy.db.spi.search.SearchContributorSpi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 会员域综合搜索贡献：分支机构搜索（mina/pc）。
 * ChamberBranchService 本体在会员域，故分支搜索贡献者随域归位。
 * 综合搜索 SPI-ize 后由会员域提供本域搜索结果，kernel 分发器统一聚合。
 */
@Component
public class MemberBranchSearchContributor implements SearchContributorSpi {

    @Autowired
    private ChamberBranchService chamberBranchService;

    @Override
    public void contributeMina(Integer shId, String keyword, Integer roleCode, List<SearchResultVO> sink) {
        // 搜分支机构
        sink.addAll(chamberBranchService.searchTitle(shId, keyword, roleCode));
    }

    @Override
    public void contributePc(Integer shId, String keyword, List<SearchResultVO> sink) {
        // pc 通道无角色过滤
        sink.addAll(chamberBranchService.searchTitle(shId, keyword, null));
    }

    @Override
    public Integer minaOrder() {
        // 原 mina 顺序：动态1 活动2 企业3 分支4 供求5 培训6 课堂7
        return 4;
    }

    @Override
    public Integer pcOrder() {
        // 原 pc 顺序：文章1 活动2 指南3 分支4 产品5
        return 4;
    }
}
