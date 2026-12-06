package com.shy.common.dto;

import java.io.Serializable;
import java.util.List;

/**
 * 调整本次投票名单：移出未投 + 补充新人，可只填一侧。
 */
public class VoteRosterAdjustReq implements Serializable {
    private Integer shId;
    private Long declareId;
    private Long nodeId;
    /**
     * EQUAL-等额 DIFFERENCE-差额
     */
    private String voteType;
    /**
     * EXPERT_SIGN-会审 FINAL_COMMENT-终评；会审补充人员需为协会专家
     */
    private String scene;
    /**
     * 等额传 voteGroupId，差额传 electionId
     */
    private Long voteId;
    private List<Long> addUserIds;
    private List<Long> removeUserIds;
    private static final long serialVersionUID = 1L;

    public VoteRosterAdjustReq() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getDeclareId() {
        return this.declareId;
    }

    public Long getNodeId() {
        return this.nodeId;
    }

    /**
     * EQUAL-等额 DIFFERENCE-差额
     */
    public String getVoteType() {
        return this.voteType;
    }

    /**
     * EXPERT_SIGN-会审 FINAL_COMMENT-终评；会审补充人员需为协会专家
     */
    public String getScene() {
        return this.scene;
    }

    /**
     * 等额传 voteGroupId，差额传 electionId
     */
    public Long getVoteId() {
        return this.voteId;
    }

    public List<Long> getAddUserIds() {
        return this.addUserIds;
    }

    public List<Long> getRemoveUserIds() {
        return this.removeUserIds;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setDeclareId(final Long declareId) {
        this.declareId = declareId;
    }

    public void setNodeId(final Long nodeId) {
        this.nodeId = nodeId;
    }

    /**
     * EQUAL-等额 DIFFERENCE-差额
     */
    public void setVoteType(final String voteType) {
        this.voteType = voteType;
    }

    /**
     * EXPERT_SIGN-会审 FINAL_COMMENT-终评；会审补充人员需为协会专家
     */
    public void setScene(final String scene) {
        this.scene = scene;
    }

    /**
     * 等额传 voteGroupId，差额传 electionId
     */
    public void setVoteId(final Long voteId) {
        this.voteId = voteId;
    }

    public void setAddUserIds(final List<Long> addUserIds) {
        this.addUserIds = addUserIds;
    }

    public void setRemoveUserIds(final List<Long> removeUserIds) {
        this.removeUserIds = removeUserIds;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof VoteRosterAdjustReq)) return false;
        final VoteRosterAdjustReq other = (VoteRosterAdjustReq) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$declareId = this.getDeclareId();
        final Object other$declareId = other.getDeclareId();
        if (this$declareId == null ? other$declareId != null : !this$declareId.equals(other$declareId)) return false;
        final Object this$nodeId = this.getNodeId();
        final Object other$nodeId = other.getNodeId();
        if (this$nodeId == null ? other$nodeId != null : !this$nodeId.equals(other$nodeId)) return false;
        final Object this$voteId = this.getVoteId();
        final Object other$voteId = other.getVoteId();
        if (this$voteId == null ? other$voteId != null : !this$voteId.equals(other$voteId)) return false;
        final Object this$voteType = this.getVoteType();
        final Object other$voteType = other.getVoteType();
        if (this$voteType == null ? other$voteType != null : !this$voteType.equals(other$voteType)) return false;
        final Object this$scene = this.getScene();
        final Object other$scene = other.getScene();
        if (this$scene == null ? other$scene != null : !this$scene.equals(other$scene)) return false;
        final Object this$addUserIds = this.getAddUserIds();
        final Object other$addUserIds = other.getAddUserIds();
        if (this$addUserIds == null ? other$addUserIds != null : !this$addUserIds.equals(other$addUserIds)) return false;
        final Object this$removeUserIds = this.getRemoveUserIds();
        final Object other$removeUserIds = other.getRemoveUserIds();
        if (this$removeUserIds == null ? other$removeUserIds != null : !this$removeUserIds.equals(other$removeUserIds)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof VoteRosterAdjustReq;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $declareId = this.getDeclareId();
        result = result * PRIME + ($declareId == null ? 43 : $declareId.hashCode());
        final Object $nodeId = this.getNodeId();
        result = result * PRIME + ($nodeId == null ? 43 : $nodeId.hashCode());
        final Object $voteId = this.getVoteId();
        result = result * PRIME + ($voteId == null ? 43 : $voteId.hashCode());
        final Object $voteType = this.getVoteType();
        result = result * PRIME + ($voteType == null ? 43 : $voteType.hashCode());
        final Object $scene = this.getScene();
        result = result * PRIME + ($scene == null ? 43 : $scene.hashCode());
        final Object $addUserIds = this.getAddUserIds();
        result = result * PRIME + ($addUserIds == null ? 43 : $addUserIds.hashCode());
        final Object $removeUserIds = this.getRemoveUserIds();
        result = result * PRIME + ($removeUserIds == null ? 43 : $removeUserIds.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "VoteRosterAdjustReq(shId=" + this.getShId() + ", declareId=" + this.getDeclareId() + ", nodeId=" + this.getNodeId() + ", voteType=" + this.getVoteType() + ", scene=" + this.getScene() + ", voteId=" + this.getVoteId() + ", addUserIds=" + this.getAddUserIds() + ", removeUserIds=" + this.getRemoveUserIds() + ")";
    }
}
