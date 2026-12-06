package com.declare.dao;

import com.declare.entity.bo.XhyProjectExpertScoreCategoryBo;
import com.declare.entity.common.XhyBaseDao;
import com.declare.entity.po.XhyProjectExpertScoreCategory;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 专家评审打分类别表 Dao
 */
public interface XhyProjectExpertScoreCategoryDao extends XhyBaseDao<XhyProjectExpertScoreCategory, XhyProjectExpertScoreCategoryBo> {

    /**
     * 根据申报id查询类别列表
     * @param declarationId 申报id
     * @return 列表
     */
    List<XhyProjectExpertScoreCategoryBo> getByDeclarationId(Long declarationId);

    List<XhyProjectExpertScoreCategoryBo> findByIds(Integer shId, Long declarationId, List<Long> ids);

    Integer getMaxSort(Integer shId, Long declarationId);
}

