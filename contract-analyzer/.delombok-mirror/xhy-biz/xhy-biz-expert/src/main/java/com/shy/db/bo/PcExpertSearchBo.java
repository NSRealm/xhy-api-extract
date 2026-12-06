package com.shy.db.bo;

import com.shy.common.vo.SearchFieldVo;
import java.util.List;

/**
 * @author lxl
 * @Description 官网会员名录搜索bo
 * @createTime 2024年03月18日 11:13:00
 */
public class PcExpertSearchBo {
    /**
     * 分页
     */
    private Integer page;
    private Integer size;
    private List<SearchFieldVo> searchCondition;

    public PcExpertSearchBo() {
    }

    /**
     * 分页
     */
    public Integer getPage() {
        return this.page;
    }

    public Integer getSize() {
        return this.size;
    }

    public List<SearchFieldVo> getSearchCondition() {
        return this.searchCondition;
    }

    /**
     * 分页
     */
    public void setPage(final Integer page) {
        this.page = page;
    }

    public void setSize(final Integer size) {
        this.size = size;
    }

    public void setSearchCondition(final List<SearchFieldVo> searchCondition) {
        this.searchCondition = searchCondition;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof PcExpertSearchBo)) return false;
        final PcExpertSearchBo other = (PcExpertSearchBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$page = this.getPage();
        final Object other$page = other.getPage();
        if (this$page == null ? other$page != null : !this$page.equals(other$page)) return false;
        final Object this$size = this.getSize();
        final Object other$size = other.getSize();
        if (this$size == null ? other$size != null : !this$size.equals(other$size)) return false;
        final Object this$searchCondition = this.getSearchCondition();
        final Object other$searchCondition = other.getSearchCondition();
        if (this$searchCondition == null ? other$searchCondition != null : !this$searchCondition.equals(other$searchCondition)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof PcExpertSearchBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $page = this.getPage();
        result = result * PRIME + ($page == null ? 43 : $page.hashCode());
        final Object $size = this.getSize();
        result = result * PRIME + ($size == null ? 43 : $size.hashCode());
        final Object $searchCondition = this.getSearchCondition();
        result = result * PRIME + ($searchCondition == null ? 43 : $searchCondition.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "PcExpertSearchBo(page=" + this.getPage() + ", size=" + this.getSize() + ", searchCondition=" + this.getSearchCondition() + ")";
    }
}
