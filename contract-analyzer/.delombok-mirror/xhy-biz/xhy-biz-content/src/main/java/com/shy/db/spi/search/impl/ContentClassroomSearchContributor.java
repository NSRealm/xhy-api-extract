package com.shy.db.spi.search.impl;

import com.shy.common.vo.SearchResultVO;
import com.shy.db.service.OnlineClassroomService;
import com.shy.db.spi.search.SearchContributorSpi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 内容域综合搜索贡献：在线课堂搜索（mina）。
 * 综合搜索 SPI-ize 后由内容域提供本域搜索结果，kernel 分发器统一聚合。
 */
@Component
public class ContentClassroomSearchContributor implements SearchContributorSpi {

    @Autowired
    private OnlineClassroomService onlineClassroomService;

    @Override
    public void contributeMina(Integer shId, String keyword, Integer roleCode, List<SearchResultVO> sink) {
        // 搜在线课堂
        sink.addAll(onlineClassroomService.searchTitle(shId, keyword));
    }

    @Override
    public Integer minaOrder() {
        // 原 mina 顺序：动态1 活动2 企业3 分支4 供求5 培训6 课堂7
        return 7;
    }
}
