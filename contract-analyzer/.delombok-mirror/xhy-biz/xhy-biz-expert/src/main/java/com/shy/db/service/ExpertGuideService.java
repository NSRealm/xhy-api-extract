package com.shy.db.service;

import com.shy.db.entity.ZpExpertGuide;
import com.shy.db.vo.ExpertGuideInfo;

import java.util.List;
import java.util.Map;

/**
 * 专家风采
 */
public interface ExpertGuideService {

    Map<String, Object> getGuideList(Integer shId, String keyword, Integer tagId, Boolean publishStatus,
                                       Integer page, Integer size, Integer isShow);

    Map<String, Object> getGuideListForPc(Integer shId, Integer tagId, String keyword, Integer page, Integer size);

    ExpertGuideInfo getGuideDetail(Integer id);

    /**
     * 管理端按当前登录租户读取专家风采详情。
     */
    ExpertGuideInfo getGuideDetail(Integer id, Integer shId);

    void createGuide(ZpExpertGuide guide);

    void updateGuide(ZpExpertGuide guide);

    void guidePublish(Integer id, Boolean publishStatus);

    void guideBatchPublish(Integer shId, List<Integer> ids, Boolean publishStatus);

    void guideDelete(Integer id);

    void deleteExpertGuideByIds(Integer shId, List<Integer> ids);

    void updateGuideSort(Integer id, Integer sortOrder);

    ExpertGuideInfo getGuideExist(Long expertId);

    /**
     * 管理端按当前登录租户读取专家风采，避免按 expertId 跨租户读取。
     */
    ExpertGuideInfo getGuideExist(Long expertId, Integer shId);

    void batchCreateGuide(Integer shId);

    void batchUpdateThumbImg(Integer shId, List<Integer> ids, String thumbImg);

    void guideSort(Integer shId, String sortBy);

    int deleteExpertGuideByExpertIds(Integer shId, List<Long> expertIds);

    void deleteExpertGuideByExpertId(Long expertId);

    void reSortGuide(Integer shId);
}
