package com.shy.db.spi.search.impl;

import com.shy.common.client.InfoClient;
import com.shy.common.vo.SearchResultVO;
import com.shy.db.spi.search.SearchContributorSpi;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * 内容域综合搜索贡献：文章/动态（InfoClient ES，mina/pc/admin）。
 * 综合搜索 SPI-ize 后由内容域提供本域搜索结果，kernel 分发器统一聚合。
 * 按条目类型拆分贡献者，保证各通道内条目顺序与原装配层实现一致。
 */
@Component
public class ContentNewsSearchContributor implements SearchContributorSpi {

    @Resource
    private InfoClient infoClient;

    @Override
    public void contributeMina(Integer shId, String keyword, Integer roleCode, List<SearchResultVO> sink) {
        // 搜动态（文章资讯，经 info-service ES）
        sink.addAll(infoClient.searchTitle(shId, keyword, roleCode, 1, null));
    }

    @Override
    public void contributePc(Integer shId, String keyword, List<SearchResultVO> sink) {
        // 搜文章
        sink.addAll(infoClient.searchArticleByEs(shId, keyword, 2));
    }

    @Override
    public void contributeAdmin(Integer shId, String keyword, Integer searchType, List<SearchResultVO> sink) {
        // 1=文章
        if (searchType == null || searchType == 1) {
            sink.addAll(infoClient.searchArticleByEs(shId, keyword, null));
        }
    }

    @Override
    public Integer minaOrder() {
        // 原 mina 顺序：动态1 活动2 企业3 分支4 供求5 培训6 课堂7
        return 1;
    }

    @Override
    public Integer pcOrder() {
        // 原 pc 顺序：文章1 活动2 指南3 分支4 产品5
        return 1;
    }

    @Override
    public Integer adminOrder() {
        // 原 admin 顺序：会员1 文章2 活动3 指南4 产品5
        return 2;
    }
}
