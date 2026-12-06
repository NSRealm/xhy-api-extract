package com.shy.db.service;

import com.alibaba.fastjson.JSONObject;
import com.shy.db.entity.ZpLogin;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/12/8
 */
public interface LoginService {

    ZpLogin getByOpenId(Integer shId, String openid);

    ZpLogin getById(Long id);

    void updateById(ZpLogin login);

    void cleanMemberId(Long userId);

    Map<String, Object> getLoginLogs(Integer shId, Integer page, Integer size, Integer type, Boolean authMobile);

    /**
     * 绑定/切换当前微信会话的登录身份。
     *
     * @param userId      目标用户id
     * @param loginUserId 当前登录主体的userId（服务端从令牌解析），必须与 userId 一致，
     *                    否则任何人都能把别人的 userId 绑进自己的会话造成身份冒用
     */
    void bindingMember(Integer shId, String openId, Long memberId, Long userId, Long offerId, Long loginUserId);

    void updateMobileByOpenId(String phoneNumber, String openId);

    ZpLogin getByUserId(Long userId);

    Map<Long, ZpLogin> getByUserIds(Integer shId, List<Long> userIds);

    List<Long> getUserIdsByShId(Integer shId);

    /**
     * 静默登录，写入login表
     */
    JSONObject login(Integer shId, String openid, String unionId, Boolean needTicket);

    /**
     * 生成管理小程序跳转 ticket（仅管理员且开通管理端时返回三件套，否则返回空 Map）。
     * token 一律只由 wxLogin(code 链路) 签发，ticket 获取不换发 token
     */
    Map<String, Object> getAdminTicket(Integer shId, Long userId);

    /**
     * 通过userId绑定memberId，以防由非会员变成会员时登录信息错乱
     */
    void bindingMemberByUserId(Long userId, Long memberId);

    void batchUpdate(List<ZpLogin> loginList);

    void cleanMemberIdByUserIds(List<Long> userIds, Long memberId);

    void cleanMemberIdByUserId(Long userId, Long oldMemberId);

    Integer statLoginData(Integer shId, String startDate, String endDate);

    List<Map<String, Object>> statLoginDataList(Integer shId, Date startDate, Date endDate);

    void logout(Long userId);

    /**
     * 退出登录：login 记录保留但身份解绑（userId 置 0，下次登录为游客态需重新绑定；记录不存在/已删除的会话不受影响）。
     * 按主键 in 更新，避免 user_id 普通索引等值更新在 RR 下的间隙锁交叉
     */
    void clearUserIdByUserId(Long userId);
}
