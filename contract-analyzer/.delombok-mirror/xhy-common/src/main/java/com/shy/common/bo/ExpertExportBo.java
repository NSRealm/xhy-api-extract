package com.shy.common.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * @Description 专家库导出bo：在专家库列表搜索条件（关键字/分类/更多搜索/专家类型）之上叠加导出选项，
 * 保证导出结果与列表当前筛选结果一致
 */
@Schema(description = "专家库导出bo")
public class ExpertExportBo extends ExpertSearchBo {
    @Schema(description = "勾选导出的专家id列表，不传表示导出当前筛选结果全部")
    private List<Long> expertIds;

    public ExpertExportBo() {
    }

    public List<Long> getExpertIds() {
        return this.expertIds;
    }

    public void setExpertIds(final List<Long> expertIds) {
        this.expertIds = expertIds;
    }

    @Override
    public String toString() {
        return "ExpertExportBo(expertIds=" + this.getExpertIds() + ")";
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ExpertExportBo)) return false;
        final ExpertExportBo other = (ExpertExportBo) o;
        if (!other.canEqual((Object) this)) return false;
        if (!super.equals(o)) return false;
        final Object this$expertIds = this.getExpertIds();
        final Object other$expertIds = other.getExpertIds();
        if (this$expertIds == null ? other$expertIds != null : !this$expertIds.equals(other$expertIds)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ExpertExportBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = super.hashCode();
        final Object $expertIds = this.getExpertIds();
        result = result * PRIME + ($expertIds == null ? 43 : $expertIds.hashCode());
        return result;
    }
}
