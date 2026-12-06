package com.shy.db.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

public class ActivitySettingTemplateAddDto {
    /**
     * 登录协会 id，由服务端覆盖
     */
    private Integer shId;
    @NotBlank(message = "模板名称不能为空")
    private String name;
    @NotNull(message = "所属不能为空")
    private Integer belongType;
    @NotNull(message = "活动类别不能为空")
    private Integer activityType;
    /**
     * 可选，从该活动复制设置和表单
     */
    private Integer sourceActivityId;

    public ActivitySettingTemplateAddDto() {
    }

    /**
     * 登录协会 id，由服务端覆盖
     */
    public Integer getShId() {
        return this.shId;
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

    /**
     * 可选，从该活动复制设置和表单
     */
    public Integer getSourceActivityId() {
        return this.sourceActivityId;
    }

    /**
     * 登录协会 id，由服务端覆盖
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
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

    /**
     * 可选，从该活动复制设置和表单
     */
    public void setSourceActivityId(final Integer sourceActivityId) {
        this.sourceActivityId = sourceActivityId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ActivitySettingTemplateAddDto)) return false;
        final ActivitySettingTemplateAddDto other = (ActivitySettingTemplateAddDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$belongType = this.getBelongType();
        final Object other$belongType = other.getBelongType();
        if (this$belongType == null ? other$belongType != null : !this$belongType.equals(other$belongType)) return false;
        final Object this$activityType = this.getActivityType();
        final Object other$activityType = other.getActivityType();
        if (this$activityType == null ? other$activityType != null : !this$activityType.equals(other$activityType)) return false;
        final Object this$sourceActivityId = this.getSourceActivityId();
        final Object other$sourceActivityId = other.getSourceActivityId();
        if (this$sourceActivityId == null ? other$sourceActivityId != null : !this$sourceActivityId.equals(other$sourceActivityId)) return false;
        final Object this$name = this.getName();
        final Object other$name = other.getName();
        if (this$name == null ? other$name != null : !this$name.equals(other$name)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ActivitySettingTemplateAddDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $belongType = this.getBelongType();
        result = result * PRIME + ($belongType == null ? 43 : $belongType.hashCode());
        final Object $activityType = this.getActivityType();
        result = result * PRIME + ($activityType == null ? 43 : $activityType.hashCode());
        final Object $sourceActivityId = this.getSourceActivityId();
        result = result * PRIME + ($sourceActivityId == null ? 43 : $sourceActivityId.hashCode());
        final Object $name = this.getName();
        result = result * PRIME + ($name == null ? 43 : $name.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ActivitySettingTemplateAddDto(shId=" + this.getShId() + ", name=" + this.getName() + ", belongType=" + this.getBelongType() + ", activityType=" + this.getActivityType() + ", sourceActivityId=" + this.getSourceActivityId() + ")";
    }
}
