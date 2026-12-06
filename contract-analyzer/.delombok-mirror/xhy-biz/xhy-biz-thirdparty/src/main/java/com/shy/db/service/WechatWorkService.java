package com.shy.db.service;

import com.alibaba.fastjson.JSONObject;
import com.shy.db.entity.ZpWechatWork;
import com.shy.db.entity.ZpWechatWorkMapping;
import com.shy.db.entity.ZpWechatWorkUser;

import java.util.Date;
import java.util.List;
import java.util.Map;

public interface WechatWorkService {

    ZpWechatWork findByCorpId(String corpId);

    int insertWechatWork(ZpWechatWork wechatWork);

    int updateWechatWork(ZpWechatWork updateItem);

    int insertWechatWorkUser(ZpWechatWorkUser wechatWorkUser);

    ZpWechatWorkMapping findByExternalUserId(Integer shId, String external_userid);

    ZpWechatWorkUser findByUserId(Integer shId, String userId, String externalUserId);

    int updateWechatWorkUser(ZpWechatWorkUser user);

    void dealWechatMsg(JSONObject content);

    void syncMapping(Integer shId);

    ZpWechatWork findByShId(Integer shId);

    int insertWechatWorkMapping(ZpWechatWorkMapping mapping);

    List<Integer> findDistinctShId();

    ZpWechatWorkMapping findByExternalUserId(String externalUserId);

    Date findLastAddTime(Integer shId);

    int updateContactSecret(Integer shId, String contactSecret);

    int updateWechatWorkMapping(ZpWechatWorkMapping updateMapping);

    ZpWechatWorkMapping findByPendingId(Integer shId, String pendingId);

    void auth(String auth_code, String state);

    Map<String, Object> getGroupChatChamberInfo(String roomId);

    Map<String, Object> getChamberBuildByRoomId(String roomId);

    Integer findShIdByRoomId(String roomId);

    void updateChamberBuildItem(String roomId, String key, Integer status);

    void updateChamberBuildItemByShId(Integer shId, String key, Integer status);

    Map<String, Object> bindGroupChamber(String roomId, String chamberName);

    Map<String, Object> queryMinaAuthByRoomId(String roomId);

    Map<String, Object> queryMinaIcpByRoomId(String roomId);

    /** 实时查询手机号快速验证组件剩余次数，不落库。 */
    Map<String, Object> queryPhoneQuickVerifyUsageByRoomId(String roomId);
}
