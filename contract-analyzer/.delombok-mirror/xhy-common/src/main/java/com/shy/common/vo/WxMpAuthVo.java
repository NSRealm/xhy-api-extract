package com.shy.common.vo;

public class WxMpAuthVo {
    private String appId;
    private String openId;
    private String messageTemplateId;

    public WxMpAuthVo() {
    }

    public String getAppId() {
        return this.appId;
    }

    public String getOpenId() {
        return this.openId;
    }

    public String getMessageTemplateId() {
        return this.messageTemplateId;
    }

    public void setAppId(final String appId) {
        this.appId = appId;
    }

    public void setOpenId(final String openId) {
        this.openId = openId;
    }

    public void setMessageTemplateId(final String messageTemplateId) {
        this.messageTemplateId = messageTemplateId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof WxMpAuthVo)) return false;
        final WxMpAuthVo other = (WxMpAuthVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$appId = this.getAppId();
        final Object other$appId = other.getAppId();
        if (this$appId == null ? other$appId != null : !this$appId.equals(other$appId)) return false;
        final Object this$openId = this.getOpenId();
        final Object other$openId = other.getOpenId();
        if (this$openId == null ? other$openId != null : !this$openId.equals(other$openId)) return false;
        final Object this$messageTemplateId = this.getMessageTemplateId();
        final Object other$messageTemplateId = other.getMessageTemplateId();
        if (this$messageTemplateId == null ? other$messageTemplateId != null : !this$messageTemplateId.equals(other$messageTemplateId)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof WxMpAuthVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $appId = this.getAppId();
        result = result * PRIME + ($appId == null ? 43 : $appId.hashCode());
        final Object $openId = this.getOpenId();
        result = result * PRIME + ($openId == null ? 43 : $openId.hashCode());
        final Object $messageTemplateId = this.getMessageTemplateId();
        result = result * PRIME + ($messageTemplateId == null ? 43 : $messageTemplateId.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "WxMpAuthVo(appId=" + this.getAppId() + ", openId=" + this.getOpenId() + ", messageTemplateId=" + this.getMessageTemplateId() + ")";
    }
}
