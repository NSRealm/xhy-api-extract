package com.declare.entity.po;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.shy.common.bo.JobItemSetting;
import com.shy.common.util.JsonUtils;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * <p>
 * 项目申报表
 * </p>
 */
@TableName(value = "xhy_project_declaration", autoResultMap = true)
public class XhyProjectDeclaration implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long id;
    private Integer shId;
    /**
     * 所属分支机构，0 表示总会
     */
    private Integer branchId;
    /**
     * 管理部门：shy_dep.xhy_secretariat_dept.id
     * <p>
     * NULL = 不限部门（有项目申报权限的管理员都能看到）；
     * 仅所属为总会（branchId=0）的申报可设置，分支机构申报强制为 NULL；
     * 部门在 shy_dep 库、申报在 xhy_declare 库，跨库只存部门 id，不做外键、不做跨库 JOIN。
     */
    private Long manageDeptId;
    private Long formId;
    private String title;
    /**
     * 配图
     */
    private String thumbImg;
    /**
     * 申报主体类型  1团体 2个人 3 项目
     */
    private Integer declarationSubject;
    /**
     * 上下线
     */
    private Boolean publishStatus;
    /**
     * 是否隐藏上轮评审专家的姓名
     */
    private Boolean hideLastExpertName;
    /**
     * 发布时间
     */
    private Date publishTime;
    /**
     * 截止时间
     */
    private Date endTime;
    /**
     * 参与积分
     */
    private Float partakePoint;
    /**
     * 备注
     */
    private String note;
    /**
     * 申报说明，富文本。 zp_article_content表id
     */
    private Long contentId;
    @JsonInclude(JsonInclude.Include.ALWAYS)
    private String contentUrl;
    /**
     * 专家评审需知-表单id
     */
    private Long expertAcceptanceForm;
    /**
     * 申报进度是否对用户可见
     */
    private Boolean showProcess;
    /**
     * 申报提交人： 0 允许非会员 1 仅限会员 2仅限单位会员
     */
    private Integer applySubmitCheck;
    private String commitLimit;
    /**
     * 开启文件水印
     */
    private Boolean openWaterMark;
    /**
     * 水印文字
     */
    private String waterMark;
    /**
     * 是否能重复提交
     */
    private Boolean canResubmit;
    /**
     * 流程ID
     */
    private Integer processTemplateId;
    /**
     * 申报单位： 0 允许非会员 1 仅限会员
     */
    private Integer applyCompanyCheck;
    /**
     * 申报人员： 0 允许非会员 1 仅限会员
     */
    private Integer applyUserCheck;
    private Date createTime;
    private Date updateTime;
    @TableLogic
    private Boolean deleted;
    /**
     * 是否限制申报人员不能重复
     */
    private Boolean isDistinctUser;
    /**
     * 专家评审打分是否去掉最低/最高分
     */
    private Boolean isTrimMean;
    /**
     * 重提截止时间
     */
    private Date resubmitDeadlineTime;
    /**
     * 是否校验项目重名
     */
    private Boolean isCheckRepeat;
    /**
     * 是否开启多工作组 0=关闭(仅一个默认组) 1=开启
     */
    private Boolean enableMultiWorkGroup;
    /**
     * 是否开启盲评
     */
    private Boolean blindReviewEnabled;
    /**
     * 是否允许专家修改评审
     */
    private Boolean commentEditable;
    /**
     * 是否开启申报合并 0=关闭 1=开启
     */
    private Boolean enableMerge;
    /**
     * 获得证书（关联 zp_cert.id），0 表示未关联
     */
    private Integer certId;

    public List<JobItemSetting> commitLimitJson() {
        return JsonUtils.jsonToList(commitLimit, JobItemSetting.class);
    }

    public XhyProjectDeclaration() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 所属分支机构，0 表示总会
     */
    public Integer getBranchId() {
        return this.branchId;
    }

    /**
     * 管理部门：shy_dep.xhy_secretariat_dept.id
     * <p>
     * NULL = 不限部门（有项目申报权限的管理员都能看到）；
     * 仅所属为总会（branchId=0）的申报可设置，分支机构申报强制为 NULL；
     * 部门在 shy_dep 库、申报在 xhy_declare 库，跨库只存部门 id，不做外键、不做跨库 JOIN。
     */
    public Long getManageDeptId() {
        return this.manageDeptId;
    }

    public Long getFormId() {
        return this.formId;
    }

    public String getTitle() {
        return this.title;
    }

    /**
     * 配图
     */
    public String getThumbImg() {
        return this.thumbImg;
    }

    /**
     * 申报主体类型  1团体 2个人 3 项目
     */
    public Integer getDeclarationSubject() {
        return this.declarationSubject;
    }

    /**
     * 上下线
     */
    public Boolean getPublishStatus() {
        return this.publishStatus;
    }

    /**
     * 是否隐藏上轮评审专家的姓名
     */
    public Boolean getHideLastExpertName() {
        return this.hideLastExpertName;
    }

    /**
     * 发布时间
     */
    public Date getPublishTime() {
        return this.publishTime;
    }

    /**
     * 截止时间
     */
    public Date getEndTime() {
        return this.endTime;
    }

    /**
     * 参与积分
     */
    public Float getPartakePoint() {
        return this.partakePoint;
    }

    /**
     * 备注
     */
    public String getNote() {
        return this.note;
    }

    /**
     * 申报说明，富文本。 zp_article_content表id
     */
    public Long getContentId() {
        return this.contentId;
    }

    public String getContentUrl() {
        return this.contentUrl;
    }

    /**
     * 专家评审需知-表单id
     */
    public Long getExpertAcceptanceForm() {
        return this.expertAcceptanceForm;
    }

    /**
     * 申报进度是否对用户可见
     */
    public Boolean getShowProcess() {
        return this.showProcess;
    }

    /**
     * 申报提交人： 0 允许非会员 1 仅限会员 2仅限单位会员
     */
    public Integer getApplySubmitCheck() {
        return this.applySubmitCheck;
    }

    public String getCommitLimit() {
        return this.commitLimit;
    }

    /**
     * 开启文件水印
     */
    public Boolean getOpenWaterMark() {
        return this.openWaterMark;
    }

    /**
     * 水印文字
     */
    public String getWaterMark() {
        return this.waterMark;
    }

    /**
     * 是否能重复提交
     */
    public Boolean getCanResubmit() {
        return this.canResubmit;
    }

    /**
     * 流程ID
     */
    public Integer getProcessTemplateId() {
        return this.processTemplateId;
    }

    /**
     * 申报单位： 0 允许非会员 1 仅限会员
     */
    public Integer getApplyCompanyCheck() {
        return this.applyCompanyCheck;
    }

    /**
     * 申报人员： 0 允许非会员 1 仅限会员
     */
    public Integer getApplyUserCheck() {
        return this.applyUserCheck;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public Boolean getDeleted() {
        return this.deleted;
    }

    /**
     * 是否限制申报人员不能重复
     */
    public Boolean getIsDistinctUser() {
        return this.isDistinctUser;
    }

    /**
     * 专家评审打分是否去掉最低/最高分
     */
    public Boolean getIsTrimMean() {
        return this.isTrimMean;
    }

    /**
     * 重提截止时间
     */
    public Date getResubmitDeadlineTime() {
        return this.resubmitDeadlineTime;
    }

    /**
     * 是否校验项目重名
     */
    public Boolean getIsCheckRepeat() {
        return this.isCheckRepeat;
    }

    /**
     * 是否开启多工作组 0=关闭(仅一个默认组) 1=开启
     */
    public Boolean getEnableMultiWorkGroup() {
        return this.enableMultiWorkGroup;
    }

    /**
     * 是否开启盲评
     */
    public Boolean getBlindReviewEnabled() {
        return this.blindReviewEnabled;
    }

    /**
     * 是否允许专家修改评审
     */
    public Boolean getCommentEditable() {
        return this.commentEditable;
    }

    /**
     * 是否开启申报合并 0=关闭 1=开启
     */
    public Boolean getEnableMerge() {
        return this.enableMerge;
    }

    /**
     * 获得证书（关联 zp_cert.id），0 表示未关联
     */
    public Integer getCertId() {
        return this.certId;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 所属分支机构，0 表示总会
     */
    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    /**
     * 管理部门：shy_dep.xhy_secretariat_dept.id
     * <p>
     * NULL = 不限部门（有项目申报权限的管理员都能看到）；
     * 仅所属为总会（branchId=0）的申报可设置，分支机构申报强制为 NULL；
     * 部门在 shy_dep 库、申报在 xhy_declare 库，跨库只存部门 id，不做外键、不做跨库 JOIN。
     */
    public void setManageDeptId(final Long manageDeptId) {
        this.manageDeptId = manageDeptId;
    }

    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    /**
     * 配图
     */
    public void setThumbImg(final String thumbImg) {
        this.thumbImg = thumbImg;
    }

    /**
     * 申报主体类型  1团体 2个人 3 项目
     */
    public void setDeclarationSubject(final Integer declarationSubject) {
        this.declarationSubject = declarationSubject;
    }

    /**
     * 上下线
     */
    public void setPublishStatus(final Boolean publishStatus) {
        this.publishStatus = publishStatus;
    }

    /**
     * 是否隐藏上轮评审专家的姓名
     */
    public void setHideLastExpertName(final Boolean hideLastExpertName) {
        this.hideLastExpertName = hideLastExpertName;
    }

    /**
     * 发布时间
     */
    public void setPublishTime(final Date publishTime) {
        this.publishTime = publishTime;
    }

    /**
     * 截止时间
     */
    public void setEndTime(final Date endTime) {
        this.endTime = endTime;
    }

    /**
     * 参与积分
     */
    public void setPartakePoint(final Float partakePoint) {
        this.partakePoint = partakePoint;
    }

    /**
     * 备注
     */
    public void setNote(final String note) {
        this.note = note;
    }

    /**
     * 申报说明，富文本。 zp_article_content表id
     */
    public void setContentId(final Long contentId) {
        this.contentId = contentId;
    }

    public void setContentUrl(final String contentUrl) {
        this.contentUrl = contentUrl;
    }

    /**
     * 专家评审需知-表单id
     */
    public void setExpertAcceptanceForm(final Long expertAcceptanceForm) {
        this.expertAcceptanceForm = expertAcceptanceForm;
    }

    /**
     * 申报进度是否对用户可见
     */
    public void setShowProcess(final Boolean showProcess) {
        this.showProcess = showProcess;
    }

    /**
     * 申报提交人： 0 允许非会员 1 仅限会员 2仅限单位会员
     */
    public void setApplySubmitCheck(final Integer applySubmitCheck) {
        this.applySubmitCheck = applySubmitCheck;
    }

    public void setCommitLimit(final String commitLimit) {
        this.commitLimit = commitLimit;
    }

    /**
     * 开启文件水印
     */
    public void setOpenWaterMark(final Boolean openWaterMark) {
        this.openWaterMark = openWaterMark;
    }

    /**
     * 水印文字
     */
    public void setWaterMark(final String waterMark) {
        this.waterMark = waterMark;
    }

    /**
     * 是否能重复提交
     */
    public void setCanResubmit(final Boolean canResubmit) {
        this.canResubmit = canResubmit;
    }

    /**
     * 流程ID
     */
    public void setProcessTemplateId(final Integer processTemplateId) {
        this.processTemplateId = processTemplateId;
    }

    /**
     * 申报单位： 0 允许非会员 1 仅限会员
     */
    public void setApplyCompanyCheck(final Integer applyCompanyCheck) {
        this.applyCompanyCheck = applyCompanyCheck;
    }

    /**
     * 申报人员： 0 允许非会员 1 仅限会员
     */
    public void setApplyUserCheck(final Integer applyUserCheck) {
        this.applyUserCheck = applyUserCheck;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    /**
     * 是否限制申报人员不能重复
     */
    public void setIsDistinctUser(final Boolean isDistinctUser) {
        this.isDistinctUser = isDistinctUser;
    }

    /**
     * 专家评审打分是否去掉最低/最高分
     */
    public void setIsTrimMean(final Boolean isTrimMean) {
        this.isTrimMean = isTrimMean;
    }

    /**
     * 重提截止时间
     */
    public void setResubmitDeadlineTime(final Date resubmitDeadlineTime) {
        this.resubmitDeadlineTime = resubmitDeadlineTime;
    }

    /**
     * 是否校验项目重名
     */
    public void setIsCheckRepeat(final Boolean isCheckRepeat) {
        this.isCheckRepeat = isCheckRepeat;
    }

    /**
     * 是否开启多工作组 0=关闭(仅一个默认组) 1=开启
     */
    public void setEnableMultiWorkGroup(final Boolean enableMultiWorkGroup) {
        this.enableMultiWorkGroup = enableMultiWorkGroup;
    }

    /**
     * 是否开启盲评
     */
    public void setBlindReviewEnabled(final Boolean blindReviewEnabled) {
        this.blindReviewEnabled = blindReviewEnabled;
    }

    /**
     * 是否允许专家修改评审
     */
    public void setCommentEditable(final Boolean commentEditable) {
        this.commentEditable = commentEditable;
    }

    /**
     * 是否开启申报合并 0=关闭 1=开启
     */
    public void setEnableMerge(final Boolean enableMerge) {
        this.enableMerge = enableMerge;
    }

    /**
     * 获得证书（关联 zp_cert.id），0 表示未关联
     */
    public void setCertId(final Integer certId) {
        this.certId = certId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyProjectDeclaration)) return false;
        final XhyProjectDeclaration other = (XhyProjectDeclaration) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$manageDeptId = this.getManageDeptId();
        final Object other$manageDeptId = other.getManageDeptId();
        if (this$manageDeptId == null ? other$manageDeptId != null : !this$manageDeptId.equals(other$manageDeptId)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$declarationSubject = this.getDeclarationSubject();
        final Object other$declarationSubject = other.getDeclarationSubject();
        if (this$declarationSubject == null ? other$declarationSubject != null : !this$declarationSubject.equals(other$declarationSubject)) return false;
        final Object this$publishStatus = this.getPublishStatus();
        final Object other$publishStatus = other.getPublishStatus();
        if (this$publishStatus == null ? other$publishStatus != null : !this$publishStatus.equals(other$publishStatus)) return false;
        final Object this$hideLastExpertName = this.getHideLastExpertName();
        final Object other$hideLastExpertName = other.getHideLastExpertName();
        if (this$hideLastExpertName == null ? other$hideLastExpertName != null : !this$hideLastExpertName.equals(other$hideLastExpertName)) return false;
        final Object this$partakePoint = this.getPartakePoint();
        final Object other$partakePoint = other.getPartakePoint();
        if (this$partakePoint == null ? other$partakePoint != null : !this$partakePoint.equals(other$partakePoint)) return false;
        final Object this$contentId = this.getContentId();
        final Object other$contentId = other.getContentId();
        if (this$contentId == null ? other$contentId != null : !this$contentId.equals(other$contentId)) return false;
        final Object this$expertAcceptanceForm = this.getExpertAcceptanceForm();
        final Object other$expertAcceptanceForm = other.getExpertAcceptanceForm();
        if (this$expertAcceptanceForm == null ? other$expertAcceptanceForm != null : !this$expertAcceptanceForm.equals(other$expertAcceptanceForm)) return false;
        final Object this$showProcess = this.getShowProcess();
        final Object other$showProcess = other.getShowProcess();
        if (this$showProcess == null ? other$showProcess != null : !this$showProcess.equals(other$showProcess)) return false;
        final Object this$applySubmitCheck = this.getApplySubmitCheck();
        final Object other$applySubmitCheck = other.getApplySubmitCheck();
        if (this$applySubmitCheck == null ? other$applySubmitCheck != null : !this$applySubmitCheck.equals(other$applySubmitCheck)) return false;
        final Object this$openWaterMark = this.getOpenWaterMark();
        final Object other$openWaterMark = other.getOpenWaterMark();
        if (this$openWaterMark == null ? other$openWaterMark != null : !this$openWaterMark.equals(other$openWaterMark)) return false;
        final Object this$canResubmit = this.getCanResubmit();
        final Object other$canResubmit = other.getCanResubmit();
        if (this$canResubmit == null ? other$canResubmit != null : !this$canResubmit.equals(other$canResubmit)) return false;
        final Object this$processTemplateId = this.getProcessTemplateId();
        final Object other$processTemplateId = other.getProcessTemplateId();
        if (this$processTemplateId == null ? other$processTemplateId != null : !this$processTemplateId.equals(other$processTemplateId)) return false;
        final Object this$applyCompanyCheck = this.getApplyCompanyCheck();
        final Object other$applyCompanyCheck = other.getApplyCompanyCheck();
        if (this$applyCompanyCheck == null ? other$applyCompanyCheck != null : !this$applyCompanyCheck.equals(other$applyCompanyCheck)) return false;
        final Object this$applyUserCheck = this.getApplyUserCheck();
        final Object other$applyUserCheck = other.getApplyUserCheck();
        if (this$applyUserCheck == null ? other$applyUserCheck != null : !this$applyUserCheck.equals(other$applyUserCheck)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$isDistinctUser = this.getIsDistinctUser();
        final Object other$isDistinctUser = other.getIsDistinctUser();
        if (this$isDistinctUser == null ? other$isDistinctUser != null : !this$isDistinctUser.equals(other$isDistinctUser)) return false;
        final Object this$isTrimMean = this.getIsTrimMean();
        final Object other$isTrimMean = other.getIsTrimMean();
        if (this$isTrimMean == null ? other$isTrimMean != null : !this$isTrimMean.equals(other$isTrimMean)) return false;
        final Object this$isCheckRepeat = this.getIsCheckRepeat();
        final Object other$isCheckRepeat = other.getIsCheckRepeat();
        if (this$isCheckRepeat == null ? other$isCheckRepeat != null : !this$isCheckRepeat.equals(other$isCheckRepeat)) return false;
        final Object this$enableMultiWorkGroup = this.getEnableMultiWorkGroup();
        final Object other$enableMultiWorkGroup = other.getEnableMultiWorkGroup();
        if (this$enableMultiWorkGroup == null ? other$enableMultiWorkGroup != null : !this$enableMultiWorkGroup.equals(other$enableMultiWorkGroup)) return false;
        final Object this$blindReviewEnabled = this.getBlindReviewEnabled();
        final Object other$blindReviewEnabled = other.getBlindReviewEnabled();
        if (this$blindReviewEnabled == null ? other$blindReviewEnabled != null : !this$blindReviewEnabled.equals(other$blindReviewEnabled)) return false;
        final Object this$commentEditable = this.getCommentEditable();
        final Object other$commentEditable = other.getCommentEditable();
        if (this$commentEditable == null ? other$commentEditable != null : !this$commentEditable.equals(other$commentEditable)) return false;
        final Object this$enableMerge = this.getEnableMerge();
        final Object other$enableMerge = other.getEnableMerge();
        if (this$enableMerge == null ? other$enableMerge != null : !this$enableMerge.equals(other$enableMerge)) return false;
        final Object this$certId = this.getCertId();
        final Object other$certId = other.getCertId();
        if (this$certId == null ? other$certId != null : !this$certId.equals(other$certId)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$thumbImg = this.getThumbImg();
        final Object other$thumbImg = other.getThumbImg();
        if (this$thumbImg == null ? other$thumbImg != null : !this$thumbImg.equals(other$thumbImg)) return false;
        final Object this$publishTime = this.getPublishTime();
        final Object other$publishTime = other.getPublishTime();
        if (this$publishTime == null ? other$publishTime != null : !this$publishTime.equals(other$publishTime)) return false;
        final Object this$endTime = this.getEndTime();
        final Object other$endTime = other.getEndTime();
        if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
        final Object this$note = this.getNote();
        final Object other$note = other.getNote();
        if (this$note == null ? other$note != null : !this$note.equals(other$note)) return false;
        final Object this$contentUrl = this.getContentUrl();
        final Object other$contentUrl = other.getContentUrl();
        if (this$contentUrl == null ? other$contentUrl != null : !this$contentUrl.equals(other$contentUrl)) return false;
        final Object this$commitLimit = this.getCommitLimit();
        final Object other$commitLimit = other.getCommitLimit();
        if (this$commitLimit == null ? other$commitLimit != null : !this$commitLimit.equals(other$commitLimit)) return false;
        final Object this$waterMark = this.getWaterMark();
        final Object other$waterMark = other.getWaterMark();
        if (this$waterMark == null ? other$waterMark != null : !this$waterMark.equals(other$waterMark)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$resubmitDeadlineTime = this.getResubmitDeadlineTime();
        final Object other$resubmitDeadlineTime = other.getResubmitDeadlineTime();
        if (this$resubmitDeadlineTime == null ? other$resubmitDeadlineTime != null : !this$resubmitDeadlineTime.equals(other$resubmitDeadlineTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyProjectDeclaration;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $manageDeptId = this.getManageDeptId();
        result = result * PRIME + ($manageDeptId == null ? 43 : $manageDeptId.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $declarationSubject = this.getDeclarationSubject();
        result = result * PRIME + ($declarationSubject == null ? 43 : $declarationSubject.hashCode());
        final Object $publishStatus = this.getPublishStatus();
        result = result * PRIME + ($publishStatus == null ? 43 : $publishStatus.hashCode());
        final Object $hideLastExpertName = this.getHideLastExpertName();
        result = result * PRIME + ($hideLastExpertName == null ? 43 : $hideLastExpertName.hashCode());
        final Object $partakePoint = this.getPartakePoint();
        result = result * PRIME + ($partakePoint == null ? 43 : $partakePoint.hashCode());
        final Object $contentId = this.getContentId();
        result = result * PRIME + ($contentId == null ? 43 : $contentId.hashCode());
        final Object $expertAcceptanceForm = this.getExpertAcceptanceForm();
        result = result * PRIME + ($expertAcceptanceForm == null ? 43 : $expertAcceptanceForm.hashCode());
        final Object $showProcess = this.getShowProcess();
        result = result * PRIME + ($showProcess == null ? 43 : $showProcess.hashCode());
        final Object $applySubmitCheck = this.getApplySubmitCheck();
        result = result * PRIME + ($applySubmitCheck == null ? 43 : $applySubmitCheck.hashCode());
        final Object $openWaterMark = this.getOpenWaterMark();
        result = result * PRIME + ($openWaterMark == null ? 43 : $openWaterMark.hashCode());
        final Object $canResubmit = this.getCanResubmit();
        result = result * PRIME + ($canResubmit == null ? 43 : $canResubmit.hashCode());
        final Object $processTemplateId = this.getProcessTemplateId();
        result = result * PRIME + ($processTemplateId == null ? 43 : $processTemplateId.hashCode());
        final Object $applyCompanyCheck = this.getApplyCompanyCheck();
        result = result * PRIME + ($applyCompanyCheck == null ? 43 : $applyCompanyCheck.hashCode());
        final Object $applyUserCheck = this.getApplyUserCheck();
        result = result * PRIME + ($applyUserCheck == null ? 43 : $applyUserCheck.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $isDistinctUser = this.getIsDistinctUser();
        result = result * PRIME + ($isDistinctUser == null ? 43 : $isDistinctUser.hashCode());
        final Object $isTrimMean = this.getIsTrimMean();
        result = result * PRIME + ($isTrimMean == null ? 43 : $isTrimMean.hashCode());
        final Object $isCheckRepeat = this.getIsCheckRepeat();
        result = result * PRIME + ($isCheckRepeat == null ? 43 : $isCheckRepeat.hashCode());
        final Object $enableMultiWorkGroup = this.getEnableMultiWorkGroup();
        result = result * PRIME + ($enableMultiWorkGroup == null ? 43 : $enableMultiWorkGroup.hashCode());
        final Object $blindReviewEnabled = this.getBlindReviewEnabled();
        result = result * PRIME + ($blindReviewEnabled == null ? 43 : $blindReviewEnabled.hashCode());
        final Object $commentEditable = this.getCommentEditable();
        result = result * PRIME + ($commentEditable == null ? 43 : $commentEditable.hashCode());
        final Object $enableMerge = this.getEnableMerge();
        result = result * PRIME + ($enableMerge == null ? 43 : $enableMerge.hashCode());
        final Object $certId = this.getCertId();
        result = result * PRIME + ($certId == null ? 43 : $certId.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $thumbImg = this.getThumbImg();
        result = result * PRIME + ($thumbImg == null ? 43 : $thumbImg.hashCode());
        final Object $publishTime = this.getPublishTime();
        result = result * PRIME + ($publishTime == null ? 43 : $publishTime.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        final Object $note = this.getNote();
        result = result * PRIME + ($note == null ? 43 : $note.hashCode());
        final Object $contentUrl = this.getContentUrl();
        result = result * PRIME + ($contentUrl == null ? 43 : $contentUrl.hashCode());
        final Object $commitLimit = this.getCommitLimit();
        result = result * PRIME + ($commitLimit == null ? 43 : $commitLimit.hashCode());
        final Object $waterMark = this.getWaterMark();
        result = result * PRIME + ($waterMark == null ? 43 : $waterMark.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $resubmitDeadlineTime = this.getResubmitDeadlineTime();
        result = result * PRIME + ($resubmitDeadlineTime == null ? 43 : $resubmitDeadlineTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyProjectDeclaration(id=" + this.getId() + ", shId=" + this.getShId() + ", branchId=" + this.getBranchId() + ", manageDeptId=" + this.getManageDeptId() + ", formId=" + this.getFormId() + ", title=" + this.getTitle() + ", thumbImg=" + this.getThumbImg() + ", declarationSubject=" + this.getDeclarationSubject() + ", publishStatus=" + this.getPublishStatus() + ", hideLastExpertName=" + this.getHideLastExpertName() + ", publishTime=" + this.getPublishTime() + ", endTime=" + this.getEndTime() + ", partakePoint=" + this.getPartakePoint() + ", note=" + this.getNote() + ", contentId=" + this.getContentId() + ", contentUrl=" + this.getContentUrl() + ", expertAcceptanceForm=" + this.getExpertAcceptanceForm() + ", showProcess=" + this.getShowProcess() + ", applySubmitCheck=" + this.getApplySubmitCheck() + ", commitLimit=" + this.getCommitLimit() + ", openWaterMark=" + this.getOpenWaterMark() + ", waterMark=" + this.getWaterMark() + ", canResubmit=" + this.getCanResubmit() + ", processTemplateId=" + this.getProcessTemplateId() + ", applyCompanyCheck=" + this.getApplyCompanyCheck() + ", applyUserCheck=" + this.getApplyUserCheck() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", isDistinctUser=" + this.getIsDistinctUser() + ", isTrimMean=" + this.getIsTrimMean() + ", resubmitDeadlineTime=" + this.getResubmitDeadlineTime() + ", isCheckRepeat=" + this.getIsCheckRepeat() + ", enableMultiWorkGroup=" + this.getEnableMultiWorkGroup() + ", blindReviewEnabled=" + this.getBlindReviewEnabled() + ", commentEditable=" + this.getCommentEditable() + ", enableMerge=" + this.getEnableMerge() + ", certId=" + this.getCertId() + ")";
    }
}
