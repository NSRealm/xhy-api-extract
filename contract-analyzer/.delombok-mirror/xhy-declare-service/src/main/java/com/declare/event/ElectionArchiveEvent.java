package com.declare.event;

import java.util.List;

/**
 * 旧投票归档事件（declare 域内部事件）—— 发起新选举/最终评议后，把同节点下的旧选举与旧评议归档。
 * <p>
 * 归档是跨服务调用（{@code ProjectElectionClient.archive} / {@code VoteClient.finalCommentArchive}），
 * 放到事务提交后异步执行：既避免"本次发起失败却已归档旧选举"，也不让请求线程等待远端。
 * 沿用仓库内 POJO 事件风格（参考 xhy-biz-order 的 {@code PayNotifyEvent}）。
 */
public class ElectionArchiveEvent {
    /**
     * 商会 ID
     */
    private final Integer shId;
    /**
     * 待归档的差额选举 id，走 {@code ProjectElectionClient.archive}
     */
    private final List<Long> electionIds;
    /**
     * 待归档的最终评议投票组 id，走 {@code VoteClient.finalCommentArchive}；无则传空集合
     */
    private final List<Long> voteGroupIds;

    public ElectionArchiveEvent(Integer shId, List<Long> electionIds, List<Long> voteGroupIds) {
        this.shId = shId;
        this.electionIds = electionIds;
        this.voteGroupIds = voteGroupIds;
    }

    /**
     * 商会 ID
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 待归档的差额选举 id，走 {@code ProjectElectionClient.archive}
     */
    public List<Long> getElectionIds() {
        return this.electionIds;
    }

    /**
     * 待归档的最终评议投票组 id，走 {@code VoteClient.finalCommentArchive}；无则传空集合
     */
    public List<Long> getVoteGroupIds() {
        return this.voteGroupIds;
    }
}
