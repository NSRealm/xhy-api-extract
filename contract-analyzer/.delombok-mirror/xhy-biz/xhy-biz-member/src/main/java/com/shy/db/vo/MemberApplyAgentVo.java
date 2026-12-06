package com.shy.db.vo;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * AI 智能体申请进度视图：一条入会申请 / 任职申请记录（{@code xhy_member_apply}）。
 * <p>
 * 与小程序「我的申请」同口径：状态取 {@code XhyMemberApply#getApplyStatus()}（该方法会按当前流程节点
 * 推导，如缴费节点 → 待支付），当前节点取流程实例的 {@code nodeName}；两者取不到时不填，
 * 由智能体如实说明"暂无更多进度"，不得编造"第几步"。
 */
public class MemberApplyAgentVo {
    @Schema(description = "申请记录id（xhy_member_apply.id），卡片 WidgetId 按其拼装")
    private Long applyId;
    @Schema(description = "申请类型：11 入会申请 13 任职申请")
    private Integer applyType;
    @Schema(description = "申请类型文案（入会申请/任职申请）")
    private String applyTypeText;
    @Schema(description = "申请会员类型：1 个人 2 单位")
    private Integer memberType;
    @Schema(description = "申请会员类型文案（个人/单位）")
    private String memberTypeText;
    @Schema(description = "申请事项描述（如「申请XX分会常务理事(张三)」；取申请事项批量组装结果，可能为空）")
    private String subjectText;
    @Schema(description = "申请状态码（ApplyStatusEnum.status，99=完成）")
    private Integer statusCode;
    @Schema(description = "申请状态文案（ApplyStatusEnum.desc，如「等待审核」「审核通过待支付」）")
    private String statusText;
    @Schema(description = "当前流程节点名（如「秘书处审核」）；无流程实例或取不到时为空")
    private String currentNodeName;
    @Schema(description = "驳回/拒绝原因（审核拒绝理由优先，其次当前节点的驳回备注）；无则空")
    private String rejectReason;
    @Schema(description = "流程实例id；为空表示没有流程实例（老数据），页面进度图打不开")
    private Long processId;
    @Schema(description = "提交时间（yyyy-MM-dd HH:mm）")
    private String createTime;
    @Schema(description = "是否需要本人缴费（状态为「等待支付」「审核通过待支付」时为 true）")
    private Boolean needPay;

    public MemberApplyAgentVo() {
    }

    public Long getApplyId() {
        return this.applyId;
    }

    public Integer getApplyType() {
        return this.applyType;
    }

    public String getApplyTypeText() {
        return this.applyTypeText;
    }

    public Integer getMemberType() {
        return this.memberType;
    }

    public String getMemberTypeText() {
        return this.memberTypeText;
    }

    public String getSubjectText() {
        return this.subjectText;
    }

    public Integer getStatusCode() {
        return this.statusCode;
    }

    public String getStatusText() {
        return this.statusText;
    }

    public String getCurrentNodeName() {
        return this.currentNodeName;
    }

    public String getRejectReason() {
        return this.rejectReason;
    }

    public Long getProcessId() {
        return this.processId;
    }

    public String getCreateTime() {
        return this.createTime;
    }

    public Boolean getNeedPay() {
        return this.needPay;
    }

    public void setApplyId(final Long applyId) {
        this.applyId = applyId;
    }

    public void setApplyType(final Integer applyType) {
        this.applyType = applyType;
    }

    public void setApplyTypeText(final String applyTypeText) {
        this.applyTypeText = applyTypeText;
    }

    public void setMemberType(final Integer memberType) {
        this.memberType = memberType;
    }

    public void setMemberTypeText(final String memberTypeText) {
        this.memberTypeText = memberTypeText;
    }

    public void setSubjectText(final String subjectText) {
        this.subjectText = subjectText;
    }

    public void setStatusCode(final Integer statusCode) {
        this.statusCode = statusCode;
    }

    public void setStatusText(final String statusText) {
        this.statusText = statusText;
    }

    public void setCurrentNodeName(final String currentNodeName) {
        this.currentNodeName = currentNodeName;
    }

    public void setRejectReason(final String rejectReason) {
        this.rejectReason = rejectReason;
    }

    public void setProcessId(final Long processId) {
        this.processId = processId;
    }

    public void setCreateTime(final String createTime) {
        this.createTime = createTime;
    }

    public void setNeedPay(final Boolean needPay) {
        this.needPay = needPay;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberApplyAgentVo)) return false;
        final MemberApplyAgentVo other = (MemberApplyAgentVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$applyId = this.getApplyId();
        final Object other$applyId = other.getApplyId();
        if (this$applyId == null ? other$applyId != null : !this$applyId.equals(other$applyId)) return false;
        final Object this$applyType = this.getApplyType();
        final Object other$applyType = other.getApplyType();
        if (this$applyType == null ? other$applyType != null : !this$applyType.equals(other$applyType)) return false;
        final Object this$memberType = this.getMemberType();
        final Object other$memberType = other.getMemberType();
        if (this$memberType == null ? other$memberType != null : !this$memberType.equals(other$memberType)) return false;
        final Object this$statusCode = this.getStatusCode();
        final Object other$statusCode = other.getStatusCode();
        if (this$statusCode == null ? other$statusCode != null : !this$statusCode.equals(other$statusCode)) return false;
        final Object this$processId = this.getProcessId();
        final Object other$processId = other.getProcessId();
        if (this$processId == null ? other$processId != null : !this$processId.equals(other$processId)) return false;
        final Object this$needPay = this.getNeedPay();
        final Object other$needPay = other.getNeedPay();
        if (this$needPay == null ? other$needPay != null : !this$needPay.equals(other$needPay)) return false;
        final Object this$applyTypeText = this.getApplyTypeText();
        final Object other$applyTypeText = other.getApplyTypeText();
        if (this$applyTypeText == null ? other$applyTypeText != null : !this$applyTypeText.equals(other$applyTypeText)) return false;
        final Object this$memberTypeText = this.getMemberTypeText();
        final Object other$memberTypeText = other.getMemberTypeText();
        if (this$memberTypeText == null ? other$memberTypeText != null : !this$memberTypeText.equals(other$memberTypeText)) return false;
        final Object this$subjectText = this.getSubjectText();
        final Object other$subjectText = other.getSubjectText();
        if (this$subjectText == null ? other$subjectText != null : !this$subjectText.equals(other$subjectText)) return false;
        final Object this$statusText = this.getStatusText();
        final Object other$statusText = other.getStatusText();
        if (this$statusText == null ? other$statusText != null : !this$statusText.equals(other$statusText)) return false;
        final Object this$currentNodeName = this.getCurrentNodeName();
        final Object other$currentNodeName = other.getCurrentNodeName();
        if (this$currentNodeName == null ? other$currentNodeName != null : !this$currentNodeName.equals(other$currentNodeName)) return false;
        final Object this$rejectReason = this.getRejectReason();
        final Object other$rejectReason = other.getRejectReason();
        if (this$rejectReason == null ? other$rejectReason != null : !this$rejectReason.equals(other$rejectReason)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberApplyAgentVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $applyId = this.getApplyId();
        result = result * PRIME + ($applyId == null ? 43 : $applyId.hashCode());
        final Object $applyType = this.getApplyType();
        result = result * PRIME + ($applyType == null ? 43 : $applyType.hashCode());
        final Object $memberType = this.getMemberType();
        result = result * PRIME + ($memberType == null ? 43 : $memberType.hashCode());
        final Object $statusCode = this.getStatusCode();
        result = result * PRIME + ($statusCode == null ? 43 : $statusCode.hashCode());
        final Object $processId = this.getProcessId();
        result = result * PRIME + ($processId == null ? 43 : $processId.hashCode());
        final Object $needPay = this.getNeedPay();
        result = result * PRIME + ($needPay == null ? 43 : $needPay.hashCode());
        final Object $applyTypeText = this.getApplyTypeText();
        result = result * PRIME + ($applyTypeText == null ? 43 : $applyTypeText.hashCode());
        final Object $memberTypeText = this.getMemberTypeText();
        result = result * PRIME + ($memberTypeText == null ? 43 : $memberTypeText.hashCode());
        final Object $subjectText = this.getSubjectText();
        result = result * PRIME + ($subjectText == null ? 43 : $subjectText.hashCode());
        final Object $statusText = this.getStatusText();
        result = result * PRIME + ($statusText == null ? 43 : $statusText.hashCode());
        final Object $currentNodeName = this.getCurrentNodeName();
        result = result * PRIME + ($currentNodeName == null ? 43 : $currentNodeName.hashCode());
        final Object $rejectReason = this.getRejectReason();
        result = result * PRIME + ($rejectReason == null ? 43 : $rejectReason.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberApplyAgentVo(applyId=" + this.getApplyId() + ", applyType=" + this.getApplyType() + ", applyTypeText=" + this.getApplyTypeText() + ", memberType=" + this.getMemberType() + ", memberTypeText=" + this.getMemberTypeText() + ", subjectText=" + this.getSubjectText() + ", statusCode=" + this.getStatusCode() + ", statusText=" + this.getStatusText() + ", currentNodeName=" + this.getCurrentNodeName() + ", rejectReason=" + this.getRejectReason() + ", processId=" + this.getProcessId() + ", createTime=" + this.getCreateTime() + ", needPay=" + this.getNeedPay() + ")";
    }
}
