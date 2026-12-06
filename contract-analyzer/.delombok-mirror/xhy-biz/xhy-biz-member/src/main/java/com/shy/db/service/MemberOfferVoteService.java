package com.shy.db.service;

import com.shy.db.dto.MemberOfferVoteLaunchDto;
import com.shy.db.vo.MemberOfferVoteLaunchVo;

import java.util.Map;

/**
 * 任职候选投票评选：按机构维护「任职 ↔ 投票组」关联，投票本身走通用表决。
 */
public interface MemberOfferVoteService {

    /**
     * 分页查询某机构的任职投票组（按创建时间倒序）
     */
    Map<String, Object> pageList(Integer shId, Integer branchId, Integer page, Integer size);

    /**
     * 以该机构全部待候选发起一轮投票评选（批量表决），返回投票组与小程序码
     */
    MemberOfferVoteLaunchVo launch(MemberOfferVoteLaunchDto dto);

    /**
     * 获取某轮投票组的小程序码（已有则直接返回，否则生成）
     */
    String getQrCode(Integer shId, Long voteId);

    /**
     * 删除任职投票组：逻辑删除关联记录，并结束对应表决分组（旧二维码不能再投，已产生的表决记录保留）。
     */
    void delete(Integer shId, Long voteId);
}
