package com.shy.db.vo;

/**
 * 关键词命中的用户及其所属单位。
 *
 * <p>员工身份关键词搜索第一步结果：先按关键词查用户（单表、走 sh_id 前缀索引），
 * 再以 company_id 反查候选单位，避免按 xhy_user.company_id 维度扫大表。</p>
 *
 * @author lxl
 */
public class KeywordUserCompanyVo {
    /**
     * 用户 id（xhy_user.id）
     */
    private Long userId;
    /**
     * 用户所属单位 id（xhy_user.company_id）
     */
    private Long companyId;

    public KeywordUserCompanyVo() {
    }

    /**
     * 用户 id（xhy_user.id）
     */
    public Long getUserId() {
        return this.userId;
    }

    /**
     * 用户所属单位 id（xhy_user.company_id）
     */
    public Long getCompanyId() {
        return this.companyId;
    }

    /**
     * 用户 id（xhy_user.id）
     */
    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    /**
     * 用户所属单位 id（xhy_user.company_id）
     */
    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof KeywordUserCompanyVo)) return false;
        final KeywordUserCompanyVo other = (KeywordUserCompanyVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof KeywordUserCompanyVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "KeywordUserCompanyVo(userId=" + this.getUserId() + ", companyId=" + this.getCompanyId() + ")";
    }
}
