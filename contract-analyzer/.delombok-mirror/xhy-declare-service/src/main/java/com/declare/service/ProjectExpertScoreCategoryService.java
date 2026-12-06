package com.declare.service;

import com.declare.entity.bo.XhyProjectExpertCategoryScoreRecordBo;
import com.declare.entity.bo.XhyProjectExpertScoreCategoryBo;
import com.shy.common.bo.FormPageBo;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 专家评审打分类别服务接口
 */
public interface ProjectExpertScoreCategoryService {

    /**
     * 新增专家评审类别
     *
     * @param categoryBo 类别对象
     * @return 主键id
     */
    Long save(XhyProjectExpertScoreCategoryBo categoryBo);

    /**
     * 更新专家评审类别
     *
     * @param categoryBo 类别对象
     */
    void update(XhyProjectExpertScoreCategoryBo categoryBo);

    /**
     * 删除专家评审类别
     *
     * @param shId 登录协会id
     * @param id   主键id
     * @return 是否删除成功
     */
    boolean removeById(Integer shId, Long id);

    /**
     * 根据申报id查询类别列表
     *
     * @param id
     * @param shId
     * @param declarationId 申报id
     * @param nodeId
     * @return 列表
     */
    List<XhyProjectExpertScoreCategoryBo> list(Integer shId, Long declarationId, Long projectTypeId, Long nodeId);

    /**
     * 复制项目申报的评分模块
     *
     * @param shId                商会id
     * @param sourceDeclarationId 源申报id
     * @param newDeclarationId    新申报id
     * @return 旧评分模块id -> 新评分模块id
     */
    Map<Long, Long> copy(Integer shId, Long sourceDeclarationId, Long newDeclarationId);

    BigDecimal upsertCategoryScore(List<FormPageBo> pageAnswers, Long recordId, Long submissionId, Long roundId);

    List<XhyProjectExpertCategoryScoreRecordBo> getCategoryScoreRecordByRecordIds(Integer shId, List<Long> recordIds);

    void removeByLogId(Integer shId, Long submissionId);

    Map<Long,List<XhyProjectExpertCategoryScoreRecordBo>> getCategoryScoreRecordBySubmissionIds(Integer shId, List<Long> submissionIds);

    void move(Integer shId, Long id, Integer sortOrder);
}

