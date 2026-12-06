package com.shy.common.vo;

import java.math.BigDecimal;

/**
 * @Description 看板统计数据
 */
public class StatBoardDataVo {
    /**
     * 新增会员数量
     */
    private Integer memberNum;
    /**
     * 新增用户数量
     */
    private Integer userNum;
    /**
     * 新增单位数量
     */
    private Integer companyNum;
    /**
     * 活跃数
     */
    private Integer activeNum;
    /**
     * 报名人数
     */
    private Integer signUpNum;
    /**
     * 收入
     */
    private BigDecimal totalFee;
    /**
     * 小程序支付收入
     */
    private BigDecimal minaPayFee;
    /**
     * 文章阅读数
     */
    private Long articleInteractiveNum;

    public StatBoardDataVo() {
    }

    /**
     * 新增会员数量
     */
    public Integer getMemberNum() {
        return this.memberNum;
    }

    /**
     * 新增用户数量
     */
    public Integer getUserNum() {
        return this.userNum;
    }

    /**
     * 新增单位数量
     */
    public Integer getCompanyNum() {
        return this.companyNum;
    }

    /**
     * 活跃数
     */
    public Integer getActiveNum() {
        return this.activeNum;
    }

    /**
     * 报名人数
     */
    public Integer getSignUpNum() {
        return this.signUpNum;
    }

    /**
     * 收入
     */
    public BigDecimal getTotalFee() {
        return this.totalFee;
    }

    /**
     * 小程序支付收入
     */
    public BigDecimal getMinaPayFee() {
        return this.minaPayFee;
    }

    /**
     * 文章阅读数
     */
    public Long getArticleInteractiveNum() {
        return this.articleInteractiveNum;
    }

    /**
     * 新增会员数量
     */
    public void setMemberNum(final Integer memberNum) {
        this.memberNum = memberNum;
    }

    /**
     * 新增用户数量
     */
    public void setUserNum(final Integer userNum) {
        this.userNum = userNum;
    }

    /**
     * 新增单位数量
     */
    public void setCompanyNum(final Integer companyNum) {
        this.companyNum = companyNum;
    }

    /**
     * 活跃数
     */
    public void setActiveNum(final Integer activeNum) {
        this.activeNum = activeNum;
    }

    /**
     * 报名人数
     */
    public void setSignUpNum(final Integer signUpNum) {
        this.signUpNum = signUpNum;
    }

    /**
     * 收入
     */
    public void setTotalFee(final BigDecimal totalFee) {
        this.totalFee = totalFee;
    }

    /**
     * 小程序支付收入
     */
    public void setMinaPayFee(final BigDecimal minaPayFee) {
        this.minaPayFee = minaPayFee;
    }

    /**
     * 文章阅读数
     */
    public void setArticleInteractiveNum(final Long articleInteractiveNum) {
        this.articleInteractiveNum = articleInteractiveNum;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof StatBoardDataVo)) return false;
        final StatBoardDataVo other = (StatBoardDataVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$memberNum = this.getMemberNum();
        final Object other$memberNum = other.getMemberNum();
        if (this$memberNum == null ? other$memberNum != null : !this$memberNum.equals(other$memberNum)) return false;
        final Object this$userNum = this.getUserNum();
        final Object other$userNum = other.getUserNum();
        if (this$userNum == null ? other$userNum != null : !this$userNum.equals(other$userNum)) return false;
        final Object this$companyNum = this.getCompanyNum();
        final Object other$companyNum = other.getCompanyNum();
        if (this$companyNum == null ? other$companyNum != null : !this$companyNum.equals(other$companyNum)) return false;
        final Object this$activeNum = this.getActiveNum();
        final Object other$activeNum = other.getActiveNum();
        if (this$activeNum == null ? other$activeNum != null : !this$activeNum.equals(other$activeNum)) return false;
        final Object this$signUpNum = this.getSignUpNum();
        final Object other$signUpNum = other.getSignUpNum();
        if (this$signUpNum == null ? other$signUpNum != null : !this$signUpNum.equals(other$signUpNum)) return false;
        final Object this$articleInteractiveNum = this.getArticleInteractiveNum();
        final Object other$articleInteractiveNum = other.getArticleInteractiveNum();
        if (this$articleInteractiveNum == null ? other$articleInteractiveNum != null : !this$articleInteractiveNum.equals(other$articleInteractiveNum)) return false;
        final Object this$totalFee = this.getTotalFee();
        final Object other$totalFee = other.getTotalFee();
        if (this$totalFee == null ? other$totalFee != null : !this$totalFee.equals(other$totalFee)) return false;
        final Object this$minaPayFee = this.getMinaPayFee();
        final Object other$minaPayFee = other.getMinaPayFee();
        if (this$minaPayFee == null ? other$minaPayFee != null : !this$minaPayFee.equals(other$minaPayFee)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof StatBoardDataVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $memberNum = this.getMemberNum();
        result = result * PRIME + ($memberNum == null ? 43 : $memberNum.hashCode());
        final Object $userNum = this.getUserNum();
        result = result * PRIME + ($userNum == null ? 43 : $userNum.hashCode());
        final Object $companyNum = this.getCompanyNum();
        result = result * PRIME + ($companyNum == null ? 43 : $companyNum.hashCode());
        final Object $activeNum = this.getActiveNum();
        result = result * PRIME + ($activeNum == null ? 43 : $activeNum.hashCode());
        final Object $signUpNum = this.getSignUpNum();
        result = result * PRIME + ($signUpNum == null ? 43 : $signUpNum.hashCode());
        final Object $articleInteractiveNum = this.getArticleInteractiveNum();
        result = result * PRIME + ($articleInteractiveNum == null ? 43 : $articleInteractiveNum.hashCode());
        final Object $totalFee = this.getTotalFee();
        result = result * PRIME + ($totalFee == null ? 43 : $totalFee.hashCode());
        final Object $minaPayFee = this.getMinaPayFee();
        result = result * PRIME + ($minaPayFee == null ? 43 : $minaPayFee.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "StatBoardDataVo(memberNum=" + this.getMemberNum() + ", userNum=" + this.getUserNum() + ", companyNum=" + this.getCompanyNum() + ", activeNum=" + this.getActiveNum() + ", signUpNum=" + this.getSignUpNum() + ", totalFee=" + this.getTotalFee() + ", minaPayFee=" + this.getMinaPayFee() + ", articleInteractiveNum=" + this.getArticleInteractiveNum() + ")";
    }
}
