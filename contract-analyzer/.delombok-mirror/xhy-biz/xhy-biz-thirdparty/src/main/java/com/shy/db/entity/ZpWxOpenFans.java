package com.shy.db.entity;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`zp_wx_open_fans`")
public class ZpWxOpenFans implements Serializable {
    private static final long serialVersionUID = 1L;
    @Id
    @Column(name = "`open_id`")
    private String openId;
    @Column(name = "sh_id")
    private Integer shId;
    @Column(name = "app_id")
    private String appId;
    @Column(name = "`nickname`")
    private String nickname;
    @Column(name = "`avatar`")
    private String avatar;
    @Column(name = "`union_id`")
    private String unionId;
    /**
     * 是否关注
     */
    @Column(name = "`subscribe`")
    private Boolean subscribe;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;

    public ZpWxOpenFans() {
    }

    public String getOpenId() {
        return this.openId;
    }

    public Integer getShId() {
        return this.shId;
    }

    public String getAppId() {
        return this.appId;
    }

    public String getNickname() {
        return this.nickname;
    }

    public String getAvatar() {
        return this.avatar;
    }

    public String getUnionId() {
        return this.unionId;
    }

    /**
     * 是否关注
     */
    public Boolean getSubscribe() {
        return this.subscribe;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public void setOpenId(final String openId) {
        this.openId = openId;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setAppId(final String appId) {
        this.appId = appId;
    }

    public void setNickname(final String nickname) {
        this.nickname = nickname;
    }

    public void setAvatar(final String avatar) {
        this.avatar = avatar;
    }

    public void setUnionId(final String unionId) {
        this.unionId = unionId;
    }

    /**
     * 是否关注
     */
    public void setSubscribe(final Boolean subscribe) {
        this.subscribe = subscribe;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ZpWxOpenFans)) return false;
        final ZpWxOpenFans other = (ZpWxOpenFans) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$subscribe = this.getSubscribe();
        final Object other$subscribe = other.getSubscribe();
        if (this$subscribe == null ? other$subscribe != null : !this$subscribe.equals(other$subscribe)) return false;
        final Object this$openId = this.getOpenId();
        final Object other$openId = other.getOpenId();
        if (this$openId == null ? other$openId != null : !this$openId.equals(other$openId)) return false;
        final Object this$appId = this.getAppId();
        final Object other$appId = other.getAppId();
        if (this$appId == null ? other$appId != null : !this$appId.equals(other$appId)) return false;
        final Object this$nickname = this.getNickname();
        final Object other$nickname = other.getNickname();
        if (this$nickname == null ? other$nickname != null : !this$nickname.equals(other$nickname)) return false;
        final Object this$avatar = this.getAvatar();
        final Object other$avatar = other.getAvatar();
        if (this$avatar == null ? other$avatar != null : !this$avatar.equals(other$avatar)) return false;
        final Object this$unionId = this.getUnionId();
        final Object other$unionId = other.getUnionId();
        if (this$unionId == null ? other$unionId != null : !this$unionId.equals(other$unionId)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ZpWxOpenFans;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $subscribe = this.getSubscribe();
        result = result * PRIME + ($subscribe == null ? 43 : $subscribe.hashCode());
        final Object $openId = this.getOpenId();
        result = result * PRIME + ($openId == null ? 43 : $openId.hashCode());
        final Object $appId = this.getAppId();
        result = result * PRIME + ($appId == null ? 43 : $appId.hashCode());
        final Object $nickname = this.getNickname();
        result = result * PRIME + ($nickname == null ? 43 : $nickname.hashCode());
        final Object $avatar = this.getAvatar();
        result = result * PRIME + ($avatar == null ? 43 : $avatar.hashCode());
        final Object $unionId = this.getUnionId();
        result = result * PRIME + ($unionId == null ? 43 : $unionId.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ZpWxOpenFans(openId=" + this.getOpenId() + ", shId=" + this.getShId() + ", appId=" + this.getAppId() + ", nickname=" + this.getNickname() + ", avatar=" + this.getAvatar() + ", unionId=" + this.getUnionId() + ", subscribe=" + this.getSubscribe() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ")";
    }
}
