package com.shy.common.event;

import com.shy.common.dto.SingleFieldAnswer;
import lombok.*;
import org.springframework.context.ApplicationEvent;
import java.util.List;

/**
 * @author lxl
 * @Description 会员信息变动事件
 * @createTime 2025年09月17日 14:16:00
 */
public class MemberModifyEvent extends ApplicationEvent implements InvokeAsync {
    private Integer shId;
    private List<Long> memberIds;
    private Long memberId;
    private List<Long> userIds;
    private List<Long> companyIds;
    private SingleFieldAnswer answer;

    public MemberModifyEvent() {
        super(1);
    }

    public MemberModifyEvent(Integer shId, List<Long> memberIds, Long memberId, List<Long> userIds, List<Long> companyIds, SingleFieldAnswer answer) {
        super(1);
        this.shId = shId;
        this.memberIds = memberIds;
        this.memberId = memberId;
        this.userIds = userIds;
        this.companyIds = companyIds;
        this.answer = answer;
    }


    public static class MemberModifyEventBuilder {
        private Integer shId;
        private List<Long> memberIds;
        private Long memberId;
        private List<Long> userIds;
        private List<Long> companyIds;
        private SingleFieldAnswer answer;

        MemberModifyEventBuilder() {
        }

        /**
         * @return {@code this}.
         */
        public MemberModifyEvent.MemberModifyEventBuilder shId(final Integer shId) {
            this.shId = shId;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public MemberModifyEvent.MemberModifyEventBuilder memberIds(final List<Long> memberIds) {
            this.memberIds = memberIds;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public MemberModifyEvent.MemberModifyEventBuilder memberId(final Long memberId) {
            this.memberId = memberId;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public MemberModifyEvent.MemberModifyEventBuilder userIds(final List<Long> userIds) {
            this.userIds = userIds;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public MemberModifyEvent.MemberModifyEventBuilder companyIds(final List<Long> companyIds) {
            this.companyIds = companyIds;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public MemberModifyEvent.MemberModifyEventBuilder answer(final SingleFieldAnswer answer) {
            this.answer = answer;
            return this;
        }

        public MemberModifyEvent build() {
            return new MemberModifyEvent(this.shId, this.memberIds, this.memberId, this.userIds, this.companyIds, this.answer);
        }

        @Override
        public String toString() {
            return "MemberModifyEvent.MemberModifyEventBuilder(shId=" + this.shId + ", memberIds=" + this.memberIds + ", memberId=" + this.memberId + ", userIds=" + this.userIds + ", companyIds=" + this.companyIds + ", answer=" + this.answer + ")";
        }
    }

    public static MemberModifyEvent.MemberModifyEventBuilder builder() {
        return new MemberModifyEvent.MemberModifyEventBuilder();
    }

    public Integer getShId() {
        return this.shId;
    }

    public List<Long> getMemberIds() {
        return this.memberIds;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public List<Long> getUserIds() {
        return this.userIds;
    }

    public List<Long> getCompanyIds() {
        return this.companyIds;
    }

    public SingleFieldAnswer getAnswer() {
        return this.answer;
    }
}
