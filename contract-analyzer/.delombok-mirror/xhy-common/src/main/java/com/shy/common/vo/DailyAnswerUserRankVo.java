package com.shy.common.vo;

import com.shy.common.dto.bizForm.UserFormDto;
import java.util.Date;
import java.util.Objects;

/**
 * @author lxl
 * @Description
 * @createTime 2024年07月16日 17:18:00
 */
public class DailyAnswerUserRankVo extends UserFormDto {
    private Integer rank;
    private Double totalScore;
    private Date lastAnswerTime;
    /**
     * 用户所属区域名称
     */
    private String regionName;

    public DailyAnswerUserRankVo() {
    }

    public Integer getRank() {
        return this.rank;
    }

    public Double getTotalScore() {
        return this.totalScore;
    }

    public Date getLastAnswerTime() {
        return this.lastAnswerTime;
    }

    /**
     * 用户所属区域名称
     */
    public String getRegionName() {
        return this.regionName;
    }

    public void setRank(final Integer rank) {
        this.rank = rank;
    }

    public void setTotalScore(final Double totalScore) {
        this.totalScore = totalScore;
    }

    public void setLastAnswerTime(final Date lastAnswerTime) {
        this.lastAnswerTime = lastAnswerTime;
    }

    /**
     * 用户所属区域名称
     */
    public void setRegionName(final String regionName) {
        this.regionName = regionName;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof DailyAnswerUserRankVo)) return false;
        final DailyAnswerUserRankVo other = (DailyAnswerUserRankVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$rank = this.getRank();
        final Object other$rank = other.getRank();
        if (this$rank == null ? other$rank != null : !this$rank.equals(other$rank)) return false;
        final Object this$totalScore = this.getTotalScore();
        final Object other$totalScore = other.getTotalScore();
        if (this$totalScore == null ? other$totalScore != null : !this$totalScore.equals(other$totalScore)) return false;
        final Object this$lastAnswerTime = this.getLastAnswerTime();
        final Object other$lastAnswerTime = other.getLastAnswerTime();
        if (this$lastAnswerTime == null ? other$lastAnswerTime != null : !this$lastAnswerTime.equals(other$lastAnswerTime)) return false;
        final Object this$regionName = this.getRegionName();
        final Object other$regionName = other.getRegionName();
        if (this$regionName == null ? other$regionName != null : !this$regionName.equals(other$regionName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof DailyAnswerUserRankVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $rank = this.getRank();
        result = result * PRIME + ($rank == null ? 43 : $rank.hashCode());
        final Object $totalScore = this.getTotalScore();
        result = result * PRIME + ($totalScore == null ? 43 : $totalScore.hashCode());
        final Object $lastAnswerTime = this.getLastAnswerTime();
        result = result * PRIME + ($lastAnswerTime == null ? 43 : $lastAnswerTime.hashCode());
        final Object $regionName = this.getRegionName();
        result = result * PRIME + ($regionName == null ? 43 : $regionName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "DailyAnswerUserRankVo(rank=" + this.getRank() + ", totalScore=" + this.getTotalScore() + ", lastAnswerTime=" + this.getLastAnswerTime() + ", regionName=" + this.getRegionName() + ")";
    }
}
