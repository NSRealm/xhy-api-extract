package com.shy.db.entity;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`zp_wechat_work_mapping`")
public class ZpWechatWorkMapping implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    @Column(name = "`union_id`")
    private String unionId;
    @Column(name = "`open_id`")
    private String openId;
    @Column(name = "`member_id`")
    private Long memberId;
    @Column(name = "`user_id`")
    private Long userId;
    @Column(name = "`corp_id`")
    private String corpId;
    @Column(name = "`pending_id`")
    private String pendingId;
    @Column(name = "`pending_expire_time`")
    private Date pendingExpireTime;
    /**
     * 外部联系人ID
     */
    @Column(name = "`external_user_id`")
    private String externalUserId;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    private static final long serialVersionUID = 1L;

    public ZpWechatWorkMapping() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public String getUnionId() {
        return this.unionId;
    }

    public String getOpenId() {
        return this.openId;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public Long getUserId() {
        return this.userId;
    }

    public String getCorpId() {
        return this.corpId;
    }

    public String getPendingId() {
        return this.pendingId;
    }

    public Date getPendingExpireTime() {
        return this.pendingExpireTime;
    }

    /**
     * 外部联系人ID
     */
    public String getExternalUserId() {
        return this.externalUserId;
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

    public void setUnionId(final String unionId) {
        this.unionId = unionId;
    }

    public void setOpenId(final String openId) {
        this.openId = openId;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setCorpId(final String corpId) {
        this.corpId = corpId;
    }

    public void setPendingId(final String pendingId) {
        this.pendingId = pendingId;
    }

    public void setPendingExpireTime(final Date pendingExpireTime) {
        this.pendingExpireTime = pendingExpireTime;
    }

    /**
     * 外部联系人ID
     */
    public void setExternalUserId(final String externalUserId) {
        this.externalUserId = externalUserId;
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
        if (!(o instanceof ZpWechatWorkMapping)) return false;
        final ZpWechatWorkMapping other = (ZpWechatWorkMapping) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$unionId = this.getUnionId();
        final Object other$unionId = other.getUnionId();
        if (this$unionId == null ? other$unionId != null : !this$unionId.equals(other$unionId)) return false;
        final Object this$openId = this.getOpenId();
        final Object other$openId = other.getOpenId();
        if (this$openId == null ? other$openId != null : !this$openId.equals(other$openId)) return false;
        final Object this$corpId = this.getCorpId();
        final Object other$corpId = other.getCorpId();
        if (this$corpId == null ? other$corpId != null : !this$corpId.equals(other$corpId)) return false;
        final Object this$pendingId = this.getPendingId();
        final Object other$pendingId = other.getPendingId();
        if (this$pendingId == null ? other$pendingId != null : !this$pendingId.equals(other$pendingId)) return false;
        final Object this$pendingExpireTime = this.getPendingExpireTime();
        final Object other$pendingExpireTime = other.getPendingExpireTime();
        if (this$pendingExpireTime == null ? other$pendingExpireTime != null : !this$pendingExpireTime.equals(other$pendingExpireTime)) return false;
        final Object this$externalUserId = this.getExternalUserId();
        final Object other$externalUserId = other.getExternalUserId();
        if (this$externalUserId == null ? other$externalUserId != null : !this$externalUserId.equals(other$externalUserId)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ZpWechatWorkMapping;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $unionId = this.getUnionId();
        result = result * PRIME + ($unionId == null ? 43 : $unionId.hashCode());
        final Object $openId = this.getOpenId();
        result = result * PRIME + ($openId == null ? 43 : $openId.hashCode());
        final Object $corpId = this.getCorpId();
        result = result * PRIME + ($corpId == null ? 43 : $corpId.hashCode());
        final Object $pendingId = this.getPendingId();
        result = result * PRIME + ($pendingId == null ? 43 : $pendingId.hashCode());
        final Object $pendingExpireTime = this.getPendingExpireTime();
        result = result * PRIME + ($pendingExpireTime == null ? 43 : $pendingExpireTime.hashCode());
        final Object $externalUserId = this.getExternalUserId();
        result = result * PRIME + ($externalUserId == null ? 43 : $externalUserId.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ZpWechatWorkMapping(id=" + this.getId() + ", shId=" + this.getShId() + ", unionId=" + this.getUnionId() + ", openId=" + this.getOpenId() + ", memberId=" + this.getMemberId() + ", userId=" + this.getUserId() + ", corpId=" + this.getCorpId() + ", pendingId=" + this.getPendingId() + ", pendingExpireTime=" + this.getPendingExpireTime() + ", externalUserId=" + this.getExternalUserId() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
