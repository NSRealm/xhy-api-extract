package com.shy.common.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 表单打分信息
 * @author ：ZhaoYuhao
 * @date   ：2025/11/25 17:13
 */
public class FormScoreBo implements Serializable {
    /**
     * 流程id
     */
    @Schema(description = "流程id")
    private Long processId;
    /**
     * 节点id
     */
    @Schema(description = "节点id")
    private Long nodeId;
    /**
     * 当前页表单总分值
     */
    @Schema(description = "当前页表单总分值")
    private BigDecimal score;
    /**
     * 当前页得分上限
     */
    @Schema(description = "当前页得分上限")
    private BigDecimal scoreLimit;
    /**
     * 得分类型id
     */
    @Schema(description = "得分类型id")
    private Long scoreCategory;
    /**
     * 得分类型名称
     */
    @Schema(description = "得分类型名称")
    private String scoreCategoryName;
    /**
     * 流程操作记录id
     */
    @Schema(description = "流程操作记录id")
    private Long processLogId;

    public FormScoreBo() {
    }

    /**
     * 流程id
     */
    public Long getProcessId() {
        return this.processId;
    }

    /**
     * 节点id
     */
    public Long getNodeId() {
        return this.nodeId;
    }

    /**
     * 当前页表单总分值
     */
    public BigDecimal getScore() {
        return this.score;
    }

    /**
     * 当前页得分上限
     */
    public BigDecimal getScoreLimit() {
        return this.scoreLimit;
    }

    /**
     * 得分类型id
     */
    public Long getScoreCategory() {
        return this.scoreCategory;
    }

    /**
     * 得分类型名称
     */
    public String getScoreCategoryName() {
        return this.scoreCategoryName;
    }

    /**
     * 流程操作记录id
     */
    public Long getProcessLogId() {
        return this.processLogId;
    }

    /**
     * 流程id
     */
    public void setProcessId(final Long processId) {
        this.processId = processId;
    }

    /**
     * 节点id
     */
    public void setNodeId(final Long nodeId) {
        this.nodeId = nodeId;
    }

    /**
     * 当前页表单总分值
     */
    public void setScore(final BigDecimal score) {
        this.score = score;
    }

    /**
     * 当前页得分上限
     */
    public void setScoreLimit(final BigDecimal scoreLimit) {
        this.scoreLimit = scoreLimit;
    }

    /**
     * 得分类型id
     */
    public void setScoreCategory(final Long scoreCategory) {
        this.scoreCategory = scoreCategory;
    }

    /**
     * 得分类型名称
     */
    public void setScoreCategoryName(final String scoreCategoryName) {
        this.scoreCategoryName = scoreCategoryName;
    }

    /**
     * 流程操作记录id
     */
    public void setProcessLogId(final Long processLogId) {
        this.processLogId = processLogId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof FormScoreBo)) return false;
        final FormScoreBo other = (FormScoreBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$processId = this.getProcessId();
        final Object other$processId = other.getProcessId();
        if (this$processId == null ? other$processId != null : !this$processId.equals(other$processId)) return false;
        final Object this$nodeId = this.getNodeId();
        final Object other$nodeId = other.getNodeId();
        if (this$nodeId == null ? other$nodeId != null : !this$nodeId.equals(other$nodeId)) return false;
        final Object this$scoreCategory = this.getScoreCategory();
        final Object other$scoreCategory = other.getScoreCategory();
        if (this$scoreCategory == null ? other$scoreCategory != null : !this$scoreCategory.equals(other$scoreCategory)) return false;
        final Object this$processLogId = this.getProcessLogId();
        final Object other$processLogId = other.getProcessLogId();
        if (this$processLogId == null ? other$processLogId != null : !this$processLogId.equals(other$processLogId)) return false;
        final Object this$score = this.getScore();
        final Object other$score = other.getScore();
        if (this$score == null ? other$score != null : !this$score.equals(other$score)) return false;
        final Object this$scoreLimit = this.getScoreLimit();
        final Object other$scoreLimit = other.getScoreLimit();
        if (this$scoreLimit == null ? other$scoreLimit != null : !this$scoreLimit.equals(other$scoreLimit)) return false;
        final Object this$scoreCategoryName = this.getScoreCategoryName();
        final Object other$scoreCategoryName = other.getScoreCategoryName();
        if (this$scoreCategoryName == null ? other$scoreCategoryName != null : !this$scoreCategoryName.equals(other$scoreCategoryName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof FormScoreBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $processId = this.getProcessId();
        result = result * PRIME + ($processId == null ? 43 : $processId.hashCode());
        final Object $nodeId = this.getNodeId();
        result = result * PRIME + ($nodeId == null ? 43 : $nodeId.hashCode());
        final Object $scoreCategory = this.getScoreCategory();
        result = result * PRIME + ($scoreCategory == null ? 43 : $scoreCategory.hashCode());
        final Object $processLogId = this.getProcessLogId();
        result = result * PRIME + ($processLogId == null ? 43 : $processLogId.hashCode());
        final Object $score = this.getScore();
        result = result * PRIME + ($score == null ? 43 : $score.hashCode());
        final Object $scoreLimit = this.getScoreLimit();
        result = result * PRIME + ($scoreLimit == null ? 43 : $scoreLimit.hashCode());
        final Object $scoreCategoryName = this.getScoreCategoryName();
        result = result * PRIME + ($scoreCategoryName == null ? 43 : $scoreCategoryName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "FormScoreBo(processId=" + this.getProcessId() + ", nodeId=" + this.getNodeId() + ", score=" + this.getScore() + ", scoreLimit=" + this.getScoreLimit() + ", scoreCategory=" + this.getScoreCategory() + ", scoreCategoryName=" + this.getScoreCategoryName() + ", processLogId=" + this.getProcessLogId() + ")";
    }
}
