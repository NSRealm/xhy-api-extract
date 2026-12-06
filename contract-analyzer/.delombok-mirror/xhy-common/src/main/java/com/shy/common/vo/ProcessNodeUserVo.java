package com.shy.common.vo;

import java.io.Serializable;
import java.util.List;

/**
 * 流程节点用户vo
 * @author ：ZhaoYuhao
 * @date   ：2025/11/20 11:43
 */
public class ProcessNodeUserVo implements Serializable {
    private List<UserVo> users;
    private ProcessNodeVo nodeInfo;
    private Double avgScore;

    public ProcessNodeUserVo() {
    }

    public List<UserVo> getUsers() {
        return this.users;
    }

    public ProcessNodeVo getNodeInfo() {
        return this.nodeInfo;
    }

    public Double getAvgScore() {
        return this.avgScore;
    }

    public void setUsers(final List<UserVo> users) {
        this.users = users;
    }

    public void setNodeInfo(final ProcessNodeVo nodeInfo) {
        this.nodeInfo = nodeInfo;
    }

    public void setAvgScore(final Double avgScore) {
        this.avgScore = avgScore;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ProcessNodeUserVo)) return false;
        final ProcessNodeUserVo other = (ProcessNodeUserVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$avgScore = this.getAvgScore();
        final Object other$avgScore = other.getAvgScore();
        if (this$avgScore == null ? other$avgScore != null : !this$avgScore.equals(other$avgScore)) return false;
        final Object this$users = this.getUsers();
        final Object other$users = other.getUsers();
        if (this$users == null ? other$users != null : !this$users.equals(other$users)) return false;
        final Object this$nodeInfo = this.getNodeInfo();
        final Object other$nodeInfo = other.getNodeInfo();
        if (this$nodeInfo == null ? other$nodeInfo != null : !this$nodeInfo.equals(other$nodeInfo)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ProcessNodeUserVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $avgScore = this.getAvgScore();
        result = result * PRIME + ($avgScore == null ? 43 : $avgScore.hashCode());
        final Object $users = this.getUsers();
        result = result * PRIME + ($users == null ? 43 : $users.hashCode());
        final Object $nodeInfo = this.getNodeInfo();
        result = result * PRIME + ($nodeInfo == null ? 43 : $nodeInfo.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ProcessNodeUserVo(users=" + this.getUsers() + ", nodeInfo=" + this.getNodeInfo() + ", avgScore=" + this.getAvgScore() + ")";
    }
}
