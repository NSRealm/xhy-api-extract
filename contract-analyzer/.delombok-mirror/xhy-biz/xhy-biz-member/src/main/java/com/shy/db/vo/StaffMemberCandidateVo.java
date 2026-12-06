package com.shy.db.vo;

/**
 * 员工身份关键词搜索的候选单位。
 *
 * <p>第二步结果：候选单位（未结算、公司存在、无 member_user 记录）。
 * 携带 companyId/userId 用于在应用层还原原 SQL 的 {@code xu.id != zm.user_id} 语义
 * （命中用户不能是该会员自己的代表人）。</p>
 *
 * @author lxl
 */
public class StaffMemberCandidateVo {
    /**
     * 会员主体 id（xhy_member.id）
     */
    private Long memberId;
    /**
     * 会员所属单位 id（xhy_member.company_id）
     */
    private Long companyId;
    /**
     * 会员代表人用户 id（xhy_member.user_id），用于排除"本人命中"
     */
    private Long userId;

    public StaffMemberCandidateVo() {
    }

    /**
     * 会员主体 id（xhy_member.id）
     */
    public Long getMemberId() {
        return this.memberId;
    }

    /**
     * 会员所属单位 id（xhy_member.company_id）
     */
    public Long getCompanyId() {
        return this.companyId;
    }

    /**
     * 会员代表人用户 id（xhy_member.user_id），用于排除"本人命中"
     */
    public Long getUserId() {
        return this.userId;
    }

    /**
     * 会员主体 id（xhy_member.id）
     */
    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    /**
     * 会员所属单位 id（xhy_member.company_id）
     */
    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    /**
     * 会员代表人用户 id（xhy_member.user_id），用于排除"本人命中"
     */
    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof StaffMemberCandidateVo)) return false;
        final StaffMemberCandidateVo other = (StaffMemberCandidateVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof StaffMemberCandidateVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "StaffMemberCandidateVo(memberId=" + this.getMemberId() + ", companyId=" + this.getCompanyId() + ", userId=" + this.getUserId() + ")";
    }
}
