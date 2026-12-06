package com.shy.common.sms;

/**
 * @author lxl
 * @Description
 * @createTime 2025年11月24日 15:56:00
 */
public class SmsSendData {
    private String msgid;
    private String phones;
    private String content;
    private String sign;

    public SmsSendData() {
    }

    public String getMsgid() {
        return this.msgid;
    }

    public String getPhones() {
        return this.phones;
    }

    public String getContent() {
        return this.content;
    }

    public String getSign() {
        return this.sign;
    }

    public void setMsgid(final String msgid) {
        this.msgid = msgid;
    }

    public void setPhones(final String phones) {
        this.phones = phones;
    }

    public void setContent(final String content) {
        this.content = content;
    }

    public void setSign(final String sign) {
        this.sign = sign;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SmsSendData)) return false;
        final SmsSendData other = (SmsSendData) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$msgid = this.getMsgid();
        final Object other$msgid = other.getMsgid();
        if (this$msgid == null ? other$msgid != null : !this$msgid.equals(other$msgid)) return false;
        final Object this$phones = this.getPhones();
        final Object other$phones = other.getPhones();
        if (this$phones == null ? other$phones != null : !this$phones.equals(other$phones)) return false;
        final Object this$content = this.getContent();
        final Object other$content = other.getContent();
        if (this$content == null ? other$content != null : !this$content.equals(other$content)) return false;
        final Object this$sign = this.getSign();
        final Object other$sign = other.getSign();
        if (this$sign == null ? other$sign != null : !this$sign.equals(other$sign)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SmsSendData;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $msgid = this.getMsgid();
        result = result * PRIME + ($msgid == null ? 43 : $msgid.hashCode());
        final Object $phones = this.getPhones();
        result = result * PRIME + ($phones == null ? 43 : $phones.hashCode());
        final Object $content = this.getContent();
        result = result * PRIME + ($content == null ? 43 : $content.hashCode());
        final Object $sign = this.getSign();
        result = result * PRIME + ($sign == null ? 43 : $sign.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SmsSendData(msgid=" + this.getMsgid() + ", phones=" + this.getPhones() + ", content=" + this.getContent() + ", sign=" + this.getSign() + ")";
    }
}
