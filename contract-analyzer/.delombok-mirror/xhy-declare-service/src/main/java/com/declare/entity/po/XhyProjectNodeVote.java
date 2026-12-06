package com.declare.entity.po;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 
 * </p>
 *
 * @author 
 * @since 2026-07-20
 */
@TableName("xhy_project_node_vote")
public class XhyProjectNodeVote implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long id;
    private Integer shId;
    private Long declareId;
    private Long historyId;
    private Long nodeId;
    /**
     * 投票人分组ID（专家组ID 或 用户组ID）
     */
    private Long expertGroupId;
    private Long voteGroupId;
    /**
     * 1=等额议事表决，2=差额选举
     */
    private Integer voteType;
    private Long electionId;
    private Boolean active;
    private Date createTime;
    private Date updateTime;
    @TableLogic
    private Boolean deleted;

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getDeclareId() {
        return this.declareId;
    }

    public Long getHistoryId() {
        return this.historyId;
    }

    public Long getNodeId() {
        return this.nodeId;
    }

    /**
     * 投票人分组ID（专家组ID 或 用户组ID）
     */
    public Long getExpertGroupId() {
        return this.expertGroupId;
    }

    public Long getVoteGroupId() {
        return this.voteGroupId;
    }

    /**
     * 1=等额议事表决，2=差额选举
     */
    public Integer getVoteType() {
        return this.voteType;
    }

    public Long getElectionId() {
        return this.electionId;
    }

    public Boolean getActive() {
        return this.active;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public Boolean getDeleted() {
        return this.deleted;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setDeclareId(final Long declareId) {
        this.declareId = declareId;
    }

    public void setHistoryId(final Long historyId) {
        this.historyId = historyId;
    }

    public void setNodeId(final Long nodeId) {
        this.nodeId = nodeId;
    }

    /**
     * 投票人分组ID（专家组ID 或 用户组ID）
     */
    public void setExpertGroupId(final Long expertGroupId) {
        this.expertGroupId = expertGroupId;
    }

    public void setVoteGroupId(final Long voteGroupId) {
        this.voteGroupId = voteGroupId;
    }

    /**
     * 1=等额议事表决，2=差额选举
     */
    public void setVoteType(final Integer voteType) {
        this.voteType = voteType;
    }

    public void setElectionId(final Long electionId) {
        this.electionId = electionId;
    }

    public void setActive(final Boolean active) {
        this.active = active;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }
}
