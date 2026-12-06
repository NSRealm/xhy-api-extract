package com.shy.superAdmin.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.shy.common.exception.BizException;
import com.shy.common.util.COSClientUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StreamUtils;
import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * 把官网 nginx 配置和证书发布到 COS。同组服务器按 current.json 拉取。
 */
@Service
public class NginxCosPublishService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(NginxCosPublishService.class);
    private static final DateTimeFormatter VERSION_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");
    private static final String[] GROUPS = {"tencent", "aliyun", "west", "huawei", "hongkong"};
    @Resource
    private COSClientUtils cosClientUtils;
    private String httpTemplate;
    private String httpsTemplate;

    @PostConstruct
    public void loadTemplates() {
        httpTemplate = readTemplate("nginx/http.temp");
        httpsTemplate = readTemplate("nginx/https.temp");
    }

    public synchronized void publishHttp(String domain, String domainSource) {
        String apex = normalizeDomain(domain);
        String group = resolveGroup(domainSource);
        byte[] conf = render(httpTemplate, apex).getBytes(StandardCharsets.UTF_8);
        String prefix = prefix(group);
        loadManifest(prefix + "/current.json");
        upload(prefix + "/sub/" + apex + ".conf", conf);
        JSONObject site = buildSite(apex, false, "sub/" + apex + ".conf", md5(conf), "", "");
        String version = saveManifest(group, site);
        log.info("官网HTTP已发布 group={} domain={} version={}", group, apex, version);
    }

    public synchronized void publishHttps(String domain, String domainSource, byte[] crt, byte[] key) {
        publishHttpsToGroup(domain, resolveGroup(domainSource), crt, key);
    }

    /**
     * 证书更新不查订单。域名已在某个分组清单里就更新该分组，否则无法判断该写哪台服务器。
     */
    public synchronized void updateHttpsByDomain(String domain, byte[] crt, byte[] key) {
        String apex = normalizeDomain(domain);
        String group = findGroup(apex);
        if (group == null) {
            throw new BizException("COS 中未找到域名：" + apex);
        }
        publishHttpsToGroup(apex, group, crt, key);
    }

    /**
     * 手动改完 COS 上的配置/证书后调用：按桶里现有文件重算 md5，只更新 current.json。
     */
    public synchronized String refreshManifestByDomain(String domain) {
        String apex = normalizeDomain(domain);
        String group = findGroup(apex);
        if (group == null) {
            throw new BizException("COS 中未找到域名：" + apex);
        }
        String prefix = prefix(group);
        JSONObject existing = findSite(loadManifest(prefix + "/current.json"), apex);
        if (existing == null) {
            throw new BizException("清单中未找到域名：" + apex);
        }
        boolean https = Boolean.TRUE.equals(existing.getBoolean("https"));
        String confRel = StringUtils.defaultIfBlank(existing.getString("conf"), https ? "sub/" + apex + "-https.conf" : "sub/" + apex + ".conf");
        byte[] conf = readCosObject(prefix + "/" + confRel);
        String certMd5 = "";
        String keyMd5 = "";
        if (https) {
            certMd5 = md5(readCosObject(prefix + "/certs/" + apex + "/" + apex + "_bundle.crt"));
            keyMd5 = md5(readCosObject(prefix + "/certs/" + apex + "/" + apex + ".key"));
        }
        JSONObject site = buildSite(apex, https, confRel, md5(conf), certMd5, keyMd5);
        String version = saveManifest(group, site);
        log.info("已按 COS 文件刷新清单 group={} domain={} version={} confMd5={} certMd5={}", group, apex, version, site.getString("confMd5"), certMd5);
        return version;
    }

    public String findGroup(String domain) {
        String apex = normalizeDomain(domain);
        for (String group : GROUPS) {
            JSONArray sites = loadManifest(prefix(group) + "/current.json").getJSONArray("sites");
            if (sites == null) {
                continue;
            }
            for (int i = 0; i < sites.size(); i++) {
                JSONObject item = sites.getJSONObject(i);
                if (item != null && apex.equals(item.getString("domain"))) {
                    return group;
                }
            }
        }
        return null;
    }

    private synchronized void publishHttpsToGroup(String domain, String group, byte[] crt, byte[] key) {
        String apex = normalizeDomain(domain);
        if (crt == null || crt.length == 0 || key == null || key.length == 0) {
            throw new BizException("证书或私钥为空");
        }
        if (StringUtils.isBlank(group)) {
            throw new BizException("未找到域名对应的服务器：" + apex);
        }
        String expireDate = readExpireDate(crt);
        String prefix = prefix(group);
        JSONObject existing = findSite(loadManifest(prefix + "/current.json"), apex);
        String confPath = "sub/" + apex + "-https.conf";
        String confMd5;
        boolean keepConf = alreadyHttps(existing);
        if (keepConf) {
            confPath = existing.getString("conf");
            confMd5 = StringUtils.defaultString(existing.getString("confMd5"));
        } else {
            byte[] conf = render(httpsTemplate, apex).getBytes(StandardCharsets.UTF_8);
            upload(prefix + "/sub/" + apex + "-https.conf", conf);
            confMd5 = md5(conf);
        }
        String certMd5 = md5(crt);
        String keyMd5 = md5(key);
        upload(prefix + "/certs/" + apex + "/" + apex + "_bundle.crt", crt);
        upload(prefix + "/certs/" + apex + "/" + apex + ".key", key);
        JSONObject site = buildSite(apex, true, confPath, confMd5, certMd5, keyMd5);
        String version = saveManifest(group, site);
        log.info("官网HTTPS已发布 group={} domain={} version={} expire={} keepConf={} certMd5={}", group, apex, version, expireDate, keepConf, certMd5);
    }

    private String saveManifest(String group, JSONObject site) {
        String key = prefix(group) + "/current.json";
        // 写前重新读桶，避免用到旧清单把其它域名的更新盖掉
        JSONObject manifest = loadManifest(key);
        JSONArray sites = manifest.getJSONArray("sites");
        JSONArray next = new JSONArray();
        String domain = site.getString("domain");
        for (int i = 0; i < sites.size(); i++) {
            JSONObject item = sites.getJSONObject(i);
            if (item == null || domain.equals(item.getString("domain"))) {
                continue;
            }
            next.add(item);
        }
        next.add(site);
        List<Object> ordered = new ArrayList<>(next);
        ordered.sort(Comparator.comparing(item -> {
            if (!(item instanceof JSONObject)) {
                return "";
            }
            return StringUtils.defaultString(((JSONObject) item).getString("domain"));
        }));
        JSONArray sorted = new JSONArray();
        sorted.addAll(ordered);
        String version = LocalDateTime.now().format(VERSION_FORMAT);
        JSONObject toWrite = new JSONObject(true);
        toWrite.put("version", version);
        toWrite.put("sites", sorted);
        upload(key, toWrite.toJSONString().getBytes(StandardCharsets.UTF_8));
        JSONObject written = findSite(loadManifest(key), domain);
        if (written == null || !StringUtils.equals(site.getString("certMd5"), written.getString("certMd5")) || !StringUtils.equals(site.getString("keyMd5"), written.getString("keyMd5")) || !StringUtils.equals(site.getString("confMd5"), written.getString("confMd5"))) {
            throw new BizException("配置清单写入后校验失败：" + domain);
        }
        return version;
    }

    private void upload(String key, byte[] bytes) {
        String url = cosClientUtils.uploadFile(bytes, key);
        if (StringUtils.isBlank(url)) {
            throw new BizException("上传 COS 失败：" + key);
        }
    }

    private byte[] readCosObject(String key) {
        byte[] bytes = cosClientUtils.getFileBytesFromUrl(cosClientUtils.genKey(key, 1));
        if (bytes == null || bytes.length == 0) {
            throw new BizException("COS 缺少文件：" + key);
        }
        return bytes;
    }

    private JSONObject loadManifest(String key) {
        // 必须走 COS SDK 读桶，不能走 CDN/匿名 HTTP，否则会读到旧清单
        byte[] bytes = cosClientUtils.getFileBytesFromUrl(cosClientUtils.genKey(key, 1));
        if (bytes == null || bytes.length == 0) {
            throw new BizException("读取配置清单失败：" + key);
        }
        JSONObject manifest = JSON.parseObject(new String(bytes, StandardCharsets.UTF_8));
        if (manifest == null) {
            throw new BizException("COS 配置清单无法解析");
        }
        if (manifest.getJSONArray("sites") == null) {
            manifest.put("sites", new JSONArray());
        }
        return manifest;
    }

    private JSONObject findSite(JSONObject manifest, String domain) {
        JSONArray sites = manifest.getJSONArray("sites");
        if (sites == null) {
            return null;
        }
        for (int i = 0; i < sites.size(); i++) {
            JSONObject item = sites.getJSONObject(i);
            if (item != null && domain.equals(item.getString("domain"))) {
                return item;
            }
        }
        return null;
    }

    private boolean alreadyHttps(JSONObject site) {
        return site != null && Boolean.TRUE.equals(site.getBoolean("https")) && StringUtils.isNotBlank(site.getString("conf"));
    }

    private JSONObject buildSite(String domain, boolean https, String conf, String confMd5, String certMd5, String keyMd5) {
        JSONObject site = new JSONObject(true);
        site.put("domain", domain);
        site.put("https", https);
        site.put("conf", conf);
        site.put("confMd5", confMd5);
        site.put("certMd5", certMd5);
        site.put("keyMd5", keyMd5);
        return site;
    }

    private String readExpireDate(byte[] crt) {
        try {
            CertificateFactory factory = CertificateFactory.getInstance("X.509");
            X509Certificate certificate = (X509Certificate) factory.generateCertificate(new ByteArrayInputStream(crt));
            LocalDate expire = certificate.getNotAfter().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            if (!expire.isAfter(LocalDate.now())) {
                throw new BizException("证书已过期");
            }
            return expire.toString();
        } catch (BizException e) {
            throw e;
        } catch (Exception e) {
            throw new BizException("获取证书失效时间失败");
        }
    }

    private String resolveGroup(String domainSource) {
        if (StringUtils.isBlank(domainSource)) {
            throw new BizException("域名来源为空，无法发布");
        }
        switch (domainSource.trim()) {
        case "腾讯云": 
        case "新网": 
        case "凡科网": 
            return "tencent";
        case "阿里云": 
            return "aliyun";
        case "西部数码": 
            return "west";
        case "华为云": 
            return "huawei";
        case "香港": 
            return "hongkong";
        default: 
            throw new BizException("无法识别的域名来源：" + domainSource);
        }
    }

    private String normalizeDomain(String raw) {
        if (StringUtils.isBlank(raw)) {
            throw new BizException("域名为空");
        }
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
        if (domain.startsWith("www.")) {
            domain = domain.substring(4);
        }
        if (!domain.matches("[a-z0-9.-]+") || domain.contains("..") || domain.startsWith(".") || domain.endsWith(".")) {
            throw new BizException("域名不合法");
        }
        return domain;
    }

    private String render(String template, String domain) {
        return template.replace("template.com", domain);
    }

    private String prefix(String group) {
        return "shy/nginx-sync/" + group;
    }

    private String md5(byte[] bytes) {
        try {
            MessageDigest digest = MessageDigest.getInstance("MD5");
            byte[] value = digest.digest(bytes);
            StringBuilder builder = new StringBuilder(value.length * 2);
            for (byte item : value) {
                builder.append(String.format("%02x", item));
            }
            return builder.toString();
        } catch (Exception e) {
            throw new BizException("计算文件摘要失败");
        }
    }

    private String readTemplate(String path) {
        try (InputStream input = new ClassPathResource(path).getInputStream()) {
            return StreamUtils.copyToString(input, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new IllegalStateException("读取 nginx 模板失败 " + path, e);
        }
    }
}
