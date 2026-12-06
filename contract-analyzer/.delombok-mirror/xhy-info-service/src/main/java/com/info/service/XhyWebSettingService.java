package com.info.service;

import com.info.entity.bo.XhyWebFootBo;
import com.info.entity.bo.XhyWebGlobalBo;
import com.info.entity.bo.XhyWebHeadBo;
import com.info.entity.bo.XhyWebModuleBo;
import com.info.entity.dto.NavigationItem;
import com.info.entity.vo.ViewCarouselSyncEligibleVo;

import java.util.List;

/**
 * @author lxl
 * @Description 官网配置服务类
 * @createTime 2023年08月16日 10:17:00
 */
public interface XhyWebSettingService {

    XhyWebGlobalBo getGlobalSetting(Integer shId, Integer siteId);

    XhyWebHeadBo getHeadSetting(Integer shId, Integer siteId);

    XhyWebFootBo getFootSetting(Integer shId, Integer siteId);

    void updateGlobalSetting(XhyWebGlobalBo global);

    void updateHeadSetting(XhyWebHeadBo head);

    void updateFootSetting(XhyWebFootBo foot);


    List<XhyWebModuleBo> getModules(Integer shId, Integer siteId, Boolean online, Integer parentId);

    void addModules(XhyWebModuleBo webModule);

    void deleteModule(Integer shId, Integer id);

    void updateModule(Integer shId, XhyWebModuleBo webModule);

    void updateModuleSort(Integer shId, Integer id, Integer sortOrder);

    void updateModuleStatus(Integer shId, Integer id);

    List<NavigationItem> getNavBars(Integer shId, boolean needSpecialChildren, Integer siteId);

    void setSpecialColumn(List<NavigationItem> parentSn, Integer shId);

    void saveNavBars(Integer shId, String navBars, Integer siteId);

    void copySiteSetting(Integer shId, Integer siteId, Integer copySiteId, Integer copySiteShId);

    /**
     * 新闻上轮播勾选项：主站点是否有已上线的单篇文章视图轮播。
     */
    ViewCarouselSyncEligibleVo getViewCarouselSyncEligible(Integer shId);

    /**
     * 把文章插入主站点第一个符合条件的视图轮播队头，超过 10 篇丢掉队尾。
     */
    void addArticleToViewCarousel(Integer shId, Integer articleId);
}
