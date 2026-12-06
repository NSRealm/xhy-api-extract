package com.shy.common.sms;

/**
 * @author lxl
 * @Description
 * @createTime 2025年11月24日 15:56:00
 */
public class SmsResponseData {
    private String msgid;
    private String status;
    private String desc;
    private String failPhones;

    public SmsResponseData() {
    }

    public String getMsgid() {
        return this.msgid;
    }

    public String getStatus() {
        return this.status;
    }

    public String getDesc() {
        return this.desc;
    }

    public String getFailPhones() {
        return this.failPhones;
    }

    public void setMsgid(final String msgid) {
        this.msgid = msgid;
    }

    public void setStatus(final String status) {
        this.status = status;
    }

    public void setDesc(final String desc) {
        this.desc = desc;
    }

    public void setFailPhones(final String failPhones) {
        this.failPhones = failPhones;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SmsResponseData)) return false;
        final SmsResponseData other = (SmsResponseData) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$msgid = this.getMsgid();
        final Object other$msgid = other.getMsgid();
        if (this$msgid == null ? other$msgid != null : !this$msgid.equals(other$msgid)) return false;
        final Object this$status = this.getStatus();
        final Object other$status = other.getStatus();
        if (this$status == null ? other$status != null : !this$status.equals(other$status)) return false;
        final Object this$desc = this.getDesc();
        final Object other$desc = other.getDesc();
        if (this$desc == null ? other$desc != null : !this$desc.equals(other$desc)) return false;
        final Object this$failPhones = this.getFailPhones();
        final Object other$failPhones = other.getFailPhones();
        if (this$failPhones == null ? other$failPhones != null : !this$failPhones.equals(other$failPhones)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SmsResponseData;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $msgid = this.getMsgid();
        result = result * PRIME + ($msgid == null ? 43 : $msgid.hashCode());
        final Object $status = this.getStatus();
        result = result * PRIME + ($status == null ? 43 : $status.hashCode());
        final Object $desc = this.getDesc();
        result = result * PRIME + ($desc == null ? 43 : $desc.hashCode());
        final Object $failPhones = this.getFailPhones();
        result = result * PRIME + ($failPhones == null ? 43 : $failPhones.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SmsResponseData(msgid=" + this.getMsgid() + ", status=" + this.getStatus() + ", desc=" + this.getDesc() + ", failPhones=" + this.getFailPhones() + ")";
    }
}
