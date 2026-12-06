package com.shy.db.service;

import com.shy.common.bo.ExpertSearchBo;
import com.shy.common.vo.ExpertSimpleInfo;
import com.shy.common.vo.SearchFieldVo;
import com.shy.db.bo.ExpertFilterIdsBo;
import com.shy.db.bo.PcExpertSearchBo;

import java.util.List;
import java.util.Map;

/**
 * 专家列表与检索
 */
public interface ExpertListService {

    Map<String, Object> getList(Integer shId, String keyword, Integer tagId, Integer page, Integer size);

    Map<String, Object> getListWithFields(ExpertSearchBo expertSearchBo, Long userId);

    List<ExpertSimpleInfo> getExpertsByCondition(ExpertSearchBo expertSearchBo, Long userId);

    /**
     * 把「更多搜索」表单条件 + 专家类型归属解析成专家/属人池的 id 集合（列表与导出共用）
     *
     * @param shId            协会id
     * @param searchCondition 表单搜索条件
     * @param actorTypeId     专家类型id，null 表示不按类型筛
     */
    ExpertFilterIdsBo resolveFilterIds(Integer shId, List<SearchFieldVo> searchCondition, Long actorTypeId);

    Map<String, Object> getExpertListForPc(Integer shId, PcExpertSearchBo expertSearchBo);

    ExpertSimpleInfo expertDetailForPc(Integer shId, Long expertId);

    List<ExpertSimpleInfo> getExpertsByShId(Integer shId, String keyword);
}
