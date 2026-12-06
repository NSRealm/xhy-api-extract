package com.shy.db.vo;

import java.util.ArrayList;
import java.util.List;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * AI 智能体「可申请证书」查询结果。
 * <p>
 * 只做一次性只读查询：组织配置的证书申请流程数量有限，一次全量返回，
 * 名称过滤由调用方（agent）完成，避免为了搜索再引入分页/模糊查询。
 */
public class CertApplyAgentListVo {
    @Schema(description = "可申请证书数量")
    private Integer count = 0;
    @Schema(description = "可申请证书列表（按后台配置的创建时间倒序，已按 certId 去重）")
    private List<CertApplyAgentItemVo> list = new ArrayList<>();

    public CertApplyAgentListVo() {
    }

    public Integer getCount() {
        return this.count;
    }

    public List<CertApplyAgentItemVo> getList() {
        return this.list;
    }

    public void setCount(final Integer count) {
        this.count = count;
    }

    public void setList(final List<CertApplyAgentItemVo> list) {
        this.list = list;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CertApplyAgentListVo)) return false;
        final CertApplyAgentListVo other = (CertApplyAgentListVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$count = this.getCount();
        final Object other$count = other.getCount();
        if (this$count == null ? other$count != null : !this$count.equals(other$count)) return false;
        final Object this$list = this.getList();
        final Object other$list = other.getList();
        if (this$list == null ? other$list != null : !this$list.equals(other$list)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CertApplyAgentListVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $count = this.getCount();
        result = result * PRIME + ($count == null ? 43 : $count.hashCode());
        final Object $list = this.getList();
        result = result * PRIME + ($list == null ? 43 : $list.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CertApplyAgentListVo(count=" + this.getCount() + ", list=" + this.getList() + ")";
    }
}
