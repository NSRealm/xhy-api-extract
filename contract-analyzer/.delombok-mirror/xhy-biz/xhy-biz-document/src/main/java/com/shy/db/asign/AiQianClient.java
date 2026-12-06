package com.shy.db.asign;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.shy.common.prop.AiQianProperties;
import com.shy.common.util.AssertUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;
import javax.annotation.Resource;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 爱签开放平台 HTTP 封装（**本模块唯一碰 restTemplate 的地方**）。
 * <p>
 * 只做四件事：拼签名头、发请求、解包 {@code {code,msg,data}}、把错误码翻成中文抛异常。
 * 业务语义一律留在 Service 层，这样"哪些接口被用到"一眼能看完。
 * <p>
 * 事务纪律：爱签调用**全在事务外**（二期设计 §4.5）——外部 HTTP 在事务里持锁等待是死锁温床。
 */
@Component
public class AiQianClient {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AiQianClient.class);
    /**
     * 爱签成功码
     */
    private static final String SUCCESS_CODE = "100000";
    @Resource
    private RestTemplate restTemplate;
    @Resource
    private AiQianProperties aiQianProperties;
    @Resource
    private AiQianSigner aiQianSigner;

    /**
     * 配置完整性校验：host/appId/apiSecret 三要素齐全才能调爱签。
     * <p>
     * 这里不再有 {@code enabled} 开关——项目惯例是"配了就用"（COS/微信支付/企业微信均如此）；
     * 要临时停用，清空任一要素即可，报错会指明到底缺什么。
     */
    public void assertConfigured() {
        AssertUtils.error(!aiQianProperties.isConfigured(), "爱签电子签章未配置（缺少 host / app-id / api-secret），请联系平台运营");
    }

    /**
     * POST + 业务参数（body 为 JSON），返回 data 的**原始形态**。
     * <p>
     * 为什么要有"原始形态"这层：爱签同一个 {@code {code,msg,data}} 外壳下，多数接口的 data 是对象，
     * 但 {@code /auth/authorizedInfo}、{@code /company/sealUsers}、{@code /file/keywordPositions} 的 data 是数组。
     * 强制按对象取会在 fastjson 内部 {@code (JSONObject) data} 强转抛 ClassCastException，穿透到全局兜底变 534。
     */
    public Object postData(String path, Map<String, Object> body) {
        assertConfigured();
        Map<String, Object> params = body == null ? new LinkedHashMap<>() : body;
        AiQianSigner.SignHeader header = aiQianSigner.sign(HttpMethod.POST.name(), path, params);
        HttpHeaders headers = buildHeaders(header);
        headers.setContentType(MediaType.APPLICATION_JSON);
        String url = normalizeHost() + path;
        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, new HttpEntity<>(JSON.toJSONString(params), headers), String.class);
        return unwrapData(response.getBody(), path);
    }

    /**
     * POST，要求 data 为对象（爱签多数接口）
     */
    public JSONObject post(String path, Map<String, Object> body) {
        return requireObject(postData(path, body), path);
    }

    /**
     * GET + query 参数（签名参与参数与 query 完全一致），返回 data 的原始形态，见 {@link #postData}
     */
    public Object getData(String path, Map<String, Object> query) {
        assertConfigured();
        Map<String, Object> params = query == null ? new LinkedHashMap<>() : query;
        // GET 的 query 参数在 HTTP 链路上永远是字符串（packaged=0），签名材料里也必须按字符串参与：
        // 我们按数字送 {"packaged":0}、爱签按收到的 query 重算成 {"packaged":"0"} → 101415 验签失败。
        // 实测：数字 → 101415；字符串 → 100000（取盖章件 GET /contract/downloadUrl/{no}?packaged=0）。
        // POST 的 body 有真实类型（数字就是数字），不要在这里一起改，那边按原类型签名是对的。
        Map<String, Object> stringParams = new LinkedHashMap<>();
        for (Map.Entry<String, Object> entry : params.entrySet()) {
            if (entry.getValue() != null) {
                stringParams.put(entry.getKey(), String.valueOf(entry.getValue()));
            }
        }
        AiQianSigner.SignHeader header = aiQianSigner.sign(HttpMethod.GET.name(), path, stringParams);
        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(normalizeHost() + path);
        // query 也从同一份 stringParams 拼，保证「URL 上的参数」与「参与签名的参数」逐字一致
        for (Map.Entry<String, Object> entry : stringParams.entrySet()) {
            builder.queryParam(entry.getKey(), entry.getValue());
        }
        ResponseEntity<String> response = restTemplate.exchange(builder.build().encode().toUri(), HttpMethod.GET, new HttpEntity<>(buildHeaders(header)), String.class);
        return unwrapData(response.getBody(), path);
    }

    /**
     * GET，要求 data 为对象（爱签多数接口）
     */
    public JSONObject get(String path, Map<String, Object> query) {
        return requireObject(getData(path, query), path);
    }

    /**
     * 把 data 归一成数组：本身是数组就原样返回；个别版本会包一层对象壳（list/records/...），
     * 再按候选 key 兜一层；都不是时返回空数组，让业务侧走"查不到"的降级，不抛强转异常。
     */
    public JSONArray asArray(Object data, String... wrapperKeys) {
        if (data instanceof JSONArray) {
            return (JSONArray) data;
        }
        if (data instanceof JSONObject) {
            JSONObject json = (JSONObject) data;
            for (String key : wrapperKeys) {
                JSONArray array = json.getJSONArray(key);
                if (array != null) {
                    return array;
                }
            }
        }
        return new JSONArray();
    }

    /**
     * PUT 直传桶（爱签返回的 uploadUrl 是预签名地址，**不再签名、不带公共头**，带了反而会被拒）。
     */
    public void putFile(String uploadUrl, byte[] bytes) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        restTemplate.put(uploadUrl, new HttpEntity<>(bytes, headers));
    }

    /**
     * 下载二进制（盖章件、定稿件上传爱签时复用）
     */
    public byte[] download(String url) {
        ResponseEntity<byte[]> response = restTemplate.exchange(url, HttpMethod.GET, new HttpEntity<>(new HttpHeaders()), byte[].class);
        byte[] body = response.getBody();
        AssertUtils.error(body == null || body.length == 0, "爱签文件下载失败");
        return body;
    }

    /**
     * 回调验签（供 Controller 使用，避免 Controller 直接依赖 Signer）
     */
    public boolean verifyCallback(String timestamp, String query, String rawBody, String signature) {
        return aiQianSigner.verifyCallback(timestamp, query, rawBody, signature);
    }

    private HttpHeaders buildHeaders(AiQianSigner.SignHeader signHeader) {
        HttpHeaders headers = new HttpHeaders();
        headers.set(AiQianSigner.HEADER_APP_ID, aiQianProperties.getAppId());
        // SIGNATURE 模式固定值：与 OAuthToken 是二选一，不能混填
        headers.set(AiQianSigner.HEADER_AUTH_MODE, AiQianSigner.AUTH_MODE_SIGNATURE);
        headers.set(AiQianSigner.HEADER_NONCE, signHeader.getNonce());
        headers.set(AiQianSigner.HEADER_TIMESTAMP, signHeader.getTimestamp());
        headers.set(AiQianSigner.HEADER_SIGNATURE, signHeader.getSignature());
        return headers;
    }

    /**
     * 解包统一响应：code=100000 返回 data 原始形态（对象或数组，由调用方按接口实际结构取）；
     * 其余抛 AiQianException（带原始 code），由上层决定置失败原因。
     */
    private Object unwrapData(String body, String path) {
        if (StringUtils.isBlank(body)) {
            log.error("爱签返回空响应 path={}", path);
            throw new AiQianException(null, "爱签无响应，请稍后重试");
        }
        JSONObject json;
        try {
            json = JSON.parseObject(body);
        } catch (Exception e) {
            // 不把整个 body 打出来：可能含对方返回的敏感信息
            log.error("爱签响应解析失败 path={} bodyLength={}", path, body.length(), e);
            throw new AiQianException(null, "爱签返回格式异常，请稍后重试");
        }
        String code = json.getString("code");
        if (SUCCESS_CODE.equals(code)) {
            return json.get("data");
        }
        String msg = json.getString("msg");
        log.warn("爱签业务失败 path={} code={} msg={}", path, code, msg);
        // 报错 = 爱签原文 + 原始 code：文案不翻译、不追加我们的操作建议，只去掉我们自己编的那部分。
        // 之前这里按错误码改写成自己编的中文 + 建议（如 105502 被写成"请重新上传印章"），会把人带偏：
        // 真实原因是"企业成员无印章使用权限"，重传印章根本修不好。
        // code 是爱签自己的业务码（可对齐开放平台错误码表与 WARN 日志），必须一起透出，不能丢。
        String message;
        if (StringUtils.isBlank(msg)) {
            // 爱签连文案都没给：只能给最小兜底，此时至少带上 code 便于定位
            message = StringUtils.isBlank(code) ? "爱签调用失败" : "爱签调用失败（" + code + "）";
        } else {
            message = StringUtils.isBlank(code) ? msg : msg + "（" + code + "）";
        }
        throw new AiQianException(code, message);
    }

    /**
     * 断言 data 为对象：该接口本该回对象却回了数组时，翻成可读的业务异常，
     * 不能让 fastjson 的 ClassCastException 穿透到 GlobeExceptionHandler（那一层会变成 534「网络开小差」，
     * 排查时看不出真实原因）。
     */
    private JSONObject requireObject(Object data, String path) {
        if (data == null) {
            return new JSONObject();
        }
        if (data instanceof JSONObject) {
            return (JSONObject) data;
        }
        log.error("爱签响应 data 不是对象 path={} dataType={}", path, data.getClass().getSimpleName());
        throw new AiQianException(null, "爱签返回数据结构异常，请稍后重试或联系系统管理员");
    }

    private String normalizeHost() {
        String host = StringUtils.trimToEmpty(aiQianProperties.getHost());
        return host.endsWith("/") ? host.substring(0, host.length() - 1) : host;
    }

    /**
     * 回调原始字节流按 UTF-8 还原（验签必须用原文，不能用反序列化后的对象重新序列化）
     */
    public String readRawBody(byte[] rawBytes) {
        return rawBytes == null ? "" : new String(rawBytes, StandardCharsets.UTF_8);
    }
}
