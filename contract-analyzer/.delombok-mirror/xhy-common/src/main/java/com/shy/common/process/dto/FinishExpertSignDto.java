package com.shy.common.process.dto;

import javax.validation.constraints.NotNull;

/**
 * 专家会签结束评审
 */
public class FinishExpertSignDto {
    @NotNull(message = "shId不能为空")
    private Integer shId;
    @NotNull(message = "processId不能为空")
    private Long processId;
    @NotNull(message = "nodeId不能为空")
    private Long nodeId;
    @NotNull(message = "userId不能为空")
    private Long userId;
    /**
     * 申报记录 id（流程 subjectId）
     */
    private Long recordId;
    @NotNull(message = "auditStatus不能为空")
    private Integer auditStatus;
    private String auditRemark;
    /**
     * 项目申报-结果类型 id（通过时可选）
     */
    private Long resultTypeId;
    private String auditResultType;


    public static class FinishExpertSignDtoBuilder {
        private Integer shId;
        private Long processId;
        private Long nodeId;
        private Long userId;
        private Long recordId;
        private Integer auditStatus;
        private String auditRemark;
        private Long resultTypeId;
        private String auditResultType;

        FinishExpertSignDtoBuilder() {
        }

        /**
         * @return {@code this}.
         */
        public FinishExpertSignDto.FinishExpertSignDtoBuilder shId(final Integer shId) {
            this.shId = shId;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public FinishExpertSignDto.FinishExpertSignDtoBuilder processId(final Long processId) {
            this.processId = processId;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public FinishExpertSignDto.FinishExpertSignDtoBuilder nodeId(final Long nodeId) {
            this.nodeId = nodeId;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public FinishExpertSignDto.FinishExpertSignDtoBuilder userId(final Long userId) {
            this.userId = userId;
            return this;
        }

        /**
         * 申报记录 id（流程 subjectId）
         * @return {@code this}.
         */
        public FinishExpertSignDto.FinishExpertSignDtoBuilder recordId(final Long recordId) {
            this.recordId = recordId;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public FinishExpertSignDto.FinishExpertSignDtoBuilder auditStatus(final Integer auditStatus) {
            this.auditStatus = auditStatus;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public FinishExpertSignDto.FinishExpertSignDtoBuilder auditRemark(final String auditRemark) {
            this.auditRemark = auditRemark;
            return this;
        }

        /**
         * 项目申报-结果类型 id（通过时可选）
         * @return {@code this}.
         */
        public FinishExpertSignDto.FinishExpertSignDtoBuilder resultTypeId(final Long resultTypeId) {
            this.resultTypeId = resultTypeId;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public FinishExpertSignDto.FinishExpertSignDtoBuilder auditResultType(final String auditResultType) {
            this.auditResultType = auditResultType;
            return this;
        }

        public FinishExpertSignDto build() {
            return new FinishExpertSignDto(this.shId, this.processId, this.nodeId, this.userId, this.recordId, this.auditStatus, this.auditRemark, this.resultTypeId, this.auditResultType);
        }

        @Override
        public String toString() {
            return "FinishExpertSignDto.FinishExpertSignDtoBuilder(shId=" + this.shId + ", processId=" + this.processId + ", nodeId=" + this.nodeId + ", userId=" + this.userId + ", recordId=" + this.recordId + ", auditStatus=" + this.auditStatus + ", auditRemark=" + this.auditRemark + ", resultTypeId=" + this.resultTypeId + ", auditResultType=" + this.auditResultType + ")";
        }
    }

    public static FinishExpertSignDto.FinishExpertSignDtoBuilder builder() {
        return new FinishExpertSignDto.FinishExpertSignDtoBuilder();
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getProcessId() {
        return this.processId;
    }

    public Long getNodeId() {
        return this.nodeId;
    }

    public Long getUserId() {
        return this.userId;
    }

    /**
     * 申报记录 id（流程 subjectId）
     */
    public Long getRecordId() {
        return this.recordId;
    }

    public Integer getAuditStatus() {
        return this.auditStatus;
    }

    public String getAuditRemark() {
        return this.auditRemark;
    }

    /**
     * 项目申报-结果类型 id（通过时可选）
     */
    public Long getResultTypeId() {
        return this.resultTypeId;
    }

    public String getAuditResultType() {
        return this.auditResultType;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setProcessId(final Long processId) {
        this.processId = processId;
    }

    public void setNodeId(final Long nodeId) {
        this.nodeId = nodeId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    /**
     * 申报记录 id（流程 subjectId）
     */
    public void setRecordId(final Long recordId) {
        this.recordId = recordId;
    }

    public void setAuditStatus(final Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    public void setAuditRemark(final String auditRemark) {
        this.auditRemark = auditRemark;
    }

    /**
     * 项目申报-结果类型 id（通过时可选）
     */
    public void setResultTypeId(final Long resultTypeId) {
        this.resultTypeId = resultTypeId;
    }

    public void setAuditResultType(final String auditResultType) {
        this.auditResultType = auditResultType;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof FinishExpertSignDto)) return false;
        final FinishExpertSignDto other = (FinishExpertSignDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$processId = this.getProcessId();
        final Object other$processId = other.getProcessId();
        if (this$processId == null ? other$processId != null : !this$processId.equals(other$processId)) return false;
        final Object this$nodeId = this.getNodeId();
        final Object other$nodeId = other.getNodeId();
        if (this$nodeId == null ? other$nodeId != null : !this$nodeId.equals(other$nodeId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$recordId = this.getRecordId();
        final Object other$recordId = other.getRecordId();
        if (this$recordId == null ? other$recordId != null : !this$recordId.equals(other$recordId)) return false;
        final Object this$auditStatus = this.getAuditStatus();
        final Object other$auditStatus = other.getAuditStatus();
        if (this$auditStatus == null ? other$auditStatus != null : !this$auditStatus.equals(other$auditStatus)) return false;
        final Object this$resultTypeId = this.getResultTypeId();
        final Object other$resultTypeId = other.getResultTypeId();
        if (this$resultTypeId == null ? other$resultTypeId != null : !this$resultTypeId.equals(other$resultTypeId)) return false;
        final Object this$auditRemark = this.getAuditRemark();
        final Object other$auditRemark = other.getAuditRemark();
        if (this$auditRemark == null ? other$auditRemark != null : !this$auditRemark.equals(other$auditRemark)) return false;
        final Object this$auditResultType = this.getAuditResultType();
        final Object other$auditResultType = other.getAuditResultType();
        if (this$auditResultType == null ? other$auditResultType != null : !this$auditResultType.equals(other$auditResultType)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof FinishExpertSignDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $processId = this.getProcessId();
        result = result * PRIME + ($processId == null ? 43 : $processId.hashCode());
        final Object $nodeId = this.getNodeId();
        result = result * PRIME + ($nodeId == null ? 43 : $nodeId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $recordId = this.getRecordId();
        result = result * PRIME + ($recordId == null ? 43 : $recordId.hashCode());
        final Object $auditStatus = this.getAuditStatus();
        result = result * PRIME + ($auditStatus == null ? 43 : $auditStatus.hashCode());
        final Object $resultTypeId = this.getResultTypeId();
        result = result * PRIME + ($resultTypeId == null ? 43 : $resultTypeId.hashCode());
        final Object $auditRemark = this.getAuditRemark();
        result = result * PRIME + ($auditRemark == null ? 43 : $auditRemark.hashCode());
        final Object $auditResultType = this.getAuditResultType();
        result = result * PRIME + ($auditResultType == null ? 43 : $auditResultType.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "FinishExpertSignDto(shId=" + this.getShId() + ", processId=" + this.getProcessId() + ", nodeId=" + this.getNodeId() + ", userId=" + this.getUserId() + ", recordId=" + this.getRecordId() + ", auditStatus=" + this.getAuditStatus() + ", auditRemark=" + this.getAuditRemark() + ", resultTypeId=" + this.getResultTypeId() + ", auditResultType=" + this.getAuditResultType() + ")";
    }

    public FinishExpertSignDto() {
    }

    public FinishExpertSignDto(final Integer shId, final Long processId, final Long nodeId, final Long userId, final Long recordId, final Integer auditStatus, final String auditRemark, final Long resultTypeId, final String auditResultType) {
        this.shId = shId;
        this.processId = processId;
        this.nodeId = nodeId;
        this.userId = userId;
        this.recordId = recordId;
        this.auditStatus = auditStatus;
        this.auditRemark = auditRemark;
        this.resultTypeId = resultTypeId;
        this.auditResultType = auditResultType;
    }
}
