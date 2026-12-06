package com.shy.db.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.io.Serializable;

/**
 * AI 活动草稿响应体（xhy-ai-agent {@code /aiAgent/internal/activityDraft} 出参）。
 * <p>
 * 用对象接收而不是 Map：字段名与类型在编译期可见，避免在业务代码里用字符串 key 取值；
 * 时间按 {@code yyyy-MM-dd HH:mm:ss} 字符串接收，由业务层解析（模型直接产时间戳不可靠）。
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class CommitteeActivityDraftDto implements Serializable {
    /**
     * 活动名称（建议值）
     */
    private String title;
    /**
     * 活动类别（ActivityTypeEnum；不含考级）
     */
    private Integer activityType;
    /**
     * 建议的活动分类id（本租户活动分类字典）
     */
    private Integer classificationId;
    /**
     * 活动开始时间（yyyy-MM-dd HH:mm:ss）
     */
    private String activityStartTime;
    /**
     * 活动结束时间（yyyy-MM-dd HH:mm:ss）
     */
    private String activityEndTime;
    /**
     * 活动地址
     */
    private String activityAddress;
    /**
     * 参与对象
     */
    private String participants;
    /**
     * 活动介绍（对外口径）
     */
    private String article;
    /**
     * 建议报名人数上限
     */
    private Integer registrationNum;
    private static final long serialVersionUID = 1L;

    public CommitteeActivityDraftDto() {
    }

    /**
     * 活动名称（建议值）
     */
    public String getTitle() {
        return this.title;
    }

    /**
     * 活动类别（ActivityTypeEnum；不含考级）
     */
    public Integer getActivityType() {
        return this.activityType;
    }

    /**
     * 建议的活动分类id（本租户活动分类字典）
     */
    public Integer getClassificationId() {
        return this.classificationId;
    }

    /**
     * 活动开始时间（yyyy-MM-dd HH:mm:ss）
     */
    public String getActivityStartTime() {
        return this.activityStartTime;
    }

    /**
     * 活动结束时间（yyyy-MM-dd HH:mm:ss）
     */
    public String getActivityEndTime() {
        return this.activityEndTime;
    }

    /**
     * 活动地址
     */
    public String getActivityAddress() {
        return this.activityAddress;
    }

    /**
     * 参与对象
     */
    public String getParticipants() {
        return this.participants;
    }

    /**
     * 活动介绍（对外口径）
     */
    public String getArticle() {
        return this.article;
    }

    /**
     * 建议报名人数上限
     */
    public Integer getRegistrationNum() {
        return this.registrationNum;
    }

    /**
     * 活动名称（建议值）
     */
    public void setTitle(final String title) {
        this.title = title;
    }

    /**
     * 活动类别（ActivityTypeEnum；不含考级）
     */
    public void setActivityType(final Integer activityType) {
        this.activityType = activityType;
    }

    /**
     * 建议的活动分类id（本租户活动分类字典）
     */
    public void setClassificationId(final Integer classificationId) {
        this.classificationId = classificationId;
    }

    /**
     * 活动开始时间（yyyy-MM-dd HH:mm:ss）
     */
    public void setActivityStartTime(final String activityStartTime) {
        this.activityStartTime = activityStartTime;
    }

    /**
     * 活动结束时间（yyyy-MM-dd HH:mm:ss）
     */
    public void setActivityEndTime(final String activityEndTime) {
        this.activityEndTime = activityEndTime;
    }

    /**
     * 活动地址
     */
    public void setActivityAddress(final String activityAddress) {
        this.activityAddress = activityAddress;
    }

    /**
     * 参与对象
     */
    public void setParticipants(final String participants) {
        this.participants = participants;
    }

    /**
     * 活动介绍（对外口径）
     */
    public void setArticle(final String article) {
        this.article = article;
    }

    /**
     * 建议报名人数上限
     */
    public void setRegistrationNum(final Integer registrationNum) {
        this.registrationNum = registrationNum;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CommitteeActivityDraftDto)) return false;
        final CommitteeActivityDraftDto other = (CommitteeActivityDraftDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$activityType = this.getActivityType();
        final Object other$activityType = other.getActivityType();
        if (this$activityType == null ? other$activityType != null : !this$activityType.equals(other$activityType)) return false;
        final Object this$classificationId = this.getClassificationId();
        final Object other$classificationId = other.getClassificationId();
        if (this$classificationId == null ? other$classificationId != null : !this$classificationId.equals(other$classificationId)) return false;
        final Object this$registrationNum = this.getRegistrationNum();
        final Object other$registrationNum = other.getRegistrationNum();
        if (this$registrationNum == null ? other$registrationNum != null : !this$registrationNum.equals(other$registrationNum)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$activityStartTime = this.getActivityStartTime();
        final Object other$activityStartTime = other.getActivityStartTime();
        if (this$activityStartTime == null ? other$activityStartTime != null : !this$activityStartTime.equals(other$activityStartTime)) return false;
        final Object this$activityEndTime = this.getActivityEndTime();
        final Object other$activityEndTime = other.getActivityEndTime();
        if (this$activityEndTime == null ? other$activityEndTime != null : !this$activityEndTime.equals(other$activityEndTime)) return false;
        final Object this$activityAddress = this.getActivityAddress();
        final Object other$activityAddress = other.getActivityAddress();
        if (this$activityAddress == null ? other$activityAddress != null : !this$activityAddress.equals(other$activityAddress)) return false;
        final Object this$participants = this.getParticipants();
        final Object other$participants = other.getParticipants();
        if (this$participants == null ? other$participants != null : !this$participants.equals(other$participants)) return false;
        final Object this$article = this.getArticle();
        final Object other$article = other.getArticle();
        if (this$article == null ? other$article != null : !this$article.equals(other$article)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CommitteeActivityDraftDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $activityType = this.getActivityType();
        result = result * PRIME + ($activityType == null ? 43 : $activityType.hashCode());
        final Object $classificationId = this.getClassificationId();
        result = result * PRIME + ($classificationId == null ? 43 : $classificationId.hashCode());
        final Object $registrationNum = this.getRegistrationNum();
        result = result * PRIME + ($registrationNum == null ? 43 : $registrationNum.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $activityStartTime = this.getActivityStartTime();
        result = result * PRIME + ($activityStartTime == null ? 43 : $activityStartTime.hashCode());
        final Object $activityEndTime = this.getActivityEndTime();
        result = result * PRIME + ($activityEndTime == null ? 43 : $activityEndTime.hashCode());
        final Object $activityAddress = this.getActivityAddress();
        result = result * PRIME + ($activityAddress == null ? 43 : $activityAddress.hashCode());
        final Object $participants = this.getParticipants();
        result = result * PRIME + ($participants == null ? 43 : $participants.hashCode());
        final Object $article = this.getArticle();
        result = result * PRIME + ($article == null ? 43 : $article.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CommitteeActivityDraftDto(title=" + this.getTitle() + ", activityType=" + this.getActivityType() + ", classificationId=" + this.getClassificationId() + ", activityStartTime=" + this.getActivityStartTime() + ", activityEndTime=" + this.getActivityEndTime() + ", activityAddress=" + this.getActivityAddress() + ", participants=" + this.getParticipants() + ", article=" + this.getArticle() + ", registrationNum=" + this.getRegistrationNum() + ")";
    }
}
