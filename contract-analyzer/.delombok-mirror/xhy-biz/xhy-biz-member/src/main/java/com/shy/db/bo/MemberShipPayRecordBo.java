package com.shy.db.bo;

import com.shy.db.vo.ZpMemShipNotifyList;
import java.math.BigDecimal;
import java.util.List;

/**
 * @author lxl
 * @Description
 * @createTime 2023年01月11日 16:03:00
 */
public class MemberShipPayRecordBo {
    private List<ZpMemShipNotifyList> list;
    private BigDecimal memFeeSum;

    MemberShipPayRecordBo(final List<ZpMemShipNotifyList> list, final BigDecimal memFeeSum) {
        this.list = list;
        this.memFeeSum = memFeeSum;
    }


    public static class MemberShipPayRecordBoBuilder {
        private List<ZpMemShipNotifyList> list;
        private BigDecimal memFeeSum;

        MemberShipPayRecordBoBuilder() {
        }

        /**
         * @return {@code this}.
         */
        public MemberShipPayRecordBo.MemberShipPayRecordBoBuilder list(final List<ZpMemShipNotifyList> list) {
            this.list = list;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public MemberShipPayRecordBo.MemberShipPayRecordBoBuilder memFeeSum(final BigDecimal memFeeSum) {
            this.memFeeSum = memFeeSum;
            return this;
        }

        public MemberShipPayRecordBo build() {
            return new MemberShipPayRecordBo(this.list, this.memFeeSum);
        }

        @Override
        public String toString() {
            return "MemberShipPayRecordBo.MemberShipPayRecordBoBuilder(list=" + this.list + ", memFeeSum=" + this.memFeeSum + ")";
        }
    }

    public static MemberShipPayRecordBo.MemberShipPayRecordBoBuilder builder() {
        return new MemberShipPayRecordBo.MemberShipPayRecordBoBuilder();
    }

    public List<ZpMemShipNotifyList> getList() {
        return this.list;
    }

    public BigDecimal getMemFeeSum() {
        return this.memFeeSum;
    }

    public void setList(final List<ZpMemShipNotifyList> list) {
        this.list = list;
    }

    public void setMemFeeSum(final BigDecimal memFeeSum) {
        this.memFeeSum = memFeeSum;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberShipPayRecordBo)) return false;
        final MemberShipPayRecordBo other = (MemberShipPayRecordBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$list = this.getList();
        final Object other$list = other.getList();
        if (this$list == null ? other$list != null : !this$list.equals(other$list)) return false;
        final Object this$memFeeSum = this.getMemFeeSum();
        final Object other$memFeeSum = other.getMemFeeSum();
        if (this$memFeeSum == null ? other$memFeeSum != null : !this$memFeeSum.equals(other$memFeeSum)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberShipPayRecordBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $list = this.getList();
        result = result * PRIME + ($list == null ? 43 : $list.hashCode());
        final Object $memFeeSum = this.getMemFeeSum();
        result = result * PRIME + ($memFeeSum == null ? 43 : $memFeeSum.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberShipPayRecordBo(list=" + this.getList() + ", memFeeSum=" + this.getMemFeeSum() + ")";
    }
}
