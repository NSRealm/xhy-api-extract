package com.shy.db.spi.order;

import java.util.List;

/**
 * 订单列表业务过滤条件（跨域 SPI 契约 DTO）：
 * 支付核心把业务侧过滤条件（分会/签到状态/参会人/主体名搜索）打包给各业务域，
 * 由业务域反查匹配的支付单 id，核心查询再以 pn.id in (...) 收口，避免支付模块 JOIN 业务表。
 *
 * @author lxl
 */
public class PaySearchFilter {
    /**
     * 订单类型（决定由哪个业务域承接过滤，null 表示全部订单视图）
     */
    private Integer orderType;
    /**
     * 报名票种 id（由 signup 域反查对应支付单）
     */
    private Long feeId;
    /**
     * 会员所属分会 id（仅会费列表 orderType=1 有效，由 member 域反查；其他类型走 pn.branch_id 本表列）
     */
    private Integer branchId;
    /**
     * 报名签到状态（仅活动/培训/考试报名 3/5/6 有效，由 signup 域反查）
     */
    private Integer checkStatus;
    /**
     * 参会人/报名人 id 列表（仅 3/5/6 有效，由 signup 域反查并保留支付人 OR 参会人语义）
     */
    private List<Long> userIds;
    /**
     * 展示主体名称模糊搜索（会费/入会由 member 域反查，报名类由 signup 域反查）
     */
    private String memberName;

    public PaySearchFilter() {
    }

    /**
     * 订单类型（决定由哪个业务域承接过滤，null 表示全部订单视图）
     */
    public Integer getOrderType() {
        return this.orderType;
    }

    /**
     * 报名票种 id（由 signup 域反查对应支付单）
     */
    public Long getFeeId() {
        return this.feeId;
    }

    /**
     * 会员所属分会 id（仅会费列表 orderType=1 有效，由 member 域反查；其他类型走 pn.branch_id 本表列）
     */
    public Integer getBranchId() {
        return this.branchId;
    }

    /**
     * 报名签到状态（仅活动/培训/考试报名 3/5/6 有效，由 signup 域反查）
     */
    public Integer getCheckStatus() {
        return this.checkStatus;
    }

    /**
     * 参会人/报名人 id 列表（仅 3/5/6 有效，由 signup 域反查并保留支付人 OR 参会人语义）
     */
    public List<Long> getUserIds() {
        return this.userIds;
    }

    /**
     * 展示主体名称模糊搜索（会费/入会由 member 域反查，报名类由 signup 域反查）
     */
    public String getMemberName() {
        return this.memberName;
    }

    /**
     * 订单类型（决定由哪个业务域承接过滤，null 表示全部订单视图）
     */
    public void setOrderType(final Integer orderType) {
        this.orderType = orderType;
    }

    /**
     * 报名票种 id（由 signup 域反查对应支付单）
     */
    public void setFeeId(final Long feeId) {
        this.feeId = feeId;
    }

    /**
     * 会员所属分会 id（仅会费列表 orderType=1 有效，由 member 域反查；其他类型走 pn.branch_id 本表列）
     */
    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    /**
     * 报名签到状态（仅活动/培训/考试报名 3/5/6 有效，由 signup 域反查）
     */
    public void setCheckStatus(final Integer checkStatus) {
        this.checkStatus = checkStatus;
    }

    /**
     * 参会人/报名人 id 列表（仅 3/5/6 有效，由 signup 域反查并保留支付人 OR 参会人语义）
     */
    public void setUserIds(final List<Long> userIds) {
        this.userIds = userIds;
    }

    /**
     * 展示主体名称模糊搜索（会费/入会由 member 域反查，报名类由 signup 域反查）
     */
    public void setMemberName(final String memberName) {
        this.memberName = memberName;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof PaySearchFilter)) return false;
        final PaySearchFilter other = (PaySearchFilter) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$orderType = this.getOrderType();
        final Object other$orderType = other.getOrderType();
        if (this$orderType == null ? other$orderType != null : !this$orderType.equals(other$orderType)) return false;
        final Object this$feeId = this.getFeeId();
        final Object other$feeId = other.getFeeId();
        if (this$feeId == null ? other$feeId != null : !this$feeId.equals(other$feeId)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$checkStatus = this.getCheckStatus();
        final Object other$checkStatus = other.getCheckStatus();
        if (this$checkStatus == null ? other$checkStatus != null : !this$checkStatus.equals(other$checkStatus)) return false;
        final Object this$userIds = this.getUserIds();
        final Object other$userIds = other.getUserIds();
        if (this$userIds == null ? other$userIds != null : !this$userIds.equals(other$userIds)) return false;
        final Object this$memberName = this.getMemberName();
        final Object other$memberName = other.getMemberName();
        if (this$memberName == null ? other$memberName != null : !this$memberName.equals(other$memberName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof PaySearchFilter;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $orderType = this.getOrderType();
        result = result * PRIME + ($orderType == null ? 43 : $orderType.hashCode());
        final Object $feeId = this.getFeeId();
        result = result * PRIME + ($feeId == null ? 43 : $feeId.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $checkStatus = this.getCheckStatus();
        result = result * PRIME + ($checkStatus == null ? 43 : $checkStatus.hashCode());
        final Object $userIds = this.getUserIds();
        result = result * PRIME + ($userIds == null ? 43 : $userIds.hashCode());
        final Object $memberName = this.getMemberName();
        result = result * PRIME + ($memberName == null ? 43 : $memberName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "PaySearchFilter(orderType=" + this.getOrderType() + ", feeId=" + this.getFeeId() + ", branchId=" + this.getBranchId() + ", checkStatus=" + this.getCheckStatus() + ", userIds=" + this.getUserIds() + ", memberName=" + this.getMemberName() + ")";
    }
}
