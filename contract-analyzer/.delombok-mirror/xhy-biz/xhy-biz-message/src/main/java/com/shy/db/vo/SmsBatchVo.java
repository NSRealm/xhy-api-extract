package com.shy.db.vo;

import java.io.Serializable;
import java.util.Date;

/**
 * 短信批次列表/详情返回对象（VO）。
 * <p>批次字段 + 按记录表实时聚合的发送结果计数。列表接口不直接返回实体，故单独出 VO。</p>
 * <p>计数为什么实时聚合而不是落冗余列：网关回执是异步的，会把 {@code -1}（推送中）改成 {@code 1/0}，
 * 冗余计数一旦漏更新就永远对不上，而运营正是靠这个数字决定要不要重发。</p>
 *
 * @author task4086
 */
public class SmsBatchVo implements Serializable {
    /**
     * 批次号（zp_sms_batch.id）
     */
    private Long id;
    private Integer shId;
    /**
     * 短信类型（SmsTemplateEnum.type）
     */
    private Integer type;
    /**
     * 短信类型名（SmsTemplateEnum.typeName）
     */
    private String typeName;
    /**
     * 本批内容原文（可能含 #{占位符}）
     */
    private String content;
    /**
     * 本批实际落库条数
     */
    private Integer totalCount;
    private Long operatorId;
    /**
     * 操作人姓名快照
     */
    private String operatorName;
    /**
     * 重发来源批次id，首次群发为空
     */
    private Long sourceBatchId;
    /**
     * 已重发批次id，为空表示未重发（前端据此把按钮显示成「失败重发」或「已重发」）
     */
    private Long resendBatchId;
    /**
     * 群发时间
     */
    private Date createTime;
    /**
     * 成功条数（result=1）
     */
    private Integer successCount;
    /**
     * 失败条数（result=0）
     */
    private Integer failCount;
    /**
     * 状态不明条数（result=-1，推送中）
     */
    private Integer pendingCount;
    private static final long serialVersionUID = 1L;

    public SmsBatchVo() {
    }

    /**
     * 批次号（zp_sms_batch.id）
     */
    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 短信类型（SmsTemplateEnum.type）
     */
    public Integer getType() {
        return this.type;
    }

    /**
     * 短信类型名（SmsTemplateEnum.typeName）
     */
    public String getTypeName() {
        return this.typeName;
    }

    /**
     * 本批内容原文（可能含 #{占位符}）
     */
    public String getContent() {
        return this.content;
    }

    /**
     * 本批实际落库条数
     */
    public Integer getTotalCount() {
        return this.totalCount;
    }

    public Long getOperatorId() {
        return this.operatorId;
    }

    /**
     * 操作人姓名快照
     */
    public String getOperatorName() {
        return this.operatorName;
    }

    /**
     * 重发来源批次id，首次群发为空
     */
    public Long getSourceBatchId() {
        return this.sourceBatchId;
    }

    /**
     * 已重发批次id，为空表示未重发（前端据此把按钮显示成「失败重发」或「已重发」）
     */
    public Long getResendBatchId() {
        return this.resendBatchId;
    }

    /**
     * 群发时间
     */
    public Date getCreateTime() {
        return this.createTime;
    }

    /**
     * 成功条数（result=1）
     */
    public Integer getSuccessCount() {
        return this.successCount;
    }

    /**
     * 失败条数（result=0）
     */
    public Integer getFailCount() {
        return this.failCount;
    }

    /**
     * 状态不明条数（result=-1，推送中）
     */
    public Integer getPendingCount() {
        return this.pendingCount;
    }

    /**
     * 批次号（zp_sms_batch.id）
     */
    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 短信类型（SmsTemplateEnum.type）
     */
    public void setType(final Integer type) {
        this.type = type;
    }

    /**
     * 短信类型名（SmsTemplateEnum.typeName）
     */
    public void setTypeName(final String typeName) {
        this.typeName = typeName;
    }

    /**
     * 本批内容原文（可能含 #{占位符}）
     */
    public void setContent(final String content) {
        this.content = content;
    }

    /**
     * 本批实际落库条数
     */
    public void setTotalCount(final Integer totalCount) {
        this.totalCount = totalCount;
    }

    public void setOperatorId(final Long operatorId) {
        this.operatorId = operatorId;
    }

    /**
     * 操作人姓名快照
     */
    public void setOperatorName(final String operatorName) {
        this.operatorName = operatorName;
    }

    /**
     * 重发来源批次id，首次群发为空
     */
    public void setSourceBatchId(final Long sourceBatchId) {
        this.sourceBatchId = sourceBatchId;
    }

    /**
     * 已重发批次id，为空表示未重发（前端据此把按钮显示成「失败重发」或「已重发」）
     */
    public void setResendBatchId(final Long resendBatchId) {
        this.resendBatchId = resendBatchId;
    }

    /**
     * 群发时间
     */
    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    /**
     * 成功条数（result=1）
     */
    public void setSuccessCount(final Integer successCount) {
        this.successCount = successCount;
    }

    /**
     * 失败条数（result=0）
     */
    public void setFailCount(final Integer failCount) {
        this.failCount = failCount;
    }

    /**
     * 状态不明条数（result=-1，推送中）
     */
    public void setPendingCount(final Integer pendingCount) {
        this.pendingCount = pendingCount;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SmsBatchVo)) return false;
        final SmsBatchVo other = (SmsBatchVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$totalCount = this.getTotalCount();
        final Object other$totalCount = other.getTotalCount();
        if (this$totalCount == null ? other$totalCount != null : !this$totalCount.equals(other$totalCount)) return false;
        final Object this$operatorId = this.getOperatorId();
        final Object other$operatorId = other.getOperatorId();
        if (this$operatorId == null ? other$operatorId != null : !this$operatorId.equals(other$operatorId)) return false;
        final Object this$sourceBatchId = this.getSourceBatchId();
        final Object other$sourceBatchId = other.getSourceBatchId();
        if (this$sourceBatchId == null ? other$sourceBatchId != null : !this$sourceBatchId.equals(other$sourceBatchId)) return false;
        final Object this$resendBatchId = this.getResendBatchId();
        final Object other$resendBatchId = other.getResendBatchId();
        if (this$resendBatchId == null ? other$resendBatchId != null : !this$resendBatchId.equals(other$resendBatchId)) return false;
        final Object this$successCount = this.getSuccessCount();
        final Object other$successCount = other.getSuccessCount();
        if (this$successCount == null ? other$successCount != null : !this$successCount.equals(other$successCount)) return false;
        final Object this$failCount = this.getFailCount();
        final Object other$failCount = other.getFailCount();
        if (this$failCount == null ? other$failCount != null : !this$failCount.equals(other$failCount)) return false;
        final Object this$pendingCount = this.getPendingCount();
        final Object other$pendingCount = other.getPendingCount();
        if (this$pendingCount == null ? other$pendingCount != null : !this$pendingCount.equals(other$pendingCount)) return false;
        final Object this$typeName = this.getTypeName();
        final Object other$typeName = other.getTypeName();
        if (this$typeName == null ? other$typeName != null : !this$typeName.equals(other$typeName)) return false;
        final Object this$content = this.getContent();
        final Object other$content = other.getContent();
        if (this$content == null ? other$content != null : !this$content.equals(other$content)) return false;
        final Object this$operatorName = this.getOperatorName();
        final Object other$operatorName = other.getOperatorName();
        if (this$operatorName == null ? other$operatorName != null : !this$operatorName.equals(other$operatorName)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SmsBatchVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $totalCount = this.getTotalCount();
        result = result * PRIME + ($totalCount == null ? 43 : $totalCount.hashCode());
        final Object $operatorId = this.getOperatorId();
        result = result * PRIME + ($operatorId == null ? 43 : $operatorId.hashCode());
        final Object $sourceBatchId = this.getSourceBatchId();
        result = result * PRIME + ($sourceBatchId == null ? 43 : $sourceBatchId.hashCode());
        final Object $resendBatchId = this.getResendBatchId();
        result = result * PRIME + ($resendBatchId == null ? 43 : $resendBatchId.hashCode());
        final Object $successCount = this.getSuccessCount();
        result = result * PRIME + ($successCount == null ? 43 : $successCount.hashCode());
        final Object $failCount = this.getFailCount();
        result = result * PRIME + ($failCount == null ? 43 : $failCount.hashCode());
        final Object $pendingCount = this.getPendingCount();
        result = result * PRIME + ($pendingCount == null ? 43 : $pendingCount.hashCode());
        final Object $typeName = this.getTypeName();
        result = result * PRIME + ($typeName == null ? 43 : $typeName.hashCode());
        final Object $content = this.getContent();
        result = result * PRIME + ($content == null ? 43 : $content.hashCode());
        final Object $operatorName = this.getOperatorName();
        result = result * PRIME + ($operatorName == null ? 43 : $operatorName.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SmsBatchVo(id=" + this.getId() + ", shId=" + this.getShId() + ", type=" + this.getType() + ", typeName=" + this.getTypeName() + ", content=" + this.getContent() + ", totalCount=" + this.getTotalCount() + ", operatorId=" + this.getOperatorId() + ", operatorName=" + this.getOperatorName() + ", sourceBatchId=" + this.getSourceBatchId() + ", resendBatchId=" + this.getResendBatchId() + ", createTime=" + this.getCreateTime() + ", successCount=" + this.getSuccessCount() + ", failCount=" + this.getFailCount() + ", pendingCount=" + this.getPendingCount() + ")";
    }
}
