package com.shy.db.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 多维分析的会员基础行（一次查出，供虚拟维度与会费汇总复用，避免逐会员查库）。
 * <p>
 * 由 `XhyMemberMapper#selectAnalysisBaseRows` 出参，字段取自 `xhy_member` 左连 `xhy_user`：
 * 会龄来自 `join_time`（`XhyMember#getMemberAge` 同口径），年龄来自 `xhy_user.birthday`（个人会员才有意义）。
 */
public class MemberAnalysisBaseRowDto implements Serializable {
    /**
     * 会员 id（= 会费/答案的主键口径之一：subjectType=24 时的 record_id）
     */
    private Long memberId;
    /**
     * 表单 record_id 口径用到的关联主键
     */
    private Long userId;
    private Long companyId;
    /**
     * 会员类型：1 个人 / 2 单位
     */
    private Integer memberType;
    /**
     * 入会时间（会龄 = 距今整年数，与 XhyMember#getMemberAge 一致）
     */
    private Date joinTime;
    /**
     * 生日（个人会员的年龄口径；单位会员为代表人/联络人生日，分析里不使用）
     */
    private Date birthday;
    /**
     * 供会费汇总使用的会员金额字段（页面对齐口径：annualMembershipFees 的三级取值之一）
     */
    private BigDecimal customFee;
    private static final long serialVersionUID = 1L;

    public MemberAnalysisBaseRowDto() {
    }

    /**
     * 会员 id（= 会费/答案的主键口径之一：subjectType=24 时的 record_id）
     */
    public Long getMemberId() {
        return this.memberId;
    }

    /**
     * 表单 record_id 口径用到的关联主键
     */
    public Long getUserId() {
        return this.userId;
    }

    public Long getCompanyId() {
        return this.companyId;
    }

    /**
     * 会员类型：1 个人 / 2 单位
     */
    public Integer getMemberType() {
        return this.memberType;
    }

    /**
     * 入会时间（会龄 = 距今整年数，与 XhyMember#getMemberAge 一致）
     */
    public Date getJoinTime() {
        return this.joinTime;
    }

    /**
     * 生日（个人会员的年龄口径；单位会员为代表人/联络人生日，分析里不使用）
     */
    public Date getBirthday() {
        return this.birthday;
    }

    /**
     * 供会费汇总使用的会员金额字段（页面对齐口径：annualMembershipFees 的三级取值之一）
     */
    public BigDecimal getCustomFee() {
        return this.customFee;
    }

    /**
     * 会员 id（= 会费/答案的主键口径之一：subjectType=24 时的 record_id）
     */
    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    /**
     * 表单 record_id 口径用到的关联主键
     */
    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    /**
     * 会员类型：1 个人 / 2 单位
     */
    public void setMemberType(final Integer memberType) {
        this.memberType = memberType;
    }

    /**
     * 入会时间（会龄 = 距今整年数，与 XhyMember#getMemberAge 一致）
     */
    public void setJoinTime(final Date joinTime) {
        this.joinTime = joinTime;
    }

    /**
     * 生日（个人会员的年龄口径；单位会员为代表人/联络人生日，分析里不使用）
     */
    public void setBirthday(final Date birthday) {
        this.birthday = birthday;
    }

    /**
     * 供会费汇总使用的会员金额字段（页面对齐口径：annualMembershipFees 的三级取值之一）
     */
    public void setCustomFee(final BigDecimal customFee) {
        this.customFee = customFee;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberAnalysisBaseRowDto)) return false;
        final MemberAnalysisBaseRowDto other = (MemberAnalysisBaseRowDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        final Object this$memberType = this.getMemberType();
        final Object other$memberType = other.getMemberType();
        if (this$memberType == null ? other$memberType != null : !this$memberType.equals(other$memberType)) return false;
        final Object this$joinTime = this.getJoinTime();
        final Object other$joinTime = other.getJoinTime();
        if (this$joinTime == null ? other$joinTime != null : !this$joinTime.equals(other$joinTime)) return false;
        final Object this$birthday = this.getBirthday();
        final Object other$birthday = other.getBirthday();
        if (this$birthday == null ? other$birthday != null : !this$birthday.equals(other$birthday)) return false;
        final Object this$customFee = this.getCustomFee();
        final Object other$customFee = other.getCustomFee();
        if (this$customFee == null ? other$customFee != null : !this$customFee.equals(other$customFee)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberAnalysisBaseRowDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        final Object $memberType = this.getMemberType();
        result = result * PRIME + ($memberType == null ? 43 : $memberType.hashCode());
        final Object $joinTime = this.getJoinTime();
        result = result * PRIME + ($joinTime == null ? 43 : $joinTime.hashCode());
        final Object $birthday = this.getBirthday();
        result = result * PRIME + ($birthday == null ? 43 : $birthday.hashCode());
        final Object $customFee = this.getCustomFee();
        result = result * PRIME + ($customFee == null ? 43 : $customFee.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberAnalysisBaseRowDto(memberId=" + this.getMemberId() + ", userId=" + this.getUserId() + ", companyId=" + this.getCompanyId() + ", memberType=" + this.getMemberType() + ", joinTime=" + this.getJoinTime() + ", birthday=" + this.getBirthday() + ", customFee=" + this.getCustomFee() + ")";
    }
}
