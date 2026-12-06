package com.shy.db.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.shy.common.annotation.Desensitization;
import com.shy.common.enums.DesensitizationTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import javax.persistence.Column;
import java.io.Serializable;
import java.util.Date;

/**
 * 活动统计dto
 * @author ：ZhaoYuhao
 * @date   ：2025/4/1 15:40
 */
@Schema(description = "活动统计dto")
@ExcelIgnoreUnannotated
public class ActivityStatisticsDto implements Serializable {
    /**
     * ------------------------活动信息---------------------------------
     */
    /**
     * 活动主题
     */
    @ExcelProperty("活动主题")
    @Schema(description = "活动主题")
    private String title;
    /**
     * 活动配图
     */
    @Schema(description = "活动配图")
    private String thumbImg;
    /**
     * 活动简介
     */
    @ExcelProperty("活动简介")
    @Schema(description = "活动简介")
    private String foreword;
    /**
     * 活动开始时间
     */
    @ExcelProperty("活动开始时间")
    @Schema(description = "活动开始时间")
    private Date activityStartTime;
    /**
     * 活动结束时间
     */
    @ExcelProperty("活动结束时间")
    @Schema(description = "活动结束时间")
    private Date activityEndTime;
    /**
     * 活动地址
     */
    @ExcelProperty("活动地址")
    @Schema(description = "活动地址")
    private String activityAddress;
    /**
     * 活动类型 1-现场活动  2-考级活动 3-抽签活动 4-赛事活动 5-棋类赛事
     */
    @Schema(description = "活动类型 1-现场活动  2-考级活动 3-抽签活动 4-赛事活动 5-棋类赛事")
    private Integer activityType;
    /**
     * 活动类型Str 转excel使用
     */
    @ExcelProperty("活动类型")
    private String activityTypeStr;
    /**
     * 活动标签
     */
    @ExcelProperty("活动标签")
    @Schema(description = "活动标签")
    private String tag;
    /**
     * --------------------------------报名信息---------------------------------
     */
    /**
     * 报名人员id
     */
    @Schema(description = "报名人员id")
    private Long signUpUserId;
    @Schema(description = "报名信息id")
    private Long suId;
    @Schema(description = "报名请求id")
    private Long requestId;
    /**
     * 报名时间
     */
    @ExcelProperty("报名时间")
    @Schema(description = "报名时间")
    private Date registrationTime;
    /**
     * 签到状态1-已签到0-未签到 2已签退
     */
    @Schema(description = "签到状态1-已签到0-未签到 2已签退")
    private Integer checkStatus;
    /**
     * 签到状态Str 转excel使用
     */
    @ExcelProperty("签到状态")
    private String checkStatusStr;
    /**
     * --------------------------------参与人信息------------------------------------
     */
    /**
     * 用户id
     */
    @Schema(description = "用户id")
    private Long userId;
    /**
     * 单位id
     */
    @Schema(description = "单位id")
    private Long companyId;
    /**
     * 用户姓名
     */
    @ExcelProperty("用户姓名")
    @Schema(description = "用户姓名")
    private String username;
    /**
     * 用户手机号码
     */
    @ExcelProperty("用户手机号码")
    @Schema(description = "用户手机号码")
    private String mobile;
    /**
     * 单位名称
     */
    @ExcelProperty("单位名称")
    @Schema(description = "单位名称")
    private String companyName;
    /**
     * 单位职务
     */
    @ExcelProperty("单位职务")
    @Schema(description = "单位职务")
    private String companyJob;

    public ActivityStatisticsDto() {
    }

    /**
     * 活动主题
     */
    public String getTitle() {
        return this.title;
    }

    /**
     * 活动配图
     */
    public String getThumbImg() {
        return this.thumbImg;
    }

    /**
     * 活动简介
     */
    public String getForeword() {
        return this.foreword;
    }

    /**
     * 活动开始时间
     */
    public Date getActivityStartTime() {
        return this.activityStartTime;
    }

    /**
     * 活动结束时间
     */
    public Date getActivityEndTime() {
        return this.activityEndTime;
    }

    /**
     * 活动地址
     */
    public String getActivityAddress() {
        return this.activityAddress;
    }

    /**
     * 活动类型 1-现场活动  2-考级活动 3-抽签活动 4-赛事活动 5-棋类赛事
     */
    public Integer getActivityType() {
        return this.activityType;
    }

    /**
     * 活动类型Str 转excel使用
     */
    public String getActivityTypeStr() {
        return this.activityTypeStr;
    }

    /**
     * 活动标签
     */
    public String getTag() {
        return this.tag;
    }

    /**
     * 报名人员id
     */
    public Long getSignUpUserId() {
        return this.signUpUserId;
    }

    public Long getSuId() {
        return this.suId;
    }

    public Long getRequestId() {
        return this.requestId;
    }

    /**
     * 报名时间
     */
    public Date getRegistrationTime() {
        return this.registrationTime;
    }

    /**
     * 签到状态1-已签到0-未签到 2已签退
     */
    public Integer getCheckStatus() {
        return this.checkStatus;
    }

    /**
     * 签到状态Str 转excel使用
     */
    public String getCheckStatusStr() {
        return this.checkStatusStr;
    }

    /**
     * 用户id
     */
    public Long getUserId() {
        return this.userId;
    }

    /**
     * 单位id
     */
    public Long getCompanyId() {
        return this.companyId;
    }

    /**
     * 用户姓名
     */
    public String getUsername() {
        return this.username;
    }

    /**
     * 用户手机号码
     */
    public String getMobile() {
        return this.mobile;
    }

    /**
     * 单位名称
     */
    public String getCompanyName() {
        return this.companyName;
    }

    /**
     * 单位职务
     */
    public String getCompanyJob() {
        return this.companyJob;
    }

    /**
     * 活动主题
     */
    public void setTitle(final String title) {
        this.title = title;
    }

    /**
     * 活动配图
     */
    public void setThumbImg(final String thumbImg) {
        this.thumbImg = thumbImg;
    }

    /**
     * 活动简介
     */
    public void setForeword(final String foreword) {
        this.foreword = foreword;
    }

    /**
     * 活动开始时间
     */
    public void setActivityStartTime(final Date activityStartTime) {
        this.activityStartTime = activityStartTime;
    }

    /**
     * 活动结束时间
     */
    public void setActivityEndTime(final Date activityEndTime) {
        this.activityEndTime = activityEndTime;
    }

    /**
     * 活动地址
     */
    public void setActivityAddress(final String activityAddress) {
        this.activityAddress = activityAddress;
    }

    /**
     * 活动类型 1-现场活动  2-考级活动 3-抽签活动 4-赛事活动 5-棋类赛事
     */
    public void setActivityType(final Integer activityType) {
        this.activityType = activityType;
    }

    /**
     * 活动类型Str 转excel使用
     */
    public void setActivityTypeStr(final String activityTypeStr) {
        this.activityTypeStr = activityTypeStr;
    }

    /**
     * 活动标签
     */
    public void setTag(final String tag) {
        this.tag = tag;
    }

    /**
     * 报名人员id
     */
    public void setSignUpUserId(final Long signUpUserId) {
        this.signUpUserId = signUpUserId;
    }

    public void setSuId(final Long suId) {
        this.suId = suId;
    }

    public void setRequestId(final Long requestId) {
        this.requestId = requestId;
    }

    /**
     * 报名时间
     */
    public void setRegistrationTime(final Date registrationTime) {
        this.registrationTime = registrationTime;
    }

    /**
     * 签到状态1-已签到0-未签到 2已签退
     */
    public void setCheckStatus(final Integer checkStatus) {
        this.checkStatus = checkStatus;
    }

    /**
     * 签到状态Str 转excel使用
     */
    public void setCheckStatusStr(final String checkStatusStr) {
        this.checkStatusStr = checkStatusStr;
    }

    /**
     * 用户id
     */
    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    /**
     * 单位id
     */
    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    /**
     * 用户姓名
     */
    public void setUsername(final String username) {
        this.username = username;
    }

    /**
     * 用户手机号码
     */
    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    /**
     * 单位名称
     */
    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    /**
     * 单位职务
     */
    public void setCompanyJob(final String companyJob) {
        this.companyJob = companyJob;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ActivityStatisticsDto)) return false;
        final ActivityStatisticsDto other = (ActivityStatisticsDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$activityType = this.getActivityType();
        final Object other$activityType = other.getActivityType();
        if (this$activityType == null ? other$activityType != null : !this$activityType.equals(other$activityType)) return false;
        final Object this$signUpUserId = this.getSignUpUserId();
        final Object other$signUpUserId = other.getSignUpUserId();
        if (this$signUpUserId == null ? other$signUpUserId != null : !this$signUpUserId.equals(other$signUpUserId)) return false;
        final Object this$suId = this.getSuId();
        final Object other$suId = other.getSuId();
        if (this$suId == null ? other$suId != null : !this$suId.equals(other$suId)) return false;
        final Object this$requestId = this.getRequestId();
        final Object other$requestId = other.getRequestId();
        if (this$requestId == null ? other$requestId != null : !this$requestId.equals(other$requestId)) return false;
        final Object this$checkStatus = this.getCheckStatus();
        final Object other$checkStatus = other.getCheckStatus();
        if (this$checkStatus == null ? other$checkStatus != null : !this$checkStatus.equals(other$checkStatus)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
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
        final Object this$activityTypeStr = this.getActivityTypeStr();
        final Object other$activityTypeStr = other.getActivityTypeStr();
        if (this$activityTypeStr == null ? other$activityTypeStr != null : !this$activityTypeStr.equals(other$activityTypeStr)) return false;
        final Object this$tag = this.getTag();
        final Object other$tag = other.getTag();
        if (this$tag == null ? other$tag != null : !this$tag.equals(other$tag)) return false;
        final Object this$registrationTime = this.getRegistrationTime();
        final Object other$registrationTime = other.getRegistrationTime();
        if (this$registrationTime == null ? other$registrationTime != null : !this$registrationTime.equals(other$registrationTime)) return false;
        final Object this$checkStatusStr = this.getCheckStatusStr();
        final Object other$checkStatusStr = other.getCheckStatusStr();
        if (this$checkStatusStr == null ? other$checkStatusStr != null : !this$checkStatusStr.equals(other$checkStatusStr)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$companyJob = this.getCompanyJob();
        final Object other$companyJob = other.getCompanyJob();
        if (this$companyJob == null ? other$companyJob != null : !this$companyJob.equals(other$companyJob)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ActivityStatisticsDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $activityType = this.getActivityType();
        result = result * PRIME + ($activityType == null ? 43 : $activityType.hashCode());
        final Object $signUpUserId = this.getSignUpUserId();
        result = result * PRIME + ($signUpUserId == null ? 43 : $signUpUserId.hashCode());
        final Object $suId = this.getSuId();
        result = result * PRIME + ($suId == null ? 43 : $suId.hashCode());
        final Object $requestId = this.getRequestId();
        result = result * PRIME + ($requestId == null ? 43 : $requestId.hashCode());
        final Object $checkStatus = this.getCheckStatus();
        result = result * PRIME + ($checkStatus == null ? 43 : $checkStatus.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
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
        final Object $activityTypeStr = this.getActivityTypeStr();
        result = result * PRIME + ($activityTypeStr == null ? 43 : $activityTypeStr.hashCode());
        final Object $tag = this.getTag();
        result = result * PRIME + ($tag == null ? 43 : $tag.hashCode());
        final Object $registrationTime = this.getRegistrationTime();
        result = result * PRIME + ($registrationTime == null ? 43 : $registrationTime.hashCode());
        final Object $checkStatusStr = this.getCheckStatusStr();
        result = result * PRIME + ($checkStatusStr == null ? 43 : $checkStatusStr.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $companyJob = this.getCompanyJob();
        result = result * PRIME + ($companyJob == null ? 43 : $companyJob.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ActivityStatisticsDto(title=" + this.getTitle() + ", thumbImg=" + this.getThumbImg() + ", foreword=" + this.getForeword() + ", activityStartTime=" + this.getActivityStartTime() + ", activityEndTime=" + this.getActivityEndTime() + ", activityAddress=" + this.getActivityAddress() + ", activityType=" + this.getActivityType() + ", activityTypeStr=" + this.getActivityTypeStr() + ", tag=" + this.getTag() + ", signUpUserId=" + this.getSignUpUserId() + ", suId=" + this.getSuId() + ", requestId=" + this.getRequestId() + ", registrationTime=" + this.getRegistrationTime() + ", checkStatus=" + this.getCheckStatus() + ", checkStatusStr=" + this.getCheckStatusStr() + ", userId=" + this.getUserId() + ", companyId=" + this.getCompanyId() + ", username=" + this.getUsername() + ", mobile=" + this.getMobile() + ", companyName=" + this.getCompanyName() + ", companyJob=" + this.getCompanyJob() + ")";
    }
}
