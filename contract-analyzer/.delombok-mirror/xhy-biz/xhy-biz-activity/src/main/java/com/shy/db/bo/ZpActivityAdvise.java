package com.shy.db.bo;

import java.io.Serializable;

public class ZpActivityAdvise implements Serializable {
    private Integer shId;
    private Integer activityId;
    private String userName;
    private String userImg;
    private String userJob;
    private String message;
    private String messageImg;
    private String companyName;
    private String companyJob;
    private Long currentTime;
    private Long id;

    public ZpActivityAdvise() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Integer getActivityId() {
        return this.activityId;
    }

    public String getUserName() {
        return this.userName;
    }

    public String getUserImg() {
        return this.userImg;
    }

    public String getUserJob() {
        return this.userJob;
    }

    public String getMessage() {
        return this.message;
    }

    public String getMessageImg() {
        return this.messageImg;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getCompanyJob() {
        return this.companyJob;
    }

    public Long getCurrentTime() {
        return this.currentTime;
    }

    public Long getId() {
        return this.id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setActivityId(final Integer activityId) {
        this.activityId = activityId;
    }

    public void setUserName(final String userName) {
        this.userName = userName;
    }

    public void setUserImg(final String userImg) {
        this.userImg = userImg;
    }

    public void setUserJob(final String userJob) {
        this.userJob = userJob;
    }

    public void setMessage(final String message) {
        this.message = message;
    }

    public void setMessageImg(final String messageImg) {
        this.messageImg = messageImg;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setCompanyJob(final String companyJob) {
        this.companyJob = companyJob;
    }

    public void setCurrentTime(final Long currentTime) {
        this.currentTime = currentTime;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ZpActivityAdvise)) return false;
        final ZpActivityAdvise other = (ZpActivityAdvise) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$activityId = this.getActivityId();
        final Object other$activityId = other.getActivityId();
        if (this$activityId == null ? other$activityId != null : !this$activityId.equals(other$activityId)) return false;
        final Object this$currentTime = this.getCurrentTime();
        final Object other$currentTime = other.getCurrentTime();
        if (this$currentTime == null ? other$currentTime != null : !this$currentTime.equals(other$currentTime)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$userName = this.getUserName();
        final Object other$userName = other.getUserName();
        if (this$userName == null ? other$userName != null : !this$userName.equals(other$userName)) return false;
        final Object this$userImg = this.getUserImg();
        final Object other$userImg = other.getUserImg();
        if (this$userImg == null ? other$userImg != null : !this$userImg.equals(other$userImg)) return false;
        final Object this$userJob = this.getUserJob();
        final Object other$userJob = other.getUserJob();
        if (this$userJob == null ? other$userJob != null : !this$userJob.equals(other$userJob)) return false;
        final Object this$message = this.getMessage();
        final Object other$message = other.getMessage();
        if (this$message == null ? other$message != null : !this$message.equals(other$message)) return false;
        final Object this$messageImg = this.getMessageImg();
        final Object other$messageImg = other.getMessageImg();
        if (this$messageImg == null ? other$messageImg != null : !this$messageImg.equals(other$messageImg)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$companyJob = this.getCompanyJob();
        final Object other$companyJob = other.getCompanyJob();
        if (this$companyJob == null ? other$companyJob != null : !this$companyJob.equals(other$companyJob)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ZpActivityAdvise;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $activityId = this.getActivityId();
        result = result * PRIME + ($activityId == null ? 43 : $activityId.hashCode());
        final Object $currentTime = this.getCurrentTime();
        result = result * PRIME + ($currentTime == null ? 43 : $currentTime.hashCode());
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $userName = this.getUserName();
        result = result * PRIME + ($userName == null ? 43 : $userName.hashCode());
        final Object $userImg = this.getUserImg();
        result = result * PRIME + ($userImg == null ? 43 : $userImg.hashCode());
        final Object $userJob = this.getUserJob();
        result = result * PRIME + ($userJob == null ? 43 : $userJob.hashCode());
        final Object $message = this.getMessage();
        result = result * PRIME + ($message == null ? 43 : $message.hashCode());
        final Object $messageImg = this.getMessageImg();
        result = result * PRIME + ($messageImg == null ? 43 : $messageImg.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $companyJob = this.getCompanyJob();
        result = result * PRIME + ($companyJob == null ? 43 : $companyJob.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ZpActivityAdvise(shId=" + this.getShId() + ", activityId=" + this.getActivityId() + ", userName=" + this.getUserName() + ", userImg=" + this.getUserImg() + ", userJob=" + this.getUserJob() + ", message=" + this.getMessage() + ", messageImg=" + this.getMessageImg() + ", companyName=" + this.getCompanyName() + ", companyJob=" + this.getCompanyJob() + ", currentTime=" + this.getCurrentTime() + ", id=" + this.getId() + ")";
    }
}
