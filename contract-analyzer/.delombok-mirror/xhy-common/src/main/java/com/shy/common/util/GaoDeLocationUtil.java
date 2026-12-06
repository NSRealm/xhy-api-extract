package com.shy.common.util;

import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.http.HttpRequest;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import java.util.Arrays;

/**
 * 高德定位工具类
 */
@Component
public final class GaoDeLocationUtil {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(GaoDeLocationUtil.class);
    private static final String baseUrl = "https://restapi.amap.com/v5/geocode/geo";
    private static final String searchUrl = "https://restapi.amap.com/v5/place/text?parameters";
    private static final String reBaseUrl = "https://restapi.amap.com/v3/geocode/regeo";
    private static final String key = "080b775fc13d65dd87e6f4cceaba680a";

    public static void main(String[] args) {
        System.out.println(getAddressInfoByLocation("116.49454785460273,39.849678411791565"));
        System.out.println(Arrays.toString(getGeoInfoByKeyword("东莞市东坑镇永生街28号上东原筑花园3号楼220室")));
    }

    /**
     * 通过地址关键字获取地址经纬度信息
     *
     * @param address address
     * @return GeoInfo
     */
    public static String[] getGeoInfoByKeyword(String address) {
        String url = searchUrl + "?output=JSON" + "&key=" + key + "&keywords=" + address;
        String[] ans = new String[3];
        // 高德接口补超时（原 HttpUtil.get 无超时入口）
        String respStr = HttpRequest.get(url).timeout(HttpTimeout.SHORT_API_MS).execute().body();
        if (StringUtils.isNotBlank(respStr)) {
            try {
                JSONObject jsonObject = JSON.parseObject(respStr);
                if ("0".equals(jsonObject.getString("status"))) {
                    //如果调用不成功，有可能是当天的额度用完了，尝试切换到地址搜索
                    return getGeoInfoByAddr(address);
                } else if ("1".equals(jsonObject.getString("status")) && jsonObject.containsKey("pois")) {
                    JSONArray jsonArray = jsonObject.getJSONArray("pois");
                    if (!jsonArray.isEmpty()) {
                        JSONObject geocodes = jsonArray.getJSONObject(0);
                        if (geocodes.containsKey("location")) {
                            String location = geocodes.getString("location");
                            String[] lonLat = location.split(",");
                            ans[0] = lonLat[0];
                            ans[1] = lonLat[1];
                            ans[2] = geocodes.getString("adcode");
                        }
                    }
                } else {
                    log.info("高德地图地址解析异常： 地址:{},响应:{}", address, respStr);
                }
            } catch (Exception ex) {
                log.error("respStr:" + respStr + "," + ex.getMessage(), ex);
            }
        }
        return ans;
    }

    /**
     * 通过地址获取地址经纬度信息
     *
     * @param address address
     * @return GeoInfo
     */
    public static String[] getGeoInfoByAddr(String address) {
        String url = baseUrl + "?output=JSON" + "&key=" + key + "&address=" + address;
        String[] ans = new String[3];
        String respStr = HttpRequest.get(url).timeout(HttpTimeout.SHORT_API_MS).execute().body();
        if (StringUtils.isNotBlank(respStr)) {
            try {
                JSONObject jsonObject = JSON.parseObject(respStr);
                if ("0".equals(jsonObject.getString("status")) && "DAILY_QUERY_OVER_LIMIT".equals(jsonObject.getString("info"))) {
                    log.error("高德地图地址:{},解析失败：{}", address, jsonObject.getString("message"));
                } else if ("1".equals(jsonObject.getString("status")) && jsonObject.containsKey("geocodes")) {
                    JSONArray jsonArray = jsonObject.getJSONArray("geocodes");
                    if (!jsonArray.isEmpty()) {
                        JSONObject geocodes = jsonArray.getJSONObject(0);
                        if (geocodes.containsKey("location")) {
                            String location = geocodes.getString("location");
                            String[] lonLat = location.split(",");
                            ans[0] = lonLat[0];
                            ans[1] = lonLat[1];
                            ans[2] = geocodes.getString("adcode");
                        }
                    }
                } else {
                    log.info("高德地图地址解析异常： 地址:{},响应:{}", address, respStr);
                }
            } catch (Exception ex) {
                log.error("respStr:" + respStr + "," + ex.getMessage(), ex);
            }
        }
        return ans;
    }

    /**
     * @param location 传入内容规则：经度在前，纬度在后，经纬度间以“,”分割，经纬度小数点后不要超过 6 位。
     * @return
     */
    public static String getAddressInfoByLocation(String location) {
        String url = reBaseUrl + "?output=JSON" + "&key=" + key + "&location=" + location;
        String res = HttpRequest.get(url).timeout(HttpTimeout.SHORT_API_MS).execute().body();
        if (res == null) {
            throw new ValidateException("获取地址失败！");
        }
        JSONObject body = JSONObject.parseObject(res);
        if (body.getInteger("status") == 0) {
            throw new ValidateException("获取地址失败！{}", body.getString("info"));
        }
        return body.getJSONObject("regeocode").getString("formatted_address");
    }
}
