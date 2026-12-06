package com.info.service;

import com.info.entity.bo.XhyHomeSlideBo;

import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/19
 */
public interface HomeSlideService {

    Map<String, Object> getList(Integer shId, Integer slideType);

    Map<String, Object> getMinaAdminList(Integer shId, Integer slideType, Integer page, Integer size);

    XhyHomeSlideBo getDetailById(Integer shId, Integer id);

    int delete(Integer shId, Integer id);

    int update(XhyHomeSlideBo guide);

    /**
     * 管理端按登录协会更新轮播图，先校验归属
     */
    int update(Integer shId, XhyHomeSlideBo guide);

    Integer insertNew(XhyHomeSlideBo guide);

    List<XhyHomeSlideBo> getWebBanner(Integer shId, Integer slideType);

    void onlineBySupplyDemand(Long articleId, Integer online);

    void deleteBySupplyDemand(Long articleId);

    void deleteByArticleId(Integer id, Integer parentSn);

    void batchDeleteByArticleId(List<Integer> ids, Integer parentSn);

    void updatePublishStatusByArticleId(Integer id, int parentSn, Integer publishStatus);

    /**
     * 批量更新上下线状态
     */
    void batchUpdatePublishStatusByArticleIds(List<Integer> ids, int parentSn, Integer publishStatus);

    void updatePublishStatusByInfoType(Integer articleId, int infoType, int publishStatus);

    void deleteByInfoType(Integer articleId, int infoType);

    void batchInsert(List<XhyHomeSlideBo> webBanner);

    void updateSlideImg(Integer articleId, Integer shId, String snapshot, int parentSn);

    List<XhyHomeSlideBo> getWxList(Integer shId, Integer homeSlideNum);

    void online(Integer id, Integer publishStatus);

    /**
     * 管理端按登录协会上下线轮播图，先校验归属
     */
    void online(Integer shId, Integer id, Integer publishStatus);

    void move(Integer shId, Integer id, Integer sortOrder);

    void updateWxPathAndSlideImg(Integer shId, long articleId, String appId, String thumbImg, int infoType, int slideType);

}
