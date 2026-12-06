package com.shy.db.dto;

import com.shy.common.dto.TenantShIdBody;
import javax.validation.constraints.NotNull;

/**
 * 发起任职投票评选入参。
 */
public class MemberOfferVoteLaunchDto implements TenantShIdBody {
    @NotNull(message = "shId不能为空")
    private Integer shId;
    @NotNull(message = "branchId不能为空")
    private Integer branchId;
    /**
     * 投票名称；为空时后端按「机构名-第N届任职候选投票-yyyyMMdd」生成（最多 32 字）
     */
    private String groupName;
    /**
     * 投票截止时间（yyyy-MM-dd HH:mm:ss 或 yyyy-MM-dd）；为空表示不设截止
     */
    private String endTime;
    /**
     * 表决时手写签字
     */
    private Boolean handSigned;
    /**
     * 是否禁止弃权；null 视为禁止（等额表决默认口径）
     */
    private Boolean noAbstain;
    /**
     * 是否填写表决意见（反对时必填）
     */
    private Boolean needVoteNote;
    /**
     * 最少赞成数：投票人在本投票组累计赞成条数的下限；null=不限制
     */
    private Integer passLimitMin;
    /**
     * 最多赞成数：投票人在本投票组累计赞成条数的上限；null=不限制
     */
    private Integer passLimitMax;

    public MemberOfferVoteLaunchDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Integer getBranchId() {
        return this.branchId;
    }

    /**
     * 投票名称；为空时后端按「机构名-第N届任职候选投票-yyyyMMdd」生成（最多 32 字）
     */
    public String getGroupName() {
        return this.groupName;
    }

    /**
     * 投票截止时间（yyyy-MM-dd HH:mm:ss 或 yyyy-MM-dd）；为空表示不设截止
     */
    public String getEndTime() {
        return this.endTime;
    }

    /**
     * 表决时手写签字
     */
    public Boolean getHandSigned() {
        return this.handSigned;
    }

    /**
     * 是否禁止弃权；null 视为禁止（等额表决默认口径）
     */
    public Boolean getNoAbstain() {
        return this.noAbstain;
    }

    /**
     * 是否填写表决意见（反对时必填）
     */
    public Boolean getNeedVoteNote() {
        return this.needVoteNote;
    }

    /**
     * 最少赞成数：投票人在本投票组累计赞成条数的下限；null=不限制
     */
    public Integer getPassLimitMin() {
        return this.passLimitMin;
    }

    /**
     * 最多赞成数：投票人在本投票组累计赞成条数的上限；null=不限制
     */
    public Integer getPassLimitMax() {
        return this.passLimitMax;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    /**
     * 投票名称；为空时后端按「机构名-第N届任职候选投票-yyyyMMdd」生成（最多 32 字）
     */
    public void setGroupName(final String groupName) {
        this.groupName = groupName;
    }

    /**
     * 投票截止时间（yyyy-MM-dd HH:mm:ss 或 yyyy-MM-dd）；为空表示不设截止
     */
    public void setEndTime(final String endTime) {
        this.endTime = endTime;
    }

    /**
     * 表决时手写签字
     */
    public void setHandSigned(final Boolean handSigned) {
        this.handSigned = handSigned;
    }

    /**
     * 是否禁止弃权；null 视为禁止（等额表决默认口径）
     */
    public void setNoAbstain(final Boolean noAbstain) {
        this.noAbstain = noAbstain;
    }

    /**
     * 是否填写表决意见（反对时必填）
     */
    public void setNeedVoteNote(final Boolean needVoteNote) {
        this.needVoteNote = needVoteNote;
    }

    /**
     * 最少赞成数：投票人在本投票组累计赞成条数的下限；null=不限制
     */
    public void setPassLimitMin(final Integer passLimitMin) {
        this.passLimitMin = passLimitMin;
    }

    /**
     * 最多赞成数：投票人在本投票组累计赞成条数的上限；null=不限制
     */
    public void setPassLimitMax(final Integer passLimitMax) {
        this.passLimitMax = passLimitMax;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberOfferVoteLaunchDto)) return false;
        final MemberOfferVoteLaunchDto other = (MemberOfferVoteLaunchDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$handSigned = this.getHandSigned();
        final Object other$handSigned = other.getHandSigned();
        if (this$handSigned == null ? other$handSigned != null : !this$handSigned.equals(other$handSigned)) return false;
        final Object this$noAbstain = this.getNoAbstain();
        final Object other$noAbstain = other.getNoAbstain();
        if (this$noAbstain == null ? other$noAbstain != null : !this$noAbstain.equals(other$noAbstain)) return false;
        final Object this$needVoteNote = this.getNeedVoteNote();
        final Object other$needVoteNote = other.getNeedVoteNote();
        if (this$needVoteNote == null ? other$needVoteNote != null : !this$needVoteNote.equals(other$needVoteNote)) return false;
        final Object this$passLimitMin = this.getPassLimitMin();
        final Object other$passLimitMin = other.getPassLimitMin();
        if (this$passLimitMin == null ? other$passLimitMin != null : !this$passLimitMin.equals(other$passLimitMin)) return false;
        final Object this$passLimitMax = this.getPassLimitMax();
        final Object other$passLimitMax = other.getPassLimitMax();
        if (this$passLimitMax == null ? other$passLimitMax != null : !this$passLimitMax.equals(other$passLimitMax)) return false;
        final Object this$groupName = this.getGroupName();
        final Object other$groupName = other.getGroupName();
        if (this$groupName == null ? other$groupName != null : !this$groupName.equals(other$groupName)) return false;
        final Object this$endTime = this.getEndTime();
        final Object other$endTime = other.getEndTime();
        if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberOfferVoteLaunchDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $handSigned = this.getHandSigned();
        result = result * PRIME + ($handSigned == null ? 43 : $handSigned.hashCode());
        final Object $noAbstain = this.getNoAbstain();
        result = result * PRIME + ($noAbstain == null ? 43 : $noAbstain.hashCode());
        final Object $needVoteNote = this.getNeedVoteNote();
        result = result * PRIME + ($needVoteNote == null ? 43 : $needVoteNote.hashCode());
        final Object $passLimitMin = this.getPassLimitMin();
        result = result * PRIME + ($passLimitMin == null ? 43 : $passLimitMin.hashCode());
        final Object $passLimitMax = this.getPassLimitMax();
        result = result * PRIME + ($passLimitMax == null ? 43 : $passLimitMax.hashCode());
        final Object $groupName = this.getGroupName();
        result = result * PRIME + ($groupName == null ? 43 : $groupName.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberOfferVoteLaunchDto(shId=" + this.getShId() + ", branchId=" + this.getBranchId() + ", groupName=" + this.getGroupName() + ", endTime=" + this.getEndTime() + ", handSigned=" + this.getHandSigned() + ", noAbstain=" + this.getNoAbstain() + ", needVoteNote=" + this.getNeedVoteNote() + ", passLimitMin=" + this.getPassLimitMin() + ", passLimitMax=" + this.getPassLimitMax() + ")";
    }
}
