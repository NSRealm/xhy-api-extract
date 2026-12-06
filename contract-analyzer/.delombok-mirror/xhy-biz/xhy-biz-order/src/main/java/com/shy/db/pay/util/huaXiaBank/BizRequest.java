package com.shy.db.pay.util.huaXiaBank;

import com.shy.common.util.JsonUtils;

/**
 * @author lxl
 * @Description
 * @createTime 2023年11月03日 09:34:00
 */
public class BizRequest {
    private final String version = "2.0";
    private final String appid = "4C564F4170722F7457664C56317658447168546F4C6C30495676383D";
    private String signature;
    private String body;

    public String toJson() {
        return JsonUtils.objectToJson(this);
    }


    public static class BizRequestBuilder {
        private String signature;
        private String body;

        BizRequestBuilder() {
        }

        /**
         * @return {@code this}.
         */
        public BizRequest.BizRequestBuilder signature(final String signature) {
            this.signature = signature;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public BizRequest.BizRequestBuilder body(final String body) {
            this.body = body;
            return this;
        }

        public BizRequest build() {
            return new BizRequest(this.signature, this.body);
        }

        @Override
        public String toString() {
            return "BizRequest.BizRequestBuilder(signature=" + this.signature + ", body=" + this.body + ")";
        }
    }

    public static BizRequest.BizRequestBuilder builder() {
        return new BizRequest.BizRequestBuilder();
    }

    public String getVersion() {
        return this.version;
    }

    public String getAppid() {
        return this.appid;
    }

    public String getSignature() {
        return this.signature;
    }

    public String getBody() {
        return this.body;
    }

    public void setSignature(final String signature) {
        this.signature = signature;
    }

    public void setBody(final String body) {
        this.body = body;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof BizRequest)) return false;
        final BizRequest other = (BizRequest) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$version = this.getVersion();
        final Object other$version = other.getVersion();
        if (this$version == null ? other$version != null : !this$version.equals(other$version)) return false;
        final Object this$appid = this.getAppid();
        final Object other$appid = other.getAppid();
        if (this$appid == null ? other$appid != null : !this$appid.equals(other$appid)) return false;
        final Object this$signature = this.getSignature();
        final Object other$signature = other.getSignature();
        if (this$signature == null ? other$signature != null : !this$signature.equals(other$signature)) return false;
        final Object this$body = this.getBody();
        final Object other$body = other.getBody();
        if (this$body == null ? other$body != null : !this$body.equals(other$body)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof BizRequest;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $version = this.getVersion();
        result = result * PRIME + ($version == null ? 43 : $version.hashCode());
        final Object $appid = this.getAppid();
        result = result * PRIME + ($appid == null ? 43 : $appid.hashCode());
        final Object $signature = this.getSignature();
        result = result * PRIME + ($signature == null ? 43 : $signature.hashCode());
        final Object $body = this.getBody();
        result = result * PRIME + ($body == null ? 43 : $body.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "BizRequest(version=" + this.getVersion() + ", appid=" + this.getAppid() + ", signature=" + this.getSignature() + ", body=" + this.getBody() + ")";
    }

    public BizRequest() {
    }

    public BizRequest(final String signature, final String body) {
        this.signature = signature;
        this.body = body;
    }
}
