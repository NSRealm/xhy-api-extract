package com.shy.db.service;

import com.shy.db.entity.XhyActivityRoundInfo;
import com.shy.db.entity.XhyActivityRoundTableUser;
import org.springframework.web.multipart.MultipartFile;

import java.util.Date;
import java.util.List;
import java.util.Map;

public interface XhyActivityRaceRoundService {

    /**
     * 查询活动赛事轮次信息
     *
     * @param shId       商会id
     * @param activityId 活动id
     * @param groupId    分组id
     * @return 轮次数组
     */
    List<XhyActivityRoundInfo> getActivityRoundInfoList(Integer shId, Integer activityId, Long groupId);

    /**
     * 根据活动id 分组id 和轮次 获取这一轮的对阵记录
     *
     * @param shId       商会id
     * @param activityId 活动id
     * @param groupId    分组id
     * @param roundNum   轮次
     * @param page       页码
     * @param size       页面大小
     * @return 对阵记录
     */
    Map<String, Object> getActivityMatchTableList(Integer shId, Integer activityId, Long groupId, Integer roundNum, Integer page, Integer size);

    /**
     * 导入对阵表
     *
     * @param shId       商会id
     * @param activityId 活动id
     * @param groupId    分组id
     * @param roundNum   轮次
     * @param file       对阵表excel
     * @return 导入结果
     */
    Map<String, Object> importMatchTable(Integer shId, Integer activityId, Long groupId, Integer roundNum, MultipartFile file);

    /**
     * 移除对阵桌记录
     *
     * @param shId     商会id
     * @param tableIds 桌id
     * @param now      当前时间
     */
    void removeRoundTableList(Integer shId, List<Long> tableIds, Date now);

    /**
     * 移除对阵表用户记录
     *
     * @param shId     商会id
     * @param tableIds 桌id
     * @param now      当前时间
     */
    void removeRoundTableUsers(Integer shId, List<Long> tableIds, Date now);

    List<XhyActivityRoundTableUser> getActivityMatchTableUserList(Integer shId, Integer activityId, Long groupId, List<Long> userIds);
}
