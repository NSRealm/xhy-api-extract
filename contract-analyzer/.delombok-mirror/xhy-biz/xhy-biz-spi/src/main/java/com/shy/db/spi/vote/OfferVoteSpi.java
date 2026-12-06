package com.shy.db.spi.vote;

import java.util.List;

/**
 * 业务侧调用通用表决能力的契约（由 xhy-biz-election 实现）。
 *
 * <p>只暴露「建分组 + 批量事项」「按分组批量读概要」「取分组小程序码」三件事；
 * 票数、表决统计仍由通用表决结果页（activitySet/voteMatters）自己的接口提供。</p>
 */
public interface OfferVoteSpi {

    /**
     * 创建表决分组并批量写入表决事项，返回分组 id。
     * 调用方需自行保证在事务内调用（分组与事项需原子落库）。
     */
    Long createVoteGroup(VoteGroupCreateBo bo);

    /**
     * 按分组 id 批量读取分组概要（名称/起止时间/事项数）；不存在或已删的分组不返回。
     */
    List<VoteGroupBriefBo> getGroupBriefs(Integer shId, List<Long> groupIds);

    /**
     * 获取分组表决小程序码（已有则直接返回，否则生成后回写）。
     */
    String getGroupQrCode(Integer shId, Long groupId);

    /**
     * 结束分组：把分组结束时间置为当前时间，旧二维码不能再继续投票（已产生的表决记录保留）。
     */
    void endVoteGroup(Integer shId, Long groupId);
}
