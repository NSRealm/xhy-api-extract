package com.shy.db.entity;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`xhy_sign_up_code`")
public class XhySignUpCode implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    @Column(name = "`user_id`")
    private Long userId;
    /**
     * 报名信息表的id
     */
    @Column(name = "`su_id`")
    private Long suId;
    /**
     * 分销单位名称
     */
    @Column(name = "`dis_company_name`")
    private String disCompanyName;
    /**
     * 企业码初始可用数量
     */
    @Column(name = "`init_num`")
    private Integer initNum;
    /**
     * 当前可用数量
     */
    @Column(name = "`available_num`")
    private Integer availableNum;
    /**
     * 报名二维码
     */
    @Column(name = "`qr_url`")
    private String qrUrl;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    private static final long serialVersionUID = 1L;

    public XhySignUpCode() {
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
     * 报名信息表的id
     */
    public Long getSuId() {
        return this.suId;
    }

    /**
     * 分销单位名称
     */
    public String getDisCompanyName() {
        return this.disCompanyName;
    }

    /**
     * 企业码初始可用数量
     */
    public Integer getInitNum() {
        return this.initNum;
    }

    /**
     * 当前可用数量
     */
    public Integer getAvailableNum() {
        return this.availableNum;
    }

    /**
     * 报名二维码
     */
    public String getQrUrl() {
        return this.qrUrl;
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
     * 报名信息表的id
     */
    public void setSuId(final Long suId) {
        this.suId = suId;
    }

    /**
     * 分销单位名称
     */
    public void setDisCompanyName(final String disCompanyName) {
        this.disCompanyName = disCompanyName;
    }

    /**
     * 企业码初始可用数量
     */
    public void setInitNum(final Integer initNum) {
        this.initNum = initNum;
    }

    /**
     * 当前可用数量
     */
    public void setAvailableNum(final Integer availableNum) {
        this.availableNum = availableNum;
    }

    /**
     * 报名二维码
     */
    public void setQrUrl(final String qrUrl) {
        this.qrUrl = qrUrl;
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

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhySignUpCode)) return false;
        final XhySignUpCode other = (XhySignUpCode) o;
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
        final Object this$suId = this.getSuId();
        final Object other$suId = other.getSuId();
        if (this$suId == null ? other$suId != null : !this$suId.equals(other$suId)) return false;
        final Object this$initNum = this.getInitNum();
        final Object other$initNum = other.getInitNum();
        if (this$initNum == null ? other$initNum != null : !this$initNum.equals(other$initNum)) return false;
        final Object this$availableNum = this.getAvailableNum();
        final Object other$availableNum = other.getAvailableNum();
        if (this$availableNum == null ? other$availableNum != null : !this$availableNum.equals(other$availableNum)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$disCompanyName = this.getDisCompanyName();
        final Object other$disCompanyName = other.getDisCompanyName();
        if (this$disCompanyName == null ? other$disCompanyName != null : !this$disCompanyName.equals(other$disCompanyName)) return false;
        final Object this$qrUrl = this.getQrUrl();
        final Object other$qrUrl = other.getQrUrl();
        if (this$qrUrl == null ? other$qrUrl != null : !this$qrUrl.equals(other$qrUrl)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhySignUpCode;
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
        final Object $suId = this.getSuId();
        result = result * PRIME + ($suId == null ? 43 : $suId.hashCode());
        final Object $initNum = this.getInitNum();
        result = result * PRIME + ($initNum == null ? 43 : $initNum.hashCode());
        final Object $availableNum = this.getAvailableNum();
        result = result * PRIME + ($availableNum == null ? 43 : $availableNum.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $disCompanyName = this.getDisCompanyName();
        result = result * PRIME + ($disCompanyName == null ? 43 : $disCompanyName.hashCode());
        final Object $qrUrl = this.getQrUrl();
        result = result * PRIME + ($qrUrl == null ? 43 : $qrUrl.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhySignUpCode(id=" + this.getId() + ", shId=" + this.getShId() + ", userId=" + this.getUserId() + ", suId=" + this.getSuId() + ", disCompanyName=" + this.getDisCompanyName() + ", initNum=" + this.getInitNum() + ", availableNum=" + this.getAvailableNum() + ", qrUrl=" + this.getQrUrl() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
