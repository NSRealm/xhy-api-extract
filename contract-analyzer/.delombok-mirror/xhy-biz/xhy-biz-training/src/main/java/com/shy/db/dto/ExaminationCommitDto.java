package com.shy.db.dto;

import com.shy.db.bo.AnswerItemBo;
import org.springframework.beans.factory.annotation.Autowired;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author lxl
 * @date 2022/4/18
 * @desc
 */
public class ExaminationCommitDto {
    @NotEmpty
    private List<AnswerItemBo> list;
    @NotNull
    private Long examinationId;
    @NotNull
    private Long userId;
    @NotNull
    private Integer examinationType;


    public static class ExaminationCommitDtoBuilder {
        private List<AnswerItemBo> list;
        private Long examinationId;
        private Long userId;
        private Integer examinationType;

        ExaminationCommitDtoBuilder() {
        }

        /**
         * @return {@code this}.
         */
        public ExaminationCommitDto.ExaminationCommitDtoBuilder list(final List<AnswerItemBo> list) {
            this.list = list;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public ExaminationCommitDto.ExaminationCommitDtoBuilder examinationId(final Long examinationId) {
            this.examinationId = examinationId;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public ExaminationCommitDto.ExaminationCommitDtoBuilder userId(final Long userId) {
            this.userId = userId;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public ExaminationCommitDto.ExaminationCommitDtoBuilder examinationType(final Integer examinationType) {
            this.examinationType = examinationType;
            return this;
        }

        public ExaminationCommitDto build() {
            return new ExaminationCommitDto(this.list, this.examinationId, this.userId, this.examinationType);
        }

        @Override
        public String toString() {
            return "ExaminationCommitDto.ExaminationCommitDtoBuilder(list=" + this.list + ", examinationId=" + this.examinationId + ", userId=" + this.userId + ", examinationType=" + this.examinationType + ")";
        }
    }

    public static ExaminationCommitDto.ExaminationCommitDtoBuilder builder() {
        return new ExaminationCommitDto.ExaminationCommitDtoBuilder();
    }

    public List<AnswerItemBo> getList() {
        return this.list;
    }

    public Long getExaminationId() {
        return this.examinationId;
    }

    public Long getUserId() {
        return this.userId;
    }

    public Integer getExaminationType() {
        return this.examinationType;
    }

    public void setList(final List<AnswerItemBo> list) {
        this.list = list;
    }

    public void setExaminationId(final Long examinationId) {
        this.examinationId = examinationId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setExaminationType(final Integer examinationType) {
        this.examinationType = examinationType;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ExaminationCommitDto)) return false;
        final ExaminationCommitDto other = (ExaminationCommitDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$examinationId = this.getExaminationId();
        final Object other$examinationId = other.getExaminationId();
        if (this$examinationId == null ? other$examinationId != null : !this$examinationId.equals(other$examinationId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$examinationType = this.getExaminationType();
        final Object other$examinationType = other.getExaminationType();
        if (this$examinationType == null ? other$examinationType != null : !this$examinationType.equals(other$examinationType)) return false;
        final Object this$list = this.getList();
        final Object other$list = other.getList();
        if (this$list == null ? other$list != null : !this$list.equals(other$list)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ExaminationCommitDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $examinationId = this.getExaminationId();
        result = result * PRIME + ($examinationId == null ? 43 : $examinationId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $examinationType = this.getExaminationType();
        result = result * PRIME + ($examinationType == null ? 43 : $examinationType.hashCode());
        final Object $list = this.getList();
        result = result * PRIME + ($list == null ? 43 : $list.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ExaminationCommitDto(list=" + this.getList() + ", examinationId=" + this.getExaminationId() + ", userId=" + this.getUserId() + ", examinationType=" + this.getExaminationType() + ")";
    }

    public ExaminationCommitDto() {
    }

    public ExaminationCommitDto(final List<AnswerItemBo> list, final Long examinationId, final Long userId, final Integer examinationType) {
        this.list = list;
        this.examinationId = examinationId;
        this.userId = userId;
        this.examinationType = examinationType;
    }
}
