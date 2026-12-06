package com.shy.db.vo;

import com.shy.common.process.enums.ProcessStatusEnum;
import com.shy.common.process.enums.ProcessTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Date;

/**
 * 会员申请流程列表。
 */
public class MemberProcessListVo {
    @Schema(description = "申请记录id")
    private Long subjectId;
    @Schema(description = "流程实例id")
    private Long processId;
    @Schema(description = "流程类型：0入会申请 8任职申请 10会员变更申请 15退会申请")
    private Integer processType;

    @Schema(description = "流程类型名称")
    public String getProcessTypeShow() {
        ProcessTypeEnum typeEnum = ProcessTypeEnum.findByType(processType);
        return typeEnum == null ? "" : typeEnum.getDesc();
    }

    @Schema(description = "流程状态：0审批中 1通过 -1驳回 -2未通过")
    private Integer processStatus;

    @Schema(description = "流程状态名称")
    public String getProcessStatusShow() {
        ProcessStatusEnum statusEnum = ProcessStatusEnum.getByType(processStatus);
        return statusEnum == null ? "" : statusEnum.getDesc();
    }

    @Schema(description = "申请人名称")
    private String applyUserName;
    @Schema(description = "申请时间")
    private Date createTime;

    public MemberProcessListVo() {
    }

    public Long getSubjectId() {
        return this.subjectId;
    }

    public Long getProcessId() {
        return this.processId;
    }

    public Integer getProcessType() {
        return this.processType;
    }

    public Integer getProcessStatus() {
        return this.processStatus;
    }

    public String getApplyUserName() {
        return this.applyUserName;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
    }

    public void setProcessId(final Long processId) {
        this.processId = processId;
    }

    public void setProcessType(final Integer processType) {
        this.processType = processType;
    }

    public void setProcessStatus(final Integer processStatus) {
        this.processStatus = processStatus;
    }

    public void setApplyUserName(final String applyUserName) {
        this.applyUserName = applyUserName;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberProcessListVo)) return false;
        final MemberProcessListVo other = (MemberProcessListVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$subjectId = this.getSubjectId();
        final Object other$subjectId = other.getSubjectId();
        if (this$subjectId == null ? other$subjectId != null : !this$subjectId.equals(other$subjectId)) return false;
        final Object this$processId = this.getProcessId();
        final Object other$processId = other.getProcessId();
        if (this$processId == null ? other$processId != null : !this$processId.equals(other$processId)) return false;
        final Object this$processType = this.getProcessType();
        final Object other$processType = other.getProcessType();
        if (this$processType == null ? other$processType != null : !this$processType.equals(other$processType)) return false;
        final Object this$processStatus = this.getProcessStatus();
        final Object other$processStatus = other.getProcessStatus();
        if (this$processStatus == null ? other$processStatus != null : !this$processStatus.equals(other$processStatus)) return false;
        final Object this$applyUserName = this.getApplyUserName();
        final Object other$applyUserName = other.getApplyUserName();
        if (this$applyUserName == null ? other$applyUserName != null : !this$applyUserName.equals(other$applyUserName)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberProcessListVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $subjectId = this.getSubjectId();
        result = result * PRIME + ($subjectId == null ? 43 : $subjectId.hashCode());
        final Object $processId = this.getProcessId();
        result = result * PRIME + ($processId == null ? 43 : $processId.hashCode());
        final Object $processType = this.getProcessType();
        result = result * PRIME + ($processType == null ? 43 : $processType.hashCode());
        final Object $processStatus = this.getProcessStatus();
        result = result * PRIME + ($processStatus == null ? 43 : $processStatus.hashCode());
        final Object $applyUserName = this.getApplyUserName();
        result = result * PRIME + ($applyUserName == null ? 43 : $applyUserName.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberProcessListVo(subjectId=" + this.getSubjectId() + ", processId=" + this.getProcessId() + ", processType=" + this.getProcessType() + ", processStatus=" + this.getProcessStatus() + ", applyUserName=" + this.getApplyUserName() + ", createTime=" + this.getCreateTime() + ")";
    }
}
