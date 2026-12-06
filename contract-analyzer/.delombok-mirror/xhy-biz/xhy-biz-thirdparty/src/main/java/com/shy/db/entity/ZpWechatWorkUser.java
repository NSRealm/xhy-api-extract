package com.shy.db.entity;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`zp_wechat_work_user`")
public class ZpWechatWorkUser implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 外部客户微信ID
     */
    @Column(name = "`external_wx_user_id`")
    private String externalWxUserId;
    @Column(name = "`external_open_id`")
    private String externalOpenId;
    /**
     * 外部客户姓名
     */
    @Column(name = "`external_name`")
    private String externalName;
    /**
     * 外部客户类型 1是微信用户，2是企业微信用户
     */
    @Column(name = "`external_type`")
    private Short externalType;
    /**
     * 外部客户头像
     */
    @Column(name = "`external_avatar`")
    private String externalAvatar;
    /**
     * 外部客户性别
     */
    @Column(name = "`external_gender`")
    private Short externalGender;
    /**
     * 外部客户来源 具体参考文档https://developer.work.weixin.qq.com/document/path/92265
     */
    @Column(name = "`external_add_way`")
    private Short externalAddWay;
    /**
     * 备注
     */
    @Column(name = "`external_remark`")
    private String externalRemark;
    /**
     * 手机号
     */
    @Column(name = "`external_mobiles`")
    private String externalMobiles;
    /**
     * 企业成员userid
     */
    @Column(name = "`wx_user_id`")
    private String wxUserId;
    /**
     * 当前记录的创建时间
     */
    @Column(name = "`create_time`")
    private Date createTime;
    /**
     * 企业微信添加时间
     */
    @Column(name = "`add_time`")
    private Date addTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    private static final long serialVersionUID = 1L;

    public ZpWechatWorkUser() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 外部客户微信ID
     */
    public String getExternalWxUserId() {
        return this.externalWxUserId;
    }

    public String getExternalOpenId() {
        return this.externalOpenId;
    }

    /**
     * 外部客户姓名
     */
    public String getExternalName() {
        return this.externalName;
    }

    /**
     * 外部客户类型 1是微信用户，2是企业微信用户
     */
    public Short getExternalType() {
        return this.externalType;
    }

    /**
     * 外部客户头像
     */
    public String getExternalAvatar() {
        return this.externalAvatar;
    }

    /**
     * 外部客户性别
     */
    public Short getExternalGender() {
        return this.externalGender;
    }

    /**
     * 外部客户来源 具体参考文档https://developer.work.weixin.qq.com/document/path/92265
     */
    public Short getExternalAddWay() {
        return this.externalAddWay;
    }

    /**
     * 备注
     */
    public String getExternalRemark() {
        return this.externalRemark;
    }

    /**
     * 手机号
     */
    public String getExternalMobiles() {
        return this.externalMobiles;
    }

    /**
     * 企业成员userid
     */
    public String getWxUserId() {
        return this.wxUserId;
    }

    /**
     * 当前记录的创建时间
     */
    public Date getCreateTime() {
        return this.createTime;
    }

    /**
     * 企业微信添加时间
     */
    public Date getAddTime() {
        return this.addTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public Boolean getDeleted() {
        return this.deleted;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 外部客户微信ID
     */
    public void setExternalWxUserId(final String externalWxUserId) {
        this.externalWxUserId = externalWxUserId;
    }

    public void setExternalOpenId(final String externalOpenId) {
        this.externalOpenId = externalOpenId;
    }

    /**
     * 外部客户姓名
     */
    public void setExternalName(final String externalName) {
        this.externalName = externalName;
    }

    /**
     * 外部客户类型 1是微信用户，2是企业微信用户
     */
    public void setExternalType(final Short externalType) {
        this.externalType = externalType;
    }

    /**
     * 外部客户头像
     */
    public void setExternalAvatar(final String externalAvatar) {
        this.externalAvatar = externalAvatar;
    }

    /**
     * 外部客户性别
     */
    public void setExternalGender(final Short externalGender) {
        this.externalGender = externalGender;
    }

    /**
     * 外部客户来源 具体参考文档https://developer.work.weixin.qq.com/document/path/92265
     */
    public void setExternalAddWay(final Short externalAddWay) {
        this.externalAddWay = externalAddWay;
    }

    /**
     * 备注
     */
    public void setExternalRemark(final String externalRemark) {
        this.externalRemark = externalRemark;
    }

    /**
     * 手机号
     */
    public void setExternalMobiles(final String externalMobiles) {
        this.externalMobiles = externalMobiles;
    }

    /**
     * 企业成员userid
     */
    public void setWxUserId(final String wxUserId) {
        this.wxUserId = wxUserId;
    }

    /**
     * 当前记录的创建时间
     */
    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    /**
     * 企业微信添加时间
     */
    public void setAddTime(final Date addTime) {
        this.addTime = addTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ZpWechatWorkUser)) return false;
        final ZpWechatWorkUser other = (ZpWechatWorkUser) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$externalType = this.getExternalType();
        final Object other$externalType = other.getExternalType();
        if (this$externalType == null ? other$externalType != null : !this$externalType.equals(other$externalType)) return false;
        final Object this$externalGender = this.getExternalGender();
        final Object other$externalGender = other.getExternalGender();
        if (this$externalGender == null ? other$externalGender != null : !this$externalGender.equals(other$externalGender)) return false;
        final Object this$externalAddWay = this.getExternalAddWay();
        final Object other$externalAddWay = other.getExternalAddWay();
        if (this$externalAddWay == null ? other$externalAddWay != null : !this$externalAddWay.equals(other$externalAddWay)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$externalWxUserId = this.getExternalWxUserId();
        final Object other$externalWxUserId = other.getExternalWxUserId();
        if (this$externalWxUserId == null ? other$externalWxUserId != null : !this$externalWxUserId.equals(other$externalWxUserId)) return false;
        final Object this$externalOpenId = this.getExternalOpenId();
        final Object other$externalOpenId = other.getExternalOpenId();
        if (this$externalOpenId == null ? other$externalOpenId != null : !this$externalOpenId.equals(other$externalOpenId)) return false;
        final Object this$externalName = this.getExternalName();
        final Object other$externalName = other.getExternalName();
        if (this$externalName == null ? other$externalName != null : !this$externalName.equals(other$externalName)) return false;
        final Object this$externalAvatar = this.getExternalAvatar();
        final Object other$externalAvatar = other.getExternalAvatar();
        if (this$externalAvatar == null ? other$externalAvatar != null : !this$externalAvatar.equals(other$externalAvatar)) return false;
        final Object this$externalRemark = this.getExternalRemark();
        final Object other$externalRemark = other.getExternalRemark();
        if (this$externalRemark == null ? other$externalRemark != null : !this$externalRemark.equals(other$externalRemark)) return false;
        final Object this$externalMobiles = this.getExternalMobiles();
        final Object other$externalMobiles = other.getExternalMobiles();
        if (this$externalMobiles == null ? other$externalMobiles != null : !this$externalMobiles.equals(other$externalMobiles)) return false;
        final Object this$wxUserId = this.getWxUserId();
        final Object other$wxUserId = other.getWxUserId();
        if (this$wxUserId == null ? other$wxUserId != null : !this$wxUserId.equals(other$wxUserId)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$addTime = this.getAddTime();
        final Object other$addTime = other.getAddTime();
        if (this$addTime == null ? other$addTime != null : !this$addTime.equals(other$addTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ZpWechatWorkUser;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $externalType = this.getExternalType();
        result = result * PRIME + ($externalType == null ? 43 : $externalType.hashCode());
        final Object $externalGender = this.getExternalGender();
        result = result * PRIME + ($externalGender == null ? 43 : $externalGender.hashCode());
        final Object $externalAddWay = this.getExternalAddWay();
        result = result * PRIME + ($externalAddWay == null ? 43 : $externalAddWay.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $externalWxUserId = this.getExternalWxUserId();
        result = result * PRIME + ($externalWxUserId == null ? 43 : $externalWxUserId.hashCode());
        final Object $externalOpenId = this.getExternalOpenId();
        result = result * PRIME + ($externalOpenId == null ? 43 : $externalOpenId.hashCode());
        final Object $externalName = this.getExternalName();
        result = result * PRIME + ($externalName == null ? 43 : $externalName.hashCode());
        final Object $externalAvatar = this.getExternalAvatar();
        result = result * PRIME + ($externalAvatar == null ? 43 : $externalAvatar.hashCode());
        final Object $externalRemark = this.getExternalRemark();
        result = result * PRIME + ($externalRemark == null ? 43 : $externalRemark.hashCode());
        final Object $externalMobiles = this.getExternalMobiles();
        result = result * PRIME + ($externalMobiles == null ? 43 : $externalMobiles.hashCode());
        final Object $wxUserId = this.getWxUserId();
        result = result * PRIME + ($wxUserId == null ? 43 : $wxUserId.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $addTime = this.getAddTime();
        result = result * PRIME + ($addTime == null ? 43 : $addTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ZpWechatWorkUser(id=" + this.getId() + ", shId=" + this.getShId() + ", externalWxUserId=" + this.getExternalWxUserId() + ", externalOpenId=" + this.getExternalOpenId() + ", externalName=" + this.getExternalName() + ", externalType=" + this.getExternalType() + ", externalAvatar=" + this.getExternalAvatar() + ", externalGender=" + this.getExternalGender() + ", externalAddWay=" + this.getExternalAddWay() + ", externalRemark=" + this.getExternalRemark() + ", externalMobiles=" + this.getExternalMobiles() + ", wxUserId=" + this.getWxUserId() + ", createTime=" + this.getCreateTime() + ", addTime=" + this.getAddTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
