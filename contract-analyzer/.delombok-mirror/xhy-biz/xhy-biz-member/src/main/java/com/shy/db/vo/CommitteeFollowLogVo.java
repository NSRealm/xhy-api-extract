package com.shy.db.vo;

import java.util.Date;

/**
 * 专委会关注记录列表行（bug 8166）。
 *
 * <p>会员名称、专委会名称在查询时实时关联（会员软删后仍能取到名称），不做名称快照。</p>
 *
 * @author chengzhihui
 * @date 2026/10/26
 */
public class CommitteeFollowLogVo {
    private Long id;
    private Long memberId;
    /**
     * 会员名称：单位会员取单位名称，个人会员取姓名
     */
    private String memberName;
    /**
     * 会员类型 1 个人 / 2 单位
     */
    private Integer memberType;
    /**
     * 专委会 id
     */
    private Integer branchId;
    /**
     * 专委会名称
     */
    private String branchName;
    /**
     * 1 关注 / 2 取关
     */
    private Integer opType;
    /**
     * 操作人：管理员账号 / 会员侧登录名 / 系统
     */
    private String opUser;
    /**
     * 发生时间
     */
    private Date createTime;

    public CommitteeFollowLogVo() {
    }

    public Long getId() {
        return this.id;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    /**
     * 会员名称：单位会员取单位名称，个人会员取姓名
     */
    public String getMemberName() {
        return this.memberName;
    }

    /**
     * 会员类型 1 个人 / 2 单位
     */
    public Integer getMemberType() {
        return this.memberType;
    }

    /**
     * 专委会 id
     */
    public Integer getBranchId() {
        return this.branchId;
    }

    /**
     * 专委会名称
     */
    public String getBranchName() {
        return this.branchName;
    }

    /**
     * 1 关注 / 2 取关
     */
    public Integer getOpType() {
        return this.opType;
    }

    /**
     * 操作人：管理员账号 / 会员侧登录名 / 系统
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

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    /**
     * 会员名称：单位会员取单位名称，个人会员取姓名
     */
    public void setMemberName(final String memberName) {
        this.memberName = memberName;
    }

    /**
     * 会员类型 1 个人 / 2 单位
     */
    public void setMemberType(final Integer memberType) {
        this.memberType = memberType;
    }

    /**
     * 专委会 id
     */
    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    /**
     * 专委会名称
     */
    public void setBranchName(final String branchName) {
        this.branchName = branchName;
    }

    /**
     * 1 关注 / 2 取关
     */
    public void setOpType(final Integer opType) {
        this.opType = opType;
    }

    /**
     * 操作人：管理员账号 / 会员侧登录名 / 系统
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
        if (!(o instanceof CommitteeFollowLogVo)) return false;
        final CommitteeFollowLogVo other = (CommitteeFollowLogVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$memberType = this.getMemberType();
        final Object other$memberType = other.getMemberType();
        if (this$memberType == null ? other$memberType != null : !this$memberType.equals(other$memberType)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$opType = this.getOpType();
        final Object other$opType = other.getOpType();
        if (this$opType == null ? other$opType != null : !this$opType.equals(other$opType)) return false;
        final Object this$memberName = this.getMemberName();
        final Object other$memberName = other.getMemberName();
        if (this$memberName == null ? other$memberName != null : !this$memberName.equals(other$memberName)) return false;
        final Object this$branchName = this.getBranchName();
        final Object other$branchName = other.getBranchName();
        if (this$branchName == null ? other$branchName != null : !this$branchName.equals(other$branchName)) return false;
        final Object this$opUser = this.getOpUser();
        final Object other$opUser = other.getOpUser();
        if (this$opUser == null ? other$opUser != null : !this$opUser.equals(other$opUser)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CommitteeFollowLogVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $memberType = this.getMemberType();
        result = result * PRIME + ($memberType == null ? 43 : $memberType.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $opType = this.getOpType();
        result = result * PRIME + ($opType == null ? 43 : $opType.hashCode());
        final Object $memberName = this.getMemberName();
        result = result * PRIME + ($memberName == null ? 43 : $memberName.hashCode());
        final Object $branchName = this.getBranchName();
        result = result * PRIME + ($branchName == null ? 43 : $branchName.hashCode());
        final Object $opUser = this.getOpUser();
        result = result * PRIME + ($opUser == null ? 43 : $opUser.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CommitteeFollowLogVo(id=" + this.getId() + ", memberId=" + this.getMemberId() + ", memberName=" + this.getMemberName() + ", memberType=" + this.getMemberType() + ", branchId=" + this.getBranchId() + ", branchName=" + this.getBranchName() + ", opType=" + this.getOpType() + ", opUser=" + this.getOpUser() + ", createTime=" + this.getCreateTime() + ")";
    }
}
