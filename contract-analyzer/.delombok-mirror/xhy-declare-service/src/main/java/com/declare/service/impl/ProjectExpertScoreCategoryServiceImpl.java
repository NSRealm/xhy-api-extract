package com.declare.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.declare.dao.XhyProjectDeclareRecordDao;
import com.declare.dao.XhyProjectDeclarationDao;
import com.declare.dao.XhyProjectExpertCategoryScoreRecordDao;
import com.declare.dao.XhyProjectExpertScoreCategoryDao;
import com.declare.entity.bo.XhyProjectDeclarationBo;
import com.declare.entity.bo.XhyProjectExpertCategoryScoreRecordBo;
import com.declare.entity.bo.XhyProjectExpertScoreCategoryBo;
import com.declare.entity.po.XhyProjectDeclareRecord;
import com.declare.entity.po.XhyProjectExpertCategoryScoreRecord;
import com.declare.service.ProjectExpertScoreCategoryService;
import com.declare.service.ProjectTypeService;
import com.shy.common.bo.FormPageBo;
import com.shy.common.client.FormClient;
import com.shy.common.client.ProcessClient;
import com.shy.common.exception.BizException;
import com.shy.common.itfc.SortDragEnable;
import com.shy.common.process.ProcessNodeBo;
import com.shy.common.process.enums.ProcessNodeTypeEnum;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.EmptyItemCorrectFormulaUtil;
import com.shy.common.util.ProcessNodeUtils;
import com.shy.common.util.SequenceUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 专家评审打分类别服务实现
 */
@Service
public class ProjectExpertScoreCategoryServiceImpl implements ProjectExpertScoreCategoryService, SortDragEnable {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ProjectExpertScoreCategoryServiceImpl.class);
    @Resource
    private XhyProjectExpertScoreCategoryDao scoreCategoryDao;
    @Resource
    private XhyProjectDeclarationDao projectDeclarationDao;
    @Resource
    private XhyProjectDeclareRecordDao declareRecordDao;
    @Resource
    private XhyProjectExpertCategoryScoreRecordDao scoreRecordDao;
    @Resource
    private ProjectTypeService projectTypeService;
    @Resource
    private FormClient formClient;
    @Resource
    private ProcessClient processClient;

    @Override
    public Long save(XhyProjectExpertScoreCategoryBo categoryBo) {
        // 新增前确认申报属于当前登录协会，避免把类别挂到其他协会的申报上
        assertDeclarationInShId(categoryBo.getShId(), categoryBo.getDeclarationId());
        checkDuplicate(categoryBo);
        Integer maxSort = scoreCategoryDao.getMaxSort(categoryBo.getShId(), categoryBo.getDeclarationId());
        categoryBo.create();
        categoryBo.setSortOrder(maxSort + 1);
        scoreCategoryDao.save(categoryBo);
        return categoryBo.getId();
    }

    @Override
    public void update(XhyProjectExpertScoreCategoryBo categoryBo) {
        // 先按 id 取库中记录校验协会，防止改其他协会的类别
        XhyProjectExpertScoreCategoryBo exist = scoreCategoryDao.findById(categoryBo.getId());
        AssertUtils.error(exist == null || !Objects.equals(exist.getShId(), categoryBo.getShId()), "评审类别不存在或无操作权限");
        // 申报归属同样校验，防止把类别改挂到其他协会的申报
        assertDeclarationInShId(categoryBo.getShId(), categoryBo.getDeclarationId());
        checkDuplicate(categoryBo);
        categoryBo.update();
        scoreCategoryDao.updateById(categoryBo);
    }

    /**
     * 申报必须属于当前登录协会。
     */
    private void assertDeclarationInShId(Integer shId, Long declarationId) {
        XhyProjectDeclarationBo declaration = projectDeclarationDao.findById(declarationId);
        AssertUtils.error(declaration == null || !Objects.equals(declaration.getShId(), shId), "项目申报不存在或无操作权限");
    }

    /**
     * 校验是否已存在相同结果配置项
     */
    private void checkDuplicate(XhyProjectExpertScoreCategoryBo categoryBo) {
        List<XhyProjectExpertScoreCategoryBo> list = list(categoryBo.getShId(), categoryBo.getDeclarationId(), null, null);
        boolean isExist = list.stream().anyMatch(e -> Objects.equals(categoryBo.getName(), e.getName()) && !Objects.equals(categoryBo.getId(), e.getId()));
        AssertUtils.error(isExist, "已存在同名配置项，请勿重复配置！");
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean removeById(Integer shId, Long id) {
        // 删除前按 id 取记录校验协会，防止按 categoryId 删其他协会的数据
        XhyProjectExpertScoreCategoryBo exist = scoreCategoryDao.findById(id);
        AssertUtils.error(exist == null || !Objects.equals(exist.getShId(), shId), "评审类别不存在或无操作权限");
        return scoreCategoryDao.removeById(id);
    }

    @Override
    public List<XhyProjectExpertScoreCategoryBo> list(Integer shId, Long declarationId, Long projectTypeId, Long nodeId) {
        if (nodeId == null || nodeId == 0) {
            return scoreCategoryDao.getByDeclarationId(declarationId);
        }
        ProcessNodeBo nodeBo = processClient.getNodeByNodeId(nodeId);
        if (nodeBo == null) {
            throw new ValidateException("未找到节点信息");
        }
        if (Objects.equals(nodeBo.getType(), ProcessNodeTypeEnum.EXPERT_SIGN.getCode())) {
            List<ProcessNodeBo> nodeBoList = processClient.getNodesByTemplateId(shId, nodeBo.getTemplateId(), null);
            ProcessNodeBo lastCommentNode = ProcessNodeUtils.getLastCommentNode(nodeBoList, nodeId);
            //未找到上一个评审节点，返回空列表
            if (lastCommentNode == null) {
                return Collections.emptyList();
            }
            nodeId = lastCommentNode.getId();
        }
        Long formId = projectTypeService.getFormId(shId, declarationId, nodeId, projectTypeId, true);
        if (formId == null) {
            return scoreCategoryDao.getByDeclarationId(declarationId);
        }
        List<FormPageBo> pageList = formClient.getPageList(shId, formId);
        List<Long> categoryIds = pageList.stream().map(FormPageBo::getScoreCategory).filter(Objects::nonNull).filter(e -> e > 0).distinct().collect(Collectors.toList());
        if (categoryIds.isEmpty()) {
            return Collections.emptyList();
        }
        return scoreCategoryDao.findByIds(shId, declarationId, categoryIds);
    }

    @Override
    public Map<Long, Long> copy(Integer shId, Long sourceDeclarationId, Long newDeclarationId) {
        List<XhyProjectExpertScoreCategoryBo> categories = list(shId, sourceDeclarationId, null, null);
        if (CollUtil.isEmpty(categories)) {
            return Collections.emptyMap();
        }
        Map<Long, Long> categoryIdMap = new HashMap<>(categories.size());
        for (XhyProjectExpertScoreCategoryBo category : categories) {
            Long oldId = category.getId();
            category.setShId(shId);
            category.setDeclarationId(newDeclarationId);
            category.create();
            categoryIdMap.put(oldId, category.getId());
        }
        scoreCategoryDao.batchInsert(categories);
        return categoryIdMap;
    }

    private Map<Long, XhyProjectExpertScoreCategoryBo> getScoreCategoryMap(Integer shId, Long declarationId) {
        if (declarationId == null) {
            return Collections.emptyMap();
        }
        return list(shId, declarationId, null, null).stream().collect(Collectors.toMap(XhyProjectExpertScoreCategoryBo::getId, e -> e));
    }

    @Override
    public BigDecimal upsertCategoryScore(List<FormPageBo> pageAnswers, Long recordId, Long submissionId, Long roundId) {
        XhyProjectDeclareRecord record = declareRecordDao.findById(recordId);
        Map<Long, List<FormPageBo>> scoreCategoryMap = pageAnswers.stream().filter(e -> e.getScoreCategory() != null && e.getScoreCategory() > 0).collect(Collectors.groupingBy(FormPageBo::getScoreCategory));
        if (CollUtil.isEmpty(scoreCategoryMap)) {
            return null;
        }
        Map<Long, XhyProjectExpertScoreCategoryBo> scoreEmptyCorrectMap = getScoreCategoryMap(record.getShId(), record.getDeclarationId());
        BigDecimal score = BigDecimal.ZERO;
        List<XhyProjectExpertCategoryScoreRecordBo> existList = scoreRecordDao.getByRecordIdAndLogId(record.getShId(), recordId, submissionId);
        Map<Long, XhyProjectExpertCategoryScoreRecordBo> existMap = existList.stream().collect(Collectors.toMap(XhyProjectExpertCategoryScoreRecord::getCategoryId, e -> e));
        List<XhyProjectExpertCategoryScoreRecordBo> addRecords = new ArrayList<>();
        List<XhyProjectExpertCategoryScoreRecordBo> updateRecords = new ArrayList<>();
        for (Map.Entry<Long, List<FormPageBo>> entry : scoreCategoryMap.entrySet()) {
            double pageScore = entry.getValue().stream().map(FormPageBo::getScore).reduce(Double::sum).orElse(0.0);
            XhyProjectExpertScoreCategoryBo scoreCategoryBo = scoreEmptyCorrectMap.get(entry.getKey());
            if (scoreCategoryBo == null) {
                throw new BizException("评分模块数据异常！");
            }
            BigDecimal correctScore = new BigDecimal(pageScore);
            //计算空项得分
            BigDecimal emptyParts = null;
            if (scoreCategoryBo.getEmptyItemCorrect() && scoreCategoryBo.getEmptyItemCorrectFormula() != null) {
                emptyParts = EmptyItemCorrectFormulaUtil.calcEmptyParts(entry.getValue());
                correctScore = EmptyItemCorrectFormulaUtil.evaluate(scoreCategoryBo.getEmptyItemCorrectFormula().trim(), new BigDecimal(pageScore), emptyParts);
            }
            //只在总分计算权重分
            score = score.add(correctScore.multiply(scoreCategoryBo.getScoreWeight()));
            XhyProjectExpertCategoryScoreRecordBo scoreRecord = existMap.get(entry.getKey());
            if (scoreRecord == null) {
                scoreRecord = new XhyProjectExpertCategoryScoreRecordBo();
                scoreRecord.setLogId(submissionId);
                scoreRecord.setShId(record.getShId());
                scoreRecord.setRecordId(recordId);
                scoreRecord.setRoundId(roundId);
                scoreRecord.setDeclareId(record.getDeclarationId());
                scoreRecord.setCategoryId(entry.getKey());
                scoreRecord.setId(SequenceUtils.getLongSequence());
                scoreRecord.setActScore(BigDecimal.valueOf(pageScore));
                scoreRecord.setEmptyScore(emptyParts);
                scoreRecord.setFinalScore(correctScore);
                addRecords.add(scoreRecord);
            } else {
                scoreRecord.setActScore(BigDecimal.valueOf(pageScore));
                scoreRecord.setEmptyScore(emptyParts);
                scoreRecord.setFinalScore(correctScore);
                updateRecords.add(scoreRecord);
            }
        }
        if (!addRecords.isEmpty()) {
            scoreRecordDao.batchInsert(addRecords);
        }
        if (!updateRecords.isEmpty()) {
            scoreRecordDao.batchUpdate(updateRecords);
        }
        return score;
    }

    @Override
    public List<XhyProjectExpertCategoryScoreRecordBo> getCategoryScoreRecordByRecordIds(Integer shId, List<Long> recordIds) {
        if (recordIds.isEmpty()) {
            return Collections.emptyList();
        }
        return scoreRecordDao.getCategoryScoreRecordByRecordIds(shId, recordIds);
    }

    @Override
    public void removeByLogId(Integer shId, Long submissionId) {
        LambdaQueryWrapper<XhyProjectExpertCategoryScoreRecord> queryWrapper = scoreRecordDao.getLambdaQueryWrapper();
        queryWrapper.eq(XhyProjectExpertCategoryScoreRecord::getShId, shId).eq(XhyProjectExpertCategoryScoreRecord::getLogId, submissionId);
        scoreRecordDao.remove(queryWrapper);
    }

    @Override
    public Map<Long, List<XhyProjectExpertCategoryScoreRecordBo>> getCategoryScoreRecordBySubmissionIds(Integer shId, List<Long> submissionIds) {
        if (CollUtil.isEmpty(submissionIds)) {
            return new HashMap<>(0);
        }
        LambdaQueryWrapper<XhyProjectExpertCategoryScoreRecord> queryWrapper = scoreRecordDao.getLambdaQueryWrapper();
        queryWrapper.eq(XhyProjectExpertCategoryScoreRecord::getShId, shId).in(XhyProjectExpertCategoryScoreRecord::getLogId, submissionIds);
        return scoreRecordDao.selectList(queryWrapper).stream().collect(Collectors.groupingBy(XhyProjectExpertCategoryScoreRecord::getLogId));
    }

    @Override
    public void move(Integer shId, Long id, Integer sortOrder) {
        XhyProjectExpertScoreCategoryBo scoreCategoryBo = scoreCategoryDao.findById(id);
        List<XhyProjectExpertScoreCategoryBo> categoryBoList = list(shId, scoreCategoryBo.getDeclarationId(), null, null);
        arrangeSort(categoryBoList, sortOrder, id);
        scoreCategoryDao.batchUpdate(categoryBoList);
    }
}
