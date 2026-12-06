package com.shy.common.vo;

import com.shy.common.dto.bizForm.UserFormDto;
import java.util.Date;

/**
 * @author lxl
 * @Description
 * @createTime 2024年07月16日 17:18:00
 */
public class DailyAnswerUserDataVo {
    private String ownAvatar;
    private String nickname;
    private String regionName;
    private Integer rank;
    private Double totalScore;
    private Double todayScore;
    private Boolean todayPartake;
    private Integer remainTimes;

    public DailyAnswerUserDataVo() {
    }

    public String getOwnAvatar() {
        return this.ownAvatar;
    }

    public String getNickname() {
        return this.nickname;
    }

    public String getRegionName() {
        return this.regionName;
    }

    public Integer getRank() {
        return this.rank;
    }

    public Double getTotalScore() {
        return this.totalScore;
    }

    public Double getTodayScore() {
        return this.todayScore;
    }

    public Boolean getTodayPartake() {
        return this.todayPartake;
    }

    public Integer getRemainTimes() {
        return this.remainTimes;
    }

    public void setOwnAvatar(final String ownAvatar) {
        this.ownAvatar = ownAvatar;
    }

    public void setNickname(final String nickname) {
        this.nickname = nickname;
    }

    public void setRegionName(final String regionName) {
        this.regionName = regionName;
    }

    public void setRank(final Integer rank) {
        this.rank = rank;
    }

    public void setTotalScore(final Double totalScore) {
        this.totalScore = totalScore;
    }

    public void setTodayScore(final Double todayScore) {
        this.todayScore = todayScore;
    }

    public void setTodayPartake(final Boolean todayPartake) {
        this.todayPartake = todayPartake;
    }

    public void setRemainTimes(final Integer remainTimes) {
        this.remainTimes = remainTimes;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof DailyAnswerUserDataVo)) return false;
        final DailyAnswerUserDataVo other = (DailyAnswerUserDataVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$rank = this.getRank();
        final Object other$rank = other.getRank();
        if (this$rank == null ? other$rank != null : !this$rank.equals(other$rank)) return false;
        final Object this$totalScore = this.getTotalScore();
        final Object other$totalScore = other.getTotalScore();
        if (this$totalScore == null ? other$totalScore != null : !this$totalScore.equals(other$totalScore)) return false;
        final Object this$todayScore = this.getTodayScore();
        final Object other$todayScore = other.getTodayScore();
        if (this$todayScore == null ? other$todayScore != null : !this$todayScore.equals(other$todayScore)) return false;
        final Object this$todayPartake = this.getTodayPartake();
        final Object other$todayPartake = other.getTodayPartake();
        if (this$todayPartake == null ? other$todayPartake != null : !this$todayPartake.equals(other$todayPartake)) return false;
        final Object this$remainTimes = this.getRemainTimes();
        final Object other$remainTimes = other.getRemainTimes();
        if (this$remainTimes == null ? other$remainTimes != null : !this$remainTimes.equals(other$remainTimes)) return false;
        final Object this$ownAvatar = this.getOwnAvatar();
        final Object other$ownAvatar = other.getOwnAvatar();
        if (this$ownAvatar == null ? other$ownAvatar != null : !this$ownAvatar.equals(other$ownAvatar)) return false;
        final Object this$nickname = this.getNickname();
        final Object other$nickname = other.getNickname();
        if (this$nickname == null ? other$nickname != null : !this$nickname.equals(other$nickname)) return false;
        final Object this$regionName = this.getRegionName();
        final Object other$regionName = other.getRegionName();
        if (this$regionName == null ? other$regionName != null : !this$regionName.equals(other$regionName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof DailyAnswerUserDataVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $rank = this.getRank();
        result = result * PRIME + ($rank == null ? 43 : $rank.hashCode());
        final Object $totalScore = this.getTotalScore();
        result = result * PRIME + ($totalScore == null ? 43 : $totalScore.hashCode());
        final Object $todayScore = this.getTodayScore();
        result = result * PRIME + ($todayScore == null ? 43 : $todayScore.hashCode());
        final Object $todayPartake = this.getTodayPartake();
        result = result * PRIME + ($todayPartake == null ? 43 : $todayPartake.hashCode());
        final Object $remainTimes = this.getRemainTimes();
        result = result * PRIME + ($remainTimes == null ? 43 : $remainTimes.hashCode());
        final Object $ownAvatar = this.getOwnAvatar();
        result = result * PRIME + ($ownAvatar == null ? 43 : $ownAvatar.hashCode());
        final Object $nickname = this.getNickname();
        result = result * PRIME + ($nickname == null ? 43 : $nickname.hashCode());
        final Object $regionName = this.getRegionName();
        result = result * PRIME + ($regionName == null ? 43 : $regionName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "DailyAnswerUserDataVo(ownAvatar=" + this.getOwnAvatar() + ", nickname=" + this.getNickname() + ", regionName=" + this.getRegionName() + ", rank=" + this.getRank() + ", totalScore=" + this.getTotalScore() + ", todayScore=" + this.getTodayScore() + ", todayPartake=" + this.getTodayPartake() + ", remainTimes=" + this.getRemainTimes() + ")";
    }
}
