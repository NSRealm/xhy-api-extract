package com.shy.db.entity;

import com.shy.common.dto.TenantShIdBody;
import com.shy.common.itfc.ExerciseEnable;
import com.shy.common.itfc.HasSort;
import com.shy.common.util.COSClientUtils;
import com.shy.common.util.Valid;
import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Table(name = "`zp_online_classroom`")
public class ZpOnlineClassroom implements Serializable, HasSort<Long>, ExerciseEnable, TenantShIdBody {
    @Id
    @NotNull(groups = Valid.Update.class, message = "id can\'t be null!")
    private Long id;
    @Column(name = "`course_id`")
    private Long courseId;
    @Column(name = "`sh_id`")
    private Integer shId;
    @Column(name = "`category_sn`")
    private Integer categorySn;
    @Column(name = "`section_id`")
    private Long sectionId;
    @Column(name = "`title`")
    @NotBlank(groups = Valid.Create.class, message = "title can\'t be null!")
    private String title;
    /**
     * 1, 视频  3，公众号链接 4-文件
     */
    @Column(name = "`type`")
    private Integer type;
    @Column(name = "`publish_time`")
    private Date publishTime;
    /**
     * 练习id
     */
    @Column(name = "`exercise_id`")
    private Long exerciseId;
    /**
     * 会员是否免费
     */
    @Column(name = "`member_free`")
    private Boolean memberFree;
    @Column(name = "`thumb_img`")
    private String thumbImg;
    @Column(name = "`attachment`")
    private String attachment;
    /**
     * 课程链接
     */
    @Column(name = "`course_link`")
    private String courseLink;
    /**
     * 课程链接
     */
    @Column(name = "`description`")
    private String description;
    @Column(name = "`class_hours`")
    private Float classHours;
    @Column(name = "`video_url`")
    private String videoUrl;
    @Column(name = "`video_desc`")
    private String videoDesc;
    /**
     * 视频时长 秒
     */
    @Column(name = "`video_duration`")
    private Integer videoDuration;
    /**
     * 视频大小 字节
     */
    @Column(name = "`video_size`")
    private Long videoSize;
    @Column(name = "`publish_status`")
    private Boolean publishStatus;
    @Column(name = "`on_top`")
    private Boolean onTop;
    @Column(name = "`is_choice`")
    private Boolean isChoice;
    /**
     * 排序号
     */
    @Column(name = "`sort_order`")
    private Integer sortOrder;
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Column(name = "free_view_time")
    private Integer freeViewTime;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Transient
    private String categoryName;
    @Transient
    private Integer duration;
    @Transient
    private Boolean hoursAdd;
    @Transient
    private Boolean openExercise;
    @Transient
    private String exerciseQuestionnaire;
    @Transient
    private Integer viewCount;
    private static final long serialVersionUID = 1L;

    public String getSizeShow() {
        return COSClientUtils.getFileSizeShow(videoSize);
    }

    public ZpOnlineClassroom() {
    }

    public Long getId() {
        return this.id;
    }

    public Long getCourseId() {
        return this.courseId;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Integer getCategorySn() {
        return this.categorySn;
    }

    public Long getSectionId() {
        return this.sectionId;
    }

    public String getTitle() {
        return this.title;
    }

    /**
     * 1, 视频  3，公众号链接 4-文件
     */
    public Integer getType() {
        return this.type;
    }

    public Date getPublishTime() {
        return this.publishTime;
    }

    /**
     * 练习id
     */
    public Long getExerciseId() {
        return this.exerciseId;
    }

    /**
     * 会员是否免费
     */
    public Boolean getMemberFree() {
        return this.memberFree;
    }

    public String getThumbImg() {
        return this.thumbImg;
    }

    public String getAttachment() {
        return this.attachment;
    }

    /**
     * 课程链接
     */
    public String getCourseLink() {
        return this.courseLink;
    }

    /**
     * 课程链接
     */
    public String getDescription() {
        return this.description;
    }

    public Float getClassHours() {
        return this.classHours;
    }

    public String getVideoUrl() {
        return this.videoUrl;
    }

    public String getVideoDesc() {
        return this.videoDesc;
    }

    /**
     * 视频时长 秒
     */
    public Integer getVideoDuration() {
        return this.videoDuration;
    }

    /**
     * 视频大小 字节
     */
    public Long getVideoSize() {
        return this.videoSize;
    }

    public Boolean getPublishStatus() {
        return this.publishStatus;
    }

    public Boolean getOnTop() {
        return this.onTop;
    }

    public Boolean getIsChoice() {
        return this.isChoice;
    }

    /**
     * 排序号
     */
    public Integer getSortOrder() {
        return this.sortOrder;
    }

    public Boolean getDeleted() {
        return this.deleted;
    }

    public Integer getFreeViewTime() {
        return this.freeViewTime;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public String getCategoryName() {
        return this.categoryName;
    }

    public Integer getDuration() {
        return this.duration;
    }

    public Boolean getHoursAdd() {
        return this.hoursAdd;
    }

    public Boolean getOpenExercise() {
        return this.openExercise;
    }

    public String getExerciseQuestionnaire() {
        return this.exerciseQuestionnaire;
    }

    public Integer getViewCount() {
        return this.viewCount;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setCourseId(final Long courseId) {
        this.courseId = courseId;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setCategorySn(final Integer categorySn) {
        this.categorySn = categorySn;
    }

    public void setSectionId(final Long sectionId) {
        this.sectionId = sectionId;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    /**
     * 1, 视频  3，公众号链接 4-文件
     */
    public void setType(final Integer type) {
        this.type = type;
    }

    public void setPublishTime(final Date publishTime) {
        this.publishTime = publishTime;
    }

    /**
     * 练习id
     */
    public void setExerciseId(final Long exerciseId) {
        this.exerciseId = exerciseId;
    }

    /**
     * 会员是否免费
     */
    public void setMemberFree(final Boolean memberFree) {
        this.memberFree = memberFree;
    }

    public void setThumbImg(final String thumbImg) {
        this.thumbImg = thumbImg;
    }

    public void setAttachment(final String attachment) {
        this.attachment = attachment;
    }

    /**
     * 课程链接
     */
    public void setCourseLink(final String courseLink) {
        this.courseLink = courseLink;
    }

    /**
     * 课程链接
     */
    public void setDescription(final String description) {
        this.description = description;
    }

    public void setClassHours(final Float classHours) {
        this.classHours = classHours;
    }

    public void setVideoUrl(final String videoUrl) {
        this.videoUrl = videoUrl;
    }

    public void setVideoDesc(final String videoDesc) {
        this.videoDesc = videoDesc;
    }

    /**
     * 视频时长 秒
     */
    public void setVideoDuration(final Integer videoDuration) {
        this.videoDuration = videoDuration;
    }

    /**
     * 视频大小 字节
     */
    public void setVideoSize(final Long videoSize) {
        this.videoSize = videoSize;
    }

    public void setPublishStatus(final Boolean publishStatus) {
        this.publishStatus = publishStatus;
    }

    public void setOnTop(final Boolean onTop) {
        this.onTop = onTop;
    }

    public void setIsChoice(final Boolean isChoice) {
        this.isChoice = isChoice;
    }

    /**
     * 排序号
     */
    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    public void setFreeViewTime(final Integer freeViewTime) {
        this.freeViewTime = freeViewTime;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setCategoryName(final String categoryName) {
        this.categoryName = categoryName;
    }

    public void setDuration(final Integer duration) {
        this.duration = duration;
    }

    public void setHoursAdd(final Boolean hoursAdd) {
        this.hoursAdd = hoursAdd;
    }

    public void setOpenExercise(final Boolean openExercise) {
        this.openExercise = openExercise;
    }

    public void setExerciseQuestionnaire(final String exerciseQuestionnaire) {
        this.exerciseQuestionnaire = exerciseQuestionnaire;
    }

    public void setViewCount(final Integer viewCount) {
        this.viewCount = viewCount;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ZpOnlineClassroom)) return false;
        final ZpOnlineClassroom other = (ZpOnlineClassroom) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$courseId = this.getCourseId();
        final Object other$courseId = other.getCourseId();
        if (this$courseId == null ? other$courseId != null : !this$courseId.equals(other$courseId)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$categorySn = this.getCategorySn();
        final Object other$categorySn = other.getCategorySn();
        if (this$categorySn == null ? other$categorySn != null : !this$categorySn.equals(other$categorySn)) return false;
        final Object this$sectionId = this.getSectionId();
        final Object other$sectionId = other.getSectionId();
        if (this$sectionId == null ? other$sectionId != null : !this$sectionId.equals(other$sectionId)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$exerciseId = this.getExerciseId();
        final Object other$exerciseId = other.getExerciseId();
        if (this$exerciseId == null ? other$exerciseId != null : !this$exerciseId.equals(other$exerciseId)) return false;
        final Object this$memberFree = this.getMemberFree();
        final Object other$memberFree = other.getMemberFree();
        if (this$memberFree == null ? other$memberFree != null : !this$memberFree.equals(other$memberFree)) return false;
        final Object this$classHours = this.getClassHours();
        final Object other$classHours = other.getClassHours();
        if (this$classHours == null ? other$classHours != null : !this$classHours.equals(other$classHours)) return false;
        final Object this$videoDuration = this.getVideoDuration();
        final Object other$videoDuration = other.getVideoDuration();
        if (this$videoDuration == null ? other$videoDuration != null : !this$videoDuration.equals(other$videoDuration)) return false;
        final Object this$videoSize = this.getVideoSize();
        final Object other$videoSize = other.getVideoSize();
        if (this$videoSize == null ? other$videoSize != null : !this$videoSize.equals(other$videoSize)) return false;
        final Object this$publishStatus = this.getPublishStatus();
        final Object other$publishStatus = other.getPublishStatus();
        if (this$publishStatus == null ? other$publishStatus != null : !this$publishStatus.equals(other$publishStatus)) return false;
        final Object this$onTop = this.getOnTop();
        final Object other$onTop = other.getOnTop();
        if (this$onTop == null ? other$onTop != null : !this$onTop.equals(other$onTop)) return false;
        final Object this$isChoice = this.getIsChoice();
        final Object other$isChoice = other.getIsChoice();
        if (this$isChoice == null ? other$isChoice != null : !this$isChoice.equals(other$isChoice)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$freeViewTime = this.getFreeViewTime();
        final Object other$freeViewTime = other.getFreeViewTime();
        if (this$freeViewTime == null ? other$freeViewTime != null : !this$freeViewTime.equals(other$freeViewTime)) return false;
        final Object this$duration = this.getDuration();
        final Object other$duration = other.getDuration();
        if (this$duration == null ? other$duration != null : !this$duration.equals(other$duration)) return false;
        final Object this$hoursAdd = this.getHoursAdd();
        final Object other$hoursAdd = other.getHoursAdd();
        if (this$hoursAdd == null ? other$hoursAdd != null : !this$hoursAdd.equals(other$hoursAdd)) return false;
        final Object this$openExercise = this.getOpenExercise();
        final Object other$openExercise = other.getOpenExercise();
        if (this$openExercise == null ? other$openExercise != null : !this$openExercise.equals(other$openExercise)) return false;
        final Object this$viewCount = this.getViewCount();
        final Object other$viewCount = other.getViewCount();
        if (this$viewCount == null ? other$viewCount != null : !this$viewCount.equals(other$viewCount)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$publishTime = this.getPublishTime();
        final Object other$publishTime = other.getPublishTime();
        if (this$publishTime == null ? other$publishTime != null : !this$publishTime.equals(other$publishTime)) return false;
        final Object this$thumbImg = this.getThumbImg();
        final Object other$thumbImg = other.getThumbImg();
        if (this$thumbImg == null ? other$thumbImg != null : !this$thumbImg.equals(other$thumbImg)) return false;
        final Object this$attachment = this.getAttachment();
        final Object other$attachment = other.getAttachment();
        if (this$attachment == null ? other$attachment != null : !this$attachment.equals(other$attachment)) return false;
        final Object this$courseLink = this.getCourseLink();
        final Object other$courseLink = other.getCourseLink();
        if (this$courseLink == null ? other$courseLink != null : !this$courseLink.equals(other$courseLink)) return false;
        final Object this$description = this.getDescription();
        final Object other$description = other.getDescription();
        if (this$description == null ? other$description != null : !this$description.equals(other$description)) return false;
        final Object this$videoUrl = this.getVideoUrl();
        final Object other$videoUrl = other.getVideoUrl();
        if (this$videoUrl == null ? other$videoUrl != null : !this$videoUrl.equals(other$videoUrl)) return false;
        final Object this$videoDesc = this.getVideoDesc();
        final Object other$videoDesc = other.getVideoDesc();
        if (this$videoDesc == null ? other$videoDesc != null : !this$videoDesc.equals(other$videoDesc)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$categoryName = this.getCategoryName();
        final Object other$categoryName = other.getCategoryName();
        if (this$categoryName == null ? other$categoryName != null : !this$categoryName.equals(other$categoryName)) return false;
        final Object this$exerciseQuestionnaire = this.getExerciseQuestionnaire();
        final Object other$exerciseQuestionnaire = other.getExerciseQuestionnaire();
        if (this$exerciseQuestionnaire == null ? other$exerciseQuestionnaire != null : !this$exerciseQuestionnaire.equals(other$exerciseQuestionnaire)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ZpOnlineClassroom;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $courseId = this.getCourseId();
        result = result * PRIME + ($courseId == null ? 43 : $courseId.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $categorySn = this.getCategorySn();
        result = result * PRIME + ($categorySn == null ? 43 : $categorySn.hashCode());
        final Object $sectionId = this.getSectionId();
        result = result * PRIME + ($sectionId == null ? 43 : $sectionId.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $exerciseId = this.getExerciseId();
        result = result * PRIME + ($exerciseId == null ? 43 : $exerciseId.hashCode());
        final Object $memberFree = this.getMemberFree();
        result = result * PRIME + ($memberFree == null ? 43 : $memberFree.hashCode());
        final Object $classHours = this.getClassHours();
        result = result * PRIME + ($classHours == null ? 43 : $classHours.hashCode());
        final Object $videoDuration = this.getVideoDuration();
        result = result * PRIME + ($videoDuration == null ? 43 : $videoDuration.hashCode());
        final Object $videoSize = this.getVideoSize();
        result = result * PRIME + ($videoSize == null ? 43 : $videoSize.hashCode());
        final Object $publishStatus = this.getPublishStatus();
        result = result * PRIME + ($publishStatus == null ? 43 : $publishStatus.hashCode());
        final Object $onTop = this.getOnTop();
        result = result * PRIME + ($onTop == null ? 43 : $onTop.hashCode());
        final Object $isChoice = this.getIsChoice();
        result = result * PRIME + ($isChoice == null ? 43 : $isChoice.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $freeViewTime = this.getFreeViewTime();
        result = result * PRIME + ($freeViewTime == null ? 43 : $freeViewTime.hashCode());
        final Object $duration = this.getDuration();
        result = result * PRIME + ($duration == null ? 43 : $duration.hashCode());
        final Object $hoursAdd = this.getHoursAdd();
        result = result * PRIME + ($hoursAdd == null ? 43 : $hoursAdd.hashCode());
        final Object $openExercise = this.getOpenExercise();
        result = result * PRIME + ($openExercise == null ? 43 : $openExercise.hashCode());
        final Object $viewCount = this.getViewCount();
        result = result * PRIME + ($viewCount == null ? 43 : $viewCount.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $publishTime = this.getPublishTime();
        result = result * PRIME + ($publishTime == null ? 43 : $publishTime.hashCode());
        final Object $thumbImg = this.getThumbImg();
        result = result * PRIME + ($thumbImg == null ? 43 : $thumbImg.hashCode());
        final Object $attachment = this.getAttachment();
        result = result * PRIME + ($attachment == null ? 43 : $attachment.hashCode());
        final Object $courseLink = this.getCourseLink();
        result = result * PRIME + ($courseLink == null ? 43 : $courseLink.hashCode());
        final Object $description = this.getDescription();
        result = result * PRIME + ($description == null ? 43 : $description.hashCode());
        final Object $videoUrl = this.getVideoUrl();
        result = result * PRIME + ($videoUrl == null ? 43 : $videoUrl.hashCode());
        final Object $videoDesc = this.getVideoDesc();
        result = result * PRIME + ($videoDesc == null ? 43 : $videoDesc.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $categoryName = this.getCategoryName();
        result = result * PRIME + ($categoryName == null ? 43 : $categoryName.hashCode());
        final Object $exerciseQuestionnaire = this.getExerciseQuestionnaire();
        result = result * PRIME + ($exerciseQuestionnaire == null ? 43 : $exerciseQuestionnaire.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ZpOnlineClassroom(id=" + this.getId() + ", courseId=" + this.getCourseId() + ", shId=" + this.getShId() + ", categorySn=" + this.getCategorySn() + ", sectionId=" + this.getSectionId() + ", title=" + this.getTitle() + ", type=" + this.getType() + ", publishTime=" + this.getPublishTime() + ", exerciseId=" + this.getExerciseId() + ", memberFree=" + this.getMemberFree() + ", thumbImg=" + this.getThumbImg() + ", attachment=" + this.getAttachment() + ", courseLink=" + this.getCourseLink() + ", description=" + this.getDescription() + ", classHours=" + this.getClassHours() + ", videoUrl=" + this.getVideoUrl() + ", videoDesc=" + this.getVideoDesc() + ", videoDuration=" + this.getVideoDuration() + ", videoSize=" + this.getVideoSize() + ", publishStatus=" + this.getPublishStatus() + ", onTop=" + this.getOnTop() + ", isChoice=" + this.getIsChoice() + ", sortOrder=" + this.getSortOrder() + ", deleted=" + this.getDeleted() + ", freeViewTime=" + this.getFreeViewTime() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", categoryName=" + this.getCategoryName() + ", duration=" + this.getDuration() + ", hoursAdd=" + this.getHoursAdd() + ", openExercise=" + this.getOpenExercise() + ", exerciseQuestionnaire=" + this.getExerciseQuestionnaire() + ", viewCount=" + this.getViewCount() + ")";
    }
}
