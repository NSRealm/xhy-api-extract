package com.shy.common.process.dto;

import javax.validation.constraints.NotNull;

/**
 * 启动流程请求参数。
 *
 * @author lxl
 * @since 2026-06-29
 */
public class StartProcessRequest {
    @NotNull(message = "shId不能为空")
    private Integer shId;
    @NotNull(message = "subjectId不能为空")
    private Long subjectId;
    /**
     * 父业务id，目前仅项目申报使用，记录申报主题id
     */
    private Long parentSubjectId;
    @NotNull(message = "processType不能为空")
    private Integer processType;
    @NotNull(message = "processTemplateId不能为空")
    private Integer processTemplateId;
    @NotNull(message = "applyUserId不能为空")
    private Long applyUserId;
    /**
     * 审核单位ID（可选）
     */
    private Long auditCompany;


    public static class StartProcessRequestBuilder {
        private Integer shId;
        private Long subjectId;
        private Long parentSubjectId;
        private Integer processType;
        private Integer processTemplateId;
        private Long applyUserId;
        private Long auditCompany;

        StartProcessRequestBuilder() {
        }

        /**
         * @return {@code this}.
         */
        public StartProcessRequest.StartProcessRequestBuilder shId(final Integer shId) {
            this.shId = shId;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public StartProcessRequest.StartProcessRequestBuilder subjectId(final Long subjectId) {
            this.subjectId = subjectId;
            return this;
        }

        /**
         * 父业务id，目前仅项目申报使用，记录申报主题id
         * @return {@code this}.
         */
        public StartProcessRequest.StartProcessRequestBuilder parentSubjectId(final Long parentSubjectId) {
            this.parentSubjectId = parentSubjectId;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public StartProcessRequest.StartProcessRequestBuilder processType(final Integer processType) {
            this.processType = processType;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public StartProcessRequest.StartProcessRequestBuilder processTemplateId(final Integer processTemplateId) {
            this.processTemplateId = processTemplateId;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public StartProcessRequest.StartProcessRequestBuilder applyUserId(final Long applyUserId) {
            this.applyUserId = applyUserId;
            return this;
        }

        /**
         * 审核单位ID（可选）
         * @return {@code this}.
         */
        public StartProcessRequest.StartProcessRequestBuilder auditCompany(final Long auditCompany) {
            this.auditCompany = auditCompany;
            return this;
        }

        public StartProcessRequest build() {
            return new StartProcessRequest(this.shId, this.subjectId, this.parentSubjectId, this.processType, this.processTemplateId, this.applyUserId, this.auditCompany);
        }

        @Override
        public String toString() {
            return "StartProcessRequest.StartProcessRequestBuilder(shId=" + this.shId + ", subjectId=" + this.subjectId + ", parentSubjectId=" + this.parentSubjectId + ", processType=" + this.processType + ", processTemplateId=" + this.processTemplateId + ", applyUserId=" + this.applyUserId + ", auditCompany=" + this.auditCompany + ")";
        }
    }

    public static StartProcessRequest.StartProcessRequestBuilder builder() {
        return new StartProcessRequest.StartProcessRequestBuilder();
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getSubjectId() {
        return this.subjectId;
    }

    /**
     * 父业务id，目前仅项目申报使用，记录申报主题id
     */
    public Long getParentSubjectId() {
        return this.parentSubjectId;
    }

    public Integer getProcessType() {
        return this.processType;
    }

    public Integer getProcessTemplateId() {
        return this.processTemplateId;
    }

    public Long getApplyUserId() {
        return this.applyUserId;
    }

    /**
     * 审核单位ID（可选）
     */
    public Long getAuditCompany() {
        return this.auditCompany;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
    }

    /**
     * 父业务id，目前仅项目申报使用，记录申报主题id
     */
    public void setParentSubjectId(final Long parentSubjectId) {
        this.parentSubjectId = parentSubjectId;
    }

    public void setProcessType(final Integer processType) {
        this.processType = processType;
    }

    public void setProcessTemplateId(final Integer processTemplateId) {
        this.processTemplateId = processTemplateId;
    }

    public void setApplyUserId(final Long applyUserId) {
        this.applyUserId = applyUserId;
    }

    /**
     * 审核单位ID（可选）
     */
    public void setAuditCompany(final Long auditCompany) {
        this.auditCompany = auditCompany;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof StartProcessRequest)) return false;
        final StartProcessRequest other = (StartProcessRequest) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$subjectId = this.getSubjectId();
        final Object other$subjectId = other.getSubjectId();
        if (this$subjectId == null ? other$subjectId != null : !this$subjectId.equals(other$subjectId)) return false;
        final Object this$parentSubjectId = this.getParentSubjectId();
        final Object other$parentSubjectId = other.getParentSubjectId();
        if (this$parentSubjectId == null ? other$parentSubjectId != null : !this$parentSubjectId.equals(other$parentSubjectId)) return false;
        final Object this$processType = this.getProcessType();
        final Object other$processType = other.getProcessType();
        if (this$processType == null ? other$processType != null : !this$processType.equals(other$processType)) return false;
        final Object this$processTemplateId = this.getProcessTemplateId();
        final Object other$processTemplateId = other.getProcessTemplateId();
        if (this$processTemplateId == null ? other$processTemplateId != null : !this$processTemplateId.equals(other$processTemplateId)) return false;
        final Object this$applyUserId = this.getApplyUserId();
        final Object other$applyUserId = other.getApplyUserId();
        if (this$applyUserId == null ? other$applyUserId != null : !this$applyUserId.equals(other$applyUserId)) return false;
        final Object this$auditCompany = this.getAuditCompany();
        final Object other$auditCompany = other.getAuditCompany();
        if (this$auditCompany == null ? other$auditCompany != null : !this$auditCompany.equals(other$auditCompany)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof StartProcessRequest;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $subjectId = this.getSubjectId();
        result = result * PRIME + ($subjectId == null ? 43 : $subjectId.hashCode());
        final Object $parentSubjectId = this.getParentSubjectId();
        result = result * PRIME + ($parentSubjectId == null ? 43 : $parentSubjectId.hashCode());
        final Object $processType = this.getProcessType();
        result = result * PRIME + ($processType == null ? 43 : $processType.hashCode());
        final Object $processTemplateId = this.getProcessTemplateId();
        result = result * PRIME + ($processTemplateId == null ? 43 : $processTemplateId.hashCode());
        final Object $applyUserId = this.getApplyUserId();
        result = result * PRIME + ($applyUserId == null ? 43 : $applyUserId.hashCode());
        final Object $auditCompany = this.getAuditCompany();
        result = result * PRIME + ($auditCompany == null ? 43 : $auditCompany.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "StartProcessRequest(shId=" + this.getShId() + ", subjectId=" + this.getSubjectId() + ", parentSubjectId=" + this.getParentSubjectId() + ", processType=" + this.getProcessType() + ", processTemplateId=" + this.getProcessTemplateId() + ", applyUserId=" + this.getApplyUserId() + ", auditCompany=" + this.getAuditCompany() + ")";
    }

    public StartProcessRequest() {
    }

    public StartProcessRequest(final Integer shId, final Long subjectId, final Long parentSubjectId, final Integer processType, final Integer processTemplateId, final Long applyUserId, final Long auditCompany) {
        this.shId = shId;
        this.subjectId = subjectId;
        this.parentSubjectId = parentSubjectId;
        this.processType = processType;
        this.processTemplateId = processTemplateId;
        this.applyUserId = applyUserId;
        this.auditCompany = auditCompany;
    }
}
