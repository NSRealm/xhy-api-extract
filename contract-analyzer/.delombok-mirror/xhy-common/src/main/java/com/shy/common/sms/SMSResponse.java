package com.shy.common.sms;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class SMSResponse implements Serializable {
    private static final long serialVersionUID = 8213256972105454401L;
    /**
     * 短信编号
     */
    private String msgid;
    /**
     * 短信提交结果
     */
    private String result;
    /**
     * 短信发送结果：0——成功；1——接口处理失败；2——运营商网关失败
     */
    private Integer status;
    /**
     * 短信发送结果：0——成功；1——接口处理失败；2——运营商网关失败
     */
    private Integer smsCount;
    /**
     * 发送描述信息
     */
    private String desc;
    /**
     * 下行手机号码
     */
    private String phone;
    /**
     * 如果提交的号码中含有错误（格式）号码将在此显示
     */
    private String failPhones;
    /**
     * 只有提交失败的号码才在data里返回
     */
    private List<SmsResponseData> data;

    public List<SmsResponseData> getData() {
        return data == null ? new ArrayList<>() : data;
    }

    public SMSResponse() {
    }

    /**
     * 短信编号
     */
    public String getMsgid() {
        return this.msgid;
    }

    /**
     * 短信提交结果
     */
    public String getResult() {
        return this.result;
    }

    /**
     * 短信发送结果：0——成功；1——接口处理失败；2——运营商网关失败
     */
    public Integer getStatus() {
        return this.status;
    }

    /**
     * 短信发送结果：0——成功；1——接口处理失败；2——运营商网关失败
     */
    public Integer getSmsCount() {
        return this.smsCount;
    }

    /**
     * 发送描述信息
     */
    public String getDesc() {
        return this.desc;
    }

    /**
     * 下行手机号码
     */
    public String getPhone() {
        return this.phone;
    }

    /**
     * 如果提交的号码中含有错误（格式）号码将在此显示
     */
    public String getFailPhones() {
        return this.failPhones;
    }

    /**
     * 短信编号
     */
    public void setMsgid(final String msgid) {
        this.msgid = msgid;
    }

    /**
     * 短信提交结果
     */
    public void setResult(final String result) {
        this.result = result;
    }

    /**
     * 短信发送结果：0——成功；1——接口处理失败；2——运营商网关失败
     */
    public void setStatus(final Integer status) {
        this.status = status;
    }

    /**
     * 短信发送结果：0——成功；1——接口处理失败；2——运营商网关失败
     */
    public void setSmsCount(final Integer smsCount) {
        this.smsCount = smsCount;
    }

    /**
     * 发送描述信息
     */
    public void setDesc(final String desc) {
        this.desc = desc;
    }

    /**
     * 下行手机号码
     */
    public void setPhone(final String phone) {
        this.phone = phone;
    }

    /**
     * 如果提交的号码中含有错误（格式）号码将在此显示
     */
    public void setFailPhones(final String failPhones) {
        this.failPhones = failPhones;
    }

    /**
     * 只有提交失败的号码才在data里返回
     */
    public void setData(final List<SmsResponseData> data) {
        this.data = data;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SMSResponse)) return false;
        final SMSResponse other = (SMSResponse) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$status = this.getStatus();
        final Object other$status = other.getStatus();
        if (this$status == null ? other$status != null : !this$status.equals(other$status)) return false;
        final Object this$smsCount = this.getSmsCount();
        final Object other$smsCount = other.getSmsCount();
        if (this$smsCount == null ? other$smsCount != null : !this$smsCount.equals(other$smsCount)) return false;
        final Object this$msgid = this.getMsgid();
        final Object other$msgid = other.getMsgid();
        if (this$msgid == null ? other$msgid != null : !this$msgid.equals(other$msgid)) return false;
        final Object this$result = this.getResult();
        final Object other$result = other.getResult();
        if (this$result == null ? other$result != null : !this$result.equals(other$result)) return false;
        final Object this$desc = this.getDesc();
        final Object other$desc = other.getDesc();
        if (this$desc == null ? other$desc != null : !this$desc.equals(other$desc)) return false;
        final Object this$phone = this.getPhone();
        final Object other$phone = other.getPhone();
        if (this$phone == null ? other$phone != null : !this$phone.equals(other$phone)) return false;
        final Object this$failPhones = this.getFailPhones();
        final Object other$failPhones = other.getFailPhones();
        if (this$failPhones == null ? other$failPhones != null : !this$failPhones.equals(other$failPhones)) return false;
        final Object this$data = this.getData();
        final Object other$data = other.getData();
        if (this$data == null ? other$data != null : !this$data.equals(other$data)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SMSResponse;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $status = this.getStatus();
        result = result * PRIME + ($status == null ? 43 : $status.hashCode());
        final Object $smsCount = this.getSmsCount();
        result = result * PRIME + ($smsCount == null ? 43 : $smsCount.hashCode());
        final Object $msgid = this.getMsgid();
        result = result * PRIME + ($msgid == null ? 43 : $msgid.hashCode());
        final Object $result = this.getResult();
        result = result * PRIME + ($result == null ? 43 : $result.hashCode());
        final Object $desc = this.getDesc();
        result = result * PRIME + ($desc == null ? 43 : $desc.hashCode());
        final Object $phone = this.getPhone();
        result = result * PRIME + ($phone == null ? 43 : $phone.hashCode());
        final Object $failPhones = this.getFailPhones();
        result = result * PRIME + ($failPhones == null ? 43 : $failPhones.hashCode());
        final Object $data = this.getData();
        result = result * PRIME + ($data == null ? 43 : $data.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SMSResponse(msgid=" + this.getMsgid() + ", result=" + this.getResult() + ", status=" + this.getStatus() + ", smsCount=" + this.getSmsCount() + ", desc=" + this.getDesc() + ", phone=" + this.getPhone() + ", failPhones=" + this.getFailPhones() + ", data=" + this.getData() + ")";
    }
}
