package com.shy.db.vo;

import java.util.Date;

public class ZpMyActivityList {

    private Integer category;

    private String title;

    private String thumbImg;

    private Short activityCancel;

    private Integer needSign;

    private Integer activityType;

    private Date activityStartTime;

    private Date activityEndTime;

    private String activityAddress;

    private String participants;

    private String note;

    private Integer activityId;

    private Date registrationTime;

    private Short registrationStatus;

    private Integer registrationTrue;

    private Date checkTime;

    private Short checkStatus;

    private Integer checkTrue;

    private Date nowTime;

    private Date registrationBeginsTime;

    private Date registrationEndTime;

    private Date publishTime;

    public Integer getNeedSign() {
        return needSign;
    }

    public void setNeedSign(Integer needSign) {
        this.needSign = needSign;
    }

    public Date getRegistrationBeginsTime() {
        return registrationBeginsTime;
    }

    public void setRegistrationBeginsTime(Date registrationBeginsTime) {
        this.registrationBeginsTime = registrationBeginsTime;
    }

    public Date getRegistrationEndTime() {
        return registrationEndTime;
    }

    public void setRegistrationEndTime(Date registrationEndTime) {
        this.registrationEndTime = registrationEndTime;
    }

    public Date getPublishTime() {
        return publishTime;
    }

    public void setPublishTime(Date publishTime) {
        this.publishTime = publishTime;
    }

    public Date getNowTime() {
        return new Date();
    }

    public void setNowTime(Date nowTime) {
        this.nowTime = nowTime;
    }


    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public Short getActivityCancel() {
        return activityCancel;
    }

    public void setActivityCancel(Short activityCancel) {
        this.activityCancel = activityCancel;
    }

    public Integer getCategory() {
        return category;
    }

    public void setCategory(Integer category) {
        this.category = category;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getThumbImg() {
        return thumbImg;
    }

    public void setThumbImg(String thumbImg) {
        this.thumbImg = thumbImg;
    }

    public Date getActivityStartTime() {
        return activityStartTime;
    }

    public void setActivityStartTime(Date activityStartTime) {
        this.activityStartTime = activityStartTime;
    }

    public Date getActivityEndTime() {
        return activityEndTime;
    }

    public void setActivityEndTime(Date activityEndTime) {
        this.activityEndTime = activityEndTime;
    }

    public String getActivityAddress() {
        return activityAddress;
    }

    public void setActivityAddress(String activityAddress) {
        this.activityAddress = activityAddress;
    }

    public String getParticipants() {
        return participants;
    }

    public void setParticipants(String participants) {
        this.participants = participants;
    }

    public Integer getActivityId() {
        return activityId;
    }

    public void setActivityId(Integer activityId) {
        this.activityId = activityId;
    }

    public Date getRegistrationTime() {
        return registrationTime;
    }

    public void setRegistrationTime(Date registrationTime) {
        this.registrationTime = registrationTime;
    }

    public Short getRegistrationStatus() {
        return registrationStatus;
    }

    public void setRegistrationStatus(Short registrationStatus) {
        this.registrationStatus = registrationStatus;
    }

    public Integer getRegistrationTrue() {
        return registrationTrue;
    }

    public void setRegistrationTrue(Integer registrationTrue) {
        this.registrationTrue = registrationTrue;
    }

    public Date getCheckTime() {
        return checkTime;
    }

    public void setCheckTime(Date checkTime) {
        this.checkTime = checkTime;
    }

    public Short getCheckStatus() {
        return checkStatus;
    }

    public void setCheckStatus(Short checkStatus) {
        this.checkStatus = checkStatus;
    }

    public Integer getCheckTrue() {
        return checkTrue;
    }

    public void setCheckTrue(Integer checkTrue) {
        this.checkTrue = checkTrue;
    }

    public Integer getActivityType() {
        return activityType;
    }

    public void setActivityType(Integer activityType) {
        this.activityType = activityType;
    }

    @Override
    public String toString() {
        return "ZpMyActivityList [category=" + category + ", title=" + title + ", thumbImg=" + thumbImg
                + ", activityCancel=" + activityCancel + ", activityStartTime=" + activityStartTime
                + ", activityEndTime=" + activityEndTime + ", activityAddress=" + activityAddress + ", participants="
                + participants + ", note=" + note + ", activityId=" + activityId + ", registrationTime="
                + registrationTime + ", registrationStatus=" + registrationStatus + ", registrationTrue="
                + registrationTrue + ", checkTime=" + checkTime + ", checkStatus=" + checkStatus + ", checkTrue="
                + checkTrue + ", nowTime=" + nowTime + ", registrationBeginsTime=" + registrationBeginsTime
                + ", registrationEndTime=" + registrationEndTime + ", publishTime=" + publishTime + "]";
    }


}