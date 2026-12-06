package com.shy.common.vo;

import com.shy.common.dto.bizForm.UserFormDto;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @author lxl
 * @Description
 * @createTime 2024年07月16日 17:18:00
 */
public class DailyAnswerRegionRankVo {
    private Integer rank;
    private Integer scoreRank;
    private Integer partakeNumRank;
    private Integer userRegion;
    private String regionName;
    /**
     * 答题总分（时段内或累计至截止日）
     */
    private Double score;
    /**
     * 答题次数（时段内或累计至截止日）
     */
    private Integer partakeNum;
    /**
     * 人数（时段内或累计至截止日）
     */
    private Integer accountUser;
    /**
     * 准确率
     */
    private BigDecimal precision;
    /**
     * 时段内人数（与 accountUser 同源，兼容旧字段）
     */
    private Integer dailyUser;
    /**
     * 时段内新增人数（此前未答过）
     */
    private Integer increaseUser;
    /**
     * 时段内答题次数（与 partakeNum 同源，兼容旧字段）
     */
    private Integer dailyNum;
    /**
     * 时段内答题总分（与 score 同源，兼容旧字段）
     */
    private Double dailyScore;

    public DailyAnswerRegionRankVo() {
    }

    public Integer getRank() {
        return this.rank;
    }

    public Integer getScoreRank() {
        return this.scoreRank;
    }

    public Integer getPartakeNumRank() {
        return this.partakeNumRank;
    }

    public Integer getUserRegion() {
        return this.userRegion;
    }

    public String getRegionName() {
        return this.regionName;
    }

    /**
     * 答题总分（时段内或累计至截止日）
     */
    public Double getScore() {
        return this.score;
    }

    /**
     * 答题次数（时段内或累计至截止日）
     */
    public Integer getPartakeNum() {
        return this.partakeNum;
    }

    /**
     * 人数（时段内或累计至截止日）
     */
    public Integer getAccountUser() {
        return this.accountUser;
    }

    /**
     * 准确率
     */
    public BigDecimal getPrecision() {
        return this.precision;
    }

    /**
     * 时段内人数（与 accountUser 同源，兼容旧字段）
     */
    public Integer getDailyUser() {
        return this.dailyUser;
    }

    /**
     * 时段内新增人数（此前未答过）
     */
    public Integer getIncreaseUser() {
        return this.increaseUser;
    }

    /**
     * 时段内答题次数（与 partakeNum 同源，兼容旧字段）
     */
    public Integer getDailyNum() {
        return this.dailyNum;
    }

    /**
     * 时段内答题总分（与 score 同源，兼容旧字段）
     */
    public Double getDailyScore() {
        return this.dailyScore;
    }

    public void setRank(final Integer rank) {
        this.rank = rank;
    }

    public void setScoreRank(final Integer scoreRank) {
        this.scoreRank = scoreRank;
    }

    public void setPartakeNumRank(final Integer partakeNumRank) {
        this.partakeNumRank = partakeNumRank;
    }

    public void setUserRegion(final Integer userRegion) {
        this.userRegion = userRegion;
    }

    public void setRegionName(final String regionName) {
        this.regionName = regionName;
    }

    /**
     * 答题总分（时段内或累计至截止日）
     */
    public void setScore(final Double score) {
        this.score = score;
    }

    /**
     * 答题次数（时段内或累计至截止日）
     */
    public void setPartakeNum(final Integer partakeNum) {
        this.partakeNum = partakeNum;
    }

    /**
     * 人数（时段内或累计至截止日）
     */
    public void setAccountUser(final Integer accountUser) {
        this.accountUser = accountUser;
    }

    /**
     * 准确率
     */
    public void setPrecision(final BigDecimal precision) {
        this.precision = precision;
    }

    /**
     * 时段内人数（与 accountUser 同源，兼容旧字段）
     */
    public void setDailyUser(final Integer dailyUser) {
        this.dailyUser = dailyUser;
    }

    /**
     * 时段内新增人数（此前未答过）
     */
    public void setIncreaseUser(final Integer increaseUser) {
        this.increaseUser = increaseUser;
    }

    /**
     * 时段内答题次数（与 partakeNum 同源，兼容旧字段）
     */
    public void setDailyNum(final Integer dailyNum) {
        this.dailyNum = dailyNum;
    }

    /**
     * 时段内答题总分（与 score 同源，兼容旧字段）
     */
    public void setDailyScore(final Double dailyScore) {
        this.dailyScore = dailyScore;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof DailyAnswerRegionRankVo)) return false;
        final DailyAnswerRegionRankVo other = (DailyAnswerRegionRankVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$rank = this.getRank();
        final Object other$rank = other.getRank();
        if (this$rank == null ? other$rank != null : !this$rank.equals(other$rank)) return false;
        final Object this$scoreRank = this.getScoreRank();
        final Object other$scoreRank = other.getScoreRank();
        if (this$scoreRank == null ? other$scoreRank != null : !this$scoreRank.equals(other$scoreRank)) return false;
        final Object this$partakeNumRank = this.getPartakeNumRank();
        final Object other$partakeNumRank = other.getPartakeNumRank();
        if (this$partakeNumRank == null ? other$partakeNumRank != null : !this$partakeNumRank.equals(other$partakeNumRank)) return false;
        final Object this$userRegion = this.getUserRegion();
        final Object other$userRegion = other.getUserRegion();
        if (this$userRegion == null ? other$userRegion != null : !this$userRegion.equals(other$userRegion)) return false;
        final Object this$score = this.getScore();
        final Object other$score = other.getScore();
        if (this$score == null ? other$score != null : !this$score.equals(other$score)) return false;
        final Object this$partakeNum = this.getPartakeNum();
        final Object other$partakeNum = other.getPartakeNum();
        if (this$partakeNum == null ? other$partakeNum != null : !this$partakeNum.equals(other$partakeNum)) return false;
        final Object this$accountUser = this.getAccountUser();
        final Object other$accountUser = other.getAccountUser();
        if (this$accountUser == null ? other$accountUser != null : !this$accountUser.equals(other$accountUser)) return false;
        final Object this$dailyUser = this.getDailyUser();
        final Object other$dailyUser = other.getDailyUser();
        if (this$dailyUser == null ? other$dailyUser != null : !this$dailyUser.equals(other$dailyUser)) return false;
        final Object this$increaseUser = this.getIncreaseUser();
        final Object other$increaseUser = other.getIncreaseUser();
        if (this$increaseUser == null ? other$increaseUser != null : !this$increaseUser.equals(other$increaseUser)) return false;
        final Object this$dailyNum = this.getDailyNum();
        final Object other$dailyNum = other.getDailyNum();
        if (this$dailyNum == null ? other$dailyNum != null : !this$dailyNum.equals(other$dailyNum)) return false;
        final Object this$dailyScore = this.getDailyScore();
        final Object other$dailyScore = other.getDailyScore();
        if (this$dailyScore == null ? other$dailyScore != null : !this$dailyScore.equals(other$dailyScore)) return false;
        final Object this$regionName = this.getRegionName();
        final Object other$regionName = other.getRegionName();
        if (this$regionName == null ? other$regionName != null : !this$regionName.equals(other$regionName)) return false;
        final Object this$precision = this.getPrecision();
        final Object other$precision = other.getPrecision();
        if (this$precision == null ? other$precision != null : !this$precision.equals(other$precision)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof DailyAnswerRegionRankVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $rank = this.getRank();
        result = result * PRIME + ($rank == null ? 43 : $rank.hashCode());
        final Object $scoreRank = this.getScoreRank();
        result = result * PRIME + ($scoreRank == null ? 43 : $scoreRank.hashCode());
        final Object $partakeNumRank = this.getPartakeNumRank();
        result = result * PRIME + ($partakeNumRank == null ? 43 : $partakeNumRank.hashCode());
        final Object $userRegion = this.getUserRegion();
        result = result * PRIME + ($userRegion == null ? 43 : $userRegion.hashCode());
        final Object $score = this.getScore();
        result = result * PRIME + ($score == null ? 43 : $score.hashCode());
        final Object $partakeNum = this.getPartakeNum();
        result = result * PRIME + ($partakeNum == null ? 43 : $partakeNum.hashCode());
        final Object $accountUser = this.getAccountUser();
        result = result * PRIME + ($accountUser == null ? 43 : $accountUser.hashCode());
        final Object $dailyUser = this.getDailyUser();
        result = result * PRIME + ($dailyUser == null ? 43 : $dailyUser.hashCode());
        final Object $increaseUser = this.getIncreaseUser();
        result = result * PRIME + ($increaseUser == null ? 43 : $increaseUser.hashCode());
        final Object $dailyNum = this.getDailyNum();
        result = result * PRIME + ($dailyNum == null ? 43 : $dailyNum.hashCode());
        final Object $dailyScore = this.getDailyScore();
        result = result * PRIME + ($dailyScore == null ? 43 : $dailyScore.hashCode());
        final Object $regionName = this.getRegionName();
        result = result * PRIME + ($regionName == null ? 43 : $regionName.hashCode());
        final Object $precision = this.getPrecision();
        result = result * PRIME + ($precision == null ? 43 : $precision.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "DailyAnswerRegionRankVo(rank=" + this.getRank() + ", scoreRank=" + this.getScoreRank() + ", partakeNumRank=" + this.getPartakeNumRank() + ", userRegion=" + this.getUserRegion() + ", regionName=" + this.getRegionName() + ", score=" + this.getScore() + ", partakeNum=" + this.getPartakeNum() + ", accountUser=" + this.getAccountUser() + ", precision=" + this.getPrecision() + ", dailyUser=" + this.getDailyUser() + ", increaseUser=" + this.getIncreaseUser() + ", dailyNum=" + this.getDailyNum() + ", dailyScore=" + this.getDailyScore() + ")";
    }
}
