package com.shy.common.sms;

import java.util.List;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/1/29
 */
public class SmsRequest {
    private String account;
    private String password;
    private String phones;
    private String content;
    private String sign;
    private String callbackurl;
    private List<SmsSendData> data;

    public SmsRequest() {
    }

    public String getAccount() {
        return this.account;
    }

    public String getPassword() {
        return this.password;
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

    public String getCallbackurl() {
        return this.callbackurl;
    }

    public List<SmsSendData> getData() {
        return this.data;
    }

    public void setAccount(final String account) {
        this.account = account;
    }

    public void setPassword(final String password) {
        this.password = password;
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

    public void setCallbackurl(final String callbackurl) {
        this.callbackurl = callbackurl;
    }

    public void setData(final List<SmsSendData> data) {
        this.data = data;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SmsRequest)) return false;
        final SmsRequest other = (SmsRequest) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$account = this.getAccount();
        final Object other$account = other.getAccount();
        if (this$account == null ? other$account != null : !this$account.equals(other$account)) return false;
        final Object this$password = this.getPassword();
        final Object other$password = other.getPassword();
        if (this$password == null ? other$password != null : !this$password.equals(other$password)) return false;
        final Object this$phones = this.getPhones();
        final Object other$phones = other.getPhones();
        if (this$phones == null ? other$phones != null : !this$phones.equals(other$phones)) return false;
        final Object this$content = this.getContent();
        final Object other$content = other.getContent();
        if (this$content == null ? other$content != null : !this$content.equals(other$content)) return false;
        final Object this$sign = this.getSign();
        final Object other$sign = other.getSign();
        if (this$sign == null ? other$sign != null : !this$sign.equals(other$sign)) return false;
        final Object this$callbackurl = this.getCallbackurl();
        final Object other$callbackurl = other.getCallbackurl();
        if (this$callbackurl == null ? other$callbackurl != null : !this$callbackurl.equals(other$callbackurl)) return false;
        final Object this$data = this.getData();
        final Object other$data = other.getData();
        if (this$data == null ? other$data != null : !this$data.equals(other$data)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SmsRequest;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $account = this.getAccount();
        result = result * PRIME + ($account == null ? 43 : $account.hashCode());
        final Object $password = this.getPassword();
        result = result * PRIME + ($password == null ? 43 : $password.hashCode());
        final Object $phones = this.getPhones();
        result = result * PRIME + ($phones == null ? 43 : $phones.hashCode());
        final Object $content = this.getContent();
        result = result * PRIME + ($content == null ? 43 : $content.hashCode());
        final Object $sign = this.getSign();
        result = result * PRIME + ($sign == null ? 43 : $sign.hashCode());
        final Object $callbackurl = this.getCallbackurl();
        result = result * PRIME + ($callbackurl == null ? 43 : $callbackurl.hashCode());
        final Object $data = this.getData();
        result = result * PRIME + ($data == null ? 43 : $data.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SmsRequest(account=" + this.getAccount() + ", password=" + this.getPassword() + ", phones=" + this.getPhones() + ", content=" + this.getContent() + ", sign=" + this.getSign() + ", callbackurl=" + this.getCallbackurl() + ", data=" + this.getData() + ")";
    }
}
