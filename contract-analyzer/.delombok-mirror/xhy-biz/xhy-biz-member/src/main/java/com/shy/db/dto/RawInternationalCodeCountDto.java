package com.shy.db.dto;

/**
 * 国际代码原始统计 DTO（SQL 直接查询，避免 XML 解析问题）
 */
public class RawInternationalCodeCountDto {
    private String rawCode;
    private Integer cnt;

    public RawInternationalCodeCountDto() {
    }

    public String getRawCode() {
        return this.rawCode;
    }

    public Integer getCnt() {
        return this.cnt;
    }

    public void setRawCode(final String rawCode) {
        this.rawCode = rawCode;
    }

    public void setCnt(final Integer cnt) {
        this.cnt = cnt;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof RawInternationalCodeCountDto)) return false;
        final RawInternationalCodeCountDto other = (RawInternationalCodeCountDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$cnt = this.getCnt();
        final Object other$cnt = other.getCnt();
        if (this$cnt == null ? other$cnt != null : !this$cnt.equals(other$cnt)) return false;
        final Object this$rawCode = this.getRawCode();
        final Object other$rawCode = other.getRawCode();
        if (this$rawCode == null ? other$rawCode != null : !this$rawCode.equals(other$rawCode)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof RawInternationalCodeCountDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $cnt = this.getCnt();
        result = result * PRIME + ($cnt == null ? 43 : $cnt.hashCode());
        final Object $rawCode = this.getRawCode();
        result = result * PRIME + ($rawCode == null ? 43 : $rawCode.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "RawInternationalCodeCountDto(rawCode=" + this.getRawCode() + ", cnt=" + this.getCnt() + ")";
    }
}
