package com.shy.db.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.shy.common.client.WxMaterialClient;
import com.shy.common.dto.WxMpMenuDto;
import com.shy.common.entity.WxMpPrivacyOwnerSetting;
import com.shy.common.entity.WxMpPrivacySettingList;
import com.shy.common.enums.Constants;
import com.shy.common.util.RedisUtil;
import com.shy.common.wechat.XhyWechatOpenComponentService;
import com.shy.common.wechat.XhyWxOpenService;
import com.shy.db.entity.TkChamber;
import com.shy.db.entity.ZpChamberVersion;
import com.shy.db.entity.ZpWxMpAuthorize;
import jodd.util.StringUtil;
import me.chanjar.weixin.common.api.WxConsts;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.message.WxMpXmlMessage;
import me.chanjar.weixin.mp.bean.message.WxMpXmlOutMessage;
import me.chanjar.weixin.mp.bean.message.WxMpXmlOutTextMessage;
import me.chanjar.weixin.mp.bean.result.WxMpUser;
import me.chanjar.weixin.open.api.WxOpenComponentService;
import me.chanjar.weixin.open.api.impl.WxOpenMessageRouter;
import me.chanjar.weixin.open.bean.WxOpenCreateResult;
import me.chanjar.weixin.open.bean.WxOpenGetResult;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import javax.annotation.PostConstruct;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author jwb
 */
@Service
public class WxOpenService extends XhyWxOpenService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(WxOpenService.class);
    @Autowired
    private ChamberMinaVersionService chamberMinaVersionService;
    @Autowired
    private ChamberService chamberService;
    @Autowired
    private WxMaterialClient wxMaterialClient;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private WxOpenFansService wxOpenFansService;
    private WxOpenMessageRouter wxOpenMessageRouter;
    private static final String APP_ID_TYPE = WxConsts.AppIdType.MINI_TYPE;
    private static final String SET_PRIVACY_SETTING = "https://api.weixin.qq.com/cgi-bin/component/setprivacysetting?access_token=";
    private static final String APPLY_PRIVACY = "https://api.weixin.qq.com/wxa/security/apply_privacy_interface?access_token=";
    private static final String APPLY_PRIVACY_STATUS = "https://api.weixin.qq.com/wxa/security/get_privacy_interface?access_token=";
    private static final String APPLY_PLUGIN = "https://api.weixin.qq.com/wxa/plugin?access_token=";
    private static final String GET_ICP_ENTRANCE_INFO = "https://api.weixin.qq.com/wxa/icp/get_icp_entrance_info?access_token=";
    /**
     * 微信付费能力「手机号快速验证组件」SPU，见开放平台付费管理文档（不是截图里的 1）
     */
    private static final String PHONE_QUICK_VERIFY_SPU_ID = "10000077";
    private static final String GET_CHARGE_USAGE = "https://api.weixin.qq.com/wxa/charge/usage/get?access_token=";

    public void addWebDomain(String appId, String domain) throws WxErrorException {
        ((XhyWechatOpenComponentService) getWxOpenComponentService()).addWebDomain(appId, domain);
    }

    public String setPrivacySetting(String appId) throws WxErrorException {
        JSONObject param = new JSONObject();
        WxMpPrivacyOwnerSetting ownerSetting = new WxMpPrivacyOwnerSetting();
        //1812@xiehuiyi.com 公司的邮箱
        ownerSetting.setContact_email("1812@xiehuiyi.com");
        //18971519827 秦总的手机号码
        ownerSetting.setContact_phone("18971519827");
        //18971519827 秦总的微信号
        ownerSetting.setContact_weixin("18971519827");
        ownerSetting.setNotice_method("弹窗");
        ownerSetting.setStore_region(1017);
        Map<String, String> map = new HashMap<>(8);
        map.put("UserInfo", "个人信息显示");
        map.put("Location", "计算距离");
        map.put("PhoneNumber", "用户登录");
        map.put("Contact", "保存名片到通讯录");
        map.put("AlbumWriteOnly", "保存图片");
        map.put("Invoice", "支付获取发票信息");
        map.put("Camera", "扫码");
        map.put("Album", "上传图片");
        map.put("Clipboard", "复制文章链接、腾讯会议ID、快递单号、用户评论等信息");
        map.put("MessageFile", "上传文件");
        List<WxMpPrivacySettingList> settingLists = map.entrySet().stream().map(e -> {
            WxMpPrivacySettingList settingList = new WxMpPrivacySettingList();
            settingList.setPrivacy_key(e.getKey());
            settingList.setPrivacy_text(e.getValue());
            return settingList;
        }).collect(Collectors.toList());
        param.put("owner_setting", ownerSetting);
        param.put("setting_list", settingLists);
        String accessToken = getWxOpenComponentService().getAuthorizerAccessToken(appId, false);
        return getWxOpenComponentService().post(SET_PRIVACY_SETTING + accessToken, param.toJSONString());
    }

    @PostConstruct
    public void init() {
        super.init();
        wxOpenMessageRouter = new WxOpenMessageRouter(this);
        
        //----------------------更新最新状态到数据库-----------------------------
        //消息类型，event
        //审核成功或者审核失败
        //微信内容安全检测回调事件
        //更新公众号群发消息发送结果
        //-------------------------------------------------------------------
        wxOpenMessageRouter.rule().handler((wxMpXmlMessage, map, wxMpService, wxSessionManager) -> {
            log.info("\n接收到 {} 公众号请求消息，内容：{}", wxMpService.getWxMpConfigStorage().getAppId(), wxMpXmlMessage);
            String msgType = wxMpXmlMessage.getMsgType();
            String event = wxMpXmlMessage.getEvent();
            String appId = wxMpService.getWxMpConfigStorage().getAppId();
            if (WxConsts.XmlMsgType.EVENT.equals(msgType)) {
                if (WxConsts.EventType.WEAPP_AUDIT_FAIL.equals(event) || WxConsts.EventType.WEAPP_AUDIT_SUCCESS.equals(event)) {
                    miniAppAuditEvent(wxMpXmlMessage, appId, event);
                }
                if (WxConsts.EventType.SUBSCRIBE.equals(event) || WxConsts.EventType.UNSUBSCRIBE.equals(event)) {
                    wxMpSubEvent(appId, wxMpXmlMessage, wxMpService, event);
                }
                if (WxConsts.EventType.CLICK.equals(event)) {
                    return wxMpClickEvent(wxMpXmlMessage);
                }
                if (WxConsts.EventType.WXA_MEDIA_CHECK.equals(event)) {
                    return wxaMediaCheck(wxMpXmlMessage);
                }
                if (WxConsts.EventType.MASS_SEND_JOB_FINISH.equals(event)) {
                    return updateMassSyncResult(appId, wxMpXmlMessage);
                }
            }
            return WxMpXmlOutMessage.TEXT().content("success").build();
        }).async(false).next();
    }

    private WxMpXmlOutMessage wxaMediaCheck(WxMpXmlMessage wxMpXmlMessage) {
        log.info("====微信内容安全监测回调：{}", wxMpXmlMessage.getAllFieldsMap());
        Object traceId = wxMpXmlMessage.getAllFieldsMap().get("trace_id");
        if (traceId == null) {
            return WxMpXmlOutMessage.TEXT().content("success").build();
        }
        Object img = redisUtil.get(traceId.toString());
        if (img == null) {
            return WxMpXmlOutMessage.TEXT().content("success").build();
        }
        log.info("====微信内容安全监测回调：{}", img);
        String result = wxMpXmlMessage.getResult();
        JSONObject jsonObject = JSONObject.parseObject(result);
        Integer label = jsonObject.getInteger("label");
        if (label == null || label != 100) {
            log.error("微信内容安全监测异常：{}，地址：{}", label, img);
        }
        redisUtil.del(Constants.MINA_SEC_CHECK + traceId);
        return WxMpXmlOutMessage.TEXT().content("success").build();
    }

    private WxMpXmlOutMessage updateMassSyncResult(String appId, WxMpXmlMessage wxMpXmlMessage) {
        Long msgId = wxMpXmlMessage.getMsgId();
        log.info("======微信群发消息结果回调appId:{},msgId:{}", appId, msgId);
        String status = wxMpXmlMessage.getStatus();
        wxMaterialClient.updateMassSyncResult(appId, msgId, status);
        return WxMpXmlOutMessage.TEXT().content("success").build();
    }

    private WxMpXmlOutMessage wxMpClickEvent(WxMpXmlMessage message) {
        WxMpMenuDto menu = wxMaterialClient.getMenuByKey(message.getEventKey());
        if (menu == null) {
            return WxMpXmlOutMessage.TEXT().content("success").build();
        }
        WxMpXmlOutTextMessage outTextMessage = WxMpXmlOutMessage.TEXT().content(StringUtil.isBlank(menu.getContent()) ? menu.getMediaId() : menu.getContent()).fromUser(message.getToUser()).toUser(message.getFromUser()).build();
        log.info("==========菜单点击事件，组装回复消息:{}", outTextMessage);
        return outTextMessage;
    }

    private void wxMpSubEvent(String appId, WxMpXmlMessage wxMpXmlMessage, WxMpService wxMpService, String event) {
        ZpWxMpAuthorize auth = wxOpenFansService.getAuthByAppId(appId);
        if (auth == null) {
            throw new RuntimeException("公众号appId未找到匹配的商会！appId:" + appId);
        }
        if (auth.getType() != 2) {
            return;
        }
        try {
            WxMpUser mpUser = wxMpService.getUserService().userInfo(wxMpXmlMessage.getFromUser());
            wxOpenFansService.insertFans(mpUser, auth.getShId(), appId, event.equals(WxConsts.EventType.SUBSCRIBE));
        } catch (WxErrorException e) {
            //61016错误不记录到错误日志
            //错误代码：61016, 错误信息：function category of API need be confirmed by component rid: 641bc030-539f50a3-1bd73c12，
            // 微信原始报文：{"errcode":61016,"errmsg":"function category of API need be confirmed by component rid: 641bc030-539f50a3-1bd73c12"}
            if (e.getError().getErrorCode() != 61016) {
                log.error("=======微信公众号:{},粉丝关注报错：{}", auth.getNickname(), e.getMessage());
            }
        }
    }

    public void createAndBindingOpenAccount(String appId, Integer id) throws WxErrorException {
        String openAppId;
        WxOpenComponentService wxOpenComponentService = getWxOpenComponentService();
        TkChamber chamber = chamberService.findById(id);
        openAppId = bindingOpenAccount(chamber.getAppid(), wxOpenComponentService);
        if (openAppId != null) {
            bindingOpenAccount(appId, openAppId, wxOpenComponentService);
        }
    }

    private void bindingOpenAccount(String appId, String openAppId, WxOpenComponentService wxOpenComponentService) throws WxErrorException {
        WxOpenGetResult account = wxOpenComponentService.getOpenAccount(appId, APP_ID_TYPE);
        if (account == null || StringUtil.isBlank(account.getOpenAppid())) {
            wxOpenComponentService.bindOpenAccount(appId, APP_ID_TYPE, openAppId);
        }
    }

    private String bindingOpenAccount(String appId, WxOpenComponentService wxOpenComponentService) throws WxErrorException {
        String openAppId = null;
        WxOpenGetResult account = wxOpenComponentService.getOpenAccount(appId, APP_ID_TYPE);
        if (account == null || StringUtil.isBlank(openAppId = account.getOpenAppid())) {
            WxOpenCreateResult openAccount = wxOpenComponentService.createOpenAccount(appId, APP_ID_TYPE);
            if (openAccount != null) {
                openAppId = openAccount.getOpenAppid();
                wxOpenComponentService.bindOpenAccount(appId, APP_ID_TYPE, openAppId);
            }
        }
        return openAppId;
    }

    private void miniAppAuditEvent(WxMpXmlMessage wxMpXmlMessage, String appId, String event) {
        try {
            ZpChamberVersion version = new ZpChamberVersion();
            version.setAppId(appId);
            String smsMsg = "";
            String shName = "";
            Integer shId = null;
            try {
                List<ZpChamberVersion> versionList = chamberMinaVersionService.getChamberVersionByAppId(version.getAppId());
                if (!versionList.isEmpty()) {
                    ZpChamberVersion chamberVersion = versionList.get(0);
                    shName = chamberVersion.getShName();
                    shId = chamberVersion.getShId();
                }
            } catch (Exception e) {
                log.error("==========getChamberVersionByAppId throw Exception:{}", e.getMessage());
            }
            //审核成功，等待发布
            if (WxConsts.EventType.WEAPP_AUDIT_SUCCESS.equals(event)) {
                version.setAuditStatus(2);
                if (StringUtils.isNotEmpty(shName)) {
                    smsMsg = "小程序shId:" + shId + ",商会名:" + shName + " 审核成功";
                } else {
                    smsMsg = "小程序appId:" + version.getAppId() + " 审核成功";
                }
            } else 
            //审核失败
            if (WxConsts.EventType.WEAPP_AUDIT_FAIL.equals(event)) {
                version.setAuditStatus(-1);
                version.setAuditFailReason(wxMpXmlMessage.getReason());
                if (StringUtils.isNotEmpty(shName)) {
                    smsMsg = "小程序shId:" + shId + ",商会名:" + shName + " 审核失败，失败原由：" + version.getAuditFailReason();
                } else {
                    smsMsg = "小程序appId:" + version.getAppId() + " 审核失败，失败原由：" + version.getAuditFailReason();
                }
            }
            try {
                log.info("开始更新数据库审核版本信息");
                version.setAuditTime(new Date());
                version.setShId(shId);
                chamberMinaVersionService.updateChamberVersion(version);
                log.info("结束更新数据库审核版本信息");
            } catch (Exception e) {
                log.error("==========version update throw Exception:{}", e.getMessage());
            }
            if (StringUtils.isNotBlank(smsMsg)) {
                //发送短信提醒
                log.info(smsMsg);
            } else {
                log.info("the smsMsg is empty!");
            }
        } catch (Exception e) {
            log.error("审核版本消息接收，更新数据库异常:{}", e.getMessage());
        }
    }

    public String applyPrivacy(String appId) throws WxErrorException {
        JSONObject params = new JSONObject();
        params.put("api_name", "wx.getLocation");
        params.put("content", "用户定位主要用于获取：1.用户到协会活动地址之间的距离，2.用户到会员单位地址之间的距离，3.用户到协会合作商家地址之间的距离");
        JSONArray picList = new JSONArray();
        picList.add("https://shy-prod-1-1256800999.cos.ap-shanghai.myqcloud.com/shy/wx_audit/privacy/location_activity.jpg");
        picList.add("https://shy-prod-1-1256800999.cos.ap-shanghai.myqcloud.com/shy/wx_audit/privacy/location_member.jpg");
        picList.add("https://shy-prod-1-1256800999.cos.ap-shanghai.myqcloud.com/shy/wx_audit/privacy/location_shop.jpg");
        params.put("pic_list", picList);
        String accessToken = getWxOpenComponentService().getAuthorizerAccessToken(appId, false);
        return getWxOpenComponentService().post(APPLY_PRIVACY + accessToken, params.toJSONString());
    }

    public String getPrivacyStatus(String appId) throws WxErrorException {
        String accessToken = getWxOpenComponentService().getAuthorizerAccessToken(appId, false);
        String res = getWxOpenComponentService().get(APPLY_PRIVACY_STATUS + accessToken);
        JSONObject jsonObject = JSONObject.parseObject(res);
        Integer errcode = jsonObject.getInteger("errcode");
        if (errcode != null && errcode == 0) {
            return jsonObject.getJSONArray("interface_list").toJSONString();
        }
        return jsonObject.getString("errmsg");
    }

    public String applyPlugin(String appId, String pluginId) throws WxErrorException {
        String accessToken = getWxOpenComponentService().getAuthorizerAccessToken(appId, false);
        JSONObject param = new JSONObject();
        param.put("plugin_appid", pluginId);
        param.put("action", "apply");
        String res = getWxOpenComponentService().post(APPLY_PLUGIN + accessToken, param.toJSONString());
        JSONObject jsonObject = JSONObject.parseObject(res);
        Integer errcode = jsonObject.getInteger("errcode");
        if (errcode != null && errcode == 0) {
            return jsonObject.getJSONArray("plugin_list").toJSONString();
        }
        return jsonObject.getString("errmsg");
    }

    public String getIcpEntranceInfo(String appId) throws WxErrorException {
        String accessToken = getWxOpenComponentService().getAuthorizerAccessToken(appId, false);
        return getWxOpenComponentService().get(GET_ICP_ENTRANCE_INFO + accessToken);
    }

    /**
     * 查询手机号快速验证组件资源包用量，使用代小程序的 authorizer_access_token。
     */
    public String getPhoneQuickVerifyUsage(String appId, int offset, int limit) throws WxErrorException {
        String accessToken = getWxOpenComponentService().getAuthorizerAccessToken(appId, false);
        int pageSize = limit > 20 ? 20 : limit;
        String url = GET_CHARGE_USAGE + accessToken + "&spuId=" + PHONE_QUICK_VERIFY_SPU_ID + "&offset=" + offset + "&limit=" + pageSize;
        return getWxOpenComponentService().get(url);
    }

    public WxOpenMessageRouter getWxOpenMessageRouter() {
        return this.wxOpenMessageRouter;
    }
}
