package com.shy.db.entity;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.shy.common.enums.ArticleTypeEnum;
import com.shy.common.util.ArticleContentUtil;
import org.apache.commons.lang3.StringUtils;
import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`zp_questionnaire_options`")
public class TkQuestionnaireOptions implements Serializable {
    /**
     * 主键
     */
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    /**
     * 商会id
     */
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 题目id
     */
    @Column(name = "`question_id`")
    private Integer questionId;
    /**
     * 选项跳转题目id
     */
    @Column(name = "`jump_question`")
    private String jumpQuestion;
    /**
     * 选项
     */
    @Column(name = "`option`")
    private String option;
    @Column(name = "`thumb_img`")
    private String thumbImg;
    @Column(name = "`content_id`")
    private Long contentId;
    @Column(name = "`content_url`")
    @JsonInclude(JsonInclude.Include.ALWAYS)
    private String contentUrl;
    /**
     * 是否软删除1表示删除
     */
    @Column(name = "`deleted`")
    private Integer deleted;
    @Column(name = "`sort_order`")
    private Integer sortOrder;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`option_type`")
    private Integer optionType;
    @Column(name = "select_count")
    private Integer selectCount;
    @Transient
    private String percentage;
    @Transient
    private Boolean correct;
    @Transient
    private String content;
    @Transient
    private Integer rank;
    @Transient
    private String otherOption;
    private static final long serialVersionUID = 1L;

    public String articleContent() {
        return ArticleContentUtil.getFullContent(contentUrl, getShId(), getContentId(), ArticleTypeEnum.QUESTIONNAIRE_OPTIONS, getUpdateTime());
    }

    public TkQuestionnaireOptions() {
    }

    /**
     * 主键
     */
    public Integer getId() {
        return this.id;
    }

    /**
     * 商会id
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 题目id
     */
    public Integer getQuestionId() {
        return this.questionId;
    }

    /**
     * 选项跳转题目id
     */
    public String getJumpQuestion() {
        return this.jumpQuestion;
    }

    /**
     * 选项
     */
    public String getOption() {
        return this.option;
    }

    public String getThumbImg() {
        return this.thumbImg;
    }

    public Long getContentId() {
        return this.contentId;
    }

    public String getContentUrl() {
        return this.contentUrl;
    }

    /**
     * 是否软删除1表示删除
     */
    public Integer getDeleted() {
        return this.deleted;
    }

    public Integer getSortOrder() {
        return this.sortOrder;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public Integer getOptionType() {
        return this.optionType;
    }

    public Integer getSelectCount() {
        return this.selectCount;
    }

    public String getPercentage() {
        return this.percentage;
    }

    public Boolean getCorrect() {
        return this.correct;
    }

    public String getContent() {
        return this.content;
    }

    public Integer getRank() {
        return this.rank;
    }

    public String getOtherOption() {
        return this.otherOption;
    }

    /**
     * 主键
     */
    public void setId(final Integer id) {
        this.id = id;
    }

    /**
     * 商会id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 题目id
     */
    public void setQuestionId(final Integer questionId) {
        this.questionId = questionId;
    }

    /**
     * 选项跳转题目id
     */
    public void setJumpQuestion(final String jumpQuestion) {
        this.jumpQuestion = jumpQuestion;
    }

    /**
     * 选项
     */
    public void setOption(final String option) {
        this.option = option;
    }

    public void setThumbImg(final String thumbImg) {
        this.thumbImg = thumbImg;
    }

    public void setContentId(final Long contentId) {
        this.contentId = contentId;
    }

    public void setContentUrl(final String contentUrl) {
        this.contentUrl = contentUrl;
    }

    /**
     * 是否软删除1表示删除
     */
    public void setDeleted(final Integer deleted) {
        this.deleted = deleted;
    }

    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setOptionType(final Integer optionType) {
        this.optionType = optionType;
    }

    public void setSelectCount(final Integer selectCount) {
        this.selectCount = selectCount;
    }

    public void setPercentage(final String percentage) {
        this.percentage = percentage;
    }

    public void setCorrect(final Boolean correct) {
        this.correct = correct;
    }

    public void setContent(final String content) {
        this.content = content;
    }

    public void setRank(final Integer rank) {
        this.rank = rank;
    }

    public void setOtherOption(final String otherOption) {
        this.otherOption = otherOption;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof TkQuestionnaireOptions)) return false;
        final TkQuestionnaireOptions other = (TkQuestionnaireOptions) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$questionId = this.getQuestionId();
        final Object other$questionId = other.getQuestionId();
        if (this$questionId == null ? other$questionId != null : !this$questionId.equals(other$questionId)) return false;
        final Object this$contentId = this.getContentId();
        final Object other$contentId = other.getContentId();
        if (this$contentId == null ? other$contentId != null : !this$contentId.equals(other$contentId)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$optionType = this.getOptionType();
        final Object other$optionType = other.getOptionType();
        if (this$optionType == null ? other$optionType != null : !this$optionType.equals(other$optionType)) return false;
        final Object this$selectCount = this.getSelectCount();
        final Object other$selectCount = other.getSelectCount();
        if (this$selectCount == null ? other$selectCount != null : !this$selectCount.equals(other$selectCount)) return false;
        final Object this$correct = this.getCorrect();
        final Object other$correct = other.getCorrect();
        if (this$correct == null ? other$correct != null : !this$correct.equals(other$correct)) return false;
        final Object this$rank = this.getRank();
        final Object other$rank = other.getRank();
        if (this$rank == null ? other$rank != null : !this$rank.equals(other$rank)) return false;
        final Object this$jumpQuestion = this.getJumpQuestion();
        final Object other$jumpQuestion = other.getJumpQuestion();
        if (this$jumpQuestion == null ? other$jumpQuestion != null : !this$jumpQuestion.equals(other$jumpQuestion)) return false;
        final Object this$option = this.getOption();
        final Object other$option = other.getOption();
        if (this$option == null ? other$option != null : !this$option.equals(other$option)) return false;
        final Object this$thumbImg = this.getThumbImg();
        final Object other$thumbImg = other.getThumbImg();
        if (this$thumbImg == null ? other$thumbImg != null : !this$thumbImg.equals(other$thumbImg)) return false;
        final Object this$contentUrl = this.getContentUrl();
        final Object other$contentUrl = other.getContentUrl();
        if (this$contentUrl == null ? other$contentUrl != null : !this$contentUrl.equals(other$contentUrl)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$percentage = this.getPercentage();
        final Object other$percentage = other.getPercentage();
        if (this$percentage == null ? other$percentage != null : !this$percentage.equals(other$percentage)) return false;
        final Object this$content = this.getContent();
        final Object other$content = other.getContent();
        if (this$content == null ? other$content != null : !this$content.equals(other$content)) return false;
        final Object this$otherOption = this.getOtherOption();
        final Object other$otherOption = other.getOtherOption();
        if (this$otherOption == null ? other$otherOption != null : !this$otherOption.equals(other$otherOption)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof TkQuestionnaireOptions;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $questionId = this.getQuestionId();
        result = result * PRIME + ($questionId == null ? 43 : $questionId.hashCode());
        final Object $contentId = this.getContentId();
        result = result * PRIME + ($contentId == null ? 43 : $contentId.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $optionType = this.getOptionType();
        result = result * PRIME + ($optionType == null ? 43 : $optionType.hashCode());
        final Object $selectCount = this.getSelectCount();
        result = result * PRIME + ($selectCount == null ? 43 : $selectCount.hashCode());
        final Object $correct = this.getCorrect();
        result = result * PRIME + ($correct == null ? 43 : $correct.hashCode());
        final Object $rank = this.getRank();
        result = result * PRIME + ($rank == null ? 43 : $rank.hashCode());
        final Object $jumpQuestion = this.getJumpQuestion();
        result = result * PRIME + ($jumpQuestion == null ? 43 : $jumpQuestion.hashCode());
        final Object $option = this.getOption();
        result = result * PRIME + ($option == null ? 43 : $option.hashCode());
        final Object $thumbImg = this.getThumbImg();
        result = result * PRIME + ($thumbImg == null ? 43 : $thumbImg.hashCode());
        final Object $contentUrl = this.getContentUrl();
        result = result * PRIME + ($contentUrl == null ? 43 : $contentUrl.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $percentage = this.getPercentage();
        result = result * PRIME + ($percentage == null ? 43 : $percentage.hashCode());
        final Object $content = this.getContent();
        result = result * PRIME + ($content == null ? 43 : $content.hashCode());
        final Object $otherOption = this.getOtherOption();
        result = result * PRIME + ($otherOption == null ? 43 : $otherOption.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "TkQuestionnaireOptions(id=" + this.getId() + ", shId=" + this.getShId() + ", questionId=" + this.getQuestionId() + ", jumpQuestion=" + this.getJumpQuestion() + ", option=" + this.getOption() + ", thumbImg=" + this.getThumbImg() + ", contentId=" + this.getContentId() + ", contentUrl=" + this.getContentUrl() + ", deleted=" + this.getDeleted() + ", sortOrder=" + this.getSortOrder() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", optionType=" + this.getOptionType() + ", selectCount=" + this.getSelectCount() + ", percentage=" + this.getPercentage() + ", correct=" + this.getCorrect() + ", content=" + this.getContent() + ", rank=" + this.getRank() + ", otherOption=" + this.getOtherOption() + ")";
    }
}
