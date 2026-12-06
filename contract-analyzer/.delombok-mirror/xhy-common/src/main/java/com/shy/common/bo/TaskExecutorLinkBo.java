package com.shy.common.bo;

import java.io.Serializable;

/**
 * 任务执行人与关联业务跳转信息（站内信「我的任务」等场景）。
 */
public class TaskExecutorLinkBo implements Serializable {
    private static final long serialVersionUID = 1L;
    private Integer linkType;
    private Long linkId;

    public TaskExecutorLinkBo() {
    }

    public Integer getLinkType() {
        return this.linkType;
    }

    public Long getLinkId() {
        return this.linkId;
    }

    public void setLinkType(final Integer linkType) {
        this.linkType = linkType;
    }

    public void setLinkId(final Long linkId) {
        this.linkId = linkId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof TaskExecutorLinkBo)) return false;
        final TaskExecutorLinkBo other = (TaskExecutorLinkBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$linkType = this.getLinkType();
        final Object other$linkType = other.getLinkType();
        if (this$linkType == null ? other$linkType != null : !this$linkType.equals(other$linkType)) return false;
        final Object this$linkId = this.getLinkId();
        final Object other$linkId = other.getLinkId();
        if (this$linkId == null ? other$linkId != null : !this$linkId.equals(other$linkId)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof TaskExecutorLinkBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $linkType = this.getLinkType();
        result = result * PRIME + ($linkType == null ? 43 : $linkType.hashCode());
        final Object $linkId = this.getLinkId();
        result = result * PRIME + ($linkId == null ? 43 : $linkId.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "TaskExecutorLinkBo(linkType=" + this.getLinkType() + ", linkId=" + this.getLinkId() + ")";
    }
}
