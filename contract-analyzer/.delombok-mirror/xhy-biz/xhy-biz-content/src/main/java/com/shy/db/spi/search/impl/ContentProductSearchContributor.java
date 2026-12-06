package com.shy.db.spi.search.impl;

import com.shy.common.vo.SearchResultVO;
import com.shy.db.service.ProductService;
import com.shy.db.spi.search.SearchContributorSpi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 内容域综合搜索贡献：产品搜索（pc/admin）。
 * 综合搜索 SPI-ize 后由内容域提供本域搜索结果，kernel 分发器统一聚合。
 */
@Component
public class ContentProductSearchContributor implements SearchContributorSpi {

    @Autowired
    private ProductService productService;

    @Override
    public void contributePc(Integer shId, String keyword, List<SearchResultVO> sink) {
        // 搜产品
        sink.addAll(productService.getSearchResults(shId, keyword));
    }

    @Override
    public void contributeAdmin(Integer shId, String keyword, Integer searchType, List<SearchResultVO> sink) {
        // 10=产品
        if (searchType == null || searchType == 10) {
            sink.addAll(productService.getSearchResults(shId, keyword));
        }
    }

    @Override
    public Integer pcOrder() {
        // 原 pc 顺序：文章1 活动2 指南3 分支4 产品5
        return 5;
    }

    @Override
    public Integer adminOrder() {
        // 原 admin 顺序：会员1 文章2 活动3 指南4 产品5
        return 5;
    }
}
