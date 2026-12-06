package com.shy.db.vo;

/**
 * 会员视图「证书列表」的 tab 计数（Task 4132）。
 * <p>
 * {@code total} 是可展示的有效证书数（含已下线）；{@code recordTotal} 是同一归属下未过状态筛选的记录数，
 * 仅当前 tab 的可展示数为 0 时才统计，前端用它展示「另有 N 条未审核通过/未颁发/已作废已隐藏」。
 */
public class MemberViewCertTabVo {
    /**
     * 证书类型 1单位 2个人
     */
    private Integer certType;
    private String label;
    private Integer total;
    private Integer recordTotal;
    /**
     * 当前会员类型是否允许该 tab（个人会员的「单位」tab 为 false）
     */
    private Boolean available;

    public static MemberViewCertTabVo of(Integer certType, String label, boolean available, int total, int recordTotal) {
        MemberViewCertTabVo vo = new MemberViewCertTabVo();
        vo.setCertType(certType);
        vo.setLabel(label);
        vo.setAvailable(available);
        vo.setTotal(total);
        vo.setRecordTotal(recordTotal);
        return vo;
    }

    public MemberViewCertTabVo() {
    }

    /**
     * 证书类型 1单位 2个人
     */
    public Integer getCertType() {
        return this.certType;
    }

    public String getLabel() {
        return this.label;
    }

    public Integer getTotal() {
        return this.total;
    }

    public Integer getRecordTotal() {
        return this.recordTotal;
    }

    /**
     * 当前会员类型是否允许该 tab（个人会员的「单位」tab 为 false）
     */
    public Boolean getAvailable() {
        return this.available;
    }

    /**
     * 证书类型 1单位 2个人
     */
    public void setCertType(final Integer certType) {
        this.certType = certType;
    }

    public void setLabel(final String label) {
        this.label = label;
    }

    public void setTotal(final Integer total) {
        this.total = total;
    }

    public void setRecordTotal(final Integer recordTotal) {
        this.recordTotal = recordTotal;
    }

    /**
     * 当前会员类型是否允许该 tab（个人会员的「单位」tab 为 false）
     */
    public void setAvailable(final Boolean available) {
        this.available = available;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberViewCertTabVo)) return false;
        final MemberViewCertTabVo other = (MemberViewCertTabVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$certType = this.getCertType();
        final Object other$certType = other.getCertType();
        if (this$certType == null ? other$certType != null : !this$certType.equals(other$certType)) return false;
        final Object this$total = this.getTotal();
        final Object other$total = other.getTotal();
        if (this$total == null ? other$total != null : !this$total.equals(other$total)) return false;
        final Object this$recordTotal = this.getRecordTotal();
        final Object other$recordTotal = other.getRecordTotal();
        if (this$recordTotal == null ? other$recordTotal != null : !this$recordTotal.equals(other$recordTotal)) return false;
        final Object this$available = this.getAvailable();
        final Object other$available = other.getAvailable();
        if (this$available == null ? other$available != null : !this$available.equals(other$available)) return false;
        final Object this$label = this.getLabel();
        final Object other$label = other.getLabel();
        if (this$label == null ? other$label != null : !this$label.equals(other$label)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberViewCertTabVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $certType = this.getCertType();
        result = result * PRIME + ($certType == null ? 43 : $certType.hashCode());
        final Object $total = this.getTotal();
        result = result * PRIME + ($total == null ? 43 : $total.hashCode());
        final Object $recordTotal = this.getRecordTotal();
        result = result * PRIME + ($recordTotal == null ? 43 : $recordTotal.hashCode());
        final Object $available = this.getAvailable();
        result = result * PRIME + ($available == null ? 43 : $available.hashCode());
        final Object $label = this.getLabel();
        result = result * PRIME + ($label == null ? 43 : $label.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberViewCertTabVo(certType=" + this.getCertType() + ", label=" + this.getLabel() + ", total=" + this.getTotal() + ", recordTotal=" + this.getRecordTotal() + ", available=" + this.getAvailable() + ")";
    }
}
