package com.shy.open.thirdPlatform.service;

import com.shy.open.thirdPlatform.dto.BaseInfo;
import com.shy.open.thirdPlatform.dto.CertAwardDto;
import com.shy.open.thirdPlatform.dto.activity.ActivityBaseInfo;
import com.shy.open.thirdPlatform.dto.activity.ActivityRoundInfoDto;

import java.util.Map;

public interface OpenThirdService {

    /**
     * 三方通过此接口上传证书
     *
     * @param certAwardDto 证书字段实体
     * @return
     */
    Long certUpload(CertAwardDto certAwardDto, String appId, String secret);

    /**
     * 获取活动详情
     *
     * @param activityId 活动id
     * @return 活动详情
     */
    ActivityBaseInfo getActivityDetail(Integer activityId, String appId, String secret);

    /**
     * 根据活动id 组别id 获取报名用户
     *
     * @param activityId 活动id
     * @param groupId    组id
     * @return 报名用户
     */
    Map<String, Object> getActivitySignUpUsers(Integer activityId, Long groupId, String appId, String secret);

    /**
     * 保存活动轮次对阵信息
     *
     * @param roundInfoDto 轮次对阵实体
     */
    void saveActivityRoundInfo(ActivityRoundInfoDto roundInfoDto, String appId, String secret);

    /**
     * 更新轮次对阵结果
     *
     * @param roundInfoDto 轮次对阵实体
     */
    void updateActivityRoundResult(ActivityRoundInfoDto roundInfoDto, String appId, String secret);

    /**
     * 根据token获取用户信息
     *
     * @param token 用户信息令牌
     * @return 用户信息
     */
    BaseInfo getUserDetailByToken(String token, String appId, String secret);

    void certDelete(Integer certId, String certNo, String appId, String secret);
}
