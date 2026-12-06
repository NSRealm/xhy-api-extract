package com.shy.common.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * @author lxl
 * @Description
 * @createTime 2025年07月16日 11:18:00
 */
public class CertAutoGenerateImgDto {
    private Integer shId;
    private Integer certId;
    private List<String> memberCertIds;
    private Integer recordId;
    /**
     * 任务来源：0人工/即时 1会员证同步
     */
    private Integer taskSource;

    CertAutoGenerateImgDto(final Integer shId, final Integer certId, final List<String> memberCertIds, final Integer recordId, final Integer taskSource) {
        this.shId = shId;
        this.certId = certId;
        this.memberCertIds = memberCertIds;
        this.recordId = recordId;
        this.taskSource = taskSource;
    }


    public static class CertAutoGenerateImgDtoBuilder {
        private Integer shId;
        private Integer certId;
        private List<String> memberCertIds;
        private Integer recordId;
        private Integer taskSource;

        CertAutoGenerateImgDtoBuilder() {
        }

        /**
         * @return {@code this}.
         */
        public CertAutoGenerateImgDto.CertAutoGenerateImgDtoBuilder shId(final Integer shId) {
            this.shId = shId;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public CertAutoGenerateImgDto.CertAutoGenerateImgDtoBuilder certId(final Integer certId) {
            this.certId = certId;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public CertAutoGenerateImgDto.CertAutoGenerateImgDtoBuilder memberCertIds(final List<String> memberCertIds) {
            this.memberCertIds = memberCertIds;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public CertAutoGenerateImgDto.CertAutoGenerateImgDtoBuilder recordId(final Integer recordId) {
            this.recordId = recordId;
            return this;
        }

        /**
         * 任务来源：0人工/即时 1会员证同步
         * @return {@code this}.
         */
        public CertAutoGenerateImgDto.CertAutoGenerateImgDtoBuilder taskSource(final Integer taskSource) {
            this.taskSource = taskSource;
            return this;
        }

        public CertAutoGenerateImgDto build() {
            return new CertAutoGenerateImgDto(this.shId, this.certId, this.memberCertIds, this.recordId, this.taskSource);
        }

        @Override
        public String toString() {
            return "CertAutoGenerateImgDto.CertAutoGenerateImgDtoBuilder(shId=" + this.shId + ", certId=" + this.certId + ", memberCertIds=" + this.memberCertIds + ", recordId=" + this.recordId + ", taskSource=" + this.taskSource + ")";
        }
    }

    public static CertAutoGenerateImgDto.CertAutoGenerateImgDtoBuilder builder() {
        return new CertAutoGenerateImgDto.CertAutoGenerateImgDtoBuilder();
    }

    public Integer getShId() {
        return this.shId;
    }

    public Integer getCertId() {
        return this.certId;
    }

    public List<String> getMemberCertIds() {
        return this.memberCertIds;
    }

    public Integer getRecordId() {
        return this.recordId;
    }

    /**
     * 任务来源：0人工/即时 1会员证同步
     */
    public Integer getTaskSource() {
        return this.taskSource;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setCertId(final Integer certId) {
        this.certId = certId;
    }

    public void setMemberCertIds(final List<String> memberCertIds) {
        this.memberCertIds = memberCertIds;
    }

    public void setRecordId(final Integer recordId) {
        this.recordId = recordId;
    }

    /**
     * 任务来源：0人工/即时 1会员证同步
     */
    public void setTaskSource(final Integer taskSource) {
        this.taskSource = taskSource;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CertAutoGenerateImgDto)) return false;
        final CertAutoGenerateImgDto other = (CertAutoGenerateImgDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$certId = this.getCertId();
        final Object other$certId = other.getCertId();
        if (this$certId == null ? other$certId != null : !this$certId.equals(other$certId)) return false;
        final Object this$recordId = this.getRecordId();
        final Object other$recordId = other.getRecordId();
        if (this$recordId == null ? other$recordId != null : !this$recordId.equals(other$recordId)) return false;
        final Object this$taskSource = this.getTaskSource();
        final Object other$taskSource = other.getTaskSource();
        if (this$taskSource == null ? other$taskSource != null : !this$taskSource.equals(other$taskSource)) return false;
        final Object this$memberCertIds = this.getMemberCertIds();
        final Object other$memberCertIds = other.getMemberCertIds();
        if (this$memberCertIds == null ? other$memberCertIds != null : !this$memberCertIds.equals(other$memberCertIds)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CertAutoGenerateImgDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $certId = this.getCertId();
        result = result * PRIME + ($certId == null ? 43 : $certId.hashCode());
        final Object $recordId = this.getRecordId();
        result = result * PRIME + ($recordId == null ? 43 : $recordId.hashCode());
        final Object $taskSource = this.getTaskSource();
        result = result * PRIME + ($taskSource == null ? 43 : $taskSource.hashCode());
        final Object $memberCertIds = this.getMemberCertIds();
        result = result * PRIME + ($memberCertIds == null ? 43 : $memberCertIds.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CertAutoGenerateImgDto(shId=" + this.getShId() + ", certId=" + this.getCertId() + ", memberCertIds=" + this.getMemberCertIds() + ", recordId=" + this.getRecordId() + ", taskSource=" + this.getTaskSource() + ")";
    }
}
