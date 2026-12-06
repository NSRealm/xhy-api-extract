package com.shy.common.process.dto;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 批量查询流程当前操作人入参
 */
public class ProcessIdsQueryDto {
    @NotNull(message = "shId不能为空")
    private Integer shId;
    private List<Long> processIds;
    private List<Long> groupIds;
    private Integer processType;


    public static class ProcessIdsQueryDtoBuilder {
        private Integer shId;
        private List<Long> processIds;
        private List<Long> groupIds;
        private Integer processType;

        ProcessIdsQueryDtoBuilder() {
        }

        /**
         * @return {@code this}.
         */
        public ProcessIdsQueryDto.ProcessIdsQueryDtoBuilder shId(final Integer shId) {
            this.shId = shId;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public ProcessIdsQueryDto.ProcessIdsQueryDtoBuilder processIds(final List<Long> processIds) {
            this.processIds = processIds;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public ProcessIdsQueryDto.ProcessIdsQueryDtoBuilder groupIds(final List<Long> groupIds) {
            this.groupIds = groupIds;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public ProcessIdsQueryDto.ProcessIdsQueryDtoBuilder processType(final Integer processType) {
            this.processType = processType;
            return this;
        }

        public ProcessIdsQueryDto build() {
            return new ProcessIdsQueryDto(this.shId, this.processIds, this.groupIds, this.processType);
        }

        @Override
        public String toString() {
            return "ProcessIdsQueryDto.ProcessIdsQueryDtoBuilder(shId=" + this.shId + ", processIds=" + this.processIds + ", groupIds=" + this.groupIds + ", processType=" + this.processType + ")";
        }
    }

    public static ProcessIdsQueryDto.ProcessIdsQueryDtoBuilder builder() {
        return new ProcessIdsQueryDto.ProcessIdsQueryDtoBuilder();
    }

    public Integer getShId() {
        return this.shId;
    }

    public List<Long> getProcessIds() {
        return this.processIds;
    }

    public List<Long> getGroupIds() {
        return this.groupIds;
    }

    public Integer getProcessType() {
        return this.processType;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setProcessIds(final List<Long> processIds) {
        this.processIds = processIds;
    }

    public void setGroupIds(final List<Long> groupIds) {
        this.groupIds = groupIds;
    }

    public void setProcessType(final Integer processType) {
        this.processType = processType;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ProcessIdsQueryDto)) return false;
        final ProcessIdsQueryDto other = (ProcessIdsQueryDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$processType = this.getProcessType();
        final Object other$processType = other.getProcessType();
        if (this$processType == null ? other$processType != null : !this$processType.equals(other$processType)) return false;
        final Object this$processIds = this.getProcessIds();
        final Object other$processIds = other.getProcessIds();
        if (this$processIds == null ? other$processIds != null : !this$processIds.equals(other$processIds)) return false;
        final Object this$groupIds = this.getGroupIds();
        final Object other$groupIds = other.getGroupIds();
        if (this$groupIds == null ? other$groupIds != null : !this$groupIds.equals(other$groupIds)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ProcessIdsQueryDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $processType = this.getProcessType();
        result = result * PRIME + ($processType == null ? 43 : $processType.hashCode());
        final Object $processIds = this.getProcessIds();
        result = result * PRIME + ($processIds == null ? 43 : $processIds.hashCode());
        final Object $groupIds = this.getGroupIds();
        result = result * PRIME + ($groupIds == null ? 43 : $groupIds.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ProcessIdsQueryDto(shId=" + this.getShId() + ", processIds=" + this.getProcessIds() + ", groupIds=" + this.getGroupIds() + ", processType=" + this.getProcessType() + ")";
    }

    public ProcessIdsQueryDto() {
    }

    public ProcessIdsQueryDto(final Integer shId, final List<Long> processIds, final List<Long> groupIds, final Integer processType) {
        this.shId = shId;
        this.processIds = processIds;
        this.groupIds = groupIds;
        this.processType = processType;
    }
}
