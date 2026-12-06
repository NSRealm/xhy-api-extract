package com.declare.dao.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.declare.dao.XhyProjectDeclareRecordDao;
import com.declare.entity.bo.XhyProjectDeclareRecordBo;
import com.declare.entity.common.XhyBaseDaoImpl;
import com.declare.entity.common.XhyPage;
import com.declare.entity.dto.CompanySummaryQueryDto;
import com.declare.entity.dto.RecordSearchDto;
import com.declare.entity.dto.MmsDeclareRecordSearchDto;
import com.declare.enums.MmsDeclareRecordCategoryEnum;
import com.declare.entity.po.XhyProjectDeclareRecord;
import com.declare.entity.vo.CompanySummaryRowVo;
import com.declare.entity.vo.CompanySummaryStatVo;
import com.declare.entity.vo.ProjectDeclarationCommitCountVo;
import com.declare.mapper.XhyProjectDeclareRecordMapper;
import com.google.common.collect.Lists;
import com.shy.common.enums.DeclareRecordStageStatusEnum;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.BatchExecutor;
import com.shy.common.util.CallerStackUtil;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 项目申报记录表 服务实现类
 * </p>
 *
 * @author
 * @since 2024-02-01
 */
@Service
public class XhyProjectDeclareRecordDaoImpl extends XhyBaseDaoImpl<XhyProjectDeclareRecordMapper, XhyProjectDeclareRecord, XhyProjectDeclareRecordBo> implements XhyProjectDeclareRecordDao {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(XhyProjectDeclareRecordDaoImpl.class);
    @Resource
    private XhyProjectDeclareRecordMapper projectDeclareRecordMapper;

    @Override
    public List<ProjectDeclarationCommitCountVo> getCommitCount(Integer shId, List<Long> decIds, Long userId) {
        return projectDeclareRecordMapper.getCommitCount(shId, decIds, userId);
    }

    @Override
    public List<ProjectDeclarationCommitCountVo> getSubmittedCount(Integer shId, List<Long> decIds, List<Long> userIds) {
        return projectDeclareRecordMapper.getSubmittedCount(shId, decIds, userIds);
    }

    @Override
    public List<ProjectDeclarationCommitCountVo> getDraftCount(Integer shId, List<Long> decIds, List<Long> userIds) {
        return projectDeclareRecordMapper.getDraftCount(shId, decIds, userIds);
    }

    @Override
    public List<ProjectDeclarationCommitCountVo> getAllRecordCount(Integer shId, List<Long> decIds, List<Long> userIds) {
        return projectDeclareRecordMapper.getAllRecordCount(shId, decIds, userIds);
    }

    @Override
    public boolean checkProjectName(Integer shId, Long declarationId, String projectName, Long recordId) {
        LambdaQueryWrapper<XhyProjectDeclareRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyProjectDeclareRecord::getShId, shId).eq(XhyProjectDeclareRecord::getDeleted, 0).eq(XhyProjectDeclareRecord::getDeclarationId, declarationId).eq(XhyProjectDeclareRecord::getProjectName, projectName).ne(XhyProjectDeclareRecord::getStatus, DeclareRecordStageStatusEnum.DRAFT.getValue()).ne(XhyProjectDeclareRecord::getStatus, DeclareRecordStageStatusEnum.REVOKE.getValue());
        if (recordId != null) {
            wrapper.ne(XhyProjectDeclareRecord::getId, recordId);
        }
        return this.count(wrapper) > 0;
    }

    @Override
    public XhyPage<XhyProjectDeclareRecordBo> getRecordPage(RecordSearchDto recordSearchDto) {
        return projectDeclareRecordMapper.selectRecordPage(new XhyPage<>(recordSearchDto.getPage(), recordSearchDto.getSize()), recordSearchDto);
    }

    @Override
    public List<Long> selectRecordIdsInListOrder(RecordSearchDto recordSearchDto) {
        return projectDeclareRecordMapper.selectRecordIdsInListOrder(recordSearchDto);
    }

    @Override
    public List<XhyProjectDeclareRecordBo> getRecordList(RecordSearchDto recordSearchDto) {
        recordSearchDto.setPage(1);
        recordSearchDto.setSize(Integer.MAX_VALUE);
        XhyPage<XhyProjectDeclareRecordBo> recordPage = getRecordPage(recordSearchDto);
        return recordPage.getRecords();
    }

    @Override
    public List<XhyProjectDeclareRecordBo> findByDeclarationId(Integer shId, Long declarationId, List<Long> recordIds) {
        LambdaQueryWrapper<XhyProjectDeclareRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(XhyProjectDeclareRecord::getDeclareTime).eq(XhyProjectDeclareRecord::getShId, shId).eq(XhyProjectDeclareRecord::getDeclarationId, declarationId).notIn(XhyProjectDeclareRecord::getStatus, Lists.newArrayList(DeclareRecordStageStatusEnum.DRAFT.getValue(), DeclareRecordStageStatusEnum.REVOKE.getValue()));
        if (CollUtil.isNotEmpty(recordIds)) {
            wrapper.in(XhyProjectDeclareRecord::getId, recordIds);
        }
        return this.selectList(wrapper);
    }

    @Override
    public XhyPage<XhyProjectDeclareRecordBo> findByDeclarationId(Integer shId, List<Long> recordIds, String title, Integer page, Integer size) {
        LambdaQueryWrapper<XhyProjectDeclareRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyProjectDeclareRecord::getShId, shId).notIn(XhyProjectDeclareRecord::getStatus, Lists.newArrayList(DeclareRecordStageStatusEnum.DRAFT.getValue(), DeclareRecordStageStatusEnum.REVOKE.getValue()));
        if (CollUtil.isNotEmpty(recordIds)) {
            wrapper.in(XhyProjectDeclareRecord::getId, recordIds);
        }
        if (CommonUtil.isNotBlank(title)) {
            wrapper.and(w -> w.or().like(XhyProjectDeclareRecord::getProjectName, title).or().like(XhyProjectDeclareRecord::getDeclarer, title));
        }
        wrapper.orderByDesc(XhyProjectDeclareRecord::getDeclareTime);
        return this.selectPage(page, size, wrapper);
    }

    @Override
    public List<XhyProjectDeclareRecordBo> findByRecordIds(Integer shId, List<Long> recordIds) {
        if (CollUtil.isEmpty(recordIds)) {
            return new ArrayList<>(0);
        }
        return BatchExecutor.batch(log, recordIds, CallerStackUtil.DEFAULT_BATCH_SIZE, batch -> {
            LambdaQueryWrapper<XhyProjectDeclareRecord> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(XhyProjectDeclareRecord::getShId, shId).in(XhyProjectDeclareRecord::getId, batch);
            return this.selectList(wrapper);
        });
    }

    @Override
    public XhyPage<XhyProjectDeclareRecordBo> findByProjectName(Integer shId, String projectName, Integer type, Integer page, Integer size) {
        LambdaQueryWrapper<XhyProjectDeclareRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyProjectDeclareRecord::getShId, shId).like(XhyProjectDeclareRecord::getProjectName, projectName);
        if (type != null && type != 0) {
            wrapper.eq(XhyProjectDeclareRecord::getDeclarationSubject, type);
        }
        return this.selectPage(page, size, wrapper);
    }

    @Override
    public Long checkUserSubmit(Integer shId, Long declarationId, Long userId, Long recordId, Long memberId) {
        LambdaQueryWrapper<XhyProjectDeclareRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyProjectDeclareRecord::getShId, shId).eq(XhyProjectDeclareRecord::getDeclarationId, declarationId).eq(XhyProjectDeclareRecord::getDeleted, 0).notIn(XhyProjectDeclareRecord::getStatus, DeclareRecordStageStatusEnum.DRAFT.getValue(), DeclareRecordStageStatusEnum.REVOKE.getValue());
        if (recordId != null) {
            wrapper.ne(XhyProjectDeclareRecord::getId, recordId);
        }
        if (memberId != null && memberId > 0) {
            wrapper.eq(XhyProjectDeclareRecord::getMemberId, memberId);
        } else {
            wrapper.eq(XhyProjectDeclareRecord::getUserId, userId);
        }
        return this.count(wrapper);
    }

    @Override
    public List<XhyProjectDeclareRecordBo> findHasRecordNos(Integer shId, Long declarationId) {
        LambdaQueryWrapper<XhyProjectDeclareRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyProjectDeclareRecord::getShId, shId).eq(XhyProjectDeclareRecord::getDeleted, 0).eq(XhyProjectDeclareRecord::getDeclarationId, declarationId).isNotNull(XhyProjectDeclareRecord::getRecordNo);
        return this.selectList(wrapper);
    }

    @Override
    public void updateSingleColumnById(Integer shId, String tableName, String columnName, Long recordId, String answer) {
        projectDeclareRecordMapper.updateSingleColumnById(shId, tableName, columnName, recordId, answer);
    }

    @Override
    public Integer getCountByRecordIds(Integer shId, List<Long> recordIds) {
        if (recordIds.isEmpty()) {
            return 0;
        }
        LambdaQueryWrapper<XhyProjectDeclareRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyProjectDeclareRecord::getShId, shId).in(XhyProjectDeclareRecord::getId, recordIds).notIn(XhyProjectDeclareRecord::getStatus, Lists.newArrayList(DeclareRecordStageStatusEnum.DRAFT.getValue(), DeclareRecordStageStatusEnum.REVOKE.getValue()));
        return (int) this.count(wrapper);
    }

    @Override
    public XhyPage<XhyProjectDeclareRecordBo> getUserCommitList(Integer shId, List<Long> userIds, Long declareId, String keyword, Integer page, Integer size) {
        LambdaQueryWrapper<XhyProjectDeclareRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyProjectDeclareRecord::getShId, shId).eq(XhyProjectDeclareRecord::getDeleted, 0);
        if (CollUtil.isNotEmpty(userIds)) {
            wrapper.in(XhyProjectDeclareRecord::getUserId, userIds);
        }
        buildTitleSearchWrapper(keyword, declareId, wrapper);
        wrapper.orderByDesc(XhyProjectDeclareRecord::getCreateTime);
        return this.selectPage(page, size, wrapper);
    }

    @Override
    public XhyPage<XhyProjectDeclareRecordBo> getMmsUserCommitList(Integer shId, List<Long> userIds, MmsDeclareRecordSearchDto searchDto, Integer page, Integer size) {
        LambdaQueryWrapper<XhyProjectDeclareRecord> wrapper = buildMmsUserCommitWrapper(shId, userIds, searchDto);
        // 排序只给列表用，计数不带 ORDER BY。
        wrapper.orderByDesc(XhyProjectDeclareRecord::getCreateTime);
        return this.selectPage(page, size, wrapper);
    }

    @Override
    public List<Long> getMmsUserCommitRecordIds(Integer shId, List<Long> userIds, MmsDeclareRecordSearchDto searchDto) {
        LambdaQueryWrapper<XhyProjectDeclareRecord> wrapper = buildMmsUserCommitWrapper(shId, userIds, searchDto);
        wrapper.select(XhyProjectDeclareRecord::getId);
        wrapper.orderByDesc(XhyProjectDeclareRecord::getCreateTime);
        // 导出只需要有序 ID，避免先把完整记录、流程和表单答案全部装入内存。
        return this.listObjs(wrapper).stream().map(e -> ((Number) e).longValue()).collect(Collectors.toList());
    }

    @Override
    public int countMmsUserCommit(Integer shId, List<Long> userIds, MmsDeclareRecordSearchDto searchDto) {
        // 与列表、导出共用筛选条件，卡片总数才不会和点进去的默认列表分叉。
        return (int) this.count(buildMmsUserCommitWrapper(shId, userIds, searchDto));
    }

    private LambdaQueryWrapper<XhyProjectDeclareRecord> buildMmsUserCommitWrapper(Integer shId, List<Long> userIds, MmsDeclareRecordSearchDto searchDto) {
        LambdaQueryWrapper<XhyProjectDeclareRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyProjectDeclareRecord::getShId, shId).eq(XhyProjectDeclareRecord::getDeleted, 0);
        if (CollUtil.isNotEmpty(userIds)) {
            wrapper.in(XhyProjectDeclareRecord::getUserId, userIds);
        }
        // 项目条件统一由下方 buildTitleSearchWrapper 添加，避免重复拼接同一等值条件。
        if (searchDto.getRecordCategory() == MmsDeclareRecordCategoryEnum.DRAFT) {
            wrapper.eq(XhyProjectDeclareRecord::getStatus, -99);
        } else if (searchDto.getRecordCategory() == MmsDeclareRecordCategoryEnum.SUBMITTED) {
            wrapper.ne(XhyProjectDeclareRecord::getStatus, -99);
        }
        if (searchDto.getProjectTypeId() != null) {
            wrapper.eq(XhyProjectDeclareRecord::getProjectTypeId, searchDto.getProjectTypeId());
        }
        if (searchDto.getStartTime() != null) {
            wrapper.ge(XhyProjectDeclareRecord::getDeclareTime, searchDto.getStartTime());
        }
        if (searchDto.getEndTime() != null) {
            wrapper.lt(XhyProjectDeclareRecord::getDeclareTime, searchDto.getEndTime());
        }
        buildTitleSearchWrapper(searchDto.getKeyword(), searchDto.getDeclarationId(), wrapper);
        return wrapper;
    }

    @Override
    public XhyPage<XhyProjectDeclareRecordBo> getRecordPage(Integer shId, List<Long> recordIds, Long declarationId, String title, Integer pageNum, Integer pageSize) {
        LambdaQueryWrapper<XhyProjectDeclareRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyProjectDeclareRecord::getShId, shId).in(XhyProjectDeclareRecord::getId, recordIds).eq(XhyProjectDeclareRecord::getDeleted, 0).orderByDesc(XhyProjectDeclareRecord::getCreateTime);
        buildTitleSearchWrapper(title, declarationId, wrapper);
        return this.selectPage(pageNum, pageSize, wrapper);
    }

    @Override
    public List<XhyProjectDeclareRecordBo> getEffectiveRecords(Integer shId, Long declareId) {
        LambdaQueryWrapper<XhyProjectDeclareRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyProjectDeclareRecord::getShId, shId).eq(XhyProjectDeclareRecord::getDeleted, 0).eq(XhyProjectDeclareRecord::getDeclarationId, declareId).ne(XhyProjectDeclareRecord::getStatus, DeclareRecordStageStatusEnum.DRAFT.getValue()).ne(XhyProjectDeclareRecord::getStatus, DeclareRecordStageStatusEnum.REVOKE.getValue());
        return this.selectList(wrapper);
    }

    @Override
    public int countDraftRecords(Integer shId, Long declareId) {
        return (int) this.count(buildDraftRecordWrapper(shId, declareId));
    }

    @Override
    public XhyPage<XhyProjectDeclareRecordBo> getDraftRecordPage(Integer shId, Long declareId, Integer page, Integer size) {
        LambdaQueryWrapper<XhyProjectDeclareRecord> wrapper = buildDraftRecordWrapper(shId, declareId);
        // 最近保存的草稿排前面，方便秘书处优先联系仍在填写的人
        wrapper.orderByDesc(XhyProjectDeclareRecord::getUpdateTime).orderByDesc(XhyProjectDeclareRecord::getId);
        return selectPage(page, size, wrapper);
    }

    /**
     * 草稿记录公共条件：本协会、本申报活动、未删除、状态为草稿。
     */
    private LambdaQueryWrapper<XhyProjectDeclareRecord> buildDraftRecordWrapper(Integer shId, Long declareId) {
        return getLambdaQueryWrapper().eq(XhyProjectDeclareRecord::getShId, shId).eq(XhyProjectDeclareRecord::getDeleted, 0).eq(XhyProjectDeclareRecord::getDeclarationId, declareId).eq(XhyProjectDeclareRecord::getStatus, DeclareRecordStageStatusEnum.DRAFT.getValue());
    }

    @Override
    public XhyPage<XhyProjectDeclareRecordBo> getByProcessIds(Integer shId, List<Long> processIds, String title, Long declarationId, Integer pageNum, Integer pageSize) {
        if (processIds.isEmpty()) {
            return XhyPage.empty();
        }
        LambdaQueryWrapper<XhyProjectDeclareRecord> wrapper = getLambdaQueryWrapper().eq(XhyProjectDeclareRecord::getShId, shId).in(XhyProjectDeclareRecord::getProcessId, processIds).eq(XhyProjectDeclareRecord::getDeleted, 0);
        buildTitleSearchWrapper(title, declarationId, wrapper);
        wrapper.orderByDesc(XhyProjectDeclareRecord::getDeclareTime);
        return selectPage(pageNum, pageSize, wrapper);
    }

    @Override
    public XhyProjectDeclareRecordBo getByProcessId(Integer shId, Long processId) {
        LambdaQueryWrapper<XhyProjectDeclareRecord> wrapper = getLambdaQueryWrapper().eq(XhyProjectDeclareRecord::getShId, shId).eq(XhyProjectDeclareRecord::getProcessId, processId).eq(XhyProjectDeclareRecord::getDeleted, 0);
        return selectLimitOne(wrapper);
    }

    @Override
    public XhyProjectDeclareRecordBo findLatestUserRecord(Integer shId, Long declarationId, Long userId) {
        // 草稿（未提交）与已撤回都不算「提交过」，详情页不该据此展示审核中/查看退回等状态
        LambdaQueryWrapper<XhyProjectDeclareRecord> wrapper = getLambdaQueryWrapper().eq(XhyProjectDeclareRecord::getShId, shId).eq(XhyProjectDeclareRecord::getDeclarationId, declarationId).eq(XhyProjectDeclareRecord::getUserId, userId).eq(XhyProjectDeclareRecord::getDeleted, 0).notIn(XhyProjectDeclareRecord::getStatus, Lists.newArrayList(DeclareRecordStageStatusEnum.DRAFT.getValue(), DeclareRecordStageStatusEnum.REVOKE.getValue())).orderByDesc(XhyProjectDeclareRecord::getCreateTime).orderByDesc(XhyProjectDeclareRecord::getId);
        return selectLimitOne(wrapper);
    }

    @Override
    public List<XhyProjectDeclareRecordBo> getByProcessIds(Integer shId, List<Long> processIds) {
        LambdaQueryWrapper<XhyProjectDeclareRecord> wrapper = getLambdaQueryWrapper().eq(XhyProjectDeclareRecord::getShId, shId).in(XhyProjectDeclareRecord::getProcessId, processIds).eq(XhyProjectDeclareRecord::getDeleted, 0);
        return selectList(wrapper);
    }

    @Override
    public List<Long> searchProcessIdsByApplySubject(Integer shId, String applySubject) {
        return projectDeclareRecordMapper.searchProcessIdsByApplySubject(shId, applySubject);
    }

    @Override
    public List<Long> getValidRecordIds(Integer shId, List<Long> recordIds) {
        if (CollUtil.isEmpty(recordIds)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<XhyProjectDeclareRecord> wrapper = getLambdaQueryWrapper().select(XhyProjectDeclareRecord::getId).eq(XhyProjectDeclareRecord::getShId, shId).eq(XhyProjectDeclareRecord::getDeleted, 0).in(XhyProjectDeclareRecord::getId, recordIds).notIn(XhyProjectDeclareRecord::getStatus, Lists.newArrayList(DeclareRecordStageStatusEnum.DRAFT.getValue(), DeclareRecordStageStatusEnum.REVOKE.getValue()));
        return baseMapper.selectObjs(wrapper).stream().filter(Objects::nonNull).map(e -> (Long) e).collect(Collectors.toList());
    }

    private void buildTitleSearchWrapper(String title, Long declarationId, LambdaQueryWrapper<XhyProjectDeclareRecord> wrapper) {
        if (CommonUtil.isNotBlank(title)) {
            wrapper.and(w -> w.or().like(XhyProjectDeclareRecord::getProjectName, title).or().like(XhyProjectDeclareRecord::getDeclarer, title));
        }
        if (declarationId != null) {
            wrapper.eq(XhyProjectDeclareRecord::getDeclarationId, declarationId);
        }
    }

    /**
     * 获取关联的子申报记录
     */
    @Override
    public List<XhyProjectDeclareRecordBo> getRefSubRecordList(Integer shId, Long recordId) {
        LambdaQueryWrapper<XhyProjectDeclareRecord> wrapper = getLambdaQueryWrapper().eq(XhyProjectDeclareRecord::getShId, shId).eq(XhyProjectDeclareRecord::getRefId, recordId).eq(XhyProjectDeclareRecord::getDeleted, 0);
        return selectList(wrapper);
    }

    @Override
    public List<XhyProjectDeclareRecordBo> getByRefIds(Integer shId, List<Long> refIds) {
        if (CollUtil.isEmpty(refIds)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<XhyProjectDeclareRecord> wrapper = 
        // 按主键排序，保证同一次合并关系在列表弹窗里的展示顺序稳定
        getLambdaQueryWrapper().eq(XhyProjectDeclareRecord::getShId, shId).in(XhyProjectDeclareRecord::getRefId, refIds).eq(XhyProjectDeclareRecord::getDeleted, 0).orderByAsc(XhyProjectDeclareRecord::getId);
        return selectList(wrapper);
    }

    @Override
    public void clearRefIdByRefIds(Integer shId, Long refId) {
        if (refId == null) {
            return;
        }
        LambdaUpdateWrapper<XhyProjectDeclareRecord> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(XhyProjectDeclareRecord::getShId, shId).eq(XhyProjectDeclareRecord::getRefId, refId).eq(XhyProjectDeclareRecord::getDeleted, 0).set(XhyProjectDeclareRecord::getRefId, 0L);
        update(wrapper);
    }

    @Override
    public boolean setRefIdIfEmpty(Integer shId, Long recordId, Long refId) {
        LambdaUpdateWrapper<XhyProjectDeclareRecord> wrapper = new LambdaUpdateWrapper<>();
        // 条件里显式判断 ref_id 为空/0，两个操作员同时提交时只有一次能成功，避免重复挂接
        wrapper.eq(XhyProjectDeclareRecord::getId, recordId).eq(XhyProjectDeclareRecord::getShId, shId).eq(XhyProjectDeclareRecord::getDeleted, 0).and(w -> w.isNull(XhyProjectDeclareRecord::getRefId).or().le(XhyProjectDeclareRecord::getRefId, 0L)).set(XhyProjectDeclareRecord::getRefId, refId);
        return update(wrapper);
    }

    @Override
    public void clearRefId(Integer shId, Long recordId) {
        if (recordId == null) {
            return;
        }
        LambdaUpdateWrapper<XhyProjectDeclareRecord> wrapper = new LambdaUpdateWrapper<>();
        // 只更新 ref_id，避免整行回写把并发提交的审核状态等字段覆盖回旧值
        wrapper.eq(XhyProjectDeclareRecord::getId, recordId).eq(XhyProjectDeclareRecord::getShId, shId).eq(XhyProjectDeclareRecord::getDeleted, 0).set(XhyProjectDeclareRecord::getRefId, 0L);
        update(wrapper);
    }

    /**
     * 更新申报状态 仅当申报状态不为终态时才进行更新
     */
    @Override
    public boolean updateStatusWhenNotFinish(Long recordId, Integer status) {
        LambdaUpdateWrapper<XhyProjectDeclareRecord> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(XhyProjectDeclareRecord::getId, recordId).eq(XhyProjectDeclareRecord::getDeleted, 0).notIn(XhyProjectDeclareRecord::getStatus, Arrays.asList(DeclareRecordStageStatusEnum.APPROVED.getValue(), DeclareRecordStageStatusEnum.STOP.getValue(), DeclareRecordStageStatusEnum.REVIEW_FAILED.getValue(), DeclareRecordStageStatusEnum.DECLINED.getValue()));
        wrapper.set(XhyProjectDeclareRecord::getStatus, status);
        return update(wrapper);
    }

    @Override
    public List<XhyProjectDeclareRecordBo> getByDeclareIdAndTitle(Integer shId, Long declarationId, String title) {
        LambdaQueryWrapper<XhyProjectDeclareRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyProjectDeclareRecord::getShId, shId).eq(XhyProjectDeclareRecord::getDeleted, 0);
        buildTitleSearchWrapper(title, declarationId, wrapper);
        wrapper.orderByDesc(XhyProjectDeclareRecord::getCreateTime);
        return this.selectList(wrapper);
    }

    @Override
    public boolean updateResultType(List<Long> recordIds, Long typeId) {
        LambdaQueryWrapper<XhyProjectDeclareRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(XhyProjectDeclareRecord::getId, recordIds).eq(XhyProjectDeclareRecord::getDeleted, 0);
        XhyProjectDeclareRecord record = new XhyProjectDeclareRecordBo();
        record.setResultTypeId(typeId);
        return update(record, wrapper);
    }

    @Override
    public void deleteByDeclareId(Integer shId, Long declarationId) {
        LambdaQueryWrapper<XhyProjectDeclareRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyProjectDeclareRecord::getShId, shId).eq(XhyProjectDeclareRecord::getDeclarationId, declarationId);
        remove(wrapper);
    }

    @Override
    public XhyPage<CompanySummaryRowVo> selectCompanySummaryPage(XhyPage<CompanySummaryRowVo> page, CompanySummaryQueryDto query) {
        return projectDeclareRecordMapper.selectCompanySummaryPage(page, query);
    }

    @Override
    public CompanySummaryStatVo countCompanySummaryStat(CompanySummaryQueryDto query) {
        return projectDeclareRecordMapper.countCompanySummaryStat(query);
    }
}
