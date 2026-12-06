package com.shy.db.entity;

import com.shy.common.util.Valid;
import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`zp_pay_mch`")
public class TkPayMch implements Serializable {
    /**
     * 主键
     */
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @NotNull(groups = {Valid.Update.class}, message = "id can\'t be null!")
    private Integer id;
    /**
     * 商会id
     */
    @Column(name = "`sh_id`")
    @NotNull(groups = {Valid.Create.class}, message = "shId can\'t be null!")
    private Integer shId;
    /**
     * 小程序appid
     */
    @Column(name = "`appid`")
    private String appid;
    /**
     * 商户号
     */
    @Column(name = "`mch_id`")
    @NotBlank(groups = {Valid.Create.class}, message = "mchId can\'t be null!")
    private String mchId;
    /**
     * 账户名称
     */
    @Column(name = "`account_name`")
    private String accountName;
    /**
     * 银行卡号
     */
    @Column(name = "`bank_card_no`")
    private String bankCardNo;
    /**
     * 商户号
     */
    @Column(name = "`pay_cert`")
    private String payCert;
    /**
     * 秘钥key
     */
    @Column(name = "`mch_key`")
    private String mchKey;
    /**
     * 是否软删除1表示删除
     */
    @Column(name = "`deleted`")
    private Integer deleted;
    /**
     * 支付账号类型 1 微信支付独立商户 2 微信支付特约商户 3 mb分账总账户 4 分账子账户 5汇付天下 6移领 7 富友支付 494 华夏银行定制
     */
    @Column(name = "`type`")
    @NotNull(groups = {Valid.Create.class}, message = "type can\'t be null!")
    private Integer type;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Transient
    private Boolean certUpload;
    @Transient
    private Boolean wxV3CertUpload;
    private static final long serialVersionUID = 1L;

    public TkPayMch() {
    }

    /**
     * 主键
     */
    public Integer getId() {
        return this.id;
    }

    /**
     * 商会id
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 小程序appid
     */
    public String getAppid() {
        return this.appid;
    }

    /**
     * 商户号
     */
    public String getMchId() {
        return this.mchId;
    }

    /**
     * 账户名称
     */
    public String getAccountName() {
        return this.accountName;
    }

    /**
     * 银行卡号
     */
    public String getBankCardNo() {
        return this.bankCardNo;
    }

    /**
     * 商户号
     */
    public String getPayCert() {
        return this.payCert;
    }

    /**
     * 秘钥key
     */
    public String getMchKey() {
        return this.mchKey;
    }

    /**
     * 是否软删除1表示删除
     */
    public Integer getDeleted() {
        return this.deleted;
    }

    /**
     * 支付账号类型 1 微信支付独立商户 2 微信支付特约商户 3 mb分账总账户 4 分账子账户 5汇付天下 6移领 7 富友支付 494 华夏银行定制
     */
    public Integer getType() {
        return this.type;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public Boolean getCertUpload() {
        return this.certUpload;
    }

    public Boolean getWxV3CertUpload() {
        return this.wxV3CertUpload;
    }

    /**
     * 主键
     */
    public void setId(final Integer id) {
        this.id = id;
    }

    /**
     * 商会id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 小程序appid
     */
    public void setAppid(final String appid) {
        this.appid = appid;
    }

    /**
     * 商户号
     */
    public void setMchId(final String mchId) {
        this.mchId = mchId;
    }

    /**
     * 账户名称
     */
    public void setAccountName(final String accountName) {
        this.accountName = accountName;
    }

    /**
     * 银行卡号
     */
    public void setBankCardNo(final String bankCardNo) {
        this.bankCardNo = bankCardNo;
    }

    /**
     * 商户号
     */
    public void setPayCert(final String payCert) {
        this.payCert = payCert;
    }

    /**
     * 秘钥key
     */
    public void setMchKey(final String mchKey) {
        this.mchKey = mchKey;
    }

    /**
     * 是否软删除1表示删除
     */
    public void setDeleted(final Integer deleted) {
        this.deleted = deleted;
    }

    /**
     * 支付账号类型 1 微信支付独立商户 2 微信支付特约商户 3 mb分账总账户 4 分账子账户 5汇付天下 6移领 7 富友支付 494 华夏银行定制
     */
    public void setType(final Integer type) {
        this.type = type;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setCertUpload(final Boolean certUpload) {
        this.certUpload = certUpload;
    }

    public void setWxV3CertUpload(final Boolean wxV3CertUpload) {
        this.wxV3CertUpload = wxV3CertUpload;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof TkPayMch)) return false;
        final TkPayMch other = (TkPayMch) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$certUpload = this.getCertUpload();
        final Object other$certUpload = other.getCertUpload();
        if (this$certUpload == null ? other$certUpload != null : !this$certUpload.equals(other$certUpload)) return false;
        final Object this$wxV3CertUpload = this.getWxV3CertUpload();
        final Object other$wxV3CertUpload = other.getWxV3CertUpload();
        if (this$wxV3CertUpload == null ? other$wxV3CertUpload != null : !this$wxV3CertUpload.equals(other$wxV3CertUpload)) return false;
        final Object this$appid = this.getAppid();
        final Object other$appid = other.getAppid();
        if (this$appid == null ? other$appid != null : !this$appid.equals(other$appid)) return false;
        final Object this$mchId = this.getMchId();
        final Object other$mchId = other.getMchId();
        if (this$mchId == null ? other$mchId != null : !this$mchId.equals(other$mchId)) return false;
        final Object this$accountName = this.getAccountName();
        final Object other$accountName = other.getAccountName();
        if (this$accountName == null ? other$accountName != null : !this$accountName.equals(other$accountName)) return false;
        final Object this$bankCardNo = this.getBankCardNo();
        final Object other$bankCardNo = other.getBankCardNo();
        if (this$bankCardNo == null ? other$bankCardNo != null : !this$bankCardNo.equals(other$bankCardNo)) return false;
        final Object this$payCert = this.getPayCert();
        final Object other$payCert = other.getPayCert();
        if (this$payCert == null ? other$payCert != null : !this$payCert.equals(other$payCert)) return false;
        final Object this$mchKey = this.getMchKey();
        final Object other$mchKey = other.getMchKey();
        if (this$mchKey == null ? other$mchKey != null : !this$mchKey.equals(other$mchKey)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof TkPayMch;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $certUpload = this.getCertUpload();
        result = result * PRIME + ($certUpload == null ? 43 : $certUpload.hashCode());
        final Object $wxV3CertUpload = this.getWxV3CertUpload();
        result = result * PRIME + ($wxV3CertUpload == null ? 43 : $wxV3CertUpload.hashCode());
        final Object $appid = this.getAppid();
        result = result * PRIME + ($appid == null ? 43 : $appid.hashCode());
        final Object $mchId = this.getMchId();
        result = result * PRIME + ($mchId == null ? 43 : $mchId.hashCode());
        final Object $accountName = this.getAccountName();
        result = result * PRIME + ($accountName == null ? 43 : $accountName.hashCode());
        final Object $bankCardNo = this.getBankCardNo();
        result = result * PRIME + ($bankCardNo == null ? 43 : $bankCardNo.hashCode());
        final Object $payCert = this.getPayCert();
        result = result * PRIME + ($payCert == null ? 43 : $payCert.hashCode());
        final Object $mchKey = this.getMchKey();
        result = result * PRIME + ($mchKey == null ? 43 : $mchKey.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "TkPayMch(id=" + this.getId() + ", shId=" + this.getShId() + ", appid=" + this.getAppid() + ", mchId=" + this.getMchId() + ", accountName=" + this.getAccountName() + ", bankCardNo=" + this.getBankCardNo() + ", payCert=" + this.getPayCert() + ", mchKey=" + this.getMchKey() + ", deleted=" + this.getDeleted() + ", type=" + this.getType() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", certUpload=" + this.getCertUpload() + ", wxV3CertUpload=" + this.getWxV3CertUpload() + ")";
    }
}
