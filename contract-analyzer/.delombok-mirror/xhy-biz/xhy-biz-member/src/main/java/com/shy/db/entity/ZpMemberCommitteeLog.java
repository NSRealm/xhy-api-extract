package com.shy.db.entity;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;
import java.util.Date;

/**
 * 专委会关注 / 取关记录（bug 8166）。
 *
 * <p>一条真实变化一行：谁（{@code member_id}）在什么时候（{@code create_time}）关注 / 取关（{@code op_type}）
 * 了哪个专委会（{@code branch_id}）。只增不改，会员软删后历史记录仍保留。</p>
 *
 * @author chengzhihui
 * @date 2026/10/26
 */
@Table(name = "`zp_member_committee_log`")
public class ZpMemberCommitteeLog implements Serializable {
    @Id
    @Column(name = "`id`")
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    @Column(name = "`member_id`")
    private Long memberId;
    /**
     * 专委会 id（zp_chamber_branch.id）
     */
    @Column(name = "`branch_id`")
    private Integer branchId;
    /**
     * 1 关注 / 2 取关
     */
    @Column(name = "`op_type`")
    private Integer opType;
    /**
     * 操作人：管理员账号 / 会员侧登录名（代表人、联络人都记姓名）/ 系统
     */
    @Column(name = "`op_user`")
    private String opUser;
    /**
     * 发生时间
     */
    @Column(name = "`create_time`")
    private Date createTime;
    private static final long serialVersionUID = 1L;
    public static final int OP_TYPE_FOLLOW = 1;
    public static final int OP_TYPE_UNFOLLOW = 2;

    public ZpMemberCommitteeLog() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    /**
     * 专委会 id（zp_chamber_branch.id）
     */
    public Integer getBranchId() {
        return this.branchId;
    }

    /**
     * 1 关注 / 2 取关
     */
    public Integer getOpType() {
        return this.opType;
    }

    /**
     * 操作人：管理员账号 / 会员侧登录名（代表人、联络人都记姓名）/ 系统
     */
    public String getOpUser() {
        return this.opUser;
    }

    /**
     * 发生时间
     */
    public Date getCreateTime() {
        return this.createTime;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    /**
     * 专委会 id（zp_chamber_branch.id）
     */
    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    /**
     * 1 关注 / 2 取关
     */
    public void setOpType(final Integer opType) {
        this.opType = opType;
    }

    /**
     * 操作人：管理员账号 / 会员侧登录名（代表人、联络人都记姓名）/ 系统
     */
    public void setOpUser(final String opUser) {
        this.opUser = opUser;
    }

    /**
     * 发生时间
     */
    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ZpMemberCommitteeLog)) return false;
        final ZpMemberCommitteeLog other = (ZpMemberCommitteeLog) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$opType = this.getOpType();
        final Object other$opType = other.getOpType();
        if (this$opType == null ? other$opType != null : !this$opType.equals(other$opType)) return false;
        final Object this$opUser = this.getOpUser();
        final Object other$opUser = other.getOpUser();
        if (this$opUser == null ? other$opUser != null : !this$opUser.equals(other$opUser)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ZpMemberCommitteeLog;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $opType = this.getOpType();
        result = result * PRIME + ($opType == null ? 43 : $opType.hashCode());
        final Object $opUser = this.getOpUser();
        result = result * PRIME + ($opUser == null ? 43 : $opUser.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ZpMemberCommitteeLog(id=" + this.getId() + ", shId=" + this.getShId() + ", memberId=" + this.getMemberId() + ", branchId=" + this.getBranchId() + ", opType=" + this.getOpType() + ", opUser=" + this.getOpUser() + ", createTime=" + this.getCreateTime() + ")";
    }
}
