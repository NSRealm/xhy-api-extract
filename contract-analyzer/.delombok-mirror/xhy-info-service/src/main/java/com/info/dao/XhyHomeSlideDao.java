package com.info.dao;

import com.info.entity.bo.XhyHomeSlideBo;
import com.info.entity.common.XhyBaseDao;
import com.info.entity.common.XhyPage;
import com.info.entity.po.XhyHomeSlide;

import java.util.List;

/**
 * @author 
 * @since 2025-04-23
 */
public interface XhyHomeSlideDao extends XhyBaseDao<XhyHomeSlide, XhyHomeSlideBo> {

    void deleteByArticleId(Integer articleId);

    void updatePublishStatusByArticleId(Integer articleId, Integer publishStatus);

    void batchDeleteByArticleId(List<Integer> articleIds);

    void batchUpdatePublishStatusByArticleIds(List<Integer> articleIds, Integer publishStatus);

    List<XhyHomeSlideBo> selectNewListByIsPC(Integer shId, Integer slideType);

    long selectNewOnlineCountByIsPC(Integer shId, Integer slideType);

    void updateDeleteSort(Integer shId, Integer slideType, Integer orderSort);

    XhyHomeSlideBo getExistByTypeAndArticleId(Integer infoType, Long articleId, Integer shId, Integer slideType);

    void updateSortForAdd(Integer shId, Integer slideType, int orderSort);

    List<XhyHomeSlideBo> getWebBanner(Integer shId, Integer slideType);

    XhyPage<XhyHomeSlideBo> selectNewPageByIsPC(Integer shId, Integer slideType, Integer page, Integer size);

    void onlineBySupplyDemand(Long articleId, Integer online);

    List<XhyHomeSlideBo> findByArticleIdAndWxPath(Long articleId, int wxPath);

    void deleteByArticleIdAndParentSn(Integer id, Integer parentSn);

    List<XhyHomeSlideBo> findByIdsAndParentSn(List<Integer> articleIds, Integer parentSn);

    void updatePublishStatusByArticleId(Integer id, int parentSn, Integer publishStatus);

    void updatePublishStatusByInfoType(Integer articleId, int infoType, int publishStatus);

    void deleteByInfoType(Integer articleId, int infoType);

    void updateSlideImg(Integer articleId, Integer shId, String snapshot, int parentSn);

    List<XhyHomeSlideBo> getWxList(Integer shId);

}
