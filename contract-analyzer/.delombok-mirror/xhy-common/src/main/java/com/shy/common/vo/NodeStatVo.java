package com.shy.common.vo;

public class NodeStatVo {
    private Long nodeId;
    private String nodeName;
    private Integer count;

    public Long getNodeId() {
        return this.nodeId;
    }

    public String getNodeName() {
        return this.nodeName;
    }

    public Integer getCount() {
        return this.count;
    }

    public void setNodeId(final Long nodeId) {
        this.nodeId = nodeId;
    }

    public void setNodeName(final String nodeName) {
        this.nodeName = nodeName;
    }

    public void setCount(final Integer count) {
        this.count = count;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof NodeStatVo)) return false;
        final NodeStatVo other = (NodeStatVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$nodeId = this.getNodeId();
        final Object other$nodeId = other.getNodeId();
        if (this$nodeId == null ? other$nodeId != null : !this$nodeId.equals(other$nodeId)) return false;
        final Object this$count = this.getCount();
        final Object other$count = other.getCount();
        if (this$count == null ? other$count != null : !this$count.equals(other$count)) return false;
        final Object this$nodeName = this.getNodeName();
        final Object other$nodeName = other.getNodeName();
        if (this$nodeName == null ? other$nodeName != null : !this$nodeName.equals(other$nodeName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof NodeStatVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $nodeId = this.getNodeId();
        result = result * PRIME + ($nodeId == null ? 43 : $nodeId.hashCode());
        final Object $count = this.getCount();
        result = result * PRIME + ($count == null ? 43 : $count.hashCode());
        final Object $nodeName = this.getNodeName();
        result = result * PRIME + ($nodeName == null ? 43 : $nodeName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "NodeStatVo(nodeId=" + this.getNodeId() + ", nodeName=" + this.getNodeName() + ", count=" + this.getCount() + ")";
    }

    public NodeStatVo(final Long nodeId, final String nodeName, final Integer count) {
        this.nodeId = nodeId;
        this.nodeName = nodeName;
        this.count = count;
    }

    public NodeStatVo() {
    }
}
