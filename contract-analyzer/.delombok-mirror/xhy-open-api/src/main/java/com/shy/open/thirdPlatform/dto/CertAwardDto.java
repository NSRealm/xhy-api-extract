package com.shy.open.thirdPlatform.dto;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author lxl
 * @Description 生成证书请求实体类
 * @createTime 2023年01月10日 17:19:00
 */
public class CertAwardDto {
    @NotNull(message = "userId can\'t be null!")
    private Long userId;
    @NotNull(message = "certId can\'t be null!")
    private Integer certId;
    private String activityNumber;
    private List<PermitResult> certInfos;

    public CertAwardDto() {
    }

    public Long getUserId() {
        return this.userId;
    }

    public Integer getCertId() {
        return this.certId;
    }

    public String getActivityNumber() {
        return this.activityNumber;
    }

    public List<PermitResult> getCertInfos() {
        return this.certInfos;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setCertId(final Integer certId) {
        this.certId = certId;
    }

    public void setActivityNumber(final String activityNumber) {
        this.activityNumber = activityNumber;
    }

    public void setCertInfos(final List<PermitResult> certInfos) {
        this.certInfos = certInfos;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CertAwardDto)) return false;
        final CertAwardDto other = (CertAwardDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$certId = this.getCertId();
        final Object other$certId = other.getCertId();
        if (this$certId == null ? other$certId != null : !this$certId.equals(other$certId)) return false;
        final Object this$activityNumber = this.getActivityNumber();
        final Object other$activityNumber = other.getActivityNumber();
        if (this$activityNumber == null ? other$activityNumber != null : !this$activityNumber.equals(other$activityNumber)) return false;
        final Object this$certInfos = this.getCertInfos();
        final Object other$certInfos = other.getCertInfos();
        if (this$certInfos == null ? other$certInfos != null : !this$certInfos.equals(other$certInfos)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CertAwardDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $certId = this.getCertId();
        result = result * PRIME + ($certId == null ? 43 : $certId.hashCode());
        final Object $activityNumber = this.getActivityNumber();
        result = result * PRIME + ($activityNumber == null ? 43 : $activityNumber.hashCode());
        final Object $certInfos = this.getCertInfos();
        result = result * PRIME + ($certInfos == null ? 43 : $certInfos.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CertAwardDto(userId=" + this.getUserId() + ", certId=" + this.getCertId() + ", activityNumber=" + this.getActivityNumber() + ", certInfos=" + this.getCertInfos() + ")";
    }
}
