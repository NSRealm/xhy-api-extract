package com.shy.db.vo;

import java.io.Serializable;
import java.util.Date;

/**
 * 活动草稿出参（POST /admin/committeeActivity/activityDraft）：由 AI 依据申请阶段表单答案生成的活动主体字段。
 * 只返回给前端创建页预填，**不落库**。
 * <p>
 * 与 {@code xhy_activity} 的对应：title→活动名称、activityType→活动类别（ActivityTypeEnum 1-6）、
 * activityStartTime/activityEndTime→活动起止、activityAddress→活动地址、participants→参与对象、
 * article→活动介绍（表单有「活动方案说明」时 xhy 侧会用原文覆盖）、registrationNum→人数上限。
 */
public class CommitteeActivityDraftVo implements Serializable {
    /**
     * 活动名称（建议值，管理员可改）
     */
    private String title;
    /**
     * 活动类别（ActivityTypeEnum：1现场 3抽签 4赛事 5棋类 6线下培训；不含考级）
     */
    private Integer activityType;
    /**
     * 建议的活动分类id（来自本租户「活动分类」字典；模型只能从候选里选，选不出时为 null）
     */
    private Integer classificationId;
    /**
     * 建议的活动分类名称（按 id 反查字典得到，仅展示用）
     */
    private String classificationName;
    /**
     * 活动开始时间
     */
    private Date activityStartTime;
    /**
     * 活动结束时间
     */
    private Date activityEndTime;
    /**
     * 活动地址
     */
    private String activityAddress;
    /**
     * 参与对象（从表单「参与对象/预计规模」等信息提取，可空）
     */
    private String participants;
    /**
     * 活动介绍（表单有「活动方案说明」时为其原文，否则为 AI 起草文本；管理员可改）
     */
    private String article;
    /**
     * 建议的报名人数上限（来自表单「预计规模」；非法/缺失为空）
     */
    private Integer registrationNum;
    private static final long serialVersionUID = 1L;

    public CommitteeActivityDraftVo() {
    }

    /**
     * 活动名称（建议值，管理员可改）
     */
    public String getTitle() {
        return this.title;
    }

    /**
     * 活动类别（ActivityTypeEnum：1现场 3抽签 4赛事 5棋类 6线下培训；不含考级）
     */
    public Integer getActivityType() {
        return this.activityType;
    }

    /**
     * 建议的活动分类id（来自本租户「活动分类」字典；模型只能从候选里选，选不出时为 null）
     */
    public Integer getClassificationId() {
        return this.classificationId;
    }

    /**
     * 建议的活动分类名称（按 id 反查字典得到，仅展示用）
     */
    public String getClassificationName() {
        return this.classificationName;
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
     * 参与对象（从表单「参与对象/预计规模」等信息提取，可空）
     */
    public String getParticipants() {
        return this.participants;
    }

    /**
     * 活动介绍（表单有「活动方案说明」时为其原文，否则为 AI 起草文本；管理员可改）
     */
    public String getArticle() {
        return this.article;
    }

    /**
     * 建议的报名人数上限（来自表单「预计规模」；非法/缺失为空）
     */
    public Integer getRegistrationNum() {
        return this.registrationNum;
    }

    /**
     * 活动名称（建议值，管理员可改）
     */
    public void setTitle(final String title) {
        this.title = title;
    }

    /**
     * 活动类别（ActivityTypeEnum：1现场 3抽签 4赛事 5棋类 6线下培训；不含考级）
     */
    public void setActivityType(final Integer activityType) {
        this.activityType = activityType;
    }

    /**
     * 建议的活动分类id（来自本租户「活动分类」字典；模型只能从候选里选，选不出时为 null）
     */
    public void setClassificationId(final Integer classificationId) {
        this.classificationId = classificationId;
    }

    /**
     * 建议的活动分类名称（按 id 反查字典得到，仅展示用）
     */
    public void setClassificationName(final String classificationName) {
        this.classificationName = classificationName;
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
     * 参与对象（从表单「参与对象/预计规模」等信息提取，可空）
     */
    public void setParticipants(final String participants) {
        this.participants = participants;
    }

    /**
     * 活动介绍（表单有「活动方案说明」时为其原文，否则为 AI 起草文本；管理员可改）
     */
    public void setArticle(final String article) {
        this.article = article;
    }

    /**
     * 建议的报名人数上限（来自表单「预计规模」；非法/缺失为空）
     */
    public void setRegistrationNum(final Integer registrationNum) {
        this.registrationNum = registrationNum;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CommitteeActivityDraftVo)) return false;
        final CommitteeActivityDraftVo other = (CommitteeActivityDraftVo) o;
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
        final Object this$classificationName = this.getClassificationName();
        final Object other$classificationName = other.getClassificationName();
        if (this$classificationName == null ? other$classificationName != null : !this$classificationName.equals(other$classificationName)) return false;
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
        return other instanceof CommitteeActivityDraftVo;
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
        final Object $classificationName = this.getClassificationName();
        result = result * PRIME + ($classificationName == null ? 43 : $classificationName.hashCode());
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
        return "CommitteeActivityDraftVo(title=" + this.getTitle() + ", activityType=" + this.getActivityType() + ", classificationId=" + this.getClassificationId() + ", classificationName=" + this.getClassificationName() + ", activityStartTime=" + this.getActivityStartTime() + ", activityEndTime=" + this.getActivityEndTime() + ", activityAddress=" + this.getActivityAddress() + ", participants=" + this.getParticipants() + ", article=" + this.getArticle() + ", registrationNum=" + this.getRegistrationNum() + ")";
    }
}
