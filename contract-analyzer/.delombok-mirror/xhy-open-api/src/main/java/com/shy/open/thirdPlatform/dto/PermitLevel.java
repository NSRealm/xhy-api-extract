package com.shy.open.thirdPlatform.dto;

/**
 * @author lxl
 * @Description 证书级别
 * @createTime 2023年03月20日 11:59:00
 */
public class PermitLevel {
    private String levelName;
    private Integer levelValue;

    public PermitLevel() {
    }

    public String getLevelName() {
        return this.levelName;
    }

    public Integer getLevelValue() {
        return this.levelValue;
    }

    public void setLevelName(final String levelName) {
        this.levelName = levelName;
    }

    public void setLevelValue(final Integer levelValue) {
        this.levelValue = levelValue;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof PermitLevel)) return false;
        final PermitLevel other = (PermitLevel) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$levelValue = this.getLevelValue();
        final Object other$levelValue = other.getLevelValue();
        if (this$levelValue == null ? other$levelValue != null : !this$levelValue.equals(other$levelValue)) return false;
        final Object this$levelName = this.getLevelName();
        final Object other$levelName = other.getLevelName();
        if (this$levelName == null ? other$levelName != null : !this$levelName.equals(other$levelName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof PermitLevel;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $levelValue = this.getLevelValue();
        result = result * PRIME + ($levelValue == null ? 43 : $levelValue.hashCode());
        final Object $levelName = this.getLevelName();
        result = result * PRIME + ($levelName == null ? 43 : $levelName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "PermitLevel(levelName=" + this.getLevelName() + ", levelValue=" + this.getLevelValue() + ")";
    }
}
