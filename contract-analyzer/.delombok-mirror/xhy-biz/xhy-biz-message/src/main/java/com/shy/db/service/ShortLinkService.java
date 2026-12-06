package com.shy.db.service;

import com.shy.db.entity.XhyShortLink;

/**
 * @author lxl
 * @Description 短链api
 * @createTime 2024年05月22日 10:43:00
 */
public interface ShortLinkService {

    XhyShortLink getById(String id);

    String getDefaultLink(Integer shId);

    String genShortLink(Integer shId, String pagePath, String query);

    void genShortLink(String id, Integer shId, String pagePath, String query);
}
