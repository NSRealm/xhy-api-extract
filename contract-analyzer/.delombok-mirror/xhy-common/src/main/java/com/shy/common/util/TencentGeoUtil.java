package com.shy.common.util;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/11/16
 */
public class TencentGeoUtil {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(TencentGeoUtil.class);
    private static final Logger LOGGER = LoggerFactory.getLogger(TencentGeoUtil.class);
    private static final String KEY = "P5HBZ-WHSWX-3VO4D-7J6ME-VMPNZ-VLFDN";
    private static final String API_URL = "https://apis.map.qq.com/ws/geocoder/v1/?address=%s&key=" + KEY;

    public static void main(String[] args) {
        System.out.println(StringUtils.join(getGeoCodeByAddress("湖北省武汉市江夏区金融港A11栋")));
    }

    public static String[] getGeoCodeByAddress(String address) {
        try {
            return GaoDeLocationUtil.getGeoInfoByKeyword(address);
        } catch (Exception e) {
            log.error("geo地址：{}解析失败:{}", address, e.getMessage());
            return new String[3];
        }
//        RestTemplate restTemplate = new RestTemplate();
//        String[] ans = new String[3];
//        try {
//            String encodeAddr = URLEncoder.encode(address, StandardCharsets.UTF_8.name());
//            ResponseEntity<String> responseEntity = restTemplate.getForEntity(String.format(API_URL, encodeAddr), String.class);
//            String body = responseEntity.getBody();
//            if (StringUtils.isNotBlank(body)) {
//                JSONObject jsonObject = JSON.parseObject(body);
//                if (jsonObject.getInteger("status") == 0) {
//                    JSONObject result = jsonObject.getJSONObject("result");
//                    JSONObject location = result.getJSONObject("location");
//                    JSONObject regionCode = result.getJSONObject("ad_info");
//                    ans[0] = location.getString("lng");
//                    ans[1] = location.getString("lat");
//                    String adCode = regionCode.getString("adcode");
//                    if (StringUtils.isNotBlank(adCode) && adCode.length() > 6) {
//                        adCode = adCode.substring(0, 6);
//                    }
//                    ans[2] = adCode;
//                } else {
//                    String errMessage = jsonObject.getString("message");
//                    if (CommonUtil.isNotBlank(errMessage) && !errMessage.contains("查询无结果")) {
//                        LOGGER.error("腾讯地图地址:{},解析失败：{}", address, jsonObject.getString("message"));
//                    }
//                }
//            }
//        } catch (Exception e) {
//            log.error(e.getMessage(), e);
//        }
//        return ans;
    }
}
