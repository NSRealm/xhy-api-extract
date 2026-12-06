package com.shy.db.bo;

/**
 * @author lxl
 * @Description 会员入会申请流程配置类
 * @createTime 2023年03月08日 10:29:00
 */
public class MemberApplySetting {
    /**
     * 流程配置类型：0 标准配置  1 自定义配置
     */
    private Integer type = 0;
    /**
     * 审核开关
     */
    private boolean audit = true;
    /**
     * 申请缴费
     */
    private boolean pay = false;
    /**
     * 审核后缴费
     */
    private boolean payAfterAudit = false;
    /**
     * 专委会审核
     */
    private boolean committeeAudit = false;
    /**
     * 流程模板ID
     */
    private Integer processTemplateId = 0;

    /**
     * 判断是否需要专委会审核
     */
    public boolean isNeedCommitteeAudit() {
        return committeeAudit;
    }

    public boolean isNeedAudit() {
        return (type == 0 && audit) || type == 1;
    }

    public MemberApplySetting() {
    }

    /**
     * 流程配置类型：0 标准配置  1 自定义配置
     */
    public Integer getType() {
        return this.type;
    }

    /**
     * 审核开关
     */
    public boolean isAudit() {
        return this.audit;
    }

    /**
     * 申请缴费
     */
    public boolean isPay() {
        return this.pay;
    }

    /**
     * 审核后缴费
     */
    public boolean isPayAfterAudit() {
        return this.payAfterAudit;
    }

    /**
     * 专委会审核
     */
    public boolean isCommitteeAudit() {
        return this.committeeAudit;
    }

    /**
     * 流程模板ID
     */
    public Integer getProcessTemplateId() {
        return this.processTemplateId;
    }

    /**
     * 流程配置类型：0 标准配置  1 自定义配置
     */
    public void setType(final Integer type) {
        this.type = type;
    }

    /**
     * 审核开关
     */
    public void setAudit(final boolean audit) {
        this.audit = audit;
    }

    /**
     * 申请缴费
     */
    public void setPay(final boolean pay) {
        this.pay = pay;
    }

    /**
     * 审核后缴费
     */
    public void setPayAfterAudit(final boolean payAfterAudit) {
        this.payAfterAudit = payAfterAudit;
    }

    /**
     * 专委会审核
     */
    public void setCommitteeAudit(final boolean committeeAudit) {
        this.committeeAudit = committeeAudit;
    }

    /**
     * 流程模板ID
     */
    public void setProcessTemplateId(final Integer processTemplateId) {
        this.processTemplateId = processTemplateId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberApplySetting)) return false;
        final MemberApplySetting other = (MemberApplySetting) o;
        if (!other.canEqual((Object) this)) return false;
        if (this.isAudit() != other.isAudit()) return false;
        if (this.isPay() != other.isPay()) return false;
        if (this.isPayAfterAudit() != other.isPayAfterAudit()) return false;
        if (this.isCommitteeAudit() != other.isCommitteeAudit()) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$processTemplateId = this.getProcessTemplateId();
        final Object other$processTemplateId = other.getProcessTemplateId();
        if (this$processTemplateId == null ? other$processTemplateId != null : !this$processTemplateId.equals(other$processTemplateId)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberApplySetting;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        result = result * PRIME + (this.isAudit() ? 79 : 97);
        result = result * PRIME + (this.isPay() ? 79 : 97);
        result = result * PRIME + (this.isPayAfterAudit() ? 79 : 97);
        result = result * PRIME + (this.isCommitteeAudit() ? 79 : 97);
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $processTemplateId = this.getProcessTemplateId();
        result = result * PRIME + ($processTemplateId == null ? 43 : $processTemplateId.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberApplySetting(type=" + this.getType() + ", audit=" + this.isAudit() + ", pay=" + this.isPay() + ", payAfterAudit=" + this.isPayAfterAudit() + ", committeeAudit=" + this.isCommitteeAudit() + ", processTemplateId=" + this.getProcessTemplateId() + ")";
    }
}
