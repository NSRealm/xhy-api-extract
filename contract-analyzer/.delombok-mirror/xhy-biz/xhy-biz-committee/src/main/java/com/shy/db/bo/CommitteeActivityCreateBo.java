package com.shy.db.bo;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

/**
 * 创建活动入参（POST /admin/committeeActivity/activityCreate，JSON body）：
 * 管理员在两步草稿弹窗里确认/修改后的活动字段 + 台账记录 id。
 * <p>
 * 必填口径与 console「活动管理 → 新增活动」一致（`chamberActivityEdit.save()`）：
 * 活动分类、标题、类型、活动起止、举办地点必填；选「报名」时报名起止必填且与活动时间有先后关系。
 * 分类用逗号分隔的 id 串（与 console 的 `classificationId` 同口径），后端校验每个 id 属于本租户活动分类字典。
 */
public class CommitteeActivityCreateBo implements Serializable {
    /**
     * 台账记录id（xhy_committee_activity.id）：要关联到哪条申请
     */
    @NotNull(message = "活动记录不能为空！")
    private Long activityId;
    /**
     * 活动名称
     */
    @NotBlank(message = "请输入活动标题！")
    private String title;
    /**
     * 活动类别（ActivityTypeEnum；台账创建不支持考级=2）
     */
    @NotNull(message = "活动类型不能为空！")
    private Integer activityType;
    /**
     * 活动分类id（本租户「活动分类」字典，逗号分隔，至少一个）
     */
    @NotBlank(message = "请选择活动分类！")
    private String classificationId;
    /**
     * 活动开始时间
     */
    @NotNull(message = "请选择活动开始时间！")
    private Date activityStartTime;
    /**
     * 活动结束时间
     */
    @NotNull(message = "请选择活动结束时间！")
    private Date activityEndTime;
    /**
     * 活动地址
     */
    @NotBlank(message = "请输入活动举办地点！")
    private String activityAddress;
    /**
     * 报名方式：1 需要报名 / 0 不用报名（默认 1）
     */
    private Integer needRegistration;
    /**
     * 签到方式：0 不签到 / 1 现场签到 / 2 跳转（默认 1）
     */
    private Integer needSign;
    /**
     * 报名开始时间（needRegistration=1 时必填）
     */
    private Date registrationBeginsTime;
    /**
     * 报名结束时间（needRegistration=1 时必填）
     */
    private Date registrationEndTime;
    /**
     * 报名人数上限（选填，正整数且 ≤30000）
     */
    private Integer registrationNum;
    /**
     * 参与对象（选填）
     */
    private String participants;
    /**
     * 活动介绍（选填，写入活动 article；表单有方案说明时由前端带原文过来）
     */
    private String article;
    private static final long serialVersionUID = 1L;

    public CommitteeActivityCreateBo() {
    }

    /**
     * 台账记录id（xhy_committee_activity.id）：要关联到哪条申请
     */
    public Long getActivityId() {
        return this.activityId;
    }

    /**
     * 活动名称
     */
    public String getTitle() {
        return this.title;
    }

    /**
     * 活动类别（ActivityTypeEnum；台账创建不支持考级=2）
     */
    public Integer getActivityType() {
        return this.activityType;
    }

    /**
     * 活动分类id（本租户「活动分类」字典，逗号分隔，至少一个）
     */
    public String getClassificationId() {
        return this.classificationId;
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
     * 报名方式：1 需要报名 / 0 不用报名（默认 1）
     */
    public Integer getNeedRegistration() {
        return this.needRegistration;
    }

    /**
     * 签到方式：0 不签到 / 1 现场签到 / 2 跳转（默认 1）
     */
    public Integer getNeedSign() {
        return this.needSign;
    }

    /**
     * 报名开始时间（needRegistration=1 时必填）
     */
    public Date getRegistrationBeginsTime() {
        return this.registrationBeginsTime;
    }

    /**
     * 报名结束时间（needRegistration=1 时必填）
     */
    public Date getRegistrationEndTime() {
        return this.registrationEndTime;
    }

    /**
     * 报名人数上限（选填，正整数且 ≤30000）
     */
    public Integer getRegistrationNum() {
        return this.registrationNum;
    }

    /**
     * 参与对象（选填）
     */
    public String getParticipants() {
        return this.participants;
    }

    /**
     * 活动介绍（选填，写入活动 article；表单有方案说明时由前端带原文过来）
     */
    public String getArticle() {
        return this.article;
    }

    /**
     * 台账记录id（xhy_committee_activity.id）：要关联到哪条申请
     */
    public void setActivityId(final Long activityId) {
        this.activityId = activityId;
    }

    /**
     * 活动名称
     */
    public void setTitle(final String title) {
        this.title = title;
    }

    /**
     * 活动类别（ActivityTypeEnum；台账创建不支持考级=2）
     */
    public void setActivityType(final Integer activityType) {
        this.activityType = activityType;
    }

    /**
     * 活动分类id（本租户「活动分类」字典，逗号分隔，至少一个）
     */
    public void setClassificationId(final String classificationId) {
        this.classificationId = classificationId;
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
     * 报名方式：1 需要报名 / 0 不用报名（默认 1）
     */
    public void setNeedRegistration(final Integer needRegistration) {
        this.needRegistration = needRegistration;
    }

    /**
     * 签到方式：0 不签到 / 1 现场签到 / 2 跳转（默认 1）
     */
    public void setNeedSign(final Integer needSign) {
        this.needSign = needSign;
    }

    /**
     * 报名开始时间（needRegistration=1 时必填）
     */
    public void setRegistrationBeginsTime(final Date registrationBeginsTime) {
        this.registrationBeginsTime = registrationBeginsTime;
    }

    /**
     * 报名结束时间（needRegistration=1 时必填）
     */
    public void setRegistrationEndTime(final Date registrationEndTime) {
        this.registrationEndTime = registrationEndTime;
    }

    /**
     * 报名人数上限（选填，正整数且 ≤30000）
     */
    public void setRegistrationNum(final Integer registrationNum) {
        this.registrationNum = registrationNum;
    }

    /**
     * 参与对象（选填）
     */
    public void setParticipants(final String participants) {
        this.participants = participants;
    }

    /**
     * 活动介绍（选填，写入活动 article；表单有方案说明时由前端带原文过来）
     */
    public void setArticle(final String article) {
        this.article = article;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CommitteeActivityCreateBo)) return false;
        final CommitteeActivityCreateBo other = (CommitteeActivityCreateBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$activityId = this.getActivityId();
        final Object other$activityId = other.getActivityId();
        if (this$activityId == null ? other$activityId != null : !this$activityId.equals(other$activityId)) return false;
        final Object this$activityType = this.getActivityType();
        final Object other$activityType = other.getActivityType();
        if (this$activityType == null ? other$activityType != null : !this$activityType.equals(other$activityType)) return false;
        final Object this$needRegistration = this.getNeedRegistration();
        final Object other$needRegistration = other.getNeedRegistration();
        if (this$needRegistration == null ? other$needRegistration != null : !this$needRegistration.equals(other$needRegistration)) return false;
        final Object this$needSign = this.getNeedSign();
        final Object other$needSign = other.getNeedSign();
        if (this$needSign == null ? other$needSign != null : !this$needSign.equals(other$needSign)) return false;
        final Object this$registrationNum = this.getRegistrationNum();
        final Object other$registrationNum = other.getRegistrationNum();
        if (this$registrationNum == null ? other$registrationNum != null : !this$registrationNum.equals(other$registrationNum)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$classificationId = this.getClassificationId();
        final Object other$classificationId = other.getClassificationId();
        if (this$classificationId == null ? other$classificationId != null : !this$classificationId.equals(other$classificationId)) return false;
        final Object this$activityStartTime = this.getActivityStartTime();
        final Object other$activityStartTime = other.getActivityStartTime();
        if (this$activityStartTime == null ? other$activityStartTime != null : !this$activityStartTime.equals(other$activityStartTime)) return false;
        final Object this$activityEndTime = this.getActivityEndTime();
        final Object other$activityEndTime = other.getActivityEndTime();
        if (this$activityEndTime == null ? other$activityEndTime != null : !this$activityEndTime.equals(other$activityEndTime)) return false;
        final Object this$activityAddress = this.getActivityAddress();
        final Object other$activityAddress = other.getActivityAddress();
        if (this$activityAddress == null ? other$activityAddress != null : !this$activityAddress.equals(other$activityAddress)) return false;
        final Object this$registrationBeginsTime = this.getRegistrationBeginsTime();
        final Object other$registrationBeginsTime = other.getRegistrationBeginsTime();
        if (this$registrationBeginsTime == null ? other$registrationBeginsTime != null : !this$registrationBeginsTime.equals(other$registrationBeginsTime)) return false;
        final Object this$registrationEndTime = this.getRegistrationEndTime();
        final Object other$registrationEndTime = other.getRegistrationEndTime();
        if (this$registrationEndTime == null ? other$registrationEndTime != null : !this$registrationEndTime.equals(other$registrationEndTime)) return false;
        final Object this$participants = this.getParticipants();
        final Object other$participants = other.getParticipants();
        if (this$participants == null ? other$participants != null : !this$participants.equals(other$participants)) return false;
        final Object this$article = this.getArticle();
        final Object other$article = other.getArticle();
        if (this$article == null ? other$article != null : !this$article.equals(other$article)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CommitteeActivityCreateBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $activityId = this.getActivityId();
        result = result * PRIME + ($activityId == null ? 43 : $activityId.hashCode());
        final Object $activityType = this.getActivityType();
        result = result * PRIME + ($activityType == null ? 43 : $activityType.hashCode());
        final Object $needRegistration = this.getNeedRegistration();
        result = result * PRIME + ($needRegistration == null ? 43 : $needRegistration.hashCode());
        final Object $needSign = this.getNeedSign();
        result = result * PRIME + ($needSign == null ? 43 : $needSign.hashCode());
        final Object $registrationNum = this.getRegistrationNum();
        result = result * PRIME + ($registrationNum == null ? 43 : $registrationNum.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $classificationId = this.getClassificationId();
        result = result * PRIME + ($classificationId == null ? 43 : $classificationId.hashCode());
        final Object $activityStartTime = this.getActivityStartTime();
        result = result * PRIME + ($activityStartTime == null ? 43 : $activityStartTime.hashCode());
        final Object $activityEndTime = this.getActivityEndTime();
        result = result * PRIME + ($activityEndTime == null ? 43 : $activityEndTime.hashCode());
        final Object $activityAddress = this.getActivityAddress();
        result = result * PRIME + ($activityAddress == null ? 43 : $activityAddress.hashCode());
        final Object $registrationBeginsTime = this.getRegistrationBeginsTime();
        result = result * PRIME + ($registrationBeginsTime == null ? 43 : $registrationBeginsTime.hashCode());
        final Object $registrationEndTime = this.getRegistrationEndTime();
        result = result * PRIME + ($registrationEndTime == null ? 43 : $registrationEndTime.hashCode());
        final Object $participants = this.getParticipants();
        result = result * PRIME + ($participants == null ? 43 : $participants.hashCode());
        final Object $article = this.getArticle();
        result = result * PRIME + ($article == null ? 43 : $article.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CommitteeActivityCreateBo(activityId=" + this.getActivityId() + ", title=" + this.getTitle() + ", activityType=" + this.getActivityType() + ", classificationId=" + this.getClassificationId() + ", activityStartTime=" + this.getActivityStartTime() + ", activityEndTime=" + this.getActivityEndTime() + ", activityAddress=" + this.getActivityAddress() + ", needRegistration=" + this.getNeedRegistration() + ", needSign=" + this.getNeedSign() + ", registrationBeginsTime=" + this.getRegistrationBeginsTime() + ", registrationEndTime=" + this.getRegistrationEndTime() + ", registrationNum=" + this.getRegistrationNum() + ", participants=" + this.getParticipants() + ", article=" + this.getArticle() + ")";
    }
}
