package com.shy.db.vo;

import com.github.pagehelper.PageInfo;
import com.shy.common.entity.ApiPageInfo;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.ArrayList;
import java.util.List;

/**
 * 带分页的响应vo
 * @author ：ZhaoYuhao
 * @date   ：2025/3/31 17:18
 */
@Schema(description = "响应vo")
public class PageRespVo<T> {
    @Schema(description = "查询列表")
    private List<T> list;
    @Schema(description = "记录总数量")
    private Long total;

    public PageRespVo(List<T> list) {
        if (list == null) {
            this.list = new ArrayList<T>();
            total = 0L;
        } else {
            this.list = list;
            this.total = PageInfo.of(list).getTotal();
        }
    }

    public static <T> PageRespVo<T> page(List<T> list) {
        return new PageRespVo<>(list);
    }

    public List<T> getList() {
        return this.list;
    }

    public Long getTotal() {
        return this.total;
    }

    public void setList(final List<T> list) {
        this.list = list;
    }

    public void setTotal(final Long total) {
        this.total = total;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof PageRespVo)) return false;
        final PageRespVo<?> other = (PageRespVo<?>) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$total = this.getTotal();
        final Object other$total = other.getTotal();
        if (this$total == null ? other$total != null : !this$total.equals(other$total)) return false;
        final Object this$list = this.getList();
        final Object other$list = other.getList();
        if (this$list == null ? other$list != null : !this$list.equals(other$list)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof PageRespVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $total = this.getTotal();
        result = result * PRIME + ($total == null ? 43 : $total.hashCode());
        final Object $list = this.getList();
        result = result * PRIME + ($list == null ? 43 : $list.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "PageRespVo(list=" + this.getList() + ", total=" + this.getTotal() + ")";
    }

    public PageRespVo() {
    }
}
