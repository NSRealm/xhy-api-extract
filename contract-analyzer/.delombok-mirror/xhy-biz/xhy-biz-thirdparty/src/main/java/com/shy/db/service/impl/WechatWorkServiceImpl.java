package com.shy.db.service.impl;

import cn.hutool.core.exceptions.ValidateException;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.shy.common.bo.WebDomainSiteBo;
import com.shy.common.client.InfoClient;
import com.shy.common.util.*;
import com.shy.db.dao.XhyChamberBuildMapper;
import com.shy.db.dao.XhyWechatRoomMapper;
import com.shy.db.dao.ZpWechatWorkMapper;
import com.shy.db.dao.ZpWechatWorkMappingMapper;
import com.shy.db.dao.ZpWechatWorkUserMapper;
import com.shy.db.entity.TkChamber;
import com.shy.db.entity.XhyChamberBuild;
import com.shy.db.entity.XhyWechatRoom;
import com.shy.db.entity.ZpChamberVersion;
import com.shy.db.entity.ZpWechatWork;
import com.shy.db.entity.ZpWechatWorkMapping;
import com.shy.db.entity.ZpWechatWorkUser;
import com.shy.db.enums.ChamberBuildItemEnum;
import com.shy.db.enums.ChamberBuildStatusEnum;
import com.shy.db.service.ChamberMinaVersionService;
import com.shy.db.service.ChamberService;
import com.shy.db.service.WechatWorkService;
import com.shy.db.service.WxOpenApiService;
import com.shy.db.service.WxOpenService;
import com.shy.common.util.WechatWorkUtil;
import com.shy.db.util.ZPExample;
import me.chanjar.weixin.common.error.WxErrorException;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class WechatWorkServiceImpl implements WechatWorkService {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Resource
    private ZpWechatWorkMapper zpWechatWorkMapper;
    @Resource
    private ZpWechatWorkUserMapper zpWechatWorkUserMapper;
    @Resource
    private ZpWechatWorkMappingMapper zpWechatWorkMappingMapper;
    @Resource
    private WechatWorkUtil wechatWorkUtil;
    @Resource
    private RedisUtil redisUtil;
    @Resource
    private ChamberService chamberService;
    @Resource
    private ChamberMinaVersionService chamberMinaVersionService;
    @Resource
    private WxOpenApiService wxOpenApiService;
    @Resource
    private WxOpenService wxOpenService;
    @Resource
    private InfoClient infoClient;
    @Resource
    private XhyWechatRoomMapper xhyWechatRoomMapper;
    @Resource
    private XhyChamberBuildMapper xhyChamberBuildMapper;

    @Override
    public ZpWechatWork findByCorpId(String corpId) {
        ZPExample example = new ZPExample(ZpWechatWork.class);
        example.and().andEqualTo("corpId", corpId).andEqualTo("deleted", false);
        return zpWechatWorkMapper.selectByExampleLimitOne(example);
    }

    @Override
    public int insertWechatWork(ZpWechatWork wechatWork) {
        return zpWechatWorkMapper.insertSelective(wechatWork);
    }

    @Override
    public int updateWechatWork(ZpWechatWork wechatWork) {
        return zpWechatWorkMapper.updateByPrimaryKeySelective(wechatWork);
    }

    @Override
    public int insertWechatWorkUser(ZpWechatWorkUser wechatWorkUser) {
        return zpWechatWorkUserMapper.insertSelective(wechatWorkUser);
    }

    @Override
    public ZpWechatWorkMapping findByExternalUserId(Integer shId, String external_userid) {
        ZPExample example = new ZPExample(ZpWechatWorkMapping.class);
        example.and().andEqualTo("deleted", false).andEqualTo("shId", shId).andEqualTo("externalUserId", external_userid);
        return zpWechatWorkMappingMapper.selectByExampleLimitOne(example);
    }

    @Override
    public ZpWechatWorkMapping findByExternalUserId(String external_userid) {
        ZPExample example = new ZPExample(ZpWechatWorkMapping.class);
        example.and().andEqualTo("deleted", false).andEqualTo("externalUserId", external_userid);
        return zpWechatWorkMappingMapper.selectByExampleLimitOne(example);
    }

    @Override
    public Date findLastAddTime(Integer shId) {
        return zpWechatWorkUserMapper.findLastAddTime(shId);
    }

    @Override
    public int updateContactSecret(Integer shId, String contactSecret) {
        ZPExample example = new ZPExample(ZpWechatWork.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", false);

        ZpWechatWork wechatWork = new ZpWechatWork();
        wechatWork.setContactSecret(contactSecret);
        return zpWechatWorkMapper.updateByExampleSelective(wechatWork, example);
    }

    @Override
    public int updateWechatWorkMapping(ZpWechatWorkMapping updateMapping) {
        return zpWechatWorkMappingMapper.updateByPrimaryKeySelective(updateMapping);
    }

    @Override
    public ZpWechatWorkMapping findByPendingId(Integer shId, String pendingId) {
        ZPExample example = new ZPExample(ZpWechatWorkMapping.class);
        example.and().andEqualTo("deleted", false).andEqualTo("pendingId", pendingId);
        return zpWechatWorkMappingMapper.selectByExampleLimitOne(example);
    }

    @Override
    public void auth(String auth_code, String state) {
        String res = wechatWorkUtil.getPermanentCode(auth_code);
        JSONObject resObj = JSON.parseObject(res);
        if (resObj.containsKey("access_token")) {
            String accessToken = resObj.getString("access_token");
            JSONObject corpInfo = resObj.getJSONObject("auth_corp_info");
            JSONObject authInfo = resObj.getJSONObject("auth_info");
            String corpId = corpInfo.getString("corpid");
            redisUtil.set(WechatWorkUtil.REDIS_KEY_CROP_TOKEN + corpId, accessToken, resObj.getInteger("expires_in"));

            Integer agentId = 0;
            JSONArray agents = authInfo.getJSONArray("agent");
            if (agents.size() == 1) {
                agentId = agents.getJSONObject(0).getInteger("agentid");
            } else if (agents.size() > 1) {
                for (int i = 0; i < agents.size(); i++) {
                    JSONObject item = agents.getJSONObject(i);
                    if ("协会易".equals(item.getString("name"))) {
                        agentId = item.getInteger("agentid");
                        break;
                    }
                }
            }

            //判断数据库中是否已存在协会信息
            ZpWechatWork wechatWork = findByCorpId(corpId);
            if (wechatWork == null) {
                wechatWork = new ZpWechatWork();
                wechatWork.setCorpId(corpInfo.getString("corpid"));
                wechatWork.setCorpType(corpInfo.getString("corp_type"));
                wechatWork.setName(corpInfo.getString("corp_name"));
                wechatWork.setLogo(corpInfo.getString("corp_square_logo_url"));
                wechatWork.setPermanentCode(resObj.getString("permanent_code"));
                if (CommonUtil.isNotBlank(state)) {
                    wechatWork.setShId(Integer.parseInt(state));
                }
                wechatWork.setCreateTime(new Date());
                wechatWork.setUpdateTime(new Date());
                wechatWork.setId(SequenceUtils.getLongSequence());
                wechatWork.setAgentId(agentId);

                insertWechatWork(wechatWork);
            } else {
                ZpWechatWork updateItem = new ZpWechatWork();
                updateItem.setId(wechatWork.getId());
                updateItem.setUpdateTime(new Date());
                wechatWork.setAgentId(agentId);
                updateItem.setPermanentCode(resObj.getString("permanent_code"));
                updateWechatWork(updateItem);
            }
        }
    }

    @Override
    public ZpWechatWorkUser findByUserId(Integer shId, String userId, String externalUserId) {
        ZPExample example = new ZPExample(ZpWechatWorkUser.class);
        example.and().andEqualTo("shId", shId).andEqualTo("wxUserId", userId)
                .andEqualTo("externalWxUserId", externalUserId).andEqualTo("deleted", false);
        return zpWechatWorkUserMapper.selectByExampleLimitOne(example);
    }

    @Override
    public int updateWechatWorkUser(ZpWechatWorkUser user) {
        return zpWechatWorkUserMapper.updateByPrimaryKeySelective(user);
    }

    @Override
    public void dealWechatMsg(JSONObject result) {
        String changeType = result.getString("ChangeType");
        String userId = result.getString("UserID");
        String externalUserId = result.getString("ExternalUserID");
        String corpId = result.getString("AuthCorpId");
        if ("add_external_contact".equals(changeType) || "edit_external_contact".equals(changeType)) {
            ZpWechatWork wechatWork = findByCorpId(corpId);
            if (wechatWork != null) {
                String accessToken = wechatWorkUtil.getContactToken(wechatWork.getContactSecret(), wechatWork.getCorpId());
                if (CommonUtil.isNotBlank(accessToken)) {
                    String userInfo = wechatWorkUtil.getContactInfo(accessToken, externalUserId);
                    if (CommonUtil.isNotBlank(userInfo)) {
                        JSONObject obj = JSONObject.parseObject(userInfo);
                        if ("ok".equals(obj.getString("errmsg"))) {
                            JSONObject externalContact = obj.getJSONObject("external_contact");
                            ZpWechatWorkUser user = findByUserId(wechatWork.getShId(), userId, externalUserId);
                            if (user == null) {
                                user = new ZpWechatWorkUser();
                            }
                            user.setExternalWxUserId(externalUserId);
                            user.setExternalName(externalContact.getString("name"));
                            user.setExternalType(externalContact.getShort("type"));
                            user.setExternalAvatar(externalContact.getString("avatar"));
                            user.setExternalGender(externalContact.getShort("gender"));
                            user.setWxUserId(userId);
                            JSONArray followUsers = obj.getJSONArray("follow_user");
                            for (int i = 0; i < followUsers.size(); i++) {
                                JSONObject item = followUsers.getJSONObject(i);
                                if (userId.equals(item.getString("userid"))) {
                                    user.setExternalRemark(item.getString("remark"));
                                    user.setExternalAddWay(item.getShort("add_way"));
                                    user.setAddTime(new Date(item.getLong("createtime") * 1000L));
                                    if (item.containsKey("remark_mobiles") && item.getJSONArray("remark_mobiles").size() > 0) {
                                        user.setExternalMobiles(item.getJSONArray("remark_mobiles").toJSONString());
                                    }
                                    user.setShId(wechatWork.getShId());

                                    //查询映射表获取openId
                                    ZpWechatWorkMapping mapping = findByExternalUserId(wechatWork.getShId(), externalContact.getString("external_userid"));
                                    if (mapping != null) {
                                        user.setExternalOpenId(mapping.getOpenId());
                                    }

                                    if (user.getId() != null) {
                                        user.setUpdateTime(new Date());
                                        updateWechatWorkUser(user);
                                    } else {
                                        user.setCreateTime(new Date());
                                        user.setUpdateTime(new Date());
                                        user.setId(SequenceUtils.getLongSequence());
                                        insertWechatWorkUser(user);

                                        //同步当前商协会的wechatWorkMapping
                                        JSONObject param = new JSONObject();
                                        param.put("type", "syncMapping");
                                        param.put("shId", wechatWork.getShId());
                                        param.put("externalUserId", externalUserId);
                                        redisUtil.lSet(RedisBlockQueue.getKey(WechatWorkUtil.REDIS_KEY_CONTACT_MSG), param);
                                    }
                                }
                            }
                        } else {
                            logger.error("==========获取外部客户信息异常：{}", obj.getString("errmsg"));
                        }
                    }
                } else {
                    logger.error("==========获取企业：{}的外部联系人的token异常", wechatWork.getCorpId());
                }
            }
        }
    }

    @Override
    public void syncMapping(Integer shId) {
        ZpWechatWork zpWechatWork = findByShId(shId);
        if (zpWechatWork != null) {
            //查找没有映射关系的unionID和openId
            List<ZpWechatWorkMapping> list = zpWechatWorkMappingMapper.findNoMapping(shId);
            if (list != null && list.size() > 0) {
                for (ZpWechatWorkMapping item : list) {
                    if (CommonUtil.isNotBlank(item.getUnionId()) && CommonUtil.isNotBlank(item.getOpenId())) {
                        String externalUserId = wechatWorkUtil.unionidToExternalUserid(item.getUnionId(), item.getOpenId(), zpWechatWork.getCorpId(), zpWechatWork.getPermanentCode());
                        String pendingId = "";
                        if (CommonUtil.isBlank(externalUserId)) {
                            //查询pendingId
                            JSONObject resObj = wechatWorkUtil.idConvert(item.getUnionId(), item.getOpenId(), zpWechatWork.getCorpId(), zpWechatWork.getPermanentCode());
                            if (resObj != null) {
                                if (resObj.containsKey("external_userid")) {
                                    externalUserId = resObj.getString("external_userid");
                                } else if (resObj.containsKey("pending_id")) {
                                    pendingId = resObj.getString("pending_id");
                                }
                            }
                        }
                        if (CommonUtil.isNotBlank(externalUserId) || CommonUtil.isNotBlank(pendingId)) {
                            ZpWechatWorkMapping mapping = new ZpWechatWorkMapping();
                            mapping.setCorpId(zpWechatWork.getCorpId());
                            mapping.setOpenId(item.getOpenId());
                            mapping.setShId(item.getShId());
                            mapping.setMemberId(item.getMemberId());
                            mapping.setUserId(item.getUserId());
                            mapping.setUnionId(item.getUnionId());
                            if (CommonUtil.isNotBlank(externalUserId)) {
                                mapping.setExternalUserId(externalUserId);
                            }
                            if (CommonUtil.isNotBlank(pendingId)) {
                                mapping.setPendingId(pendingId);
                            }
                            mapping.setCreateTime(new Date());
                            mapping.setUpdateTime(new Date());
                            mapping.setId(SequenceUtils.getLongSequence());
                            try {
                                int count = insertWechatWorkMapping(mapping);
                                if (count > 0 && CommonUtil.isNotBlank(externalUserId)) {
                                    //更新zp_wechat_work_user表的externalOpenId
                                    ZpWechatWorkUser wechatWorkUser = new ZpWechatWorkUser();
                                    wechatWorkUser.setExternalOpenId(item.getOpenId());
                                    ZPExample example = new ZPExample(ZpWechatWorkUser.class);
                                    example.and().andEqualTo("shId", shId).andEqualTo("externalWxUserId", externalUserId);
                                    zpWechatWorkUserMapper.updateByExampleSelective(wechatWorkUser, example);
                                }
                            } catch (Exception e) {
                                logger.error("插入wechatWorkMapping失败：{}", e.getMessage());
                            }
                        }
                    }
                }
            }
        }
    }

    @Override
    public int insertWechatWorkMapping(ZpWechatWorkMapping mapping) {
        return zpWechatWorkMappingMapper.insertSelective(mapping);
    }

    @Override
    public List<Integer> findDistinctShId() {
        return zpWechatWorkUserMapper.findDistinctShId();
    }

    @Override
    public ZpWechatWork findByShId(Integer shId) {
        ZPExample example = new ZPExample(ZpWechatWork.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", false);
        return zpWechatWorkMapper.selectByExampleLimitOne(example);
    }

    @Override
    public Map<String, Object> getGroupChatChamberInfo(String roomId) {
        XhyWechatRoom room = findRoomByRoomId(roomId);
        if (room == null || room.getShId() == null) {
            return null;
        }
        TkChamber chamber = chamberService.findById(room.getShId());
        if (chamber == null || (chamber.getDeleted() != null && chamber.getDeleted() != 0)) {
            return null;
        }
        Map<String, Object> result = new HashMap<>();
        result.put("shId", chamber.getId());
        result.put("name", chamber.getName());
        result.put("shortName", chamber.getShortName());
        if (chamber.getExpireTime() != null) {
            result.put("expireTime", DateFormatUtils.format(chamber.getExpireTime(), "yyyy-MM-dd HH:mm:ss"));
        }
        result.put("domain", resolveMainDomain(chamber.getId()));
        result.put("wxacode", chamber.getWxacode());
        result.put("productId", chamber.getProductId());
        result.put("productText", resolveProductText(chamber.getProductId()));
        ZpChamberVersion version = chamberMinaVersionService.getChamberVersion(chamber.getId());
        if (version != null && CommonUtil.isNotBlank(version.getReleaseVersion())) {
            result.put("minaReleaseVersion", version.getReleaseVersion());
        }
        fillMinaAuth(result, version == null ? null : version.getWxAuthInfo());
        fillMinaIcp(result, version == null ? null : version.getIcpInfo());
        return result;
    }

    @Override
    public Map<String, Object> queryMinaAuthByRoomId(String roomId) {
        TkChamber chamber = findChamberByRoomId(roomId);
        if (chamber == null) {
            throw new ValidateException("当前群未关联协会");
        }
        if (CommonUtil.isBlank(chamber.getAppid())) {
            throw new ValidateException("当前协会未绑定小程序");
        }
        try {
            String response = wxOpenApiService.getMiniProgramAccountBasicInfoRaw(chamber.getAppid());
            JSONObject json = JSON.parseObject(response);
            if (json.getInteger("errcode") != null && json.getInteger("errcode") != 0) {
                throw new ValidateException(json.getString("errmsg"));
            }
            Long annualReviewEndTime = null;
            JSONObject wxVerifyInfo = json.getJSONObject("wx_verify_info");
            if (wxVerifyInfo != null && wxVerifyInfo.containsKey("annual_review_end_time")) {
                annualReviewEndTime = wxVerifyInfo.getLong("annual_review_end_time");
            }
            JSONObject wxAuthStore = new JSONObject();
            wxAuthStore.put("syncedAt", System.currentTimeMillis());
            wxAuthStore.put("annualReviewEndTime", annualReviewEndTime);
            wxAuthStore.put("basicInfo", json);
            String wxAuthJson = wxAuthStore.toJSONString();
            chamberMinaVersionService.updateWxAuthInfo(chamber.getId(), wxAuthJson);
            Map<String, Object> result = new HashMap<>();
            fillMinaAuth(result, wxAuthJson);
            return result;
        } catch (WxErrorException e) {
            throw new ValidateException(resolveWxError(e));
        }
    }

    @Override
    public Map<String, Object> queryMinaIcpByRoomId(String roomId) {
        TkChamber chamber = findChamberByRoomId(roomId);
        if (chamber == null) {
            throw new ValidateException("当前群未关联协会");
        }
        if (CommonUtil.isBlank(chamber.getAppid())) {
            throw new ValidateException("当前协会未绑定小程序");
        }
        try {
            String response = wxOpenService.getIcpEntranceInfo(chamber.getAppid());
            JSONObject json = JSON.parseObject(response);
            Integer errcode = json.getInteger("errcode");
            if (errcode != null && errcode != 0) {
                throw new ValidateException(json.getString("errmsg"));
            }
            JSONObject info = json.getJSONObject("info");
            String icpJson = info == null ? null : info.toJSONString();
            if (CommonUtil.isNotBlank(icpJson)) {
                chamberMinaVersionService.updateIcpInfo(chamber.getId(), icpJson);
            }
            Map<String, Object> result = new HashMap<>();
            fillMinaIcp(result, icpJson);
            return result;
        } catch (WxErrorException e) {
            throw new ValidateException(resolveWxError(e));
        }
    }

    @Override
    public Map<String, Object> queryPhoneQuickVerifyUsageByRoomId(String roomId) {
        TkChamber chamber = findChamberByRoomId(roomId);
        if (chamber == null) {
            throw new ValidateException("当前群未关联协会");
        }
        if (CommonUtil.isBlank(chamber.getAppid())) {
            throw new ValidateException("当前协会未绑定小程序");
        }
        try {
            String response = wxOpenService.getPhoneQuickVerifyUsage(chamber.getAppid(), 0, 20);
            if (CommonUtil.isBlank(response)) {
                throw new ValidateException("查询失败");
            }
            JSONObject json = JSON.parseObject(response);
            if (json == null) {
                throw new ValidateException("查询失败");
            }
            BigInteger remain = sumActivePhoneUsageRemain(chamber.getAppid(), json);
            Map<String, Object> result = new HashMap<>();
            result.put("phoneQuickVerifyText", "剩余" + remain.toString() + "次");
            return result;
        } catch (WxErrorException e) {
            throw new ValidateException(resolveWxError(e));
        }
    }

    /**
     * 微信 all 是生效资源包总量，不是剩余次数。剩余按生效中资源包的容量减去已用。
     */
    private BigInteger sumActivePhoneUsageRemain(String appId, JSONObject firstPage) throws WxErrorException {
        BigInteger remain = BigInteger.ZERO;
        boolean sawDetail = false;
        int offset = 0;
        int guard = 0;
        JSONObject page = firstPage;
        while (page != null && guard < 50) {
            guard++;
            assertWxOk(page);
            JSONArray detailList = page.getJSONArray("detailList");
            int count = detailList == null ? 0 : detailList.size();
            if (count > 0) {
                sawDetail = true;
                remain = remain.add(sumActivePackageRemain(detailList));
            }
            Integer total = page.getInteger("total");
            offset += count == 0 ? 20 : count;
            if (count == 0 || total == null || offset >= total) {
                break;
            }
            String response = wxOpenService.getPhoneQuickVerifyUsage(appId, offset, 20);
            if (CommonUtil.isBlank(response)) {
                throw new ValidateException("查询失败");
            }
            page = JSON.parseObject(response);
            if (page == null) {
                throw new ValidateException("查询失败");
            }
        }
        if (!sawDetail) {
            return nonNegative(parseUsageNumber(firstPage.getString("all"))
                    .subtract(parseUsageNumber(firstPage.getString("effectiveUse"))));
        }
        return remain;
    }

    private void assertWxOk(JSONObject json) {
        Integer errcode = json.getInteger("errcode");
        if (errcode != null && errcode != 0) {
            String errmsg = json.getString("errmsg");
            throw new ValidateException(CommonUtil.isBlank(errmsg) ? "查询失败" : errmsg);
        }
    }

    private BigInteger sumActivePackageRemain(JSONArray detailList) {
        BigInteger remain = BigInteger.ZERO;
        for (int i = 0; i < detailList.size(); i++) {
            JSONObject item = detailList.getJSONObject(i);
            if (item == null || item.getInteger("status") == null || item.getInteger("status") != 1) {
                continue;
            }
            BigInteger left = parseUsageNumber(item.getString("all")).subtract(parseUsageNumber(item.getString("used")));
            if (left.signum() > 0) {
                remain = remain.add(left);
            }
        }
        return remain;
    }

    private BigInteger parseUsageNumber(String raw) {
        if (CommonUtil.isBlank(raw)) {
            return BigInteger.ZERO;
        }
        try {
            return new BigInteger(raw.trim());
        } catch (NumberFormatException e) {
            return BigInteger.ZERO;
        }
    }

    private BigInteger nonNegative(BigInteger value) {
        if (value == null || value.signum() < 0) {
            return BigInteger.ZERO;
        }
        return value;
    }

    @Override
    public Map<String, Object> getChamberBuildByRoomId(String roomId) {
        XhyWechatRoom room = findRoomByRoomId(roomId);
        if (room == null || room.getShId() == null) {
            return null;
        }
        XhyChamberBuild build = findBuildByShId(room.getShId());
        List<Map<String, Object>> items = new ArrayList<>();
        for (ChamberBuildItemEnum itemEnum : ChamberBuildItemEnum.values()) {
            int status = itemEnum.readStatus(build);
            Map<String, Object> item = new HashMap<>();
            item.put("key", itemEnum.getKey());
            item.put("label", itemEnum.getLabel());
            item.put("status", status);
            item.put("statusText", ChamberBuildStatusEnum.of(status).getDesc());
            items.add(item);
        }
        Map<String, Object> result = new HashMap<>();
        result.put("shId", room.getShId());
        result.put("items", items);
        return result;
    }

    @Override
    public Integer findShIdByRoomId(String roomId) {
        XhyWechatRoom room = findRoomByRoomId(roomId);
        return room == null ? null : room.getShId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> bindGroupChamber(String roomId, String chamberName) {
        if (CommonUtil.isBlank(roomId)) {
            throw new ValidateException("roomId不能为空");
        }
        if (CommonUtil.isBlank(chamberName)) {
            throw new ValidateException("协会名称不能为空");
        }
        TkChamber chamber = chamberService.getByName(chamberName.trim());
        if (chamber == null || (chamber.getDeleted() != null && chamber.getDeleted() != 0)) {
            throw new ValidateException("未找到该协会");
        }
        XhyWechatRoom existing = findRoomByRoomId(roomId);
        if (existing != null && existing.getShId() != null && !existing.getShId().equals(chamber.getId())) {
            throw new ValidateException("当前群已关联其他协会");
        }
        Date now = new Date();
        XhyWechatRoom room = findAnyRoomByRoomId(roomId);
        if (room == null) {
            room = new XhyWechatRoom();
            room.setShId(chamber.getId());
            room.setRoomId(roomId);
            room.setDeleted(false);
            room.setCreateTime(now);
            room.setUpdateTime(now);
            xhyWechatRoomMapper.insertSelective(room);
        } else {
            room.setShId(chamber.getId());
            room.setDeleted(false);
            room.setUpdateTime(now);
            xhyWechatRoomMapper.updateByPrimaryKeySelective(room);
        }
        Map<String, Object> data = getGroupChatChamberInfo(roomId);
        if (data == null) {
            throw new ValidateException("关联失败，请稍后重试");
        }
        return data;
    }

    @Override
    public void updateChamberBuildItem(String roomId, String key, Integer status) {
        Integer shId = findShIdByRoomId(roomId);
        if (shId == null) {
            throw new ValidateException("当前群未关联协会");
        }
        updateChamberBuildItemByShId(shId, key, status);
    }

    @Override
    public void updateChamberBuildItemByShId(Integer shId, String key, Integer status) {
        ChamberBuildItemEnum itemEnum = ChamberBuildItemEnum.ofKey(key);
        if (itemEnum == null) {
            throw new ValidateException("配置项不存在");
        }
        if (status == null || ChamberBuildStatusEnum.of(status).getCode() != status) {
            throw new ValidateException("状态不合法");
        }
        if (shId == null) {
            throw new ValidateException("协会不存在");
        }
        Date now = new Date();
        XhyChamberBuild build = findBuildByShId(shId);
        if (build == null) {
            build = new XhyChamberBuild();
            build.setShId(shId);
            build.setDeleted(false);
            build.setCreateTime(now);
            itemEnum.writeStatus(build, status);
            build.setUpdateTime(now);
            xhyChamberBuildMapper.insertSelective(build);
            return;
        }
        itemEnum.writeStatus(build, status);
        build.setUpdateTime(now);
        xhyChamberBuildMapper.updateByPrimaryKeySelective(build);
    }

    private TkChamber findChamberByRoomId(String roomId) {
        XhyWechatRoom room = findRoomByRoomId(roomId);
        if (room == null || room.getShId() == null) {
            return null;
        }
        TkChamber chamber = chamberService.findById(room.getShId());
        if (chamber == null || (chamber.getDeleted() != null && chamber.getDeleted() != 0)) {
            return null;
        }
        return chamber;
    }

    private void fillMinaAuth(Map<String, Object> result, String wxAuthInfo) {
        result.put("minaAuthText", "未查询");
        if (CommonUtil.isBlank(wxAuthInfo)) {
            return;
        }
        try {
            JSONObject obj = JSON.parseObject(wxAuthInfo);
            if (obj == null) {
                return;
            }
            Long end = obj.getLong("annualReviewEndTime");
            boolean synced = obj.get("syncedAt") != null || Boolean.TRUE.equals(obj.getBoolean("migratedFromLegacy"));
            if (end != null && end > 0) {
                long daysRemaining = (end - System.currentTimeMillis() / 1000) / 86400;
                String date = DateFormatUtils.format(new Date(end * 1000L), "yyyy-MM-dd");
                if (daysRemaining > 90) {
                    result.put("minaAuthText", "已认证（" + date + "）");
                } else if (daysRemaining > 0) {
                    result.put("minaAuthText", daysRemaining + "天到期（" + date + "）");
                } else {
                    result.put("minaAuthText", "认证到期（" + date + "）");
                }
            } else if (synced) {
                result.put("minaAuthText", "未认证");
            }
        } catch (Exception e) {
            logger.warn("解析小程序认证信息失败", e);
        }
    }

    private void fillMinaIcp(Map<String, Object> result, String icpInfo) {
        result.put("minaIcpText", "未查询");
        result.put("minaIcpReason", "");
        if (CommonUtil.isBlank(icpInfo)) {
            return;
        }
        try {
            JSONObject info = JSON.parseObject(icpInfo);
            if (info == null) {
                return;
            }
            Integer status = info.getInteger("status");
            result.put("minaIcpText", resolveIcpStatusText(status));
            if (status != null && (status == 3 || status == 5)) {
                result.put("minaIcpReason", resolveIcpReason(info));
            }
        } catch (Exception e) {
            logger.warn("解析小程序备案信息失败", e);
            result.put("minaIcpText", "解析异常");
        }
    }

    private String resolveIcpStatusText(Integer status) {
        if (status == null) {
            return "未查询";
        }
        if (status == 2) {
            return "平台审核中";
        }
        if (status == 3) {
            return "平台审核驳回";
        }
        if (status == 4) {
            return "管局审核中";
        }
        if (status == 5) {
            return "管局审核驳回";
        }
        if (status == 6) {
            return "已备案";
        }
        if (status == 1024) {
            return "未备案";
        }
        if (status == 1025) {
            return "未备案(信息未填)";
        }
        if (status == 1026) {
            return "未备案(类目未填)";
        }
        if (status == 1027) {
            return "未备案(信息+类目未填)";
        }
        if (status == 1028) {
            return "未备案(未认证)";
        }
        if (status == 1029) {
            return "未备案(信息未填+未认证)";
        }
        if (status == 1030) {
            return "未备案(类目未填+未认证)";
        }
        if (status == 1031) {
            return "未备案(全部未完成)";
        }
        return "状态:" + status;
    }

    private String resolveIcpReason(JSONObject info) {
        JSONArray auditData = info.getJSONArray("audit_data");
        if (auditData == null || auditData.isEmpty()) {
            return "驳回原因未知";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < auditData.size(); i++) {
            JSONObject item = auditData.getJSONObject(i);
            if (item == null) {
                continue;
            }
            if (sb.length() > 0) {
                sb.append("；");
            }
            if (CommonUtil.isNotBlank(item.getString("key_name"))) {
                sb.append(item.getString("key_name")).append("：");
            }
            if (CommonUtil.isNotBlank(item.getString("error"))) {
                sb.append(item.getString("error"));
            }
        }
        return sb.toString();
    }

    private String resolveWxError(WxErrorException e) {
        if (e.getError() != null && CommonUtil.isNotBlank(e.getError().getErrorMsg())) {
            return e.getError().getErrorMsg();
        }
        return CommonUtil.isBlank(e.getMessage()) ? "查询失败" : e.getMessage();
    }

    private XhyWechatRoom findRoomByRoomId(String roomId) {
        if (CommonUtil.isBlank(roomId)) {
            return null;
        }
        ZPExample example = new ZPExample(XhyWechatRoom.class);
        example.and().andEqualTo("roomId", roomId).andEqualTo("deleted", false);
        return xhyWechatRoomMapper.selectByExampleLimitOne(example);
    }

    private XhyWechatRoom findAnyRoomByRoomId(String roomId) {
        if (CommonUtil.isBlank(roomId)) {
            return null;
        }
        ZPExample example = new ZPExample(XhyWechatRoom.class);
        example.and().andEqualTo("roomId", roomId);
        example.orderBy("deleted").asc().orderBy("id").desc();
        return xhyWechatRoomMapper.selectByExampleLimitOne(example);
    }

    private XhyChamberBuild findBuildByShId(Integer shId) {
        if (shId == null) {
            return null;
        }
        XhyChamberBuild build = xhyChamberBuildMapper.selectByPrimaryKey(shId);
        if (build == null || Boolean.TRUE.equals(build.getDeleted())) {
            return null;
        }
        return build;
    }

    private String resolveProductText(Integer productId) {
        if (productId == null) {
            return "";
        }
        if (productId == 0) {
            return "标准版";
        }
        if (productId == 1) {
            return "高级版";
        }
        if (productId == 2) {
            return "旗舰版";
        }
        return "";
    }

    private String resolveMainDomain(Integer shId) {
        try {
            WebDomainSiteBo main = infoClient.getMainSiteByShId(shId);
            if (main != null && CommonUtil.isNotBlank(main.getDomain())) {
                return main.getDomain();
            }
        } catch (Exception e) {
            logger.warn("查询协会主站点失败 shId={}", shId, e);
        }
        try {
            Map<Integer, List<WebDomainSiteBo>> siteMap = infoClient.getSiteByShIds(Collections.singletonList(shId));
            List<WebDomainSiteBo> sites = siteMap == null ? null : siteMap.get(shId);
            if (sites != null && !sites.isEmpty()) {
                for (WebDomainSiteBo site : sites) {
                    if (site != null && Boolean.TRUE.equals(site.getMainSite()) && CommonUtil.isNotBlank(site.getDomain())) {
                        return site.getDomain();
                    }
                }
                WebDomainSiteBo first = sites.get(0);
                if (first != null) {
                    return first.getDomain();
                }
            }
        } catch (Exception e) {
            logger.warn("查询协会站点失败 shId={}", shId, e);
        }
        return null;
    }
}
