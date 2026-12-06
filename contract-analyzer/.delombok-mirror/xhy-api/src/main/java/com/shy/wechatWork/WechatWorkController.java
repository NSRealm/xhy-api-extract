package com.shy.wechatWork;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.shy.common.prop.WechatWorkProperties;
import com.shy.common.util.*;
import com.shy.db.entity.*;
import com.shy.db.enums.MemberTypeEnum;
import com.shy.db.enums.UserTypeEnum;
import com.shy.db.service.*;
import com.shy.wechatWork.aes.WXBizMsgCrypt;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;

/**
 * @author : zhaoli
 * @version : 1.0
 * @apiNote :
 * @since : 2022/7/25
 */
@RestController
@RequestMapping("wechatWork")
public class WechatWorkController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Resource
    private RedisUtil redisUtil;
    @Resource
    private WechatWorkUtil wechatWorkUtil;
    @Resource
    private WechatWorkService wechatWorkService;
    @Resource
    private MemberService memberService;
    @Resource
    private UserService userService;
    @Resource
    private CompanyService companyService;
    @Autowired
    private UserIndustryService userIndustryService;
    @Resource
    private WechatWorkProperties wechatWorkProperties;

    /**
     * @return 构造第三方应用oauth2链接
     */
    @GetMapping("/getOauthUrl")
    public Object getOauthUrl() {
        return ResponseUtil.ok(wechatWorkUtil.getOauthUrl());
    }

    /**
     * @return 获取访问用户身份
     */
    @RequestMapping("/getuserinfo3rd")
    public Object getuserinfo3rd(String code) {
        JSONObject resObj = wechatWorkUtil.getuserinfo3rd(code);
        return ResponseUtil.ok(resObj);
    }

    /**
     * @return 获取ticket
     */
    @GetMapping("/getTicket")
    public Object getTicket(String corpId) {
        Map<String, Object> result = new HashMap<>();
        if (CommonUtil.isBlank(corpId)) {
            return ResponseUtil.fail(-1, "企业ID不能为空");
        }
        ZpWechatWork wechatWork = wechatWorkService.findByCorpId(corpId);
        if (wechatWork == null) {
            return ResponseUtil.fail(-1, "企业ID不存在");
        }
        String ticket = wechatWorkUtil.getTicket(wechatWork.getCorpId(), wechatWork.getPermanentCode());
        result.put("ticket", ticket);
        result.put("agentId", wechatWork.getAgentId());
        return ResponseUtil.ok(result);
    }

    @GetMapping("getUserInfo")
    public Object getUserInfo(String externalUserId) {
        Map<String, Object> result = new HashMap<>();
        if (CommonUtil.isNotBlank(externalUserId)) {
            ZpWechatWorkMapping mapping = wechatWorkService.findByExternalUserId(externalUserId);
            if (mapping == null) {
                return ResponseUtil.fail(-1, "当前客户还未使用小程序");
            }
            XhyMember memberInfo = memberService.getMemberById(mapping.getMemberId());

            if (memberInfo != null) {
                //基本信息
                result.put("memberType", memberInfo.getMemberType());
                if (memberInfo.getMemberType() != null) {
                    result.put("memberTypeShow", MemberTypeEnum.getDescByType(memberInfo.getMemberType()));
                }
                result.put("memberNo", memberInfo.getMemberNo());
                result.put("jobs", memberInfo.getJobName());

                if (memberInfo.getJoinTime() != null) {
                    result.put("joinTime", DateFormatUtils.format(memberInfo.getJoinTime(), "yyyy-MM-dd"));
                }
                BigDecimal fee = memberService.getMembershipFeeByMemberId(memberInfo);
                result.put("fee", fee == null || fee.doubleValue() == 0 ? "无需缴费" : fee);
                if (memberInfo.getExpireTime() != null) {
                    result.put("expireTime", DateFormatUtils.format(memberInfo.getExpireTime(), "yyyy-MM-dd"));
                }

                //个人信息
                XhyUser primary = userService.getById(memberInfo.getUserId());
                result.put("userType", UserTypeEnum.CHARGE_PERSON.getUserType());
                result.put("userName", primary.getUsername());
                result.put("mobile", primary.getMobile());
                result.put("companyJob", primary.getCompanyJob());
                result.put("userCompanyName", primary.getCompanyName());

                //单位信息
                if (memberInfo.getCompanyId() > 0) {
                    XhyCompany company = companyService.findById(memberInfo.getCompanyId(), false);
                    result.put("companyName", company.getCompanyName());
                    result.put("companyAddress", company.getWorkPlace());
                    result.put("industryTag", userIndustryService.getTagNamesByMemberId(memberInfo.getShId(), memberInfo.getCompanyId()));
                    result.put("creditCode", company.getCreditCode());
                }
            }
        }
        return ResponseUtil.ok(result);
    }

    /**
     * @return 获取授权页网址
     */
    @GetMapping("getTempAuthCodeUrl")
    public String getTempAuthCodeUrl(String state) {
        return wechatWorkUtil.getTempAuthCodeUrl(state);
    }

    /**
     * @param auth_code 临时授权码
     * @param state     自定义参数
     * @return 使用临时授权码换取永久授权码
     */
    @RequestMapping("auth")
    public String auth(String auth_code, String state) {
        wechatWorkService.auth(auth_code, state);
        return "授权成功";
    }

    /**
     * @return 同步协会mapping表
     */
    @RequestMapping("syncMapping")
    public Object syncMapping(Integer shId) {
        wechatWorkService.syncMapping(shId);
        return ResponseUtil.ok();
    }

    /**
     * @return 同步协会外部客户
     */
    @RequestMapping("syncExternalUsers")
    public Object syncExternalUsers(String corpId) {
        String key = "syncExternalUsers:" + corpId;
        if (redisUtil.tryLock(key, 60 * 60 * 1000)) {
            ZpWechatWork wechatWork = wechatWorkService.findByCorpId(corpId);
            if (wechatWork != null) {
                String accessToken = wechatWorkUtil.getContactToken(wechatWork.getContactSecret(), wechatWork.getCorpId());
                String res = wechatWorkUtil.getFollowUserList(accessToken);
                JSONObject resObj = JSON.parseObject(res);
                if ("ok".equals(resObj.getString("errmsg"))) {
                    JSONArray followUsers = resObj.getJSONArray("follow_user");
                    List<String> rsList = new ArrayList<>();
                    Date lastAddTime = wechatWorkService.findLastAddTime(wechatWork.getShId());
                    wechatWorkUtil.batchGetContactList("", accessToken, followUsers, rsList, lastAddTime == null ? 0 : lastAddTime.getTime() / 1000);
                    logger.info("==========总共获取到{}个联系人", rsList.size());
                    if (rsList.size() > 0) {
                        for (String item : rsList) {
                            JSONObject itemObj = JSONObject.parseObject(item);
                            JSONObject followInfo = itemObj.getJSONObject("follow_info");
                            JSONObject externalContact = itemObj.getJSONObject("external_contact");

                            ZpWechatWorkUser wechatWorkUser = new ZpWechatWorkUser();
                            wechatWorkUser.setShId(wechatWork.getShId());
                            wechatWorkUser.setExternalWxUserId(externalContact.getString("external_userid"));
                            wechatWorkUser.setAddTime(new Date(followInfo.getLong("createtime") * 1000L));
                            wechatWorkUser.setExternalAvatar(externalContact.getString("avatar"));
                            wechatWorkUser.setWxUserId(followInfo.getString("userid"));
                            wechatWorkUser.setExternalAddWay(followInfo.getShort("add_way"));
                            JSONArray mobiles = followInfo.getJSONArray("remark_mobiles");
                            if (mobiles != null && mobiles.size() > 0) {
                                wechatWorkUser.setExternalMobiles(mobiles.toJSONString());
                            }
                            wechatWorkUser.setExternalGender(externalContact.getShort("gender"));
                            wechatWorkUser.setExternalName(externalContact.getString("name"));
                            wechatWorkUser.setExternalRemark(followInfo.getString("remark"));
                            wechatWorkUser.setExternalType(externalContact.getShort("type"));
                            wechatWorkUser.setCreateTime(new Date());
                            wechatWorkUser.setUpdateTime(new Date());
                            wechatWorkUser.setId(SequenceUtils.getLongSequence());

                            //查询映射表获取openId
                            ZpWechatWorkMapping mapping = wechatWorkService.findByExternalUserId(wechatWork.getShId(), externalContact.getString("external_userid"));
                            if (mapping != null) {
                                wechatWorkUser.setExternalOpenId(mapping.getOpenId());
                            }
                            wechatWorkService.insertWechatWorkUser(wechatWorkUser);
                        }
                    }

                    wechatWorkService.syncMapping(wechatWork.getShId());
                } else {
                    return ResponseUtil.fail(-1, resObj.getString("errmsg"));
                }
            } else {
                return ResponseUtil.fail(-1, "没有找到对应的企业");
            }
        }
        return ResponseUtil.ok();
    }

    @RequestMapping("authCallBack")
    public String authCallBack(String msg_signature, String timestamp, String nonce, String echostr, @RequestBody(required = false) String body) {
        logger.info("authCallBack: " + body);
        //需要返回的明文
        String sEchoStr = "";
        try {
            WXBizMsgCrypt wxcpt = new WXBizMsgCrypt(wechatWorkProperties.getSToken(), wechatWorkProperties.getSEncodingAESKey(), wechatWorkProperties.getSuiteId());
            if (body != null && !"".equals(body)) {
                sEchoStr = wxcpt.decryptMsg(msg_signature, timestamp, nonce, body);
            } else {
                sEchoStr = wxcpt.verifyURL(msg_signature, timestamp, nonce, echostr);
            }
        } catch (Exception e) {
            //验证URL失败，错误原因请查看异常
            logger.error("==========验证异常：" + e.getMessage());
        }
        logger.info("authCallBack: " + sEchoStr);
        return "success";
    }

    /**
     * @return 企业微信回调
     */
    @RequestMapping("userCallback")
    public String userCallback(String msg_signature, String timestamp, String nonce, String echostr, @RequestBody(required = false) String body) {
        logger.info("msg_signature: " + msg_signature);
        logger.info("timestamp: " + timestamp);
        logger.info("nonce: " + nonce);
        logger.info("echostr: " + echostr);
        //需要返回的明文
        String sEchoStr;
        try {
            //解析body获取corpId
            if (CommonUtil.isNotBlank(body)) {
                JSONObject obj = XMLParseUtil.xmltoJson(body);
                WXBizMsgCrypt wxcpt = new WXBizMsgCrypt(wechatWorkProperties.getSToken(), wechatWorkProperties.getSEncodingAESKey(), obj.getJSONObject("xml").getString("ToUserName"));
                sEchoStr = wxcpt.decryptMsg(msg_signature, timestamp, nonce, body);
                logger.info("userCallback: " + sEchoStr);
            } else {
                WXBizMsgCrypt wxcpt = new WXBizMsgCrypt(wechatWorkProperties.getSToken(), wechatWorkProperties.getSEncodingAESKey(), wechatWorkProperties.getCorpId());
                sEchoStr = wxcpt.verifyURL(msg_signature, timestamp, nonce, echostr);
                return sEchoStr;
            }
        } catch (Exception e) {
            //验证URL失败，错误原因请查看异常
            logger.error("==========验证异常：" + e.getMessage());
        }

        return "success";
    }

}
