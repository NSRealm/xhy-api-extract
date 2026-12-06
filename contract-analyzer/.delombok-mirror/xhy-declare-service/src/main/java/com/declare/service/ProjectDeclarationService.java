package com.declare.service;

import com.declare.entity.bo.*;
import com.declare.entity.common.XhyPage;
import com.declare.entity.dto.DeclareRecordInfoDto;
import com.declare.entity.dto.ExpertCommentDetailDto;
import com.declare.entity.dto.ExpertSubmitDto;
import com.declare.entity.dto.RecordSearchDto;
import com.declare.entity.dto.MmsDeclareRecordSearchDto;
import com.declare.entity.dto.MmsDeclareRecordExportDto;
import com.declare.entity.vo.DeclareDraftRecordVo;
import com.declare.entity.vo.DeclareResultMessageReqVo;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.FormPageBo;
import com.shy.common.dto.ExpertReviewSubmitResult;
import com.shy.common.dto.InquiryNodeDto;
import com.shy.common.dto.PageResult;
import com.shy.common.dto.SingleFieldAnswer;
import com.shy.common.dto.export.DeclareApplyExportDto;
import com.shy.common.dto.export.ExportMetaDto;
import com.shy.common.process.ProcessLogBo;
import com.shy.common.process.ProcessUserBo;
import com.shy.common.process.dto.ProcessAuditDto;
import com.shy.common.vo.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.List;
import java.util.Map;

public interface ProjectDeclarationService {

    XhyPage<XhyProjectDeclarationBo> getList(Integer shId, String title, Boolean publishStatus, Integer page, Integer size, boolean isConsole, Boolean isMember, Integer branchId, HttpServletRequest request);

    XhyProjectDeclarationBo getDetail(Long id);

    /**
     * 统计某协会下「管理部门 = deptId」的未删除申报条数（含已下线申报），供部门删除前校验引用。
     * 只读计数；com.declare 不在数据源路由切面范围内，实际走主库（删前校验读主库可避免主从延迟误判）。
     */
    Long countByManageDept(Integer shId, Long deptId);

    /** 控制台按申报编号校验收属：登录协会必须有效（shId > 0），不存在、跨协会、不属于当前分支按无权限拒绝；总会不限分支。 */
    void checkDeclarationBranch(Long declarationId, XhyPrincipal principal);

    /** 校验项目归属并取得 MMS 导出任务名，默认名称包含项目标题。 */
    String getMmsRecordExportTitle(Integer shId, MmsDeclareRecordExportDto dto);

    void create(XhyProjectDeclarationBo declaration);

    void update(XhyProjectDeclarationBo declaration);

    void copy(Integer shId, Long declarationId, String title);

    ProcessUserBo commitRecord(XhyProjectDeclareRecordBo record, XhyPrincipal principal);

    /**
     * 按申报编号规则为记录补号：已有号直接返回；无号才取号。
     *
     * @param shId          登录协会（监听器传记录自身 shId）；与记录 sh_id 不一致视为不存在
     * @param throwIfNoRule true=未配规则抛错（详情点生成）；false=未配规则保持空号（提交后监听）
     */
    String updateRecordNoIfAbsent(Integer shId, Long recordId, boolean throwIfNoRule);

    List<XhyProjectDeclareRecordBo> getRecordList(RecordSearchDto recordSearchDto);

    XhyPage<XhyProjectDeclareRecordBo> getRecordPage(RecordSearchDto recordSearchDto);

    XhyProjectDeclareRecordBo getRecordDetail(Long recordId);

    /**
     * 管理端按登录协会读取申报详情，记录不属于该协会时按不存在处理。
     */
    XhyProjectDeclareRecordBo getRecordDetail(Integer shId, Long recordId);

    /**
     * 小程序申报详情用：取当前登录人在该申报活动下最近一次有效记录（排除草稿与已撤回）。
     * 未提交过返回 null，由前端按「立即申报」展示。
     */
    XhyProjectDeclareRecordBo getLatestUserRecord(Integer shId, Long declarationId, Long userId);

    /**
     * 项目申报发证预填信息（完成单位/人员、评审结果、提交人单位名等）
     */
    XhyProjectDeclareRecordBo getCertFillInfo(Long recordId);

    /**
     * 发证预填 DTO（跨服务给证书 permitList 组装用）
     */
    com.shy.common.dto.DeclareCertFillDto getCertFillDto(Long recordId);

    /**
     * 管理端按登录协会取发证预填信息，记录不属于该协会时按不存在处理。
     */
    com.shy.common.dto.DeclareCertFillDto getCertFillDto(Integer shId, Long recordId);


    /**
     * 批量获取申报记录 并携带关联申报单位/人员信息
     * @return
     */
    List<XhyProjectDeclareRecordBo> batchGetRecordWithRelation(Integer shId, List<Long> recordIds);

    void materialVerify(ProcessAuditDto processAuditDto);

    void declarationReview(Long recordId, String reviewOpinion, Integer status);

    String exportProcessRecords(ExportMetaDto exportMetaDto, Long taskId);

    XhyPage<XhyExpertReviewRoundBo> getExpertRecords(Integer shId, Long userId, Integer pageNum, Integer pageSize, String title, Long declarationId, Integer reviewStatus, String auditResult);

    XhyPage<XhyExpertReviewRoundBo> getExpertRecords(Integer shId, Long userId, Integer pageNum, Integer pageSize, String title, Long declarationId, Integer reviewStatus, String auditResult, Long groupId, String sortField, String sortOrder, Integer history, Integer publishStatus);

    XhyPage<XhyProjectDeclareRecordBo> companyAuditDeclares(Integer shId, Long companyId, String title, Long declarationId, Integer reviewStatus, Integer auditedStatus, Integer pageNum, Integer pageSize);

    /**
     * 按单位审核列表的同一口径（流程日志）取匹配审核状态的申报记录 id
     *
     * @param reviewStatus  审核状态：null 不筛、0 待审核、1 已审核（配合 auditedStatus）
     * @param auditedStatus 审核结论（reviewStatus=1 时生效）：1 通过、2 退回/拒绝
     * @return 匹配的申报记录 id（草稿无流程，不会出现）
     */
    List<Long> getCompanyAuditFilteredRecordIds(Integer shId, Long companyId, Integer reviewStatus, Integer auditedStatus);

    void deleteRecord(Integer shId, Long recordId);

    void revoke(Integer shId, Long recordId, Long userId);

    XhyPage<PcSearchDeclareVo> searchDeclare(Integer shId, String projectName, Integer type, Integer page, Integer size);

    Map<Long, String> getApplySubject(Integer shId, List<Long> recordIds);

    List<Long> searchApplySubject(Integer shId, String applySubject);

    Long getDeclareId(Long recordId);

    /**
     * 管理端按登录协会取申报 id，记录不属于该协会时按不存在处理。
     */
    Long getDeclareId(Integer shId, Long recordId);

    List<DeclareRecordVo> getRecordInfo(Integer shId, List<Long> declareRecordIds);

    void updatePay(Long recordId, Integer payNotifyId, Integer payStatus);

    DeclareRecordVo getRecordById(Long recordId);

    Long commitDraft(XhyProjectDeclareRecordBo record);

    /**
     * 管理端保存草稿：先校验申报属于登录协会，再用登录协会覆盖记录 shId。
     */
    Long commitDraft(Integer shId, XhyProjectDeclareRecordBo record);

    void deleteDraft(Integer shId, Long recordId);

    void noticeExpertComment(Integer shId, Long roundId);

    /**
     * 导出专家评审申报表
     */
    String getExpertReviewApplyDoc(Integer shId, Long recordId, Long templateId);

    /**
     * 导出申报表
     */
    String getApplyDoc(Integer shId, Long recordId, Long templateId);

    String getApplyDoc(Long declareId, List<FormPageBo> formPages, Long templateId, Long projectTypeId);

    /**
     * 批量导出申报表
     */
    String batchGetApplyDoc(DeclareApplyExportDto dto);

    void updateSingleFieldAns(Integer shId, SingleFieldAnswer fieldAnswer);

    Long getDeclareFormId(Integer shId, Long declareId);

    String exportExpertRecords(Integer shId, Long userId, Long declarationId, Integer reviewStatus,
                               String keyword, String auditResult, Long groupId, Integer history, Integer publishStatus);

    ProjectDeclarationDashboard getDashboardData(HttpServletRequest request);

    DeclareRecordInfoDto declareRecordDetail(Long recordId);

    XhyPage<XhyProjectDeclareRecordBo> getUserCommitList(Integer shId, Long userId, Long declareId, String keyword, Integer page, Integer size);

    XhyPage<XhyProjectDeclareRecordBo> getMmsUserCommitList(Integer shId, Long userId, MmsDeclareRecordSearchDto searchDto, Integer page, Integer size);

    /** 查询当前 MMS 身份范围内符合条件的全部记录 ID，不加载记录详情。 */
    List<Long> getMmsUserCommitRecordIds(Integer shId, Long userId, MmsDeclareRecordSearchDto searchDto);

    String expertCommentExportDefault(RecordSearchDto recordSearchDto, Long taskId);

    /**
     * 专家评审详情（含轮次状态，供 recordDetail 专家入口一次获取全部数据）。
     */
    ExpertCommentDetailDto expertCommentDetailWithRound(Long recordId, Long roundId, Long userId);

    Long checkRepeatSubmit(Long declareId, Long userId, Long memberId, Long recordId);

    Long copyRecord(Long recordId);

    Long getExpertAcceptance(Long declareId, Long userId);

    void expertAcceptanceCommit(XhyProjectExpertAcceptanceBo expertAcceptanceBo);

    List<XhyProjectExpertAcceptanceBo> expertAcceptanceList(Integer shId, Long declarationId, Long groupId);

    DeclareDataVo getDeclareData(Integer shId, Long declareId);

    /**
     * 秘书处查看某申报活动下的草稿列表（分页，仅联系所需字段）。
     */
    XhyPage<DeclareDraftRecordVo> getDraftRecordPage(Integer shId, Long declareId, Integer page, Integer size);

    List<FormFieldBo> getStatFields(Integer shId, Long declareId);

    List<FieldStatVo> fieldStat(Integer shId, Long declareId, Long fieldId);

    PageResult<ProcessLogVo> declareProcessLogs(Integer shId, Long declareId, Integer page, Integer size);

    /**
     * 设置评审结果
     * @param recordIds 评审记录id
     * @param typeId 评审结果类型id
     * @param nodeId 关联的节点id 为空则设置全局的评审结果
     */
    boolean setDeclareResult(List<Long> recordIds, Long typeId, Long nodeId);

    /**
     * 管理端按登录协会设置评审结果，记录/结果类型不属于该协会时拒绝。
     */
    boolean setDeclareResult(Integer shId, List<Long> recordIds, Long typeId, Long nodeId);

    /**
     * 根据流程id设置评审结果
     * @param processId 流程id
     * @param typeId 评审结果类型id
     */
    boolean setDeclareResultByProcessId(Integer shId, Long processId, Long typeId);

    /**
     * 申报记录绑定已颁发证书
     */
    boolean bindRecordMcId(Integer shId, Long recordId, Long mcId);

    /**
     * 按 mcId 清空申报记录证书绑定
     */
    boolean clearRecordMcId(Integer shId, List<Long> mcIds);

    /**
     * 批量校验申报人员是否重复（手机号/身份证）并抛出异常
     * @return true不重复 false重复
     */
    boolean batchCheckDeclarerDistinctWithThrow(Long declareId, List<String> mobiles, List<String> idCards);

    /**
     * 校验申报人员是否重复（手机号/身份证）
     * @return true不重复 false重复
     */
    boolean checkDeclarerDistinct(Long declareId, String mobile, String idCard);

    /**
     * 获取流程中的申报表数据
     */
    List<ProcessLogBo> getUploadApplyProcess(Long recordId);

    /**
     * 管理端按登录协会取流程申报表，记录不属于该协会时按不存在处理。
     */
    List<ProcessLogBo> getUploadApplyProcess(Integer shId, Long recordId);

    /**
     * 获取流程中的问询节点数据
     */
    List<InquiryNodeDto> getInquiryProcess(Long recordId);

    /**
     * 管理端按登录协会取问询节点，记录不属于该协会时按不存在处理。
     */
    List<InquiryNodeDto> getInquiryProcess(Integer shId, Long recordId);

    /**
     * 根据流程id获取评审结果
     */
    List<XhyProjectDeclarationResultLogBo> getResultTypeByProcessIds(Integer shId, List<Long> processIds, Long nodeId);

    List<XhyProjectDeclarationBo> getDeclareByTitle(Integer shId, String title);

    /**
     * 设置关联的申报记录
     */
    void setRefDeclareRecord(Integer shId, Long recordId, Long refId);

    /**
     * 取消关联的申报记录
     */
    void clearRefDeclareRecord(Integer shId, Long recordId);

    String attachmentExport(RecordSearchDto recordSearchDto, Long taskId);

    /** MMS 带附件导出：把数据表格与全部可导出附件打成同一个压缩包。 */
    String exportMmsRecordPackage(RecordSearchDto recordSearchDto, Long taskId);

    List<FormFieldBo> attachmentFields(Long declareId);

    /**
     * 管理端按登录协会取申报附件字段，申报不属于该协会时按不存在处理。
     */
    List<FormFieldBo> attachmentFields(Integer shId, Long declareId);

    String exportRecordFormAnswer(RecordSearchDto recordSearchDto);

    /**
     * 发送申报记录结果通知给申请人
     */
    void sendResultMessage(Integer shId, DeclareResultMessageReqVo reqVo);


    void bindingForm(Integer shId, String decTitle, Long formId);

    void bindingExpertCommonForm(Integer shId, String decTitle, String nodeName, Long formId);

    String exportCompanyAuditDeclares(Integer shId, Long companyId, String keyword, Long declarationId, Integer reviewStatus, Integer auditedStatus, List<Long> selectedRecordIds, Long taskId);

    Map<Long, String> getDeclareByIds(Integer shId, List<Long> decIds);

    Boolean getNeedTrimMin(Long recordId);

    Map<Long, Boolean> getNeedTrimMinByShId(Integer shId);
}
