package com.shy.db.vo;

import java.util.ArrayList;
import java.util.List;
import com.shy.db.entity.XhyCertAudit;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 证书申请流程配置分页结果。
 * <p>
 * 替代原来的 {@code Map<String, Object>}：调用方直接取类型化字段，避免 "list/count" 键名散落各处；
 * 对外 JSON 仍为 {@code {count, list}}，与小程序/后台现有接口结构保持一致。
 */
public class CertAuditPageVo {
    @Schema(description = "配置总数")
    private Integer count = 0;
    @Schema(description = "当前页配置列表（含关联证书模板/流程模板信息）")
    private List<XhyCertAudit> list = new ArrayList<>();

    public CertAuditPageVo() {
    }

    public Integer getCount() {
        return this.count;
    }

    public List<XhyCertAudit> getList() {
        return this.list;
    }

    public void setCount(final Integer count) {
        this.count = count;
    }

    public void setList(final List<XhyCertAudit> list) {
        this.list = list;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CertAuditPageVo)) return false;
        final CertAuditPageVo other = (CertAuditPageVo) o;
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
        return other instanceof CertAuditPageVo;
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
        return "CertAuditPageVo(count=" + this.getCount() + ", list=" + this.getList() + ")";
    }
}
