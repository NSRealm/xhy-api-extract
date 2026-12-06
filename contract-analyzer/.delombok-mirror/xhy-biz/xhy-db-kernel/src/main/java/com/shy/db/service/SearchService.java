package com.shy.db.service;

import com.shy.common.vo.SearchResultVO;

import java.util.List;

/**
 * 综合搜索：按通道聚合各业务域搜索贡献（经 {@code SearchContributorSpi} 契约分发，kernel 不依赖业务域）。
 *
 * @author lxl
 * @Description 搜索api
 * @createTime 2025年09月16日 17:47:00
 */
public interface SearchService {

    List<SearchResultVO> minaSearch(Integer shId, String keyword, Integer roleCode);

    List<SearchResultVO> pcSearch(Integer shId, String keyword);

    List<SearchResultVO> adminSearch(Integer shId, String keyword, Integer searchType);
}
