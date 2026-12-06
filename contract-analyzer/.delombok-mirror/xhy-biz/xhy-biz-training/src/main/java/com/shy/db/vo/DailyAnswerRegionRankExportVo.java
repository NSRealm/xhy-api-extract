package com.shy.db.vo;

import com.alibaba.excel.annotation.ExcelProperty;

/**
 * 每日答题地区排行导出
 */
public class DailyAnswerRegionRankExportVo {
    @ExcelProperty("地区")
    private String regionName;
    @ExcelProperty("人数")
    private Integer accountUser;
    @ExcelProperty("新增人数")
    private Integer increaseUser;
    @ExcelProperty("答题次数")
    private Integer partakeNum;
    @ExcelProperty("答题总分")
    private Double score;
    @ExcelProperty("准确率(%)")
    private String precision;

    public DailyAnswerRegionRankExportVo() {
    }

    public String getRegionName() {
        return this.regionName;
    }

    public Integer getAccountUser() {
        return this.accountUser;
    }

    public Integer getIncreaseUser() {
        return this.increaseUser;
    }

    public Integer getPartakeNum() {
        return this.partakeNum;
    }

    public Double getScore() {
        return this.score;
    }

    public String getPrecision() {
        return this.precision;
    }

    public void setRegionName(final String regionName) {
        this.regionName = regionName;
    }

    public void setAccountUser(final Integer accountUser) {
        this.accountUser = accountUser;
    }

    public void setIncreaseUser(final Integer increaseUser) {
        this.increaseUser = increaseUser;
    }

    public void setPartakeNum(final Integer partakeNum) {
        this.partakeNum = partakeNum;
    }

    public void setScore(final Double score) {
        this.score = score;
    }

    public void setPrecision(final String precision) {
        this.precision = precision;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof DailyAnswerRegionRankExportVo)) return false;
        final DailyAnswerRegionRankExportVo other = (DailyAnswerRegionRankExportVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$accountUser = this.getAccountUser();
        final Object other$accountUser = other.getAccountUser();
        if (this$accountUser == null ? other$accountUser != null : !this$accountUser.equals(other$accountUser)) return false;
        final Object this$increaseUser = this.getIncreaseUser();
        final Object other$increaseUser = other.getIncreaseUser();
        if (this$increaseUser == null ? other$increaseUser != null : !this$increaseUser.equals(other$increaseUser)) return false;
        final Object this$partakeNum = this.getPartakeNum();
        final Object other$partakeNum = other.getPartakeNum();
        if (this$partakeNum == null ? other$partakeNum != null : !this$partakeNum.equals(other$partakeNum)) return false;
        final Object this$score = this.getScore();
        final Object other$score = other.getScore();
        if (this$score == null ? other$score != null : !this$score.equals(other$score)) return false;
        final Object this$regionName = this.getRegionName();
        final Object other$regionName = other.getRegionName();
        if (this$regionName == null ? other$regionName != null : !this$regionName.equals(other$regionName)) return false;
        final Object this$precision = this.getPrecision();
        final Object other$precision = other.getPrecision();
        if (this$precision == null ? other$precision != null : !this$precision.equals(other$precision)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof DailyAnswerRegionRankExportVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $accountUser = this.getAccountUser();
        result = result * PRIME + ($accountUser == null ? 43 : $accountUser.hashCode());
        final Object $increaseUser = this.getIncreaseUser();
        result = result * PRIME + ($increaseUser == null ? 43 : $increaseUser.hashCode());
        final Object $partakeNum = this.getPartakeNum();
        result = result * PRIME + ($partakeNum == null ? 43 : $partakeNum.hashCode());
        final Object $score = this.getScore();
        result = result * PRIME + ($score == null ? 43 : $score.hashCode());
        final Object $regionName = this.getRegionName();
        result = result * PRIME + ($regionName == null ? 43 : $regionName.hashCode());
        final Object $precision = this.getPrecision();
        result = result * PRIME + ($precision == null ? 43 : $precision.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "DailyAnswerRegionRankExportVo(regionName=" + this.getRegionName() + ", accountUser=" + this.getAccountUser() + ", increaseUser=" + this.getIncreaseUser() + ", partakeNum=" + this.getPartakeNum() + ", score=" + this.getScore() + ", precision=" + this.getPrecision() + ")";
    }
}
