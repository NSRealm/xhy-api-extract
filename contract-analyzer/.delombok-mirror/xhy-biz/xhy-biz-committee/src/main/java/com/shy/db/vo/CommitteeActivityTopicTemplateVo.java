package com.shy.db.vo;

import java.io.Serializable;

/**
 * 台账详情里「所属主题关联的活动模板」摘要（GET /admin/committeeActivity/detail 的 activity.topicSettingTemplate）。
 * <p>
 * 创建活动页据此锁定活动类别、把「报名方式」等由模板决定的项置灰；只给回显需要的字段，
 * 设置快照（含免责声明等富文本）不下发到前台，避免整包读进页面。
 */
public class CommitteeActivityTopicTemplateVo implements Serializable {
    /**
     * 模板id（xhy_activity_setting_template.id）
     */
    private Integer id;
    /**
     * 模板名称
     */
    private String name;
    /**
     * 模板的活动类别：锁定本主题发起活动的活动类别
     */
    private Integer activityType;
    /**
     * 报名方式：1 报名+签到 2 仅报名 3 不用报名（由模板设置快照推导）
     */
    private Integer needRegistration;
    /**
     * 是否需要签到（needRegistration=1 时才有意义）
     */
    private Integer needSign;
    private static final long serialVersionUID = 1L;

    public CommitteeActivityTopicTemplateVo() {
    }

    /**
     * 模板id（xhy_activity_setting_template.id）
     */
    public Integer getId() {
        return this.id;
    }

    /**
     * 模板名称
     */
    public String getName() {
        return this.name;
    }

    /**
     * 模板的活动类别：锁定本主题发起活动的活动类别
     */
    public Integer getActivityType() {
        return this.activityType;
    }

    /**
     * 报名方式：1 报名+签到 2 仅报名 3 不用报名（由模板设置快照推导）
     */
    public Integer getNeedRegistration() {
        return this.needRegistration;
    }

    /**
     * 是否需要签到（needRegistration=1 时才有意义）
     */
    public Integer getNeedSign() {
        return this.needSign;
    }

    /**
     * 模板id（xhy_activity_setting_template.id）
     */
    public void setId(final Integer id) {
        this.id = id;
    }

    /**
     * 模板名称
     */
    public void setName(final String name) {
        this.name = name;
    }

    /**
     * 模板的活动类别：锁定本主题发起活动的活动类别
     */
    public void setActivityType(final Integer activityType) {
        this.activityType = activityType;
    }

    /**
     * 报名方式：1 报名+签到 2 仅报名 3 不用报名（由模板设置快照推导）
     */
    public void setNeedRegistration(final Integer needRegistration) {
        this.needRegistration = needRegistration;
    }

    /**
     * 是否需要签到（needRegistration=1 时才有意义）
     */
    public void setNeedSign(final Integer needSign) {
        this.needSign = needSign;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CommitteeActivityTopicTemplateVo)) return false;
        final CommitteeActivityTopicTemplateVo other = (CommitteeActivityTopicTemplateVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$activityType = this.getActivityType();
        final Object other$activityType = other.getActivityType();
        if (this$activityType == null ? other$activityType != null : !this$activityType.equals(other$activityType)) return false;
        final Object this$needRegistration = this.getNeedRegistration();
        final Object other$needRegistration = other.getNeedRegistration();
        if (this$needRegistration == null ? other$needRegistration != null : !this$needRegistration.equals(other$needRegistration)) return false;
        final Object this$needSign = this.getNeedSign();
        final Object other$needSign = other.getNeedSign();
        if (this$needSign == null ? other$needSign != null : !this$needSign.equals(other$needSign)) return false;
        final Object this$name = this.getName();
        final Object other$name = other.getName();
        if (this$name == null ? other$name != null : !this$name.equals(other$name)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CommitteeActivityTopicTemplateVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $activityType = this.getActivityType();
        result = result * PRIME + ($activityType == null ? 43 : $activityType.hashCode());
        final Object $needRegistration = this.getNeedRegistration();
        result = result * PRIME + ($needRegistration == null ? 43 : $needRegistration.hashCode());
        final Object $needSign = this.getNeedSign();
        result = result * PRIME + ($needSign == null ? 43 : $needSign.hashCode());
        final Object $name = this.getName();
        result = result * PRIME + ($name == null ? 43 : $name.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CommitteeActivityTopicTemplateVo(id=" + this.getId() + ", name=" + this.getName() + ", activityType=" + this.getActivityType() + ", needRegistration=" + this.getNeedRegistration() + ", needSign=" + this.getNeedSign() + ")";
    }
}
