package com.shy.superAdmin.xinchacha;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.shy.common.exception.BizException;
import com.shy.common.util.AssertUtils;
import com.shy.superAdmin.xinchacha.dto.XinChaChaApiResponse;
import com.shy.superAdmin.xinchacha.dto.XinChaChaCertificate;
import com.shy.superAdmin.xinchacha.dto.XinChaChaPageData;
import com.shy.superAdmin.xinchacha.dto.XinChaChaProduct;
import com.shy.superAdmin.xinchacha.dto.XinChaChaSubmitOrderReq;
import com.shy.superAdmin.xinchacha.dto.XinChaChaValidationValue;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;
import javax.annotation.Resource;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;

/**
 * 信查查开放平台客户端。业务参数参与签名，鉴权参数走请求头。
 */
@Service
public class XinChaChaOpenApiClient {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(XinChaChaOpenApiClient.class);
    private static final String HMAC_ALG = "HmacSHA256";
    private static final String HEADER_ACCESS_KEY_ID = "X-OpenApi-AccessKeyId";
    private static final String HEADER_TIMESTAMP = "X-OpenApi-Timestamp";
    private static final String HEADER_NONCE = "X-OpenApi-Nonce";
    private static final String HEADER_SIGNATURE = "X-OpenApi-Signature";
    private static final Set<String> SIGN_EXCLUDE_KEYS = new HashSet<>(Arrays.asList("accessKeyId", "timestamp", "nonce", "signature"));
    private static final String GET_PRODUCT_PATH = "/api/product/getProduct";
    private static final String SUBMIT_ORDER_PATH = "/api/order/submitOrder";
    private static final String GET_CERTIFICATE_PATH = "/api/certificate/getCertificate";
    private static final String GET_VALIDATION_VALUE_PATH = "/api/certificate/getValidationValue";
    private static final Set<String> ENCRYPT_METHODS = new HashSet<>(Arrays.asList("RSA", "ECC"));
    private static final Set<String> VERIFICATION_METHODS = new HashSet<>(Arrays.asList("TXT", "CNAME", "FILE"));
    @Resource
    private RestTemplate restTemplate;
    @Resource
    private XinChaChaProperties properties;

    public XinChaChaPageData<XinChaChaProduct> getProduct(Integer page, Integer size) {
        AssertUtils.error(page == null || page < 1, "page 不能小于 1");
        AssertUtils.error(size == null || size < 1, "size 不能小于 1");
        AssertUtils.error(size > 50, "size 不能大于 50");
        Map<String, String> query = new LinkedHashMap<>();
        query.put("page", String.valueOf(page));
        query.put("size", String.valueOf(size));
        XinChaChaApiResponse<XinChaChaPageData<XinChaChaProduct>> response = request(HttpMethod.GET, GET_PRODUCT_PATH, query, new TypeReference<XinChaChaApiResponse<XinChaChaPageData<XinChaChaProduct>>>() {
        });
        return response.getData();
    }

    public XinChaChaCertificate getCertificate(Integer certificateId, String orderId) {
        return getCertificate(certificateId, orderId, null);
    }

    public XinChaChaCertificate getCertificate(Integer certificateId, String orderId, String sanList) {
        Map<String, String> query = new LinkedHashMap<>();
        if (certificateId != null) {
            query.put("certificateId", String.valueOf(certificateId));
        }
        if (StringUtils.isNotBlank(orderId)) {
            query.put("orderId", orderId.trim());
        }
        if (StringUtils.isNotBlank(sanList)) {
            query.put("san_list", sanList.trim());
        }
        AssertUtils.error(query.isEmpty(), "certificateId、orderId、san_list 至少传一个");
        XinChaChaApiResponse<XinChaChaCertificate> response = request(HttpMethod.GET, GET_CERTIFICATE_PATH, query, new TypeReference<XinChaChaApiResponse<XinChaChaCertificate>>() {
        });
        return response.getData();
    }

    public XinChaChaValidationValue getValidationValue(String id) {
        AssertUtils.notBlank(id, "id");
        Map<String, String> query = new LinkedHashMap<>();
        query.put("id", id.trim());
        XinChaChaApiResponse<XinChaChaValidationValue> response = request(HttpMethod.POST, GET_VALIDATION_VALUE_PATH, query, new TypeReference<XinChaChaApiResponse<XinChaChaValidationValue>>() {
        });
        return response.getData();
    }

    /**
     * 提交证书订单，成功时 data 为订单 ID（同时作为证书 ID）。
     * JSON body 不参与签名，签名仅为 METHOD + PATH + TIMESTAMP + NONCE。
     */
    public String submitOrder(XinChaChaSubmitOrderReq req) {
        AssertUtils.error(req == null, "请求体不能为空");
        AssertUtils.notBlank(req.getProductId(), "productId");
        if (StringUtils.isBlank(req.getLevel2())) {
            req.setLevel2("xcc");
        }
        AssertUtils.notBlank(req.getEncryptMethod(), "encryptMethod");
        AssertUtils.notBlank(req.getVerificationMethod(), "verificationMethod");
        AssertUtils.notBlank(req.getAutoSslAccount(), "autoSslAccount");
        AssertUtils.notBlank(req.getCompanyName(), "companyName");
        AssertUtils.notBlank(req.getApplyFirstName(), "applyFirstName");
        AssertUtils.notBlank(req.getApplyLastName(), "applyLastName");
        AssertUtils.notBlank(req.getCountry(), "country");
        AssertUtils.notBlank(req.getProvince(), "province");
        AssertUtils.notBlank(req.getCity(), "city");
        AssertUtils.notBlank(req.getCompanyTel(), "companyTel");
        List<String> domains = req.getDomains();
        AssertUtils.error(domains == null || domains.isEmpty(), "domains 不能为空");
        for (String domain : domains) {
            AssertUtils.notBlank(domain, "domains 中的域名");
        }
        String encryptMethod = req.getEncryptMethod().trim().toUpperCase(Locale.ROOT);
        AssertUtils.error(!ENCRYPT_METHODS.contains(encryptMethod), "encryptMethod 仅支持 RSA 或 ECC");
        req.setEncryptMethod(encryptMethod);
        String verificationMethod = req.getVerificationMethod().trim().toUpperCase(Locale.ROOT);
        AssertUtils.error(!VERIFICATION_METHODS.contains(verificationMethod), "verificationMethod 仅支持 TXT、CNAME 或 FILE");
        req.setVerificationMethod(verificationMethod);
        XinChaChaApiResponse<String> response = request(HttpMethod.POST, SUBMIT_ORDER_PATH, null, req, new TypeReference<XinChaChaApiResponse<String>>() {
        });
        return response.getData();
    }

    public <T> XinChaChaApiResponse<T> request(HttpMethod method, String path, Map<String, String> queryParams, TypeReference<XinChaChaApiResponse<T>> typeReference) {
        return request(method, path, queryParams, null, typeReference);
    }

    public <T> XinChaChaApiResponse<T> request(HttpMethod method, String path, Map<String, String> queryParams, Object jsonBody, TypeReference<XinChaChaApiResponse<T>> typeReference) {
        AssertUtils.notBlank(properties.getAccessKeyId(), "信查查 AccessKey ID");
        AssertUtils.notBlank(properties.getAccessKeySecret(), "信查查 AccessKey Secret");
        AssertUtils.notBlank(properties.getBaseUrl(), "信查查 baseUrl");
        String timestamp = String.valueOf(System.currentTimeMillis() / 1000);
        String nonce = UUID.randomUUID().toString().replace("-", "");
        String signature = sign(method.name(), path, timestamp, nonce, queryParams);
        HttpHeaders headers = new HttpHeaders();
        headers.set(HEADER_ACCESS_KEY_ID, properties.getAccessKeyId());
        headers.set(HEADER_TIMESTAMP, timestamp);
        headers.set(HEADER_NONCE, nonce);
        headers.set(HEADER_SIGNATURE, signature);
        HttpEntity<?> httpEntity;
        String requestBody = null;
        if (jsonBody != null) {
            headers.setContentType(MediaType.APPLICATION_JSON);
            requestBody = jsonBody instanceof String ? (String) jsonBody : JSON.toJSONString(jsonBody);
            httpEntity = new HttpEntity<>(requestBody, headers);
        } else {
            httpEntity = new HttpEntity<>(headers);
        }
        URI uri = buildUri(path, queryParams);
        log.info("信查查请求 method={} uri={} body={}", method, uri, requestBody);
        try {
            ResponseEntity<String> entity = restTemplate.exchange(uri, method, httpEntity, String.class);
            String body = entity.getBody();
            log.info("信查查响应 path={} body={}", path, body);
            if (StringUtils.isBlank(body)) {
                throw new BizException("信查查接口返回为空");
            }
            XinChaChaApiResponse<T> response = JSON.parseObject(body, typeReference);
            if (response == null) {
                throw new BizException("信查查接口响应解析失败");
            }
            if (response.getCode() == null || response.getCode() != 200) {
                log.warn("信查查接口失败 path={} requestId={} code={} message={}", path, response.getRequestId(), response.getCode(), response.getMessage());
                throw new BizException(StringUtils.defaultIfBlank(response.getMessage(), "信查查接口调用失败"));
            }
            return response;
        } catch (BizException e) {
            throw e;
        } catch (HttpStatusCodeException e) {
            log.error("信查查接口 HTTP 失败 path={} status={} body={}", path, e.getStatusCode(), e.getResponseBodyAsString());
            throw new BizException("信查查接口调用失败");
        } catch (Exception e) {
            log.error("信查查接口调用失败 path={}", path, e);
            throw new BizException("信查查接口调用失败");
        }
    }

    /**
     * StringToSign = METHOD + PATH + TIMESTAMP + NONCE [+ 排序后的业务 query]
     */
    private String sign(String method, String path, String timestamp, String nonce, Map<String, String> bizParams) {
        StringBuilder stringToSign = new StringBuilder();
        stringToSign.append(method).append('\n');
        stringToSign.append(path).append('\n');
        stringToSign.append(timestamp).append('\n');
        stringToSign.append(nonce);
        String sortedQuery = buildSortedQueryString(bizParams);
        if (StringUtils.isNotBlank(sortedQuery)) {
            stringToSign.append('\n').append(sortedQuery);
        }
        try {
            Mac mac = Mac.getInstance(HMAC_ALG);
            mac.init(new SecretKeySpec(properties.getAccessKeySecret().getBytes(StandardCharsets.UTF_8), HMAC_ALG));
            byte[] digest = mac.doFinal(stringToSign.toString().getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(digest);
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new BizException("信查查签名生成失败");
        }
    }

    private String buildSortedQueryString(Map<String, String> bizParams) {
        if (bizParams == null || bizParams.isEmpty()) {
            return "";
        }
        TreeMap<String, String> sorted = new TreeMap<>();
        for (Map.Entry<String, String> entry : bizParams.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();
            if (StringUtils.isBlank(key) || StringUtils.isBlank(value) || SIGN_EXCLUDE_KEYS.contains(key)) {
                continue;
            }
            sorted.put(key, value);
        }
        if (sorted.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> entry : sorted.entrySet()) {
            if (sb.length() > 0) {
                sb.append('&');
            }
            sb.append(entry.getKey()).append('=').append(entry.getValue());
        }
        return sb.toString();
    }

    private URI buildUri(String path, Map<String, String> queryParams) {
        String baseUrl = StringUtils.removeEnd(properties.getBaseUrl().trim(), "/");
        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(baseUrl + path);
        if (queryParams != null) {
            for (Map.Entry<String, String> entry : queryParams.entrySet()) {
                if (StringUtils.isNotBlank(entry.getKey()) && entry.getValue() != null) {
                    builder.queryParam(entry.getKey(), entry.getValue());
                }
            }
        }
        return builder.build(true).toUri();
    }
}
