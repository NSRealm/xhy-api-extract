package com.shy.db.service;

import com.shy.db.bo.ZpActivityAdvise;
import com.shy.db.dto.VotePushMessage;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 活动live现场服务
 */
public interface ActivityLiveService {

    /**
     * 获取签到列表
     *
     * @param checkTime
     * @return 签到列表
     */
    Map<String, Object> getCheckInList(Integer shId, Integer activityId, Date checkTime);

    /**
     * 获取弹幕列表
     *
     * @return 弹幕列表
     */
    List<ZpActivityAdvise> getBulletChatList(Integer shId, Integer activityId);

    /**
     * 获取表决结果
     *
     * @param voteId voteId
     * @return 表决结果
     */
    VotePushMessage getVoteResult(Integer shId, Integer activityId, Long voteId);

    /**
     * 获取表决状态
     *
     * @param voteId voteId
     * @return 表决状态
     */
    VotePushMessage getVoteStatus(Integer shId, Integer activityId, Long voteId);

    /**
     * 整合四种类型统一返回
     *
     * @return 根据type获取到的数据
     */
    Object getDataByType(Integer shId, Integer activityId, Integer type, Long voteId, Date checkTime);
}
