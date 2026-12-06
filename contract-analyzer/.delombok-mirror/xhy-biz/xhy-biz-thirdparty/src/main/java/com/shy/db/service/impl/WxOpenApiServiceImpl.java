package com.shy.db.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.gson.JsonObject;
import com.shy.common.bo.WebDomainSiteBo;
import com.shy.common.client.InfoClient;
import com.shy.common.client.WxMaterialClient;
import com.shy.common.entity.WxAMPLinkResult;
import com.shy.common.entity.WxMpMaterialNews;
import com.shy.common.prop.WxShareProperties;
import com.shy.common.util.FileUtils;
import com.shy.common.util.IpUtil;
import com.shy.common.util.RedisUtil;
import com.shy.common.util.RequestContextUtil;
import com.shy.db.dao.ZpOpenTesterMapper;
import com.shy.db.entity.TkChamber;
import com.shy.db.entity.ZpOpenTester;
import com.shy.db.entity.ZpWxMpAuthorize;
import com.shy.db.service.WxOpenApiService;
import com.shy.db.service.ChamberService;
import com.shy.db.service.ChamberMinaVersionService;
import com.shy.db.service.WxOpenFansService;
import com.shy.db.service.WxOpenService;
import com.shy.db.util.ZPExample;
import me.chanjar.weixin.common.api.WxConsts;
import me.chanjar.weixin.common.bean.WxJsapiSignature;
import me.chanjar.weixin.common.bean.result.WxMediaUploadResult;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpMaterialService;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.api.WxMpTemplateMsgService;
import me.chanjar.weixin.mp.api.impl.WxMpServiceImpl;
import me.chanjar.weixin.mp.config.impl.WxMpDefaultConfigImpl;
import me.chanjar.weixin.mp.bean.draft.WxMpDraftArticles;
import me.chanjar.weixin.mp.bean.draft.WxMpDraftInfo;
import me.chanjar.weixin.mp.bean.material.WxMpMaterial;
import me.chanjar.weixin.mp.bean.material.WxMpMaterialFileBatchGetResult;
import me.chanjar.weixin.mp.bean.material.WxMpMaterialUploadResult;
import me.chanjar.weixin.mp.bean.template.WxMpTemplate;
import me.chanjar.weixin.mp.bean.template.WxMpTemplateMessage;
import me.chanjar.weixin.open.api.WxOpenMaService;
import me.chanjar.weixin.open.api.WxOpenMpService;
import me.chanjar.weixin.open.bean.mp.FastRegisterResult;
import me.chanjar.weixin.open.bean.auth.WxOpenAuthorizerInfo;
import me.chanjar.weixin.open.bean.result.WxFastMaCheckNickameResult;
import me.chanjar.weixin.open.bean.result.WxFastMaSetNickameResult;
import me.chanjar.weixin.open.bean.result.WxOpenAuthorizerInfoResult;
import me.chanjar.weixin.open.bean.result.WxOpenMaDomainResult;
import me.chanjar.weixin.open.bean.result.WxOpenQueryAuthResult;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author jwb
 * @date 2022/1/12 6:14 下午
 */
@Service
public class WxOpenApiServiceImpl implements WxOpenApiService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(WxOpenApiServiceImpl.class);
    private static final String UPLOAD_WX_AUTH_MATERIAL_URL = "https://api.weixin.qq.com/wxa/sec/uploadauthmaterial?access_token=%s";
    /**
     * 小程序认证 {@code pay_type=1}（服务商预购包）时写入 {@code auth_data.service_appid}，勿由前端传入。
     * 须为贵司微信「服务市场」对应小程序 AppId（与服务商主体一致）；与第三方 componentAppId 不一致时请改此常量。
     * 三方平台 wx0b794d03d471be2e  服务市场 wx08258fa56f8be59b
     */
    private static final String WXA_AUTH_SERVICE_APPID = "wx08258fa56f8be59b";
    /**
     * 学会易直连号，凭证来自 wx.share.mpAppId / wx.share.mpSecret。
     * WxMpDefaultConfigImpl 会缓存 access_token / jsapi_ticket，必须复用同一个实例。
     */
    private static volatile WxMpService platformMpService;
    private static final int JS_SDK_URL_MAX_LENGTH = 4096;
    /**
     * 同一公网 IP 每分钟最多签名次数。全站翻页会打这个接口，阈值按共享出口留余量。
     */
    private static final int JS_SDK_RATE_LIMIT = 120;
    private static final long JS_SDK_RATE_WINDOW_SECONDS = 60L;
    private static final String JS_SDK_RATE_KEY = "js_sdk_sign:";
    private final WxOpenService wxOpenService;
    private final WxOpenFansService wxOpenFansService;
    private final ChamberMinaVersionService chamberMinaVersionService;
    private final ChamberService chamberService;
    private final WxMaterialClient wxMaterialClient;
    private final RestTemplate restTemplate;
    private final WxShareProperties wxShareProperties;
    private final InfoClient infoClient;
    private final RedisUtil redisUtil;
    private ZpOpenTesterMapper openTesterMapper;

    @Override
    public void addTester(ZpOpenTester tester) {
        openTesterMapper.insert(tester);
    }

    @Override
    public void deleteTester(ZpOpenTester tester) {
        ZPExample example = new ZPExample(ZpOpenTester.class);
        example.or().andEqualTo("shId", tester.getShId()).andEqualTo("appId", tester.getAppId()).andEqualTo("wechatId", tester.getWechatId()).andEqualTo("deleted", false);
        openTesterMapper.deleteByExample(example);
    }

    @Override
    public List<ZpOpenTester> getTesterList(Integer shId, String appId) {
        ZPExample example = new ZPExample(ZpOpenTester.class);
        example.or().andEqualTo("shId", shId).andEqualTo("appId", appId).andEqualTo("deleted", false);
        return openTesterMapper.selectByExample(example);
    }

    @Override
    public Integer sendTmpMsg(String appId, String openIds, String message, String title) {
        WxMpTemplateMsgService templateMsgService = wxOpenService.getWxOpenComponentService().getWxMpServiceByAppid(appId).getTemplateMsgService();
        WxMpTemplateMessage message1 = JSON.parseObject(message, WxMpTemplateMessage.class);
        try {
            List<WxMpTemplate> templates = templateMsgService.getAllPrivateTemplate();
            Optional<WxMpTemplate> template = templates.stream().filter(e -> e.getTitle().equals(title)).findFirst();
            String templateId = null;
            if (template.isPresent()) {
                WxMpTemplate wxMpTemplate = template.get();
                templateId = wxMpTemplate.getTemplateId();
            }
            if (templateId == null) {
                return -1;
            }
            String[] opens = openIds.split(",");
            for (String open : opens) {
                message1.setToUser(open);
                message1.setTemplateId(templateId);
                try {
                    templateMsgService.sendTemplateMsg(message1);
                } catch (Exception e) {
                    log.error("模板消息发送失败：{}", e.getMessage());
                }
            }
        } catch (WxErrorException e) {
            log.error("-------模板消息发送失败：{}", e.getMessage());
        }
        return -1;
    }

    @Override
    public String getAuthorizerInfo(String appId) {
        try {
            WxOpenAuthorizerInfoResult authorizerInfo = wxOpenService.getWxOpenComponentService().getAuthorizerInfo(appId);
            return authorizerInfo.getAuthorizationInfo().getAuthorizerAppid();
        } catch (WxErrorException e) {
            log.error(e.getMessage());
            return "-1";
        }
    }

    @Override
    public Map<String, Object> createJsSdkSignature(String url) {
        Map<String, Object> result = new HashMap<>();
        result.put("enabled", false);
        if (StringUtils.isBlank(url)) {
            return result;
        }
        String signUrl = url.trim();
        int hashIndex = signUrl.indexOf('#');
        if (hashIndex >= 0) {
            signUrl = signUrl.substring(0, hashIndex);
        }
        if (signUrl.length() > JS_SDK_URL_MAX_LENGTH || !isHttpUrl(signUrl)) {
            return result;
        }
        String host = extractHost(signUrl);
        if (StringUtils.isBlank(host) || !allowJsSdkRequest(host)) {
            return result;
        }
        try {
            WxMpService mpService;
            // 同一客户用预览地址打开走这里，即使用户有自己的域名和公众号，也不查授权表。
            if (isPreviewDomain(host)) {
                // secret 为空直接结束。不能落到下面的客户号分支。
                if (StringUtils.isBlank(wxShareProperties.getMpAppId()) || StringUtils.isBlank(wxShareProperties.getMpSecret())) {
                    log.warn("学会易公众号 wx.share.mpAppId 未配置，预览地址 JS-SDK 签名禁用, host={}", host);
                    return result;
                }
                mpService = buildPlatformMpService();
            } else {
                String mpAppId = resolveCustomerMpAppId(host);
                if (mpAppId == null) {
                    return result;
                }
                mpService = wxOpenService.getWxOpenComponentService().getWxMpServiceByAppid(mpAppId);
            }
            WxJsapiSignature signature = mpService.createJsapiSignature(signUrl);
            result.put("enabled", true);
            result.put("appId", signature.getAppId());
            result.put("timestamp", signature.getTimestamp());
            result.put("nonceStr", signature.getNonceStr());
            result.put("signature", signature.getSignature());
        } catch (Exception e) {
            log.error("createJsSdkSignature failed, url={}", signUrl, e);
        }
        return result;
    }

    private boolean isHttpUrl(String url) {
        String lower = url.toLowerCase(Locale.ROOT);
        return lower.startsWith("http://") || lower.startsWith("https://");
    }

    private String extractHost(String url) {
        if (StringUtils.isBlank(url)) {
            return null;
        }
        try {
            String host = new URI(url.trim()).getHost();
            if (host == null) {
                return null;
            }
            host = host.trim().toLowerCase(Locale.ROOT);
            if (host.endsWith(".")) {
                host = host.substring(0, host.length() - 1);
            }
            return host;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 页面 Referer/Origin 必须和待签名 url 同域，并按客户端 IP 限流，避免公开接口被用来刷微信 token。
     */
    private boolean allowJsSdkRequest(String urlHost) {
        if (!callerHostMatches(urlHost)) {
            return false;
        }
        return acquireJsSdkPermit();
    }

    private boolean callerHostMatches(String urlHost) {
        HttpServletRequest request = RequestContextUtil.getRequest();
        if (request == null) {
            log.warn("jsSdkConfig 无请求上下文, host={}", urlHost);
            return false;
        }
        String referer = request.getHeader("Referer");
        String source = StringUtils.isNotBlank(referer) ? referer : request.getHeader("Origin");
        if (StringUtils.isBlank(source)) {
            log.warn("jsSdkConfig 缺少 Referer/Origin, host={}", urlHost);
            return false;
        }
        String sourceHost = extractHost(source);
        if (!urlHost.equals(sourceHost)) {
            log.warn("jsSdkConfig referer/origin 与签名 url 不一致, host={}, sourceHost={}", urlHost, sourceHost);
            return false;
        }
        return true;
    }

    private boolean acquireJsSdkPermit() {
        String ip = IpUtil.getClientIp();
        if (StringUtils.isBlank(ip)) {
            log.warn("jsSdkConfig 无法取得客户端 IP，拒绝签名");
            return false;
        }
        String key = JS_SDK_RATE_KEY + ip;
        try {
            if (redisUtil.hasKey(key)) {
                Long count = redisUtil.incr(key, 1);
                if (redisUtil.getExpire(key) == -1) {
                    redisUtil.del(key);
                    redisUtil.set(key, 1, JS_SDK_RATE_WINDOW_SECONDS);
                    return true;
                }
                if (count != null && count > JS_SDK_RATE_LIMIT) {
                    log.warn("jsSdkConfig 超过限流, ip={}, count={}", ip, count);
                    return false;
                }
                return count != null;
            }
            return redisUtil.set(key, 1, JS_SDK_RATE_WINDOW_SECONDS);
        } catch (Exception e) {
            log.error("jsSdkConfig 限流失败, ip={}", ip, e);
            return false;
        }
    }

    /**
     * 预览域名及它的子域名都用协会易公众号。正式、测试的名单在各自的 application-*.properties，不要写死在代码里。
     */
    private boolean isPreviewDomain(String host) {
        List<String> preview = wxShareProperties.getPreviewDomains();
        if (preview == null || preview.isEmpty()) {
            return false;
        }
        for (String domain : preview) {
            if (StringUtils.isBlank(domain)) {
                continue;
            }
            String domainHost = domain.trim().toLowerCase(Locale.ROOT);
            if (host.equals(domainHost) || host.endsWith("." + domainHost)) {
                return true;
            }
        }
        return false;
    }

    private boolean isSharedMpAppId(String appId) {
        List<String> shared = wxShareProperties.getSharedMpAppIds();
        return shared != null && shared.contains(appId);
    }

    /**
     * 客户自有域名选签名公众号。host 与 xhy_web_domain_site.domain 精确匹配，对不上就返回 null。
     * 授权表按 shId 取出全部已授权号（含分支机构）。控制台 /set/Auth 的列表只查 branchId=0，两边范围不一致。
     * 先去掉 wx.share.sharedMpAppIds 里的学会易共享号；再服务号（type=2）优先于订阅号，同类型取 id 最小的一条。
     * 排除共享号后只剩一个号时，排序不会改变结果。/set/Auth 同一 appId 再授权是更新，换一个号扫码会新插一行。
     */
    private String resolveCustomerMpAppId(String host) {
        WebDomainSiteBo site = infoClient.getByDomain(host);
        if (site == null || site.getShId() == null) {
            return null;
        }
        List<ZpWxMpAuthorize> list = wxOpenFansService.getAuthorizedMpByShId(site.getShId());
        if (list == null || list.isEmpty()) {
            return null;
        }
        return list.stream().filter(item -> item != null && StringUtils.isNotBlank(item.getAppId()) && !isSharedMpAppId(item.getAppId())).min(Comparator.comparingInt((ZpWxMpAuthorize item) -> Integer.valueOf(2).equals(item.getType()) ? 0 : 1).thenComparing(item -> item.getId() == null ? Integer.MAX_VALUE : item.getId())).map(ZpWxMpAuthorize::getAppId).orElse(null);
    }

    private WxMpService buildPlatformMpService() {
        WxMpService cached = platformMpService;
        if (cached != null) {
            return cached;
        }
        synchronized (WxOpenApiServiceImpl.class) {
            if (platformMpService != null) {
                return platformMpService;
            }
            WxMpService service = new WxMpServiceImpl();
            WxMpDefaultConfigImpl config = new WxMpDefaultConfigImpl();
            config.setAppId(wxShareProperties.getMpAppId());
            config.setSecret(wxShareProperties.getMpSecret());
            service.setWxMpConfigStorage(config);
            platformMpService = service;
            return service;
        }
    }

    @Override
    public String gotoAuthUrl(Integer id, String host, String authType, Integer branchId) {
        String url = host + "/admin/api/auth/jump?id=" + id + "&branchId=" + branchId;
        log.info("==the url is:{}", url);
        try {
            url = wxOpenService.getWxOpenComponentService().getPreAuthUrl(url, authType, null);
            return url;
        } catch (WxErrorException e) {
            log.error(e.getMessage());
            return null;
        }
    }

    @Override
    public void jump(String authorizationCode, Integer id, Integer branchId) {
        try {
            WxOpenQueryAuthResult queryAuthResult = wxOpenService.getWxOpenComponentService().getQueryAuth(authorizationCode);
            //授权完成后，修改服务器域名
            String appId = queryAuthResult.getAuthorizationInfo().getAuthorizerAppid();
            WxOpenAuthorizerInfoResult authorizerInfo = wxOpenService.getWxOpenComponentService().getAuthorizerInfo(appId);
            log.info("=============当前授权账号：{}", authorizerInfo.getAuthorizerInfo().getNickName());
            if (branchId == 0) {
                try {
                    wxOpenService.createAndBindingOpenAccount(appId, id);
                } catch (Exception e) {
                    log.error(e.getMessage(), e);
                }
            }
            if (!authorizerInfo.isMiniProgram()) {
                wxOpenFansService.insertMpInfo(authorizerInfo.getAuthorizerInfo(), id, appId, branchId);
//                wxOpenFansService.initMenu(mpService, appId);
//                //获取服务号粉丝，用于推送模板消息
//                if (authorizerInfo.getAuthorizerInfo().getServiceTypeInfo() == 2) {
//                    wxOpenFansService.addAllFans(mpService, id, appId);
//                }
                try {
                    wxMaterialClient.initMenu(appId);
                } catch (Exception e) {
                    log.error("=================appId：{},初始化菜单失败：", appId, e);
                }
                return;
            }
            finishMiniProgramSetup(appId, id);
        } catch (Exception e) {
            log.error(">>>>>>>>>>>>>/auth/jump throw exception:", e);
        }
    }

    @Override
    public WxOpenMaDomainResult setMinaDomain(WxOpenMaService wxMaService) throws WxErrorException {
        List<String> uploadDomainList = getUploadDomainList();
        return wxMaService.modifyDomain("set", getRequestDomainList(), getWsRequestDomainList(), uploadDomainList, getDownloadDomainList(uploadDomainList));
    }

    @Override
    public void addMiniProgramServerDomains(Integer shId, String domains) throws WxErrorException {
        if (StringUtils.isBlank(domains)) {
            throw new WxErrorException(WxError.builder().errorCode(443).errorMsg("domains 不能为空").build());
        }
        TkChamber chamber = chamberService.findById(shId);
        if (chamber == null || StringUtils.isBlank(chamber.getAppid())) {
            throw new WxErrorException(WxError.builder().errorCode(445).errorMsg("协会未绑定小程序").build());
        }
        ServerDomainAddPlan plan = buildServerDomainAddPlan(domains);
        if (plan.isEmpty()) {
            throw new WxErrorException(WxError.builder().errorCode(443).errorMsg("domains 无有效域名").build());
        }
        WxOpenMaService wxMaService = wxOpenService.getWxOpenComponentService().getWxMaServiceByAppid(chamber.getAppid());
        applyServerDomainAddPlan(wxMaService, plan);
    }

    @Override
    public void addMiniProgramWebViewDomains(Integer shId, String domains) throws WxErrorException {
        if (StringUtils.isBlank(domains)) {
            throw new WxErrorException(WxError.builder().errorCode(443).errorMsg("domains 不能为空").build());
        }
        TkChamber chamber = chamberService.findById(shId);
        if (chamber == null || StringUtils.isBlank(chamber.getAppid())) {
            throw new WxErrorException(WxError.builder().errorCode(445).errorMsg("协会未绑定小程序").build());
        }
        List<String> webViewDomains = parseDomainParam(domains);
        if (webViewDomains.isEmpty()) {
            throw new WxErrorException(WxError.builder().errorCode(443).errorMsg("domains 无有效域名").build());
        }
        WxOpenMaService wxMaService = wxOpenService.getWxOpenComponentService().getWxMaServiceByAppid(chamber.getAppid());
        applyWebViewDomainAddPlan(wxMaService, chamber.getAppid(), webViewDomains);
    }

    @Override
    public List<Integer> batchAddMiniProgramServerDomains(String domains) {
        if (StringUtils.isBlank(domains)) {
            return new ArrayList<>();
        }
        ServerDomainAddPlan plan = buildServerDomainAddPlan(domains);
        if (plan.isEmpty()) {
            log.warn("批量 add 服务器域名：解析后无有效域名 domains={}", domains);
            return new ArrayList<>();
        }
        return batchApplyServerDomainAddPlan(plan);
    }

    @Override
    public List<Integer> batchAddMiniProgramWebViewDomains(String domains) {
        if (StringUtils.isBlank(domains)) {
            return new ArrayList<>();
        }
        List<String> webViewDomains = parseDomainParam(domains);
        if (webViewDomains.isEmpty()) {
            log.warn("批量 add 业务域名：解析后无有效域名 domains={}", domains);
            return new ArrayList<>();
        }
        return batchApplyWebViewDomainAddPlan(webViewDomains);
    }

    private List<Integer> batchApplyServerDomainAddPlan(ServerDomainAddPlan plan) {
        List<Integer> shIds = chamberService.selectShIdList(null);
        List<Integer> failIds = new ArrayList<>();
        for (Integer shId : shIds) {
            try {
                TkChamber chamber = chamberService.findById(shId);
                if (chamber == null || StringUtils.isBlank(chamber.getAppid())) {
                    continue;
                }
                WxOpenMaService wxMaService = wxOpenService.getWxOpenComponentService().getWxMaServiceByAppid(chamber.getAppid());
                applyServerDomainAddPlan(wxMaService, plan);
            } catch (Exception e) {
                log.error("批量 add 服务器域名失败 shId={}", shId, e);
                failIds.add(shId);
            }
        }
        return failIds;
    }

    private List<Integer> batchApplyWebViewDomainAddPlan(List<String> webViewDomains) {
        List<Integer> shIds = chamberService.selectShIdList(null);
        List<Integer> failIds = new ArrayList<>();
        for (Integer shId : shIds) {
            try {
                TkChamber chamber = chamberService.findById(shId);
                if (chamber == null || StringUtils.isBlank(chamber.getAppid())) {
                    continue;
                }
                WxOpenMaService wxMaService = wxOpenService.getWxOpenComponentService().getWxMaServiceByAppid(chamber.getAppid());
                applyWebViewDomainAddPlan(wxMaService, chamber.getAppid(), webViewDomains);
            } catch (Exception e) {
                log.error("批量 add 业务域名失败 shId={}", shId, e);
                failIds.add(shId);
            }
        }
        return failIds;
    }

    private void applyServerDomainAddPlan(WxOpenMaService wxMaService, ServerDomainAddPlan plan) throws WxErrorException {
        if (plan.isEmpty()) {
            return;
        }
        wxMaService.modifyDomain("add", plan.getRequestDomains(), plan.getWsRequestDomains(), plan.getUploadDomains(), plan.getDownloadDomains());
    }

    private void applyWebViewDomainAddPlan(WxOpenMaService wxMaService, String appId, List<String> webViewDomains) throws WxErrorException {
        if (webViewDomains == null || webViewDomains.isEmpty()) {
            return;
        }
        syncOpenPlatformWebDomains(appId, webViewDomains);
        wxMaService.setWebViewDomain("add", webViewDomains);
    }

    private void syncOpenPlatformWebDomains(String appId, List<String> webViewDomains) {
        for (String domain : webViewDomains) {
            try {
                wxOpenService.addWebDomain(appId, domain);
            } catch (WxErrorException e) {
                log.warn("同步开放平台业务域名失败 appId={} domain={}: {}", appId, domain, e.getMessage());
            }
        }
    }

    private ServerDomainAddPlan buildServerDomainAddPlan(String domainsParam) {
        Set<String> fullRequest = new HashSet<>(getRequestDomainList());
        Set<String> fullWs = new HashSet<>(getWsRequestDomainList());
        Set<String> fullUpload = new HashSet<>(getUploadDomainList());
        List<String> uploadDomainList = getUploadDomainList();
        Set<String> fullDownload = new HashSet<>(getDownloadDomainList(uploadDomainList));
        List<String> requestDomains = new ArrayList<>();
        List<String> wsRequestDomains = new ArrayList<>();
        List<String> uploadDomains = new ArrayList<>();
        List<String> downloadDomains = new ArrayList<>();
        for (String rawDomain : parseDomainParam(domainsParam)) {
            String domain = rawDomain;
            boolean matched = false;
            if (fullRequest.contains(domain)) {
                requestDomains.add(domain);
                matched = true;
            }
            if (fullWs.contains(domain)) {
                wsRequestDomains.add(domain);
                matched = true;
            }
            if (fullUpload.contains(domain)) {
                uploadDomains.add(domain);
                matched = true;
            }
            if (fullDownload.contains(domain)) {
                downloadDomains.add(domain);
                matched = true;
            }
            if (!matched) {
                requestDomains.add(domain);
                uploadDomains.add(domain);
                downloadDomains.add(domain);
            }
        }
        return new ServerDomainAddPlan(distinctDomains(requestDomains), distinctDomains(wsRequestDomains), distinctDomains(uploadDomains), distinctDomains(downloadDomains));
    }

    private static List<String> parseDomainParam(String domainsParam) {
        return distinctDomains(Arrays.stream(domainsParam.split(",")).map(WxOpenApiServiceImpl::normalizeDomainUrl).collect(Collectors.toList()));
    }

    private static String normalizeDomainUrl(String domain) {
        String trimmed = domain.trim();
        if (StringUtils.startsWithAny(trimmed, "http://", "https://", "wss://", "ws://")) {
            return trimmed;
        }
        return "https://" + trimmed;
    }

    private static List<String> distinctDomains(List<String> domains) {
        if (domains == null || domains.isEmpty()) {
            return new ArrayList<>();
        }
        return domains.stream().filter(StringUtils::isNotBlank).map(String::trim).distinct().collect(Collectors.toList());
    }

    private List<String> getDownloadDomainList(List<String> uploadDomainList) {
        List<String> downloadDomainList = new ArrayList<>(uploadDomainList);
        downloadDomainList.add("https://file.xiehuiyi.com");
        downloadDomainList.add("https://dep.xiehuiyi.com");
        return downloadDomainList;
    }

    private List<String> getUploadDomainList() {
        List<String> uploadDomainList = new ArrayList<>();
        uploadDomainList.add("https://cos.ap-shanghai.myqcloud.com");
        uploadDomainList.add("https://shy-dep-1-1256800999.cos.ap-shanghai.myqcloud.com");
        uploadDomainList.add("https://shy-prod-1-1256800999.cos.ap-shanghai.myqcloud.com");
        uploadDomainList.add("https://www.shanghuiyi.com");
        uploadDomainList.add("https://cdn.xiehuiyi.com");
        uploadDomainList.add("https://cdn1.xiehuiyi.com");
        uploadDomainList.add("https://cdn2.xiehuiyi.com");
        uploadDomainList.add("https://static.xiehuiyi.com");
        uploadDomainList.add("https://video.xiehuiyi.com");
        uploadDomainList.add("https://www.zhipingtech.net");
        uploadDomainList.add("https://dep.xiehuiyi.com");
        uploadDomainList.add("https://thirdwx.qlogo.cn");
        uploadDomainList.add("https://wechat1.shanghuiyidisk.com");
        uploadDomainList.add("https://wechat2.shanghuiyidisk.com");
        uploadDomainList.add("https://www.shanghuiyiapi.com");
        uploadDomainList.add("https://pcweb.shanghuiyidisk.com");
        uploadDomainList.add("https://mms.shanghuiyidisk.com");
        uploadDomainList.add("https://console.shanghuiyidisk.com");
        return uploadDomainList;
    }

    private List<String> getRequestDomainList() {
        List<String> requestDomainList = new ArrayList<>();
        requestDomainList.add("https://apis.map.qq.com");
        requestDomainList.add("https://cos.ap-shanghai.myqcloud.com");
        requestDomainList.add("https://mmbiz.qpic.cn");
        requestDomainList.add("https://qr.shanghuiyi.com");
        requestDomainList.add("https://qr.zhipingtech.net");
        requestDomainList.add("https://shy-dep-1-1256800999.cos.ap-shanghai.myqcloud.com");
        requestDomainList.add("https://shy-prod-1-1256800999.cos.ap-shanghai.myqcloud.com");
        requestDomainList.add("https://www.shanghuiyi.com");
        requestDomainList.add("https://www.zhipingtech.net");
        requestDomainList.add("https://cdn.xiehuiyi.com");
        requestDomainList.add("https://cdn1.xiehuiyi.com");
        requestDomainList.add("https://cdn2.xiehuiyi.com");
        requestDomainList.add("https://static.xiehuiyi.com");
        requestDomainList.add("https://video.xiehuiyi.com");
        requestDomainList.add("https://image2.135editor.com");
        requestDomainList.add("https://thirdwx.qlogo.cn");
        requestDomainList.add("https://thirdwx.qlogo.cn");
        requestDomainList.add("https://wechat1.shanghuiyidisk.com");
        requestDomainList.add("https://wechat2.shanghuiyidisk.com");
        requestDomainList.add("https://www.shanghuiyiapi.com");
        requestDomainList.add("https://pcweb.shanghuiyidisk.com");
        requestDomainList.add("https://mms.shanghuiyidisk.com");
        requestDomainList.add("https://console.shanghuiyidisk.com");
        return requestDomainList;
    }

    private List<String> getWsRequestDomainList() {
        List<String> wsRequestDomainList = new ArrayList<>();
        wsRequestDomainList.add("wss://www.shanghuiyi.com");
        wsRequestDomainList.add("wss://www.zhipingtech.net");
        return wsRequestDomainList;
    }


    private static final class ServerDomainAddPlan {
        private final List<String> requestDomains;
        private final List<String> wsRequestDomains;
        private final List<String> uploadDomains;
        private final List<String> downloadDomains;

        private ServerDomainAddPlan(List<String> requestDomains, List<String> wsRequestDomains, List<String> uploadDomains, List<String> downloadDomains) {
            this.requestDomains = requestDomains;
            this.wsRequestDomains = wsRequestDomains;
            this.uploadDomains = uploadDomains;
            this.downloadDomains = downloadDomains;
        }

        private boolean isEmpty() {
            return requestDomains.isEmpty() && wsRequestDomains.isEmpty() && uploadDomains.isEmpty() && downloadDomains.isEmpty();
        }

        private List<String> getRequestDomains() {
            return requestDomains;
        }

        private List<String> getWsRequestDomains() {
            return wsRequestDomains;
        }

        private List<String> getUploadDomains() {
            return uploadDomains;
        }

        private List<String> getDownloadDomains() {
            return downloadDomains;
        }
    }

    @Override
    public Object getVersion(Integer shId) {
        return chamberMinaVersionService.getChamberVersion(shId);
    }

    @Override
    public WxOpenAuthorizerInfo getMpInfo(String appId) {
        WxOpenAuthorizerInfoResult authorizerInfo;
        try {
            authorizerInfo = wxOpenService.getWxOpenComponentService().getAuthorizerInfo(appId);
            return authorizerInfo.getAuthorizerInfo();
        } catch (WxErrorException ignored) {
        }
        return null;
    }

    @Override
    public List<WxAMPLinkResult> getMiniApp(String appId) {
        String url = "https://api.weixin.qq.com/cgi-bin/wxopen/wxamplinkget?access_token=%s";
        String accessToken;
        String res;
        try {
            accessToken = wxOpenService.getWxOpenComponentService().getWxMpServiceByAppid(appId).getAccessToken();
            res = wxOpenService.post(String.format(url, accessToken), null);
        } catch (WxErrorException e) {
            return Lists.newArrayList();
        }
        JSONObject jsonObject = JSON.parseObject(res);
        if (jsonObject.getInteger("errcode") != 0) {
            return Lists.newArrayList();
        }
        JSONObject wxopens = jsonObject.getJSONObject("wxopens");
        JSONArray items = wxopens.getJSONArray("items");
        List<WxAMPLinkResult> results = new ArrayList<>();
        for (Object item : items) {
            JSONObject app = (JSONObject) item;
            WxAMPLinkResult result = new WxAMPLinkResult();
            result.setAppId(app.getString("appid"));
            result.setHeadImgUrl(app.getString("headimg_url"));
            result.setNickname(app.getString("nickname"));
            results.add(result);
        }
        return results;
    }

    @Override
    public String bindingMiniApp(String appId, String minaAppId) {
        String url = "https://api.weixin.qq.com/cgi-bin/wxopen/wxamplink?access_token=%s";
        String accessToken;
        try {
            accessToken = wxOpenService.getWxOpenComponentService().getWxMpServiceByAppid(appId).getAccessToken();
            JsonObject param = new JsonObject();
            param.addProperty("appid", minaAppId);
            param.addProperty("notify_users", 0);
            param.addProperty("show_profile", 1);
            String post = wxOpenService.post(String.format(url, accessToken), param.toString());
            JSONObject jsonObject = JSON.parseObject(post);
            return jsonObject.getString("errcode");
        } catch (WxErrorException e) {
            log.error("绑定小程序和公众号失败：{}", e.getMessage());
            return String.valueOf(e.getError().getErrorCode());
        }
    }

    @Override
    public List<WxMpMaterialNews> getMaterialNews(String appId, Integer page, Integer size) {
        WxMpService mpService = wxOpenService.getWxOpenComponentService().getWxMpServiceByAppid(appId);
        try {
            List<com.shy.common.entity.WxMpMaterialNews> result = new ArrayList<>();
            WxMpMaterialFileBatchGetResult wxMpMaterialFileBatchGetResult = mpService.getMaterialService().materialFileBatchGet(WxConsts.MaterialType.NEWS, (page - 1) * size, size);
            List<WxMpMaterialFileBatchGetResult.WxMaterialFileBatchGetNewsItem> items = wxMpMaterialFileBatchGetResult.getItems();
            for (WxMpMaterialFileBatchGetResult.WxMaterialFileBatchGetNewsItem item : items) {
                me.chanjar.weixin.mp.bean.material.WxMpMaterialNews materialNews = mpService.getMaterialService().materialNewsInfo(item.getMediaId());
                com.shy.common.entity.WxMpMaterialNews news = new com.shy.common.entity.WxMpMaterialNews();
                BeanUtils.copyProperties(materialNews, news);
                news.setMediaId(item.getMediaId());
                materialNews.getArticles().forEach(e -> e.setContent(null));
                result.add(news);
            }
            return result;
        } catch (WxErrorException e) {
            log.error("获取公众号发布记录失败：{}", e.getMessage());
            return new ArrayList<>();
        }
    }

    @Override
    public String getNewsByMediaId(String appId, String mediaId, String title) {
        WxOpenMpService mpService = wxOpenService.getWxOpenComponentService().getWxMpServiceByAppid(appId);
        try {
            WxMpDraftInfo draft = mpService.getDraftService().getDraft(mediaId);
            WxMpDraftArticles draftArticle = draft.getNewsItem().stream().filter(e -> e.getTitle().equals(title)).findFirst().orElse(null);
            return draftArticle == null ? null : draftArticle.getContent();
        } catch (WxErrorException e) {
            log.error("获取公众号草稿失败：{}", e.getMessage());
        }
        return null;
    }

    @Override
    public String addWebDomain(Integer shId, String webDomain) throws WxErrorException {
        TkChamber chamber = chamberService.findById(shId);
        WxOpenMaService maService = wxOpenService.getWxOpenComponentService().getWxMaServiceByAppid(chamber.getAppid());
        try {
            //尝试添加域名到开放平台业务域名中
            //授权的客户想要添加业务域名，需要第三方平台的业务域名中有这个域名
            wxOpenService.addWebDomain(chamber.getAppid(), webDomain.replace(",", ";"));
        } catch (WxErrorException e) {
            log.error("业务域名添加失败：{}", e.getMessage());
        }
        List<String> domainList = Arrays.stream(webDomain.split(",")).collect(Collectors.toList());
        return maService.setWebViewDomain("add", domainList);
    }

    @Override
    public WxMpMaterialUploadResult uploadImg(MultipartFile img, String appId) throws IOException, WxErrorException {
        WxMpMaterialService materialService = wxOpenService.getWxOpenComponentService().getWxMpServiceByAppid(appId).getMaterialService();
        String fileName = img.getOriginalFilename();
        String ext = fileName == null ? "jpg" : fileName.substring(fileName.lastIndexOf(".") + 1);
        File file = FileUtils.createTmpFile(img.getInputStream(), ext);
        WxMpMaterial material = new WxMpMaterial();
        material.setFile(file);
        material.setName(fileName);
        return materialService.materialFileUpload(WxConsts.MediaFileType.IMAGE, material);
    }

    @Override
    public Integer sendSingleTmpMsg(String mpAppId, String mpOpenId, String msg, String mpTemplateId) {
        if (mpTemplateId == null) {
            return -2;
        }
        WxMpTemplateMsgService templateMsgService = wxOpenService.getWxOpenComponentService().getWxMpServiceByAppid(mpAppId).getTemplateMsgService();
        WxMpTemplateMessage message = JSON.parseObject(msg, WxMpTemplateMessage.class);
        message.setToUser(mpOpenId);
        message.setTemplateId(mpTemplateId);
        try {
            templateMsgService.sendTemplateMsg(message);
            return 2;
        } catch (Exception e) {
            log.error("模板消息发送失败：{}", e.getMessage());
            return -2;
        }
    }

    @Override
    public String getMpTemplateId(String appId, String title) {
        WxMpTemplateMsgService templateMsgService = wxOpenService.getWxOpenComponentService().getWxMpServiceByAppid(appId).getTemplateMsgService();
        try {
            List<WxMpTemplate> templateList = templateMsgService.getAllPrivateTemplate();
            Optional<WxMpTemplate> template = templateList.stream().filter(e -> e.getTitle().equals(title)).findFirst();
            if (template.isPresent()) {
                WxMpTemplate wxMpTemplate = template.get();
                return wxMpTemplate.getTemplateId();
            }
        } catch (WxErrorException e) {
            log.error("获取模板消息模版失败，appId:{},msg:{}", appId, e.getMessage());
        }
        return null;
    }

    @Override
    public String getFastRegisterAuthUrl(Integer shId, String mpAppId, String host, Integer copyWxVerify) {
        Boolean copyWxVerifyBool = (copyWxVerify == null || copyWxVerify == 1);
        String redirectUri = host + "/superAdmin/api/auth/fastRegister/jump?shId=" + shId + "&mpAppId=" + mpAppId;
        WxOpenMpService mpService = wxOpenService.getWxOpenComponentService().getWxMpServiceByAppid(mpAppId);
        String url = mpService.getFastRegisterAuthUrl(redirectUri, copyWxVerifyBool);
        log.info("复用公众号快速注册小程序授权URL: {}", url);
        return url;
    }

    @Override
    public void fastRegisterByTicket(String ticket, Integer shId, String mpAppId) {
        try {
            WxOpenMpService mpService = wxOpenService.getWxOpenComponentService().getWxMpServiceByAppid(mpAppId);
            FastRegisterResult fastRegisterResult = mpService.fastRegister(ticket);
            String authorizationCode = fastRegisterResult.getAuthorizationCode();
            log.info("快速注册小程序成功: appid={}, isWxVerifySucc={}", fastRegisterResult.getAppId(), fastRegisterResult.getIsWxVerifySucc());
            WxOpenQueryAuthResult queryAuthResult = wxOpenService.getWxOpenComponentService().getQueryAuth(authorizationCode);
            String appId = queryAuthResult.getAuthorizationInfo().getAuthorizerAppid();
            TkChamber chamber = chamberService.findById(shId);
            try {
                WxOpenMaService wxMaService0 = wxOpenService.getWxOpenComponentService().getWxMaServiceByAppid(appId);
                WxFastMaSetNickameResult nickResult = wxMaService0.getBasicService().setNickname(chamber.getName(), null, null, null, null);
                log.info("设置小程序名称为[{}], 结果：errcode={}, errmsg={}, auditId={}", chamber.getName(), nickResult.getErrcode(), nickResult.getErrmsg(), nickResult.getAuditId());
            } catch (Exception e) {
                log.error("设置小程序名称异常", e);
            }
            WxOpenAuthorizerInfoResult authorizerInfo = wxOpenService.getWxOpenComponentService().getAuthorizerInfo(appId);
            log.info("=============快速注册的小程序：{}", authorizerInfo.getAuthorizerInfo().getNickName());
            finishMiniProgramSetup(appId, shId);
        } catch (WxErrorException e) {
            log.error(">>>>>>>>>>>>> fastRegisterByTicket 异常:", e);
            throw new RuntimeException("快速注册小程序失败: " + e.getMessage());
        }
    }

    /**
     * 小程序授权/注册后的统一收尾（由 jump 与 fastRegisterByTicket 调用）。
     */
    private void finishMiniProgramSetup(String appId, Integer shId) throws WxErrorException {
        applyPrivacySetting(appId);
        WxOpenMaService wxMaService = wxOpenService.getWxOpenComponentService().getWxMaServiceByAppid(appId);
        setMinaDomain(wxMaService);
        wxMaService.setWebViewDomain("set", defaultMiniProgramWebViewDomains());
        persistChamberMiniAppBinding(shId, appId);
    }

    /**
     * 调用微信隐私设置接口，失败仅打日志不中断后续域名配置。
     */
    private void applyPrivacySetting(String appId) {
        try {
            String res = wxOpenService.setPrivacySetting(appId);
            log.info("=================appId：{},隐私设置结果：{}", appId, res);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
    }

    /**
     * 小程序 web-view 业务域名固定列表（set 全量覆盖）。
     */
    private static List<String> defaultMiniProgramWebViewDomains() {
        List<String> webDomain = new ArrayList<>(3);
        webDomain.add("https://www.shanghuiyi.com");
        webDomain.add("https://www.zhipingtech.net");
        webDomain.add("https://wx.zhipingtech.net");
        webDomain.add("https://static.xiehuiyi.com");
        return webDomain;
    }

    @Override
    public String getMiniProgramAccountBasicInfoRaw(String appId) throws WxErrorException {
        WxOpenMaService maService = wxOpenService.getWxOpenComponentService().getWxMaServiceByAppid(appId);
        return maService.getAccountBasicInfo();
    }

    @Override
    public WxFastMaCheckNickameResult checkMiniProgramNickname(String appId, String nickName) throws WxErrorException {
        WxOpenMaService maService = wxOpenService.getWxOpenComponentService().getWxMaServiceByAppid(appId);
        return maService.getBasicService().checkWxVerifyNickname(nickName);
    }

    @Override
    public String uploadMiniProgramTempImage(String appId, MultipartFile file) throws IOException, WxErrorException {
        return uploadMiniProgramTempImageInternal(appId, file);
    }

    private String uploadMiniProgramTempImageInternal(String appId, MultipartFile file) throws IOException, WxErrorException {
        // 与 WxJava 约定一致：https://developers.weixin.qq.com/miniprogram/dev/server/API/kf-mgnt/kf-message/api_uploadtempmedia.html
        // 须走 uploadMedia(type, fileType, stream)：fileType 为不含点的后缀（如 png），SDK 内部再写临时文件并 multipart 上传。
        String ext = normalizeUploadFileTypeFromOriginalFilename(file.getOriginalFilename());
        if (StringUtils.isBlank(ext)) {
            throw new IllegalArgumentException("文件名缺少扩展名");
        }
        WxOpenMaService maService = wxOpenService.getWxOpenComponentService().getWxMaServiceByAppid(appId);
        WxMediaUploadResult ur = maService.getMediaService().uploadMedia("image", ext, file.getInputStream());
        return ur.getMediaId();
    }

    @Override
    public String uploadMiniProgramWxAuthMaterial(String appId, MultipartFile file) throws IOException, WxErrorException {
        WxOpenMaService maService = wxOpenService.getWxOpenComponentService().getWxMaServiceByAppid(appId);
        String accessToken = maService.getAccessToken();
        String url = String.format(UPLOAD_WX_AUTH_MATERIAL_URL, accessToken);
        String filename = StringUtils.defaultIfBlank(file.getOriginalFilename(), "material.jpg");
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("media", new ByteArrayResource(file.getBytes()) {
            @Override
            public String getFilename() {
                return filename;
            }
        });
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        HttpEntity<MultiValueMap<String, Object>> entity = new HttpEntity<>(body, headers);
        String res = restTemplate.postForObject(url, entity, String.class);
        if (StringUtils.isBlank(res)) {
            throw new WxErrorException(WxError.builder().errorCode(-1).errorMsg("微信返回空").build());
        }
        WxError wxError = WxError.fromJson(res);
        if (wxError.getErrorCode() != 0) {
            throw new WxErrorException(wxError);
        }
        String mediaId = JSON.parseObject(res).getString("mediaid");
        if (StringUtils.isBlank(mediaId)) {
            throw new WxErrorException(WxError.builder().errorCode(-1).errorMsg("微信未返回 mediaid").build());
        }
        return mediaId;
    }

    /**
     * 从 originalFilename 取最后一段扩展名，供微信 media/upload 的 fileType 参数使用（仅字母数字，小写，不含点）。
     * jpeg 归一为 jpg。文档列出的图片类型为 PNG/JPEG/JPG/GIF（BMP 未写入该条，传 bmp 可能被拒）。
     */
    private static String normalizeUploadFileTypeFromOriginalFilename(String originalFilename) {
        if (StringUtils.isBlank(originalFilename)) {
            return null;
        }
        String base = originalFilename.trim();
        int slash = Math.max(base.lastIndexOf('/'), base.lastIndexOf('\\'));
        if (slash >= 0 && slash < base.length() - 1) {
            base = base.substring(slash + 1);
        }
        int dot = base.lastIndexOf('.');
        if (dot < 0 || dot >= base.length() - 1) {
            return null;
        }
        String ext = base.substring(dot + 1).toLowerCase().trim();
        if (!ext.matches("[a-z0-9]{1,8}")) {
            return null;
        }
        if ("jpeg".equals(ext)) {
            return "jpg";
        }
        return ext;
    }

    @Override
    public JSONObject setMiniProgramHeadImage(String appId, String headImgMediaId, String x1, String y1, String x2, String y2) throws WxErrorException {
        if (StringUtils.isBlank(headImgMediaId)) {
            throw new IllegalArgumentException("缺少 head_img_media_id");
        }
        validateHeadImageCropCoord(x1, "x1");
        validateHeadImageCropCoord(y1, "y1");
        validateHeadImageCropCoord(x2, "x2");
        validateHeadImageCropCoord(y2, "y2");
        double dx1 = Double.parseDouble(x1.trim());
        double dy1 = Double.parseDouble(y1.trim());
        double dx2 = Double.parseDouble(x2.trim());
        double dy2 = Double.parseDouble(y2.trim());
        if (dx1 >= dx2 || dy1 >= dy2) {
            throw new IllegalArgumentException("裁剪坐标需满足 x1<x2 且 y1<y2");
        }
        String url = "https://api.weixin.qq.com/cgi-bin/account/modifyheadimage?access_token=%s";
        WxOpenMaService maService = wxOpenService.getWxOpenComponentService().getWxMaServiceByAppid(appId);
        String accessToken = maService.getAccessToken();
        JSONObject payload = new JSONObject();
        payload.put("head_img_media_id", headImgMediaId.trim());
        payload.put("x1", x1.trim());
        payload.put("y1", y1.trim());
        payload.put("x2", x2.trim());
        payload.put("y2", y2.trim());
        String res = wxOpenService.post(String.format(url, accessToken), payload.toJSONString());
        return JSON.parseObject(res);
    }

    /**
     * 与微信 modifysignature 文档一致：长度 4～120（按 Unicode 码点计）；
     * 注意事项「至少 4 个字的中文描述」按基本多文面汉字 U+4E00–U+9FFF 计数。
     */
    private static void validateMiniProgramSignature(String signature) {
        if (StringUtils.isBlank(signature)) {
            throw new IllegalArgumentException("请输入功能介绍");
        }
        String s = signature.trim();
        int codePoints = s.codePointCount(0, s.length());
        if (codePoints < 4 || codePoints > 120) {
            throw new IllegalArgumentException("功能介绍长度须为 4～120 个字符");
        }
        int cjk = 0;
        for (int i = 0; i < s.length(); ) {
            int cp = s.codePointAt(i);
            if (cp >= 19968 && cp <= 40959) {
                cjk++;
            }
            i += Character.charCount(cp);
        }
        if (cjk < 4) {
            throw new IllegalArgumentException("功能介绍须至少包含 4 个汉字");
        }
    }

    @Override
    public JSONObject setMiniProgramSignature(String appId, String signature) throws WxErrorException {
        validateMiniProgramSignature(signature);
        String sig = signature.trim();
        String url = "https://api.weixin.qq.com/cgi-bin/account/modifysignature?access_token=%s";
        WxOpenMaService maService = wxOpenService.getWxOpenComponentService().getWxMaServiceByAppid(appId);
        String accessToken = maService.getAccessToken();
        JSONObject payload = new JSONObject();
        payload.put("signature", sig);
        String res = wxOpenService.post(String.format(url, accessToken), payload.toJSONString());
        return JSON.parseObject(res);
    }

    /**
     * 微信 modifyheadimage：裁剪框坐标为 [0,1] 区间内的数值字符串
     */
    private static void validateHeadImageCropCoord(String v, String name) {
        if (StringUtils.isBlank(v)) {
            throw new IllegalArgumentException("缺少裁剪坐标 " + name);
        }
        double d;
        try {
            d = Double.parseDouble(v.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("裁剪坐标 " + name + " 格式无效");
        }
        if (d < 0 || d > 1) {
            throw new IllegalArgumentException("裁剪坐标 " + name + " 须在 [0,1] 内");
        }
    }

    @Override
    public WxFastMaSetNickameResult setMiniProgramNickname(String appId, String nickName, String idCardMediaId, String licenseMediaId, String namingOtherStuff1, String namingOtherStuff2) throws WxErrorException {
        WxOpenMaService maService = wxOpenService.getWxOpenComponentService().getWxMaServiceByAppid(appId);
        String idCard = StringUtils.isBlank(idCardMediaId) ? "" : idCardMediaId.trim();
        String license = StringUtils.isBlank(licenseMediaId) ? "" : licenseMediaId.trim();
        String n1 = StringUtils.isBlank(namingOtherStuff1) ? "" : namingOtherStuff1.trim();
        String n2 = StringUtils.isBlank(namingOtherStuff2) ? "" : namingOtherStuff2.trim();
        return maService.getBasicService().setNickname(nickName, idCard, license, n1, n2);
    }

    @Override
    public JSONObject queryMiniProgramNicknameAuditStatus(String appId, long auditId) throws WxErrorException {
        String url = "https://api.weixin.qq.com/wxa/api_wxa_querynickname?access_token=%s";
        WxOpenMaService maService = wxOpenService.getWxOpenComponentService().getWxMaServiceByAppid(appId);
        String accessToken = maService.getAccessToken();
        JSONObject payload = new JSONObject();
        payload.put("audit_id", auditId);
        String res = wxOpenService.post(String.format(url, accessToken), payload.toJSONString());
        return JSON.parseObject(res);
    }

    /**
     * principal_type：0 个人 1 企业 2 媒体 3 政府 4 其他组织（微信 getaccountbasicinfo）
     */
    @Override
    public Integer parsePrincipalTypeFromBasicInfoRaw(String basicInfoRaw) {
        if (StringUtils.isBlank(basicInfoRaw)) {
            return null;
        }
        JSONObject j = JSON.parseObject(basicInfoRaw);
        Integer ec = j.getInteger("errcode");
        if (ec != null && ec != 0) {
            return null;
        }
        return j.getInteger("principal_type");
    }

    /**
     * 微信文档：小程序首次认证 {@code wxa/sec/wxaauth}；打回重填后重新提审 {@code wxa/sec/reauth}（{@code auth_data.taskid} 必填）。
     * 请求体均为 {@code {"auth_data": { ... } }}。
     */
    @Override
    public JSONObject submitMiniProgramWxaAuth(String appId, JSONObject authData) throws WxErrorException {
        if (authData == null || authData.isEmpty()) {
            throw new IllegalArgumentException("缺少认证资料 auth_data");
        }
        // 无 taskid 时不向微信传 contact_info.mobile（首次认证）；打回重审须带 taskid
        if (StringUtils.isBlank(authData.getString("taskid"))) {
            JSONObject ci = authData.getJSONObject("contact_info");
            if (ci != null) {
                ci.remove("mobile");
            }
        }
        authData.remove("service_appid");
        Integer payType = authData.getInteger("pay_type");
        if (payType != null && payType == 1) {
            if (StringUtils.isBlank(WXA_AUTH_SERVICE_APPID)) {
                throw new IllegalArgumentException("支付方式为服务商预购包时缺少 service_appid：请在 WxOpenApiServiceImpl 配置 WXA_AUTH_SERVICE_APPID");
            }
            authData.put("service_appid", WXA_AUTH_SERVICE_APPID.trim());
        }
        boolean reauth = StringUtils.isNotBlank(authData.getString("taskid"));
        String path = reauth ? "https://api.weixin.qq.com/wxa/sec/reauth?access_token=%s" : "https://api.weixin.qq.com/wxa/sec/wxaauth?access_token=%s";
        WxOpenMaService maService = wxOpenService.getWxOpenComponentService().getWxMaServiceByAppid(appId);
        String accessToken = maService.getAccessToken();
        JSONObject body = new JSONObject();
        body.put("auth_data", authData);
        String res = wxOpenService.post(String.format(path, accessToken), body.toJSONString());
        return JSON.parseObject(res);
    }

    @Override
    public JSONObject queryMiniProgramWxaAuthProgress(String appId, String taskid) throws WxErrorException {
        if (StringUtils.isBlank(taskid)) {
            throw new IllegalArgumentException("缺少认证任务 taskid");
        }
        String url = "https://api.weixin.qq.com/wxa/sec/queryauth?access_token=%s";
        WxOpenMaService maService = wxOpenService.getWxOpenComponentService().getWxMaServiceByAppid(appId);
        String accessToken = maService.getAccessToken();
        JSONObject payload = new JSONObject();
        payload.put("taskid", taskid.trim());
        String res = wxOpenService.post(String.format(url, accessToken), payload.toJSONString());
        return JSON.parseObject(res);
    }

    /**
     * 回写商会小程序 appId，并刷新 zp_chamber_version 记录。
     */
    private void persistChamberMiniAppBinding(Integer shId, String appId) {
        TkChamber chamber = chamberService.findById(shId);
        if (chamber != null) {
            chamber.setAppid(appId);
            chamber.setUpdateTime(new Date());
            chamberService.updateById(chamber);
        }
        chamberMinaVersionService.addOrUpdateChamberVersion(shId, null, null, null);
    }

    public WxOpenApiServiceImpl(final WxOpenService wxOpenService, final WxOpenFansService wxOpenFansService, final ChamberMinaVersionService chamberMinaVersionService, final ChamberService chamberService, final WxMaterialClient wxMaterialClient, final RestTemplate restTemplate, final WxShareProperties wxShareProperties, final InfoClient infoClient, final RedisUtil redisUtil, final ZpOpenTesterMapper openTesterMapper) {
        this.wxOpenService = wxOpenService;
        this.wxOpenFansService = wxOpenFansService;
        this.chamberMinaVersionService = chamberMinaVersionService;
        this.chamberService = chamberService;
        this.wxMaterialClient = wxMaterialClient;
        this.restTemplate = restTemplate;
        this.wxShareProperties = wxShareProperties;
        this.infoClient = infoClient;
        this.redisUtil = redisUtil;
        this.openTesterMapper = openTesterMapper;
    }
}
