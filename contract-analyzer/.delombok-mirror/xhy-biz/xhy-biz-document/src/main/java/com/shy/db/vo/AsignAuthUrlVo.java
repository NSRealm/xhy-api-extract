package com.shy.db.vo;

/**
 * 爱签认证链接（接口 2 出参）。
 */
public class AsignAuthUrlVo {
    /**
     * 优先 shortUrl，缺省时用 longUrl
     */
    private String authUrl;
    /**
     * 爱签流程号，排查用
     */
    private String flowId;

    public AsignAuthUrlVo() {
    }

    /**
     * 优先 shortUrl，缺省时用 longUrl
     */
    public String getAuthUrl() {
        return this.authUrl;
    }

    /**
     * 爱签流程号，排查用
     */
    public String getFlowId() {
        return this.flowId;
    }

    /**
     * 优先 shortUrl，缺省时用 longUrl
     */
    public void setAuthUrl(final String authUrl) {
        this.authUrl = authUrl;
    }

    /**
     * 爱签流程号，排查用
     */
    public void setFlowId(final String flowId) {
        this.flowId = flowId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof AsignAuthUrlVo)) return false;
        final AsignAuthUrlVo other = (AsignAuthUrlVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$authUrl = this.getAuthUrl();
        final Object other$authUrl = other.getAuthUrl();
        if (this$authUrl == null ? other$authUrl != null : !this$authUrl.equals(other$authUrl)) return false;
        final Object this$flowId = this.getFlowId();
        final Object other$flowId = other.getFlowId();
        if (this$flowId == null ? other$flowId != null : !this$flowId.equals(other$flowId)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof AsignAuthUrlVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $authUrl = this.getAuthUrl();
        result = result * PRIME + ($authUrl == null ? 43 : $authUrl.hashCode());
        final Object $flowId = this.getFlowId();
        result = result * PRIME + ($flowId == null ? 43 : $flowId.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "AsignAuthUrlVo(authUrl=" + this.getAuthUrl() + ", flowId=" + this.getFlowId() + ")";
    }
}
