package com.shy.superAdmin.dto;

import java.io.Serializable;

/**
 * 会话详情行：**表里的原始行**（role=1 提问 / role=2 回答），供前端"一轮一块"渲染。
 * <p>
 * 详情页会对 {@code content} 里的手机号做掩码（见 {@code ChatContentMasker}）——列表保持原文以便关键词定位。
 */
public class AiChatRecordRowVo implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 记录主键
     */
    private Long id;
    /**
     * 所属轮次的请求 id
     */
    private String requestId;
    /**
     * 1=用户提问 2=助手回答
     */
    private Integer role;
    /**
     * 角色文案（超管侧补齐）
     */
    private String roleText;
    /**
     * 内容原文（详情页已对手机号掩码）
     */
    private String content;
    /**
     * 命中工具（仅回答行）
     */
    private String toolCalls;
    /**
     * 下发卡片类型（仅回答行）
     */
    private String widgets;
    /**
     * 1=正常 2=异常中断
     */
    private Integer status;
    /**
     * 状态文案
     */
    private String statusText;
    /**
     * 异常信息（仅异常轮次）
     */
    private String errorMsg;
    /**
     * 整轮耗时（毫秒）
     */
    private Long costMs;
    /**
     * 输入 token（仅回答行）
     */
    private Integer promptTokens;
    /**
     * 输出 token（仅回答行）
     */
    private Integer completionTokens;
    /**
     * true=token 为本地估算值
     */
    private Boolean tokensEstimated;
    /**
     * 记录时间（yyyy-MM-dd HH:mm:ss）
     */
    private String createTime;

    public AiChatRecordRowVo() {
    }

    /**
     * 记录主键
     */
    public Long getId() {
        return this.id;
    }

    /**
     * 所属轮次的请求 id
     */
    public String getRequestId() {
        return this.requestId;
    }

    /**
     * 1=用户提问 2=助手回答
     */
    public Integer getRole() {
        return this.role;
    }

    /**
     * 角色文案（超管侧补齐）
     */
    public String getRoleText() {
        return this.roleText;
    }

    /**
     * 内容原文（详情页已对手机号掩码）
     */
    public String getContent() {
        return this.content;
    }

    /**
     * 命中工具（仅回答行）
     */
    public String getToolCalls() {
        return this.toolCalls;
    }

    /**
     * 下发卡片类型（仅回答行）
     */
    public String getWidgets() {
        return this.widgets;
    }

    /**
     * 1=正常 2=异常中断
     */
    public Integer getStatus() {
        return this.status;
    }

    /**
     * 状态文案
     */
    public String getStatusText() {
        return this.statusText;
    }

    /**
     * 异常信息（仅异常轮次）
     */
    public String getErrorMsg() {
        return this.errorMsg;
    }

    /**
     * 整轮耗时（毫秒）
     */
    public Long getCostMs() {
        return this.costMs;
    }

    /**
     * 输入 token（仅回答行）
     */
    public Integer getPromptTokens() {
        return this.promptTokens;
    }

    /**
     * 输出 token（仅回答行）
     */
    public Integer getCompletionTokens() {
        return this.completionTokens;
    }

    /**
     * true=token 为本地估算值
     */
    public Boolean getTokensEstimated() {
        return this.tokensEstimated;
    }

    /**
     * 记录时间（yyyy-MM-dd HH:mm:ss）
     */
    public String getCreateTime() {
        return this.createTime;
    }

    /**
     * 记录主键
     */
    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 所属轮次的请求 id
     */
    public void setRequestId(final String requestId) {
        this.requestId = requestId;
    }

    /**
     * 1=用户提问 2=助手回答
     */
    public void setRole(final Integer role) {
        this.role = role;
    }

    /**
     * 角色文案（超管侧补齐）
     */
    public void setRoleText(final String roleText) {
        this.roleText = roleText;
    }

    /**
     * 内容原文（详情页已对手机号掩码）
     */
    public void setContent(final String content) {
        this.content = content;
    }

    /**
     * 命中工具（仅回答行）
     */
    public void setToolCalls(final String toolCalls) {
        this.toolCalls = toolCalls;
    }

    /**
     * 下发卡片类型（仅回答行）
     */
    public void setWidgets(final String widgets) {
        this.widgets = widgets;
    }

    /**
     * 1=正常 2=异常中断
     */
    public void setStatus(final Integer status) {
        this.status = status;
    }

    /**
     * 状态文案
     */
    public void setStatusText(final String statusText) {
        this.statusText = statusText;
    }

    /**
     * 异常信息（仅异常轮次）
     */
    public void setErrorMsg(final String errorMsg) {
        this.errorMsg = errorMsg;
    }

    /**
     * 整轮耗时（毫秒）
     */
    public void setCostMs(final Long costMs) {
        this.costMs = costMs;
    }

    /**
     * 输入 token（仅回答行）
     */
    public void setPromptTokens(final Integer promptTokens) {
        this.promptTokens = promptTokens;
    }

    /**
     * 输出 token（仅回答行）
     */
    public void setCompletionTokens(final Integer completionTokens) {
        this.completionTokens = completionTokens;
    }

    /**
     * true=token 为本地估算值
     */
    public void setTokensEstimated(final Boolean tokensEstimated) {
        this.tokensEstimated = tokensEstimated;
    }

    /**
     * 记录时间（yyyy-MM-dd HH:mm:ss）
     */
    public void setCreateTime(final String createTime) {
        this.createTime = createTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof AiChatRecordRowVo)) return false;
        final AiChatRecordRowVo other = (AiChatRecordRowVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$role = this.getRole();
        final Object other$role = other.getRole();
        if (this$role == null ? other$role != null : !this$role.equals(other$role)) return false;
        final Object this$status = this.getStatus();
        final Object other$status = other.getStatus();
        if (this$status == null ? other$status != null : !this$status.equals(other$status)) return false;
        final Object this$costMs = this.getCostMs();
        final Object other$costMs = other.getCostMs();
        if (this$costMs == null ? other$costMs != null : !this$costMs.equals(other$costMs)) return false;
        final Object this$promptTokens = this.getPromptTokens();
        final Object other$promptTokens = other.getPromptTokens();
        if (this$promptTokens == null ? other$promptTokens != null : !this$promptTokens.equals(other$promptTokens)) return false;
        final Object this$completionTokens = this.getCompletionTokens();
        final Object other$completionTokens = other.getCompletionTokens();
        if (this$completionTokens == null ? other$completionTokens != null : !this$completionTokens.equals(other$completionTokens)) return false;
        final Object this$tokensEstimated = this.getTokensEstimated();
        final Object other$tokensEstimated = other.getTokensEstimated();
        if (this$tokensEstimated == null ? other$tokensEstimated != null : !this$tokensEstimated.equals(other$tokensEstimated)) return false;
        final Object this$requestId = this.getRequestId();
        final Object other$requestId = other.getRequestId();
        if (this$requestId == null ? other$requestId != null : !this$requestId.equals(other$requestId)) return false;
        final Object this$roleText = this.getRoleText();
        final Object other$roleText = other.getRoleText();
        if (this$roleText == null ? other$roleText != null : !this$roleText.equals(other$roleText)) return false;
        final Object this$content = this.getContent();
        final Object other$content = other.getContent();
        if (this$content == null ? other$content != null : !this$content.equals(other$content)) return false;
        final Object this$toolCalls = this.getToolCalls();
        final Object other$toolCalls = other.getToolCalls();
        if (this$toolCalls == null ? other$toolCalls != null : !this$toolCalls.equals(other$toolCalls)) return false;
        final Object this$widgets = this.getWidgets();
        final Object other$widgets = other.getWidgets();
        if (this$widgets == null ? other$widgets != null : !this$widgets.equals(other$widgets)) return false;
        final Object this$statusText = this.getStatusText();
        final Object other$statusText = other.getStatusText();
        if (this$statusText == null ? other$statusText != null : !this$statusText.equals(other$statusText)) return false;
        final Object this$errorMsg = this.getErrorMsg();
        final Object other$errorMsg = other.getErrorMsg();
        if (this$errorMsg == null ? other$errorMsg != null : !this$errorMsg.equals(other$errorMsg)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof AiChatRecordRowVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $role = this.getRole();
        result = result * PRIME + ($role == null ? 43 : $role.hashCode());
        final Object $status = this.getStatus();
        result = result * PRIME + ($status == null ? 43 : $status.hashCode());
        final Object $costMs = this.getCostMs();
        result = result * PRIME + ($costMs == null ? 43 : $costMs.hashCode());
        final Object $promptTokens = this.getPromptTokens();
        result = result * PRIME + ($promptTokens == null ? 43 : $promptTokens.hashCode());
        final Object $completionTokens = this.getCompletionTokens();
        result = result * PRIME + ($completionTokens == null ? 43 : $completionTokens.hashCode());
        final Object $tokensEstimated = this.getTokensEstimated();
        result = result * PRIME + ($tokensEstimated == null ? 43 : $tokensEstimated.hashCode());
        final Object $requestId = this.getRequestId();
        result = result * PRIME + ($requestId == null ? 43 : $requestId.hashCode());
        final Object $roleText = this.getRoleText();
        result = result * PRIME + ($roleText == null ? 43 : $roleText.hashCode());
        final Object $content = this.getContent();
        result = result * PRIME + ($content == null ? 43 : $content.hashCode());
        final Object $toolCalls = this.getToolCalls();
        result = result * PRIME + ($toolCalls == null ? 43 : $toolCalls.hashCode());
        final Object $widgets = this.getWidgets();
        result = result * PRIME + ($widgets == null ? 43 : $widgets.hashCode());
        final Object $statusText = this.getStatusText();
        result = result * PRIME + ($statusText == null ? 43 : $statusText.hashCode());
        final Object $errorMsg = this.getErrorMsg();
        result = result * PRIME + ($errorMsg == null ? 43 : $errorMsg.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "AiChatRecordRowVo(id=" + this.getId() + ", requestId=" + this.getRequestId() + ", role=" + this.getRole() + ", roleText=" + this.getRoleText() + ", content=" + this.getContent() + ", toolCalls=" + this.getToolCalls() + ", widgets=" + this.getWidgets() + ", status=" + this.getStatus() + ", statusText=" + this.getStatusText() + ", errorMsg=" + this.getErrorMsg() + ", costMs=" + this.getCostMs() + ", promptTokens=" + this.getPromptTokens() + ", completionTokens=" + this.getCompletionTokens() + ", tokensEstimated=" + this.getTokensEstimated() + ", createTime=" + this.getCreateTime() + ")";
    }
}
