package com.shy.db.service.impl;

import com.shy.common.vo.SearchResultVO;
import com.shy.db.service.SearchService;
import com.shy.db.spi.search.SearchContributorSpi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 综合搜索分发器：按通道收集所有 SearchContributorSpi 的贡献并按各域声明的顺序聚合。
 * 由 xhy-api 装配层迁入 kernel——原实现直接注入 11 个业务域 Service，改为 SPI 契约后
 * kernel 仅依赖 spi/common，依赖方向「业务域 → kernel/spi」不破。
 *
 * @author lxl
 * @since 2025-09-16
 */
@Service
public class SearchServiceImpl implements SearchService {

    /** Spring 自动收集 classpath 上全部贡献者（各业务域实现） */
    @Autowired
    private List<SearchContributorSpi> contributors;

    @Override
    public List<SearchResultVO> minaSearch(Integer shId, String keyword, Integer roleCode) {
        List<SearchResultVO> sink = new ArrayList<>();
        contributors.stream()
                .filter(c -> c.minaOrder() != null)
                .sorted(Comparator.comparing(SearchContributorSpi::minaOrder))
                .forEach(c -> c.contributeMina(shId, keyword, roleCode, sink));
        return sink;
    }

    @Override
    public List<SearchResultVO> pcSearch(Integer shId, String keyword) {
        List<SearchResultVO> sink = new ArrayList<>();
        contributors.stream()
                .filter(c -> c.pcOrder() != null)
                .sorted(Comparator.comparing(SearchContributorSpi::pcOrder))
                .forEach(c -> c.contributePc(shId, keyword, sink));
        return sink;
    }

    @Override
    public List<SearchResultVO> adminSearch(Integer shId, String keyword, Integer searchType) {
        List<SearchResultVO> sink = new ArrayList<>();
        contributors.stream()
                .filter(c -> c.adminOrder() != null)
                .sorted(Comparator.comparing(SearchContributorSpi::adminOrder))
                .forEach(c -> c.contributeAdmin(shId, keyword, searchType, sink));
        return sink;
    }
}
