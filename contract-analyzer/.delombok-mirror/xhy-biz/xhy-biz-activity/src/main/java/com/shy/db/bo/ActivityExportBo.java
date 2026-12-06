package com.shy.db.bo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.fastjson.JSONArray;
import com.shy.common.annotation.SecCheck;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

/**
 * 活动导出bo
 */
public class ActivityExportBo implements Serializable {
    /**
     * xhy_activity表中已有数据
     */
    @ExcelProperty("活动主题")
    private String title;
    @ExcelProperty("活动配图")
    private String thumbImg;
    @ExcelProperty("活动简介")
    private String foreword;
    @ExcelProperty("活动开始时间")
    private Date activityStartTime;
    @ExcelProperty("活动结束时间")
    private Date activityEndTime;
    @ExcelProperty("活动地址")
    private String activityAddress;
    @ExcelProperty("报名须知")
    private String note;
    @ExcelProperty("参与对象")
    private String participants;
    @ExcelProperty("活动发布时间")
    private Date publishTime;
    @ExcelProperty("活动标签")
    private String tag;
    /**
     * 需要处理
     */
    @ExcelProperty("分会名称")
    private String branchName;
    @ExcelProperty("活动类型")
    private String activityType;
    @ExcelProperty("是否签到")
    private String handSigned;

    public ActivityExportBo() {
    }

    /**
     * xhy_activity表中已有数据
     */
    public String getTitle() {
        return this.title;
    }

    public String getThumbImg() {
        return this.thumbImg;
    }

    public String getForeword() {
        return this.foreword;
    }

    public Date getActivityStartTime() {
        return this.activityStartTime;
    }

    public Date getActivityEndTime() {
        return this.activityEndTime;
    }

    public String getActivityAddress() {
        return this.activityAddress;
    }

    public String getNote() {
        return this.note;
    }

    public String getParticipants() {
        return this.participants;
    }

    public Date getPublishTime() {
        return this.publishTime;
    }

    public String getTag() {
        return this.tag;
    }

    /**
     * 需要处理
     */
    public String getBranchName() {
        return this.branchName;
    }

    public String getActivityType() {
        return this.activityType;
    }

    public String getHandSigned() {
        return this.handSigned;
    }

    /**
     * xhy_activity表中已有数据
     */
    public void setTitle(final String title) {
        this.title = title;
    }

    public void setThumbImg(final String thumbImg) {
        this.thumbImg = thumbImg;
    }

    public void setForeword(final String foreword) {
        this.foreword = foreword;
    }

    public void setActivityStartTime(final Date activityStartTime) {
        this.activityStartTime = activityStartTime;
    }

    public void setActivityEndTime(final Date activityEndTime) {
        this.activityEndTime = activityEndTime;
    }

    public void setActivityAddress(final String activityAddress) {
        this.activityAddress = activityAddress;
    }

    public void setNote(final String note) {
        this.note = note;
    }

    public void setParticipants(final String participants) {
        this.participants = participants;
    }

    public void setPublishTime(final Date publishTime) {
        this.publishTime = publishTime;
    }

    public void setTag(final String tag) {
        this.tag = tag;
    }

    /**
     * 需要处理
     */
    public void setBranchName(final String branchName) {
        this.branchName = branchName;
    }

    public void setActivityType(final String activityType) {
        this.activityType = activityType;
    }

    public void setHandSigned(final String handSigned) {
        this.handSigned = handSigned;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ActivityExportBo)) return false;
        final ActivityExportBo other = (ActivityExportBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$thumbImg = this.getThumbImg();
        final Object other$thumbImg = other.getThumbImg();
        if (this$thumbImg == null ? other$thumbImg != null : !this$thumbImg.equals(other$thumbImg)) return false;
        final Object this$foreword = this.getForeword();
        final Object other$foreword = other.getForeword();
        if (this$foreword == null ? other$foreword != null : !this$foreword.equals(other$foreword)) return false;
        final Object this$activityStartTime = this.getActivityStartTime();
        final Object other$activityStartTime = other.getActivityStartTime();
        if (this$activityStartTime == null ? other$activityStartTime != null : !this$activityStartTime.equals(other$activityStartTime)) return false;
        final Object this$activityEndTime = this.getActivityEndTime();
        final Object other$activityEndTime = other.getActivityEndTime();
        if (this$activityEndTime == null ? other$activityEndTime != null : !this$activityEndTime.equals(other$activityEndTime)) return false;
        final Object this$activityAddress = this.getActivityAddress();
        final Object other$activityAddress = other.getActivityAddress();
        if (this$activityAddress == null ? other$activityAddress != null : !this$activityAddress.equals(other$activityAddress)) return false;
        final Object this$note = this.getNote();
        final Object other$note = other.getNote();
        if (this$note == null ? other$note != null : !this$note.equals(other$note)) return false;
        final Object this$participants = this.getParticipants();
        final Object other$participants = other.getParticipants();
        if (this$participants == null ? other$participants != null : !this$participants.equals(other$participants)) return false;
        final Object this$publishTime = this.getPublishTime();
        final Object other$publishTime = other.getPublishTime();
        if (this$publishTime == null ? other$publishTime != null : !this$publishTime.equals(other$publishTime)) return false;
        final Object this$tag = this.getTag();
        final Object other$tag = other.getTag();
        if (this$tag == null ? other$tag != null : !this$tag.equals(other$tag)) return false;
        final Object this$branchName = this.getBranchName();
        final Object other$branchName = other.getBranchName();
        if (this$branchName == null ? other$branchName != null : !this$branchName.equals(other$branchName)) return false;
        final Object this$activityType = this.getActivityType();
        final Object other$activityType = other.getActivityType();
        if (this$activityType == null ? other$activityType != null : !this$activityType.equals(other$activityType)) return false;
        final Object this$handSigned = this.getHandSigned();
        final Object other$handSigned = other.getHandSigned();
        if (this$handSigned == null ? other$handSigned != null : !this$handSigned.equals(other$handSigned)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ActivityExportBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $thumbImg = this.getThumbImg();
        result = result * PRIME + ($thumbImg == null ? 43 : $thumbImg.hashCode());
        final Object $foreword = this.getForeword();
        result = result * PRIME + ($foreword == null ? 43 : $foreword.hashCode());
        final Object $activityStartTime = this.getActivityStartTime();
        result = result * PRIME + ($activityStartTime == null ? 43 : $activityStartTime.hashCode());
        final Object $activityEndTime = this.getActivityEndTime();
        result = result * PRIME + ($activityEndTime == null ? 43 : $activityEndTime.hashCode());
        final Object $activityAddress = this.getActivityAddress();
        result = result * PRIME + ($activityAddress == null ? 43 : $activityAddress.hashCode());
        final Object $note = this.getNote();
        result = result * PRIME + ($note == null ? 43 : $note.hashCode());
        final Object $participants = this.getParticipants();
        result = result * PRIME + ($participants == null ? 43 : $participants.hashCode());
        final Object $publishTime = this.getPublishTime();
        result = result * PRIME + ($publishTime == null ? 43 : $publishTime.hashCode());
        final Object $tag = this.getTag();
        result = result * PRIME + ($tag == null ? 43 : $tag.hashCode());
        final Object $branchName = this.getBranchName();
        result = result * PRIME + ($branchName == null ? 43 : $branchName.hashCode());
        final Object $activityType = this.getActivityType();
        result = result * PRIME + ($activityType == null ? 43 : $activityType.hashCode());
        final Object $handSigned = this.getHandSigned();
        result = result * PRIME + ($handSigned == null ? 43 : $handSigned.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ActivityExportBo(title=" + this.getTitle() + ", thumbImg=" + this.getThumbImg() + ", foreword=" + this.getForeword() + ", activityStartTime=" + this.getActivityStartTime() + ", activityEndTime=" + this.getActivityEndTime() + ", activityAddress=" + this.getActivityAddress() + ", note=" + this.getNote() + ", participants=" + this.getParticipants() + ", publishTime=" + this.getPublishTime() + ", tag=" + this.getTag() + ", branchName=" + this.getBranchName() + ", activityType=" + this.getActivityType() + ", handSigned=" + this.getHandSigned() + ")";
    }
}
