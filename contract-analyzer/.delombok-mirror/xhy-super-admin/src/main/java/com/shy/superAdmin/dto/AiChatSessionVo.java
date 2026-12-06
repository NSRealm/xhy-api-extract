package com.shy.superAdmin.dto;

import java.io.Serializable;

/**
 * 会话记录列表行：**一行 = 一个会话**（agent 侧按 sh_id + conversation_id 聚合后返回）。
 * <p>
 * 字段与 agent 内部接口出参一致；{@code chamberName} 由超管侧按 shId 批量反查补齐
 * （商会名在主库，不跨库查）。轮次明细走详情接口（按时间正序、一轮一块）。
 * <p>
 * 口径提醒：{@code firstTime/turnCount/token} 是该会话**全量**数据；时间范围筛选的是
 * "**会话最后活跃时间**落在窗口内"，不是用来裁剪统计的。
 */
public class AiChatSessionVo implements Serializable {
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
     * 用户 id
     */
    private Long userId;
    /**
     * 会话 id（点开详情用）
     */
    private String conversationId;
    /**
     * 该会话最早的记录时间
     */
    private String firstTime;
    /**
     * 该会话最后活跃时间（列表排序字段）
     */
    private String lastTime;
    /**
     * 轮数（= 回答行数）
     */
    private Long turnCount;
    /**
     * 输入 token 合计（回答行）
     */
    private Long promptTokens;
    /**
     * 输出 token 合计（回答行）
     */
    private Long completionTokens;
    /**
     * 其中 token 为本地估算值的行数（>0 时列表标注"含估算"）
     */
    private Long estimatedRows;

    public AiChatSessionVo() {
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
     * 用户 id
     */
    public Long getUserId() {
        return this.userId;
    }

    /**
     * 会话 id（点开详情用）
     */
    public String getConversationId() {
        return this.conversationId;
    }

    /**
     * 该会话最早的记录时间
     */
    public String getFirstTime() {
        return this.firstTime;
    }

    /**
     * 该会话最后活跃时间（列表排序字段）
     */
    public String getLastTime() {
        return this.lastTime;
    }

    /**
     * 轮数（= 回答行数）
     */
    public Long getTurnCount() {
        return this.turnCount;
    }

    /**
     * 输入 token 合计（回答行）
     */
    public Long getPromptTokens() {
        return this.promptTokens;
    }

    /**
     * 输出 token 合计（回答行）
     */
    public Long getCompletionTokens() {
        return this.completionTokens;
    }

    /**
     * 其中 token 为本地估算值的行数（>0 时列表标注"含估算"）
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
     * 用户 id
     */
    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    /**
     * 会话 id（点开详情用）
     */
    public void setConversationId(final String conversationId) {
        this.conversationId = conversationId;
    }

    /**
     * 该会话最早的记录时间
     */
    public void setFirstTime(final String firstTime) {
        this.firstTime = firstTime;
    }

    /**
     * 该会话最后活跃时间（列表排序字段）
     */
    public void setLastTime(final String lastTime) {
        this.lastTime = lastTime;
    }

    /**
     * 轮数（= 回答行数）
     */
    public void setTurnCount(final Long turnCount) {
        this.turnCount = turnCount;
    }

    /**
     * 输入 token 合计（回答行）
     */
    public void setPromptTokens(final Long promptTokens) {
        this.promptTokens = promptTokens;
    }

    /**
     * 输出 token 合计（回答行）
     */
    public void setCompletionTokens(final Long completionTokens) {
        this.completionTokens = completionTokens;
    }

    /**
     * 其中 token 为本地估算值的行数（>0 时列表标注"含估算"）
     */
    public void setEstimatedRows(final Long estimatedRows) {
        this.estimatedRows = estimatedRows;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof AiChatSessionVo)) return false;
        final AiChatSessionVo other = (AiChatSessionVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$turnCount = this.getTurnCount();
        final Object other$turnCount = other.getTurnCount();
        if (this$turnCount == null ? other$turnCount != null : !this$turnCount.equals(other$turnCount)) return false;
        final Object this$promptTokens = this.getPromptTokens();
        final Object other$promptTokens = other.getPromptTokens();
        if (this$promptTokens == null ? other$promptTokens != null : !this$promptTokens.equals(other$promptTokens)) return false;
        final Object this$completionTokens = this.getCompletionTokens();
        final Object other$completionTokens = other.getCompletionTokens();
        if (this$completionTokens == null ? other$completionTokens != null : !this$completionTokens.equals(other$completionTokens)) return false;
        final Object this$estimatedRows = this.getEstimatedRows();
        final Object other$estimatedRows = other.getEstimatedRows();
        if (this$estimatedRows == null ? other$estimatedRows != null : !this$estimatedRows.equals(other$estimatedRows)) return false;
        final Object this$chamberName = this.getChamberName();
        final Object other$chamberName = other.getChamberName();
        if (this$chamberName == null ? other$chamberName != null : !this$chamberName.equals(other$chamberName)) return false;
        final Object this$conversationId = this.getConversationId();
        final Object other$conversationId = other.getConversationId();
        if (this$conversationId == null ? other$conversationId != null : !this$conversationId.equals(other$conversationId)) return false;
        final Object this$firstTime = this.getFirstTime();
        final Object other$firstTime = other.getFirstTime();
        if (this$firstTime == null ? other$firstTime != null : !this$firstTime.equals(other$firstTime)) return false;
        final Object this$lastTime = this.getLastTime();
        final Object other$lastTime = other.getLastTime();
        if (this$lastTime == null ? other$lastTime != null : !this$lastTime.equals(other$lastTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof AiChatSessionVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $turnCount = this.getTurnCount();
        result = result * PRIME + ($turnCount == null ? 43 : $turnCount.hashCode());
        final Object $promptTokens = this.getPromptTokens();
        result = result * PRIME + ($promptTokens == null ? 43 : $promptTokens.hashCode());
        final Object $completionTokens = this.getCompletionTokens();
        result = result * PRIME + ($completionTokens == null ? 43 : $completionTokens.hashCode());
        final Object $estimatedRows = this.getEstimatedRows();
        result = result * PRIME + ($estimatedRows == null ? 43 : $estimatedRows.hashCode());
        final Object $chamberName = this.getChamberName();
        result = result * PRIME + ($chamberName == null ? 43 : $chamberName.hashCode());
        final Object $conversationId = this.getConversationId();
        result = result * PRIME + ($conversationId == null ? 43 : $conversationId.hashCode());
        final Object $firstTime = this.getFirstTime();
        result = result * PRIME + ($firstTime == null ? 43 : $firstTime.hashCode());
        final Object $lastTime = this.getLastTime();
        result = result * PRIME + ($lastTime == null ? 43 : $lastTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "AiChatSessionVo(shId=" + this.getShId() + ", chamberName=" + this.getChamberName() + ", userId=" + this.getUserId() + ", conversationId=" + this.getConversationId() + ", firstTime=" + this.getFirstTime() + ", lastTime=" + this.getLastTime() + ", turnCount=" + this.getTurnCount() + ", promptTokens=" + this.getPromptTokens() + ", completionTokens=" + this.getCompletionTokens() + ", estimatedRows=" + this.getEstimatedRows() + ")";
    }
}
