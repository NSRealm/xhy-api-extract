package com.shy.db.bo;

import com.shy.common.dto.TenantShIdBody;
import com.shy.common.dto.export.ExportDto;
import javax.validation.constraints.NotNull;

/**
 * 会员信息表「按筛选条件导出」入参：把会员列表页当前的搜索条件整体带过来。
 *
 * <p>为什么不再传勾选的 memberIds：需求方改为「按当前搜索条件导出全部会员」——
 * 列表可能翻了很多页，勾选既不现实也容易漏人。条件对象与 {@code /user/memberList}
 * 完全一致（同一个 {@link MemberSearchBo}），保证「列表看到什么就导出什么」。</p>
 *
 * <p>实现 {@link TenantShIdBody}：入参来自前端，服务端会用登录租户覆盖 {@code shId}。</p>
 */
public class MemberProfileExportSearchBo extends ExportDto implements TenantShIdBody {
    /**
     * 协会 id：由登录态覆盖，不作为可信入参使用
     */
    private Integer shId;
    /**
     * 会员列表当前的搜索条件（分页参数由服务端重置）。
     * <p>不用 @Valid 级联：MemberSearchBo 的 shId 是 @NotNull（列表接口要），但这里 shId 由登录态覆盖、
     * 客户端不必传，级联校验会把「按文档省略 shId」的调用方直接 400 掉。</p>
     */
    @NotNull(message = "请先设置筛选条件")
    private MemberSearchBo search;

    public MemberProfileExportSearchBo() {
    }

    /**
     * 协会 id：由登录态覆盖，不作为可信入参使用
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 会员列表当前的搜索条件（分页参数由服务端重置）。
     * <p>不用 @Valid 级联：MemberSearchBo 的 shId 是 @NotNull（列表接口要），但这里 shId 由登录态覆盖、
     * 客户端不必传，级联校验会把「按文档省略 shId」的调用方直接 400 掉。</p>
     */
    public MemberSearchBo getSearch() {
        return this.search;
    }

    /**
     * 协会 id：由登录态覆盖，不作为可信入参使用
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 会员列表当前的搜索条件（分页参数由服务端重置）。
     * <p>不用 @Valid 级联：MemberSearchBo 的 shId 是 @NotNull（列表接口要），但这里 shId 由登录态覆盖、
     * 客户端不必传，级联校验会把「按文档省略 shId」的调用方直接 400 掉。</p>
     */
    public void setSearch(final MemberSearchBo search) {
        this.search = search;
    }

    @Override
    public String toString() {
        return "MemberProfileExportSearchBo(shId=" + this.getShId() + ", search=" + this.getSearch() + ")";
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberProfileExportSearchBo)) return false;
        final MemberProfileExportSearchBo other = (MemberProfileExportSearchBo) o;
        if (!other.canEqual((Object) this)) return false;
        if (!super.equals(o)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$search = this.getSearch();
        final Object other$search = other.getSearch();
        if (this$search == null ? other$search != null : !this$search.equals(other$search)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberProfileExportSearchBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = super.hashCode();
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $search = this.getSearch();
        result = result * PRIME + ($search == null ? 43 : $search.hashCode());
        return result;
    }
}
