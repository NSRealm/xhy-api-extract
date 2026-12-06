package com.shy.db.vo;

public class WxClassHourVo extends ClassHourRecordVo {
    /**
     * 0可用 1已占用（member_cert_id 非空）
     */
    private Integer usedStatus;
    /**
     * 1手工/导入 2在线课堂
     */
    private Integer sourceType;

    public WxClassHourVo() {
    }

    /**
     * 0可用 1已占用（member_cert_id 非空）
     */
    public Integer getUsedStatus() {
        return this.usedStatus;
    }

    /**
     * 1手工/导入 2在线课堂
     */
    public Integer getSourceType() {
        return this.sourceType;
    }

    /**
     * 0可用 1已占用（member_cert_id 非空）
     */
    public void setUsedStatus(final Integer usedStatus) {
        this.usedStatus = usedStatus;
    }

    /**
     * 1手工/导入 2在线课堂
     */
    public void setSourceType(final Integer sourceType) {
        this.sourceType = sourceType;
    }

    @Override
    public String toString() {
        return "WxClassHourVo(usedStatus=" + this.getUsedStatus() + ", sourceType=" + this.getSourceType() + ")";
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof WxClassHourVo)) return false;
        final WxClassHourVo other = (WxClassHourVo) o;
        if (!other.canEqual((Object) this)) return false;
        if (!super.equals(o)) return false;
        final Object this$usedStatus = this.getUsedStatus();
        final Object other$usedStatus = other.getUsedStatus();
        if (this$usedStatus == null ? other$usedStatus != null : !this$usedStatus.equals(other$usedStatus)) return false;
        final Object this$sourceType = this.getSourceType();
        final Object other$sourceType = other.getSourceType();
        if (this$sourceType == null ? other$sourceType != null : !this$sourceType.equals(other$sourceType)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof WxClassHourVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = super.hashCode();
        final Object $usedStatus = this.getUsedStatus();
        result = result * PRIME + ($usedStatus == null ? 43 : $usedStatus.hashCode());
        final Object $sourceType = this.getSourceType();
        result = result * PRIME + ($sourceType == null ? 43 : $sourceType.hashCode());
        return result;
    }
}
