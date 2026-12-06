package com.shy.common.dto;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author lxl
 * @Description
 * @createTime 2024年08月30日 14:59:00
 */
public class MemberCertImgDto {
    @NotNull
    private Long memberCertId;
    @NotNull
    private List<String> certImages;
    @NotNull
    private Integer recordId;

    public MemberCertImgDto() {
    }

    public Long getMemberCertId() {
        return this.memberCertId;
    }

    public List<String> getCertImages() {
        return this.certImages;
    }

    public Integer getRecordId() {
        return this.recordId;
    }

    public void setMemberCertId(final Long memberCertId) {
        this.memberCertId = memberCertId;
    }

    public void setCertImages(final List<String> certImages) {
        this.certImages = certImages;
    }

    public void setRecordId(final Integer recordId) {
        this.recordId = recordId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberCertImgDto)) return false;
        final MemberCertImgDto other = (MemberCertImgDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$memberCertId = this.getMemberCertId();
        final Object other$memberCertId = other.getMemberCertId();
        if (this$memberCertId == null ? other$memberCertId != null : !this$memberCertId.equals(other$memberCertId)) return false;
        final Object this$recordId = this.getRecordId();
        final Object other$recordId = other.getRecordId();
        if (this$recordId == null ? other$recordId != null : !this$recordId.equals(other$recordId)) return false;
        final Object this$certImages = this.getCertImages();
        final Object other$certImages = other.getCertImages();
        if (this$certImages == null ? other$certImages != null : !this$certImages.equals(other$certImages)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberCertImgDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $memberCertId = this.getMemberCertId();
        result = result * PRIME + ($memberCertId == null ? 43 : $memberCertId.hashCode());
        final Object $recordId = this.getRecordId();
        result = result * PRIME + ($recordId == null ? 43 : $recordId.hashCode());
        final Object $certImages = this.getCertImages();
        result = result * PRIME + ($certImages == null ? 43 : $certImages.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberCertImgDto(memberCertId=" + this.getMemberCertId() + ", certImages=" + this.getCertImages() + ", recordId=" + this.getRecordId() + ")";
    }
}
