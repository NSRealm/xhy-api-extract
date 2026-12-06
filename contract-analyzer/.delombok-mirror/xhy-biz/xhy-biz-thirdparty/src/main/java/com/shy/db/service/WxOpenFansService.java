package com.shy.db.service;

import com.shy.common.dto.TmpMsgUserInfo;
import com.shy.db.entity.ZpWxMpAuthorize;
import com.shy.db.entity.ZpWxOpenFans;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.result.WxMpUser;
import me.chanjar.weixin.open.bean.auth.WxOpenAuthorizerInfo;

import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/1/9
 */
public interface WxOpenFansService {

    void insertFans(WxMpUser mpUser, Integer shId);

    void insertFans(WxMpUser mpUser, Integer shId, String appId, boolean subscribe);

    ZpWxOpenFans getByOpenId(String openId);

    List<String> getOpenIdByUnionIds(List<String> unionIds);

    List<ZpWxOpenFans> getByUnionIds(List<String> unionIds);

    void addAllFans(WxMpService wxMpService, Integer shId, String appId);

    void setIndustry(WxMpService wxMpService);

    void addTemplate(WxMpService wxMpService);

    String getOpenIdByUnionId(String unionId, String appId);

    void insertMpInfo(WxOpenAuthorizerInfo authorizerInfo, Integer shId, String appId, Integer branchId);


    List<ZpWxMpAuthorize> getMpInfo(Integer shId, Integer branchId);

    /**
     * 该协会下全部已授权公众号，不按 branchId、也不按订阅号/服务号过滤。
     * 官网 JS-SDK 选号用这个。控制台 /set/Auth 用的是 {@link #getMpInfo(Integer, Integer)}，默认 branchId=0。
     */
    List<ZpWxMpAuthorize> getAuthorizedMpByShId(Integer shId);


    List<String> getAuthByShId(Integer shId);

    void updateAuthorizeByAppId(String appId);

    List<ZpWxMpAuthorize> getAuthAppIds();

    Map<String, Object> getFansByAppId(String appId, Integer page, Integer size);

    List<ZpWxOpenFans> getFansByAppId(String appId);

    ZpWxMpAuthorize getAuthByAppId(String appId);

    void batchUpdateFans(List<ZpWxOpenFans> fans);

    ZpWxMpAuthorize getMpAppIdByShId(Integer shId, int type);

    Map<String, Object> getTmpMsgUsers(Integer shId, Integer userType, Integer jobId, Boolean expired, Integer roleCode, Integer page, Integer size);

    Map<String, TmpMsgUserInfo> getMemberInfoByMpOpenId(String openIds);

    String getAllOpenIds(String appId);

    ZpWxMpAuthorize getMpInfoByType(Integer shId, int type);

    Map<Long, String> getMpOpenIdByUserIds(Integer shId, List<Long> userIds, String appId);

    void deleteMpAuth(Integer shId, String appId);
}
