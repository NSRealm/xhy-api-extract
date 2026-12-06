package com.shy.db.dto;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Map;

/**
 * @author lxl
 * @Description 证书费用dto
 * @createTime 2023年05月04日 10:28:00
 */
public class CertFee {
    @NotNull(message = "certId can\'t be null!")
    private Integer certId;
    /**
     * 证书费用
     */
    @NotNull(message = "certFee can\'t be null!")
    private BigDecimal certFee;
    /**
     * 证书等级对应费用
     */
    private Map<String, BigDecimal> levelFees;

    public CertFee() {
    }

    public Integer getCertId() {
        return this.certId;
    }

    /**
     * 证书费用
     */
    public BigDecimal getCertFee() {
        return this.certFee;
    }

    /**
     * 证书等级对应费用
     */
    public Map<String, BigDecimal> getLevelFees() {
        return this.levelFees;
    }

    public void setCertId(final Integer certId) {
        this.certId = certId;
    }

    /**
     * 证书费用
     */
    public void setCertFee(final BigDecimal certFee) {
        this.certFee = certFee;
    }

    /**
     * 证书等级对应费用
     */
    public void setLevelFees(final Map<String, BigDecimal> levelFees) {
        this.levelFees = levelFees;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CertFee)) return false;
        final CertFee other = (CertFee) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$certId = this.getCertId();
        final Object other$certId = other.getCertId();
        if (this$certId == null ? other$certId != null : !this$certId.equals(other$certId)) return false;
        final Object this$certFee = this.getCertFee();
        final Object other$certFee = other.getCertFee();
        if (this$certFee == null ? other$certFee != null : !this$certFee.equals(other$certFee)) return false;
        final Object this$levelFees = this.getLevelFees();
        final Object other$levelFees = other.getLevelFees();
        if (this$levelFees == null ? other$levelFees != null : !this$levelFees.equals(other$levelFees)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CertFee;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $certId = this.getCertId();
        result = result * PRIME + ($certId == null ? 43 : $certId.hashCode());
        final Object $certFee = this.getCertFee();
        result = result * PRIME + ($certFee == null ? 43 : $certFee.hashCode());
        final Object $levelFees = this.getLevelFees();
        result = result * PRIME + ($levelFees == null ? 43 : $levelFees.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CertFee(certId=" + this.getCertId() + ", certFee=" + this.getCertFee() + ", levelFees=" + this.getLevelFees() + ")";
    }
}
