package com.declare.entity.dto;

import javax.validation.constraints.NotNull;

public class FinalVotePageRequest {
    @NotNull
    private Integer shId;
    private Integer page;
    private Integer size;
    @NotNull
    private Long declareId;
    @NotNull
    private Long nodeId;
    /**
     * 可选；与 {@link #voteGroupId} 同时使用时以评审历史表中保存的 vote_group_id 为准
     */
    @NotNull
    private Long voteGroupId;

    public FinalVotePageRequest() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Integer getPage() {
        return this.page;
    }

    public Integer getSize() {
        return this.size;
    }

    public Long getDeclareId() {
        return this.declareId;
    }

    public Long getNodeId() {
        return this.nodeId;
    }

    /**
     * 可选；与 {@link #voteGroupId} 同时使用时以评审历史表中保存的 vote_group_id 为准
     */
    public Long getVoteGroupId() {
        return this.voteGroupId;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setPage(final Integer page) {
        this.page = page;
    }

    public void setSize(final Integer size) {
        this.size = size;
    }

    public void setDeclareId(final Long declareId) {
        this.declareId = declareId;
    }

    public void setNodeId(final Long nodeId) {
        this.nodeId = nodeId;
    }

    /**
     * 可选；与 {@link #voteGroupId} 同时使用时以评审历史表中保存的 vote_group_id 为准
     */
    public void setVoteGroupId(final Long voteGroupId) {
        this.voteGroupId = voteGroupId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof FinalVotePageRequest)) return false;
        final FinalVotePageRequest other = (FinalVotePageRequest) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$page = this.getPage();
        final Object other$page = other.getPage();
        if (this$page == null ? other$page != null : !this$page.equals(other$page)) return false;
        final Object this$size = this.getSize();
        final Object other$size = other.getSize();
        if (this$size == null ? other$size != null : !this$size.equals(other$size)) return false;
        final Object this$declareId = this.getDeclareId();
        final Object other$declareId = other.getDeclareId();
        if (this$declareId == null ? other$declareId != null : !this$declareId.equals(other$declareId)) return false;
        final Object this$nodeId = this.getNodeId();
        final Object other$nodeId = other.getNodeId();
        if (this$nodeId == null ? other$nodeId != null : !this$nodeId.equals(other$nodeId)) return false;
        final Object this$voteGroupId = this.getVoteGroupId();
        final Object other$voteGroupId = other.getVoteGroupId();
        if (this$voteGroupId == null ? other$voteGroupId != null : !this$voteGroupId.equals(other$voteGroupId)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof FinalVotePageRequest;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $page = this.getPage();
        result = result * PRIME + ($page == null ? 43 : $page.hashCode());
        final Object $size = this.getSize();
        result = result * PRIME + ($size == null ? 43 : $size.hashCode());
        final Object $declareId = this.getDeclareId();
        result = result * PRIME + ($declareId == null ? 43 : $declareId.hashCode());
        final Object $nodeId = this.getNodeId();
        result = result * PRIME + ($nodeId == null ? 43 : $nodeId.hashCode());
        final Object $voteGroupId = this.getVoteGroupId();
        result = result * PRIME + ($voteGroupId == null ? 43 : $voteGroupId.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "FinalVotePageRequest(shId=" + this.getShId() + ", page=" + this.getPage() + ", size=" + this.getSize() + ", declareId=" + this.getDeclareId() + ", nodeId=" + this.getNodeId() + ", voteGroupId=" + this.getVoteGroupId() + ")";
    }
}
