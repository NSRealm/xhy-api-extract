package com.shy.common.dto;

/**
 * 看板槽位配置
 * 可为默认组件或可配置分析组件
 */
public class DashboardSlotDto {
    /**
     * 槽位标识，如 branchMember、slot_0
     */
    private String slotId;
    /**
     * 类型：default 默认组件, custom 可配置分析组件
     */
    private String type;
    /**
     * 默认组件 key，如 branchMember、memberAge、activity、jobStat、industry、policy、gender
     */
    private String componentKey;
    /**
     * 自定义标题（默认组件可选）
     */
    private String title;
    /**
     * 可配置分析配置，type=custom 时有效
     */
    private CustomAnalysisConfig customConfig;

    public DashboardSlotDto() {
    }

    /**
     * 槽位标识，如 branchMember、slot_0
     */
    public String getSlotId() {
        return this.slotId;
    }

    /**
     * 类型：default 默认组件, custom 可配置分析组件
     */
    public String getType() {
        return this.type;
    }

    /**
     * 默认组件 key，如 branchMember、memberAge、activity、jobStat、industry、policy、gender
     */
    public String getComponentKey() {
        return this.componentKey;
    }

    /**
     * 自定义标题（默认组件可选）
     */
    public String getTitle() {
        return this.title;
    }

    /**
     * 可配置分析配置，type=custom 时有效
     */
    public CustomAnalysisConfig getCustomConfig() {
        return this.customConfig;
    }

    /**
     * 槽位标识，如 branchMember、slot_0
     */
    public void setSlotId(final String slotId) {
        this.slotId = slotId;
    }

    /**
     * 类型：default 默认组件, custom 可配置分析组件
     */
    public void setType(final String type) {
        this.type = type;
    }

    /**
     * 默认组件 key，如 branchMember、memberAge、activity、jobStat、industry、policy、gender
     */
    public void setComponentKey(final String componentKey) {
        this.componentKey = componentKey;
    }

    /**
     * 自定义标题（默认组件可选）
     */
    public void setTitle(final String title) {
        this.title = title;
    }

    /**
     * 可配置分析配置，type=custom 时有效
     */
    public void setCustomConfig(final CustomAnalysisConfig customConfig) {
        this.customConfig = customConfig;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof DashboardSlotDto)) return false;
        final DashboardSlotDto other = (DashboardSlotDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$slotId = this.getSlotId();
        final Object other$slotId = other.getSlotId();
        if (this$slotId == null ? other$slotId != null : !this$slotId.equals(other$slotId)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$componentKey = this.getComponentKey();
        final Object other$componentKey = other.getComponentKey();
        if (this$componentKey == null ? other$componentKey != null : !this$componentKey.equals(other$componentKey)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$customConfig = this.getCustomConfig();
        final Object other$customConfig = other.getCustomConfig();
        if (this$customConfig == null ? other$customConfig != null : !this$customConfig.equals(other$customConfig)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof DashboardSlotDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $slotId = this.getSlotId();
        result = result * PRIME + ($slotId == null ? 43 : $slotId.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $componentKey = this.getComponentKey();
        result = result * PRIME + ($componentKey == null ? 43 : $componentKey.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $customConfig = this.getCustomConfig();
        result = result * PRIME + ($customConfig == null ? 43 : $customConfig.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "DashboardSlotDto(slotId=" + this.getSlotId() + ", type=" + this.getType() + ", componentKey=" + this.getComponentKey() + ", title=" + this.getTitle() + ", customConfig=" + this.getCustomConfig() + ")";
    }
}
