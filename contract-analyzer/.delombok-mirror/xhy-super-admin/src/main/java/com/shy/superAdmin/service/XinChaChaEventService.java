package com.shy.superAdmin.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.shy.common.bo.WebDomainSiteBo;
import com.shy.common.client.InfoClient;
import com.shy.common.util.RedisUtil;
import com.shy.db.entity.TkChamber;
import com.shy.db.entity.XhyChamberOrder;
import com.shy.db.service.ChamberService;
import com.shy.db.service.OrderService;
import com.shy.db.service.QyWxBotMessageService;
import com.shy.superAdmin.xinchacha.SslConfigStatusEnum;
import com.shy.superAdmin.xinchacha.XinChaChaEventType;
import com.shy.superAdmin.xinchacha.XinChaChaOpenApiClient;
import com.shy.superAdmin.xinchacha.XinChaChaProperties;
import com.shy.superAdmin.xinchacha.dto.XinChaChaCertificate;
import com.shy.superAdmin.xinchacha.dto.XinChaChaValidationValue;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * 信查查事件订阅回调处理。
 */
@Service
public class XinChaChaEventService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(XinChaChaEventService.class);
    private static final String HMAC_ALG = "HmacSHA256";
    private static final String EVENT_IDEMPOTENT_KEY = "xinchacha:event:";
    private static final long EVENT_IDEMPOTENT_SECONDS = 7 * 24 * 3600L;
    @Resource
    private XinChaChaProperties properties;
    @Resource
    private XinChaChaOpenApiClient xinChaChaOpenApiClient;
    @Resource
    private SuperSslConfigService superSslConfigService;
    @Resource
    private OrderService orderService;
    @Resource
    private ChamberService chamberService;
    @Resource
    private InfoClient infoClient;
    @Resource
    private QyWxBotMessageService qyWxBotMessageService;
    @Resource
    private RedisUtil redisUtil;

    public boolean handleCallback(String eventId, String eventType, String timestamp, String nonce, String signature, String body) {
        // 兼容 body 为完整事件包：{eventId,eventType,eventName,data:{...}}
        JSONObject envelope = parseRoot(body);
        if (StringUtils.isBlank(eventId)) {
            eventId = pickString(envelope, "eventId", "event_id");
        }
        if (StringUtils.isBlank(eventType)) {
            eventType = pickString(envelope, "eventType", "event_type");
        }
        if (StringUtils.isAnyBlank(eventId, eventType, timestamp, nonce, signature)) {
            log.warn("信查查事件回调缺少验签头");
            return false;
        }
        if (!verifySignature(timestamp, nonce, eventId, body, signature)) {
            log.warn("信查查事件回调验签失败 eventId={} eventType={}", eventId, eventType);
            return false;
        }
        String idempotentKey = EVENT_IDEMPOTENT_KEY + eventId;
        if (redisUtil.get(idempotentKey) != null) {
            log.info("信查查事件已处理过，直接确认 eventId={}", eventId);
            return true;
        }
        redisUtil.set(idempotentKey, "1", EVENT_IDEMPOTENT_SECONDS);
        XinChaChaEventType type = XinChaChaEventType.fromCode(eventType);
        if (type == null) {
            log.warn("未知信查查事件类型 eventType={} eventId={}", eventType, eventId);
            return true;
        }
        // 平台 5 秒超时：验签通过后异步处理业务，尽快返回 true
        String finalEventId = eventId;
        CompletableFuture.runAsync(() -> processEvent(type, body, finalEventId));
        return true;
    }

    private void processEvent(XinChaChaEventType type, String body, String eventId) {
        try {
            JSONObject data = parseEventBody(body);
            log.info("信查查事件解析 eventType={} eventName={} eventId={} data={}", type.getCode(), type.getName(), eventId, data);
            switch (type) {
            case ORDER_REJECTED: 
                handleOrderRejected(data, type);
                break;
            case DOMAIN_NAME_RESOLUTION: 
                handleDomainResolution(data, type);
                break;
            case CERT_ISSUED: 
                handleCertIssued(data, type);
                break;
            case CERT_CANCEL: 
                handleCertCancel(data, type);
                break;
            default: 
                break;
            }
        } catch (Exception e) {
            log.error("信查查事件业务处理失败 eventType={} eventId={}", type.getCode(), eventId, e);
            redisUtil.del(EVENT_IDEMPOTENT_KEY + eventId);
            // 已返回 true，重试不会再来；通知运维关注
            safeSendText("信查查事件处理失败: " + type.getName() + " eventId=" + eventId + " err=" + e.getMessage());
        }
    }

    private void handleOrderRejected(JSONObject data, XinChaChaEventType type) {
        String sslId = pickString(data, "sslId", "ssl_id", "orderId", "order_id", "id");
        String reason = pickString(data, "reason", "rejectReason", "reject_reason", "message");
        XhyChamberOrder order = updateStatusBySslId(sslId, type);
        String chamberName = resolveChamberName(order);
        safeSendText("【SSL订单驳回】协会=" + chamberName + " 信查查订单=" + StringUtils.defaultString(sslId) + " 原因=" + StringUtils.defaultString(reason));
    }

    private void handleDomainResolution(JSONObject data, XinChaChaEventType type) {
        String sslId = pickString(data, "sslId", "ssl_id", "orderId", "order_id", "id");
        String host = pickString(data, "host", "hostRecord", "host_record", "recordHost");
        String code = pickString(data, "code", "value", "recordValue", "record_value", "record");
        if (StringUtils.isNotBlank(sslId) && StringUtils.isAnyBlank(host, code)) {
            fillValidationFromApi(sslId, data);
            host = pickString(data, "host", "hostRecord", "host_record", "recordHost");
            code = pickString(data, "code", "value", "recordValue", "record_value", "record");
        }
        XhyChamberOrder order = updateStatusBySslId(sslId, type);
        WebDomainSiteBo site = order == null ? null : resolveMainSite(order.getShId());
        String chamberName = resolveChamberName(order);
        String domain = site == null ? "-" : StringUtils.defaultString(site.getDomain(), "-");
        String filePath = resolveValidationFilePath(host);
        StringBuilder sb = new StringBuilder();
        sb.append("【SSL文件验证】请放置验证文件\n");
        sb.append("协会: ").append(chamberName).append("\n");
        sb.append("域名: ").append(domain).append("\n");
        sb.append("信查查订单: ").append(StringUtils.defaultString(sslId)).append("\n");
        sb.append("文件路径: ").append(filePath).append("\n");
        sb.append("文件内容: ").append(StringUtils.defaultString(code));
        if (!"-".equals(domain) && StringUtils.isNotBlank(domain)) {
            sb.append("\n校验地址: http://").append(domain).append(filePath);
        }
        safeSendText(sb.toString());
    }

    /**
     * Certum 文件校验固定放在 /.well-known/pki-validation/certum.txt。
     * 回调 host 已是路径时直接用，否则把 _certum 转成文件名。
     */
    private String resolveValidationFilePath(String host) {
        if (StringUtils.isBlank(host)) {
            return "/.well-known/pki-validation/certum.txt";
        }
        String value = host.trim();
        if (value.startsWith("http://") || value.startsWith("https://")) {
            int scheme = value.indexOf("://");
            int slash = value.indexOf('/', scheme + 3);
            if (slash >= 0) {
                return value.substring(slash);
            }
            return "/.well-known/pki-validation/certum.txt";
        }
        if (value.contains("/") || value.endsWith(".txt")) {
            return value.startsWith("/") ? value : "/" + value;
        }
        String name = value.startsWith("_") ? value.substring(1) : value;
        int dot = name.indexOf('.');
        if (dot > 0) {
            name = name.substring(0, dot);
        }
        if (StringUtils.isBlank(name)) {
            name = "certum";
        }
        return "/.well-known/pki-validation/" + name + ".txt";
    }

    private void handleCertIssued(JSONObject data, XinChaChaEventType type) {
        String certId = pickString(data, "cert_id", "certId", "sslId", "ssl_id", "id");
        String xinOrderNo = pickString(data, "order_id", "orderId", "orderNo");
        String sslId = StringUtils.isNotBlank(certId) ? certId : xinOrderNo;
        XhyChamberOrder order = orderService.getBySslXinOrderId(sslId);
        if (order == null && StringUtils.isNotBlank(xinOrderNo)) {
            order = orderService.getBySslXinOrderId(xinOrderNo);
        }
        if (order == null) {
            throw new IllegalStateException("未找到本地订单 sslXinOrderId=" + sslId);
        }
        saveCertId(order, certId);
        if (SslConfigStatusEnum.CONFIGURED.match(order.getSslConfigStatus())) {
            log.info("证书已部署，跳过处理 orderId={} sslId={}", order.getId(), sslId);
            return;
        }
        // 先落状态为「证书签发」，deployCertificate 成功后会改为「已部署」
        updateOrderSslStatus(order.getId(), type);
        String cert = pickString(data, "cert", "certificate", "cert_pem");
        String certKey = pickString(data, "cert_key", "certKey", "privateKey", "private_key");
        if (StringUtils.isAnyBlank(cert, certKey)) {
            XinChaChaCertificate certificate = fetchCertificate(sslId, xinOrderNo);
            if (StringUtils.isBlank(cert) && certificate != null) {
                cert = certificate.getCert();
            }
            if (StringUtils.isBlank(certKey) && certificate != null) {
                certKey = certificate.getCertKey();
            }
        }
        if (StringUtils.isBlank(cert) || StringUtils.isBlank(certKey)) {
            throw new IllegalStateException("证书内容或私钥为空 sslId=" + sslId);
        }
        superSslConfigService.deployCertificate(order, cert, certKey);
        WebDomainSiteBo site = resolveMainSite(order.getShId());
        String domain = site == null ? "-" : StringUtils.defaultString(site.getDomain(), "-");
        String chamberName = resolveChamberName(order);
        safeSendText("【SSL证书签发】已部署成功 协会=" + chamberName + " 域名=" + domain + " 信查查订单=" + sslId);
    }

    /**
     * 自动更新不查本地订单。域名来自信查查证书的 san_list，按域名更新 COS。
     */
    public boolean handleAutoUpdate(String body) {
        JSONObject root = parseRoot(body);
        JSONObject data = parseEventBody(body);
        String certId = firstNonBlank(pickString(data, "cert_id", "certId"), pickString(root, "cert_id", "certId"));
        String pem = firstNonBlank(pickString(data, "pem", "cert"), pickString(root, "pem", "cert"));
        String key = firstNonBlank(pickString(data, "key", "cert_key", "certKey"), pickString(root, "key", "cert_key", "certKey"));
        Object sanRaw = firstNonNull(data.get("san_list"), data.get("sanList"), root.get("san_list"), root.get("sanList"));
        List<String> domains = parseSanList(sanRaw);
        if (StringUtils.isAnyBlank(pem, key) || domains.isEmpty()) {
            String sanQuery = domains.isEmpty() ? null : String.join(",", domains);
            XinChaChaCertificate certificate = fetchCertificateForUpdate(certId, sanQuery);
            if (certificate != null) {
                if (StringUtils.isBlank(pem)) {
                    pem = certificate.getCert();
                }
                if (StringUtils.isBlank(key)) {
                    key = certificate.getCertKey();
                }
                if (domains.isEmpty()) {
                    domains = parseSanList(certificate.getSanList());
                }
            }
        }
        if (StringUtils.isAnyBlank(pem, key) || domains.isEmpty()) {
            log.warn("信查查自动更新缺少证书或域名 certId={}", certId);
            safeSendText("【信查查】证书自动更新失败，证书或域名缺失");
            return false;
        }
        List<String> failed;
        try {
            failed = superSslConfigService.updateCertificatesByDomains(domains, pem, key);
        } catch (Exception e) {
            log.error("信查查自动更新部署失败 certId={}", certId, e);
            safeSendText("【信查查】证书自动更新失败");
            return false;
        }
        if (!failed.isEmpty()) {
            log.warn("信查查自动更新部分失败 certId={} failed={}", certId, failed);
            safeSendText("【信查查】证书自动更新部分失败 失败域名=" + String.join(",", failed));
            return false;
        }
        safeSendText("【信查查】证书已更新成功 域名=" + String.join(",", domains));
        return true;
    }

    private void handleCertCancel(JSONObject data, XinChaChaEventType type) {
        String sslId = pickString(data, "sslId", "ssl_id", "orderId", "order_id", "id");
        String reason = pickString(data, "reason", "cancelReason", "cancel_reason", "message");
        XhyChamberOrder order = updateStatusBySslId(sslId, type);
        String chamberName = resolveChamberName(order);
        safeSendText("【SSL证书撤销】协会=" + chamberName + " 信查查订单=" + StringUtils.defaultString(sslId) + " 原因=" + StringUtils.defaultString(reason, "证书已撤销"));
    }

    /**
     * 签发回调里的证书 ID 与信查查订单号不是同一个值，找到本地订单后单独落库。
     */
    private void saveCertId(XhyChamberOrder order, String certId) {
        if (order == null || order.getId() == null || StringUtils.isBlank(certId)) {
            return;
        }
        if (StringUtils.equals(certId, order.getCertId())) {
            return;
        }
        XhyChamberOrder update = new XhyChamberOrder();
        update.setId(order.getId());
        update.setCertId(certId);
        orderService.updateOrder(update, false);
        order.setCertId(certId);
        log.info("SSL证书ID已落库 orderId={} certId={}", order.getId(), certId);
    }

    /**
     * 按信查查订单号更新本地配置状态为对应 eventName。
     */
    private XhyChamberOrder updateStatusBySslId(String sslId, XinChaChaEventType type) {
        if (StringUtils.isBlank(sslId)) {
            log.warn("信查查回调缺少 sslId，无法更新状态 eventType={}", type.getCode());
            return null;
        }
        XhyChamberOrder order = orderService.getBySslXinOrderId(sslId);
        if (order == null) {
            log.warn("未找到本地订单，无法更新配置状态 sslXinOrderId={} eventType={}", sslId, type.getCode());
            return null;
        }
        updateOrderSslStatus(order.getId(), type);
        return order;
    }

    /**
     * 自动更新用证书 ID 或 san_list 向信查查取证书，不查本地订单。
     */
    private XinChaChaCertificate fetchCertificateForUpdate(String certId, String sanList) {
        Integer certificateId = parseCertificateId(certId);
        if (certificateId == null && StringUtils.isBlank(sanList)) {
            return null;
        }
        try {
            return xinChaChaOpenApiClient.getCertificate(certificateId, null, sanList);
        } catch (Exception e) {
            log.warn("自动更新查询证书失败 certificateId={} sanList={}", certificateId, sanList, e);
            return null;
        }
    }

    private List<String> parseSanList(Object raw) {
        List<String> domains = new ArrayList<>();
        if (raw == null) {
            return domains;
        }
        if (raw instanceof JSONArray) {
            JSONArray array = (JSONArray) raw;
            for (int i = 0; i < array.size(); i++) {
                addSanItem(domains, array.get(i));
            }
            return domains;
        }
        if (raw instanceof Collection) {
            for (Object item : (Collection<?>) raw) {
                addSanItem(domains, item);
            }
            return domains;
        }
        String text = String.valueOf(raw).trim();
        if (text.startsWith("[")) {
            try {
                return parseSanList(JSON.parseArray(text));
            } catch (Exception e) {
                log.warn("解析 san_list 失败 raw={}", text);
            }
        }
        for (String part : text.split("[,;\\s]+")) {
            if (StringUtils.isNotBlank(part)) {
                domains.add(part.trim());
            }
        }
        return domains;
    }

    private void addSanItem(List<String> domains, Object item) {
        if (item == null) {
            return;
        }
        if (item instanceof JSONObject) {
            String domain = pickString((JSONObject) item, "domain", "name", "dns", "value");
            if (StringUtils.isNotBlank(domain)) {
                domains.add(domain);
            }
            return;
        }
        String text = String.valueOf(item).trim();
        if (StringUtils.isNotBlank(text) && !"null".equals(text)) {
            domains.add(text);
        }
    }

    private String firstNonBlank(String first, String second) {
        return StringUtils.isNotBlank(first) ? first : StringUtils.defaultString(second);
    }

    private Object firstNonNull(Object... values) {
        if (values == null) {
            return null;
        }
        for (Object value : values) {
            if (value != null) {
                return value;
            }
        }
        return null;
    }

    /**
     * sslId 是证书 ID，应对 certificateId；orderId 是订单编号，不能把 sslId 当 orderId 去查。
     */
    private XinChaChaCertificate fetchCertificate(String sslId, String xinOrderNo) {
        Integer certificateId = parseCertificateId(sslId);
        if (certificateId != null) {
            try {
                return xinChaChaOpenApiClient.getCertificate(certificateId, null);
            } catch (Exception e) {
                log.warn("按 certificateId 查询证书失败 certificateId={}", certificateId, e);
            }
        }
        if (StringUtils.isNotBlank(xinOrderNo)) {
            try {
                return xinChaChaOpenApiClient.getCertificate(null, xinOrderNo);
            } catch (Exception e) {
                log.warn("按 orderId 查询证书失败 orderId={}", xinOrderNo, e);
            }
        }
        return null;
    }

    private Integer parseCertificateId(String sslId) {
        if (StringUtils.isBlank(sslId) || !StringUtils.isNumeric(sslId)) {
            return null;
        }
        try {
            return Integer.valueOf(sslId);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void updateOrderSslStatus(Integer orderId, XinChaChaEventType type) {
        SslConfigStatusEnum status = SslConfigStatusEnum.fromEventType(type);
        if (status == null || orderId == null) {
            return;
        }
        XhyChamberOrder current = orderService.getById(orderId);
        Integer currentStatus = current == null ? null : current.getSslConfigStatus();
        if (!SslConfigStatusEnum.canAdvanceTo(currentStatus, status)) {
            log.info("跳过SSL状态回退 orderId={} current={} incoming={}({})", orderId, currentStatus, status.getStatus(), status.getName());
            return;
        }
        XhyChamberOrder update = new XhyChamberOrder();
        update.setId(orderId);
        update.setSslConfigStatus(status.getStatus());
        orderService.updateOrder(update, false);
        log.info("SSL配置状态已更新 orderId={} status={}({})", orderId, status.getStatus(), status.getName());
    }

    private boolean verifySignature(String timestamp, String nonce, String eventId, String body, String signature) {
        String secret = properties.getAccessKeySecret();
        if (StringUtils.isBlank(secret)) {
            log.error("信查查 AccessKeySecret 未配置，无法验签");
            return false;
        }
        String expected = signEvent(timestamp, nonce, eventId, body, secret);
        return expected.equals(signature);
    }

    private String signEvent(String timestamp, String nonce, String eventId, String body, String secret) {
        String stringToSign = timestamp + "\n" + nonce + "\n" + eventId + "\n" + (body == null ? "" : body);
        try {
            Mac mac = Mac.getInstance(HMAC_ALG);
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), HMAC_ALG));
            byte[] signBytes = mac.doFinal(stringToSign.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(signBytes);
        } catch (Exception e) {
            throw new IllegalStateException("信查查事件签名计算失败", e);
        }
    }

    private WebDomainSiteBo resolveMainSite(Integer shId) {
        if (shId == null) {
            return null;
        }
        try {
            WebDomainSiteBo main = infoClient.getMainSiteByShId(shId);
            if (main != null && StringUtils.isNotBlank(main.getDomain())) {
                return main;
            }
        } catch (Exception e) {
            log.warn("查询主站点失败 shId={}", shId, e);
        }
        try {
            Map<Integer, List<WebDomainSiteBo>> siteMap = infoClient.getSiteByShIds(Collections.singletonList(shId));
            List<WebDomainSiteBo> sites = siteMap == null ? null : siteMap.get(shId);
            if (sites == null || sites.isEmpty()) {
                return null;
            }
            return sites.stream().filter(s -> Boolean.TRUE.equals(s.getMainSite())).findFirst().orElse(sites.get(0));
        } catch (Exception e) {
            log.warn("查询协会站点失败 shId={}", shId, e);
            return null;
        }
    }

    private String resolveChamberName(XhyChamberOrder order) {
        if (order == null || order.getShId() == null) {
            return "-";
        }
        TkChamber chamber = chamberService.findById(order.getShId());
        return chamber == null ? String.valueOf(order.getShId()) : StringUtils.defaultString(chamber.getName(), "-");
    }

    private String normalizeDomain(String raw) {
        String domain = raw.trim().toLowerCase(Locale.ROOT);
        domain = domain.replaceFirst("^https?://", "");
        int slash = domain.indexOf('/');
        if (slash >= 0) {
            domain = domain.substring(0, slash);
        }
        int colon = domain.indexOf(':');
        if (colon >= 0) {
            domain = domain.substring(0, colon);
        }
        return domain;
    }

    private JSONObject parseRoot(String body) {
        if (StringUtils.isBlank(body)) {
            return new JSONObject();
        }
        JSONObject root = JSON.parseObject(body);
        return root == null ? new JSONObject() : root;
    }

    private JSONObject parseEventBody(String body) {
        JSONObject root = parseRoot(body);
        Object nested = root.get("data");
        if (nested instanceof JSONObject) {
            return (JSONObject) nested;
        }
        nested = root.get("payload");
        if (nested instanceof JSONObject) {
            return (JSONObject) nested;
        }
        nested = root.get("body");
        if (nested instanceof JSONObject) {
            return (JSONObject) nested;
        }
        return root;
    }

    private String pickString(JSONObject data, String... keys) {
        if (data == null || keys == null) {
            return "";
        }
        for (String key : keys) {
            if (StringUtils.isBlank(key)) {
                continue;
            }
            Object value = data.get(key);
            if (value != null && StringUtils.isNotBlank(String.valueOf(value))) {
                return String.valueOf(value).trim();
            }
        }
        return "";
    }

    private void fillValidationFromApi(String sslId, JSONObject data) {
        try {
            XinChaChaValidationValue validation = xinChaChaOpenApiClient.getValidationValue(sslId);
            if (validation == null) {
                return;
            }
            if (StringUtils.isBlank(pickString(data, "host", "hostRecord", "host_record", "recordHost")) && StringUtils.isNotBlank(validation.getHost())) {
                data.put("host", validation.getHost());
            }
            if (StringUtils.isBlank(pickString(data, "code", "value", "recordValue", "record_value", "record")) && StringUtils.isNotBlank(validation.getValue())) {
                data.put("value", validation.getValue());
            }
            if (StringUtils.isNotBlank(validation.getType())) {
                data.put("type", validation.getType());
            }
        } catch (Exception e) {
            log.warn("补查域名验证值失败 sslId={}", sslId, e);
        }
    }

    private void safeSendText(String content) {
        try {
            qyWxBotMessageService.sendText(escapeForWxJson(content));
        } catch (Exception e) {
            log.error("企业微信机器人通知失败 content={}", content, e);
        }
    }

    /**
     * 企业微信机器人实现为字符串拼接 JSON，必须转义换行和引号。
     */
    private String escapeForWxJson(String content) {
        if (content == null) {
            return "";
        }
        return content.replace("\\", "\\\\").replace("\"", "\\\"").replace("\r", "").replace("\n", "\\n").replace("\t", "\\t");
    }
}
