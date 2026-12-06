package com.declare.dao;

import com.declare.entity.bo.XhyProjectDeclareRecordBo;
import com.declare.entity.common.XhyBaseDao;
import com.declare.entity.common.XhyPage;
import com.declare.entity.dto.CompanySummaryQueryDto;
import com.declare.entity.dto.RecordSearchDto;
import com.declare.entity.dto.MmsDeclareRecordSearchDto;
import com.declare.entity.po.XhyProjectDeclareRecord;
import com.declare.entity.vo.CompanySummaryRowVo;
import com.declare.entity.vo.CompanySummaryStatVo;
import com.declare.entity.vo.ProjectDeclarationCommitCountVo;

import java.util.List;

/**
 * <p>
 * 项目申报记录表 服务类
 * </p>
 *
 * @author
 * @since 2024-02-01
 */
public interface XhyProjectDeclareRecordDao extends XhyBaseDao<XhyProjectDeclareRecord, XhyProjectDeclareRecordBo> {

    List<ProjectDeclarationCommitCountVo> getCommitCount(Integer shId, List<Long> decIds, Long userId);

    List<ProjectDeclarationCommitCountVo> getSubmittedCount(Integer shId, List<Long> decIds, List<Long> userIds);

    List<ProjectDeclarationCommitCountVo> getDraftCount(Integer shId, List<Long> decIds, List<Long> userIds);

    List<ProjectDeclarationCommitCountVo> getAllRecordCount(Integer shId, List<Long> decIds, List<Long> userIds);

    boolean checkProjectName(Integer shId, Long declarationId, String projectName, Long recordId);

    XhyPage<XhyProjectDeclareRecordBo> getRecordPage(RecordSearchDto recordSearchDto);

    /**
     * 按申报记录列表相同条件与排序返回 id 列表（轻量查询，不含分页）
     */
    List<Long> selectRecordIdsInListOrder(RecordSearchDto recordSearchDto);

    List<XhyProjectDeclareRecordBo> getRecordList(RecordSearchDto recordSearchDto);

    List<XhyProjectDeclareRecordBo> findByDeclarationId(Integer shId, Long declarationId, List<Long> recordIds);

    XhyPage<XhyProjectDeclareRecordBo> findByDeclarationId(Integer shId, List<Long> recordIds, String title, Integer page, Integer size);

    List<XhyProjectDeclareRecordBo> findByRecordIds(Integer shId, List<Long> recordIds);

    XhyPage<XhyProjectDeclareRecordBo> findByProjectName(Integer shId, String projectName, Integer type, Integer page, Integer size);

    Long checkUserSubmit(Integer shId, Long declarationId, Long userId, Long recordId, Long memberId);

    List<XhyProjectDeclareRecordBo> findHasRecordNos(Integer shId, Long declarationId);

    void updateSingleColumnById(Integer shId, String tableName, String columnName, Long recordId, String answer);

    Integer getCountByRecordIds(Integer shId, List<Long> recordIds);

    XhyPage<XhyProjectDeclareRecordBo> getUserCommitList(Integer shId, List<Long> userIds, Long declareId, String keyword, Integer page, Integer size);

    XhyPage<XhyProjectDeclareRecordBo> getMmsUserCommitList(Integer shId, List<Long> userIds, MmsDeclareRecordSearchDto searchDto, Integer page, Integer size);

    /** 按 MMS 列表筛选与排序只返回记录 ID，供大数据量异步导出使用。 */
    List<Long> getMmsUserCommitRecordIds(Integer shId, List<Long> userIds, MmsDeclareRecordSearchDto searchDto);

    /** 按 MMS 记录列表同一套筛选计数，供「我要申报」卡片与点进去的列表总数对齐。 */
    int countMmsUserCommit(Integer shId, List<Long> userIds, MmsDeclareRecordSearchDto searchDto);

    XhyPage<XhyProjectDeclareRecordBo> getRecordPage(Integer shId, List<Long> recordIds, Long declarationId, String title, Integer pageNum, Integer pageSize);

    List<XhyProjectDeclareRecordBo> getEffectiveRecords(Integer shId, Long declareId);

    /**
     * 指定申报活动下状态为「草稿」的记录数量（不含已删除）。
     */
    int countDraftRecords(Integer shId, Long declareId);

    /**
     * 指定申报活动下的草稿记录分页（不含已删除），供秘书处联系未提交申报人。
     */
    XhyPage<XhyProjectDeclareRecordBo> getDraftRecordPage(Integer shId, Long declareId, Integer page, Integer size);

    XhyPage<XhyProjectDeclareRecordBo> getByProcessIds(Integer shId, List<Long> processIds, String title, Long declarationId, Integer pageNum, Integer pageSize);

    XhyProjectDeclareRecordBo getByProcessId(Integer shId, Long processId);

    /**
     * 查询某人在指定申报活动下最近一次有效申报记录（排除草稿与已撤回）。
     * 小程序申报详情页据此展示底部按钮状态，不能把草稿/已撤回当成「已提交」。
     */
    XhyProjectDeclareRecordBo findLatestUserRecord(Integer shId, Long declarationId, Long userId);

    List<XhyProjectDeclareRecordBo> getByProcessIds(Integer shId, List<Long> processIds);

    List<Long> searchProcessIdsByApplySubject(Integer shId, String applySubject);

    /**
     * 查询有效申报记录id（仅返回id，避免回表加载整记录）。
     */
    List<Long> getValidRecordIds(Integer shId, List<Long> recordIds);

    List<XhyProjectDeclareRecordBo> getRefSubRecordList(Integer shId, Long recordId);

    /**
     * 按主申报记录 id 批量查询已合并的辅申报记录（列表回填用，避免逐条查询）
     */
    List<XhyProjectDeclareRecordBo> getByRefIds(Integer shId, List<Long> refIds);

    /**
     * 把指定主申报名下的辅申报关联批量置空（删除主申报前解绑，避免悬空 ref_id）
     */
    void clearRefIdByRefIds(Integer shId, Long refId);

    /**
     * 仅当记录尚未被合并（ref_id 为空或 <= 0）时写入关联，用于并发合并兜底
     *
     * @return 是否更新成功；false 表示记录已被其他操作合并
     */
    boolean setRefIdIfEmpty(Integer shId, Long recordId, Long refId);

    /**
     * 取消单条记录的合并关系（只更新 ref_id，避免整行回写覆盖并发修改）
     */
    void clearRefId(Integer shId, Long recordId);

    boolean updateStatusWhenNotFinish(Long recordId, Integer status);

    List<XhyProjectDeclareRecordBo> getByDeclareIdAndTitle(Integer shId, Long declarationId, String title);

    boolean updateResultType(List<Long> recordIds, Long typeId);

    void deleteByDeclareId(Integer shId, Long declarationId);

    /**
     * 单位审核汇总表看板：按申报记录审核单位分组分页（数据库分页，不做内存分页）
     */
    XhyPage<CompanySummaryRowVo> selectCompanySummaryPage(XhyPage<CompanySummaryRowVo> page, CompanySummaryQueryDto query);

    /**
     * 单位审核汇总表看板统计（全量口径）
     */
    CompanySummaryStatVo countCompanySummaryStat(CompanySummaryQueryDto query);
}
