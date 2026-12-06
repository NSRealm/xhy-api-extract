package com.shy.db.bo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.shy.common.dto.BaseSearchBo;
import com.shy.common.dto.TenantShIdBody;
import javax.validation.constraints.NotNull;
import java.util.Arrays;
import java.util.List;

/**
 * @author lxl
 * @Description 证书搜索bo
 * @createTime 2024年03月18日 11:13:00
 */
public class CertSearchBo extends BaseSearchBo implements TenantShIdBody {
    @NotNull(message = "shId can\'t be null!")
    private Integer shId;
    private Integer certId;
    private Integer certType;
    /**
     * 证书状态，与列表「证书状态」列互斥：1已颁发 0未颁发 -1已作废 -2已下线
     */
    private Integer certStatus;
    private Boolean expired;
    private Boolean expireSoon;

    /**
     * 可排序字段：与证书列表页可点的「证书编号 / 颁发日期 / 到期日期」列保持一致。
     * 其它列即便在列配置里勾了可排序也不放行 —— 证书列表的排序片段是 mc.${sortField} 直接拼列名，
     * 放行未知列只会拼出 Unknown column。
     */
    @Override
    @JsonIgnore
    public List<String> getSortableFields() {
        return Arrays.asList("certNo", "awardTime", "expireTime");
    }

    public CertSearchBo() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Integer getCertId() {
        return this.certId;
    }

    public Integer getCertType() {
        return this.certType;
    }

    /**
     * 证书状态，与列表「证书状态」列互斥：1已颁发 0未颁发 -1已作废 -2已下线
     */
    public Integer getCertStatus() {
        return this.certStatus;
    }

    public Boolean getExpired() {
        return this.expired;
    }

    public Boolean getExpireSoon() {
        return this.expireSoon;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setCertId(final Integer certId) {
        this.certId = certId;
    }

    public void setCertType(final Integer certType) {
        this.certType = certType;
    }

    /**
     * 证书状态，与列表「证书状态」列互斥：1已颁发 0未颁发 -1已作废 -2已下线
     */
    public void setCertStatus(final Integer certStatus) {
        this.certStatus = certStatus;
    }

    public void setExpired(final Boolean expired) {
        this.expired = expired;
    }

    public void setExpireSoon(final Boolean expireSoon) {
        this.expireSoon = expireSoon;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CertSearchBo)) return false;
        final CertSearchBo other = (CertSearchBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$certId = this.getCertId();
        final Object other$certId = other.getCertId();
        if (this$certId == null ? other$certId != null : !this$certId.equals(other$certId)) return false;
        final Object this$certType = this.getCertType();
        final Object other$certType = other.getCertType();
        if (this$certType == null ? other$certType != null : !this$certType.equals(other$certType)) return false;
        final Object this$certStatus = this.getCertStatus();
        final Object other$certStatus = other.getCertStatus();
        if (this$certStatus == null ? other$certStatus != null : !this$certStatus.equals(other$certStatus)) return false;
        final Object this$expired = this.getExpired();
        final Object other$expired = other.getExpired();
        if (this$expired == null ? other$expired != null : !this$expired.equals(other$expired)) return false;
        final Object this$expireSoon = this.getExpireSoon();
        final Object other$expireSoon = other.getExpireSoon();
        if (this$expireSoon == null ? other$expireSoon != null : !this$expireSoon.equals(other$expireSoon)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CertSearchBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $certId = this.getCertId();
        result = result * PRIME + ($certId == null ? 43 : $certId.hashCode());
        final Object $certType = this.getCertType();
        result = result * PRIME + ($certType == null ? 43 : $certType.hashCode());
        final Object $certStatus = this.getCertStatus();
        result = result * PRIME + ($certStatus == null ? 43 : $certStatus.hashCode());
        final Object $expired = this.getExpired();
        result = result * PRIME + ($expired == null ? 43 : $expired.hashCode());
        final Object $expireSoon = this.getExpireSoon();
        result = result * PRIME + ($expireSoon == null ? 43 : $expireSoon.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CertSearchBo(shId=" + this.getShId() + ", certId=" + this.getCertId() + ", certType=" + this.getCertType() + ", certStatus=" + this.getCertStatus() + ", expired=" + this.getExpired() + ", expireSoon=" + this.getExpireSoon() + ")";
    }
}
