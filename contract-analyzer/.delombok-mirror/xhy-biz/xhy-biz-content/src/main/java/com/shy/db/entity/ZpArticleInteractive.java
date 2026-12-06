package com.shy.db.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.shy.common.annotation.Desensitization;
import com.shy.common.enums.DesensitizationTypeEnum;
import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`zp_article_interactive`")
public class ZpArticleInteractive implements Serializable {
    /**
     * 主键id
     */
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY, generator = "SELECT LAST_INSERT_ID()")
    private Long id;
    /**
     * 商会id
     */
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 文章id
     */
    @Column(name = "`article_id`")
    private Long articleId;
    /**
     * 1 新闻  2 相册 3 活动 4 企业展示 5 在线课程 6 作品投稿 7 课程视频 8文件库 9 供求 10 产品展示 11电子会刊
     */
    @Column(name = "`type`")
    private Integer type;
    /**
     * userid
     */
    @Column(name = "`user_id`")
    private Long userId;
    /**
     * userid
     */
    @Column(name = "`open_id`")
    @JsonIgnore
    private String openId;
    /**
     * 1-已读，0-未读
     */
    @Column(name = "`views`")
    private Integer views;
    /**
     * 上次观看截止点
     */
    @Column(name = "`duration`")
    private Integer duration;
    @Column(name = "`hours_add`")
    private Boolean hoursAdd;
    /**
     * 1-已转发，0-未转发
     */
    @Column(name = "`forwards`")
    private Integer forwards;
    @Column(name = "`posters`")
    private Integer posters;
    /**
     * 1-已点赞，0-未点赞
     */
    @Column(name = "`has_like`")
    private Integer hasLike;
    /**
     * 1-已收藏，0-未收藏
     */
    @Column(name = "`has_collect`")
    private Integer hasCollect;
    /**
     * 是否软删除1表示删除
     */
    @Column(name = "`deleted`")
    private Integer deleted;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    /**
     * 课程id（模型 2）：课时观看记学员报名课程 id；在线课堂课时（无课程，区别于「在线课程」）为 0；非课时类互动为 NULL。
     * 同一课时在引用课程里各记一条进度，不能混用「课时所属课程」。
     */
    @Column(name = "`course_id`")
    private Long courseId;
    @Transient
    private String username;
    /**
     * 头像
     */
    @Transient
    private String userImg;
    /**
     * 会员职务
     */
    @Transient
    private String userJob;
    /**
     * 公司名字
     */
    @Transient
    private String companyName;
    /**
     * 公司职位
     */
    @Transient
    private String companyJob;
    private static final long serialVersionUID = 1L;

    public ZpArticleInteractive() {
    }

    /**
     * 主键id
     */
    public Long getId() {
        return this.id;
    }

    /**
     * 商会id
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 文章id
     */
    public Long getArticleId() {
        return this.articleId;
    }

    /**
     * 1 新闻  2 相册 3 活动 4 企业展示 5 在线课程 6 作品投稿 7 课程视频 8文件库 9 供求 10 产品展示 11电子会刊
     */
    public Integer getType() {
        return this.type;
    }

    /**
     * userid
     */
    public Long getUserId() {
        return this.userId;
    }

    /**
     * userid
     */
    public String getOpenId() {
        return this.openId;
    }

    /**
     * 1-已读，0-未读
     */
    public Integer getViews() {
        return this.views;
    }

    /**
     * 上次观看截止点
     */
    public Integer getDuration() {
        return this.duration;
    }

    public Boolean getHoursAdd() {
        return this.hoursAdd;
    }

    /**
     * 1-已转发，0-未转发
     */
    public Integer getForwards() {
        return this.forwards;
    }

    public Integer getPosters() {
        return this.posters;
    }

    /**
     * 1-已点赞，0-未点赞
     */
    public Integer getHasLike() {
        return this.hasLike;
    }

    /**
     * 1-已收藏，0-未收藏
     */
    public Integer getHasCollect() {
        return this.hasCollect;
    }

    /**
     * 是否软删除1表示删除
     */
    public Integer getDeleted() {
        return this.deleted;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    /**
     * 课程id（模型 2）：课时观看记学员报名课程 id；在线课堂课时（无课程，区别于「在线课程」）为 0；非课时类互动为 NULL。
     * 同一课时在引用课程里各记一条进度，不能混用「课时所属课程」。
     */
    public Long getCourseId() {
        return this.courseId;
    }

    public String getUsername() {
        return this.username;
    }

    /**
     * 头像
     */
    public String getUserImg() {
        return this.userImg;
    }

    /**
     * 会员职务
     */
    public String getUserJob() {
        return this.userJob;
    }

    /**
     * 公司名字
     */
    public String getCompanyName() {
        return this.companyName;
    }

    /**
     * 公司职位
     */
    public String getCompanyJob() {
        return this.companyJob;
    }

    /**
     * 主键id
     */
    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 商会id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 文章id
     */
    public void setArticleId(final Long articleId) {
        this.articleId = articleId;
    }

    /**
     * 1 新闻  2 相册 3 活动 4 企业展示 5 在线课程 6 作品投稿 7 课程视频 8文件库 9 供求 10 产品展示 11电子会刊
     */
    public void setType(final Integer type) {
        this.type = type;
    }

    /**
     * userid
     */
    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    /**
     * userid
     */
    @JsonIgnore
    public void setOpenId(final String openId) {
        this.openId = openId;
    }

    /**
     * 1-已读，0-未读
     */
    public void setViews(final Integer views) {
        this.views = views;
    }

    /**
     * 上次观看截止点
     */
    public void setDuration(final Integer duration) {
        this.duration = duration;
    }

    public void setHoursAdd(final Boolean hoursAdd) {
        this.hoursAdd = hoursAdd;
    }

    /**
     * 1-已转发，0-未转发
     */
    public void setForwards(final Integer forwards) {
        this.forwards = forwards;
    }

    public void setPosters(final Integer posters) {
        this.posters = posters;
    }

    /**
     * 1-已点赞，0-未点赞
     */
    public void setHasLike(final Integer hasLike) {
        this.hasLike = hasLike;
    }

    /**
     * 1-已收藏，0-未收藏
     */
    public void setHasCollect(final Integer hasCollect) {
        this.hasCollect = hasCollect;
    }

    /**
     * 是否软删除1表示删除
     */
    public void setDeleted(final Integer deleted) {
        this.deleted = deleted;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 课程id（模型 2）：课时观看记学员报名课程 id；在线课堂课时（无课程，区别于「在线课程」）为 0；非课时类互动为 NULL。
     * 同一课时在引用课程里各记一条进度，不能混用「课时所属课程」。
     */
    public void setCourseId(final Long courseId) {
        this.courseId = courseId;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    /**
     * 头像
     */
    public void setUserImg(final String userImg) {
        this.userImg = userImg;
    }

    /**
     * 会员职务
     */
    public void setUserJob(final String userJob) {
        this.userJob = userJob;
    }

    /**
     * 公司名字
     */
    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    /**
     * 公司职位
     */
    public void setCompanyJob(final String companyJob) {
        this.companyJob = companyJob;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ZpArticleInteractive)) return false;
        final ZpArticleInteractive other = (ZpArticleInteractive) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$articleId = this.getArticleId();
        final Object other$articleId = other.getArticleId();
        if (this$articleId == null ? other$articleId != null : !this$articleId.equals(other$articleId)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$views = this.getViews();
        final Object other$views = other.getViews();
        if (this$views == null ? other$views != null : !this$views.equals(other$views)) return false;
        final Object this$duration = this.getDuration();
        final Object other$duration = other.getDuration();
        if (this$duration == null ? other$duration != null : !this$duration.equals(other$duration)) return false;
        final Object this$hoursAdd = this.getHoursAdd();
        final Object other$hoursAdd = other.getHoursAdd();
        if (this$hoursAdd == null ? other$hoursAdd != null : !this$hoursAdd.equals(other$hoursAdd)) return false;
        final Object this$forwards = this.getForwards();
        final Object other$forwards = other.getForwards();
        if (this$forwards == null ? other$forwards != null : !this$forwards.equals(other$forwards)) return false;
        final Object this$posters = this.getPosters();
        final Object other$posters = other.getPosters();
        if (this$posters == null ? other$posters != null : !this$posters.equals(other$posters)) return false;
        final Object this$hasLike = this.getHasLike();
        final Object other$hasLike = other.getHasLike();
        if (this$hasLike == null ? other$hasLike != null : !this$hasLike.equals(other$hasLike)) return false;
        final Object this$hasCollect = this.getHasCollect();
        final Object other$hasCollect = other.getHasCollect();
        if (this$hasCollect == null ? other$hasCollect != null : !this$hasCollect.equals(other$hasCollect)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$courseId = this.getCourseId();
        final Object other$courseId = other.getCourseId();
        if (this$courseId == null ? other$courseId != null : !this$courseId.equals(other$courseId)) return false;
        final Object this$openId = this.getOpenId();
        final Object other$openId = other.getOpenId();
        if (this$openId == null ? other$openId != null : !this$openId.equals(other$openId)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$userImg = this.getUserImg();
        final Object other$userImg = other.getUserImg();
        if (this$userImg == null ? other$userImg != null : !this$userImg.equals(other$userImg)) return false;
        final Object this$userJob = this.getUserJob();
        final Object other$userJob = other.getUserJob();
        if (this$userJob == null ? other$userJob != null : !this$userJob.equals(other$userJob)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$companyJob = this.getCompanyJob();
        final Object other$companyJob = other.getCompanyJob();
        if (this$companyJob == null ? other$companyJob != null : !this$companyJob.equals(other$companyJob)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ZpArticleInteractive;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $articleId = this.getArticleId();
        result = result * PRIME + ($articleId == null ? 43 : $articleId.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $views = this.getViews();
        result = result * PRIME + ($views == null ? 43 : $views.hashCode());
        final Object $duration = this.getDuration();
        result = result * PRIME + ($duration == null ? 43 : $duration.hashCode());
        final Object $hoursAdd = this.getHoursAdd();
        result = result * PRIME + ($hoursAdd == null ? 43 : $hoursAdd.hashCode());
        final Object $forwards = this.getForwards();
        result = result * PRIME + ($forwards == null ? 43 : $forwards.hashCode());
        final Object $posters = this.getPosters();
        result = result * PRIME + ($posters == null ? 43 : $posters.hashCode());
        final Object $hasLike = this.getHasLike();
        result = result * PRIME + ($hasLike == null ? 43 : $hasLike.hashCode());
        final Object $hasCollect = this.getHasCollect();
        result = result * PRIME + ($hasCollect == null ? 43 : $hasCollect.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $courseId = this.getCourseId();
        result = result * PRIME + ($courseId == null ? 43 : $courseId.hashCode());
        final Object $openId = this.getOpenId();
        result = result * PRIME + ($openId == null ? 43 : $openId.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $userImg = this.getUserImg();
        result = result * PRIME + ($userImg == null ? 43 : $userImg.hashCode());
        final Object $userJob = this.getUserJob();
        result = result * PRIME + ($userJob == null ? 43 : $userJob.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $companyJob = this.getCompanyJob();
        result = result * PRIME + ($companyJob == null ? 43 : $companyJob.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ZpArticleInteractive(id=" + this.getId() + ", shId=" + this.getShId() + ", articleId=" + this.getArticleId() + ", type=" + this.getType() + ", userId=" + this.getUserId() + ", openId=" + this.getOpenId() + ", views=" + this.getViews() + ", duration=" + this.getDuration() + ", hoursAdd=" + this.getHoursAdd() + ", forwards=" + this.getForwards() + ", posters=" + this.getPosters() + ", hasLike=" + this.getHasLike() + ", hasCollect=" + this.getHasCollect() + ", deleted=" + this.getDeleted() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", courseId=" + this.getCourseId() + ", username=" + this.getUsername() + ", userImg=" + this.getUserImg() + ", userJob=" + this.getUserJob() + ", companyName=" + this.getCompanyName() + ", companyJob=" + this.getCompanyJob() + ")";
    }
}
