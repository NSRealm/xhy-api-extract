package com.declare.entity.po;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 专家单次评审提交（一位专家在某轮次内的一次打分/会签/审核结果）。
 *
 * <p>主键 id 与表单答案 recordId 对齐；历史数据迁移时复用 xhy_process_log.id。
 *
 * @see com.shy.common.enums.ExpertReviewSubmitStatus 提交状态
 */
@TableName("xhy_expert_review_submission")
public class XhyExpertReviewSubmission implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 主键（雪花；迁移数据与 xhy_process_log.id 相同）
     */
    private Long id;
    /**
     * 商会 id
     */
    private Integer shId;
    /**
     * 所属评审轮次 id
     */
    private Long roundId;
    /**
     * 专家用户 id
     */
    private Long expertUserId;
    /**
     * 原始打分（表单汇总，未空项修正）
     */
    private BigDecimal rawScore;
    /**
     * 修正分（如 expertComment 空项扣分后）
     */
    private BigDecimal correctedScore;
    /**
     * 最终分（如 expertSign 含前序评审均分 + 本次分）
     */
    private BigDecimal finalScore;
    /**
     * 评审结果类型（表单选项或终评结论文案）
     */
    private String auditResultType;
    /**
     * 评审意见/备注
     */
    private String remark;
    /**
     * 会签签名图片 URL
     */
    private String signUrl;
    /**
     * 是否组长或复核专家（汇总分时可能排除）
     */
    private Boolean isChecker;
    /**
     * 提交状态：2 已审核（限会审） 1=已提交，-1=作废（退回后可重新提交）
     */
    private Integer submitStatus;
    /**
     * 提交时间
     */
    private Date submittedAt;
    private Date createTime;
    private Date updateTime;
    @TableLogic
    private Boolean deleted;

    /**
     * 主键（雪花；迁移数据与 xhy_process_log.id 相同）
     */
    public Long getId() {
        return this.id;
    }

    /**
     * 商会 id
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 所属评审轮次 id
     */
    public Long getRoundId() {
        return this.roundId;
    }

    /**
     * 专家用户 id
     */
    public Long getExpertUserId() {
        return this.expertUserId;
    }

    /**
     * 原始打分（表单汇总，未空项修正）
     */
    public BigDecimal getRawScore() {
        return this.rawScore;
    }

    /**
     * 修正分（如 expertComment 空项扣分后）
     */
    public BigDecimal getCorrectedScore() {
        return this.correctedScore;
    }

    /**
     * 最终分（如 expertSign 含前序评审均分 + 本次分）
     */
    public BigDecimal getFinalScore() {
        return this.finalScore;
    }

    /**
     * 评审结果类型（表单选项或终评结论文案）
     */
    public String getAuditResultType() {
        return this.auditResultType;
    }

    /**
     * 评审意见/备注
     */
    public String getRemark() {
        return this.remark;
    }

    /**
     * 会签签名图片 URL
     */
    public String getSignUrl() {
        return this.signUrl;
    }

    /**
     * 是否组长或复核专家（汇总分时可能排除）
     */
    public Boolean getIsChecker() {
        return this.isChecker;
    }

    /**
     * 提交状态：2 已审核（限会审） 1=已提交，-1=作废（退回后可重新提交）
     */
    public Integer getSubmitStatus() {
        return this.submitStatus;
    }

    /**
     * 提交时间
     */
    public Date getSubmittedAt() {
        return this.submittedAt;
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
     * 主键（雪花；迁移数据与 xhy_process_log.id 相同）
     */
    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 商会 id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 所属评审轮次 id
     */
    public void setRoundId(final Long roundId) {
        this.roundId = roundId;
    }

    /**
     * 专家用户 id
     */
    public void setExpertUserId(final Long expertUserId) {
        this.expertUserId = expertUserId;
    }

    /**
     * 原始打分（表单汇总，未空项修正）
     */
    public void setRawScore(final BigDecimal rawScore) {
        this.rawScore = rawScore;
    }

    /**
     * 修正分（如 expertComment 空项扣分后）
     */
    public void setCorrectedScore(final BigDecimal correctedScore) {
        this.correctedScore = correctedScore;
    }

    /**
     * 最终分（如 expertSign 含前序评审均分 + 本次分）
     */
    public void setFinalScore(final BigDecimal finalScore) {
        this.finalScore = finalScore;
    }

    /**
     * 评审结果类型（表单选项或终评结论文案）
     */
    public void setAuditResultType(final String auditResultType) {
        this.auditResultType = auditResultType;
    }

    /**
     * 评审意见/备注
     */
    public void setRemark(final String remark) {
        this.remark = remark;
    }

    /**
     * 会签签名图片 URL
     */
    public void setSignUrl(final String signUrl) {
        this.signUrl = signUrl;
    }

    /**
     * 是否组长或复核专家（汇总分时可能排除）
     */
    public void setIsChecker(final Boolean isChecker) {
        this.isChecker = isChecker;
    }

    /**
     * 提交状态：2 已审核（限会审） 1=已提交，-1=作废（退回后可重新提交）
     */
    public void setSubmitStatus(final Integer submitStatus) {
        this.submitStatus = submitStatus;
    }

    /**
     * 提交时间
     */
    public void setSubmittedAt(final Date submittedAt) {
        this.submittedAt = submittedAt;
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
}
