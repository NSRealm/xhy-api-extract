package com.shy.superAdmin.dto;

import java.io.Serializable;

/**
 * 按商会汇总 token 的一行。
 * <p>
 * 口径：只统计**回答行**（落库时整轮 token 只写在 role=2）；{@code estimatedRows} 为其中 token 来自本地估算的行数，
 * 成本核算时必须与真实 usage 区分（页面上要有标识）。
 */
public class AiChatTokenStatVo implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 商会 id
     */
    private Long shId;
    /**
     * 商会名（超管侧按 shId 批量反查补齐）
     */
    private String chamberName;
    /**
     * 输入 token 合计
     */
    private Long promptTokens;
    /**
     * 输出 token 合计
     */
    private Long completionTokens;
    /**
     * 回答行数 = 轮数
     */
    private Long recordCount;
    /**
     * 其中 token 为本地估算值的行数
     */
    private Long estimatedRows;

    public AiChatTokenStatVo() {
    }

    /**
     * 商会 id
     */
    public Long getShId() {
        return this.shId;
    }

    /**
     * 商会名（超管侧按 shId 批量反查补齐）
     */
    public String getChamberName() {
        return this.chamberName;
    }

    /**
     * 输入 token 合计
     */
    public Long getPromptTokens() {
        return this.promptTokens;
    }

    /**
     * 输出 token 合计
     */
    public Long getCompletionTokens() {
        return this.completionTokens;
    }

    /**
     * 回答行数 = 轮数
     */
    public Long getRecordCount() {
        return this.recordCount;
    }

    /**
     * 其中 token 为本地估算值的行数
     */
    public Long getEstimatedRows() {
        return this.estimatedRows;
    }

    /**
     * 商会 id
     */
    public void setShId(final Long shId) {
        this.shId = shId;
    }

    /**
     * 商会名（超管侧按 shId 批量反查补齐）
     */
    public void setChamberName(final String chamberName) {
        this.chamberName = chamberName;
    }

    /**
     * 输入 token 合计
     */
    public void setPromptTokens(final Long promptTokens) {
        this.promptTokens = promptTokens;
    }

    /**
     * 输出 token 合计
     */
    public void setCompletionTokens(final Long completionTokens) {
        this.completionTokens = completionTokens;
    }

    /**
     * 回答行数 = 轮数
     */
    public void setRecordCount(final Long recordCount) {
        this.recordCount = recordCount;
    }

    /**
     * 其中 token 为本地估算值的行数
     */
    public void setEstimatedRows(final Long estimatedRows) {
        this.estimatedRows = estimatedRows;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof AiChatTokenStatVo)) return false;
        final AiChatTokenStatVo other = (AiChatTokenStatVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$promptTokens = this.getPromptTokens();
        final Object other$promptTokens = other.getPromptTokens();
        if (this$promptTokens == null ? other$promptTokens != null : !this$promptTokens.equals(other$promptTokens)) return false;
        final Object this$completionTokens = this.getCompletionTokens();
        final Object other$completionTokens = other.getCompletionTokens();
        if (this$completionTokens == null ? other$completionTokens != null : !this$completionTokens.equals(other$completionTokens)) return false;
        final Object this$recordCount = this.getRecordCount();
        final Object other$recordCount = other.getRecordCount();
        if (this$recordCount == null ? other$recordCount != null : !this$recordCount.equals(other$recordCount)) return false;
        final Object this$estimatedRows = this.getEstimatedRows();
        final Object other$estimatedRows = other.getEstimatedRows();
        if (this$estimatedRows == null ? other$estimatedRows != null : !this$estimatedRows.equals(other$estimatedRows)) return false;
        final Object this$chamberName = this.getChamberName();
        final Object other$chamberName = other.getChamberName();
        if (this$chamberName == null ? other$chamberName != null : !this$chamberName.equals(other$chamberName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof AiChatTokenStatVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $promptTokens = this.getPromptTokens();
        result = result * PRIME + ($promptTokens == null ? 43 : $promptTokens.hashCode());
        final Object $completionTokens = this.getCompletionTokens();
        result = result * PRIME + ($completionTokens == null ? 43 : $completionTokens.hashCode());
        final Object $recordCount = this.getRecordCount();
        result = result * PRIME + ($recordCount == null ? 43 : $recordCount.hashCode());
        final Object $estimatedRows = this.getEstimatedRows();
        result = result * PRIME + ($estimatedRows == null ? 43 : $estimatedRows.hashCode());
        final Object $chamberName = this.getChamberName();
        result = result * PRIME + ($chamberName == null ? 43 : $chamberName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "AiChatTokenStatVo(shId=" + this.getShId() + ", chamberName=" + this.getChamberName() + ", promptTokens=" + this.getPromptTokens() + ", completionTokens=" + this.getCompletionTokens() + ", recordCount=" + this.getRecordCount() + ", estimatedRows=" + this.getEstimatedRows() + ")";
    }
}
