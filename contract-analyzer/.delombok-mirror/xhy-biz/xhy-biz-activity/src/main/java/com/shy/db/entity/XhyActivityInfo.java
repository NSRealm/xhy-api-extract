package com.shy.db.entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;

@Table(name = "`xhy_activity_info`")
public class XhyActivityInfo implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(name = "`sh_id`")
    private Integer shId;
    @Column(name = "`activity_id`")
    private Integer activityId;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    /**
     * 免责声明
     */
    @Column(name = "`disclaimer`")
    private String disclaimer;
    /**
     * 报名通告
     */
    @Column(name = "`registration_notice`")
    private String registrationNotice;
    /**
     * 取消报名须知
     */
    @Column(name = "`cancel_notice`")
    private String cancelNotice;
    private static final long serialVersionUID = 1L;

    public XhyActivityInfo() {
    }

    public Integer getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Integer getActivityId() {
        return this.activityId;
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

    /**
     * 免责声明
     */
    public String getDisclaimer() {
        return this.disclaimer;
    }

    /**
     * 报名通告
     */
    public String getRegistrationNotice() {
        return this.registrationNotice;
    }

    /**
     * 取消报名须知
     */
    public String getCancelNotice() {
        return this.cancelNotice;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setActivityId(final Integer activityId) {
        this.activityId = activityId;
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

    /**
     * 免责声明
     */
    public void setDisclaimer(final String disclaimer) {
        this.disclaimer = disclaimer;
    }

    /**
     * 报名通告
     */
    public void setRegistrationNotice(final String registrationNotice) {
        this.registrationNotice = registrationNotice;
    }

    /**
     * 取消报名须知
     */
    public void setCancelNotice(final String cancelNotice) {
        this.cancelNotice = cancelNotice;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyActivityInfo)) return false;
        final XhyActivityInfo other = (XhyActivityInfo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$activityId = this.getActivityId();
        final Object other$activityId = other.getActivityId();
        if (this$activityId == null ? other$activityId != null : !this$activityId.equals(other$activityId)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$disclaimer = this.getDisclaimer();
        final Object other$disclaimer = other.getDisclaimer();
        if (this$disclaimer == null ? other$disclaimer != null : !this$disclaimer.equals(other$disclaimer)) return false;
        final Object this$registrationNotice = this.getRegistrationNotice();
        final Object other$registrationNotice = other.getRegistrationNotice();
        if (this$registrationNotice == null ? other$registrationNotice != null : !this$registrationNotice.equals(other$registrationNotice)) return false;
        final Object this$cancelNotice = this.getCancelNotice();
        final Object other$cancelNotice = other.getCancelNotice();
        if (this$cancelNotice == null ? other$cancelNotice != null : !this$cancelNotice.equals(other$cancelNotice)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyActivityInfo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $activityId = this.getActivityId();
        result = result * PRIME + ($activityId == null ? 43 : $activityId.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $disclaimer = this.getDisclaimer();
        result = result * PRIME + ($disclaimer == null ? 43 : $disclaimer.hashCode());
        final Object $registrationNotice = this.getRegistrationNotice();
        result = result * PRIME + ($registrationNotice == null ? 43 : $registrationNotice.hashCode());
        final Object $cancelNotice = this.getCancelNotice();
        result = result * PRIME + ($cancelNotice == null ? 43 : $cancelNotice.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyActivityInfo(id=" + this.getId() + ", shId=" + this.getShId() + ", activityId=" + this.getActivityId() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", disclaimer=" + this.getDisclaimer() + ", registrationNotice=" + this.getRegistrationNotice() + ", cancelNotice=" + this.getCancelNotice() + ")";
    }
}
