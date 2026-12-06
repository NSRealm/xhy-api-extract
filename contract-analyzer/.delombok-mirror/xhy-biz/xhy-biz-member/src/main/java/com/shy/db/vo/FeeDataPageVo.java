package com.shy.db.vo;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 会费（缴费记录）数据分页出参（open/ai/stat/feeData）。
 * <p>
 * 一行 = 一笔**已生效**缴费记录（`xhy_membership_payment.effective=1 AND deleted=0`）；
 * 只给原始数据，不做"已缴/未缴/应缴"这类口径计算（由 agent 自行判断，设计说明书 §6 v2）。
 */
public class FeeDataPageVo implements Serializable {
    private Integer total = 0;
    private Integer page = 1;
    private Integer size = 0;
    /**
     * 数据版本（同会员数据）：已生效缴费记录的 max id/行数/max update_time，供 agent 客户端缓存校验
     */
    private String dataVersion;
    private List<Row> rows;
    private static final long serialVersionUID = 1L;


    /**
     * 单笔缴费记录
     */
    public static class Row implements Serializable {
        /** 缴费记录 id */
        private Integer id;
        /** 会员 id（可与会员数据按 memberId 关联） */
        private Long memberId;
        /** 缴费对应的会员等级（职务）id */
        private Integer jobId;
        /** 实缴金额 */
        private BigDecimal payment;
        /** 覆盖期间起 */
        private Date startTime;
        /** 覆盖期间止（终身会费为 9999 年附近） */
        private Date endTime;
        /** 有效期至（更新会员 expire_time 用的那个时间） */
        private Date effectiveTime;
        /** 覆盖年数（按年缴费可大于 1；按届/多年模式可能为空） */
        private Integer payYears;
        /** 缴费期限类型（如 LIFETIME＝终身） */
        private String memberFeeTermType;
        /** 是否补差价（1 是，0 否，如等级变更补缴） */
        private Integer supplementFee;
        /** 记录创建时间（缴费时间口径） */
        private Date createTime;
        private static final long serialVersionUID = 1L;

        public Row() {
        }

        public Integer getId() {
            return this.id;
        }

        public Long getMemberId() {
            return this.memberId;
        }

        public Integer getJobId() {
            return this.jobId;
        }

        public BigDecimal getPayment() {
            return this.payment;
        }

        public Date getStartTime() {
            return this.startTime;
        }

        public Date getEndTime() {
            return this.endTime;
        }

        public Date getEffectiveTime() {
            return this.effectiveTime;
        }

        public Integer getPayYears() {
            return this.payYears;
        }

        public String getMemberFeeTermType() {
            return this.memberFeeTermType;
        }

        public Integer getSupplementFee() {
            return this.supplementFee;
        }

        public Date getCreateTime() {
            return this.createTime;
        }

        public void setId(final Integer id) {
            this.id = id;
        }

        public void setMemberId(final Long memberId) {
            this.memberId = memberId;
        }

        public void setJobId(final Integer jobId) {
            this.jobId = jobId;
        }

        public void setPayment(final BigDecimal payment) {
            this.payment = payment;
        }

        public void setStartTime(final Date startTime) {
            this.startTime = startTime;
        }

        public void setEndTime(final Date endTime) {
            this.endTime = endTime;
        }

        public void setEffectiveTime(final Date effectiveTime) {
            this.effectiveTime = effectiveTime;
        }

        public void setPayYears(final Integer payYears) {
            this.payYears = payYears;
        }

        public void setMemberFeeTermType(final String memberFeeTermType) {
            this.memberFeeTermType = memberFeeTermType;
        }

        public void setSupplementFee(final Integer supplementFee) {
            this.supplementFee = supplementFee;
        }

        public void setCreateTime(final Date createTime) {
            this.createTime = createTime;
        }

        @Override
        public boolean equals(final Object o) {
            if (o == this) return true;
            if (!(o instanceof FeeDataPageVo.Row)) return false;
            final FeeDataPageVo.Row other = (FeeDataPageVo.Row) o;
            if (!other.canEqual((Object) this)) return false;
            final Object this$id = this.getId();
            final Object other$id = other.getId();
            if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
            final Object this$memberId = this.getMemberId();
            final Object other$memberId = other.getMemberId();
            if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
            final Object this$jobId = this.getJobId();
            final Object other$jobId = other.getJobId();
            if (this$jobId == null ? other$jobId != null : !this$jobId.equals(other$jobId)) return false;
            final Object this$payYears = this.getPayYears();
            final Object other$payYears = other.getPayYears();
            if (this$payYears == null ? other$payYears != null : !this$payYears.equals(other$payYears)) return false;
            final Object this$supplementFee = this.getSupplementFee();
            final Object other$supplementFee = other.getSupplementFee();
            if (this$supplementFee == null ? other$supplementFee != null : !this$supplementFee.equals(other$supplementFee)) return false;
            final Object this$payment = this.getPayment();
            final Object other$payment = other.getPayment();
            if (this$payment == null ? other$payment != null : !this$payment.equals(other$payment)) return false;
            final Object this$startTime = this.getStartTime();
            final Object other$startTime = other.getStartTime();
            if (this$startTime == null ? other$startTime != null : !this$startTime.equals(other$startTime)) return false;
            final Object this$endTime = this.getEndTime();
            final Object other$endTime = other.getEndTime();
            if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
            final Object this$effectiveTime = this.getEffectiveTime();
            final Object other$effectiveTime = other.getEffectiveTime();
            if (this$effectiveTime == null ? other$effectiveTime != null : !this$effectiveTime.equals(other$effectiveTime)) return false;
            final Object this$memberFeeTermType = this.getMemberFeeTermType();
            final Object other$memberFeeTermType = other.getMemberFeeTermType();
            if (this$memberFeeTermType == null ? other$memberFeeTermType != null : !this$memberFeeTermType.equals(other$memberFeeTermType)) return false;
            final Object this$createTime = this.getCreateTime();
            final Object other$createTime = other.getCreateTime();
            if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
            return true;
        }

        protected boolean canEqual(final Object other) {
            return other instanceof FeeDataPageVo.Row;
        }

        @Override
        public int hashCode() {
            final int PRIME = 59;
            int result = 1;
            final Object $id = this.getId();
            result = result * PRIME + ($id == null ? 43 : $id.hashCode());
            final Object $memberId = this.getMemberId();
            result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
            final Object $jobId = this.getJobId();
            result = result * PRIME + ($jobId == null ? 43 : $jobId.hashCode());
            final Object $payYears = this.getPayYears();
            result = result * PRIME + ($payYears == null ? 43 : $payYears.hashCode());
            final Object $supplementFee = this.getSupplementFee();
            result = result * PRIME + ($supplementFee == null ? 43 : $supplementFee.hashCode());
            final Object $payment = this.getPayment();
            result = result * PRIME + ($payment == null ? 43 : $payment.hashCode());
            final Object $startTime = this.getStartTime();
            result = result * PRIME + ($startTime == null ? 43 : $startTime.hashCode());
            final Object $endTime = this.getEndTime();
            result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
            final Object $effectiveTime = this.getEffectiveTime();
            result = result * PRIME + ($effectiveTime == null ? 43 : $effectiveTime.hashCode());
            final Object $memberFeeTermType = this.getMemberFeeTermType();
            result = result * PRIME + ($memberFeeTermType == null ? 43 : $memberFeeTermType.hashCode());
            final Object $createTime = this.getCreateTime();
            result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
            return result;
        }

        @Override
        public String toString() {
            return "FeeDataPageVo.Row(id=" + this.getId() + ", memberId=" + this.getMemberId() + ", jobId=" + this.getJobId() + ", payment=" + this.getPayment() + ", startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ", effectiveTime=" + this.getEffectiveTime() + ", payYears=" + this.getPayYears() + ", memberFeeTermType=" + this.getMemberFeeTermType() + ", supplementFee=" + this.getSupplementFee() + ", createTime=" + this.getCreateTime() + ")";
        }
    }

    public FeeDataPageVo() {
    }

    public Integer getTotal() {
        return this.total;
    }

    public Integer getPage() {
        return this.page;
    }

    public Integer getSize() {
        return this.size;
    }

    /**
     * 数据版本（同会员数据）：已生效缴费记录的 max id/行数/max update_time，供 agent 客户端缓存校验
     */
    public String getDataVersion() {
        return this.dataVersion;
    }

    public List<Row> getRows() {
        return this.rows;
    }

    public void setTotal(final Integer total) {
        this.total = total;
    }

    public void setPage(final Integer page) {
        this.page = page;
    }

    public void setSize(final Integer size) {
        this.size = size;
    }

    /**
     * 数据版本（同会员数据）：已生效缴费记录的 max id/行数/max update_time，供 agent 客户端缓存校验
     */
    public void setDataVersion(final String dataVersion) {
        this.dataVersion = dataVersion;
    }

    public void setRows(final List<Row> rows) {
        this.rows = rows;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof FeeDataPageVo)) return false;
        final FeeDataPageVo other = (FeeDataPageVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$total = this.getTotal();
        final Object other$total = other.getTotal();
        if (this$total == null ? other$total != null : !this$total.equals(other$total)) return false;
        final Object this$page = this.getPage();
        final Object other$page = other.getPage();
        if (this$page == null ? other$page != null : !this$page.equals(other$page)) return false;
        final Object this$size = this.getSize();
        final Object other$size = other.getSize();
        if (this$size == null ? other$size != null : !this$size.equals(other$size)) return false;
        final Object this$dataVersion = this.getDataVersion();
        final Object other$dataVersion = other.getDataVersion();
        if (this$dataVersion == null ? other$dataVersion != null : !this$dataVersion.equals(other$dataVersion)) return false;
        final Object this$rows = this.getRows();
        final Object other$rows = other.getRows();
        if (this$rows == null ? other$rows != null : !this$rows.equals(other$rows)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof FeeDataPageVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $total = this.getTotal();
        result = result * PRIME + ($total == null ? 43 : $total.hashCode());
        final Object $page = this.getPage();
        result = result * PRIME + ($page == null ? 43 : $page.hashCode());
        final Object $size = this.getSize();
        result = result * PRIME + ($size == null ? 43 : $size.hashCode());
        final Object $dataVersion = this.getDataVersion();
        result = result * PRIME + ($dataVersion == null ? 43 : $dataVersion.hashCode());
        final Object $rows = this.getRows();
        result = result * PRIME + ($rows == null ? 43 : $rows.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "FeeDataPageVo(total=" + this.getTotal() + ", page=" + this.getPage() + ", size=" + this.getSize() + ", dataVersion=" + this.getDataVersion() + ", rows=" + this.getRows() + ")";
    }
}
