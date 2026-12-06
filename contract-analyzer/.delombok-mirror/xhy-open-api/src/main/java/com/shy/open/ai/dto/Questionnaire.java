package com.shy.open.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import javax.validation.constraints.NotBlank;
import java.util.Date;

/**
 * @author lxl
 * @Description
 * @createTime 2026年04月03日 12:05:00
 */
public class Questionnaire {
    /**
     * 问卷调查标题
     */
    @NotBlank(message = "标题不能为空!")
    private String title;
    /**
     * 封面图
     */
    private String thumbImg;
    /**
     * 截止时间，可为空
     */
    private Date endTime;
    /**
     * 提交权限 0所有人 1 仅限会员  3 登录用户
     */
    private Integer partakeRole;
    /**
     * 提交次数限制 -1不限制
     */
    private Integer commitLimit;
    /**
     * 序言,用于小程序端显示
     */
    private String introduction;
    /**
     * 结语
     */
    private String conclusion;
    /**
     * 提交后通告，富文本内容，提交后弹窗展示
     */
    private String announcement;

    public Questionnaire() {
    }

    /**
     * 问卷调查标题
     */
    public String getTitle() {
        return this.title;
    }

    /**
     * 封面图
     */
    public String getThumbImg() {
        return this.thumbImg;
    }

    /**
     * 截止时间，可为空
     */
    public Date getEndTime() {
        return this.endTime;
    }

    /**
     * 提交权限 0所有人 1 仅限会员  3 登录用户
     */
    public Integer getPartakeRole() {
        return this.partakeRole;
    }

    /**
     * 提交次数限制 -1不限制
     */
    public Integer getCommitLimit() {
        return this.commitLimit;
    }

    /**
     * 序言,用于小程序端显示
     */
    public String getIntroduction() {
        return this.introduction;
    }

    /**
     * 结语
     */
    public String getConclusion() {
        return this.conclusion;
    }

    /**
     * 提交后通告，富文本内容，提交后弹窗展示
     */
    public String getAnnouncement() {
        return this.announcement;
    }

    /**
     * 问卷调查标题
     */
    public void setTitle(final String title) {
        this.title = title;
    }

    /**
     * 封面图
     */
    public void setThumbImg(final String thumbImg) {
        this.thumbImg = thumbImg;
    }

    /**
     * 截止时间，可为空
     */
    public void setEndTime(final Date endTime) {
        this.endTime = endTime;
    }

    /**
     * 提交权限 0所有人 1 仅限会员  3 登录用户
     */
    public void setPartakeRole(final Integer partakeRole) {
        this.partakeRole = partakeRole;
    }

    /**
     * 提交次数限制 -1不限制
     */
    public void setCommitLimit(final Integer commitLimit) {
        this.commitLimit = commitLimit;
    }

    /**
     * 序言,用于小程序端显示
     */
    public void setIntroduction(final String introduction) {
        this.introduction = introduction;
    }

    /**
     * 结语
     */
    public void setConclusion(final String conclusion) {
        this.conclusion = conclusion;
    }

    /**
     * 提交后通告，富文本内容，提交后弹窗展示
     */
    public void setAnnouncement(final String announcement) {
        this.announcement = announcement;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof Questionnaire)) return false;
        final Questionnaire other = (Questionnaire) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$partakeRole = this.getPartakeRole();
        final Object other$partakeRole = other.getPartakeRole();
        if (this$partakeRole == null ? other$partakeRole != null : !this$partakeRole.equals(other$partakeRole)) return false;
        final Object this$commitLimit = this.getCommitLimit();
        final Object other$commitLimit = other.getCommitLimit();
        if (this$commitLimit == null ? other$commitLimit != null : !this$commitLimit.equals(other$commitLimit)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$thumbImg = this.getThumbImg();
        final Object other$thumbImg = other.getThumbImg();
        if (this$thumbImg == null ? other$thumbImg != null : !this$thumbImg.equals(other$thumbImg)) return false;
        final Object this$endTime = this.getEndTime();
        final Object other$endTime = other.getEndTime();
        if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
        final Object this$introduction = this.getIntroduction();
        final Object other$introduction = other.getIntroduction();
        if (this$introduction == null ? other$introduction != null : !this$introduction.equals(other$introduction)) return false;
        final Object this$conclusion = this.getConclusion();
        final Object other$conclusion = other.getConclusion();
        if (this$conclusion == null ? other$conclusion != null : !this$conclusion.equals(other$conclusion)) return false;
        final Object this$announcement = this.getAnnouncement();
        final Object other$announcement = other.getAnnouncement();
        if (this$announcement == null ? other$announcement != null : !this$announcement.equals(other$announcement)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof Questionnaire;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $partakeRole = this.getPartakeRole();
        result = result * PRIME + ($partakeRole == null ? 43 : $partakeRole.hashCode());
        final Object $commitLimit = this.getCommitLimit();
        result = result * PRIME + ($commitLimit == null ? 43 : $commitLimit.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $thumbImg = this.getThumbImg();
        result = result * PRIME + ($thumbImg == null ? 43 : $thumbImg.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        final Object $introduction = this.getIntroduction();
        result = result * PRIME + ($introduction == null ? 43 : $introduction.hashCode());
        final Object $conclusion = this.getConclusion();
        result = result * PRIME + ($conclusion == null ? 43 : $conclusion.hashCode());
        final Object $announcement = this.getAnnouncement();
        result = result * PRIME + ($announcement == null ? 43 : $announcement.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "Questionnaire(title=" + this.getTitle() + ", thumbImg=" + this.getThumbImg() + ", endTime=" + this.getEndTime() + ", partakeRole=" + this.getPartakeRole() + ", commitLimit=" + this.getCommitLimit() + ", introduction=" + this.getIntroduction() + ", conclusion=" + this.getConclusion() + ", announcement=" + this.getAnnouncement() + ")";
    }
}
