package com.declare.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 专家评审汇总dto
 * @author ：ZhaoYuhao
 * @date   ：2025/10/28 11:18
 */
@Schema(description = "专家评审汇总dto")
public class ExpertAuditStatDto implements Serializable {
    @Schema(description = "评审主体名称")
    private String declarer;
    @Schema(description = "评审时间")
    private Date auditTime;
    @Schema(description = "评审节点名称")
    private String nodeName;
    @Schema(description = "评审分数")
    private BigDecimal score;
    @Schema(description = "评审结果")
    private String auditResult;
    @Schema(description = "评审意见")
    private String auditRemark;
    @Schema(description = "评审状态 0-待评审 1-已评审")
    private Integer auditStatus;
    @Schema(description = "申报记录id")
    private Long recordId;
    @Schema(description = "流程审批记录id")
    private Long processLogId;
    @Schema(description = "专家评审表单id")
    private Long formId;

    public ExpertAuditStatDto() {
    }

    public String getDeclarer() {
        return this.declarer;
    }

    public Date getAuditTime() {
        return this.auditTime;
    }

    public String getNodeName() {
        return this.nodeName;
    }

    public BigDecimal getScore() {
        return this.score;
    }

    public String getAuditResult() {
        return this.auditResult;
    }

    public String getAuditRemark() {
        return this.auditRemark;
    }

    public Integer getAuditStatus() {
        return this.auditStatus;
    }

    public Long getRecordId() {
        return this.recordId;
    }

    public Long getProcessLogId() {
        return this.processLogId;
    }

    public Long getFormId() {
        return this.formId;
    }

    public void setDeclarer(final String declarer) {
        this.declarer = declarer;
    }

    public void setAuditTime(final Date auditTime) {
        this.auditTime = auditTime;
    }

    public void setNodeName(final String nodeName) {
        this.nodeName = nodeName;
    }

    public void setScore(final BigDecimal score) {
        this.score = score;
    }

    public void setAuditResult(final String auditResult) {
        this.auditResult = auditResult;
    }

    public void setAuditRemark(final String auditRemark) {
        this.auditRemark = auditRemark;
    }

    public void setAuditStatus(final Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    public void setRecordId(final Long recordId) {
        this.recordId = recordId;
    }

    public void setProcessLogId(final Long processLogId) {
        this.processLogId = processLogId;
    }

    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ExpertAuditStatDto)) return false;
        final ExpertAuditStatDto other = (ExpertAuditStatDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$auditStatus = this.getAuditStatus();
        final Object other$auditStatus = other.getAuditStatus();
        if (this$auditStatus == null ? other$auditStatus != null : !this$auditStatus.equals(other$auditStatus)) return false;
        final Object this$recordId = this.getRecordId();
        final Object other$recordId = other.getRecordId();
        if (this$recordId == null ? other$recordId != null : !this$recordId.equals(other$recordId)) return false;
        final Object this$processLogId = this.getProcessLogId();
        final Object other$processLogId = other.getProcessLogId();
        if (this$processLogId == null ? other$processLogId != null : !this$processLogId.equals(other$processLogId)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$declarer = this.getDeclarer();
        final Object other$declarer = other.getDeclarer();
        if (this$declarer == null ? other$declarer != null : !this$declarer.equals(other$declarer)) return false;
        final Object this$auditTime = this.getAuditTime();
        final Object other$auditTime = other.getAuditTime();
        if (this$auditTime == null ? other$auditTime != null : !this$auditTime.equals(other$auditTime)) return false;
        final Object this$nodeName = this.getNodeName();
        final Object other$nodeName = other.getNodeName();
        if (this$nodeName == null ? other$nodeName != null : !this$nodeName.equals(other$nodeName)) return false;
        final Object this$score = this.getScore();
        final Object other$score = other.getScore();
        if (this$score == null ? other$score != null : !this$score.equals(other$score)) return false;
        final Object this$auditResult = this.getAuditResult();
        final Object other$auditResult = other.getAuditResult();
        if (this$auditResult == null ? other$auditResult != null : !this$auditResult.equals(other$auditResult)) return false;
        final Object this$auditRemark = this.getAuditRemark();
        final Object other$auditRemark = other.getAuditRemark();
        if (this$auditRemark == null ? other$auditRemark != null : !this$auditRemark.equals(other$auditRemark)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ExpertAuditStatDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $auditStatus = this.getAuditStatus();
        result = result * PRIME + ($auditStatus == null ? 43 : $auditStatus.hashCode());
        final Object $recordId = this.getRecordId();
        result = result * PRIME + ($recordId == null ? 43 : $recordId.hashCode());
        final Object $processLogId = this.getProcessLogId();
        result = result * PRIME + ($processLogId == null ? 43 : $processLogId.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $declarer = this.getDeclarer();
        result = result * PRIME + ($declarer == null ? 43 : $declarer.hashCode());
        final Object $auditTime = this.getAuditTime();
        result = result * PRIME + ($auditTime == null ? 43 : $auditTime.hashCode());
        final Object $nodeName = this.getNodeName();
        result = result * PRIME + ($nodeName == null ? 43 : $nodeName.hashCode());
        final Object $score = this.getScore();
        result = result * PRIME + ($score == null ? 43 : $score.hashCode());
        final Object $auditResult = this.getAuditResult();
        result = result * PRIME + ($auditResult == null ? 43 : $auditResult.hashCode());
        final Object $auditRemark = this.getAuditRemark();
        result = result * PRIME + ($auditRemark == null ? 43 : $auditRemark.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ExpertAuditStatDto(declarer=" + this.getDeclarer() + ", auditTime=" + this.getAuditTime() + ", nodeName=" + this.getNodeName() + ", score=" + this.getScore() + ", auditResult=" + this.getAuditResult() + ", auditRemark=" + this.getAuditRemark() + ", auditStatus=" + this.getAuditStatus() + ", recordId=" + this.getRecordId() + ", processLogId=" + this.getProcessLogId() + ", formId=" + this.getFormId() + ")";
    }
}
