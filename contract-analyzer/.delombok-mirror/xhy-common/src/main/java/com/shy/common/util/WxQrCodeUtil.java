package com.shy.common.util;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shy.common.enums.Constants;
import com.shy.common.enums.CosFilePathEnum;
import com.shy.common.enums.FileSuffixEnum;
import com.shy.common.exception.BizException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * @author jwb
 */
@Component
public class WxQrCodeUtil {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(WxQrCodeUtil.class);
    public static final String ACCESS_TOKEN = "access_token";
    /**
     * 超管生成圆形小程序码
     */
    public static final String CODE_TYPE_WXACODE = "wxacode";
    /**
     * 超管生成方形 QR 码，微信扫码打开小程序
     */
    public static final String CODE_TYPE_QRCODE = "qrcode";
    /**
     * 微信 createwxaqrcode 的 path 最长 128 字节
     */
    public static final int WXA_QR_PATH_MAX_BYTES = 128;
    @Autowired
    private RestTemplate restTemplate;
    @Autowired
    private COSClientUtils cosClientUtils;
    @Autowired
    private RedisUtil redisUtil;
    @Value("${qrEnvVersion}")
    private String envVersion;

    public String getAccessToken(String appId, String appKey) {
        if (StringUtils.isBlank(appId)) {
            return "";
        }
        //缓存
        Object cache = redisUtil.get(Constants.MINA_TOKEN + appId);
        if (cache != null) {
            return cache.toString();
        }
        String requestUrl = "https://api.weixin.qq.com/cgi-bin/stable_token";
        HashMap<String, String> body = new HashMap<>(4);
        body.put("appid", appId);
        body.put("grant_type", "client_credential");
        body.put("secret", appKey);
        HttpEntity<Map<String, String>> entity = new HttpEntity<>(body);
        ResponseEntity<JSONObject> responseEntity = restTemplate.postForEntity(requestUrl, entity, JSONObject.class);
        JSONObject result = responseEntity.getBody();
        if (result == null) {
            log.error("获取小程序令牌失败，appId：{},result:{}", appId, responseEntity.getStatusCodeValue());
            return "";
        }
        String token = result.getString(ACCESS_TOKEN);
        if (StringUtils.isBlank(token)) {
            log.error("获取小程序令牌失败，appId：{},result:{}", appId, result);
            return "";
        }
        //缓存
        redisUtil.set(Constants.MINA_TOKEN + appId, token, 7000);
        return token;
    }

    /**
     * 获取小程序 scheme 码，适用于短信、邮件、外部网页、微信内等拉起小程序的业务场景。
     *
     * @return String
     */
    public String genScheme(String appId, String appKey, String path, String query) {
        String requestUrl = "https://api.weixin.qq.com/wxa/generatescheme?access_token=" + getAccessToken(appId, appKey);
        Map<String, Object> params = new HashMap<>(8);
        params.put("is_expire", true);
        params.put("expire_interval", 15);
        params.put("expire_type", 1);
        HashMap<String, Object> maInfo = new HashMap<>();
        params.put("jump_wxa", maInfo);
        maInfo.put("query", query);
        maInfo.put("path", path);
        ResponseEntity<String> entity = restTemplate.postForEntity(requestUrl, JSON.toJSONString(params), String.class);
        log.info("genScheme result-body:{}", entity.getBody());
        JSONObject jsonObject = JSON.parseObject(entity.getBody());
        return jsonObject.getString("openlink");
    }

    /**
     * 获取小程序 URL Link，适用于短信、邮件、网页、微信内等拉起小程序的业务场景
     * @param path           通过 URL Link 进入的小程序页面路径，必须是已经发布的小程序存在的页面，不可携带 query 。path 为空时会跳转小程序主页
     * @param query          通过 URL Link 进入小程序时的query，最大1024个字符，只支持数字，大小写英文以及部分特殊字符：!#$&'()*+,/:;=?@-._~
     *                       expire_type   小程序 URL Link 失效类型，失效时间：0，失效间隔天数：1
     *                       expire_interval 到期失效的 URL Link 的失效间隔天数。生成的到期失效 URL Link 在该间隔时间到达前有效。最长间隔天数为 30 天。expire_type 为 1 必填
     * @return String
     */
    public String genUrl(String appId, String appKey, String path, String query) {
        String accessToken = getAccessToken(appId, appKey);
        String requestUrl = "https://api.weixin.qq.com/wxa/generate_urllink?access_token=" + accessToken;
        Map<String, Object> params = new HashMap<>(8);
        params.put("path", path);
        params.put("query", query);
        params.put("expire_interval", 30);
        params.put("expire_type", 1);
        ResponseEntity<String> entity = restTemplate.postForEntity(requestUrl, JSON.toJSONString(params), String.class);
        return JSONObject.parseObject(entity.getBody()).getString("url_link");
    }

    private byte[] getQrCode(String accessToken, String pageUrl, boolean isHyaLine, String envVersion) {
        //生成小程序码接口,注意此接口+另外一个接口，单个小程序码数量限制10万个。
        String requestUrl = "https://api.weixin.qq.com/wxa/getwxacode?access_token=" + accessToken;
        Map<String, Object> params = new HashMap<>(2);
        params.put("path", pageUrl);
        params.put("width", 1280);
        params.put("is_hyaline", isHyaLine);
        if (CommonUtil.isNotBlank(envVersion)) {
            params.put("env_version", envVersion);
        }
        ResponseEntity<byte[]> entity = restTemplate.postForEntity(requestUrl, JSON.toJSONString(params), byte[].class);
        return entity.getBody();
    }

    /**
     * 获取小程序码，适用于需要的码数量极多的业务场景。通过该接口生成的小程序码，永久有效，数量暂无限制
     * @param sceneStr 最大32个可见字符，只支持数字，大小写英文以及部分特殊字符：!#$&'()*+,/:;=?@-._~，
     *                 其它字符请自行编码为合法字符（因不支持%，中文无法使用 urlencode 处理，请使用其他编码方式）
     *
     * @param pageUrl 页面 page，例如 pages/index/index，根路径前不要填加 /，不能携带参数（参数请放在scene字段里），
     *                如果不填写这个字段，默认跳主页面
     *
     * @param isHyaLine 是否需要透明底色，为 true 时，生成透明底色的小程序
     *
     * @return
     */
    public byte[] getQrCodeUnLimit(String sceneStr, String accessToken, String pageUrl, boolean isHyaLine) {
        String requestUrl = "https://api.weixin.qq.com/wxa/getwxacodeunlimit?access_token=" + accessToken;
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(Constants.APPLICATION_JSON_UTF8);
        ObjectMapper mapper = new ObjectMapper();
        Map<String, Object> params = new HashMap<>(8);
        //必传且不能为空 长度不超过32个字符
        params.put("scene", sceneStr);
        if (StringUtils.isBlank(sceneStr)) {
            params.put("scene", "-");
        }
        params.put("page", pageUrl);
        params.put("width", 1280);
        // 未配置 env_version 时交给微信默认（线上版），不能把 null 传给微信
        if (StringUtils.isNotBlank(envVersion)) {
            params.put("env_version", envVersion);
        }
        params.put("check_path", false);
        params.put("auto_color", false);
        params.put("is_hyaline", isHyaLine);
        String value = "";
        try {
            value = mapper.writeValueAsString(params);
        } catch (Exception e) {
            log.error("getQrCode throw ex:", e);
        }
        HttpEntity<String> requestEntity = new HttpEntity<>(value, headers);
        return restTemplate.postForEntity(requestUrl, requestEntity, byte[].class).getBody();
    }

    /**
     * 该接口用于获取小程序码，适用于需要的码数量较少的业务场景。通过该接口生成的小程序码，永久有效，有数量限制
     * @param isHyaLine 是否透明
     * @param path 扫码进入的小程序页面路径，最大长度 1024 字节
     * @return
     */
    public String getWxaCode(String appId, String appKey, String path, Integer shId, boolean isHyaLine) {
        String accessToken = getAccessToken(appId, appKey);
        if (StringUtils.isBlank(accessToken)) {
            return "";
        }
        //默认背景不透明
        byte[] bytes = getQrCode(accessToken, path, isHyaLine, envVersion);
        return cosClientUtils.uploadFile(bytes, shId, CosFilePathEnum.QR_CODE, FileSuffixEnum.JPG);
    }

    /**
     * 获取不限制的小程序码
     * @param isHyaLine 是否透明
     * @param scene 最大32个可见字符，只支持数字，大小写英文以及部分特殊字符：!#$&'()*+,/:;=?@-._~，其它字符请自行编码为合法字符
     * @return
     */
    public String getWxaCodeUnLimit(String appId, String appKey, String path, Integer shId, String scene, boolean isHyaLine) {
        String accessToken = getAccessToken(appId, appKey);
        if (StringUtils.isBlank(accessToken)) {
            return "";
        }
        byte[] bytes = getQrCodeUnLimit(scene, accessToken, path, isHyaLine);
        return cosClientUtils.uploadFile(bytes, shId, CosFilePathEnum.QR_CODE, FileSuffixEnum.JPG);
    }

    /**
     * 生成不限制数量的小程序码并校验返回图片，避免将微信错误响应保存为长期二维码。
     */
    public String getWxaCodeUnLimitChecked(String appId, String appKey, String path, Integer shId, String scene, boolean isHyaLine) {
        String accessToken = getAccessToken(appId, appKey);
        if (StringUtils.isBlank(accessToken)) {
            throw new BizException("获取小程序令牌失败");
        }
        byte[] bytes = getQrCodeUnLimit(scene, accessToken, path, isHyaLine);
        checkWxImageBytes(bytes);
        return cosClientUtils.uploadFile(bytes, shId, CosFilePathEnum.QR_CODE, FileSuffixEnum.JPG);
    }

    /**
     * 生成圆形小程序码并校验微信是否返回了图片，避免把 JSON 错误当 jpg 上传。
     */
    public String getWxaCodeChecked(String appId, String appKey, String path, Integer shId, boolean isHyaLine) {
        String accessToken = getAccessToken(appId, appKey);
        if (StringUtils.isBlank(accessToken)) {
            throw new BizException("获取小程序令牌失败");
        }
        byte[] bytes = getQrCode(accessToken, path, isHyaLine, envVersion);
        checkWxImageBytes(bytes);
        return cosClientUtils.uploadFile(bytes, shId, CosFilePathEnum.QR_CODE, FileSuffixEnum.JPG);
    }

    /**
     * 生成方形 QR 码（微信 createwxaqrcode），扫码后打开对应小程序。
     * 该接口不支持体验版环境，一般只能扫已发布正式版。
     */
    public String getWxaQrCode(String appId, String appKey, String path, Integer shId) {
        String accessToken = getAccessToken(appId, appKey);
        if (StringUtils.isBlank(accessToken)) {
            throw new BizException("获取小程序令牌失败");
        }
        byte[] bytes = createWxaQrCode(accessToken, path);
        checkWxImageBytes(bytes);
        return cosClientUtils.uploadFile(bytes, shId, CosFilePathEnum.QR_CODE, FileSuffixEnum.JPG);
    }

    /**
     * 调用微信方形小程序二维码接口。
     */
    private byte[] createWxaQrCode(String accessToken, String path) {
        String requestUrl = "https://api.weixin.qq.com/cgi-bin/wxaapp/createwxaqrcode?access_token=" + accessToken;
        Map<String, Object> params = new HashMap<>(2);
        params.put("path", path);
        params.put("width", 1280);
        ResponseEntity<byte[]> entity = restTemplate.postForEntity(requestUrl, JSON.toJSONString(params), byte[].class);
        return entity.getBody();
    }

    /**
     * 微信失败时返回 JSON 而不是图片，需拦截后再提示，不能当二维码上传。
     */
    private void checkWxImageBytes(byte[] bytes) {
        if (bytes == null || bytes.length == 0) {
            throw new BizException("微信未返回二维码");
        }
        if (bytes[0] != '{') {
            return;
        }
        JSONObject obj = JSON.parseObject(new String(bytes, StandardCharsets.UTF_8));
        String errmsg = obj == null ? null : obj.getString("errmsg");
        log.error("微信生成二维码失败:{}", obj);
        throw new BizException(StringUtils.defaultIfBlank(errmsg, "生成二维码失败"));
    }
}
