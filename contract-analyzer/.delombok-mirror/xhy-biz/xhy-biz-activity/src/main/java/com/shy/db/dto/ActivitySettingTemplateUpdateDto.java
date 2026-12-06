package com.shy.db.dto;

import javax.validation.constraints.NotNull;

public class ActivitySettingTemplateUpdateDto {
    /**
     * 登录协会 id，由服务端覆盖
     */
    private Integer shId;
    private String name;
    /**
     * 仅总会可改：1总会 2分支机构
     */
    private Integer belongType;

    public ActivitySettingTemplateUpdateDto() {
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

    /**
     * 仅总会可改：1总会 2分支机构
     */
    public Integer getBelongType() {
        return this.belongType;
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

    /**
     * 仅总会可改：1总会 2分支机构
     */
    public void setBelongType(final Integer belongType) {
        this.belongType = belongType;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ActivitySettingTemplateUpdateDto)) return false;
        final ActivitySettingTemplateUpdateDto other = (ActivitySettingTemplateUpdateDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$belongType = this.getBelongType();
        final Object other$belongType = other.getBelongType();
        if (this$belongType == null ? other$belongType != null : !this$belongType.equals(other$belongType)) return false;
        final Object this$name = this.getName();
        final Object other$name = other.getName();
        if (this$name == null ? other$name != null : !this$name.equals(other$name)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ActivitySettingTemplateUpdateDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $belongType = this.getBelongType();
        result = result * PRIME + ($belongType == null ? 43 : $belongType.hashCode());
        final Object $name = this.getName();
        result = result * PRIME + ($name == null ? 43 : $name.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ActivitySettingTemplateUpdateDto(shId=" + this.getShId() + ", name=" + this.getName() + ", belongType=" + this.getBelongType() + ")";
    }
}
