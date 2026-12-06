package com.shy.common.process.dto;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 批量查询流程当前操作人入参
 */
public class CurOperateUserInfoQueryDto {
    @NotNull(message = "shId不能为空")
    private Integer shId;
    @NotNull(message = "processIds不能为空")
    private List<Long> processIds;
    @NotNull(message = "processType不能为空")
    private Integer processType;


    public static class CurOperateUserInfoQueryDtoBuilder {
        private Integer shId;
        private List<Long> processIds;
        private Integer processType;

        CurOperateUserInfoQueryDtoBuilder() {
        }

        /**
         * @return {@code this}.
         */
        public CurOperateUserInfoQueryDto.CurOperateUserInfoQueryDtoBuilder shId(final Integer shId) {
            this.shId = shId;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public CurOperateUserInfoQueryDto.CurOperateUserInfoQueryDtoBuilder processIds(final List<Long> processIds) {
            this.processIds = processIds;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public CurOperateUserInfoQueryDto.CurOperateUserInfoQueryDtoBuilder processType(final Integer processType) {
            this.processType = processType;
            return this;
        }

        public CurOperateUserInfoQueryDto build() {
            return new CurOperateUserInfoQueryDto(this.shId, this.processIds, this.processType);
        }

        @Override
        public String toString() {
            return "CurOperateUserInfoQueryDto.CurOperateUserInfoQueryDtoBuilder(shId=" + this.shId + ", processIds=" + this.processIds + ", processType=" + this.processType + ")";
        }
    }

    public static CurOperateUserInfoQueryDto.CurOperateUserInfoQueryDtoBuilder builder() {
        return new CurOperateUserInfoQueryDto.CurOperateUserInfoQueryDtoBuilder();
    }

    public Integer getShId() {
        return this.shId;
    }

    public List<Long> getProcessIds() {
        return this.processIds;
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

    public void setProcessType(final Integer processType) {
        this.processType = processType;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CurOperateUserInfoQueryDto)) return false;
        final CurOperateUserInfoQueryDto other = (CurOperateUserInfoQueryDto) o;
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
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CurOperateUserInfoQueryDto;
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
        return result;
    }

    @Override
    public String toString() {
        return "CurOperateUserInfoQueryDto(shId=" + this.getShId() + ", processIds=" + this.getProcessIds() + ", processType=" + this.getProcessType() + ")";
    }

    public CurOperateUserInfoQueryDto() {
    }

    public CurOperateUserInfoQueryDto(final Integer shId, final List<Long> processIds, final Integer processType) {
        this.shId = shId;
        this.processIds = processIds;
        this.processType = processType;
    }
}
