package com.shy.db.bo;

import com.shy.common.dto.TenantShIdBody;
import com.shy.common.dto.export.ExportDto;
import java.util.List;

/**
 * 会员信息表导出任务入参。
 *
 * <p>单份导出传 memberId；按筛选条件导出由服务端把命中的会员 id 回填进 memberIds（前端不再传勾选集合）。
 * 实现 {@link TenantShIdBody} 是因为单份入参直接来自前端：服务端会用登录租户覆盖 {@code shId}，
 * 避免客户端传别的协会 id 造成越权导出。</p>
 */
public class MemberProfileExportBo extends ExportDto implements TenantShIdBody {
    /**
     * 协会 id：由登录态覆盖，不作为可信入参使用
     */
    private Integer shId;
    /**
     * 单份导出：会员 id（即会籍 id）
     */
    private Long memberId;
    /**
     * 待导出的会员 id 集合：按筛选条件导出时由服务端回填（上限由实现校验）
     */
    private List<Long> memberIds;

    public MemberProfileExportBo() {
    }

    /**
     * 协会 id：由登录态覆盖，不作为可信入参使用
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 单份导出：会员 id（即会籍 id）
     */
    public Long getMemberId() {
        return this.memberId;
    }

    /**
     * 待导出的会员 id 集合：按筛选条件导出时由服务端回填（上限由实现校验）
     */
    public List<Long> getMemberIds() {
        return this.memberIds;
    }

    /**
     * 协会 id：由登录态覆盖，不作为可信入参使用
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 单份导出：会员 id（即会籍 id）
     */
    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    /**
     * 待导出的会员 id 集合：按筛选条件导出时由服务端回填（上限由实现校验）
     */
    public void setMemberIds(final List<Long> memberIds) {
        this.memberIds = memberIds;
    }

    @Override
    public String toString() {
        return "MemberProfileExportBo(shId=" + this.getShId() + ", memberId=" + this.getMemberId() + ", memberIds=" + this.getMemberIds() + ")";
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberProfileExportBo)) return false;
        final MemberProfileExportBo other = (MemberProfileExportBo) o;
        if (!other.canEqual((Object) this)) return false;
        if (!super.equals(o)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$memberIds = this.getMemberIds();
        final Object other$memberIds = other.getMemberIds();
        if (this$memberIds == null ? other$memberIds != null : !this$memberIds.equals(other$memberIds)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberProfileExportBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = super.hashCode();
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $memberIds = this.getMemberIds();
        result = result * PRIME + ($memberIds == null ? 43 : $memberIds.hashCode());
        return result;
    }
}
