package com.declare.entity.bo;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.util.StrUtil;
import com.declare.entity.po.XhyProjectDeclareRecord;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.shy.common.bo.*;
import com.shy.common.enums.DeclarationSubjectEnum;
import com.shy.common.enums.DeclareRecordStageStatusEnum;
import com.shy.common.itfc.ListColumnItem;
import com.shy.common.process.ProcessUserBo;
import com.shy.common.process.enums.ProcessNodeTypeEnum;
import com.shy.common.util.*;
import com.shy.common.vo.CommentScoreVo;
import com.shy.common.vo.UserVo;
import org.apache.commons.lang3.StringUtils;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;
import static com.shy.common.enums.DeclareRecordStageStatusEnum.PENDING_REVIEW;

/**
 * <p>
 * 项目申报记录表
 * </p>
 *
 * @author
 * @since 2024-02-01
 */
public class XhyProjectDeclareRecordBo extends XhyProjectDeclareRecord implements ListColumnItem {
    private List<FormPageBo> formPages;
    /**
     * 专家评审轮次
     */
    private List<XhyExpertReviewRoundBo> roundInfos;
    //申报主题
    private String decTitle;
    /**
     * 是否对外展示申报进度（用户查看）
     */
    private Boolean showProcess;
    //单位的申报主体
    private String companyName;
    //个人的申报主体
    private String username;
    //所有单位信息
    private List<String> allCompany;
    //所有用户信息
    private List<UserVo> allUsers;
    //所有完成人员姓名
    private String finishUsers;
    //所有完成单位
    private String finishCompany;
    /**
     * 分配给专家的申报记录映射id
     */
    private Long recordExpertId;
    /**
     * 当前节点用户信息
     */
    private ProcessUserBo processUserBo;
    private Integer canEditor = 0;
    private Integer reviewed = 0;
    private Boolean canRollback;
    private Long processLogId;
    private Integer operateStatus;
    private Integer nodeStatus;
    /**
     * 单位审核流程日志上的审核时间（待审为空）
     */
    private Date auditTime;
    /**
     * 单位审核操作人用户 id
     */
    private Long auditUserId;
    /**
     * 单位审核操作人姓名
     */
    private String auditUserName;
    private Integer processTemplateId;
    //总分
    private BigDecimal totalScore = BigDecimal.ZERO;
    private Long sortNode;
    //用于专家评分排序
    private BigDecimal sortScore = BigDecimal.ZERO;
    private Map<Long, List<FormAnswerItem>> fieldAnswers;
    private String auditCompanyShow;
    /**
     * 申报记录关联的申报单位集合
     */
    private List<XhyProjectDeclareRecordCompanyBo> refRecordCompanies;
    /**
     * 申报记录关联的申报人员集合
     */
    private List<XhyProjectDeclareRecordUserBo> refRecordUsers;
    /**
     * 评审结果类型名称
     */
    private String declareResult;
    /**
     * 工作组名称
     */
    private String groupName;
    /**
     * 专家评审打分是否去掉最低/最高分
     */
    private Boolean isTrimMean;
    /**
     * 最终分数 取最后一轮专家评审节点平均分 + 其后的所有专家会审节点分数 组成终审时评判的最终分数
     */
    private BigDecimal finalScore;
    /**
     * 关联的子记录集合
     */
    private List<XhyProjectDeclareRecordBo> refSubRecords;
    //专家数量
    private Integer expertNum;
    //已经参评的专家数量
    private Integer expertCommentNum;

    public String resolveVoteTargetName() {
        boolean projectSubject = Objects.equals(getDeclarationSubject(), DeclarationSubjectEnum.PROJECT.getType());
        String primaryName = projectSubject ? getProjectName() : getDeclarer();
        String fallbackName = projectSubject ? getDeclarer() : getProjectName();
        return StrUtil.blankToDefault(primaryName, StrUtil.blankToDefault(fallbackName, "—"));
    }

    public String getDeclareResult() {
        if (!Boolean.TRUE.equals(getFlowEliminated())) {
            return declareResult;
        }
        String result = StrUtil.blankToDefault(declareResult, "");
        return result.contains("（流程淘汰）") ? result : result + "（流程淘汰）";
    }

    public XhyExpertReviewRoundBo getCurRound() {
        if (processUserBo == null || roundInfos == null) {
            return null;
        }
        return roundInfos.stream().filter(e -> Objects.equals(processUserBo.getNodeId(), e.getNodeId())).findAny().orElse(null);
    }

    public String getStatusColor() {
        if (getStatus() == null || this.getStatus() == DeclareRecordStageStatusEnum.DRAFT.getValue()) {
            return "";
        }
        switch (getStatus()) {
        case -4: 
        case -3: 
        case -2: 
        case -1: 
            return "red";
        case 0: 
        case 1: 
            return "orange";
        default: 
            return "green";
        }
    }

    public String getClientStatusShow() {
        if (getStatus() == null) {
            return "";
        }
        if (getProcessUserBo() != null && Objects.equals(getProcessUserBo().getNodeType(), ProcessNodeTypeEnum.MATERIAL_ADD.getCode())) {
            return ProcessNodeTypeEnum.MATERIAL_ADD.getDesc();
        }
        if (getProcessUserBo() != null && Objects.equals(getProcessUserBo().getNodeType(), ProcessNodeTypeEnum.MEMBER_PAY.getCode())) {
            return ProcessNodeTypeEnum.MEMBER_PAY.getDesc();
        }
        if (getProcessUserBo() != null && Objects.equals(getProcessUserBo().getNodeType(), ProcessNodeTypeEnum.UPLOAD_DECLARE_APPLY_DOC.getCode())) {
            return ProcessNodeTypeEnum.UPLOAD_DECLARE_APPLY_DOC.getDesc();
        }
        if (getStatus() == 0 || getStatus() == 1) {
            return "审核中";
        }
        return getRecordStatusShow();
    }

    public Integer getStatus() {
        if (getProcessUserBo() != null && Objects.equals(getProcessUserBo().getNodeType(), ProcessNodeTypeEnum.START.getCode()) && super.getStatus() != DeclareRecordStageStatusEnum.REVOKE.getValue()) {
            return -1;
        }
        return super.getStatus();
    }

    public String getRecordStatusShow() {
        if (getStatus() == null) {
            return "";
        }
        if (this.getStatus() == DeclareRecordStageStatusEnum.DRAFT.getValue()) {
            return "草稿";
        }
        StringBuilder statusShow = new StringBuilder();
        switch (getStatus()) {
        case -5: 
            statusShow.append(DeclareRecordStageStatusEnum.STOP.getDescription());
            break;
        case -4: 
            statusShow.append("申报已撤回");
            break;
        case -3: 
            statusShow.append("评审未通过");
            break;
        case -2: 
            statusShow.append("材料未通过");
            break;
        case -1: 
            statusShow.append("材料已退回");
            break;
        case 0: 
        case 1: 
            {
                if (processUserBo != null && CommonUtil.isNotBlank(processUserBo.getNodeName())) {
                    statusShow.append(processUserBo.getNodeName());
                } else {
                    statusShow.append("待评审");
                }
                break;
            }
        case 2: 
            statusShow.append("已通过");
            break;
        }
        if (StringUtils.isNotBlank(declareResult)) {
            statusShow.append("(").append(declareResult).append(")");
        }
        return statusShow.toString();
    }

    public void materialVerify(String rejectReason, Integer status) {
        AssertUtils.error(this.getStatus() != 0 && this.getStatus() != -1 && Math.abs(status) != 1, "审核状态值不合法！");
        this.setStatus(status);
        if (status == -1 || status == -2) {
            this.setRejectReason(rejectReason);
        } else {
            this.setRejectReason("");
        }
        this.setUpdateTime(new Date());
    }

    public void declarationReview(String reviewOpinion, Integer status) {
        this.setStatus(status);
        this.setRejectReason(status > 0 ? "" : reviewOpinion);
        this.setUpdateTime(new Date());
    }

    /**
     * 保存人员信息
     */
    public List<XhyProjectDeclareRecordUserBo> genRecordUser(Long recordId, List<PageFieldBo> subjectForms, Map<String, String> questionFieldMap, Integer answerType) {
        List<XhyProjectDeclareRecordUserBo> recordUserBos = new ArrayList<>();
        if (CommonUtil.collectionIsNotNull(subjectForms)) {
            int sortOrder = 1;
            for (PageFieldBo formAnswers : subjectForms) {
                Map<String, String> fieldAnswerMap = getFieldAnswerMap(formAnswers.getFields(), questionFieldMap);
                if (!fieldAnswerMap.isEmpty()) {
                    XhyProjectDeclareRecordUserBo projectDeclareRecordUserBo = new XhyProjectDeclareRecordUserBo();
                    try {
                        ReflectUtils.setProps(fieldAnswerMap, projectDeclareRecordUserBo);
                        projectDeclareRecordUserBo.setId(SequenceUtils.getLongSequence());
                        projectDeclareRecordUserBo.setFormAnswerId(formAnswers.getId());
                        projectDeclareRecordUserBo.setRecordId(recordId);
                        projectDeclareRecordUserBo.setSortOrder(sortOrder);
                        projectDeclareRecordUserBo.setShId(formAnswers.getShId());
                        projectDeclareRecordUserBo.setAnswerType(answerType);
                        recordUserBos.add(projectDeclareRecordUserBo);
                    } catch (Exception e) {
                        throw new ValidateException("参数保存错误");
                    }
                    sortOrder++;
                }
            }
        }
        return recordUserBos;
    }

    /**
     * 保存单位信息
     */
    public List<XhyProjectDeclareRecordCompanyBo> genRecordCompany(Long recordId, List<PageFieldBo> subjectForms, Map<String, String> questionFieldMap, Integer answerType) {
        List<XhyProjectDeclareRecordCompanyBo> recordCompanyBos = new ArrayList<>();
        if (CommonUtil.collectionIsNotNull(subjectForms)) {
            int sortOrder = 1;
            for (PageFieldBo formAnswers : subjectForms) {
                Map<String, String> fieldAnswerMap = getFieldAnswerMap(formAnswers.getFields(), questionFieldMap);
                if (!fieldAnswerMap.isEmpty()) {
                    XhyProjectDeclareRecordCompanyBo projectDeclareRecordCompanyBo = new XhyProjectDeclareRecordCompanyBo();
                    try {
                        ReflectUtils.setProps(fieldAnswerMap, projectDeclareRecordCompanyBo);
                        projectDeclareRecordCompanyBo.setId(SequenceUtils.getLongSequence());
                        projectDeclareRecordCompanyBo.setFormAnswerId(formAnswers.getId());
                        projectDeclareRecordCompanyBo.setRecordId(recordId);
                        projectDeclareRecordCompanyBo.setSortOrder(sortOrder);
                        projectDeclareRecordCompanyBo.setShId(formAnswers.getShId());
                        projectDeclareRecordCompanyBo.setAnswerType(answerType);
                        recordCompanyBos.add(projectDeclareRecordCompanyBo);
                    } catch (Exception e) {
                        throw new ValidateException("参数保存错误");
                    }
                    sortOrder++;
                }
            }
        }
        return recordCompanyBos;
    }

    private Map<String, String> getFieldAnswerMap(List<FormFieldBo> formAnswers, Map<String, String> questionFieldMap) {
        Map<String, String> fieldAnswerMap = new HashMap<>();
        for (FormFieldBo formAnswer : formAnswers) {
            if (questionFieldMap.containsKey(formAnswer.getId().toString())) {
                fieldAnswerMap.put(questionFieldMap.get(formAnswer.getId().toString()), formAnswer.getAnswer());
            }
        }
        return fieldAnswerMap;
    }

    /**
     * 判断是否可以撤销: 处于待审核，并且申报未结束才能撤回
     */
    public boolean canWithDraw(XhyProjectDeclarationBo declarationBo) {
        return this.getStatus() == PENDING_REVIEW.getValue();
    }

    public String declarerName(Map<Long, String> companyNameMap) {
        String declarer = "";
        if (DeclarationSubjectEnum.COMPANY.getType().equals(getDeclarationSubject())) {
            //单位名称
            declarer = getDeclarer();
        } else if (DeclarationSubjectEnum.PERSON.getType().equals(getDeclarationSubject())) {
            //姓名+所在单位
            declarer = getDeclarer() + (getCompanyName() != null ? "-" + getCompanyName() : "");
        } else if (DeclarationSubjectEnum.PROJECT.getType().equals(getDeclarationSubject())) {
            //项目名称+申报单位
            String companyName = companyNameMap.getOrDefault(getId(), "");
            declarer = getDeclarer() + ((StringUtils.isNotBlank(companyName)) ? "-" + companyName : "");
        }
        return declarer;
    }

    public XhyProjectDeclareRecordBo() {
    }

    public List<FormPageBo> getFormPages() {
        return this.formPages;
    }

    /**
     * 专家评审轮次
     */
    public List<XhyExpertReviewRoundBo> getRoundInfos() {
        return this.roundInfos;
    }

    public String getDecTitle() {
        return this.decTitle;
    }

    /**
     * 是否对外展示申报进度（用户查看）
     */
    public Boolean getShowProcess() {
        return this.showProcess;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getUsername() {
        return this.username;
    }

    public List<String> getAllCompany() {
        return this.allCompany;
    }

    public List<UserVo> getAllUsers() {
        return this.allUsers;
    }

    public String getFinishUsers() {
        return this.finishUsers;
    }

    public String getFinishCompany() {
        return this.finishCompany;
    }

    /**
     * 分配给专家的申报记录映射id
     */
    public Long getRecordExpertId() {
        return this.recordExpertId;
    }

    /**
     * 当前节点用户信息
     */
    public ProcessUserBo getProcessUserBo() {
        return this.processUserBo;
    }

    public Integer getCanEditor() {
        return this.canEditor;
    }

    public Integer getReviewed() {
        return this.reviewed;
    }

    public Boolean getCanRollback() {
        return this.canRollback;
    }

    public Long getProcessLogId() {
        return this.processLogId;
    }

    public Integer getOperateStatus() {
        return this.operateStatus;
    }

    public Integer getNodeStatus() {
        return this.nodeStatus;
    }

    /**
     * 单位审核流程日志上的审核时间（待审为空）
     */
    public Date getAuditTime() {
        return this.auditTime;
    }

    /**
     * 单位审核操作人用户 id
     */
    public Long getAuditUserId() {
        return this.auditUserId;
    }

    /**
     * 单位审核操作人姓名
     */
    public String getAuditUserName() {
        return this.auditUserName;
    }

    public Integer getProcessTemplateId() {
        return this.processTemplateId;
    }

    public BigDecimal getTotalScore() {
        return this.totalScore;
    }

    public Long getSortNode() {
        return this.sortNode;
    }

    public BigDecimal getSortScore() {
        return this.sortScore;
    }

    public Map<Long, List<FormAnswerItem>> getFieldAnswers() {
        return this.fieldAnswers;
    }

    public String getAuditCompanyShow() {
        return this.auditCompanyShow;
    }

    /**
     * 申报记录关联的申报单位集合
     */
    public List<XhyProjectDeclareRecordCompanyBo> getRefRecordCompanies() {
        return this.refRecordCompanies;
    }

    /**
     * 申报记录关联的申报人员集合
     */
    public List<XhyProjectDeclareRecordUserBo> getRefRecordUsers() {
        return this.refRecordUsers;
    }

    /**
     * 工作组名称
     */
    public String getGroupName() {
        return this.groupName;
    }

    /**
     * 专家评审打分是否去掉最低/最高分
     */
    public Boolean getIsTrimMean() {
        return this.isTrimMean;
    }

    /**
     * 最终分数 取最后一轮专家评审节点平均分 + 其后的所有专家会审节点分数 组成终审时评判的最终分数
     */
    public BigDecimal getFinalScore() {
        return this.finalScore;
    }

    /**
     * 关联的子记录集合
     */
    public List<XhyProjectDeclareRecordBo> getRefSubRecords() {
        return this.refSubRecords;
    }

    public Integer getExpertNum() {
        return this.expertNum;
    }

    public Integer getExpertCommentNum() {
        return this.expertCommentNum;
    }

    public void setFormPages(final List<FormPageBo> formPages) {
        this.formPages = formPages;
    }

    /**
     * 专家评审轮次
     */
    public void setRoundInfos(final List<XhyExpertReviewRoundBo> roundInfos) {
        this.roundInfos = roundInfos;
    }

    public void setDecTitle(final String decTitle) {
        this.decTitle = decTitle;
    }

    /**
     * 是否对外展示申报进度（用户查看）
     */
    public void setShowProcess(final Boolean showProcess) {
        this.showProcess = showProcess;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setAllCompany(final List<String> allCompany) {
        this.allCompany = allCompany;
    }

    public void setAllUsers(final List<UserVo> allUsers) {
        this.allUsers = allUsers;
    }

    public void setFinishUsers(final String finishUsers) {
        this.finishUsers = finishUsers;
    }

    public void setFinishCompany(final String finishCompany) {
        this.finishCompany = finishCompany;
    }

    /**
     * 分配给专家的申报记录映射id
     */
    public void setRecordExpertId(final Long recordExpertId) {
        this.recordExpertId = recordExpertId;
    }

    /**
     * 当前节点用户信息
     */
    public void setProcessUserBo(final ProcessUserBo processUserBo) {
        this.processUserBo = processUserBo;
    }

    public void setCanEditor(final Integer canEditor) {
        this.canEditor = canEditor;
    }

    public void setReviewed(final Integer reviewed) {
        this.reviewed = reviewed;
    }

    public void setCanRollback(final Boolean canRollback) {
        this.canRollback = canRollback;
    }

    public void setProcessLogId(final Long processLogId) {
        this.processLogId = processLogId;
    }

    public void setOperateStatus(final Integer operateStatus) {
        this.operateStatus = operateStatus;
    }

    public void setNodeStatus(final Integer nodeStatus) {
        this.nodeStatus = nodeStatus;
    }

    /**
     * 单位审核流程日志上的审核时间（待审为空）
     */
    public void setAuditTime(final Date auditTime) {
        this.auditTime = auditTime;
    }

    /**
     * 单位审核操作人用户 id
     */
    public void setAuditUserId(final Long auditUserId) {
        this.auditUserId = auditUserId;
    }

    /**
     * 单位审核操作人姓名
     */
    public void setAuditUserName(final String auditUserName) {
        this.auditUserName = auditUserName;
    }

    public void setProcessTemplateId(final Integer processTemplateId) {
        this.processTemplateId = processTemplateId;
    }

    public void setTotalScore(final BigDecimal totalScore) {
        this.totalScore = totalScore;
    }

    public void setSortNode(final Long sortNode) {
        this.sortNode = sortNode;
    }

    public void setSortScore(final BigDecimal sortScore) {
        this.sortScore = sortScore;
    }

    public void setFieldAnswers(final Map<Long, List<FormAnswerItem>> fieldAnswers) {
        this.fieldAnswers = fieldAnswers;
    }

    public void setAuditCompanyShow(final String auditCompanyShow) {
        this.auditCompanyShow = auditCompanyShow;
    }

    /**
     * 申报记录关联的申报单位集合
     */
    public void setRefRecordCompanies(final List<XhyProjectDeclareRecordCompanyBo> refRecordCompanies) {
        this.refRecordCompanies = refRecordCompanies;
    }

    /**
     * 申报记录关联的申报人员集合
     */
    public void setRefRecordUsers(final List<XhyProjectDeclareRecordUserBo> refRecordUsers) {
        this.refRecordUsers = refRecordUsers;
    }

    /**
     * 评审结果类型名称
     */
    public void setDeclareResult(final String declareResult) {
        this.declareResult = declareResult;
    }

    /**
     * 工作组名称
     */
    public void setGroupName(final String groupName) {
        this.groupName = groupName;
    }

    /**
     * 专家评审打分是否去掉最低/最高分
     */
    public void setIsTrimMean(final Boolean isTrimMean) {
        this.isTrimMean = isTrimMean;
    }

    /**
     * 最终分数 取最后一轮专家评审节点平均分 + 其后的所有专家会审节点分数 组成终审时评判的最终分数
     */
    public void setFinalScore(final BigDecimal finalScore) {
        this.finalScore = finalScore;
    }

    /**
     * 关联的子记录集合
     */
    public void setRefSubRecords(final List<XhyProjectDeclareRecordBo> refSubRecords) {
        this.refSubRecords = refSubRecords;
    }

    public void setExpertNum(final Integer expertNum) {
        this.expertNum = expertNum;
    }

    public void setExpertCommentNum(final Integer expertCommentNum) {
        this.expertCommentNum = expertCommentNum;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyProjectDeclareRecordBo)) return false;
        final XhyProjectDeclareRecordBo other = (XhyProjectDeclareRecordBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$showProcess = this.getShowProcess();
        final Object other$showProcess = other.getShowProcess();
        if (this$showProcess == null ? other$showProcess != null : !this$showProcess.equals(other$showProcess)) return false;
        final Object this$recordExpertId = this.getRecordExpertId();
        final Object other$recordExpertId = other.getRecordExpertId();
        if (this$recordExpertId == null ? other$recordExpertId != null : !this$recordExpertId.equals(other$recordExpertId)) return false;
        final Object this$canEditor = this.getCanEditor();
        final Object other$canEditor = other.getCanEditor();
        if (this$canEditor == null ? other$canEditor != null : !this$canEditor.equals(other$canEditor)) return false;
        final Object this$reviewed = this.getReviewed();
        final Object other$reviewed = other.getReviewed();
        if (this$reviewed == null ? other$reviewed != null : !this$reviewed.equals(other$reviewed)) return false;
        final Object this$canRollback = this.getCanRollback();
        final Object other$canRollback = other.getCanRollback();
        if (this$canRollback == null ? other$canRollback != null : !this$canRollback.equals(other$canRollback)) return false;
        final Object this$processLogId = this.getProcessLogId();
        final Object other$processLogId = other.getProcessLogId();
        if (this$processLogId == null ? other$processLogId != null : !this$processLogId.equals(other$processLogId)) return false;
        final Object this$operateStatus = this.getOperateStatus();
        final Object other$operateStatus = other.getOperateStatus();
        if (this$operateStatus == null ? other$operateStatus != null : !this$operateStatus.equals(other$operateStatus)) return false;
        final Object this$nodeStatus = this.getNodeStatus();
        final Object other$nodeStatus = other.getNodeStatus();
        if (this$nodeStatus == null ? other$nodeStatus != null : !this$nodeStatus.equals(other$nodeStatus)) return false;
        final Object this$auditUserId = this.getAuditUserId();
        final Object other$auditUserId = other.getAuditUserId();
        if (this$auditUserId == null ? other$auditUserId != null : !this$auditUserId.equals(other$auditUserId)) return false;
        final Object this$processTemplateId = this.getProcessTemplateId();
        final Object other$processTemplateId = other.getProcessTemplateId();
        if (this$processTemplateId == null ? other$processTemplateId != null : !this$processTemplateId.equals(other$processTemplateId)) return false;
        final Object this$sortNode = this.getSortNode();
        final Object other$sortNode = other.getSortNode();
        if (this$sortNode == null ? other$sortNode != null : !this$sortNode.equals(other$sortNode)) return false;
        final Object this$isTrimMean = this.getIsTrimMean();
        final Object other$isTrimMean = other.getIsTrimMean();
        if (this$isTrimMean == null ? other$isTrimMean != null : !this$isTrimMean.equals(other$isTrimMean)) return false;
        final Object this$expertNum = this.getExpertNum();
        final Object other$expertNum = other.getExpertNum();
        if (this$expertNum == null ? other$expertNum != null : !this$expertNum.equals(other$expertNum)) return false;
        final Object this$expertCommentNum = this.getExpertCommentNum();
        final Object other$expertCommentNum = other.getExpertCommentNum();
        if (this$expertCommentNum == null ? other$expertCommentNum != null : !this$expertCommentNum.equals(other$expertCommentNum)) return false;
        final Object this$formPages = this.getFormPages();
        final Object other$formPages = other.getFormPages();
        if (this$formPages == null ? other$formPages != null : !this$formPages.equals(other$formPages)) return false;
        final Object this$roundInfos = this.getRoundInfos();
        final Object other$roundInfos = other.getRoundInfos();
        if (this$roundInfos == null ? other$roundInfos != null : !this$roundInfos.equals(other$roundInfos)) return false;
        final Object this$decTitle = this.getDecTitle();
        final Object other$decTitle = other.getDecTitle();
        if (this$decTitle == null ? other$decTitle != null : !this$decTitle.equals(other$decTitle)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$allCompany = this.getAllCompany();
        final Object other$allCompany = other.getAllCompany();
        if (this$allCompany == null ? other$allCompany != null : !this$allCompany.equals(other$allCompany)) return false;
        final Object this$allUsers = this.getAllUsers();
        final Object other$allUsers = other.getAllUsers();
        if (this$allUsers == null ? other$allUsers != null : !this$allUsers.equals(other$allUsers)) return false;
        final Object this$finishUsers = this.getFinishUsers();
        final Object other$finishUsers = other.getFinishUsers();
        if (this$finishUsers == null ? other$finishUsers != null : !this$finishUsers.equals(other$finishUsers)) return false;
        final Object this$finishCompany = this.getFinishCompany();
        final Object other$finishCompany = other.getFinishCompany();
        if (this$finishCompany == null ? other$finishCompany != null : !this$finishCompany.equals(other$finishCompany)) return false;
        final Object this$processUserBo = this.getProcessUserBo();
        final Object other$processUserBo = other.getProcessUserBo();
        if (this$processUserBo == null ? other$processUserBo != null : !this$processUserBo.equals(other$processUserBo)) return false;
        final Object this$auditTime = this.getAuditTime();
        final Object other$auditTime = other.getAuditTime();
        if (this$auditTime == null ? other$auditTime != null : !this$auditTime.equals(other$auditTime)) return false;
        final Object this$auditUserName = this.getAuditUserName();
        final Object other$auditUserName = other.getAuditUserName();
        if (this$auditUserName == null ? other$auditUserName != null : !this$auditUserName.equals(other$auditUserName)) return false;
        final Object this$totalScore = this.getTotalScore();
        final Object other$totalScore = other.getTotalScore();
        if (this$totalScore == null ? other$totalScore != null : !this$totalScore.equals(other$totalScore)) return false;
        final Object this$sortScore = this.getSortScore();
        final Object other$sortScore = other.getSortScore();
        if (this$sortScore == null ? other$sortScore != null : !this$sortScore.equals(other$sortScore)) return false;
        final Object this$fieldAnswers = this.getFieldAnswers();
        final Object other$fieldAnswers = other.getFieldAnswers();
        if (this$fieldAnswers == null ? other$fieldAnswers != null : !this$fieldAnswers.equals(other$fieldAnswers)) return false;
        final Object this$auditCompanyShow = this.getAuditCompanyShow();
        final Object other$auditCompanyShow = other.getAuditCompanyShow();
        if (this$auditCompanyShow == null ? other$auditCompanyShow != null : !this$auditCompanyShow.equals(other$auditCompanyShow)) return false;
        final Object this$refRecordCompanies = this.getRefRecordCompanies();
        final Object other$refRecordCompanies = other.getRefRecordCompanies();
        if (this$refRecordCompanies == null ? other$refRecordCompanies != null : !this$refRecordCompanies.equals(other$refRecordCompanies)) return false;
        final Object this$refRecordUsers = this.getRefRecordUsers();
        final Object other$refRecordUsers = other.getRefRecordUsers();
        if (this$refRecordUsers == null ? other$refRecordUsers != null : !this$refRecordUsers.equals(other$refRecordUsers)) return false;
        final Object this$declareResult = this.getDeclareResult();
        final Object other$declareResult = other.getDeclareResult();
        if (this$declareResult == null ? other$declareResult != null : !this$declareResult.equals(other$declareResult)) return false;
        final Object this$groupName = this.getGroupName();
        final Object other$groupName = other.getGroupName();
        if (this$groupName == null ? other$groupName != null : !this$groupName.equals(other$groupName)) return false;
        final Object this$finalScore = this.getFinalScore();
        final Object other$finalScore = other.getFinalScore();
        if (this$finalScore == null ? other$finalScore != null : !this$finalScore.equals(other$finalScore)) return false;
        final Object this$refSubRecords = this.getRefSubRecords();
        final Object other$refSubRecords = other.getRefSubRecords();
        if (this$refSubRecords == null ? other$refSubRecords != null : !this$refSubRecords.equals(other$refSubRecords)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyProjectDeclareRecordBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $showProcess = this.getShowProcess();
        result = result * PRIME + ($showProcess == null ? 43 : $showProcess.hashCode());
        final Object $recordExpertId = this.getRecordExpertId();
        result = result * PRIME + ($recordExpertId == null ? 43 : $recordExpertId.hashCode());
        final Object $canEditor = this.getCanEditor();
        result = result * PRIME + ($canEditor == null ? 43 : $canEditor.hashCode());
        final Object $reviewed = this.getReviewed();
        result = result * PRIME + ($reviewed == null ? 43 : $reviewed.hashCode());
        final Object $canRollback = this.getCanRollback();
        result = result * PRIME + ($canRollback == null ? 43 : $canRollback.hashCode());
        final Object $processLogId = this.getProcessLogId();
        result = result * PRIME + ($processLogId == null ? 43 : $processLogId.hashCode());
        final Object $operateStatus = this.getOperateStatus();
        result = result * PRIME + ($operateStatus == null ? 43 : $operateStatus.hashCode());
        final Object $nodeStatus = this.getNodeStatus();
        result = result * PRIME + ($nodeStatus == null ? 43 : $nodeStatus.hashCode());
        final Object $auditUserId = this.getAuditUserId();
        result = result * PRIME + ($auditUserId == null ? 43 : $auditUserId.hashCode());
        final Object $processTemplateId = this.getProcessTemplateId();
        result = result * PRIME + ($processTemplateId == null ? 43 : $processTemplateId.hashCode());
        final Object $sortNode = this.getSortNode();
        result = result * PRIME + ($sortNode == null ? 43 : $sortNode.hashCode());
        final Object $isTrimMean = this.getIsTrimMean();
        result = result * PRIME + ($isTrimMean == null ? 43 : $isTrimMean.hashCode());
        final Object $expertNum = this.getExpertNum();
        result = result * PRIME + ($expertNum == null ? 43 : $expertNum.hashCode());
        final Object $expertCommentNum = this.getExpertCommentNum();
        result = result * PRIME + ($expertCommentNum == null ? 43 : $expertCommentNum.hashCode());
        final Object $formPages = this.getFormPages();
        result = result * PRIME + ($formPages == null ? 43 : $formPages.hashCode());
        final Object $roundInfos = this.getRoundInfos();
        result = result * PRIME + ($roundInfos == null ? 43 : $roundInfos.hashCode());
        final Object $decTitle = this.getDecTitle();
        result = result * PRIME + ($decTitle == null ? 43 : $decTitle.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $allCompany = this.getAllCompany();
        result = result * PRIME + ($allCompany == null ? 43 : $allCompany.hashCode());
        final Object $allUsers = this.getAllUsers();
        result = result * PRIME + ($allUsers == null ? 43 : $allUsers.hashCode());
        final Object $finishUsers = this.getFinishUsers();
        result = result * PRIME + ($finishUsers == null ? 43 : $finishUsers.hashCode());
        final Object $finishCompany = this.getFinishCompany();
        result = result * PRIME + ($finishCompany == null ? 43 : $finishCompany.hashCode());
        final Object $processUserBo = this.getProcessUserBo();
        result = result * PRIME + ($processUserBo == null ? 43 : $processUserBo.hashCode());
        final Object $auditTime = this.getAuditTime();
        result = result * PRIME + ($auditTime == null ? 43 : $auditTime.hashCode());
        final Object $auditUserName = this.getAuditUserName();
        result = result * PRIME + ($auditUserName == null ? 43 : $auditUserName.hashCode());
        final Object $totalScore = this.getTotalScore();
        result = result * PRIME + ($totalScore == null ? 43 : $totalScore.hashCode());
        final Object $sortScore = this.getSortScore();
        result = result * PRIME + ($sortScore == null ? 43 : $sortScore.hashCode());
        final Object $fieldAnswers = this.getFieldAnswers();
        result = result * PRIME + ($fieldAnswers == null ? 43 : $fieldAnswers.hashCode());
        final Object $auditCompanyShow = this.getAuditCompanyShow();
        result = result * PRIME + ($auditCompanyShow == null ? 43 : $auditCompanyShow.hashCode());
        final Object $refRecordCompanies = this.getRefRecordCompanies();
        result = result * PRIME + ($refRecordCompanies == null ? 43 : $refRecordCompanies.hashCode());
        final Object $refRecordUsers = this.getRefRecordUsers();
        result = result * PRIME + ($refRecordUsers == null ? 43 : $refRecordUsers.hashCode());
        final Object $declareResult = this.getDeclareResult();
        result = result * PRIME + ($declareResult == null ? 43 : $declareResult.hashCode());
        final Object $groupName = this.getGroupName();
        result = result * PRIME + ($groupName == null ? 43 : $groupName.hashCode());
        final Object $finalScore = this.getFinalScore();
        result = result * PRIME + ($finalScore == null ? 43 : $finalScore.hashCode());
        final Object $refSubRecords = this.getRefSubRecords();
        result = result * PRIME + ($refSubRecords == null ? 43 : $refSubRecords.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyProjectDeclareRecordBo(formPages=" + this.getFormPages() + ", roundInfos=" + this.getRoundInfos() + ", decTitle=" + this.getDecTitle() + ", showProcess=" + this.getShowProcess() + ", companyName=" + this.getCompanyName() + ", username=" + this.getUsername() + ", allCompany=" + this.getAllCompany() + ", allUsers=" + this.getAllUsers() + ", finishUsers=" + this.getFinishUsers() + ", finishCompany=" + this.getFinishCompany() + ", recordExpertId=" + this.getRecordExpertId() + ", processUserBo=" + this.getProcessUserBo() + ", canEditor=" + this.getCanEditor() + ", reviewed=" + this.getReviewed() + ", canRollback=" + this.getCanRollback() + ", processLogId=" + this.getProcessLogId() + ", operateStatus=" + this.getOperateStatus() + ", nodeStatus=" + this.getNodeStatus() + ", auditTime=" + this.getAuditTime() + ", auditUserId=" + this.getAuditUserId() + ", auditUserName=" + this.getAuditUserName() + ", processTemplateId=" + this.getProcessTemplateId() + ", totalScore=" + this.getTotalScore() + ", sortNode=" + this.getSortNode() + ", sortScore=" + this.getSortScore() + ", fieldAnswers=" + this.getFieldAnswers() + ", auditCompanyShow=" + this.getAuditCompanyShow() + ", refRecordCompanies=" + this.getRefRecordCompanies() + ", refRecordUsers=" + this.getRefRecordUsers() + ", declareResult=" + this.getDeclareResult() + ", groupName=" + this.getGroupName() + ", isTrimMean=" + this.getIsTrimMean() + ", finalScore=" + this.getFinalScore() + ", refSubRecords=" + this.getRefSubRecords() + ", expertNum=" + this.getExpertNum() + ", expertCommentNum=" + this.getExpertCommentNum() + ")";
    }
}
