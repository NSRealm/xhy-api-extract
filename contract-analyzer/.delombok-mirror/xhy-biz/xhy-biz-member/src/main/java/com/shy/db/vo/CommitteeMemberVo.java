package com.shy.db.vo;

import com.shy.common.vo.MemberListItem;
import java.util.Date;

/**
 * 专委会关注会员列表行。
 *
 * <p>行结构复用会员列表的 {@link MemberListItem}：专委会关注的表头由会员列表的列配置（listType=2）驱动，
 * 单元格取值先查 {@code fieldAnswers}，查不到再回落到行上的同名字段，所以行上的会员字段必须与会员列表一致。</p>
 *
 * <p>`memberNo` / `joinTime` / `payedTo` 不在 {@link MemberListItem} 上，单独补：老协会的历史数据没有对应的
 * 会员表单答案行，只靠 `fieldAnswers` 会显示空，这三个字段由 SQL 从会员主档兜底。</p>
 *
 * @author chengzhihui
 * @date 2026/10/20
 */
public class CommitteeMemberVo extends MemberListItem {
    /**
     * 会员编号
     */
    private String memberNo;
    /**
     * 入会时间
     */
    private Date joinTime;
    /**
     * 已缴费至
     */
    private Date payedTo;
    /**
     * 关注时间（zp_member_committee.create_time）
     */
    private Date createTime;

    public CommitteeMemberVo() {
    }

    /**
     * 会员编号
     */
    public String getMemberNo() {
        return this.memberNo;
    }

    /**
     * 入会时间
     */
    public Date getJoinTime() {
        return this.joinTime;
    }

    /**
     * 已缴费至
     */
    public Date getPayedTo() {
        return this.payedTo;
    }

    /**
     * 关注时间（zp_member_committee.create_time）
     */
    public Date getCreateTime() {
        return this.createTime;
    }

    /**
     * 会员编号
     */
    public void setMemberNo(final String memberNo) {
        this.memberNo = memberNo;
    }

    /**
     * 入会时间
     */
    public void setJoinTime(final Date joinTime) {
        this.joinTime = joinTime;
    }

    /**
     * 已缴费至
     */
    public void setPayedTo(final Date payedTo) {
        this.payedTo = payedTo;
    }

    /**
     * 关注时间（zp_member_committee.create_time）
     */
    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    @Override
    public String toString() {
        return "CommitteeMemberVo(memberNo=" + this.getMemberNo() + ", joinTime=" + this.getJoinTime() + ", payedTo=" + this.getPayedTo() + ", createTime=" + this.getCreateTime() + ")";
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CommitteeMemberVo)) return false;
        final CommitteeMemberVo other = (CommitteeMemberVo) o;
        if (!other.canEqual((Object) this)) return false;
        if (!super.equals(o)) return false;
        final Object this$memberNo = this.getMemberNo();
        final Object other$memberNo = other.getMemberNo();
        if (this$memberNo == null ? other$memberNo != null : !this$memberNo.equals(other$memberNo)) return false;
        final Object this$joinTime = this.getJoinTime();
        final Object other$joinTime = other.getJoinTime();
        if (this$joinTime == null ? other$joinTime != null : !this$joinTime.equals(other$joinTime)) return false;
        final Object this$payedTo = this.getPayedTo();
        final Object other$payedTo = other.getPayedTo();
        if (this$payedTo == null ? other$payedTo != null : !this$payedTo.equals(other$payedTo)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CommitteeMemberVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = super.hashCode();
        final Object $memberNo = this.getMemberNo();
        result = result * PRIME + ($memberNo == null ? 43 : $memberNo.hashCode());
        final Object $joinTime = this.getJoinTime();
        result = result * PRIME + ($joinTime == null ? 43 : $joinTime.hashCode());
        final Object $payedTo = this.getPayedTo();
        result = result * PRIME + ($payedTo == null ? 43 : $payedTo.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        return result;
    }
}
