package com.shy.db.service;

import com.shy.common.vo.ExpertReviewVo;
import com.shy.common.vo.ExpertSimpleInfo;
import com.shy.db.entity.ZpExpertInfo;
import com.shy.db.entity.ZpMemberCert;
import com.shy.db.enums.ExpertStatusEnum;

import java.util.List;
import java.util.Map;

/**
 * 专家档案核心读写与排序
 */
public interface ExpertCoreService {

    void delete(Long id);

    void batchDelete(Integer shId, List<Long> ids);

    ZpExpertInfo getByUserId(Long userId);

    ZpExpertInfo getByUserIdAndShId(Long userId, Integer shId);

    Map<Long, ZpExpertInfo> getExpertMapByUserIds(List<Long> userIds);

    Map<Long, ZpExpertInfo> getExpertInfoMapByIds(List<Long> expertIds);

    ZpExpertInfo getExpertById(Long id);

    List<ZpExpertInfo> getExpertByIds(Integer shId, List<Long> expertIds);

    List<ExpertReviewVo> getExpertReviewsByIds(Integer shId, List<Long> expertIds);

    List<ZpExpertInfo> findByExpertNos(Integer shId, List<String> expertNos);

    void batchUpdate(List<ZpExpertInfo> expertInfos);

    List<ZpExpertInfo> findWithOutExpertNo(Integer shId, List<Long> expertInfoIds);

    List<ExpertSimpleInfo> getByIds(Integer shId, List<Long> expertIds);

    List<ExpertSimpleInfo> getByUsername(Integer shId, String keyword);

    boolean updateStatusById(Long expertId, ExpertStatusEnum statusEnum);

    Integer getMaxSort(Integer shId);

    void updateSort(Long id, Integer sortOrder);

    void updateAllExpertSort(Integer shId);

    void updateMcId(Integer shId, List<ZpMemberCert> mcs);

    void reSortExpert(Integer shId);
}
