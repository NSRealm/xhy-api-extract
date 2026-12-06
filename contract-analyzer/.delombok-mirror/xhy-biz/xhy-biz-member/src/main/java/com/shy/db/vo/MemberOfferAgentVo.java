package com.shy.db.vo;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * AI 智能体任职视图：一条**在任**任职记录（{@code xhy_member_offer}）。
 * <p>
 * 口径：只承载 {@code offer_status=1}（在任）且未删除的记录——离任记录不进本视图，
 * 因为 C 端用户问「我担任什么职务」时指的是现任职务（离任历史另有查询口径，不在本接口范围内）。
 * <p>
 * 任职**不是会籍**：非会员同样可能有任职（{@code member_id} 为空），因此本视图与会籍视图
 * （{@link MemberAgentVo}）并列下发、互不包含，智能体不得把任职答成"您是会员"。
 */
public class MemberOfferAgentVo {
    @Schema(description = "任职记录id（xhy_member_offer.id），卡片 WidgetId 按其拼装")
    private Long offerId;
    @Schema(description = "职务名（tk_job.job_name）；未匹配到职务时为空")
    private String jobName;
    @Schema(description = "任职机构id（branch_id）；0 表示总会")
    private Integer branchId;
    @Schema(description = "任职机构名；机构已下线或查不到时为空（不猜、不写「总会」兜底）")
    private String branchName;
    @Schema(description = "任职起始时间（yyyy-MM-dd）；未设置为空")
    private String joinTime;
    @Schema(description = "任职编号（member_no，列名与会员编号相同）；未生成为空")
    private String memberNo;

    public MemberOfferAgentVo() {
    }

    public Long getOfferId() {
        return this.offerId;
    }

    public String getJobName() {
        return this.jobName;
    }

    public Integer getBranchId() {
        return this.branchId;
    }

    public String getBranchName() {
        return this.branchName;
    }

    public String getJoinTime() {
        return this.joinTime;
    }

    public String getMemberNo() {
        return this.memberNo;
    }

    public void setOfferId(final Long offerId) {
        this.offerId = offerId;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    public void setBranchName(final String branchName) {
        this.branchName = branchName;
    }

    public void setJoinTime(final String joinTime) {
        this.joinTime = joinTime;
    }

    public void setMemberNo(final String memberNo) {
        this.memberNo = memberNo;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberOfferAgentVo)) return false;
        final MemberOfferAgentVo other = (MemberOfferAgentVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$offerId = this.getOfferId();
        final Object other$offerId = other.getOfferId();
        if (this$offerId == null ? other$offerId != null : !this$offerId.equals(other$offerId)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$branchName = this.getBranchName();
        final Object other$branchName = other.getBranchName();
        if (this$branchName == null ? other$branchName != null : !this$branchName.equals(other$branchName)) return false;
        final Object this$joinTime = this.getJoinTime();
        final Object other$joinTime = other.getJoinTime();
        if (this$joinTime == null ? other$joinTime != null : !this$joinTime.equals(other$joinTime)) return false;
        final Object this$memberNo = this.getMemberNo();
        final Object other$memberNo = other.getMemberNo();
        if (this$memberNo == null ? other$memberNo != null : !this$memberNo.equals(other$memberNo)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberOfferAgentVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $offerId = this.getOfferId();
        result = result * PRIME + ($offerId == null ? 43 : $offerId.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $branchName = this.getBranchName();
        result = result * PRIME + ($branchName == null ? 43 : $branchName.hashCode());
        final Object $joinTime = this.getJoinTime();
        result = result * PRIME + ($joinTime == null ? 43 : $joinTime.hashCode());
        final Object $memberNo = this.getMemberNo();
        result = result * PRIME + ($memberNo == null ? 43 : $memberNo.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberOfferAgentVo(offerId=" + this.getOfferId() + ", jobName=" + this.getJobName() + ", branchId=" + this.getBranchId() + ", branchName=" + this.getBranchName() + ", joinTime=" + this.getJoinTime() + ", memberNo=" + this.getMemberNo() + ")";
    }
}
