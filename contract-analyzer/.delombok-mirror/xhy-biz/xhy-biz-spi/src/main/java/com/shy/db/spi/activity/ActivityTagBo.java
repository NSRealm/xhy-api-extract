package com.shy.db.spi.activity;

/**
 * 活动标签投影 BO —— 供 signup 域经 {@link ActivityTagReadSpi} 读取标签信息（替代 TkActivityTag 实体）。
 */
public class ActivityTagBo {
    /**
     * 标签 ID
     */
    private Long id;
    /**
     * 标签名
     */
    private String tagName;
    /**
     * 排序
     */
    private Integer sortOrder;
    /**
     * 职务 ID
     */
    private Integer jobId;

    public ActivityTagBo() {
    }

    /**
     * 标签 ID
     */
    public Long getId() {
        return this.id;
    }

    /**
     * 标签名
     */
    public String getTagName() {
        return this.tagName;
    }

    /**
     * 排序
     */
    public Integer getSortOrder() {
        return this.sortOrder;
    }

    /**
     * 职务 ID
     */
    public Integer getJobId() {
        return this.jobId;
    }

    /**
     * 标签 ID
     */
    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 标签名
     */
    public void setTagName(final String tagName) {
        this.tagName = tagName;
    }

    /**
     * 排序
     */
    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    /**
     * 职务 ID
     */
    public void setJobId(final Integer jobId) {
        this.jobId = jobId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ActivityTagBo)) return false;
        final ActivityTagBo other = (ActivityTagBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$jobId = this.getJobId();
        final Object other$jobId = other.getJobId();
        if (this$jobId == null ? other$jobId != null : !this$jobId.equals(other$jobId)) return false;
        final Object this$tagName = this.getTagName();
        final Object other$tagName = other.getTagName();
        if (this$tagName == null ? other$tagName != null : !this$tagName.equals(other$tagName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ActivityTagBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $jobId = this.getJobId();
        result = result * PRIME + ($jobId == null ? 43 : $jobId.hashCode());
        final Object $tagName = this.getTagName();
        result = result * PRIME + ($tagName == null ? 43 : $tagName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ActivityTagBo(id=" + this.getId() + ", tagName=" + this.getTagName() + ", sortOrder=" + this.getSortOrder() + ", jobId=" + this.getJobId() + ")";
    }
}
