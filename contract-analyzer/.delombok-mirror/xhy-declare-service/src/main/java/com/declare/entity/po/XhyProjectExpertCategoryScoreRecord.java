package com.declare.entity.po;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * <p>
 * 项目申报记录模块得分表
 * </p>
 *
 * @author 
 * @since 2026-06-08
 */
@TableName("xhy_project_expert_category_score_record")
public class XhyProjectExpertCategoryScoreRecord implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long id;
    private Integer shId;
    /**
     * 项目主题id
     */
    private Long declareId;
    /**
     * 项目申报记录id
     */
    private Long recordId;
    /**
     * 专家打分日志id
     */
    private Long logId;
    /**
     * 评审轮次id
     */
    private Long roundId;
    /**
     * 模块id
     */
    private Long categoryId;
    /**
     * 最终得分
     */
    private BigDecimal finalScore;
    /**
     * 实际得分
     */
    private BigDecimal actScore;
    /**
     * 空项分
     */
    private BigDecimal emptyScore;
    private Date createTime;
    private Date updateTime;
    @TableLogic
    private Boolean deleted;

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 项目主题id
     */
    public Long getDeclareId() {
        return this.declareId;
    }

    /**
     * 项目申报记录id
     */
    public Long getRecordId() {
        return this.recordId;
    }

    /**
     * 专家打分日志id
     */
    public Long getLogId() {
        return this.logId;
    }

    /**
     * 评审轮次id
     */
    public Long getRoundId() {
        return this.roundId;
    }

    /**
     * 模块id
     */
    public Long getCategoryId() {
        return this.categoryId;
    }

    /**
     * 最终得分
     */
    public BigDecimal getFinalScore() {
        return this.finalScore;
    }

    /**
     * 实际得分
     */
    public BigDecimal getActScore() {
        return this.actScore;
    }

    /**
     * 空项分
     */
    public BigDecimal getEmptyScore() {
        return this.emptyScore;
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

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 项目主题id
     */
    public void setDeclareId(final Long declareId) {
        this.declareId = declareId;
    }

    /**
     * 项目申报记录id
     */
    public void setRecordId(final Long recordId) {
        this.recordId = recordId;
    }

    /**
     * 专家打分日志id
     */
    public void setLogId(final Long logId) {
        this.logId = logId;
    }

    /**
     * 评审轮次id
     */
    public void setRoundId(final Long roundId) {
        this.roundId = roundId;
    }

    /**
     * 模块id
     */
    public void setCategoryId(final Long categoryId) {
        this.categoryId = categoryId;
    }

    /**
     * 最终得分
     */
    public void setFinalScore(final BigDecimal finalScore) {
        this.finalScore = finalScore;
    }

    /**
     * 实际得分
     */
    public void setActScore(final BigDecimal actScore) {
        this.actScore = actScore;
    }

    /**
     * 空项分
     */
    public void setEmptyScore(final BigDecimal emptyScore) {
        this.emptyScore = emptyScore;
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
