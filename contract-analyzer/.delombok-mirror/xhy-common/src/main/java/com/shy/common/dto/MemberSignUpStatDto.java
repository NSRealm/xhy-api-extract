package com.shy.common.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import java.io.Serializable;

/**
 * 会员报名记录统计dto
 * @author ：ZhaoYuhao
 * @date   ：2025/9/12 15:26
 */
public class MemberSignUpStatDto implements Serializable {
    /**
     * 会员id
     */
    @ExcelIgnore
    private Long memberId;
    /**
     * 会员名称
     */
    @ExcelProperty("会员名称")
    private String memberName;
    /**
     * 会员类型
     */
    @ExcelProperty("会员类型")
    private String memberType;
    /**
     * 参加活动次数
     */
    @ExcelProperty("参加活动次数")
    private Integer attendCount;

    public MemberSignUpStatDto() {
    }

    /**
     * 会员id
     */
    public Long getMemberId() {
        return this.memberId;
    }

    /**
     * 会员名称
     */
    public String getMemberName() {
        return this.memberName;
    }

    /**
     * 会员类型
     */
    public String getMemberType() {
        return this.memberType;
    }

    /**
     * 参加活动次数
     */
    public Integer getAttendCount() {
        return this.attendCount;
    }

    /**
     * 会员id
     */
    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    /**
     * 会员名称
     */
    public void setMemberName(final String memberName) {
        this.memberName = memberName;
    }

    /**
     * 会员类型
     */
    public void setMemberType(final String memberType) {
        this.memberType = memberType;
    }

    /**
     * 参加活动次数
     */
    public void setAttendCount(final Integer attendCount) {
        this.attendCount = attendCount;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberSignUpStatDto)) return false;
        final MemberSignUpStatDto other = (MemberSignUpStatDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$attendCount = this.getAttendCount();
        final Object other$attendCount = other.getAttendCount();
        if (this$attendCount == null ? other$attendCount != null : !this$attendCount.equals(other$attendCount)) return false;
        final Object this$memberName = this.getMemberName();
        final Object other$memberName = other.getMemberName();
        if (this$memberName == null ? other$memberName != null : !this$memberName.equals(other$memberName)) return false;
        final Object this$memberType = this.getMemberType();
        final Object other$memberType = other.getMemberType();
        if (this$memberType == null ? other$memberType != null : !this$memberType.equals(other$memberType)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberSignUpStatDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $attendCount = this.getAttendCount();
        result = result * PRIME + ($attendCount == null ? 43 : $attendCount.hashCode());
        final Object $memberName = this.getMemberName();
        result = result * PRIME + ($memberName == null ? 43 : $memberName.hashCode());
        final Object $memberType = this.getMemberType();
        result = result * PRIME + ($memberType == null ? 43 : $memberType.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberSignUpStatDto(memberId=" + this.getMemberId() + ", memberName=" + this.getMemberName() + ", memberType=" + this.getMemberType() + ", attendCount=" + this.getAttendCount() + ")";
    }
}
