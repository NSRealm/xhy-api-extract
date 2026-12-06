package com.shy.db.bo;

/**
 * 印章被模板引用计数（删章前拦截用）。
 */
public class DocumentSealUsageBo {
    private String asignSealId;
    private Integer usedCount;

    public DocumentSealUsageBo() {
    }

    public String getAsignSealId() {
        return this.asignSealId;
    }

    public Integer getUsedCount() {
        return this.usedCount;
    }

    public void setAsignSealId(final String asignSealId) {
        this.asignSealId = asignSealId;
    }

    public void setUsedCount(final Integer usedCount) {
        this.usedCount = usedCount;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof DocumentSealUsageBo)) return false;
        final DocumentSealUsageBo other = (DocumentSealUsageBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$usedCount = this.getUsedCount();
        final Object other$usedCount = other.getUsedCount();
        if (this$usedCount == null ? other$usedCount != null : !this$usedCount.equals(other$usedCount)) return false;
        final Object this$asignSealId = this.getAsignSealId();
        final Object other$asignSealId = other.getAsignSealId();
        if (this$asignSealId == null ? other$asignSealId != null : !this$asignSealId.equals(other$asignSealId)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof DocumentSealUsageBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $usedCount = this.getUsedCount();
        result = result * PRIME + ($usedCount == null ? 43 : $usedCount.hashCode());
        final Object $asignSealId = this.getAsignSealId();
        result = result * PRIME + ($asignSealId == null ? 43 : $asignSealId.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "DocumentSealUsageBo(asignSealId=" + this.getAsignSealId() + ", usedCount=" + this.getUsedCount() + ")";
    }
}
