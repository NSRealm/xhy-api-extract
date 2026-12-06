package com.shy.db.asign;

import com.shy.common.prop.AiQianProperties;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import javax.annotation.Resource;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 爱签签名/验签（SIGNATURE 模式，二期设计 §3.2 / §4.5）。
 * <p>
 * 请求签名：{@code Base64(HmacSHA256(appId + method + nonce + requestPath + sortedParams + timestamp, apiSecret))}；
 * {@code sortedParams} = Query + Body 全参数按 key ASCII 升序的 JSON，**null 不参与**，无参为 {@code {}}。
 * <p>
 * 回调验签：{@code HmacSHA256(appId + timestamp + query + rawBody, apiSecret)}（与请求签名不是同一套拼装，
 * 别复用同一个方法，参数顺序也不一样）。
 * <p>
 * 为什么自己拼 JSON 而不是用 fastjson 序列化：签名要求"按 key ASCII 升序 + null 不参与 + 紧凑格式"，
 * 任意 JSON 库的字段顺序/转义策略都是实现细节，换个版本就可能变，导致签名突然全部对不上。
 */
@Component
public class AiQianSigner {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AiQianSigner.class);
    /**
     * 公共头（与爱签文档一致的固定名称）
     */
    public static final String HEADER_APP_ID = "X-ASSA-App-Id";
    public static final String HEADER_AUTH_MODE = "X-ASSA-Auth-Mode";
    public static final String HEADER_NONCE = "X-ASSA-Nonce";
    public static final String HEADER_TIMESTAMP = "X-ASSA-Timestamp";
    public static final String HEADER_SIGNATURE = "X-ASSA-Signature";
    /**
     * SIGNATURE 模式下该头是固定值，一个请求只能是 SIGNATURE 或 TOKEN，不能混用
     */
    public static final String AUTH_MODE_SIGNATURE = "SIGNATURE";
    private static final String HMAC_SHA_256 = "HmacSHA256";
    @Resource
    private AiQianProperties aiQianProperties;


    /**
     * 一次请求的签名材料：头 + 已签好的签名
     */
    public static class SignHeader {
        private String nonce;
        private String timestamp;
        private String signature;

        public SignHeader() {
        }

        public String getNonce() {
            return this.nonce;
        }

        public String getTimestamp() {
            return this.timestamp;
        }

        public String getSignature() {
            return this.signature;
        }

        public void setNonce(final String nonce) {
            this.nonce = nonce;
        }

        public void setTimestamp(final String timestamp) {
            this.timestamp = timestamp;
        }

        public void setSignature(final String signature) {
            this.signature = signature;
        }

        @Override
        public boolean equals(final Object o) {
            if (o == this) return true;
            if (!(o instanceof AiQianSigner.SignHeader)) return false;
            final AiQianSigner.SignHeader other = (AiQianSigner.SignHeader) o;
            if (!other.canEqual((Object) this)) return false;
            final Object this$nonce = this.getNonce();
            final Object other$nonce = other.getNonce();
            if (this$nonce == null ? other$nonce != null : !this$nonce.equals(other$nonce)) return false;
            final Object this$timestamp = this.getTimestamp();
            final Object other$timestamp = other.getTimestamp();
            if (this$timestamp == null ? other$timestamp != null : !this$timestamp.equals(other$timestamp)) return false;
            final Object this$signature = this.getSignature();
            final Object other$signature = other.getSignature();
            if (this$signature == null ? other$signature != null : !this$signature.equals(other$signature)) return false;
            return true;
        }

        protected boolean canEqual(final Object other) {
            return other instanceof AiQianSigner.SignHeader;
        }

        @Override
        public int hashCode() {
            final int PRIME = 59;
            int result = 1;
            final Object $nonce = this.getNonce();
            result = result * PRIME + ($nonce == null ? 43 : $nonce.hashCode());
            final Object $timestamp = this.getTimestamp();
            result = result * PRIME + ($timestamp == null ? 43 : $timestamp.hashCode());
            final Object $signature = this.getSignature();
            result = result * PRIME + ($signature == null ? 43 : $signature.hashCode());
            return result;
        }

        @Override
        public String toString() {
            return "AiQianSigner.SignHeader(nonce=" + this.getNonce() + ", timestamp=" + this.getTimestamp() + ", signature=" + this.getSignature() + ")";
        }
    }

    /**
     * 生成请求签名头（method 用大写，requestPath 为不带域名的路径）
     */
    public SignHeader sign(String method, String requestPath, Map<String, Object> params) {
        String nonce = UUID.randomUUID().toString().replace("-", "");
        // 毫秒时间戳，爱签侧有 10 分钟时间窗
        String timestamp = String.valueOf(System.currentTimeMillis());
        String content = aiQianProperties.getAppId() + StringUtils.toRootUpperCase(method) + nonce + requestPath + canonicalJson(params) + timestamp;
        SignHeader header = new SignHeader();
        header.setNonce(nonce);
        header.setTimestamp(timestamp);
        header.setSignature(hmacSha256Base64(content, aiQianProperties.getApiSecret()));
        return header;
    }

    /**
     * 回调验签：失败即拒收（不写库）。
     *
     * @param timestamp 回调头里的时间戳（毫秒）
     * @param query     回调 URL 的 query 串（无则空串）
     * @param rawBody   回调**原始字节流**转成的字符串（先反序列化再序列化会验签失败）
     */
    public boolean verifyCallback(String timestamp, String query, String rawBody, String signature) {
        if (StringUtils.isAnyBlank(timestamp, signature)) {
            return false;
        }
        if (!withinTimeWindow(timestamp)) {
            log.warn("爱签回调时间戳超出 10 分钟窗口，拒收：timestamp={}", timestamp);
            return false;
        }
        String content = aiQianProperties.getAppId() + timestamp + StringUtils.defaultString(query) + StringUtils.defaultString(rawBody);
        String expected = hmacSha256Base64(content, aiQianProperties.getApiSecret());
        return StringUtils.equalsIgnoreCase(expected, signature);
    }

    /**
     * 时间戳差超过 10 分钟一律拒收（防重放）
     */
    private boolean withinTimeWindow(String timestamp) {
        try {
            long diff = Math.abs(System.currentTimeMillis() - Long.parseLong(timestamp));
            return diff <= 10 * 60 * 1000L;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * 参数规范化 JSON：key 按 ASCII 升序、null 不参与、紧凑无空格。
     * 嵌套 Map 同样排序；List 保持原顺序（签名双方约定顺序一致即可）。
     */
    public String canonicalJson(Map<String, Object> params) {
        if (params == null || params.isEmpty()) {
            return "{}";
        }
        StringBuilder sb = new StringBuilder(128);
        writeObject(sb, params);
        return sb.toString();
    }

    @SuppressWarnings("unchecked")
    private void writeObject(StringBuilder sb, Map<String, Object> map) {
        // 先过滤 null 再排序：null 不参与签名是爱签的硬口径，留着会算错
        List<String> keys = new ArrayList<>();
        for (String key : map.keySet()) {
            if (key != null && map.get(key) != null) {
                keys.add(key);
            }
        }
        Collections.sort(keys);
        sb.append('{');
        boolean first = true;
        for (String key : keys) {
            if (!first) {
                sb.append(',');
            }
            first = false;
            writeString(sb, key);
            sb.append(':');
            writeValue(sb, map.get(key));
        }
        sb.append('}');
    }

    @SuppressWarnings("unchecked")
    private void writeValue(StringBuilder sb, Object value) {
        if (value instanceof Map) {
            writeObject(sb, (Map<String, Object>) value);
        } else if (value instanceof Collection) {
            sb.append('[');
            boolean first = true;
            for (Object item : (Collection<Object>) value) {
                if (!first) {
                    sb.append(',');
                }
                first = false;
                if (item == null) {
                    sb.append("null");
                } else {
                    writeValue(sb, item);
                }
            }
            sb.append(']');
        } else if (value instanceof Number || value instanceof Boolean) {
            sb.append(value);
        } else {
            writeString(sb, String.valueOf(value));
        }
    }

    private void writeString(StringBuilder sb, String value) {
        sb.append('\"');
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
            case '\"': 
                sb.append("\\\"");
                break;
            case '\\': 
                sb.append("\\\\");
                break;
            case '\n': 
                sb.append("\\n");
                break;
            case '\r': 
                sb.append("\\r");
                break;
            case '\t': 
                sb.append("\\t");
                break;
            default: 
                if (c < 32) {
                    sb.append(String.format("\\u%04x", (int) c));
                } else {
                    sb.append(c);
                }
            }
        }
        sb.append('\"');
    }

    private String hmacSha256Base64(String content, String secret) {
        if (StringUtils.isBlank(secret)) {
            // 未配置密钥时不要静默算出空签名：那会让请求以"签名错误"失败，掩盖真正原因
            throw new AiQianException(null, "爱签 apiSecret 未配置，请检查 Nacos 配置");
        }
        try {
            Mac mac = Mac.getInstance(HMAC_SHA_256);
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), HMAC_SHA_256));
            return Base64.getEncoder().encodeToString(mac.doFinal(content.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            // 密钥/算法异常属部署问题，不把 secret 打进日志
            log.error("爱签签名计算失败", e);
            throw new AiQianException(null, "爱签签名计算失败");
        }
    }
}
