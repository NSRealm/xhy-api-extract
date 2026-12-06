package com.shy.superAdmin.dto;

import java.util.List;

/**
 * 会话详情返回：整段会话的原始行（时间正序）+ 是否被截断。
 */
public class AiChatRecordDetailVo {
    /**
     * 原始行（提问/回答成对，按时间正序）
     */
    private List<AiChatRecordRowVo> rows;
    /**
     * true=会话行数超过上限被截断（页面需提示"仅显示前 N 条"）
     */
    private Boolean truncated;

    public AiChatRecordDetailVo() {
    }

    /**
     * 原始行（提问/回答成对，按时间正序）
     */
    public List<AiChatRecordRowVo> getRows() {
        return this.rows;
    }

    /**
     * true=会话行数超过上限被截断（页面需提示"仅显示前 N 条"）
     */
    public Boolean getTruncated() {
        return this.truncated;
    }

    /**
     * 原始行（提问/回答成对，按时间正序）
     */
    public void setRows(final List<AiChatRecordRowVo> rows) {
        this.rows = rows;
    }

    /**
     * true=会话行数超过上限被截断（页面需提示"仅显示前 N 条"）
     */
    public void setTruncated(final Boolean truncated) {
        this.truncated = truncated;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof AiChatRecordDetailVo)) return false;
        final AiChatRecordDetailVo other = (AiChatRecordDetailVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$truncated = this.getTruncated();
        final Object other$truncated = other.getTruncated();
        if (this$truncated == null ? other$truncated != null : !this$truncated.equals(other$truncated)) return false;
        final Object this$rows = this.getRows();
        final Object other$rows = other.getRows();
        if (this$rows == null ? other$rows != null : !this$rows.equals(other$rows)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof AiChatRecordDetailVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $truncated = this.getTruncated();
        result = result * PRIME + ($truncated == null ? 43 : $truncated.hashCode());
        final Object $rows = this.getRows();
        result = result * PRIME + ($rows == null ? 43 : $rows.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "AiChatRecordDetailVo(rows=" + this.getRows() + ", truncated=" + this.getTruncated() + ")";
    }
}
