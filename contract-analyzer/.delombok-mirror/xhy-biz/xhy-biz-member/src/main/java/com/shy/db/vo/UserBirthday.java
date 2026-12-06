package com.shy.db.vo;

import java.time.LocalDate;
import java.util.Date;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/4/14
 */
public class UserBirthday {
    private Integer birthdaySmsSend;
    private Integer birthdayProcessed;
    private String birthday;
    private Integer isLunar;
    private String note;
    private String jobName;
    private String username;
    private String companyName;
    private String companyJob;
    private Long id;
    private Long userId;
    private String mobile;
    /**
     * 任职视图专用：展示该用户的在任任职信息，按「分支名称-职务」拼接，多条用「；」分隔。
     * 会员视图下为空。
     */
    private String offerInfo;
    /**
     * 会员视图：用于短信占位符（如职务）按会籍解析时关联的会员 id；任职视图为空。
     */
    private Long memberId;
    /**
     * 任职视图：代表当前列表行用于短信的任职记录 id（多任职时取 id 最小的一条）；会员视图为空。
     */
    private Long offerId;
    /**
     * 最高在任任职职务名（对外显示名称优先），供短信 {@code #{offerJobName}}；无任职为空。
     */
    private String offerJobName;

    public UserBirthday() {
    }

    public Integer getBirthdaySmsSend() {
        return this.birthdaySmsSend;
    }

    public Integer getBirthdayProcessed() {
        return this.birthdayProcessed;
    }

    public String getBirthday() {
        return this.birthday;
    }

    public Integer getIsLunar() {
        return this.isLunar;
    }

    public String getNote() {
        return this.note;
    }

    public String getJobName() {
        return this.jobName;
    }

    public String getUsername() {
        return this.username;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getCompanyJob() {
        return this.companyJob;
    }

    public Long getId() {
        return this.id;
    }

    public Long getUserId() {
        return this.userId;
    }

    public String getMobile() {
        return this.mobile;
    }

    /**
     * 任职视图专用：展示该用户的在任任职信息，按「分支名称-职务」拼接，多条用「；」分隔。
     * 会员视图下为空。
     */
    public String getOfferInfo() {
        return this.offerInfo;
    }

    /**
     * 会员视图：用于短信占位符（如职务）按会籍解析时关联的会员 id；任职视图为空。
     */
    public Long getMemberId() {
        return this.memberId;
    }

    /**
     * 任职视图：代表当前列表行用于短信的任职记录 id（多任职时取 id 最小的一条）；会员视图为空。
     */
    public Long getOfferId() {
        return this.offerId;
    }

    /**
     * 最高在任任职职务名（对外显示名称优先），供短信 {@code #{offerJobName}}；无任职为空。
     */
    public String getOfferJobName() {
        return this.offerJobName;
    }

    public void setBirthdaySmsSend(final Integer birthdaySmsSend) {
        this.birthdaySmsSend = birthdaySmsSend;
    }

    public void setBirthdayProcessed(final Integer birthdayProcessed) {
        this.birthdayProcessed = birthdayProcessed;
    }

    public void setBirthday(final String birthday) {
        this.birthday = birthday;
    }

    public void setIsLunar(final Integer isLunar) {
        this.isLunar = isLunar;
    }

    public void setNote(final String note) {
        this.note = note;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setCompanyJob(final String companyJob) {
        this.companyJob = companyJob;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    /**
     * 任职视图专用：展示该用户的在任任职信息，按「分支名称-职务」拼接，多条用「；」分隔。
     * 会员视图下为空。
     */
    public void setOfferInfo(final String offerInfo) {
        this.offerInfo = offerInfo;
    }

    /**
     * 会员视图：用于短信占位符（如职务）按会籍解析时关联的会员 id；任职视图为空。
     */
    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    /**
     * 任职视图：代表当前列表行用于短信的任职记录 id（多任职时取 id 最小的一条）；会员视图为空。
     */
    public void setOfferId(final Long offerId) {
        this.offerId = offerId;
    }

    /**
     * 最高在任任职职务名（对外显示名称优先），供短信 {@code #{offerJobName}}；无任职为空。
     */
    public void setOfferJobName(final String offerJobName) {
        this.offerJobName = offerJobName;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof UserBirthday)) return false;
        final UserBirthday other = (UserBirthday) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$birthdaySmsSend = this.getBirthdaySmsSend();
        final Object other$birthdaySmsSend = other.getBirthdaySmsSend();
        if (this$birthdaySmsSend == null ? other$birthdaySmsSend != null : !this$birthdaySmsSend.equals(other$birthdaySmsSend)) return false;
        final Object this$birthdayProcessed = this.getBirthdayProcessed();
        final Object other$birthdayProcessed = other.getBirthdayProcessed();
        if (this$birthdayProcessed == null ? other$birthdayProcessed != null : !this$birthdayProcessed.equals(other$birthdayProcessed)) return false;
        final Object this$isLunar = this.getIsLunar();
        final Object other$isLunar = other.getIsLunar();
        if (this$isLunar == null ? other$isLunar != null : !this$isLunar.equals(other$isLunar)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$offerId = this.getOfferId();
        final Object other$offerId = other.getOfferId();
        if (this$offerId == null ? other$offerId != null : !this$offerId.equals(other$offerId)) return false;
        final Object this$birthday = this.getBirthday();
        final Object other$birthday = other.getBirthday();
        if (this$birthday == null ? other$birthday != null : !this$birthday.equals(other$birthday)) return false;
        final Object this$note = this.getNote();
        final Object other$note = other.getNote();
        if (this$note == null ? other$note != null : !this$note.equals(other$note)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$companyJob = this.getCompanyJob();
        final Object other$companyJob = other.getCompanyJob();
        if (this$companyJob == null ? other$companyJob != null : !this$companyJob.equals(other$companyJob)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$offerInfo = this.getOfferInfo();
        final Object other$offerInfo = other.getOfferInfo();
        if (this$offerInfo == null ? other$offerInfo != null : !this$offerInfo.equals(other$offerInfo)) return false;
        final Object this$offerJobName = this.getOfferJobName();
        final Object other$offerJobName = other.getOfferJobName();
        if (this$offerJobName == null ? other$offerJobName != null : !this$offerJobName.equals(other$offerJobName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof UserBirthday;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $birthdaySmsSend = this.getBirthdaySmsSend();
        result = result * PRIME + ($birthdaySmsSend == null ? 43 : $birthdaySmsSend.hashCode());
        final Object $birthdayProcessed = this.getBirthdayProcessed();
        result = result * PRIME + ($birthdayProcessed == null ? 43 : $birthdayProcessed.hashCode());
        final Object $isLunar = this.getIsLunar();
        result = result * PRIME + ($isLunar == null ? 43 : $isLunar.hashCode());
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $offerId = this.getOfferId();
        result = result * PRIME + ($offerId == null ? 43 : $offerId.hashCode());
        final Object $birthday = this.getBirthday();
        result = result * PRIME + ($birthday == null ? 43 : $birthday.hashCode());
        final Object $note = this.getNote();
        result = result * PRIME + ($note == null ? 43 : $note.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $companyJob = this.getCompanyJob();
        result = result * PRIME + ($companyJob == null ? 43 : $companyJob.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $offerInfo = this.getOfferInfo();
        result = result * PRIME + ($offerInfo == null ? 43 : $offerInfo.hashCode());
        final Object $offerJobName = this.getOfferJobName();
        result = result * PRIME + ($offerJobName == null ? 43 : $offerJobName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "UserBirthday(birthdaySmsSend=" + this.getBirthdaySmsSend() + ", birthdayProcessed=" + this.getBirthdayProcessed() + ", birthday=" + this.getBirthday() + ", isLunar=" + this.getIsLunar() + ", note=" + this.getNote() + ", jobName=" + this.getJobName() + ", username=" + this.getUsername() + ", companyName=" + this.getCompanyName() + ", companyJob=" + this.getCompanyJob() + ", id=" + this.getId() + ", userId=" + this.getUserId() + ", mobile=" + this.getMobile() + ", offerInfo=" + this.getOfferInfo() + ", memberId=" + this.getMemberId() + ", offerId=" + this.getOfferId() + ", offerJobName=" + this.getOfferJobName() + ")";
    }
}
