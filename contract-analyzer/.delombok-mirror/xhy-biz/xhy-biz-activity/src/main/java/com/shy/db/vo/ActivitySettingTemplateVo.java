package com.shy.db.vo;

import com.alibaba.fastjson.JSONObject;
import java.util.Date;

public class ActivitySettingTemplateVo {
    private Integer id;
    private String name;
    private Integer belongType;
    private Integer activityType;
    private Long formId;
    private JSONObject settings;
    private Integer sourceActivityId;
    private Date updateTime;

    public ActivitySettingTemplateVo() {
    }

    public Integer getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }

    public Integer getBelongType() {
        return this.belongType;
    }

    public Integer getActivityType() {
        return this.activityType;
    }

    public Long getFormId() {
        return this.formId;
    }

    public JSONObject getSettings() {
        return this.settings;
    }

    public Integer getSourceActivityId() {
        return this.sourceActivityId;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setName(final String name) {
        this.name = name;
    }

    public void setBelongType(final Integer belongType) {
        this.belongType = belongType;
    }

    public void setActivityType(final Integer activityType) {
        this.activityType = activityType;
    }

    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    public void setSettings(final JSONObject settings) {
        this.settings = settings;
    }

    public void setSourceActivityId(final Integer sourceActivityId) {
        this.sourceActivityId = sourceActivityId;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ActivitySettingTemplateVo)) return false;
        final ActivitySettingTemplateVo other = (ActivitySettingTemplateVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$belongType = this.getBelongType();
        final Object other$belongType = other.getBelongType();
        if (this$belongType == null ? other$belongType != null : !this$belongType.equals(other$belongType)) return false;
        final Object this$activityType = this.getActivityType();
        final Object other$activityType = other.getActivityType();
        if (this$activityType == null ? other$activityType != null : !this$activityType.equals(other$activityType)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$sourceActivityId = this.getSourceActivityId();
        final Object other$sourceActivityId = other.getSourceActivityId();
        if (this$sourceActivityId == null ? other$sourceActivityId != null : !this$sourceActivityId.equals(other$sourceActivityId)) return false;
        final Object this$name = this.getName();
        final Object other$name = other.getName();
        if (this$name == null ? other$name != null : !this$name.equals(other$name)) return false;
        final Object this$settings = this.getSettings();
        final Object other$settings = other.getSettings();
        if (this$settings == null ? other$settings != null : !this$settings.equals(other$settings)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ActivitySettingTemplateVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $belongType = this.getBelongType();
        result = result * PRIME + ($belongType == null ? 43 : $belongType.hashCode());
        final Object $activityType = this.getActivityType();
        result = result * PRIME + ($activityType == null ? 43 : $activityType.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $sourceActivityId = this.getSourceActivityId();
        result = result * PRIME + ($sourceActivityId == null ? 43 : $sourceActivityId.hashCode());
        final Object $name = this.getName();
        result = result * PRIME + ($name == null ? 43 : $name.hashCode());
        final Object $settings = this.getSettings();
        result = result * PRIME + ($settings == null ? 43 : $settings.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ActivitySettingTemplateVo(id=" + this.getId() + ", name=" + this.getName() + ", belongType=" + this.getBelongType() + ", activityType=" + this.getActivityType() + ", formId=" + this.getFormId() + ", settings=" + this.getSettings() + ", sourceActivityId=" + this.getSourceActivityId() + ", updateTime=" + this.getUpdateTime() + ")";
    }
}
