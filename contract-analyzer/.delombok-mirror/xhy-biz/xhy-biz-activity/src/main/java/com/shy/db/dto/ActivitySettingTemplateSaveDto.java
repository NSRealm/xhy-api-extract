package com.shy.db.dto;

import com.alibaba.fastjson.JSONObject;
import javax.validation.constraints.NotNull;

public class ActivitySettingTemplateSaveDto {
    /**
     * 登录协会 id，由服务端覆盖
     */
    private Integer shId;
    @NotNull(message = "settings不能为空")
    private JSONObject settings;

    public ActivitySettingTemplateSaveDto() {
    }

    /**
     * 登录协会 id，由服务端覆盖
     */
    public Integer getShId() {
        return this.shId;
    }

    public JSONObject getSettings() {
        return this.settings;
    }

    /**
     * 登录协会 id，由服务端覆盖
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setSettings(final JSONObject settings) {
        this.settings = settings;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ActivitySettingTemplateSaveDto)) return false;
        final ActivitySettingTemplateSaveDto other = (ActivitySettingTemplateSaveDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$settings = this.getSettings();
        final Object other$settings = other.getSettings();
        if (this$settings == null ? other$settings != null : !this$settings.equals(other$settings)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ActivitySettingTemplateSaveDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $settings = this.getSettings();
        result = result * PRIME + ($settings == null ? 43 : $settings.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ActivitySettingTemplateSaveDto(shId=" + this.getShId() + ", settings=" + this.getSettings() + ")";
    }
}
