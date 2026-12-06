package com.shy.db.entity;

import org.springframework.beans.factory.annotation.Autowired;
import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;

@Table(name = "`xhy_cert_apply`")
public class XhyCertApply implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    @Column(name = "`user_id`")
    private Long userId;
    /**
     * 证书id
     */
    @Column(name = "`mc_id`")
    private Long mcId;
    @Column(name = "`pay_id`")
    private Integer payId;
    /**
     * 邮寄信息
     */
    @Column(name = "`address_id`")
    private Integer addressId;
    /**
     * 快递单号
     */
    @Column(name = "`express_no`")
    private String expressNo;
    /**
     * 申领记录是否生效，支付成功改状态
     */
    @Column(name = "`effective`")
    private Boolean effective;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    private static final long serialVersionUID = 1L;
    @Transient
    private String certImg;
    @Transient
    private String username;
    @Transient
    private String mobile;
    @Transient
    private String address;
    @Transient
    private String certName;

    public XhyCertApply() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getUserId() {
        return this.userId;
    }

    /**
     * 证书id
     */
    public Long getMcId() {
        return this.mcId;
    }

    public Integer getPayId() {
        return this.payId;
    }

    /**
     * 邮寄信息
     */
    public Integer getAddressId() {
        return this.addressId;
    }

    /**
     * 快递单号
     */
    public String getExpressNo() {
        return this.expressNo;
    }

    /**
     * 申领记录是否生效，支付成功改状态
     */
    public Boolean getEffective() {
        return this.effective;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public Boolean getDeleted() {
        return this.deleted;
    }

    public String getCertImg() {
        return this.certImg;
    }

    public String getUsername() {
        return this.username;
    }

    public String getMobile() {
        return this.mobile;
    }

    public String getAddress() {
        return this.address;
    }

    public String getCertName() {
        return this.certName;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    /**
     * 证书id
     */
    public void setMcId(final Long mcId) {
        this.mcId = mcId;
    }

    public void setPayId(final Integer payId) {
        this.payId = payId;
    }

    /**
     * 邮寄信息
     */
    public void setAddressId(final Integer addressId) {
        this.addressId = addressId;
    }

    /**
     * 快递单号
     */
    public void setExpressNo(final String expressNo) {
        this.expressNo = expressNo;
    }

    /**
     * 申领记录是否生效，支付成功改状态
     */
    public void setEffective(final Boolean effective) {
        this.effective = effective;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    public void setCertImg(final String certImg) {
        this.certImg = certImg;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setAddress(final String address) {
        this.address = address;
    }

    public void setCertName(final String certName) {
        this.certName = certName;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyCertApply)) return false;
        final XhyCertApply other = (XhyCertApply) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$mcId = this.getMcId();
        final Object other$mcId = other.getMcId();
        if (this$mcId == null ? other$mcId != null : !this$mcId.equals(other$mcId)) return false;
        final Object this$payId = this.getPayId();
        final Object other$payId = other.getPayId();
        if (this$payId == null ? other$payId != null : !this$payId.equals(other$payId)) return false;
        final Object this$addressId = this.getAddressId();
        final Object other$addressId = other.getAddressId();
        if (this$addressId == null ? other$addressId != null : !this$addressId.equals(other$addressId)) return false;
        final Object this$effective = this.getEffective();
        final Object other$effective = other.getEffective();
        if (this$effective == null ? other$effective != null : !this$effective.equals(other$effective)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$expressNo = this.getExpressNo();
        final Object other$expressNo = other.getExpressNo();
        if (this$expressNo == null ? other$expressNo != null : !this$expressNo.equals(other$expressNo)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$certImg = this.getCertImg();
        final Object other$certImg = other.getCertImg();
        if (this$certImg == null ? other$certImg != null : !this$certImg.equals(other$certImg)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$address = this.getAddress();
        final Object other$address = other.getAddress();
        if (this$address == null ? other$address != null : !this$address.equals(other$address)) return false;
        final Object this$certName = this.getCertName();
        final Object other$certName = other.getCertName();
        if (this$certName == null ? other$certName != null : !this$certName.equals(other$certName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyCertApply;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $mcId = this.getMcId();
        result = result * PRIME + ($mcId == null ? 43 : $mcId.hashCode());
        final Object $payId = this.getPayId();
        result = result * PRIME + ($payId == null ? 43 : $payId.hashCode());
        final Object $addressId = this.getAddressId();
        result = result * PRIME + ($addressId == null ? 43 : $addressId.hashCode());
        final Object $effective = this.getEffective();
        result = result * PRIME + ($effective == null ? 43 : $effective.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $expressNo = this.getExpressNo();
        result = result * PRIME + ($expressNo == null ? 43 : $expressNo.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $certImg = this.getCertImg();
        result = result * PRIME + ($certImg == null ? 43 : $certImg.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $address = this.getAddress();
        result = result * PRIME + ($address == null ? 43 : $address.hashCode());
        final Object $certName = this.getCertName();
        result = result * PRIME + ($certName == null ? 43 : $certName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyCertApply(id=" + this.getId() + ", shId=" + this.getShId() + ", userId=" + this.getUserId() + ", mcId=" + this.getMcId() + ", payId=" + this.getPayId() + ", addressId=" + this.getAddressId() + ", expressNo=" + this.getExpressNo() + ", effective=" + this.getEffective() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", certImg=" + this.getCertImg() + ", username=" + this.getUsername() + ", mobile=" + this.getMobile() + ", address=" + this.getAddress() + ", certName=" + this.getCertName() + ")";
    }
}
