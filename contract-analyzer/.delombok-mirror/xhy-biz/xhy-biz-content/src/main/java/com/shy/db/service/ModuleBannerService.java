package com.shy.db.service;

import com.shy.db.entity.ZpModuleBanner;

import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/2/23
 */
public interface ModuleBannerService {

    void insertBanner(ZpModuleBanner banner);

    Map<String, Object> getBannerList(Integer shId, Short moduleType, Boolean online, Integer page, Integer size);

    void updateBanner(ZpModuleBanner banner);

    void online(Integer id, Boolean online, Integer shId);

    void delete(Integer id, Integer shId);

    void move(Integer id, Integer sortOrder, Integer shId);
}
