package com.shy.db.vo;

import java.io.Serializable;
import java.util.List;

/**
 * 任职缴费统计分页出参（task4160）。
 *
 * <p>{@code sessionNum}/{@code startYear}/{@code endYear} 为空表示该机构没有当前届，前端据此提示且不渲染年份列。</p>
 *
 * @author chengzhihui
 * @date 2026/11/26
 */
public class OfferPayStatPageVo implements Serializable {
    /**
     * 统计的机构 id，0 = 总会
     */
    private Integer branchId;
    /**
     * 机构名称
     */
    private String branchName;
    /**
     * 当前届 id
     */
    private Long sessionId;
    /**
     * 当前届届数
     */
    private Integer sessionNum;
    /**
     * 年份列起始年（当前届开始时间的年份）
     */
    private Integer startYear;
    /**
     * 年份列结束年（当前届结束时间的年份）
     */
    private Integer endYear;
    /**
     * 任职行
     */
    private List<OfferPayStatRowVo> list;
    /**
     * 总条数
     */
    private Integer total;
    private static final long serialVersionUID = 1L;

    public OfferPayStatPageVo() {
    }

    /**
     * 统计的机构 id，0 = 总会
     */
    public Integer getBranchId() {
        return this.branchId;
    }

    /**
     * 机构名称
     */
    public String getBranchName() {
        return this.branchName;
    }

    /**
     * 当前届 id
     */
    public Long getSessionId() {
        return this.sessionId;
    }

    /**
     * 当前届届数
     */
    public Integer getSessionNum() {
        return this.sessionNum;
    }

    /**
     * 年份列起始年（当前届开始时间的年份）
     */
    public Integer getStartYear() {
        return this.startYear;
    }

    /**
     * 年份列结束年（当前届结束时间的年份）
     */
    public Integer getEndYear() {
        return this.endYear;
    }

    /**
     * 任职行
     */
    public List<OfferPayStatRowVo> getList() {
        return this.list;
    }

    /**
     * 总条数
     */
    public Integer getTotal() {
        return this.total;
    }

    /**
     * 统计的机构 id，0 = 总会
     */
    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    /**
     * 机构名称
     */
    public void setBranchName(final String branchName) {
        this.branchName = branchName;
    }

    /**
     * 当前届 id
     */
    public void setSessionId(final Long sessionId) {
        this.sessionId = sessionId;
    }

    /**
     * 当前届届数
     */
    public void setSessionNum(final Integer sessionNum) {
        this.sessionNum = sessionNum;
    }

    /**
     * 年份列起始年（当前届开始时间的年份）
     */
    public void setStartYear(final Integer startYear) {
        this.startYear = startYear;
    }

    /**
     * 年份列结束年（当前届结束时间的年份）
     */
    public void setEndYear(final Integer endYear) {
        this.endYear = endYear;
    }

    /**
     * 任职行
     */
    public void setList(final List<OfferPayStatRowVo> list) {
        this.list = list;
    }

    /**
     * 总条数
     */
    public void setTotal(final Integer total) {
        this.total = total;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof OfferPayStatPageVo)) return false;
        final OfferPayStatPageVo other = (OfferPayStatPageVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$sessionId = this.getSessionId();
        final Object other$sessionId = other.getSessionId();
        if (this$sessionId == null ? other$sessionId != null : !this$sessionId.equals(other$sessionId)) return false;
        final Object this$sessionNum = this.getSessionNum();
        final Object other$sessionNum = other.getSessionNum();
        if (this$sessionNum == null ? other$sessionNum != null : !this$sessionNum.equals(other$sessionNum)) return false;
        final Object this$startYear = this.getStartYear();
        final Object other$startYear = other.getStartYear();
        if (this$startYear == null ? other$startYear != null : !this$startYear.equals(other$startYear)) return false;
        final Object this$endYear = this.getEndYear();
        final Object other$endYear = other.getEndYear();
        if (this$endYear == null ? other$endYear != null : !this$endYear.equals(other$endYear)) return false;
        final Object this$total = this.getTotal();
        final Object other$total = other.getTotal();
        if (this$total == null ? other$total != null : !this$total.equals(other$total)) return false;
        final Object this$branchName = this.getBranchName();
        final Object other$branchName = other.getBranchName();
        if (this$branchName == null ? other$branchName != null : !this$branchName.equals(other$branchName)) return false;
        final Object this$list = this.getList();
        final Object other$list = other.getList();
        if (this$list == null ? other$list != null : !this$list.equals(other$list)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof OfferPayStatPageVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $sessionId = this.getSessionId();
        result = result * PRIME + ($sessionId == null ? 43 : $sessionId.hashCode());
        final Object $sessionNum = this.getSessionNum();
        result = result * PRIME + ($sessionNum == null ? 43 : $sessionNum.hashCode());
        final Object $startYear = this.getStartYear();
        result = result * PRIME + ($startYear == null ? 43 : $startYear.hashCode());
        final Object $endYear = this.getEndYear();
        result = result * PRIME + ($endYear == null ? 43 : $endYear.hashCode());
        final Object $total = this.getTotal();
        result = result * PRIME + ($total == null ? 43 : $total.hashCode());
        final Object $branchName = this.getBranchName();
        result = result * PRIME + ($branchName == null ? 43 : $branchName.hashCode());
        final Object $list = this.getList();
        result = result * PRIME + ($list == null ? 43 : $list.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "OfferPayStatPageVo(branchId=" + this.getBranchId() + ", branchName=" + this.getBranchName() + ", sessionId=" + this.getSessionId() + ", sessionNum=" + this.getSessionNum() + ", startYear=" + this.getStartYear() + ", endYear=" + this.getEndYear() + ", list=" + this.getList() + ", total=" + this.getTotal() + ")";
    }
}
