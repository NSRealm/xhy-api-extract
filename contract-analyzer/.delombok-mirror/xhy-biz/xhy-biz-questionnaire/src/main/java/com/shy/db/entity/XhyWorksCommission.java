package com.shy.db.entity;

import com.shy.common.bo.FormFieldBo;
import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Table(name = "`xhy_works_commission`")
public class XhyWorksCommission implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "`sh_id`")
    @NotNull
    private Integer shId;
    @Column(name = "`questionnaire_id`")
    private Integer questionnaireId;
    @Column(name = "`user_id`")
    @NotNull(message = "userId can\'t be null!")
    private Long userId;
    /**
     * 作品名称
     */
    @Column(name = "`title`")
    @NotBlank
    private String title;
    /**
     * 作品封面
     */
    @Column(name = "`thumb_img`")
    private String thumbImg;
    /**
     * 作品类型 1-单图 2-组图 3-视频
     */
    @Column(name = "`type`")
    @NotNull
    private Integer type;
    /**
     * 投稿作品地址
     */
    @Column(name = "`works`")
    @NotBlank
    private String works;
    /**
     * 作品数量
     */
    @Column(name = "`works_count`")
    private Integer worksCount;
    /**
     * 审核状态 -1 初审未通过 0-待初审 1-初审通过 2-已获奖
     */
    @Column(name = "`audit_status`")
    private Integer auditStatus;
    /**
     * 获奖
     */
    @Column(name = "`prize_result`")
    private String prizeResult;
    /**
     * 评语
     */
    @Column(name = "`remark`")
    private String remark;
    /**
     * 投稿时间
     */
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Transient
    private Integer view;
    @Transient
    private Integer likes;
    /**
     * 浏览显示量
     */
    @Transient
    private Integer viewDisplay;
    /**
     * 点赞显示量
     */
    @Transient
    private Integer likeDisplay;
    @Transient
    private Integer commentCount;
    @Transient
    private Long nextId;
    @Transient
    private Long formId;
    @Transient
    private Long preId;
    @Transient
    private String username;
    @Transient
    private String mobile;
    @Transient
    @NotNull
    private List<FormFieldBo> answers;
    /**
     * 作品投稿大赛的名称
     */
    @Transient
    private String questionTitle;
    private static final long serialVersionUID = 1L;

    /**
     * 兼容 3.2.3
     */
    public Long getRecordId() {
        return id;
    }

    public XhyWorksCommission() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Integer getQuestionnaireId() {
        return this.questionnaireId;
    }

    public Long getUserId() {
        return this.userId;
    }

    /**
     * 作品名称
     */
    public String getTitle() {
        return this.title;
    }

    /**
     * 作品封面
     */
    public String getThumbImg() {
        return this.thumbImg;
    }

    /**
     * 作品类型 1-单图 2-组图 3-视频
     */
    public Integer getType() {
        return this.type;
    }

    /**
     * 投稿作品地址
     */
    public String getWorks() {
        return this.works;
    }

    /**
     * 作品数量
     */
    public Integer getWorksCount() {
        return this.worksCount;
    }

    /**
     * 审核状态 -1 初审未通过 0-待初审 1-初审通过 2-已获奖
     */
    public Integer getAuditStatus() {
        return this.auditStatus;
    }

    /**
     * 获奖
     */
    public String getPrizeResult() {
        return this.prizeResult;
    }

    /**
     * 评语
     */
    public String getRemark() {
        return this.remark;
    }

    /**
     * 投稿时间
     */
    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public Boolean getDeleted() {
        return this.deleted;
    }

    public Integer getView() {
        return this.view;
    }

    public Integer getLikes() {
        return this.likes;
    }

    /**
     * 浏览显示量
     */
    public Integer getViewDisplay() {
        return this.viewDisplay;
    }

    /**
     * 点赞显示量
     */
    public Integer getLikeDisplay() {
        return this.likeDisplay;
    }

    public Integer getCommentCount() {
        return this.commentCount;
    }

    public Long getNextId() {
        return this.nextId;
    }

    public Long getFormId() {
        return this.formId;
    }

    public Long getPreId() {
        return this.preId;
    }

    public String getUsername() {
        return this.username;
    }

    public String getMobile() {
        return this.mobile;
    }

    public List<FormFieldBo> getAnswers() {
        return this.answers;
    }

    /**
     * 作品投稿大赛的名称
     */
    public String getQuestionTitle() {
        return this.questionTitle;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setQuestionnaireId(final Integer questionnaireId) {
        this.questionnaireId = questionnaireId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    /**
     * 作品名称
     */
    public void setTitle(final String title) {
        this.title = title;
    }

    /**
     * 作品封面
     */
    public void setThumbImg(final String thumbImg) {
        this.thumbImg = thumbImg;
    }

    /**
     * 作品类型 1-单图 2-组图 3-视频
     */
    public void setType(final Integer type) {
        this.type = type;
    }

    /**
     * 投稿作品地址
     */
    public void setWorks(final String works) {
        this.works = works;
    }

    /**
     * 作品数量
     */
    public void setWorksCount(final Integer worksCount) {
        this.worksCount = worksCount;
    }

    /**
     * 审核状态 -1 初审未通过 0-待初审 1-初审通过 2-已获奖
     */
    public void setAuditStatus(final Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    /**
     * 获奖
     */
    public void setPrizeResult(final String prizeResult) {
        this.prizeResult = prizeResult;
    }

    /**
     * 评语
     */
    public void setRemark(final String remark) {
        this.remark = remark;
    }

    /**
     * 投稿时间
     */
    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    public void setView(final Integer view) {
        this.view = view;
    }

    public void setLikes(final Integer likes) {
        this.likes = likes;
    }

    /**
     * 浏览显示量
     */
    public void setViewDisplay(final Integer viewDisplay) {
        this.viewDisplay = viewDisplay;
    }

    /**
     * 点赞显示量
     */
    public void setLikeDisplay(final Integer likeDisplay) {
        this.likeDisplay = likeDisplay;
    }

    public void setCommentCount(final Integer commentCount) {
        this.commentCount = commentCount;
    }

    public void setNextId(final Long nextId) {
        this.nextId = nextId;
    }

    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    public void setPreId(final Long preId) {
        this.preId = preId;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setAnswers(final List<FormFieldBo> answers) {
        this.answers = answers;
    }

    /**
     * 作品投稿大赛的名称
     */
    public void setQuestionTitle(final String questionTitle) {
        this.questionTitle = questionTitle;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyWorksCommission)) return false;
        final XhyWorksCommission other = (XhyWorksCommission) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$questionnaireId = this.getQuestionnaireId();
        final Object other$questionnaireId = other.getQuestionnaireId();
        if (this$questionnaireId == null ? other$questionnaireId != null : !this$questionnaireId.equals(other$questionnaireId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$worksCount = this.getWorksCount();
        final Object other$worksCount = other.getWorksCount();
        if (this$worksCount == null ? other$worksCount != null : !this$worksCount.equals(other$worksCount)) return false;
        final Object this$auditStatus = this.getAuditStatus();
        final Object other$auditStatus = other.getAuditStatus();
        if (this$auditStatus == null ? other$auditStatus != null : !this$auditStatus.equals(other$auditStatus)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$view = this.getView();
        final Object other$view = other.getView();
        if (this$view == null ? other$view != null : !this$view.equals(other$view)) return false;
        final Object this$likes = this.getLikes();
        final Object other$likes = other.getLikes();
        if (this$likes == null ? other$likes != null : !this$likes.equals(other$likes)) return false;
        final Object this$viewDisplay = this.getViewDisplay();
        final Object other$viewDisplay = other.getViewDisplay();
        if (this$viewDisplay == null ? other$viewDisplay != null : !this$viewDisplay.equals(other$viewDisplay)) return false;
        final Object this$likeDisplay = this.getLikeDisplay();
        final Object other$likeDisplay = other.getLikeDisplay();
        if (this$likeDisplay == null ? other$likeDisplay != null : !this$likeDisplay.equals(other$likeDisplay)) return false;
        final Object this$commentCount = this.getCommentCount();
        final Object other$commentCount = other.getCommentCount();
        if (this$commentCount == null ? other$commentCount != null : !this$commentCount.equals(other$commentCount)) return false;
        final Object this$nextId = this.getNextId();
        final Object other$nextId = other.getNextId();
        if (this$nextId == null ? other$nextId != null : !this$nextId.equals(other$nextId)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$preId = this.getPreId();
        final Object other$preId = other.getPreId();
        if (this$preId == null ? other$preId != null : !this$preId.equals(other$preId)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$thumbImg = this.getThumbImg();
        final Object other$thumbImg = other.getThumbImg();
        if (this$thumbImg == null ? other$thumbImg != null : !this$thumbImg.equals(other$thumbImg)) return false;
        final Object this$works = this.getWorks();
        final Object other$works = other.getWorks();
        if (this$works == null ? other$works != null : !this$works.equals(other$works)) return false;
        final Object this$prizeResult = this.getPrizeResult();
        final Object other$prizeResult = other.getPrizeResult();
        if (this$prizeResult == null ? other$prizeResult != null : !this$prizeResult.equals(other$prizeResult)) return false;
        final Object this$remark = this.getRemark();
        final Object other$remark = other.getRemark();
        if (this$remark == null ? other$remark != null : !this$remark.equals(other$remark)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$answers = this.getAnswers();
        final Object other$answers = other.getAnswers();
        if (this$answers == null ? other$answers != null : !this$answers.equals(other$answers)) return false;
        final Object this$questionTitle = this.getQuestionTitle();
        final Object other$questionTitle = other.getQuestionTitle();
        if (this$questionTitle == null ? other$questionTitle != null : !this$questionTitle.equals(other$questionTitle)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyWorksCommission;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $questionnaireId = this.getQuestionnaireId();
        result = result * PRIME + ($questionnaireId == null ? 43 : $questionnaireId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $worksCount = this.getWorksCount();
        result = result * PRIME + ($worksCount == null ? 43 : $worksCount.hashCode());
        final Object $auditStatus = this.getAuditStatus();
        result = result * PRIME + ($auditStatus == null ? 43 : $auditStatus.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $view = this.getView();
        result = result * PRIME + ($view == null ? 43 : $view.hashCode());
        final Object $likes = this.getLikes();
        result = result * PRIME + ($likes == null ? 43 : $likes.hashCode());
        final Object $viewDisplay = this.getViewDisplay();
        result = result * PRIME + ($viewDisplay == null ? 43 : $viewDisplay.hashCode());
        final Object $likeDisplay = this.getLikeDisplay();
        result = result * PRIME + ($likeDisplay == null ? 43 : $likeDisplay.hashCode());
        final Object $commentCount = this.getCommentCount();
        result = result * PRIME + ($commentCount == null ? 43 : $commentCount.hashCode());
        final Object $nextId = this.getNextId();
        result = result * PRIME + ($nextId == null ? 43 : $nextId.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $preId = this.getPreId();
        result = result * PRIME + ($preId == null ? 43 : $preId.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $thumbImg = this.getThumbImg();
        result = result * PRIME + ($thumbImg == null ? 43 : $thumbImg.hashCode());
        final Object $works = this.getWorks();
        result = result * PRIME + ($works == null ? 43 : $works.hashCode());
        final Object $prizeResult = this.getPrizeResult();
        result = result * PRIME + ($prizeResult == null ? 43 : $prizeResult.hashCode());
        final Object $remark = this.getRemark();
        result = result * PRIME + ($remark == null ? 43 : $remark.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $answers = this.getAnswers();
        result = result * PRIME + ($answers == null ? 43 : $answers.hashCode());
        final Object $questionTitle = this.getQuestionTitle();
        result = result * PRIME + ($questionTitle == null ? 43 : $questionTitle.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyWorksCommission(id=" + this.getId() + ", shId=" + this.getShId() + ", questionnaireId=" + this.getQuestionnaireId() + ", userId=" + this.getUserId() + ", title=" + this.getTitle() + ", thumbImg=" + this.getThumbImg() + ", type=" + this.getType() + ", works=" + this.getWorks() + ", worksCount=" + this.getWorksCount() + ", auditStatus=" + this.getAuditStatus() + ", prizeResult=" + this.getPrizeResult() + ", remark=" + this.getRemark() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", view=" + this.getView() + ", likes=" + this.getLikes() + ", viewDisplay=" + this.getViewDisplay() + ", likeDisplay=" + this.getLikeDisplay() + ", commentCount=" + this.getCommentCount() + ", nextId=" + this.getNextId() + ", formId=" + this.getFormId() + ", preId=" + this.getPreId() + ", username=" + this.getUsername() + ", mobile=" + this.getMobile() + ", answers=" + this.getAnswers() + ", questionTitle=" + this.getQuestionTitle() + ")";
    }
}
