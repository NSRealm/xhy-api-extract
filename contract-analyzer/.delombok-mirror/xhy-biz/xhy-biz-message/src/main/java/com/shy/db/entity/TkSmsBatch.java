package com.shy.db.entity;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;
import java.util.Date;

/**
 * 短信批次（表 zp_sms_batch）：一次「消息发送页手动群发」对应一行。
 * <p>只有手动群发落批次；自动下发、秘信回落、通讯录单人发送、密码短信的记录 {@code batch_id} 为空。</p>
 *
 * @author task4086
 */
@Table(name = "`zp_sms_batch`")
public class TkSmsBatch implements Serializable {
    /**
     * 主键：应用预生成（SequenceUtils.getLongSequence），不能用自增。
     * <p>批次 id 必须在调短信网关之前生成，才能写进每条短信记录的 batch_id，并与记录在同一个短事务落库。</p>
     */
    @Id
    @Column(name = "`id`")
    private Long id;
    /**
     * 协会id
     */
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 短信类型（SmsTemplateEnum.type，手动群发固定 13=短信通知）
     */
    @Column(name = "`type`")
    private Integer type;
    /**
     * 本批短信内容：群发页原文（可能含 #{占位符}）；重发批次沿用来源批次原文
     */
    @Column(name = "`content`")
    private String content;
    /**
     * 本批实际落库的短信条数（按手机号+最终内容去重后），落库前回填
     */
    @Column(name = "`total_count`")
    private Integer totalCount;
    /**
     * 操作人用户id（xhy_user.id，取登录态 @RequestUser）
     */
    @Column(name = "`operator_id`")
    private Long operatorId;
    /**
     * 操作人姓名快照（发送时落库，人员改名/删除不回写）
     */
    @Column(name = "`operator_name`")
    private String operatorName;
    /**
     * 重发来源批次id（zp_sms_batch.id）；首次群发为空
     */
    @Column(name = "`source_batch_id`")
    private Long sourceBatchId;
    /**
     * 已重发产生的批次id；为空表示尚未重发（同一批次只允许重发一次）
     */
    @Column(name = "`resend_batch_id`")
    private Long resendBatchId;
    /**
     * 群发时间
     */
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    /**
     * 软删除
     */
    @Column(name = "`deleted`")
    private Boolean deleted;
    private static final long serialVersionUID = 1L;

    public TkSmsBatch() {
    }

    /**
     * 主键：应用预生成（SequenceUtils.getLongSequence），不能用自增。
     * <p>批次 id 必须在调短信网关之前生成，才能写进每条短信记录的 batch_id，并与记录在同一个短事务落库。</p>
     */
    public Long getId() {
        return this.id;
    }

    /**
     * 协会id
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 短信类型（SmsTemplateEnum.type，手动群发固定 13=短信通知）
     */
    public Integer getType() {
        return this.type;
    }

    /**
     * 本批短信内容：群发页原文（可能含 #{占位符}）；重发批次沿用来源批次原文
     */
    public String getContent() {
        return this.content;
    }

    /**
     * 本批实际落库的短信条数（按手机号+最终内容去重后），落库前回填
     */
    public Integer getTotalCount() {
        return this.totalCount;
    }

    /**
     * 操作人用户id（xhy_user.id，取登录态 @RequestUser）
     */
    public Long getOperatorId() {
        return this.operatorId;
    }

    /**
     * 操作人姓名快照（发送时落库，人员改名/删除不回写）
     */
    public String getOperatorName() {
        return this.operatorName;
    }

    /**
     * 重发来源批次id（zp_sms_batch.id）；首次群发为空
     */
    public Long getSourceBatchId() {
        return this.sourceBatchId;
    }

    /**
     * 已重发产生的批次id；为空表示尚未重发（同一批次只允许重发一次）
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

    public Date getUpdateTime() {
        return this.updateTime;
    }

    /**
     * 软删除
     */
    public Boolean getDeleted() {
        return this.deleted;
    }

    /**
     * 主键：应用预生成（SequenceUtils.getLongSequence），不能用自增。
     * <p>批次 id 必须在调短信网关之前生成，才能写进每条短信记录的 batch_id，并与记录在同一个短事务落库。</p>
     */
    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 协会id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 短信类型（SmsTemplateEnum.type，手动群发固定 13=短信通知）
     */
    public void setType(final Integer type) {
        this.type = type;
    }

    /**
     * 本批短信内容：群发页原文（可能含 #{占位符}）；重发批次沿用来源批次原文
     */
    public void setContent(final String content) {
        this.content = content;
    }

    /**
     * 本批实际落库的短信条数（按手机号+最终内容去重后），落库前回填
     */
    public void setTotalCount(final Integer totalCount) {
        this.totalCount = totalCount;
    }

    /**
     * 操作人用户id（xhy_user.id，取登录态 @RequestUser）
     */
    public void setOperatorId(final Long operatorId) {
        this.operatorId = operatorId;
    }

    /**
     * 操作人姓名快照（发送时落库，人员改名/删除不回写）
     */
    public void setOperatorName(final String operatorName) {
        this.operatorName = operatorName;
    }

    /**
     * 重发来源批次id（zp_sms_batch.id）；首次群发为空
     */
    public void setSourceBatchId(final Long sourceBatchId) {
        this.sourceBatchId = sourceBatchId;
    }

    /**
     * 已重发产生的批次id；为空表示尚未重发（同一批次只允许重发一次）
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

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 软删除
     */
    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof TkSmsBatch)) return false;
        final TkSmsBatch other = (TkSmsBatch) o;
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
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$content = this.getContent();
        final Object other$content = other.getContent();
        if (this$content == null ? other$content != null : !this$content.equals(other$content)) return false;
        final Object this$operatorName = this.getOperatorName();
        final Object other$operatorName = other.getOperatorName();
        if (this$operatorName == null ? other$operatorName != null : !this$operatorName.equals(other$operatorName)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof TkSmsBatch;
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
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $content = this.getContent();
        result = result * PRIME + ($content == null ? 43 : $content.hashCode());
        final Object $operatorName = this.getOperatorName();
        result = result * PRIME + ($operatorName == null ? 43 : $operatorName.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "TkSmsBatch(id=" + this.getId() + ", shId=" + this.getShId() + ", type=" + this.getType() + ", content=" + this.getContent() + ", totalCount=" + this.getTotalCount() + ", operatorId=" + this.getOperatorId() + ", operatorName=" + this.getOperatorName() + ", sourceBatchId=" + this.getSourceBatchId() + ", resendBatchId=" + this.getResendBatchId() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
