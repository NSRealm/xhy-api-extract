package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.shy.common.bo.WebDomainSiteBo;
import com.shy.common.client.InfoClient;
import com.shy.common.dto.MyMenuConfigJson;
import com.shy.common.enums.ChamberTypeEnum;
import com.shy.common.process.ProcessNodeBo;
import com.shy.common.process.enums.ProcessNodeTypeEnum;
import com.shy.common.vo.CategoryVo;
import com.shy.db.entity.*;
import com.shy.db.enums.MemberTypeEnum;
import com.shy.db.enums.SetupAcceptanceCategoryEnum;
import com.shy.db.enums.SetupAcceptanceItemEnum;
import com.shy.db.enums.SetupAcceptanceStatusEnum;
import com.shy.db.service.*;
import com.shy.db.vo.setupAcceptance.*;
import me.chanjar.weixin.common.error.WxErrorException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ChamberSetupAcceptanceServiceImpl implements ChamberSetupAcceptanceService {

    private static final int SITE_MIGRATION_ARTICLE_THRESHOLD = 20;
    private static final int ICP_FILED_STATUS = 6;

    private static final List<String> REQUIRED_MINE_MENU_NAMES = Arrays.asList(
            "我的会员", "我的发票", "联系我们", "我的参与", "我的单位", "我的订单", "我的证书");

    @Autowired
    private ChamberService chamberService;
    @Autowired
    private ChamberConfigService chamberConfigService;
    @Autowired
    private FormService formService;
    @Autowired
    private ProcessTemplateService processTemplateService;
    @Autowired
    private JobService jobService;
    @Autowired
    private MemberService memberService;
    @Autowired
    private AdminService adminService;
    @Autowired
    private OrganizationService organizationService;
    @Autowired
    private PayMchService payMchService;
    @Autowired
    private UserApplyConfigService userApplyConfigService;
    @Autowired
    private InfoClient infoClient;
    @Autowired
    private ChamberMinaVersionService chamberMinaVersionService;
    @Autowired
    private WxOpenService wxOpenService;
    @Autowired
    private WxOpenApiService wxOpenApiService;

    @Override
    public ChamberSetupAcceptanceResultVo getAcceptanceCheckResult(Integer shId) {
        TkChamber chamber = chamberService.findById(shId);
        if (chamber == null) {
            throw new ValidateException("协会不存在");
        }
        AcceptanceContext ctx = loadContext(shId, chamber);
        List<ChamberSetupAcceptanceItemVo> allItems = new ArrayList<>();
        for (SetupAcceptanceItemEnum itemEnum : SetupAcceptanceItemEnum.values()) {
            allItems.add(checkItem(itemEnum, ctx));
        }
        ChamberSetupAcceptanceResultVo result = new ChamberSetupAcceptanceResultVo();
        result.setShId(shId);
        result.setChamberName(chamber.getName());
        result.setChamberType(chamber.getChamberType());
        result.setProcessFlows(buildProcessFlows(ctx));
        assembleSummaryAndCategories(result, allItems);
        return result;
    }

    private AcceptanceContext loadContext(Integer shId, TkChamber chamber) {
        AcceptanceContext ctx = new AcceptanceContext();
        ctx.chamber = chamber;
        ctx.globalConfig = chamberConfigService.getGlobalConfig(shId);
        ctx.minaStyleConfig = chamberConfigService.getMinaStyleConfig(shId);
        ctx.formConfig = formService.getGlobalFormConfig(shId);
        ctx.processConfig = processTemplateService.getProcessConfig(shId);
        ctx.jobs = jobService.findByShId(shId, null, null);
        ctx.adminList = adminService.getAdminList(shId, 1);
        List<TkPayMch> payMch = payMchService.getByShId(shId);
        ctx.payMchList = payMch != null ? payMch : Collections.emptyList();
        ctx.applyDescribe = userApplyConfigService.getApplyDescribeByShId(shId);
        ctx.memberCountMap = memberService.countMemberByType(Collections.singletonList(shId))
                .getOrDefault(shId, Collections.emptyMap());
        ctx.personalMemberCount = ctx.memberCountMap.getOrDefault(MemberTypeEnum.PERSONAL.getMemberType(), 0);
        ctx.companyMemberCount = ctx.memberCountMap.getOrDefault(MemberTypeEnum.COMPANY.getMemberType(), 0);
        ctx.totalMemberCount = memberService.getMemberCount(shId, false);
        ctx.mainSite = resolveMainSite(shId);
        ctx.minaVersion = chamberMinaVersionService.getChamberVersion(shId);
        try {
            Integer articleCount = infoClient.countArticleByShId(shId);
            ctx.articleCount = articleCount != null ? articleCount : 0;
        } catch (Exception e) {
            ctx.articleCountLookupFailed = true;
        }
        try {
            List<CategoryVo> categoryTree = infoClient.getCategoryTree(shId);
            ctx.categoryCount = countCategoryNodes(categoryTree);
        } catch (Exception e) {
            ctx.categoryLookupFailed = true;
        }
        try {
            List<TkOrganization> orgList = organizationService.getList(shId, 0, null, false);
            ctx.organizations = orgList != null ? orgList : Collections.emptyList();
        } catch (Exception e) {
            ctx.organizations = Collections.emptyList();
        }
        return ctx;
    }

    private WebDomainSiteBo resolveMainSite(Integer shId) {
        try {
            WebDomainSiteBo main = infoClient.getMainSiteByShId(shId);
            if (main != null && StringUtils.isNotBlank(main.getDomain())) {
                return main;
            }
            Map<Integer, List<WebDomainSiteBo>> siteMap = infoClient.getSiteByShIds(Collections.singletonList(shId));
            List<WebDomainSiteBo> sites = siteMap != null ? siteMap.get(shId) : null;
            if (CollUtil.isEmpty(sites)) {
                return null;
            }
            return sites.stream()
                    .filter(s -> Boolean.TRUE.equals(s.getMainSite()))
                    .findFirst()
                    .orElse(sites.get(0));
        } catch (Exception e) {
            return null;
        }
    }

    private int countCategoryNodes(List<CategoryVo> tree) {
        if (CollUtil.isEmpty(tree)) {
            return 0;
        }
        int count = tree.size();
        for (CategoryVo node : tree) {
            if (CollUtil.isNotEmpty(node.getList())) {
                count += countCategoryNodes(node.getList());
            }
        }
        return count;
    }

    private ChamberSetupAcceptanceItemVo checkItem(SetupAcceptanceItemEnum itemEnum, AcceptanceContext ctx) {
        ChamberSetupAcceptanceItemVo item = newItem(itemEnum);
        switch (itemEnum) {
            case SITE_DATA_MIGRATION:
                checkSiteDataMigration(item, ctx);
                break;
            case DOMAIN_TRANSFER:
                checkDomainTransfer(item, ctx);
                break;
            case SSL_CERT:
                checkSslCert(item, ctx);
                break;
            case SITE_PAGE_CONFIG:
                markManual(item);
                break;
            case SITE_CATEGORY:
                checkSiteCategory(item, ctx);
                break;
            case BAIDU_STAT:
                checkBaiduStat(item, ctx);
                break;
            case MINA_REGISTER_FILING:
                checkMinaRegisterFiling(item, ctx);
                break;
            case WX_PAY:
                checkWxPay(item, ctx);
                break;
            case MINA_MINE_PAGE:
                checkMinaMinePage(item, ctx);
                break;
            case MINA_GZH_AUTH:
                checkMinaGzhAuth(item, ctx);
                break;
            case GZH_MENU:
                markManual(item);
                break;
            case BASIC_INFO:
                checkBasicInfo(item, ctx);
                break;
            case ADMIN_ACCOUNT:
                checkAdminAccount(item, ctx);
                break;
            case MEMBER_LEVEL_FEE:
                checkMemberLevelFee(item, ctx);
                break;
            case OFFER_JOB:
                checkOfferJob(item, ctx);
                break;
            case FIELD_CONFIG:
                checkFieldConfig(item, ctx);
                break;
            case PERSONAL_MEMBER_APPLY_CONFIG:
                checkPersonalMemberApplyConfig(item, ctx);
                break;
            case COMPANY_MEMBER_APPLY_CONFIG:
                checkCompanyMemberApplyConfig(item, ctx);
                break;
            case OFFER_APPLY_CONFIG:
                checkOfferApplyConfig(item, ctx);
                break;
            case OFFER_APPLY_ACCESS_TYPE:
                checkOfferApplyAccessType(item, ctx);
                break;
            case FEE_MODE:
                checkFeeMode(item, ctx);
                break;
            case ORG_STRUCTURE:
                checkOrgStructure(item, ctx);
                break;
            case COUNCIL_CONFIG:
                checkCouncilConfig(item, ctx);
                break;
            case PROCESS_CONFIG:
                checkProcessConfig(item, ctx);
                break;
            case MEMBER_CERT_NO:
                checkMemberCertNo(item, ctx);
                break;
            case MEMBER_DATA_IMPORT:
                checkMemberDataImport(item, ctx);
                break;
            case MEMBER_TYPE_EXIST:
                checkMemberTypeExist(item, ctx);
                break;
            default:
                markManual(item);
                break;
        }
        return item;
    }

    private ChamberSetupAcceptanceItemVo newItem(SetupAcceptanceItemEnum itemEnum) {
        ChamberSetupAcceptanceItemVo item = new ChamberSetupAcceptanceItemVo();
        item.setItemCode(itemEnum.getCode());
        item.setItemName(itemEnum.getItemName());
        item.setNote(itemEnum.getNote());
        return item;
    }

    private void markManual(ChamberSetupAcceptanceItemVo item) {
        item.setStatus(SetupAcceptanceStatusEnum.MANUAL.getCode());
        item.setMessage("需人工验收");
    }

    private void markConfigured(ChamberSetupAcceptanceItemVo item, String message) {
        item.setStatus(SetupAcceptanceStatusEnum.CONFIGURED.getCode());
        item.setMessage(message);
    }

    private void markNotConfigured(ChamberSetupAcceptanceItemVo item, String message) {
        item.setStatus(SetupAcceptanceStatusEnum.NOT_CONFIGURED.getCode());
        item.setMessage(message);
    }

    private void checkSiteDataMigration(ChamberSetupAcceptanceItemVo item, AcceptanceContext ctx) {
        if (ctx.articleCountLookupFailed) {
            item.setStatus(SetupAcceptanceStatusEnum.WARN.getCode());
            item.setMessage("无法查询文章数量，请人工确认原网站数据迁移情况");
            return;
        }
        Map<String, Object> detail = new LinkedHashMap<>();
        detail.put("articleCount", ctx.articleCount);
        detail.put("threshold", SITE_MIGRATION_ARTICLE_THRESHOLD);
        item.setDetail(detail);
        if (ctx.articleCount > SITE_MIGRATION_ARTICLE_THRESHOLD) {
            item.setStatus(SetupAcceptanceStatusEnum.PASS.getCode());
            item.setMessage("原网站数据已迁移（文章数 " + ctx.articleCount + " 篇，大于 "
                    + SITE_MIGRATION_ARTICLE_THRESHOLD + " 篇）");
        } else {
            item.setStatus(SetupAcceptanceStatusEnum.WARN.getCode());
            item.setMessage("文章数 " + ctx.articleCount + " 篇，未超过 "
                    + SITE_MIGRATION_ARTICLE_THRESHOLD + " 篇，原网站数据迁移可能未完成");
        }
    }

    private void checkDomainTransfer(ChamberSetupAcceptanceItemVo item, AcceptanceContext ctx) {
        if (ctx.mainSite == null || StringUtils.isBlank(ctx.mainSite.getDomain())) {
            item.setStatus(SetupAcceptanceStatusEnum.WARN.getCode());
            item.setMessage("未配置官网域名，请人工确认域名是否需要转移");
            return;
        }
        Map<String, Object> detail = new LinkedHashMap<>();
        detail.put("domain", ctx.mainSite.getDomain());
        detail.put("domainSource", ctx.mainSite.getDomainSource());
        item.setDetail(detail);
        if (StringUtils.isBlank(ctx.mainSite.getDomainSource())) {
            item.setStatus(SetupAcceptanceStatusEnum.WARN.getCode());
            item.setMessage("官网未填写域名来源，请人工确认域名是否需要转移");
            return;
        }
        if (isAliyunOrTencentSource(ctx.mainSite.getDomainSource())) {
            item.setStatus(SetupAcceptanceStatusEnum.WARN.getCode());
            item.setMessage("域名来源为" + ctx.mainSite.getDomainSource() + "，需要转移");
        } else {
            item.setStatus(SetupAcceptanceStatusEnum.PASS.getCode());
            item.setMessage("域名来源为" + ctx.mainSite.getDomainSource() + "，无需转移");
        }
    }

    private boolean isAliyunOrTencentSource(String domainSource) {
        if (StringUtils.isBlank(domainSource)) {
            return false;
        }
        String source = domainSource.toLowerCase(Locale.ROOT);
        return source.contains("阿里") || source.contains("腾讯");
    }

    private void checkSslCert(ChamberSetupAcceptanceItemVo item, AcceptanceContext ctx) {
        if (ctx.mainSite == null) {
            item.setStatus(SetupAcceptanceStatusEnum.WARN.getCode());
            item.setMessage("未配置官网站点，无法检查 SSL");
            return;
        }
        boolean httpsOn = ctx.mainSite.getOpenHttps() != null && ctx.mainSite.getOpenHttps() == 1;
        Date expire = ctx.mainSite.getSslExpireTime();
        if (!httpsOn) {
            item.setStatus(SetupAcceptanceStatusEnum.FAIL.getCode());
            item.setMessage("官网 HTTPS 未开启");
            return;
        }
        if (expire != null && expire.before(new Date())) {
            item.setStatus(SetupAcceptanceStatusEnum.WARN.getCode());
            item.setMessage("HTTPS 已开启但证书已过期，请更新证书");
            return;
        }
        item.setStatus(SetupAcceptanceStatusEnum.PASS.getCode());
        item.setMessage("HTTPS 已开启" + (expire != null ? "，证书有效期至 " + expire : ""));
    }

    private void checkSiteCategory(ChamberSetupAcceptanceItemVo item, AcceptanceContext ctx) {
        if (ctx.categoryLookupFailed) {
            item.setStatus(SetupAcceptanceStatusEnum.WARN.getCode());
            item.setMessage("无法查询网站栏目，请人工确认");
            return;
        }
        if (ctx.categoryCount > 0) {
            item.setStatus(SetupAcceptanceStatusEnum.PASS.getCode());
            item.setMessage("已创建 " + ctx.categoryCount + " 个网站栏目");
        } else {
            item.setStatus(SetupAcceptanceStatusEnum.FAIL.getCode());
            item.setMessage("未创建网站栏目");
        }
    }

    private void checkBaiduStat(ChamberSetupAcceptanceItemVo item, AcceptanceContext ctx) {
        if (ctx.mainSite != null && StringUtils.isNotBlank(ctx.mainSite.getBdStatCode())) {
            item.setStatus(SetupAcceptanceStatusEnum.PASS.getCode());
            item.setMessage("已配置百度统计码");
        } else if (ctx.mainSite != null && StringUtils.isNotBlank(ctx.mainSite.getDomain())) {
            item.setStatus(SetupAcceptanceStatusEnum.WARN.getCode());
            item.setMessage("已配置官网域名但未配置百度统计码，有网站建议提醒客户");
        } else {
            item.setStatus(SetupAcceptanceStatusEnum.WARN.getCode());
            item.setMessage("未配置官网或未配置百度统计，请人工确认");
        }
    }

    private void checkMinaRegisterFiling(ChamberSetupAcceptanceItemVo item, AcceptanceContext ctx) {
        if (StringUtils.isBlank(ctx.chamber.getAppid())) {
            item.setStatus(SetupAcceptanceStatusEnum.FAIL.getCode());
            item.setMessage("未配置小程序 appid");
            return;
        }
        boolean registered = resolveMinaRegistered(ctx);
        boolean filed = resolveMinaFiled(ctx);
        Map<String, Object> detail = new LinkedHashMap<>();
        detail.put("registered", registered);
        detail.put("filed", filed);
        item.setDetail(detail);
        if (registered && filed) {
            item.setStatus(SetupAcceptanceStatusEnum.PASS.getCode());
            item.setMessage("小程序已注册且已完成备案");
        } else if (registered) {
            item.setStatus(SetupAcceptanceStatusEnum.WARN.getCode());
            item.setMessage("小程序已注册，但备案未完成");
        } else if (filed) {
            item.setStatus(SetupAcceptanceStatusEnum.WARN.getCode());
            item.setMessage("小程序已完成备案，但注册/认证状态未确认");
        } else {
            item.setStatus(SetupAcceptanceStatusEnum.FAIL.getCode());
            item.setMessage("小程序注册和备案均未完成");
        }
    }

    private boolean resolveMinaRegistered(AcceptanceContext ctx) {
        Long annualReviewEndTime = parseAnnualReviewEndTime(ctx.minaVersion != null ? ctx.minaVersion.getWxAuthInfo() : null);
        if (annualReviewEndTime != null && annualReviewEndTime > 0) {
            return true;
        }
        return fetchMinaRegisteredFromApi(ctx);
    }

    private boolean fetchMinaRegisteredFromApi(AcceptanceContext ctx) {
        try {
            String response = wxOpenApiService.getMiniProgramAccountBasicInfoRaw(ctx.chamber.getAppid());
            JSONObject json = JSONObject.parseObject(response);
            if (json.getInteger("errcode") != null && json.getInteger("errcode") != 0) {
                return false;
            }
            Long annualReviewEndTime = null;
            JSONObject wxVerifyInfo = json.getJSONObject("wx_verify_info");
            if (wxVerifyInfo != null && wxVerifyInfo.containsKey("annual_review_end_time")) {
                annualReviewEndTime = wxVerifyInfo.getLong("annual_review_end_time");
            }
            JSONObject wxAuthStore = new JSONObject();
            wxAuthStore.put("syncedAt", System.currentTimeMillis());
            wxAuthStore.put("annualReviewEndTime", annualReviewEndTime);
            wxAuthStore.put("basicInfo", json);
            chamberMinaVersionService.updateWxAuthInfo(ctx.chamber.getId(), wxAuthStore.toJSONString());
            return annualReviewEndTime != null && annualReviewEndTime > 0;
        } catch (WxErrorException e) {
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    private boolean resolveMinaFiled(AcceptanceContext ctx) {
        if (Boolean.TRUE.equals(ctx.chamber.getFilings())) {
            return true;
        }
        Integer icpStatus = parseIcpStatus(ctx.minaVersion != null ? ctx.minaVersion.getIcpInfo() : null);
        if (icpStatus != null && icpStatus == ICP_FILED_STATUS) {
            return true;
        }
        return fetchMinaFiledFromApi(ctx);
    }

    private boolean fetchMinaFiledFromApi(AcceptanceContext ctx) {
        try {
            String response = wxOpenService.getIcpEntranceInfo(ctx.chamber.getAppid());
            JSONObject json = JSONObject.parseObject(response);
            Integer errcode = json.getInteger("errcode");
            if (errcode != null && errcode != 0) {
                return false;
            }
            JSONObject info = json.getJSONObject("info");
            if (info != null) {
                chamberMinaVersionService.updateIcpInfo(ctx.chamber.getId(), info.toJSONString());
                Integer status = info.getInteger("status");
                return status != null && status == ICP_FILED_STATUS;
            }
            return false;
        } catch (WxErrorException e) {
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    private Long parseAnnualReviewEndTime(String wxAuthInfoJson) {
        if (StringUtils.isBlank(wxAuthInfoJson)) {
            return null;
        }
        try {
            JSONObject authInfo = JSONObject.parseObject(wxAuthInfoJson);
            if (authInfo == null) {
                return null;
            }
            Long endTime = authInfo.getLong("annualReviewEndTime");
            if (endTime != null && endTime > 0) {
                return endTime;
            }
            JSONObject basicInfo = authInfo.getJSONObject("basicInfo");
            if (basicInfo != null) {
                JSONObject wxVerifyInfo = basicInfo.getJSONObject("wx_verify_info");
                if (wxVerifyInfo != null) {
                    return wxVerifyInfo.getLong("annual_review_end_time");
                }
            }
        } catch (Exception ignored) {
            // ignore parse error
        }
        return null;
    }

    private Integer parseIcpStatus(String icpInfoJson) {
        if (StringUtils.isBlank(icpInfoJson)) {
            return null;
        }
        try {
            JSONObject icpInfo = JSONObject.parseObject(icpInfoJson);
            return icpInfo != null ? icpInfo.getInteger("status") : null;
        } catch (Exception ignored) {
            return null;
        }
    }

    private void checkWxPay(ChamberSetupAcceptanceItemVo item, AcceptanceContext ctx) {
        TkPayMch wxMch = ctx.payMchList.stream()
                .filter(m -> m.getType() != null && (m.getType() == 1 || m.getType() == 2))
                .findFirst()
                .orElse(null);
        if (wxMch == null) {
            item.setStatus(SetupAcceptanceStatusEnum.FAIL.getCode());
            item.setMessage("未配置微信支付账户");
            return;
        }
        boolean complete = StringUtils.isNotBlank(wxMch.getMchId())
                && StringUtils.isNotBlank(wxMch.getMchKey())
                && StringUtils.isNotBlank(wxMch.getPayCert());
        if (complete) {
            item.setStatus(SetupAcceptanceStatusEnum.PASS.getCode());
            item.setMessage("微信支付账户已配置（商户号：" + wxMch.getMchId()
                    + "）；请在微信商户平台确认已开通线下场景及 Native 支付");
        } else {
            item.setStatus(SetupAcceptanceStatusEnum.WARN.getCode());
            item.setMessage("微信支付账户信息不完整，请检查商户号、密钥及证书");
        }
    }

    private void checkMinaMinePage(ChamberSetupAcceptanceItemVo item, AcceptanceContext ctx) {
        if (ctx.minaStyleConfig == null || StringUtils.isBlank(ctx.minaStyleConfig.getMyMenuConfig())) {
            item.setStatus(SetupAcceptanceStatusEnum.FAIL.getCode());
            item.setMessage("未配置小程序我的页面菜单");
            return;
        }
        Set<String> configuredNames = parseMineMenuNames(ctx.minaStyleConfig.getMyMenuConfig());
        List<String> missing = REQUIRED_MINE_MENU_NAMES.stream()
                .filter(name -> configuredNames.stream().noneMatch(c -> c.contains(name)))
                .collect(Collectors.toList());
        if (missing.isEmpty()) {
            item.setStatus(SetupAcceptanceStatusEnum.PASS.getCode());
            item.setMessage("我的页面已包含验收要求的全部菜单项");
        } else {
            item.setStatus(SetupAcceptanceStatusEnum.FAIL.getCode());
            item.setMessage("我的页面缺少菜单：" + String.join("、", missing));
            Map<String, Object> detail = new HashMap<>();
            detail.put("missingMenus", missing);
            detail.put("configuredMenus", new ArrayList<>(configuredNames));
            item.setDetail(detail);
        }
    }

    private Set<String> parseMineMenuNames(String myMenuConfig) {
        Set<String> names = new HashSet<>();
        try {
            List<MyMenuConfigJson.MyMenuConfigItem> items = JSON.parseArray(myMenuConfig, MyMenuConfigJson.MyMenuConfigItem.class);
            if (items != null) {
                items.forEach(i -> {
                    if (i.getName() != null) {
                        names.add(i.getName());
                    }
                });
            }
        } catch (Exception e) {
            JSONArray arr = JSON.parseArray(myMenuConfig);
            if (arr != null) {
                for (int i = 0; i < arr.size(); i++) {
                    JSONObject obj = arr.getJSONObject(i);
                    if (obj != null && obj.getString("name") != null) {
                        names.add(obj.getString("name"));
                    }
                }
            }
        }
        return names;
    }

    private void checkMinaGzhAuth(ChamberSetupAcceptanceItemVo item, AcceptanceContext ctx) {
        if (StringUtils.isNotBlank(ctx.chamber.getAppid())) {
            item.setStatus(SetupAcceptanceStatusEnum.PASS.getCode());
            item.setMessage("小程序 appid 已配置");
        } else {
            item.setStatus(SetupAcceptanceStatusEnum.FAIL.getCode());
            item.setMessage("未配置小程序 appid，请完成小程序/公众号授权");
        }
    }

    private void checkBasicInfo(ChamberSetupAcceptanceItemVo item, AcceptanceContext ctx) {
        List<String> missing = new ArrayList<>();
        if (StringUtils.isBlank(ctx.chamber.getName())) {
            missing.add("名称");
        }
        if (StringUtils.isBlank(ctx.chamber.getLogo())) {
            missing.add("Logo");
        }
        if (StringUtils.isBlank(ctx.chamber.getPurpose())) {
            missing.add("简介");
        }
        if (ctx.globalConfig == null || ctx.globalConfig.getSessionYears() == null) {
            missing.add("一届年数");
        }
        if (missing.isEmpty()) {
            item.setStatus(SetupAcceptanceStatusEnum.PASS.getCode());
            item.setMessage("名称、Logo、简介、一届年数均已配置");
        } else {
            item.setStatus(SetupAcceptanceStatusEnum.FAIL.getCode());
            item.setMessage("缺少：" + String.join("、", missing));
        }
    }

    private void checkAdminAccount(ChamberSetupAcceptanceItemVo item, AcceptanceContext ctx) {
        if (CollUtil.isNotEmpty(ctx.adminList)) {
            item.setStatus(SetupAcceptanceStatusEnum.PASS.getCode());
            item.setMessage("已创建 " + ctx.adminList.size() + " 个管理员账号");
        } else {
            item.setStatus(SetupAcceptanceStatusEnum.FAIL.getCode());
            item.setMessage("未创建管理员账号");
        }
    }

    private void checkMemberLevelFee(ChamberSetupAcceptanceItemVo item, AcceptanceContext ctx) {
        List<TKJob> memberJobs = ctx.jobs.stream()
                .filter(j -> j.getType() != null && j.getType() == 1)
                .filter(j -> j.getForbidden() == null || j.getForbidden() == 0)
                .collect(Collectors.toList());
        if (memberJobs.isEmpty()) {
            item.setStatus(SetupAcceptanceStatusEnum.FAIL.getCode());
            item.setMessage("未配置会员等级职务");
            return;
        }
        long withFee = memberJobs.stream()
                .filter(j -> j.getMembershipFees() != null && j.getMembershipFees().compareTo(BigDecimal.ZERO) > 0)
                .count();
        if (withFee > 0) {
            item.setStatus(SetupAcceptanceStatusEnum.PASS.getCode());
            item.setMessage("已配置 " + memberJobs.size() + " 个会员等级，其中 " + withFee + " 个已设置大于 0 的会费标准");
        } else {
            item.setStatus(SetupAcceptanceStatusEnum.WARN.getCode());
            item.setMessage("已配置会员等级但未设置大于 0 的会费标准");
        }
    }

    private void checkOfferJob(ChamberSetupAcceptanceItemVo item, AcceptanceContext ctx) {
        List<TKJob> offerJobs = ctx.jobs.stream()
                .filter(j -> j.getType() != null && j.getType() == 2)
                .filter(j -> j.getForbidden() == null || j.getForbidden() == 0)
                .collect(Collectors.toList());
        if (CollUtil.isNotEmpty(offerJobs)) {
            item.setStatus(SetupAcceptanceStatusEnum.PASS.getCode());
            item.setMessage("已配置 " + offerJobs.size() + " 个任职职务");
        } else {
            item.setStatus(SetupAcceptanceStatusEnum.FAIL.getCode());
            item.setMessage("未配置任职职务");
        }
    }

    private void checkFieldConfig(ChamberSetupAcceptanceItemVo item, AcceptanceContext ctx) {
        if (ctx.formConfig == null) {
            item.setStatus(SetupAcceptanceStatusEnum.FAIL.getCode());
            item.setMessage("未配置全局表单/字段池");
            return;
        }
        List<String> missing = new ArrayList<>();
        if (ctx.formConfig.getMemberPool() == null) {
            missing.add("会员字段池");
        }
        if (ctx.formConfig.getUserPool() == null) {
            missing.add("用户字段池");
        }
        if (ctx.formConfig.getCompanyPool() == null) {
            missing.add("单位字段池");
        }
        if (missing.isEmpty()) {
            item.setStatus(SetupAcceptanceStatusEnum.WARN.getCode());
            item.setMessage("字段池均已配置；请人工复核字段顺序、权限及任职字段命名是否符合验收标准");
        } else {
            item.setStatus(SetupAcceptanceStatusEnum.FAIL.getCode());
            item.setMessage("缺少字段池配置：" + String.join("、", missing));
        }
    }

    private void checkPersonalMemberApplyConfig(ChamberSetupAcceptanceItemVo item, AcceptanceContext ctx) {
        Integer memberTypeExist = ctx.globalConfig != null ? ctx.globalConfig.getMemberTypeExist() : null;
        if (memberTypeExist != null && memberTypeExist == 2) {
            markConfigured(item, "当前协会仅配置单位会员，无需个人入会申请");
            return;
        }
        if (ctx.formConfig == null || ctx.formConfig.getPersonalMemberForm() == null) {
            markNotConfigured(item, "未配置个人入会申请表单");
            return;
        }
        int fieldCount = countFormFields(ctx.chamber.getId(), ctx.formConfig.getPersonalMemberForm());
        Map<String, Object> detail = new LinkedHashMap<>();
        detail.put("formId", ctx.formConfig.getPersonalMemberForm());
        detail.put("fieldCount", fieldCount);
        item.setDetail(detail);
        if (fieldCount > 0) {
            markConfigured(item, "个人入会申请已配置（字段数 " + fieldCount + "）");
        } else {
            markNotConfigured(item, "个人入会申请未配置（字段数为 0）");
        }
    }

    private void checkCompanyMemberApplyConfig(ChamberSetupAcceptanceItemVo item, AcceptanceContext ctx) {
        Integer memberTypeExist = ctx.globalConfig != null ? ctx.globalConfig.getMemberTypeExist() : null;
        if (memberTypeExist != null && memberTypeExist == 1) {
            markConfigured(item, "当前协会仅配置个人会员，无需单位入会申请");
            return;
        }
        if (ctx.formConfig == null || ctx.formConfig.getCompanyMemberForm() == null) {
            markNotConfigured(item, "未配置单位入会申请表单");
            return;
        }
        int fieldCount = countFormFields(ctx.chamber.getId(), ctx.formConfig.getCompanyMemberForm());
        Map<String, Object> detail = new LinkedHashMap<>();
        detail.put("formId", ctx.formConfig.getCompanyMemberForm());
        detail.put("fieldCount", fieldCount);
        item.setDetail(detail);
        if (fieldCount > 0) {
            markConfigured(item, "单位入会申请已配置（字段数 " + fieldCount + "）");
        } else {
            markNotConfigured(item, "单位入会申请未配置（字段数为 0）");
        }
    }

    private int countFormFields(Integer shId, Long formId) {
        if (formId == null) {
            return 0;
        }
        List<XhyFormField> fields = formService.getFields(shId, formId, false);
        return CollUtil.isEmpty(fields) ? 0 : fields.size();
    }

    private void checkOfferApplyConfig(ChamberSetupAcceptanceItemVo item, AcceptanceContext ctx) {
        if (ctx.formConfig == null || ctx.formConfig.getOfferForm() == null) {
            markNotConfigured(item, "未配置任职申请表单");
            return;
        }
        int fieldCount = countFormFields(ctx.chamber.getId(), ctx.formConfig.getOfferForm());
        Map<String, Object> detail = new LinkedHashMap<>();
        detail.put("formId", ctx.formConfig.getOfferForm());
        detail.put("fieldCount", fieldCount);
        item.setDetail(detail);
        if (fieldCount > 0) {
            markConfigured(item, "任职申请已配置（字段数 " + fieldCount + "）");
        } else {
            markNotConfigured(item, "任职申请未配置（字段数为 0）");
        }
    }

    private void checkOfferApplyAccessType(ChamberSetupAcceptanceItemVo item, AcceptanceContext ctx) {
        Integer chamberType = ctx.chamber.getChamberType();
        Byte accessOfferType = ctx.globalConfig != null ? ctx.globalConfig.getAccessOfferType() : null;
        Map<String, Object> detail = new LinkedHashMap<>();
        detail.put("chamberType", chamberType);
        detail.put("chamberTypeDesc", chamberTypeDesc(chamberType));
        detail.put("accessOfferType", accessOfferType);
        detail.put("accessOfferTypeDesc", accessOfferTypeDesc(accessOfferType));
        item.setDetail(detail);
        if (chamberType == null) {
            item.setStatus(SetupAcceptanceStatusEnum.WARN.getCode());
            item.setMessage("协会类型未知，无法校验任职申请类型");
            return;
        }
        int expected;
        if (chamberType == ChamberTypeEnum.SOCIETY.getType()) {
            expected = 1;
        } else if (chamberType == ChamberTypeEnum.COMMERCE.getType()
                || chamberType == ChamberTypeEnum.ASSOCIATION.getType()) {
            expected = 2;
        } else {
            item.setStatus(SetupAcceptanceStatusEnum.WARN.getCode());
            item.setMessage("未知协会类型，无法校验任职申请限制");
            return;
        }
        detail.put("expectedAccessOfferType", expected);
        detail.put("expectedAccessOfferTypeDesc", accessOfferTypeDesc((byte) expected));
        if (accessOfferType != null && accessOfferType.intValue() == expected) {
            item.setStatus(SetupAcceptanceStatusEnum.PASS.getCode());
            item.setMessage("任职申请类型与协会类型匹配（" + accessOfferTypeDesc(accessOfferType) + "）");
        } else {
            item.setStatus(SetupAcceptanceStatusEnum.FAIL.getCode());
            item.setMessage("当前为" + chamberTypeDesc(chamberType) + "，任职申请应"
                    + accessOfferTypeDesc((byte) expected) + "，但配置为"
                    + accessOfferTypeDesc(accessOfferType));
        }
    }

    private void checkFeeMode(ChamberSetupAcceptanceItemVo item, AcceptanceContext ctx) {
        Integer chamberType = ctx.chamber.getChamberType();
        List<TKJob> memberJobs = ctx.jobs.stream()
                .filter(j -> j.getType() != null && j.getType() == 1)
                .collect(Collectors.toList());
        if (memberJobs.isEmpty()) {
            item.setStatus(SetupAcceptanceStatusEnum.WARN.getCode());
            item.setMessage("无会员等级，无法校验缴费模式");
            return;
        }
        if (chamberType != null && chamberType == ChamberTypeEnum.SOCIETY.getType()) {
            boolean dynamic = memberJobs.stream().anyMatch(j -> j.getFeeType() != null && j.getFeeType() == 1);
            if (dynamic) {
                item.setStatus(SetupAcceptanceStatusEnum.PASS.getCode());
                item.setMessage("学会已配置按年（动态）缴费模式");
            } else {
                item.setStatus(SetupAcceptanceStatusEnum.WARN.getCode());
                item.setMessage("学会建议使用动态（按年）缴费模式，请人工确认");
            }
        } else {
            boolean fixedOrSession = memberJobs.stream()
                    .anyMatch(j -> j.getFeeType() != null && (j.getFeeType() == 2 || j.getFeeType() == 1));
            if (fixedOrSession) {
                item.setStatus(SetupAcceptanceStatusEnum.PASS.getCode());
                item.setMessage("已配置固定或按年缴费模式");
            } else {
                item.setStatus(SetupAcceptanceStatusEnum.WARN.getCode());
                item.setMessage("行业协会建议使用固定或自然年模式，请人工确认");
            }
        }
    }

    private void checkOrgStructure(ChamberSetupAcceptanceItemVo item, AcceptanceContext ctx) {
        if (CollUtil.isNotEmpty(ctx.organizations)) {
            item.setStatus(SetupAcceptanceStatusEnum.PASS.getCode());
            item.setMessage("已配置 " + ctx.organizations.size() + " 个组织架构");
        } else {
            item.setStatus(SetupAcceptanceStatusEnum.FAIL.getCode());
            item.setMessage("未配置组织架构");
        }
    }

    private void checkCouncilConfig(ChamberSetupAcceptanceItemVo item, AcceptanceContext ctx) {
        boolean hasCouncil = ctx.organizations.stream()
                .anyMatch(o -> o.getOrgName() != null && o.getOrgName().contains("理事会"));
        if (hasCouncil) {
            item.setStatus(SetupAcceptanceStatusEnum.PASS.getCode());
            item.setMessage("已配置理事会组织架构");
        } else {
            item.setStatus(SetupAcceptanceStatusEnum.FAIL.getCode());
            item.setMessage("未找到理事会相关组织架构");
        }
    }

    private void checkProcessConfig(ChamberSetupAcceptanceItemVo item, AcceptanceContext ctx) {
        List<String> issues = new ArrayList<>();
        if (ctx.processConfig == null) {
            item.setStatus(SetupAcceptanceStatusEnum.FAIL.getCode());
            item.setMessage("未配置全局流程");
            return;
        }
        if (ctx.processConfig.getMemberApply() == null) {
            issues.add("个人入会流程未配置");
        } else {
            issues.addAll(checkPayNodesOnce(ctx.chamber.getId(), ctx.processConfig.getMemberApply(), "个人入会"));
        }
        if (ctx.processConfig.getCompanyMemberApply() == null) {
            issues.add("单位入会流程未配置");
        } else {
            issues.addAll(checkPayNodesOnce(ctx.chamber.getId(), ctx.processConfig.getCompanyMemberApply(), "单位入会"));
        }
        if (ctx.processConfig.getMemberOfferApply() == null) {
            issues.add("任职申请流程未配置");
        } else {
            issues.addAll(checkPayNodesOnce(ctx.chamber.getId(), ctx.processConfig.getMemberOfferApply(), "任职申请"));
        }
        List<String> fails = issues.stream().filter(s -> !s.isEmpty()).collect(Collectors.toList());
        if (fails.isEmpty()) {
            item.setStatus(SetupAcceptanceStatusEnum.PASS.getCode());
            item.setMessage("入会/任职流程已配置，缴费节点均为一次性节点");
        } else {
            item.setStatus(SetupAcceptanceStatusEnum.FAIL.getCode());
            item.setMessage(String.join("；", fails));
        }
    }

    private List<String> checkPayNodesOnce(Integer shId, Integer templateId, String flowLabel) {
        List<String> issues = new ArrayList<>();
        List<ProcessNodeBo> nodes = processTemplateService.getNodesByTemplateId(shId, templateId, null);
        if (CollUtil.isEmpty(nodes)) {
            issues.add(flowLabel + "流程无节点");
            return issues;
        }
        for (ProcessNodeBo node : nodes) {
            if (ProcessNodeTypeEnum.MEMBER_PAY.getCode().equals(node.getType())) {
                if (!Boolean.TRUE.equals(node.getOnceNode())) {
                    issues.add(flowLabel + "流程缴费节点「" + node.getName() + "」未设置为一次性节点");
                }
            }
        }
        return issues;
    }

    private void checkMemberCertNo(ChamberSetupAcceptanceItemVo item, AcceptanceContext ctx) {
        if (ctx.globalConfig == null) {
            item.setStatus(SetupAcceptanceStatusEnum.FAIL.getCode());
            item.setMessage("未配置全局会员证书");
            return;
        }
        Integer memberTypeExist = ctx.globalConfig.getMemberTypeExist();
        List<String> missing = new ArrayList<>();
        if (memberTypeExist == null || memberTypeExist == 1 || memberTypeExist == 3) {
            if (ctx.globalConfig.getDefaultPersonalCert() == null) {
                missing.add("个人会员默认证书");
            }
        }
        if (memberTypeExist == null || memberTypeExist == 2 || memberTypeExist == 3) {
            if (ctx.globalConfig.getDefaultCompanyCert() == null) {
                missing.add("单位会员默认证书");
            }
        }
        if (missing.isEmpty()) {
            item.setStatus(SetupAcceptanceStatusEnum.PASS.getCode());
            item.setMessage("默认会员证书已配置");
        } else {
            item.setStatus(SetupAcceptanceStatusEnum.FAIL.getCode());
            item.setMessage("缺少：" + String.join("、", missing));
        }
    }

    private void checkMemberDataImport(ChamberSetupAcceptanceItemVo item, AcceptanceContext ctx) {
        if (ctx.totalMemberCount > 0) {
            item.setStatus(SetupAcceptanceStatusEnum.PASS.getCode());
            item.setMessage("已导入 " + ctx.totalMemberCount + " 名会员");
        } else {
            item.setStatus(SetupAcceptanceStatusEnum.FAIL.getCode());
            item.setMessage("尚未导入会员数据");
        }
    }

    private void checkMemberTypeExist(ChamberSetupAcceptanceItemVo item, AcceptanceContext ctx) {
        Integer memberTypeExist = ctx.globalConfig != null ? ctx.globalConfig.getMemberTypeExist() : null;
        Map<String, Object> detail = new LinkedHashMap<>();
        detail.put("memberTypeExist", memberTypeExist);
        detail.put("memberTypeExistDesc", memberTypeExistDesc(memberTypeExist));
        detail.put("personalMemberCount", ctx.personalMemberCount);
        detail.put("companyMemberCount", ctx.companyMemberCount);
        item.setDetail(detail);
        if (memberTypeExist == null) {
            item.setStatus(SetupAcceptanceStatusEnum.WARN.getCode());
            item.setMessage("会员类型配置为空，请核对");
            return;
        }
        if (memberTypeExist == 1) {
            if (ctx.companyMemberCount > 0) {
                item.setStatus(SetupAcceptanceStatusEnum.FAIL.getCode());
                item.setMessage("已配置仅个人会员，但存在 " + ctx.companyMemberCount + " 条单位会员数据");
            } else {
                item.setStatus(SetupAcceptanceStatusEnum.PASS.getCode());
                item.setMessage("仅个人会员配置，且无单位会员数据");
            }
        } else if (memberTypeExist == 2) {
            if (ctx.personalMemberCount > 0) {
                item.setStatus(SetupAcceptanceStatusEnum.FAIL.getCode());
                item.setMessage("已配置仅单位会员，但存在 " + ctx.personalMemberCount + " 条个人会员数据");
            } else {
                item.setStatus(SetupAcceptanceStatusEnum.PASS.getCode());
                item.setMessage("仅单位会员配置，且无个人会员数据");
            }
        } else if (memberTypeExist == 3) {
            if (ctx.personalMemberCount == 0 || ctx.companyMemberCount == 0) {
                item.setStatus(SetupAcceptanceStatusEnum.FAIL.getCode());
                if (ctx.personalMemberCount == 0) {
                    item.setMessage("已配置个人+单位会员，但个人会员数量为 0，请检查会员导入或类型配置是否异常");
                } else {
                    item.setMessage("已配置个人+单位会员，但单位会员数量为 0，请检查会员导入或类型配置是否异常");
                }
            } else {
                item.setStatus(SetupAcceptanceStatusEnum.PASS.getCode());
                item.setMessage("个人+单位会员配置与数据一致");
            }
        } else {
            item.setStatus(SetupAcceptanceStatusEnum.WARN.getCode());
            item.setMessage("会员类型配置值异常：" + memberTypeExist);
        }
    }

    private ChamberSetupAcceptanceProcessFlowsVo buildProcessFlows(AcceptanceContext ctx) {
        ChamberSetupAcceptanceProcessFlowsVo flows = new ChamberSetupAcceptanceProcessFlowsVo();
        flows.setPersonalMemberApply(buildFlow(ctx, "memberApply", "个人入会流程",
                ctx.processConfig != null ? ctx.processConfig.getMemberApply() : null));
        flows.setCompanyMemberApply(buildFlow(ctx, "companyMemberApply", "单位入会流程",
                ctx.processConfig != null ? ctx.processConfig.getCompanyMemberApply() : null));
        flows.setMemberOfferApply(buildFlow(ctx, "memberOfferApply", "任职申请流程",
                ctx.processConfig != null ? ctx.processConfig.getMemberOfferApply() : null));
        flows.setArticleSecret(buildFlow(ctx, "articleSecret", "秘书处发文流程",
                ctx.processConfig != null ? ctx.processConfig.getArticleSecret() : null));
        return flows;
    }

    private ChamberSetupAcceptanceProcessFlowVo buildFlow(AcceptanceContext ctx, String flowKey,
                                                          String flowName, Integer templateId) {
        ChamberSetupAcceptanceProcessFlowVo flow = new ChamberSetupAcceptanceProcessFlowVo();
        flow.setFlowKey(flowKey);
        flow.setFlowName(flowName);
        flow.setTemplateId(templateId);
        if (templateId == null) {
            flow.setConfigured(false);
            flow.setNodes(Collections.emptyList());
            return flow;
        }
        flow.setConfigured(true);
        XhyProcessTemplate template = processTemplateService.getById(templateId);
        if (template != null) {
            flow.setTemplateName(template.getName());
        }
        List<ProcessNodeBo> nodeBos = processTemplateService.getNodesByTemplateId(ctx.chamber.getId(), templateId, null);
        List<ChamberSetupAcceptanceProcessNodeVo> nodes = new ArrayList<>();
        if (CollUtil.isNotEmpty(nodeBos)) {
            nodeBos.sort(Comparator.comparing(n -> n.getSortOrder() != null ? n.getSortOrder() : 0));
            for (ProcessNodeBo bo : nodeBos) {
                ChamberSetupAcceptanceProcessNodeVo node = new ChamberSetupAcceptanceProcessNodeVo();
                node.setId(bo.getId());
                node.setName(bo.getName());
                node.setType(bo.getType());
                ProcessNodeTypeEnum typeEnum = ProcessNodeTypeEnum.getByCode(bo.getType());
                node.setTypeName(typeEnum != null ? typeEnum.getDesc() : bo.getType());
                node.setSortOrder(bo.getSortOrder());
                node.setOnceNode(bo.getOnceNode());
                node.setFeeAmount(bo.getFeeAmount());
                node.setOnShow(bo.getOnShow());
                nodes.add(node);
            }
        }
        flow.setNodes(nodes);
        return flow;
    }

    private void assembleSummaryAndCategories(ChamberSetupAcceptanceResultVo result,
                                            List<ChamberSetupAcceptanceItemVo> allItems) {
        ChamberSetupAcceptanceSummaryVo summary = new ChamberSetupAcceptanceSummaryVo();
        List<ChamberSetupAcceptanceItemBriefVo> passed = new ArrayList<>();
        List<ChamberSetupAcceptanceItemBriefVo> failed = new ArrayList<>();
        List<ChamberSetupAcceptanceItemBriefVo> warn = new ArrayList<>();
        List<ChamberSetupAcceptanceItemBriefVo> manual = new ArrayList<>();
        Map<String, List<ChamberSetupAcceptanceItemVo>> categoryMap = new LinkedHashMap<>();
        for (SetupAcceptanceCategoryEnum cat : SetupAcceptanceCategoryEnum.values()) {
            categoryMap.put(cat.getName(), new ArrayList<>());
        }
        for (ChamberSetupAcceptanceItemVo item : allItems) {
            SetupAcceptanceItemEnum itemEnum = Arrays.stream(SetupAcceptanceItemEnum.values())
                    .filter(e -> e.getCode().equals(item.getItemCode()))
                    .findFirst()
                    .orElse(null);
            String categoryName = itemEnum != null ? itemEnum.getCategory().getName() : "";
            categoryMap.computeIfAbsent(categoryName, k -> new ArrayList<>()).add(item);
            ChamberSetupAcceptanceItemBriefVo brief = new ChamberSetupAcceptanceItemBriefVo();
            brief.setItemCode(item.getItemCode());
            brief.setItemName(item.getItemName());
            brief.setCategoryName(categoryName);
            brief.setStatus(item.getStatus());
            brief.setMessage(item.getMessage());
            brief.setDetail(item.getDetail());
            if (SetupAcceptanceStatusEnum.PASS.getCode().equals(item.getStatus())
                    || SetupAcceptanceStatusEnum.CONFIGURED.getCode().equals(item.getStatus())) {
                passed.add(brief);
            } else if (SetupAcceptanceStatusEnum.FAIL.getCode().equals(item.getStatus())
                    || SetupAcceptanceStatusEnum.NOT_CONFIGURED.getCode().equals(item.getStatus())) {
                failed.add(brief);
            } else if (SetupAcceptanceStatusEnum.WARN.getCode().equals(item.getStatus())) {
                warn.add(brief);
            } else {
                manual.add(brief);
            }
        }
        summary.setPassedItems(passed);
        summary.setFailedItems(failed);
        summary.setWarnItems(warn);
        summary.setManualItems(manual);
        result.setSummary(summary);
        result.setPassCount(passed.size());
        result.setFailCount(failed.size());
        result.setWarnCount(warn.size());
        result.setManualCount(manual.size());
        result.setTotalCount(allItems.size());
        List<ChamberSetupAcceptanceCategoryVo> categories = new ArrayList<>();
        for (Map.Entry<String, List<ChamberSetupAcceptanceItemVo>> entry : categoryMap.entrySet()) {
            if (CollUtil.isEmpty(entry.getValue())) {
                continue;
            }
            ChamberSetupAcceptanceCategoryVo cat = new ChamberSetupAcceptanceCategoryVo();
            cat.setCategoryName(entry.getKey());
            cat.setItems(entry.getValue());
            categories.add(cat);
        }
        result.setCategories(categories);
    }

    private static String chamberTypeDesc(Integer chamberType) {
        if (chamberType == null) {
            return "未知";
        }
        if (chamberType == ChamberTypeEnum.SOCIETY.getType()) {
            return "学会";
        }
        if (chamberType == ChamberTypeEnum.COMMERCE.getType()) {
            return "商会";
        }
        if (chamberType == ChamberTypeEnum.ASSOCIATION.getType()) {
            return "协会";
        }
        return "未知(" + chamberType + ")";
    }

    private static String accessOfferTypeDesc(Byte accessOfferType) {
        if (accessOfferType == null) {
            return "未配置";
        }
        if (accessOfferType == 1) {
            return "限个人";
        }
        if (accessOfferType == 2) {
            return "限单位";
        }
        if (accessOfferType == 3) {
            return "个人+单位均可";
        }
        return "未知(" + accessOfferType + ")";
    }

    private static String memberTypeExistDesc(Integer memberTypeExist) {
        if (memberTypeExist == null) {
            return "未配置";
        }
        if (memberTypeExist == 1) {
            return "仅个人";
        }
        if (memberTypeExist == 2) {
            return "仅单位";
        }
        if (memberTypeExist == 3) {
            return "个人+单位";
        }
        return "未知(" + memberTypeExist + ")";
    }

    private static class AcceptanceContext {
        private TkChamber chamber;
        private XhyGlobalConfig globalConfig;
        private XhyMinaStyleConfig minaStyleConfig;
        private XhyGlobalFormConfig formConfig;
        private XhyGlobalProcessConfig processConfig;
        private List<TKJob> jobs = Collections.emptyList();
        private List<XhyAdmin> adminList = Collections.emptyList();
        private List<TkPayMch> payMchList = Collections.emptyList();
        private TkApplyDescribe applyDescribe;
        private Map<Integer, Integer> memberCountMap = Collections.emptyMap();
        private int personalMemberCount;
        private int companyMemberCount;
        private int totalMemberCount;
        private WebDomainSiteBo mainSite;
        private ZpChamberVersion minaVersion;
        private int articleCount;
        private boolean articleCountLookupFailed;
        private int categoryCount;
        private boolean categoryLookupFailed;
        private List<TkOrganization> organizations = Collections.emptyList();
    }
}
