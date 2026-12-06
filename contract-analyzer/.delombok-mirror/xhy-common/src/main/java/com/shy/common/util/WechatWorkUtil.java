package com.shy.common.util;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.shy.common.prop.WechatWorkProperties;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.RedisUtil;
import com.shy.common.util.RestHttpUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;

@Component
public class WechatWorkUtil {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    //服务商CorpID
    public static String REDIS_KEY_SUITE_TICKET = "WECHAT_WORK_SUITE_TICKET";
    public static String REDIS_KEY_CONTACT_TOKEN = "WECHAT_WORK_CONTACT_TOKEN:";
    public static String REDIS_KEY_PROVIDER_TOKEN = "WECHAT_WORK_PROVIDER_TOKEN";
    public static String REDIS_KEY_SUITE_TOKEN = "WECHAT_WORK_SUITE_TOKEN";
    public static String REDIS_KEY_CROP_TOKEN = "WECHAT_WORK_CROP_TOKEN:";
    public static String REDIS_KEY_CROP_TICKET = "WECHAT_WORK_CROP_TICKET:";
    public static String REDIS_KEY_PRE_AUTH_TOKEN = "WECHAT_WORK_PRE_AUTH_TOKEN";
    public static String REDIS_KEY_CONTACT_MSG = "wechatWorkContactMsg";
    public static String REDIS_KEY_INTERNAL_TOKEN = "WECHAT_WORK_INTERNAL_TOKEN:";
    public static String REDIS_KEY_INTERNAL_JSAPI_TICKET = "WECHAT_WORK_INTERNAL_JSAPI_TICKET:";
    public static String REDIS_KEY_INTERNAL_AGENT_TICKET = "WECHAT_WORK_INTERNAL_AGENT_TICKET:";

    @Resource
    private RedisUtil redisUtil;
    @Resource
    private RestTemplate restTemplate;
    @Resource
    private WechatWorkProperties wechatWorkProperties;

    public String getOauthUrl() {
        String url = "https://open.weixin.qq.com/connect/oauth2/authorize?appid=%s&redirect_uri=%s&response_type=code&scope=snsapi_base&state=%s#wechat_redirect";
        return String.format(url, wechatWorkProperties.getSuiteId(), wechatWorkProperties.getAuthRedirectUrl(), "111");
    }

    public JSONObject getuserinfo3rd(String code) {
        String url = "https://qyapi.weixin.qq.com/cgi-bin/service/getuserinfo3rd?suite_access_token=%s&code=%s";
        url = String.format(url, getSuiteToken(), code);
        String res = RestHttpUtil.sendGetRequest(restTemplate, url);
        logger.info("============getuserinfo3rd:{}", res);
        return JSON.parseObject(res);
    }

    public String getTempAuthCodeUrl(String state) {
        String url = "https://open.work.weixin.qq.com/3rdapp/install?suite_id=%s&pre_auth_code=%s&redirect_uri=%s&state=%s";
        return String.format(url, wechatWorkProperties.getSuiteId(), getPreAuthCode(), wechatWorkProperties.getRedirectUrl(), state);
    }

    public String getContactToken(String contactSecret, String corpId) {
        String token = "";
        String key = REDIS_KEY_CONTACT_TOKEN + corpId;
        if (redisUtil.hasKey(key)) {
            token = redisUtil.get(key).toString();
        } else {
            String url = "https://qyapi.weixin.qq.com/cgi-bin/gettoken?corpid=%s&corpsecret=%s";
            url = String.format(url, corpId, contactSecret);
            String res = RestHttpUtil.sendGetRequest(restTemplate, url);
            logger.info("============getContactToken:{}", res);
            JSONObject resObj = JSON.parseObject(res);
            if (resObj.containsKey("access_token")) {
                token = resObj.getString("access_token");
                redisUtil.set(key, token, resObj.getLong("expires_in"));
            }
        }
        return token;
    }

    /**
     * @return 获取服务商凭证 用于服务商级别的接口调用，比如登录授权、推广二维码等
     */
    public String getProviderToken() {
        String token = "";
        if (redisUtil.hasKey(REDIS_KEY_PROVIDER_TOKEN)) {
            token = redisUtil.get(REDIS_KEY_PROVIDER_TOKEN).toString();
        } else {
            String url = "https://qyapi.weixin.qq.com/cgi-bin/service/get_provider_token";
            JSONObject param = new JSONObject();
            param.put("corpid", wechatWorkProperties.getCorpId());
            param.put("provider_secret", wechatWorkProperties.getCorpSecret());
            String res = RestHttpUtil.sendPostRequestJson(restTemplate, url, param.toJSONString());
            logger.info("============getProviderToken:{}", res);
            JSONObject resObj = JSON.parseObject(res);
            if (resObj.containsKey("provider_access_token")) {
                token = resObj.getString("provider_access_token");
                redisUtil.set(REDIS_KEY_PROVIDER_TOKEN, token, resObj.getLong("expires_in"));
            }
        }
        return token;
    }

    /**
     * @return 获取三方凭证
     */
    public String getSuiteToken() {
        String token = "";
        if (redisUtil.hasKey(REDIS_KEY_SUITE_TOKEN)) {
            token = redisUtil.get(REDIS_KEY_SUITE_TOKEN).toString();
        } else {
            String url = "https://qyapi.weixin.qq.com/cgi-bin/service/get_suite_token";
            JSONObject param = new JSONObject();
            param.put("suite_id", wechatWorkProperties.getSuiteId());
            param.put("suite_secret", wechatWorkProperties.getSuiteSecret());
            param.put("suite_ticket", getSuiteTicket());
            String res = RestHttpUtil.sendPostRequestJson(restTemplate, url, param.toJSONString());
            logger.info("============getSuiteToken:{}", res);
            JSONObject resObj = JSON.parseObject(res);
            if (resObj.containsKey("suite_access_token")) {
                token = resObj.getString("suite_access_token");
                redisUtil.set(REDIS_KEY_SUITE_TOKEN, token, resObj.getLong("expires_in"));
            }
        }
        return token;
    }

    /**
     * @param corpId        授权方corpid
     * @param permanentCode 永久授权码
     * @return 获取企业凭证
     */
    public String getCorpToken(String corpId, String permanentCode) {
        String token = "";
        String key = REDIS_KEY_CROP_TOKEN + corpId;
        if (redisUtil.hasKey(key)) {
            token = redisUtil.get(key).toString();
        } else {
            String url = "https://qyapi.weixin.qq.com/cgi-bin/service/get_corp_token?suite_access_token=" + getSuiteToken();
            JSONObject param = new JSONObject();
            param.put("auth_corpid", corpId);
            param.put("permanent_code", permanentCode);
            String res = RestHttpUtil.sendPostRequestJson(restTemplate, url, param.toJSONString());
            logger.info("============getCorpToken:{}", res);
            JSONObject resObj = JSON.parseObject(res);
            if (resObj.containsKey("access_token")) {
                token = resObj.getString("access_token");
                redisUtil.set(key, token, resObj.getLong("expires_in"));
            }
        }
        return token;
    }

    /**
     * @return 获取预授权码
     */
    public String getPreAuthCode() {
        String code = "";
        if (redisUtil.hasKey(REDIS_KEY_PRE_AUTH_TOKEN)) {
            code = redisUtil.get(REDIS_KEY_PRE_AUTH_TOKEN).toString();
        } else {
            String url = "https://qyapi.weixin.qq.com/cgi-bin/service/get_pre_auth_code?suite_access_token=" + getSuiteToken();
            String res = RestHttpUtil.sendGetRequest(restTemplate, url);
            logger.info("============getPreAuthCode:{}", res);
            JSONObject resObj = JSON.parseObject(res);
            if (resObj.getInteger("errcode") == 0) {
                code = resObj.getString("pre_auth_code");
                redisUtil.set(REDIS_KEY_PRE_AUTH_TOKEN, code, resObj.getLong("expires_in"));

                setSessionInfo(code);
            }
        }
        return code;
    }

    /**
     * @param preAuthCode 设置授权配置
     */
    public void setSessionInfo(String preAuthCode) {
        String url = "https://qyapi.weixin.qq.com/cgi-bin/service/set_session_info?suite_access_token=" + getSuiteToken();
        JSONObject param = new JSONObject();
        param.put("pre_auth_code", preAuthCode);
        JSONObject sessionInfo = new JSONObject();
        sessionInfo.put("auth_type", 1);//授权类型：0 正式授权， 1 测试授权。
        param.put("session_info", sessionInfo);
        RestHttpUtil.sendPostRequestJson(restTemplate, url, param.toJSONString());
    }

    /**
     * @return 获取企业永久授权码
     */
    public String getPermanentCode(String authCode) {
        String url = "https://qyapi.weixin.qq.com/cgi-bin/service/get_permanent_code?suite_access_token=" + getSuiteToken();
        JSONObject param = new JSONObject();
        param.put("auth_code", authCode);
        String res = RestHttpUtil.sendPostRequestJson(restTemplate, url, param.toJSONString());
        logger.info("============getPreAuthCode:{}", res);
        return res;
    }

    public String getSuiteTicket() {
        return redisUtil.hasKey(REDIS_KEY_SUITE_TICKET) ? redisUtil.get(REDIS_KEY_SUITE_TICKET).toString() : "";
    }

    /**
     * @return 获取全量部门信息
     */
    public List<Integer> getDepartments(String accessToken) {
        String url = "https://qyapi.weixin.qq.com/cgi-bin/department/simplelist?id=1&access_token=" + accessToken;
        String res = RestHttpUtil.sendGetRequest(restTemplate, url);
        JSONObject resObj = JSON.parseObject(res);
        List<Integer> departmentIds = new ArrayList<>();
        if (resObj.getInteger("errcode") == 0) {
            JSONArray departmentIdArr = resObj.getJSONArray("department_id");
            for (int i = 0; i < departmentIdArr.size(); i++) {
                departmentIds.add(departmentIdArr.getJSONObject(i).getInteger("id"));
            }
        }
        return departmentIds;
    }

    /**
     * @return 获取单个部门详情
     */
    public String getDepartmentInfo(String accessToken, Integer departmentId) {
        String url = "https://qyapi.weixin.qq.com/cgi-bin/department/get?id=%s&access_token=%s";
        url = String.format(url, departmentId, accessToken);
        return RestHttpUtil.sendGetRequest(restTemplate, url);
    }

    /**
     * @return 获取单个部门详情
     */
    public String getUserList(String accessToken, Integer departmentId) {
        String url = "https://qyapi.weixin.qq.com/cgi-bin/user/list?department_id=%s&access_token=%s";
        url = String.format(url, departmentId, accessToken);
        return RestHttpUtil.sendGetRequest(restTemplate, url);
    }

    /**
     * @return 获取配置了客户联系功能的成员列表
     */
    public String getFollowUserList(String accessToken) {
        String url = "https://qyapi.weixin.qq.com/cgi-bin/externalcontact/get_follow_user_list?access_token=" + accessToken;
        return RestHttpUtil.sendGetRequest(restTemplate, url);
    }

    /**
     * @return 获取客户详情
     */
    public String getContactInfo(String accessToken, String externalUserId) {
        String url = "https://qyapi.weixin.qq.com/cgi-bin/externalcontact/get?access_token=%s&external_userid=%s";
        url = String.format(url, accessToken, externalUserId);
        return RestHttpUtil.sendGetRequest(restTemplate, url);
    }

    /**
     * 批量获取客户详情
     */
    public void batchGetContactList(String cursor, String accessToken, JSONArray userIds, List<String> rsList, Long lastSyncTime) {
        String url = "https://qyapi.weixin.qq.com/cgi-bin/externalcontact/batch/get_by_user?access_token=" + accessToken;
        JSONObject param = new JSONObject();
        param.put("userid_list", userIds);
        param.put("cursor", cursor);
        param.put("limit", 100);
        String result = RestHttpUtil.sendPostRequestJson(restTemplate, url, param.toJSONString());
        JSONObject resObj = JSONObject.parseObject(result);
        cursor = resObj.getString("next_cursor");
        JSONArray externalContactList = resObj.getJSONArray("external_contact_list");
        boolean isEnd = false;
        if (externalContactList != null && externalContactList.size() > 0) {
            for (int i = 0; i < externalContactList.size(); i++) {
                rsList.add(externalContactList.getJSONObject(i).toJSONString());
                if (lastSyncTime != null && lastSyncTime > 0) {
                    long createTime = externalContactList.getJSONObject(i).getJSONObject("follow_info").getLong("createtime");
                    if (createTime <= lastSyncTime) {
                        isEnd = true;
                        break;
                    }
                }
            }
        }
        if (!isEnd && CommonUtil.isNotBlank(cursor) && externalContactList != null && externalContactList.size() == 100) {
            batchGetContactList(cursor, accessToken, userIds, rsList, lastSyncTime);
        }
    }

    /**
     * @return 企业主体unionid转换为第三方external_userid
     */
    public String unionidToExternalUserid(String unionId, String openId, String corpId, String permanentCode) {
        String url = "https://qyapi.weixin.qq.com/cgi-bin/externalcontact/unionid_to_external_userid?access_token=" + getCorpToken(corpId, permanentCode);
        JSONObject param = new JSONObject();
        param.put("unionid", unionId);
        param.put("openid", openId);
        String res = RestHttpUtil.sendPostRequestJson(restTemplate, url, param.toJSONString());
        JSONObject resObj = JSON.parseObject(res);
        if ("ok".equals(resObj.getString("errmsg"))) {
            return resObj.getString("external_userid");
        } else {
//			logger.error("unionid转external_userid：" + resObj.getString("errmsg"));
        }
        return null;
    }

    public String getTicket(String corpId, String permanentCode) {
        String key = REDIS_KEY_CROP_TICKET + corpId;
        if (redisUtil.hasKey(key)) {
            String ticket = (String) redisUtil.get(key);
            logger.info("=================redis REDIS_KEY_CROP_TICKET ticket:" + ticket);
            return ticket;
        } else {
            String url = "https://qyapi.weixin.qq.com/cgi-bin/ticket/get?type=agent_config&access_token=" + getCorpToken(corpId, permanentCode);
            String result = RestHttpUtil.sendGetRequest(restTemplate, url);
            logger.info("==============getTicket:" + result);
            JSONObject obj = JSONObject.parseObject(result);
            String ticket = obj.getString("ticket");
            Integer expires = obj.getInteger("expires_in");
            if (CommonUtil.isNotEmpty(ticket)) {
                redisUtil.set(key, ticket, expires);
                logger.info("=================重新生成 ticket:" + ticket);
            }
            return ticket;
        }
    }

    public String getInternalAccessToken() {
        String corpId = wechatWorkProperties.getInternalCorpId();
        String secret = wechatWorkProperties.getInternalSecret();
        if (CommonUtil.isBlank(corpId) || CommonUtil.isBlank(secret)) {
            return "";
        }
        String key = REDIS_KEY_INTERNAL_TOKEN + corpId;
        if (redisUtil.hasKey(key)) {
            return redisUtil.get(key).toString();
        }
        String url = "https://qyapi.weixin.qq.com/cgi-bin/gettoken?corpid=" + corpId + "&corpsecret=" + secret;
        String res = RestHttpUtil.sendGetRequest(restTemplate, url);
        logger.info("============getInternalAccessToken:{}", res);
        JSONObject resObj = JSON.parseObject(res);
        if (resObj == null || !resObj.containsKey("access_token")) {
            return "";
        }
        String token = resObj.getString("access_token");
        redisUtil.set(key, token, resObj.getLong("expires_in"));
        return token;
    }

    public String getInternalJsapiTicket() {
        return fetchInternalTicket(REDIS_KEY_INTERNAL_JSAPI_TICKET,
                "https://qyapi.weixin.qq.com/cgi-bin/get_jsapi_ticket?access_token=");
    }

    public String getInternalAgentTicket() {
        return fetchInternalTicket(REDIS_KEY_INTERNAL_AGENT_TICKET,
                "https://qyapi.weixin.qq.com/cgi-bin/ticket/get?type=agent_config&access_token=");
    }

    private String fetchInternalTicket(String redisPrefix, String urlPrefix) {
        String corpId = wechatWorkProperties.getInternalCorpId();
        String key = redisPrefix + corpId;
        if (redisUtil.hasKey(key)) {
            return (String) redisUtil.get(key);
        }
        String accessToken = getInternalAccessToken();
        if (CommonUtil.isBlank(accessToken)) {
            return "";
        }
        String result = RestHttpUtil.sendGetRequest(restTemplate, urlPrefix + accessToken);
        logger.info("==============fetchInternalTicket:{}", result);
        JSONObject obj = JSONObject.parseObject(result);
        if (obj == null) {
            return "";
        }
        String ticket = obj.getString("ticket");
        Integer expires = obj.getInteger("expires_in");
        if (CommonUtil.isNotEmpty(ticket)) {
            redisUtil.set(key, ticket, expires);
        }
        return ticket;
    }

    /**
     * 自建应用 OAuth code 换企业内部成员 userid
     */
    public String getInternalUserIdByCode(String code) {
        String accessToken = getInternalAccessToken();
        if (CommonUtil.isBlank(accessToken) || CommonUtil.isBlank(code)) {
            return "";
        }
        String url = "https://qyapi.weixin.qq.com/cgi-bin/user/getuserinfo?access_token=" + accessToken + "&code=" + code;
        String res = RestHttpUtil.sendGetRequest(restTemplate, url);
        logger.info("============getInternalUserIdByCode:{}", res);
        JSONObject obj = JSON.parseObject(res);
        if (obj == null) {
            return "";
        }
        String userId = obj.getString("UserId");
        if (CommonUtil.isBlank(userId)) {
            userId = obj.getString("userid");
        }
        return userId == null ? "" : userId;
    }

    /**
     * 拉取自建应用可见范围内某成员进行中的企微待办。接口失败时 list 为空并带 error。
     */
    public Map<String, Object> listInternalTodos(String wecomUserId) {
        Map<String, Object> result = new HashMap<>();
        List<Map<String, Object>> list = new ArrayList<>();
        result.put("list", list);
        result.put("error", "");
        if (CommonUtil.isBlank(wecomUserId)) {
            result.put("error", "未绑定企微账号");
            return result;
        }
        String accessToken = getInternalAccessToken();
        if (CommonUtil.isBlank(accessToken)) {
            result.put("error", "未配置自建应用参数");
            return result;
        }
        try {
            String cursor = "";
            for (int page = 0; page < 5; page++) {
                JSONObject param = new JSONObject();
                param.put("follower_id", wecomUserId);
                param.put("todo_status", 1);
                param.put("status_filter", new String[]{"proceed"});
                param.put("limit", 20);
                param.put("create_begin_time", formatTodoTime(System.currentTimeMillis() - 90L * 24 * 3600 * 1000));
                param.put("create_end_time", formatTodoTime(System.currentTimeMillis() + 30L * 24 * 3600 * 1000));
                if (CommonUtil.isNotBlank(cursor)) {
                    param.put("cursor", cursor);
                }
                String url = "https://qyapi.weixin.qq.com/cgi-bin/todo/list?access_token=" + accessToken;
                String res = postJsonQuiet(url, param.toJSONString());
                logger.info("============listInternalTodos user={} page={} res={}", wecomUserId, page, res);
                JSONObject obj = parseJsonQuiet(res);
                if (obj == null) {
                    result.put("error", "企微未开放待办列表接口");
                    break;
                }
                Integer errcode = toErrcode(obj.get("errcode"));
                if (errcode != null && errcode != 0) {
                    String errmsg = obj.getString("errmsg");
                    result.put("error", explainTodoError(errcode, errmsg));
                    logger.warn("拉取企微待办失败 user={} errcode={} errmsg={}",
                            wecomUserId, errcode, errmsg);
                    break;
                }
                JSONArray rows = firstJsonArray(obj, "todo_list", "todos", "item_list", "items");
                if (rows != null) {
                    for (int i = 0; i < rows.size(); i++) {
                        JSONObject item = asTodoItem(rows.get(i));
                        if (item == null) {
                            continue;
                        }
                        Map<String, Object> row = new HashMap<>();
                        row.put("todoId", firstString(item, "todo_id", "id"));
                        row.put("content", firstString(item, "content", "title"));
                        row.put("status", parseTodoStatus(item));
                        row.put("endTime", parseTodoEndTime(item));
                        fillTodoDetail(row, accessToken);
                        list.add(row);
                    }
                }
                Boolean hasMore = obj.getBoolean("has_more");
                cursor = obj.getString("next_cursor");
                if (cursor == null) {
                    cursor = obj.getString("cursor");
                }
                if (!Boolean.TRUE.equals(hasMore) || CommonUtil.isBlank(cursor)) {
                    break;
                }
            }
        } catch (Exception e) {
            logger.warn("拉取企微待办失败 user={}", wecomUserId, e);
            result.put("error", "待办查询失败");
        }
        return result;
    }

    private void fillTodoDetail(Map<String, Object> row, String accessToken) {
        if (row == null || CommonUtil.isNotBlank((String) row.get("content"))) {
            return;
        }
        String todoId = (String) row.get("todoId");
        if (CommonUtil.isBlank(todoId) || CommonUtil.isBlank(accessToken)) {
            return;
        }
        JSONObject param = new JSONObject();
        param.put("todo_id", todoId);
        String url = "https://qyapi.weixin.qq.com/cgi-bin/todo/get?access_token=" + accessToken;
        JSONObject obj = parseJsonQuiet(postJsonQuiet(url, param.toJSONString()));
        if (obj == null) {
            return;
        }
        Integer errcode = toErrcode(obj.get("errcode"));
        if (errcode != null && errcode != 0) {
            return;
        }
        String content = firstString(obj, "content", "title");
        if (CommonUtil.isNotBlank(content)) {
            row.put("content", content);
        }
        if (row.get("endTime") == null) {
            row.put("endTime", parseTodoEndTime(obj));
        }
        if (row.get("status") == null) {
            row.put("status", parseTodoStatus(obj));
        }
    }

    private String postJsonQuiet(String url, String body) {
        try {
            return RestHttpUtil.sendPostRequestJson(restTemplate, url, body);
        } catch (HttpStatusCodeException e) {
            String res = e.getResponseBodyAsString();
            logger.warn("企微待办接口 HTTP {} body={}", e.getStatusCode(), res);
            if (CommonUtil.isNotBlank(res)) {
                return res;
            }
            return "{\"errcode\":-1,\"errmsg\":\"待办接口HTTP " + e.getStatusCode().value() + "\"}";
        } catch (RestClientException e) {
            logger.warn("企微待办接口请求失败", e);
            return "{\"errcode\":-1,\"errmsg\":\"待办接口请求失败\"}";
        }
    }

    private JSONObject parseJsonQuiet(String res) {
        if (CommonUtil.isBlank(res)) {
            return null;
        }
        try {
            return JSON.parseObject(res);
        } catch (Exception e) {
            logger.warn("企微待办接口返回非 JSON: {}", res);
            return null;
        }
    }

    private String explainTodoError(Integer errcode, String errmsg) {
        if (errcode != null && errcode == 48001) {
            return "自建应用未授权待办接口";
        }
        if (isTodoListUnsupported(errcode, errmsg)) {
            return "企微未开放待办列表接口";
        }
        if (CommonUtil.isNotBlank(errmsg)) {
            return errmsg;
        }
        return "待办查询失败:" + errcode;
    }

    private boolean isTodoListUnsupported(Integer errcode, String errmsg) {
        if (errcode != null && (errcode == -1 || errcode == 50002 || errcode == 40058)) {
            if (CommonUtil.isBlank(errmsg)) {
                return errcode == -1;
            }
        }
        if (CommonUtil.isBlank(errmsg)) {
            return false;
        }
        String text = errmsg.toLowerCase();
        return text.contains("http 404")
                || text.contains("not found")
                || text.contains("api not exist")
                || text.contains("invalid uri")
                || text.contains("api unauthorized");
    }

    private Integer toErrcode(Object val) {
        if (val instanceof Number) {
            return ((Number) val).intValue();
        }
        if (val == null) {
            return null;
        }
        try {
            return Integer.parseInt(String.valueOf(val).trim());
        } catch (NumberFormatException ignore) {
            return null;
        }
    }

    private JSONObject asTodoItem(Object rawItem) {
        if (rawItem instanceof JSONObject) {
            return (JSONObject) rawItem;
        }
        if (rawItem instanceof Map) {
            return new JSONObject((Map<String, Object>) rawItem);
        }
        if (rawItem == null) {
            return null;
        }
        String todoId = String.valueOf(rawItem).trim();
        if (CommonUtil.isBlank(todoId) || "null".equalsIgnoreCase(todoId)) {
            return null;
        }
        JSONObject item = new JSONObject();
        item.put("todo_id", todoId);
        return item;
    }

    private JSONArray firstJsonArray(JSONObject obj, String... keys) {
        for (String key : keys) {
            JSONArray rows = obj.getJSONArray(key);
            if (rows != null) {
                return rows;
            }
        }
        return null;
    }

    private Integer parseTodoStatus(JSONObject item) {
        Object raw = item.get("todo_status");
        if (raw == null) {
            raw = item.get("status");
        }
        if (raw instanceof Number) {
            return ((Number) raw).intValue();
        }
        String text = raw == null ? "" : String.valueOf(raw);
        if ("proceed".equalsIgnoreCase(text) || "1".equals(text)) {
            return 1;
        }
        if ("finished".equalsIgnoreCase(text) || "0".equals(text)) {
            return 0;
        }
        return null;
    }

    private Long parseTodoEndTime(JSONObject item) {
        Long endTime = toUnixSeconds(item.get("end_time"));
        if (endTime != null) {
            return endTime;
        }
        Object deadline = item.get("deadline");
        if (deadline instanceof JSONObject) {
            JSONObject obj = (JSONObject) deadline;
            endTime = toUnixSeconds(obj.get("timestamp"));
            if (endTime != null) {
                return endTime;
            }
            return toUnixSeconds(obj.get("value"));
        }
        return toUnixSeconds(deadline);
    }

    private Long toUnixSeconds(Object val) {
        if (val == null) {
            return null;
        }
        if (val instanceof Number) {
            long num = ((Number) val).longValue();
            return num > 100000000000L ? num / 1000 : num;
        }
        String text = String.valueOf(val).trim();
        if (text.isEmpty() || "null".equalsIgnoreCase(text)) {
            return null;
        }
        try {
            long num = Long.parseLong(text);
            return num > 100000000000L ? num / 1000 : num;
        } catch (NumberFormatException ignore) {
            return parseDateToUnix(text);
        }
    }

    private String formatTodoTime(long millis) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        sdf.setTimeZone(TimeZone.getTimeZone("GMT+8"));
        return sdf.format(new Date(millis));
    }

    private Long parseDateToUnix(String text) {
        String[] patterns = {"yyyy-MM-dd HH:mm:ss", "yyyy-MM-dd'T'HH:mm:ss", "yyyy-MM-dd"};
        for (String pattern : patterns) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat(pattern);
                sdf.setTimeZone(TimeZone.getTimeZone("GMT+8"));
                Date date = sdf.parse(text);
                if (date != null) {
                    return date.getTime() / 1000;
                }
            } catch (ParseException ignore) {
                // try next pattern
            }
        }
        return null;
    }

    private String firstString(JSONObject item, String... keys) {
        for (String key : keys) {
            Object val = item.get(key);
            if (val == null || val instanceof JSONObject || val instanceof JSONArray) {
                continue;
            }
            String text = String.valueOf(val).trim();
            if (CommonUtil.isNotBlank(text) && !"null".equalsIgnoreCase(text)) {
                return text;
            }
        }
        return "";
    }

    /**
     * @return unionid转换为第三方external_userid
     */
    public JSONObject idConvert(String unionId, String openId, String corpId, String permanentCode) {
        String url = "https://qyapi.weixin.qq.com/cgi-bin/idconvert/unionid_to_external_userid?access_token=" + getCorpToken(corpId, permanentCode);
        JSONObject param = new JSONObject();
        param.put("unionid", unionId);
        param.put("openid", openId);
        param.put("subject_type", 0);//0表示主体名称是企业的，1表示主体名称是服务商的
        String res = RestHttpUtil.sendPostRequestJson(restTemplate, url, param.toJSONString());
        JSONObject resObj = JSON.parseObject(res);
        if ("ok".equals(resObj.getString("errmsg"))) {
            return resObj;
        } else {
//			logger.error("unionid转external_userid：" + resObj.getString("errmsg"));
        }
        return null;
    }

    /**
     * @return external_userid查询pending_id
     */
    public JSONArray exTernalToPendingId(JSONArray externalUserIds, String corpId, String permanentCode) {
        String url = "https://qyapi.weixin.qq.com/cgi-bin/idconvert/batch/external_userid_to_pending_id?access_token=" + getCorpToken(corpId, permanentCode);
        JSONObject param = new JSONObject();
        param.put("external_userid", externalUserIds);
        String res = RestHttpUtil.sendPostRequestJson(restTemplate, url, param.toJSONString());
        JSONObject resObj = JSON.parseObject(res);
        if ("ok".equals(resObj.getString("errmsg"))) {
            if (resObj.containsKey("result")) {
                return resObj.getJSONArray("result");
            }
        } else {
            logger.error("external_userid查询pending_id：" + resObj.getString("errmsg"));
        }
        return null;
    }

//	public static void main(String[] args) {
//		String token = "ZwpaRELqx5HToL_rOqMc-URlwKvd1eDGEGgIXrdSOkN_SfUNbZJCIOqYQxvfGnEM928MdgUuTIgQ_YcECqfPBZsXNXCPwFaUiigo-gslmENhvS2tmD4tTcznzLzNL2q9Lg59sUJYzW5cGcgELORruI4jLe_0Iypuf9DjWkVBbORJHB6V4vNidJRYH-UXxr1iA47N-zHuYgkm6KCN-w9ytg";
////		String url = "https://qyapi.weixin.qq.com/cgi-bin/idconvert/batch/external_userid_to_pending_id?access_token=" + token;
////		JSONObject param = new JSONObject();
////		JSONArray externalUserIds = new JSONArray();
////		externalUserIds.add("wmyNiiEAAAjvZ-j1QYj_YH_-55hNibVQ");
////		param.put("external_userid", externalUserIds);
////		String res = RestHttpUtil.sendPostRequestJson(new RestTemplate(), url, param.toJSONString());
////		System.out.println(res);
//
//		String url = "https://qyapi.weixin.qq.com/cgi-bin/idconvert/unionid_to_external_userid?access_token=" + token;
//		JSONObject param = new JSONObject();
//		param.put("unionid", "oKRhT6sbWoEZMnR969s00TVwcpHY");
//		param.put("openid", "oyWIJ5a6fDgwcyM53Ih6NMfhFzoQ");
//		param.put("subject_type", 0);
//		String res = RestHttpUtil.sendPostRequestJson(new RestTemplate(), url, param.toJSONString());
//		System.out.println(res);
//	}

}
