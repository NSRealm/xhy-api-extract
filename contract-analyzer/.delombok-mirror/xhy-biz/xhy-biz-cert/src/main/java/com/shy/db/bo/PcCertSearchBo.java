package com.shy.db.bo;

import com.shy.common.vo.SearchFieldVo;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 官网证书名录搜索 BO。
 */
public class PcCertSearchBo {
    private Integer page;
    private Integer size;
    private List<SearchFieldVo> searchCondition;
    @NotNull
    private Integer certId;

    public PcCertSearchBo() {
    }

    public Integer getPage() {
        return this.page;
    }

    public Integer getSize() {
        return this.size;
    }

    public List<SearchFieldVo> getSearchCondition() {
        return this.searchCondition;
    }

    public Integer getCertId() {
        return this.certId;
    }

    public void setPage(final Integer page) {
        this.page = page;
    }

    public void setSize(final Integer size) {
        this.size = size;
    }

    public void setSearchCondition(final List<SearchFieldVo> searchCondition) {
        this.searchCondition = searchCondition;
    }

    public void setCertId(final Integer certId) {
        this.certId = certId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof PcCertSearchBo)) return false;
        final PcCertSearchBo other = (PcCertSearchBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$page = this.getPage();
        final Object other$page = other.getPage();
        if (this$page == null ? other$page != null : !this$page.equals(other$page)) return false;
        final Object this$size = this.getSize();
        final Object other$size = other.getSize();
        if (this$size == null ? other$size != null : !this$size.equals(other$size)) return false;
        final Object this$certId = this.getCertId();
        final Object other$certId = other.getCertId();
        if (this$certId == null ? other$certId != null : !this$certId.equals(other$certId)) return false;
        final Object this$searchCondition = this.getSearchCondition();
        final Object other$searchCondition = other.getSearchCondition();
        if (this$searchCondition == null ? other$searchCondition != null : !this$searchCondition.equals(other$searchCondition)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof PcCertSearchBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $page = this.getPage();
        result = result * PRIME + ($page == null ? 43 : $page.hashCode());
        final Object $size = this.getSize();
        result = result * PRIME + ($size == null ? 43 : $size.hashCode());
        final Object $certId = this.getCertId();
        result = result * PRIME + ($certId == null ? 43 : $certId.hashCode());
        final Object $searchCondition = this.getSearchCondition();
        result = result * PRIME + ($searchCondition == null ? 43 : $searchCondition.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "PcCertSearchBo(page=" + this.getPage() + ", size=" + this.getSize() + ", searchCondition=" + this.getSearchCondition() + ", certId=" + this.getCertId() + ")";
    }
}
