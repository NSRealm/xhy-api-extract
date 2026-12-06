package com.shy.db.entity;

import com.shy.common.process.ProcessUserBo;
import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Table(name = "`xhy_point_apply`")
public class XhyPointApply implements Serializable {
    @Id
    @Column(name = "`id`")
    private Long id;
    @Column(name = "`sh_id`")
    @NotNull(message = "shId can\'t be null!")
    private Integer shId;
    /**
     * 申请积分规则
     */
    @Column(name = "`rule_id`")
    @NotNull(message = "ruleId can\'t be null!")
    private Long ruleId;
    @Column(name = "`point`")
    private Float point;
    /**
     * 证明材料
     */
    @Column(name = "`evidence`")
    @NotBlank(message = "evidence can\'t be null!")
    private String evidence;
    /**
     * 申请人
     */
    @Column(name = "`apply_user`")
    @NotNull(message = "applyUser can\'t be null!")
    private Long applyUser;
    /**
     * 积分的事项说明
     */
    @Column(name = "`content`")
    private String content;
    /**
     * 事件发生的时间
     */
    @Column(name = "`event_time`")
    @NotNull(message = "eventTime can\'t be null!")
    private Date eventTime;
    /**
     * 流程id
     */
    @Column(name = "`process_id`")
    private Long processId;
    /**
     * 审核状态 0 待审核 1通过 -1 拒绝
     */
    @Column(name = "`audit_status`")
    private Integer auditStatus;
    /**
     * 审核意见
     */
    @Column(name = "`remark`")
    private String remark;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    /**
     * 申请人会员id
     */
    @Column(name = "`apply_member_id`")
    private Long applyMemberId;
    @Transient
    private ProcessUserBo processUserBo;
    private static final long serialVersionUID = 1L;

    public XhyPointApply() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 申请积分规则
     */
    public Long getRuleId() {
        return this.ruleId;
    }

    public Float getPoint() {
        return this.point;
    }

    /**
     * 证明材料
     */
    public String getEvidence() {
        return this.evidence;
    }

    /**
     * 申请人
     */
    public Long getApplyUser() {
        return this.applyUser;
    }

    /**
     * 积分的事项说明
     */
    public String getContent() {
        return this.content;
    }

    /**
     * 事件发生的时间
     */
    public Date getEventTime() {
        return this.eventTime;
    }

    /**
     * 流程id
     */
    public Long getProcessId() {
        return this.processId;
    }

    /**
     * 审核状态 0 待审核 1通过 -1 拒绝
     */
    public Integer getAuditStatus() {
        return this.auditStatus;
    }

    /**
     * 审核意见
     */
    public String getRemark() {
        return this.remark;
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
     * 申请人会员id
     */
    public Long getApplyMemberId() {
        return this.applyMemberId;
    }

    public ProcessUserBo getProcessUserBo() {
        return this.processUserBo;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 申请积分规则
     */
    public void setRuleId(final Long ruleId) {
        this.ruleId = ruleId;
    }

    public void setPoint(final Float point) {
        this.point = point;
    }

    /**
     * 证明材料
     */
    public void setEvidence(final String evidence) {
        this.evidence = evidence;
    }

    /**
     * 申请人
     */
    public void setApplyUser(final Long applyUser) {
        this.applyUser = applyUser;
    }

    /**
     * 积分的事项说明
     */
    public void setContent(final String content) {
        this.content = content;
    }

    /**
     * 事件发生的时间
     */
    public void setEventTime(final Date eventTime) {
        this.eventTime = eventTime;
    }

    /**
     * 流程id
     */
    public void setProcessId(final Long processId) {
        this.processId = processId;
    }

    /**
     * 审核状态 0 待审核 1通过 -1 拒绝
     */
    public void setAuditStatus(final Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    /**
     * 审核意见
     */
    public void setRemark(final String remark) {
        this.remark = remark;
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
     * 申请人会员id
     */
    public void setApplyMemberId(final Long applyMemberId) {
        this.applyMemberId = applyMemberId;
    }

    public void setProcessUserBo(final ProcessUserBo processUserBo) {
        this.processUserBo = processUserBo;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyPointApply)) return false;
        final XhyPointApply other = (XhyPointApply) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$ruleId = this.getRuleId();
        final Object other$ruleId = other.getRuleId();
        if (this$ruleId == null ? other$ruleId != null : !this$ruleId.equals(other$ruleId)) return false;
        final Object this$point = this.getPoint();
        final Object other$point = other.getPoint();
        if (this$point == null ? other$point != null : !this$point.equals(other$point)) return false;
        final Object this$applyUser = this.getApplyUser();
        final Object other$applyUser = other.getApplyUser();
        if (this$applyUser == null ? other$applyUser != null : !this$applyUser.equals(other$applyUser)) return false;
        final Object this$processId = this.getProcessId();
        final Object other$processId = other.getProcessId();
        if (this$processId == null ? other$processId != null : !this$processId.equals(other$processId)) return false;
        final Object this$auditStatus = this.getAuditStatus();
        final Object other$auditStatus = other.getAuditStatus();
        if (this$auditStatus == null ? other$auditStatus != null : !this$auditStatus.equals(other$auditStatus)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$applyMemberId = this.getApplyMemberId();
        final Object other$applyMemberId = other.getApplyMemberId();
        if (this$applyMemberId == null ? other$applyMemberId != null : !this$applyMemberId.equals(other$applyMemberId)) return false;
        final Object this$evidence = this.getEvidence();
        final Object other$evidence = other.getEvidence();
        if (this$evidence == null ? other$evidence != null : !this$evidence.equals(other$evidence)) return false;
        final Object this$content = this.getContent();
        final Object other$content = other.getContent();
        if (this$content == null ? other$content != null : !this$content.equals(other$content)) return false;
        final Object this$eventTime = this.getEventTime();
        final Object other$eventTime = other.getEventTime();
        if (this$eventTime == null ? other$eventTime != null : !this$eventTime.equals(other$eventTime)) return false;
        final Object this$remark = this.getRemark();
        final Object other$remark = other.getRemark();
        if (this$remark == null ? other$remark != null : !this$remark.equals(other$remark)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$processUserBo = this.getProcessUserBo();
        final Object other$processUserBo = other.getProcessUserBo();
        if (this$processUserBo == null ? other$processUserBo != null : !this$processUserBo.equals(other$processUserBo)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyPointApply;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $ruleId = this.getRuleId();
        result = result * PRIME + ($ruleId == null ? 43 : $ruleId.hashCode());
        final Object $point = this.getPoint();
        result = result * PRIME + ($point == null ? 43 : $point.hashCode());
        final Object $applyUser = this.getApplyUser();
        result = result * PRIME + ($applyUser == null ? 43 : $applyUser.hashCode());
        final Object $processId = this.getProcessId();
        result = result * PRIME + ($processId == null ? 43 : $processId.hashCode());
        final Object $auditStatus = this.getAuditStatus();
        result = result * PRIME + ($auditStatus == null ? 43 : $auditStatus.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $applyMemberId = this.getApplyMemberId();
        result = result * PRIME + ($applyMemberId == null ? 43 : $applyMemberId.hashCode());
        final Object $evidence = this.getEvidence();
        result = result * PRIME + ($evidence == null ? 43 : $evidence.hashCode());
        final Object $content = this.getContent();
        result = result * PRIME + ($content == null ? 43 : $content.hashCode());
        final Object $eventTime = this.getEventTime();
        result = result * PRIME + ($eventTime == null ? 43 : $eventTime.hashCode());
        final Object $remark = this.getRemark();
        result = result * PRIME + ($remark == null ? 43 : $remark.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $processUserBo = this.getProcessUserBo();
        result = result * PRIME + ($processUserBo == null ? 43 : $processUserBo.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyPointApply(id=" + this.getId() + ", shId=" + this.getShId() + ", ruleId=" + this.getRuleId() + ", point=" + this.getPoint() + ", evidence=" + this.getEvidence() + ", applyUser=" + this.getApplyUser() + ", content=" + this.getContent() + ", eventTime=" + this.getEventTime() + ", processId=" + this.getProcessId() + ", auditStatus=" + this.getAuditStatus() + ", remark=" + this.getRemark() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", applyMemberId=" + this.getApplyMemberId() + ", processUserBo=" + this.getProcessUserBo() + ")";
    }
}
