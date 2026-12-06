package com.shy.db.vo;

import java.util.ArrayList;
import java.util.List;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * AI 智能体「证书申请进度」查询结果：申请表按提交时间倒序，最多返回若干条。
 */
public class CertApplyProgressAgentListVo {
    @Schema(description = "申请中/已退回的证书申请数量")
    private Integer count = 0;
    @Schema(description = "证书申请列表（按提交时间倒序）")
    private List<CertApplyProgressAgentItemVo> list = new ArrayList<>();

    public CertApplyProgressAgentListVo() {
    }

    public Integer getCount() {
        return this.count;
    }

    public List<CertApplyProgressAgentItemVo> getList() {
        return this.list;
    }

    public void setCount(final Integer count) {
        this.count = count;
    }

    public void setList(final List<CertApplyProgressAgentItemVo> list) {
        this.list = list;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CertApplyProgressAgentListVo)) return false;
        final CertApplyProgressAgentListVo other = (CertApplyProgressAgentListVo) o;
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
        return other instanceof CertApplyProgressAgentListVo;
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
        return "CertApplyProgressAgentListVo(count=" + this.getCount() + ", list=" + this.getList() + ")";
    }
}
