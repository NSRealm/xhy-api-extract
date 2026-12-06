package com.shy.db.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.shy.common.annotation.SecCheck;
import org.hibernate.validator.constraints.Length;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`zp_comment`")
public class ZpComment implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY, generator = "SELECT LAST_INSERT_ID()")
    private Long id;
    /**
     * shId
     */
    @Column(name = "`sh_id`")
    @NotNull(message = "shId can\'t be null!")
    private Integer shId;
    /**
     * 评论的主题id
     */
    @Column(name = "`subject_id`")
    @NotNull(message = "subjectId can\'t be null!")
    private Long subjectId;
    @Column(name = "`user_id`")
    private Long userId;
    @Column(name = "`title`")
    private String title;
    @Column(name = "`content`")
    @NotNull(message = "content can\'t be null!")
    @Length(max = 5120, min = 1, message = "评论长度不符合系统规范！")
    @JsonProperty("message")
    @SecCheck
    private String content;
    @Column(name = "`image`")
    @JsonProperty("messageImg")
    @SecCheck(SecCheck.ContentType.IMG)
    private String image;
    /**
     * 评论类型 1 活动 2 新闻 3 相册 4 供求
     */
    @Column(name = "`type`")
    @NotNull(message = "type can\'t be null!")
    private Integer type;
    @Column(name = "`publish_time`")
    private Date publishTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    /**
     * 弹幕发送时间
     */
    @Column(name = "`advise_time`")
    private Date adviseTime;
    /**
     * 小程序端是否展示
     */
    @Column(name = "`on_show`")
    private Integer onShow;
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Transient
    private String username;
    @Transient
    private String ownAvatar;
    @Transient
    private String companyName;
    @Transient
    private String companyJob;
    @Transient
    private String jobName;
    private static final long serialVersionUID = 1L;

    public ZpComment() {
    }

    public Long getId() {
        return this.id;
    }

    /**
     * shId
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 评论的主题id
     */
    public Long getSubjectId() {
        return this.subjectId;
    }

    public Long getUserId() {
        return this.userId;
    }

    public String getTitle() {
        return this.title;
    }

    public String getContent() {
        return this.content;
    }

    public String getImage() {
        return this.image;
    }

    /**
     * 评论类型 1 活动 2 新闻 3 相册 4 供求
     */
    public Integer getType() {
        return this.type;
    }

    public Date getPublishTime() {
        return this.publishTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    /**
     * 弹幕发送时间
     */
    public Date getAdviseTime() {
        return this.adviseTime;
    }

    /**
     * 小程序端是否展示
     */
    public Integer getOnShow() {
        return this.onShow;
    }

    public Boolean getDeleted() {
        return this.deleted;
    }

    public String getUsername() {
        return this.username;
    }

    public String getOwnAvatar() {
        return this.ownAvatar;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getCompanyJob() {
        return this.companyJob;
    }

    public String getJobName() {
        return this.jobName;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * shId
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 评论的主题id
     */
    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    @JsonProperty("message")
    public void setContent(final String content) {
        this.content = content;
    }

    @JsonProperty("messageImg")
    public void setImage(final String image) {
        this.image = image;
    }

    /**
     * 评论类型 1 活动 2 新闻 3 相册 4 供求
     */
    public void setType(final Integer type) {
        this.type = type;
    }

    public void setPublishTime(final Date publishTime) {
        this.publishTime = publishTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 弹幕发送时间
     */
    public void setAdviseTime(final Date adviseTime) {
        this.adviseTime = adviseTime;
    }

    /**
     * 小程序端是否展示
     */
    public void setOnShow(final Integer onShow) {
        this.onShow = onShow;
    }

    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setOwnAvatar(final String ownAvatar) {
        this.ownAvatar = ownAvatar;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setCompanyJob(final String companyJob) {
        this.companyJob = companyJob;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ZpComment)) return false;
        final ZpComment other = (ZpComment) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$subjectId = this.getSubjectId();
        final Object other$subjectId = other.getSubjectId();
        if (this$subjectId == null ? other$subjectId != null : !this$subjectId.equals(other$subjectId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$onShow = this.getOnShow();
        final Object other$onShow = other.getOnShow();
        if (this$onShow == null ? other$onShow != null : !this$onShow.equals(other$onShow)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$content = this.getContent();
        final Object other$content = other.getContent();
        if (this$content == null ? other$content != null : !this$content.equals(other$content)) return false;
        final Object this$image = this.getImage();
        final Object other$image = other.getImage();
        if (this$image == null ? other$image != null : !this$image.equals(other$image)) return false;
        final Object this$publishTime = this.getPublishTime();
        final Object other$publishTime = other.getPublishTime();
        if (this$publishTime == null ? other$publishTime != null : !this$publishTime.equals(other$publishTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$adviseTime = this.getAdviseTime();
        final Object other$adviseTime = other.getAdviseTime();
        if (this$adviseTime == null ? other$adviseTime != null : !this$adviseTime.equals(other$adviseTime)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$ownAvatar = this.getOwnAvatar();
        final Object other$ownAvatar = other.getOwnAvatar();
        if (this$ownAvatar == null ? other$ownAvatar != null : !this$ownAvatar.equals(other$ownAvatar)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$companyJob = this.getCompanyJob();
        final Object other$companyJob = other.getCompanyJob();
        if (this$companyJob == null ? other$companyJob != null : !this$companyJob.equals(other$companyJob)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ZpComment;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $subjectId = this.getSubjectId();
        result = result * PRIME + ($subjectId == null ? 43 : $subjectId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $onShow = this.getOnShow();
        result = result * PRIME + ($onShow == null ? 43 : $onShow.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $content = this.getContent();
        result = result * PRIME + ($content == null ? 43 : $content.hashCode());
        final Object $image = this.getImage();
        result = result * PRIME + ($image == null ? 43 : $image.hashCode());
        final Object $publishTime = this.getPublishTime();
        result = result * PRIME + ($publishTime == null ? 43 : $publishTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $adviseTime = this.getAdviseTime();
        result = result * PRIME + ($adviseTime == null ? 43 : $adviseTime.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $ownAvatar = this.getOwnAvatar();
        result = result * PRIME + ($ownAvatar == null ? 43 : $ownAvatar.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $companyJob = this.getCompanyJob();
        result = result * PRIME + ($companyJob == null ? 43 : $companyJob.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ZpComment(id=" + this.getId() + ", shId=" + this.getShId() + ", subjectId=" + this.getSubjectId() + ", userId=" + this.getUserId() + ", title=" + this.getTitle() + ", content=" + this.getContent() + ", image=" + this.getImage() + ", type=" + this.getType() + ", publishTime=" + this.getPublishTime() + ", updateTime=" + this.getUpdateTime() + ", adviseTime=" + this.getAdviseTime() + ", onShow=" + this.getOnShow() + ", deleted=" + this.getDeleted() + ", username=" + this.getUsername() + ", ownAvatar=" + this.getOwnAvatar() + ", companyName=" + this.getCompanyName() + ", companyJob=" + this.getCompanyJob() + ", jobName=" + this.getJobName() + ")";
    }
}
