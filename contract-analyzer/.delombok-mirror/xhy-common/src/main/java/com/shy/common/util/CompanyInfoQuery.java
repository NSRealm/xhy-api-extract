package com.shy.common.util;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import com.alibaba.fastjson.JSONObject;
import com.shy.common.entity.CompanyBusinessInfo;
import org.apache.commons.codec.digest.DigestUtils;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/10/25
 */
public class CompanyInfoQuery {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(CompanyInfoQuery.class);
    private static final String SEARCH_URL = "https://api.shuxuntech.com/v1/enterprise_like/query";
    //公司账号
//    private static final String SECRET_ID = "7iEMTlonFfZFGCYa";
//    private static final String SECRET_KEY = "REDACTED";
    //个人账号
    private static final String APP_KEY = "XX2ZBAJOFFERJ000QN5BV61EZMJTTMYW";
    private static final String APP_SECRET = "REDACTED";

    public static List<CompanyBusinessInfo> searchByCompanyName(String companyName) {
        long timestamp = System.currentTimeMillis();
        String sign = DigestUtils.sha256Hex(APP_KEY + timestamp + APP_SECRET);
        Map<String, Object> params = new HashMap<>();
        params.put("keyword", companyName);
        String result;
        try (HttpResponse response = 
        // 企业信息查询接口补超时（原来没有，对方不响应会挂住调用线程）
        HttpRequest.get(SEARCH_URL).header("appKey", APP_KEY).header("timestamp", String.valueOf(timestamp)).header("sign", sign).form(params).timeout(HttpTimeout.SHORT_API_MS).execute()) {
            result = response.body();
        } catch (Exception e) {
            log.error("查询公司信息接口异常", e);
            return null;
        }
        if (result == null) {
            return null;
        }
        JSONObject resultJson = JSONObject.parseObject(result);
        if (resultJson.getInteger("code") == 0) {
            return JsonUtils.jsonToList(resultJson.getJSONObject("data").getJSONArray("items").toJSONString(), CompanyBusinessInfo.class);
        }
        log.info("查询公司{},信息失败: {}", companyName, resultJson.getString("msg"));
        return null;
    }

    public static void main(String[] args) {
        System.out.println(searchByCompanyName("小米"));
    }
}
