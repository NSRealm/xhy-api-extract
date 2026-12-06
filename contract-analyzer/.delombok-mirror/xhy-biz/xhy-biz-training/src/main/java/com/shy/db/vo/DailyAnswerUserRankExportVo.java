package com.shy.db.vo;

import com.alibaba.excel.annotation.ExcelProperty;

/**
 * 每日答题个人排行导出
 */
public class DailyAnswerUserRankExportVo {
    @ExcelProperty("排名")
    private Integer rank;
    @ExcelProperty("昵称")
    private String nickname;
    @ExcelProperty("姓名")
    private String username;
    @ExcelProperty("区域")
    private String regionName;
    @ExcelProperty("单位名称")
    private String companyName;
    @ExcelProperty("单位职务")
    private String companyJob;
    @ExcelProperty("手机号码")
    private String mobile;
    @ExcelProperty("总得分")
    private Double totalScore;
    @ExcelProperty("最新答题时间")
    private String lastAnswerTime;

    public DailyAnswerUserRankExportVo() {
    }

    public Integer getRank() {
        return this.rank;
    }

    public String getNickname() {
        return this.nickname;
    }

    public String getUsername() {
        return this.username;
    }

    public String getRegionName() {
        return this.regionName;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getCompanyJob() {
        return this.companyJob;
    }

    public String getMobile() {
        return this.mobile;
    }

    public Double getTotalScore() {
        return this.totalScore;
    }

    public String getLastAnswerTime() {
        return this.lastAnswerTime;
    }

    public void setRank(final Integer rank) {
        this.rank = rank;
    }

    public void setNickname(final String nickname) {
        this.nickname = nickname;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setRegionName(final String regionName) {
        this.regionName = regionName;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setCompanyJob(final String companyJob) {
        this.companyJob = companyJob;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setTotalScore(final Double totalScore) {
        this.totalScore = totalScore;
    }

    public void setLastAnswerTime(final String lastAnswerTime) {
        this.lastAnswerTime = lastAnswerTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof DailyAnswerUserRankExportVo)) return false;
        final DailyAnswerUserRankExportVo other = (DailyAnswerUserRankExportVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$rank = this.getRank();
        final Object other$rank = other.getRank();
        if (this$rank == null ? other$rank != null : !this$rank.equals(other$rank)) return false;
        final Object this$totalScore = this.getTotalScore();
        final Object other$totalScore = other.getTotalScore();
        if (this$totalScore == null ? other$totalScore != null : !this$totalScore.equals(other$totalScore)) return false;
        final Object this$nickname = this.getNickname();
        final Object other$nickname = other.getNickname();
        if (this$nickname == null ? other$nickname != null : !this$nickname.equals(other$nickname)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$regionName = this.getRegionName();
        final Object other$regionName = other.getRegionName();
        if (this$regionName == null ? other$regionName != null : !this$regionName.equals(other$regionName)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$companyJob = this.getCompanyJob();
        final Object other$companyJob = other.getCompanyJob();
        if (this$companyJob == null ? other$companyJob != null : !this$companyJob.equals(other$companyJob)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$lastAnswerTime = this.getLastAnswerTime();
        final Object other$lastAnswerTime = other.getLastAnswerTime();
        if (this$lastAnswerTime == null ? other$lastAnswerTime != null : !this$lastAnswerTime.equals(other$lastAnswerTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof DailyAnswerUserRankExportVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $rank = this.getRank();
        result = result * PRIME + ($rank == null ? 43 : $rank.hashCode());
        final Object $totalScore = this.getTotalScore();
        result = result * PRIME + ($totalScore == null ? 43 : $totalScore.hashCode());
        final Object $nickname = this.getNickname();
        result = result * PRIME + ($nickname == null ? 43 : $nickname.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $regionName = this.getRegionName();
        result = result * PRIME + ($regionName == null ? 43 : $regionName.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $companyJob = this.getCompanyJob();
        result = result * PRIME + ($companyJob == null ? 43 : $companyJob.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $lastAnswerTime = this.getLastAnswerTime();
        result = result * PRIME + ($lastAnswerTime == null ? 43 : $lastAnswerTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "DailyAnswerUserRankExportVo(rank=" + this.getRank() + ", nickname=" + this.getNickname() + ", username=" + this.getUsername() + ", regionName=" + this.getRegionName() + ", companyName=" + this.getCompanyName() + ", companyJob=" + this.getCompanyJob() + ", mobile=" + this.getMobile() + ", totalScore=" + this.getTotalScore() + ", lastAnswerTime=" + this.getLastAnswerTime() + ")";
    }
}
