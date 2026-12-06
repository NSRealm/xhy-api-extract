package com.shy.db.vo;

import com.shy.common.process.ProcessUserBo;
import com.shy.common.process.enums.ProcessStatusEnum;
import com.shy.db.entity.XhyFormAnswer;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

public class XhyOaApplyVo implements Serializable {
    private Long id;
    @NotNull(message = "shId不能为空！")
    private Integer shId;
    /**
     * 流程ID
     */
    private Long processId;
    private Long formId;
    /**
     * 申请用户ID
     */
    private Long applyUser;
    private String applyUserName;
    /**
     * oa模板id
     */
    private Long applyTemplateId;
    /**
     * 申请事项
     */
    private String applyReason;
    /**
     * 申请附件
     */
    private String attachment;
    /**
     * 发起分会id：0=总会，>0=具体分支机构
     */
    private Integer branchId;
    /**
     * 发起分会名称：列表展示用，由服务端按批回填（不落库）
     */
    private String branchName;
    private Date createTime;
    private Date updateTime;
    private Boolean deleted;
    private String formTitle;
    /**
     * 当前审批人
     */
    private ProcessUserBo processUserBo;
    private Integer processStatus;
    private String processStatusShow;
    private XhyFormAnswer formAnswers;

    public String getProcessStatusShow() {
        ProcessStatusEnum statusEnum = ProcessStatusEnum.getByType(processStatus);
        return statusEnum != null ? statusEnum.getDesc() : "";
    }

    public XhyOaApplyVo() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 流程ID
     */
    public Long getProcessId() {
        return this.processId;
    }

    public Long getFormId() {
        return this.formId;
    }

    /**
     * 申请用户ID
     */
    public Long getApplyUser() {
        return this.applyUser;
    }

    public String getApplyUserName() {
        return this.applyUserName;
    }

    /**
     * oa模板id
     */
    public Long getApplyTemplateId() {
        return this.applyTemplateId;
    }

    /**
     * 申请事项
     */
    public String getApplyReason() {
        return this.applyReason;
    }

    /**
     * 申请附件
     */
    public String getAttachment() {
        return this.attachment;
    }

    /**
     * 发起分会id：0=总会，>0=具体分支机构
     */
    public Integer getBranchId() {
        return this.branchId;
    }

    /**
     * 发起分会名称：列表展示用，由服务端按批回填（不落库）
     */
    public String getBranchName() {
        return this.branchName;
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

    public String getFormTitle() {
        return this.formTitle;
    }

    /**
     * 当前审批人
     */
    public ProcessUserBo getProcessUserBo() {
        return this.processUserBo;
    }

    public Integer getProcessStatus() {
        return this.processStatus;
    }

    public XhyFormAnswer getFormAnswers() {
        return this.formAnswers;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 流程ID
     */
    public void setProcessId(final Long processId) {
        this.processId = processId;
    }

    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    /**
     * 申请用户ID
     */
    public void setApplyUser(final Long applyUser) {
        this.applyUser = applyUser;
    }

    public void setApplyUserName(final String applyUserName) {
        this.applyUserName = applyUserName;
    }

    /**
     * oa模板id
     */
    public void setApplyTemplateId(final Long applyTemplateId) {
        this.applyTemplateId = applyTemplateId;
    }

    /**
     * 申请事项
     */
    public void setApplyReason(final String applyReason) {
        this.applyReason = applyReason;
    }

    /**
     * 申请附件
     */
    public void setAttachment(final String attachment) {
        this.attachment = attachment;
    }

    /**
     * 发起分会id：0=总会，>0=具体分支机构
     */
    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    /**
     * 发起分会名称：列表展示用，由服务端按批回填（不落库）
     */
    public void setBranchName(final String branchName) {
        this.branchName = branchName;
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

    public void setFormTitle(final String formTitle) {
        this.formTitle = formTitle;
    }

    /**
     * 当前审批人
     */
    public void setProcessUserBo(final ProcessUserBo processUserBo) {
        this.processUserBo = processUserBo;
    }

    public void setProcessStatus(final Integer processStatus) {
        this.processStatus = processStatus;
    }

    public void setProcessStatusShow(final String processStatusShow) {
        this.processStatusShow = processStatusShow;
    }

    public void setFormAnswers(final XhyFormAnswer formAnswers) {
        this.formAnswers = formAnswers;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyOaApplyVo)) return false;
        final XhyOaApplyVo other = (XhyOaApplyVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$processId = this.getProcessId();
        final Object other$processId = other.getProcessId();
        if (this$processId == null ? other$processId != null : !this$processId.equals(other$processId)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$applyUser = this.getApplyUser();
        final Object other$applyUser = other.getApplyUser();
        if (this$applyUser == null ? other$applyUser != null : !this$applyUser.equals(other$applyUser)) return false;
        final Object this$applyTemplateId = this.getApplyTemplateId();
        final Object other$applyTemplateId = other.getApplyTemplateId();
        if (this$applyTemplateId == null ? other$applyTemplateId != null : !this$applyTemplateId.equals(other$applyTemplateId)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$processStatus = this.getProcessStatus();
        final Object other$processStatus = other.getProcessStatus();
        if (this$processStatus == null ? other$processStatus != null : !this$processStatus.equals(other$processStatus)) return false;
        final Object this$applyUserName = this.getApplyUserName();
        final Object other$applyUserName = other.getApplyUserName();
        if (this$applyUserName == null ? other$applyUserName != null : !this$applyUserName.equals(other$applyUserName)) return false;
        final Object this$applyReason = this.getApplyReason();
        final Object other$applyReason = other.getApplyReason();
        if (this$applyReason == null ? other$applyReason != null : !this$applyReason.equals(other$applyReason)) return false;
        final Object this$attachment = this.getAttachment();
        final Object other$attachment = other.getAttachment();
        if (this$attachment == null ? other$attachment != null : !this$attachment.equals(other$attachment)) return false;
        final Object this$branchName = this.getBranchName();
        final Object other$branchName = other.getBranchName();
        if (this$branchName == null ? other$branchName != null : !this$branchName.equals(other$branchName)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$formTitle = this.getFormTitle();
        final Object other$formTitle = other.getFormTitle();
        if (this$formTitle == null ? other$formTitle != null : !this$formTitle.equals(other$formTitle)) return false;
        final Object this$processUserBo = this.getProcessUserBo();
        final Object other$processUserBo = other.getProcessUserBo();
        if (this$processUserBo == null ? other$processUserBo != null : !this$processUserBo.equals(other$processUserBo)) return false;
        final Object this$processStatusShow = this.getProcessStatusShow();
        final Object other$processStatusShow = other.getProcessStatusShow();
        if (this$processStatusShow == null ? other$processStatusShow != null : !this$processStatusShow.equals(other$processStatusShow)) return false;
        final Object this$formAnswers = this.getFormAnswers();
        final Object other$formAnswers = other.getFormAnswers();
        if (this$formAnswers == null ? other$formAnswers != null : !this$formAnswers.equals(other$formAnswers)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyOaApplyVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $processId = this.getProcessId();
        result = result * PRIME + ($processId == null ? 43 : $processId.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $applyUser = this.getApplyUser();
        result = result * PRIME + ($applyUser == null ? 43 : $applyUser.hashCode());
        final Object $applyTemplateId = this.getApplyTemplateId();
        result = result * PRIME + ($applyTemplateId == null ? 43 : $applyTemplateId.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $processStatus = this.getProcessStatus();
        result = result * PRIME + ($processStatus == null ? 43 : $processStatus.hashCode());
        final Object $applyUserName = this.getApplyUserName();
        result = result * PRIME + ($applyUserName == null ? 43 : $applyUserName.hashCode());
        final Object $applyReason = this.getApplyReason();
        result = result * PRIME + ($applyReason == null ? 43 : $applyReason.hashCode());
        final Object $attachment = this.getAttachment();
        result = result * PRIME + ($attachment == null ? 43 : $attachment.hashCode());
        final Object $branchName = this.getBranchName();
        result = result * PRIME + ($branchName == null ? 43 : $branchName.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $formTitle = this.getFormTitle();
        result = result * PRIME + ($formTitle == null ? 43 : $formTitle.hashCode());
        final Object $processUserBo = this.getProcessUserBo();
        result = result * PRIME + ($processUserBo == null ? 43 : $processUserBo.hashCode());
        final Object $processStatusShow = this.getProcessStatusShow();
        result = result * PRIME + ($processStatusShow == null ? 43 : $processStatusShow.hashCode());
        final Object $formAnswers = this.getFormAnswers();
        result = result * PRIME + ($formAnswers == null ? 43 : $formAnswers.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyOaApplyVo(id=" + this.getId() + ", shId=" + this.getShId() + ", processId=" + this.getProcessId() + ", formId=" + this.getFormId() + ", applyUser=" + this.getApplyUser() + ", applyUserName=" + this.getApplyUserName() + ", applyTemplateId=" + this.getApplyTemplateId() + ", applyReason=" + this.getApplyReason() + ", attachment=" + this.getAttachment() + ", branchId=" + this.getBranchId() + ", branchName=" + this.getBranchName() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", formTitle=" + this.getFormTitle() + ", processUserBo=" + this.getProcessUserBo() + ", processStatus=" + this.getProcessStatus() + ", processStatusShow=" + this.getProcessStatusShow() + ", formAnswers=" + this.getFormAnswers() + ")";
    }
}
