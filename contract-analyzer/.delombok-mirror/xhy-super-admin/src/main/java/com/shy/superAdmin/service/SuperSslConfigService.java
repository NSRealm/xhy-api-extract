package com.shy.superAdmin.service;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSON;
import com.shy.common.bo.WebDomainSiteBo;
import com.shy.common.client.InfoClient;
import com.shy.common.exception.BizException;
import com.shy.common.util.AssertUtils;
import com.shy.db.entity.TkChamber;
import com.shy.db.entity.XhyChamberOrder;
import com.shy.db.entity.XhyChamberOrderItem;
import com.shy.db.entity.XhyUser;
import com.shy.db.enums.GoodsEnum;
import com.shy.db.service.ChamberService;
import com.shy.db.service.OrderItemService;
import com.shy.db.service.OrderService;
import com.shy.db.service.QyWxBotMessageService;
import com.shy.db.service.UserService;
import com.shy.db.spi.order.SslConfigSpi;
import com.shy.superAdmin.xinchacha.SslConfigStatusEnum;
import com.shy.superAdmin.xinchacha.XinChaChaOpenApiClient;
import com.shy.superAdmin.xinchacha.XinChaChaProperties;
import com.shy.superAdmin.xinchacha.dto.XinChaChaCertificate;
import com.shy.superAdmin.xinchacha.dto.XinChaChaPageData;
import com.shy.superAdmin.xinchacha.dto.XinChaChaProduct;
import com.shy.superAdmin.xinchacha.dto.XinChaChaSubmitOrderReq;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
// import java.util.concurrent.CompletableFuture;
/**
 * SSL 证书一键配置：更新订单配置状态并提交信查查证书订单。
 */
@Service
public class SuperSslConfigService implements SslConfigSpi {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(SuperSslConfigService.class);
    @Resource
    private OrderService orderService;
    @Resource
    private OrderItemService orderItemService;
    @Resource
    private ChamberService chamberService;
    @Resource
    private UserService userService;
    @Resource
    private InfoClient infoClient;
    @Resource
    private XinChaChaOpenApiClient xinChaChaOpenApiClient;
    @Resource
    private XinChaChaProperties xinChaChaProperties;
    @Resource
    private NginxCosPublishService nginxCosPublishService;
    @Resource
    private QyWxBotMessageService qyWxBotMessageService;

    @Override
    public void configSslAfterPaid(Integer orderId) {
        // 购买后自动提交信查查暂关闭，改为超管在订单上手动「一键配置」
        // CompletableFuture.runAsync(() -> autoConfigSsl(orderId));
    }

    /*
    private void autoConfigSsl(Integer orderId) {
        try {
            XhyChamberOrder order = orderService.getById(orderId);
            if (order == null || findPurchasedSslGoods(order.getId()) == null) {
                return;
            }
            if (!Objects.equals(order.getPayStatus(), 1) || Objects.equals(order.getRefundStatus(), 1)) {
                return;
            }
            if (!SslConfigStatusEnum.canReconfig(order.getSslConfigStatus())) {
                log.info("SSL支付成功后跳过自动配置 orderId={} status={}", orderId, order.getSslConfigStatus());
                return;
            }
            configSsl(orderId);
        } catch (Exception e) {
            log.error("SSL支付成功后自动一键配置失败 orderId={}", orderId, e);
            safeNotify("【SSL自动配置失败】orderId=" + orderId + " err=" + e.getMessage());
        }
    }
    */
    /**
     * 支付成功后自动一键配置：失败只告警，不回滚支付结果，可再点「一键配置」重试。
     * 购买后自动提交暂关闭，整段保留便于恢复。
     */
    public Boolean configSsl(Integer orderId) {
        AssertUtils.notNull(orderId, "orderId");
        XhyChamberOrder order = orderService.getById(orderId);
        AssertUtils.error(order == null, "订单不存在！");
        AssertUtils.error(findPurchasedSslGoods(order.getId()) == null, "订单未购买 SSL 证书，无法配置");
        AssertUtils.error(!Objects.equals(order.getPayStatus(), 1), "订单未支付，无法配置");
        AssertUtils.error(Objects.equals(order.getRefundStatus(), 1), "已退款订单无法配置");
        AssertUtils.error(!SslConfigStatusEnum.canReconfig(order.getSslConfigStatus()), "证书正在配置中或已签发，请勿重复提交");
        XinChaChaSubmitOrderReq req = buildSubmitReq(order);
        log.info("SSL一键配置提交信查查 orderId={} shId={} req={}", order.getId(), order.getShId(), JSON.toJSONString(req));
        XhyChamberOrder configuring = new XhyChamberOrder();
        configuring.setId(order.getId());
        configuring.setSslConfigStatus(SslConfigStatusEnum.CONFIGURING.getStatus());
        orderService.updateOrder(configuring, false);
        try {
            String xinOrderId = String.valueOf(xinChaChaOpenApiClient.submitOrder(req)).trim();
            XhyChamberOrder update = new XhyChamberOrder();
            update.setId(order.getId());
            update.setSslXinOrderId(xinOrderId);
            orderService.updateOrder(update, false);
            log.info("SSL一键配置已提交信查查 orderId={} xinOrderId={}", order.getId(), xinOrderId);
            return true;
        } catch (Exception e) {
            XhyChamberOrder revert = new XhyChamberOrder();
            revert.setId(order.getId());
            revert.setSslConfigStatus(SslConfigStatusEnum.NOT_CONFIGURED.getStatus());
            orderService.updateOrder(revert, false);
            if (e instanceof BizException) {
                throw (BizException) e;
            }
            log.error("SSL一键配置提交信查查失败 orderId={}", order.getId(), e);
            throw new BizException("提交信查查证书订单失败");
        }
    }

    /**
     * 不重新申请，按已有信查查订单拉取证书并部署。
     */
    public Boolean redeploySsl(Integer orderId) {
        AssertUtils.notNull(orderId, "orderId");
        XhyChamberOrder order = orderService.getById(orderId);
        AssertUtils.error(order == null, "订单不存在！");
        AssertUtils.error(findPurchasedSslGoods(order.getId()) == null, "订单未购买 SSL 证书，无法部署");
        AssertUtils.error(!Objects.equals(order.getPayStatus(), 1), "订单未支付，无法部署");
        AssertUtils.error(Objects.equals(order.getRefundStatus(), 1), "已退款订单无法部署");
        AssertUtils.notBlank(order.getSslXinOrderId(), "尚未提交信查查订单，无法重新部署");
        AssertUtils.error(SslConfigStatusEnum.ORDER_REJECTED.match(order.getSslConfigStatus()) || SslConfigStatusEnum.CERT_CANCELLED.match(order.getSslConfigStatus()), "订单已驳回或证书已撤销，无法部署");
        String xinId = order.getSslXinOrderId().trim();
        XinChaChaCertificate certificate = fetchCertificate(xinId);
        String cert = certificate == null ? null : certificate.getCert();
        String certKey = certificate == null ? null : certificate.getCertKey();
        AssertUtils.error(StringUtils.isAnyBlank(cert, certKey), "未查询到证书内容，可能尚未签发");
        deployCertificate(order, cert, certKey);
        log.info("SSL重新部署完成 orderId={} xinOrderId={}", order.getId(), xinId);
        return true;
    }

    /**
     * 将证书上传并部署到协会主站。
     */
    public void deployCertificate(XhyChamberOrder order, String cert, String certKey) {
        AssertUtils.error(order == null || order.getShId() == null, "协会信息缺失，无法部署 SSL");
        AssertUtils.error(StringUtils.isAnyBlank(cert, certKey), "证书内容或私钥为空");
        WebDomainSiteBo site = resolveMainSite(order.getShId());
        AssertUtils.error(site == null || StringUtils.isBlank(site.getDomain()) || site.getId() == null, "协会未配置官网域名或站点，无法部署 SSL");
        nginxCosPublishService.publishHttps(site.getDomain(), site.getDomainSource(), cert.getBytes(StandardCharsets.UTF_8), certKey.getBytes(StandardCharsets.UTF_8));
        markConfigured(order.getId());
    }

    /**
     * 证书自动更新：按域名写 COS，不查本地订单。
     * 域名已在分组清单中则更新该分组；否则用站点的域名来源决定分组。
     *
     * @return 更新失败的主域名
     */
    public List<String> updateCertificatesByDomains(List<String> domains, String cert, String certKey) {
        AssertUtils.error(StringUtils.isAnyBlank(cert, certKey), "证书内容或私钥为空");
        List<String> apexes = toApexDomains(domains);
        AssertUtils.error(apexes.isEmpty(), "证书域名为空");
        byte[] crt = cert.getBytes(StandardCharsets.UTF_8);
        byte[] key = certKey.getBytes(StandardCharsets.UTF_8);
        List<String> failed = new ArrayList<>();
        for (String apex : apexes) {
            try {
                updateOneDomain(apex, crt, key);
            } catch (Exception e) {
                log.error("按域名更新证书失败 domain={}", apex, e);
                failed.add(apex);
            }
        }
        return failed;
    }

    private void updateOneDomain(String apex, byte[] crt, byte[] key) {
        if (nginxCosPublishService.findGroup(apex) != null) {
            nginxCosPublishService.updateHttpsByDomain(apex, crt, key);
            return;
        }
        WebDomainSiteBo site = findSiteByDomain(apex);
        if (site == null || StringUtils.isBlank(site.getDomainSource())) {
            throw new BizException("未找到域名对应的服务器：" + apex);
        }
        nginxCosPublishService.publishHttps(apex, site.getDomainSource(), crt, key);
    }

    private WebDomainSiteBo findSiteByDomain(String apex) {
        try {
            WebDomainSiteBo site = infoClient.getByDomain(apex);
            if (site != null && StringUtils.isNotBlank(site.getDomainSource())) {
                return site;
            }
        } catch (Exception e) {
            log.warn("按域名查询站点失败 domain={}", apex, e);
        }
        try {
            return infoClient.getByDomain("www." + apex);
        } catch (Exception e) {
            log.warn("按 www 域名查询站点失败 domain={}", apex, e);
            return null;
        }
    }

    private List<String> toApexDomains(List<String> domains) {
        LinkedHashSet<String> apexes = new LinkedHashSet<>();
        if (domains == null) {
            return new ArrayList<>();
        }
        for (String raw : domains) {
            if (StringUtils.isBlank(raw)) {
                continue;
            }
            String domain = raw.trim().toLowerCase(Locale.ROOT);
            domain = domain.replaceFirst("^https?://", "");
            if (domain.startsWith("*.")) {
                domain = domain.substring(2);
            }
            if (domain.startsWith("www.")) {
                domain = domain.substring(4);
            }
            if (StringUtils.isNotBlank(domain)) {
                apexes.add(domain);
            }
        }
        return new ArrayList<>(apexes);
    }

    public void markConfigured(Integer orderId) {
        if (orderId == null) {
            return;
        }
        XhyChamberOrder update = new XhyChamberOrder();
        update.setId(orderId);
        update.setSslConfigStatus(SslConfigStatusEnum.CONFIGURED.getStatus());
        orderService.updateOrder(update, false);
        log.info("SSL配置状态已更新为已部署 orderId={}", orderId);
    }

    private XinChaChaSubmitOrderReq buildSubmitReq(XhyChamberOrder order) {
        GoodsEnum goods = resolveSslGoods(order);
        TkChamber chamber = chamberService.findById(order.getShId());
        AssertUtils.error(chamber == null, "未找到协会信息");
        XinChaChaProduct product = matchProduct(goods);
        XhyUser optUser = order.getAdminId() == null ? null : userService.getById(order.getAdminId());
        XinChaChaSubmitOrderReq req = new XinChaChaSubmitOrderReq();
        req.setProductId(product.getProductId());
        req.setLevel2("xcc");
        req.setEncryptMethod(StringUtils.defaultIfBlank(xinChaChaProperties.getEncryptMethod(), "RSA"));
        req.setDomains(buildDomainList(resolveDomain(order.getShId()), goods.isSslWildcard()));
        // Nacos 里旧的 verification-method=TXT 会覆盖代码默认值，一键配置固定走文件校验
        req.setVerificationMethod("FILE");
        String verificationEmail = StringUtils.defaultIfBlank(xinChaChaProperties.getEmail(), "zhaoli@xiehuiyi.com").trim();
        AssertUtils.notBlank(verificationEmail, "Nacos 配置 xinchacha.openapi.email");
        String autoSslAccount = xinChaChaProperties.isAutoSslAccountUseEmail() ? verificationEmail : StringUtils.trimToEmpty(xinChaChaProperties.getAutoSslAccount());
        req.setAutoSslAccount(autoSslAccount);
        AssertUtils.notBlank(req.getAutoSslAccount(), "Nacos 配置 xinchacha.openapi.auto-ssl-account");
        req.setCompanyName(StringUtils.trimToEmpty(xinChaChaProperties.getCompanyName()));
        AssertUtils.notBlank(req.getCompanyName(), "Nacos 配置 xinchacha.openapi.company-name");
        fillApplicant(req, optUser);
        req.setCountry(StringUtils.defaultIfBlank(xinChaChaProperties.getCountry(), "中国"));
        req.setProvince(StringUtils.trimToEmpty(xinChaChaProperties.getProvince()));
        req.setCity(StringUtils.trimToEmpty(xinChaChaProperties.getCity()));
        AssertUtils.notBlank(req.getProvince(), "Nacos 配置 xinchacha.openapi.province");
        AssertUtils.notBlank(req.getCity(), "Nacos 配置 xinchacha.openapi.city");
        req.setCompanyTel(resolveCompanyTel(optUser));
        req.setEmail(verificationEmail);
        req.setApplyEmail(verificationEmail);
        if (goods.isSslOv()) {
            fillOvFields(req);
        }
        return req;
    }

    /**
     * OV 证书固定材料从 Nacos 读取。
     */
    private void fillOvFields(XinChaChaSubmitOrderReq req) {
        req.setApplyIdCardNo(StringUtils.trimToEmpty(xinChaChaProperties.getApplyIdCardNo()));
        req.setIdCardFile(StringUtils.trimToEmpty(xinChaChaProperties.getIdCardFrontFile()));
        req.setIdCardBackFile(StringUtils.trimToEmpty(xinChaChaProperties.getIdCardBackFile()));
        req.setBusinessLicenseFile(StringUtils.trimToEmpty(xinChaChaProperties.getBusinessLicenseFile()));
        AssertUtils.notBlank(req.getApplyIdCardNo(), "Nacos 配置 xinchacha.openapi.apply-id-card-no");
        AssertUtils.notBlank(req.getIdCardFile(), "Nacos 配置 xinchacha.openapi.id-card-front-file");
        AssertUtils.notBlank(req.getIdCardBackFile(), "Nacos 配置 xinchacha.openapi.id-card-back-file");
        AssertUtils.notBlank(req.getBusinessLicenseFile(), "Nacos 配置 xinchacha.openapi.business-license-file");
        if (StringUtils.isNotBlank(xinChaChaProperties.getAuthorizationDocumentFile())) {
            req.setAuthorizationDocumentFile(xinChaChaProperties.getAuthorizationDocumentFile().trim());
            req.setAuthorizationName(StringUtils.trimToEmpty(xinChaChaProperties.getAuthorizationName()));
            req.setAuthorizationDate(StringUtils.trimToEmpty(xinChaChaProperties.getAuthorizationDate()));
            req.setAuthorizationPosition(StringUtils.trimToEmpty(xinChaChaProperties.getAuthorizationPosition()));
            AssertUtils.notBlank(req.getAuthorizationName(), "Nacos 配置 xinchacha.openapi.authorization-name");
            AssertUtils.notBlank(req.getAuthorizationDate(), "Nacos 配置 xinchacha.openapi.authorization-date");
            AssertUtils.notBlank(req.getAuthorizationPosition(), "Nacos 配置 xinchacha.openapi.authorization-position");
        }
    }

    /**
     * 是否购买证书只看订单明细：xhy_chamber_order_item 中存在证书相关 goodsId 才算已购买。
     * 订单头 orderType 取的是第一件商品类型，混合订单不能据此判断。
     */
    private GoodsEnum findPurchasedSslGoods(Integer orderId) {
        if (orderId == null) {
            return null;
        }
        List<XhyChamberOrderItem> items = orderItemService.listByOrderId(orderId);
        if (CollUtil.isEmpty(items)) {
            return null;
        }
        for (XhyChamberOrderItem item : items) {
            if (item == null || !GoodsEnum.isSslGoods(item.getGoodsId())) {
                continue;
            }
            return GoodsEnum.getGoodsInfoWithNoException(item.getGoodsId());
        }
        return null;
    }

    /**
     * 用订单明细里的 SSL 商品决定证书规格。
     */
    private GoodsEnum resolveSslGoods(XhyChamberOrder order) {
        GoodsEnum goods = findPurchasedSslGoods(order.getId());
        if (goods == null) {
            throw new BizException("未找到 SSL 证书商品");
        }
        return goods;
    }

    private String resolveDomain(Integer shId) {
        WebDomainSiteBo main = resolveMainSite(shId);
        AssertUtils.error(main == null || StringUtils.isBlank(main.getDomain()), "协会未配置官网域名，无法提交证书订单");
        return normalizeDomain(main.getDomain());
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
            log.warn("查询协会主站点失败 shId={}", shId, e);
        }
        try {
            Map<Integer, List<WebDomainSiteBo>> siteMap = infoClient.getSiteByShIds(Collections.singletonList(shId));
            List<WebDomainSiteBo> sites = siteMap == null ? null : siteMap.get(shId);
            if (CollUtil.isNotEmpty(sites)) {
                return sites.stream().filter(s -> Boolean.TRUE.equals(s.getMainSite())).findFirst().orElse(sites.get(0));
            }
        } catch (Exception e) {
            log.warn("查询协会站点失败 shId={}", shId, e);
        }
        return null;
    }

    private XinChaChaCertificate fetchCertificate(String xinId) {
        Integer certificateId = parseCertificateId(xinId);
        if (certificateId != null) {
            try {
                return xinChaChaOpenApiClient.getCertificate(certificateId, null);
            } catch (Exception e) {
                log.warn("按 certificateId 查询证书失败 certificateId={}", certificateId, e);
            }
        }
        try {
            return xinChaChaOpenApiClient.getCertificate(null, xinId);
        } catch (Exception e) {
            log.warn("按 orderId 查询证书失败 orderId={}", xinId, e);
            return null;
        }
    }

    private Integer parseCertificateId(String xinId) {
        if (StringUtils.isBlank(xinId) || !StringUtils.isNumeric(xinId)) {
            return null;
        }
        try {
            return Integer.valueOf(xinId);
        } catch (NumberFormatException e) {
            return null;
        }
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
        AssertUtils.notBlank(domain, "官网域名");
        return domain;
    }

    /**
     * 单域名证书同时提交 www 与裸域，对齐信查查人工录入；通配符仍只提交 *.apex。
     */
    private List<String> buildDomainList(String domain, boolean wildcard) {
        if (wildcard) {
            return Collections.singletonList(toWildcardDomain(domain));
        }
        String host = normalizeDomain(domain);
        String apex = host.startsWith("www.") ? host.substring(4) : host;
        LinkedHashSet<String> domains = new LinkedHashSet<>();
        domains.add("www." + apex);
        domains.add(apex);
        return new ArrayList<>(domains);
    }

    private String toWildcardDomain(String domain) {
        if (domain.startsWith("*.")) {
            return domain;
        }
        String host = domain;
        if (host.startsWith("www.")) {
            host = host.substring(4);
        } else {
            int firstDot = host.indexOf('.');
            int lastDot = host.lastIndexOf('.');
            if (firstDot > 0 && firstDot < lastDot) {
                host = host.substring(firstDot + 1);
            }
        }
        return "*." + host;
    }

    private XinChaChaProduct matchProduct(GoodsEnum goods) {
        XinChaChaPageData<XinChaChaProduct> page = xinChaChaOpenApiClient.getProduct(1, 50);
        List<XinChaChaProduct> records = page == null ? null : page.getRecords();
        AssertUtils.error(CollUtil.isEmpty(records), "未获取到信查查证书产品");
        boolean wildcard = goods.isSslWildcard();
        boolean ov = goods.isSslOv();
        int year = goods.getSslProductYear();
        log.info("SSL产品匹配 goodsId={} goodsName={} ov={} wildcard={} year={}", goods.getGoodsId(), goods.getGoodsName(), ov, wildcard, year);
        for (XinChaChaProduct product : records) {
            if (product == null || StringUtils.isBlank(product.getProductName())) {
                continue;
            }
            String name = product.getProductName();
            boolean nameOv = name.contains("OV");
            boolean nameDv = name.contains("DV");
            boolean nameWildcard = name.contains("通配符");
            if (ov != nameOv) {
                continue;
            }
            if (!ov && !nameDv) {
                continue;
            }
            if (wildcard != nameWildcard) {
                continue;
            }
            if (product.getProductYear() != null && !product.getProductYear().equals(year)) {
                continue;
            }
            log.info("SSL产品匹配成功 productId={} productName={} productYear={}", product.getProductId(), product.getProductName(), product.getProductYear());
            return product;
        }
        throw new BizException("未找到匹配的信查查证书产品：" + goods.getGoodsName());
    }

    private void fillApplicant(XinChaChaSubmitOrderReq req, XhyUser optUser) {
        String firstName = StringUtils.trimToEmpty(xinChaChaProperties.getApplyFirstName());
        String lastName = StringUtils.trimToEmpty(xinChaChaProperties.getApplyLastName());
        if (StringUtils.isNotBlank(firstName) && StringUtils.isNotBlank(lastName)) {
            req.setApplyFirstName(firstName);
            req.setApplyLastName(lastName);
            return;
        }
        String username = optUser == null ? "" : StringUtils.trimToEmpty(optUser.getUsername());
        AssertUtils.error(username.length() < 2, "请在 Nacos 配置信查查申请人姓名，或保证订单操作人姓名不少于 2 个字");
        req.setApplyFirstName(username.substring(0, 1));
        req.setApplyLastName(username.substring(1));
    }

    private String resolveCompanyTel(XhyUser optUser) {
        if (StringUtils.isNotBlank(xinChaChaProperties.getCompanyTel())) {
            return xinChaChaProperties.getCompanyTel().trim();
        }
        if (optUser != null && StringUtils.isNotBlank(optUser.getMobile())) {
            return optUser.getMobile().trim();
        }
        throw new BizException("请在 Nacos 配置信查查申请单位电话 xinchacha.openapi.company-tel");
    }

    private void safeNotify(String content) {
        try {
            qyWxBotMessageService.sendText(escapeForWxJson(content));
        } catch (Exception e) {
            log.error("企业微信机器人通知失败 content={}", content, e);
        }
    }

    private String escapeForWxJson(String content) {
        if (content == null) {
            return "";
        }
        return content.replace("\\", "\\\\").replace("\"", "\\\"").replace("\r", "").replace("\n", "\\n").replace("\t", "\\t");
    }
}
