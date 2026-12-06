package com.shy.db.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.shy.common.prop.AiQianProperties;
import com.shy.common.util.AssertUtils;
import com.shy.db.asign.AiQianClient;
import com.shy.db.asign.AiQianException;
import com.shy.db.dao.XhyOfficialDocumentAsignAuthMapper;
import com.shy.db.dto.AsignAuthUrlDto;
import com.shy.db.entity.XhyOfficialDocumentAsignAuth;
import com.shy.db.entity.TkChamber;
import com.shy.db.service.ChamberService;
import com.shy.db.service.DocumentAsignAuthService;
import com.shy.db.service.support.DocumentPermissionSupport;
import com.shy.db.vo.AsignAuthInfoVo;
import com.shy.db.vo.AsignAuthSyncVo;
import com.shy.db.vo.AsignAuthUrlVo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * 爱签授权认证实现。
 * <p>
 * 设计口径（二期 §4.1（一））：授权页 → 爱签 H5 实名+授权 → 回调写 companyId/personId → 回跳刷新。
 * <p>
 * ⚠️ 联调注意：本文按设计说明书列出的接口路径与字段名实现，爱签侧个别字段名（companyName/companyId 的
 * 层级、authorizedInfo 的 scope 结构）需在真实环境校准；解析统一走 {@link #firstString}/{@link #firstInt}
 * 的"多候选 key"兜底，避免换个字段名就整段失效。
 */
@Service
public class DocumentAsignAuthServiceImpl implements DocumentAsignAuthService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(DocumentAsignAuthServiceImpl.class);
    /**
     * 取认证链接
     */
    private static final String PATH_AUTH_H5_COMPANY = "/auth/h5/company";
    /**
     * 查企业认证信息
     */
    private static final String PATH_IDENTITY_INFO = "/auth/company/identityInfo";
    /**
     * 查授权范围/到期
     */
    private static final String PATH_AUTHORIZED_INFO = "/auth/authorizedInfo/";
    /**
     * 查企业成员：回调只给 personId（账号ID），姓名只能反查这个列表
     */
    private static final String PATH_COMPANY_MEMBERS = "/company/members";
    /**
     * 三个授权范围必须显式传：不传只会做实名、不会授权，后续建章/盖章全部 102024。
     * 写死成常量而不是配置项 —— 漏一个就是全链路不可用，不该留给人去配。
     */
    private static final List<String> AUTHORIZED_SCOPES = Arrays.asList("COMPANY_IDENTITY_INFO", "COMPANY_SIGN_TASK", "COMPANY_MANAGE_RESOURCE");
    /**
     * 手机号粗校验：只拦明显不合法（长度/开头），不做运营商级校验
     */
    private static final Pattern MOBILE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$");
    /**
     * 认证信息里所有时间字段（认证时间/授权到期）的统一输出格式。
     * 用 DateTimeFormatter 而不是 SimpleDateFormat 常量：后者不是线程安全的，做成静态常量会被并发搞乱。
     */
    private static final DateTimeFormatter ASIGN_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    @Resource
    private XhyOfficialDocumentAsignAuthMapper asignAuthMapper;
    @Resource
    private AiQianClient aiQianClient;
    @Resource
    private AiQianProperties aiQianProperties;
    @Resource
    private ChamberService chamberService;
    @Resource
    private DocumentPermissionSupport documentPermissionSupport;

    @Override
    public AsignAuthInfoVo getAuthInfo(Integer shId, Long userId, String companyName) {
        AssertUtils.error(shId == null, "协会ID不能为空");
        // 授权 = 秘书处管理员：菜单挡不住直接调接口，必须在这里兜住
        documentPermissionSupport.assertSecretariatAdmin(shId, userId);
        XhyOfficialDocumentAsignAuth auth = getAuthRow(shId);
        AsignAuthInfoVo vo = new AsignAuthInfoVo();
        vo.setSyncError(false);
        vo.setAsignPersonId(auth == null ? "" : StringUtils.trimToEmpty(auth.getAsignPersonId()));
        // 本地落库的企业名（授权时确认过的真名）：既作反查入参，也作查不到时的显示兜底
        String localName = auth == null ? "" : StringUtils.trimToEmpty(auth.getAsignCompanyName());
        // 前端可能没传名称：按「入参 > 本地落库 > 协会名称」取（爱签按名称精确匹配，协会改名前先按本名查）
        String lookupName = resolveCompanyName(shId, companyName, localName);
        // 未配置：不调爱签，按本地有无企业账号判断，前端提示"检查爱签授权"
        if (!aiQianProperties.isConfigured() || StringUtils.isBlank(aiQianProperties.getHost())) {
            vo.setAuthed(hasCompany(auth) && StringUtils.isNotBlank(auth.getAsignPersonId()));
            // 爱签不可用也要把已知的企业名透出去，否则页面上企业名一栏直接空白
            vo.setAsignCompanyName(localName);
            vo.setSyncError(true);
            return vo;
        }
        String companyId = auth == null ? "" : StringUtils.trimToEmpty(auth.getAsignCompanyId());
        try {
            // 有名称时按名称回查（认证卡填过名称、或"我已认证，刷新"）；没名称只能用本地 companyId 查授权信息
            if (StringUtils.isNotBlank(lookupName)) {
                JSONObject identity = queryIdentityInfoByName(lookupName);
                // 只实名未授权（authorizedIdentityInfo=0）不算可用，否则后续建章必然 102024
                Boolean usable = isIdentityUsable(identity);
                vo.setAuthed(Boolean.TRUE.equals(usable) && StringUtils.isNotBlank(auth == null ? null : auth.getAsignPersonId()));
                // identityInfo 查空（名称对不上）时用本地落库的名字兜底，别让企业名一栏空白
                String identityName = firstString(identity, "companyName", "name", "enterpriseName");
                vo.setAsignCompanyName(StringUtils.isNotBlank(identityName) ? identityName : localName);
                // 认证时间可能是毫秒时间戳，统一格式化后再透出，避免前端显示 13 位数字
                vo.setCertificationTime(formatAsignTime(firstString(identity, "certificationTime", "authTime", "createTime")));
                String identityCompanyId = firstString(identity, "companyId", "id");
                if (StringUtils.isNotBlank(identityCompanyId)) {
                    companyId = identityCompanyId;
                }
                // 管理员姓名顺手可用：identityInfo 的 adminId 与经办人 personId 是同一账号时，adminName 就是这个真人的名字，
                // 省掉下面成员列表那次调用（admin 语义不等于经办人，所以必须 id 相等才敢用）
                String adminId = firstString(identity, "adminId");
                if (StringUtils.isNotBlank(adminId) && adminId.equals(StringUtils.trimToEmpty(vo.getAsignPersonId()))) {
                    vo.setAsignPersonName(firstString(identity, "adminName"));
                }
            } else {
                // 不知道企业名时无法走 identityInfo，退化为「本地 companyId + 授权信息」判可用性
                vo.setAsignCompanyName(localName);
                vo.setAuthed(StringUtils.isNotBlank(companyId) && StringUtils.isNotBlank(auth.getAsignPersonId()));
            }
            if (StringUtils.isNotBlank(companyId)) {
                // authorizedInfo 的 data 是数组（每个授权范围一条），只用来取到期时间；企业名以 identityInfo 为准
                JSONArray authorizedScopes = queryAuthorizedInfo(companyId);
                vo.setAuthExpireTime(parseExpireTime(authorizedScopes));
                vo.setExpired(isExpired(vo.getAuthExpireTime()));
            }
        } catch (AiQianException e) {
            // 爱签不可用不算认证失败：按本地有无 companyId 判断，并标 syncError 让前端提示"检查授权"
            log.warn("查询爱签认证信息失败 shId={} code={}", shId, e.getCode(), e);
            vo.setAuthed(hasCompany(auth));
            // 前面可能已经拿到 identityInfo 的企业名，别把已有值清掉
            if (StringUtils.isBlank(vo.getAsignCompanyName())) {
                vo.setAsignCompanyName(localName);
            }
            vo.setSyncError(true);
        }
        // 经办人姓名：本地只有 personId（爱签账号ID），直接展示就是一串 UUID；姓名不在回调里，按企业成员反查
        fillPersonName(shId, vo, companyId);
        return vo;
    }

    @Override
    public AsignAuthUrlVo getAuthUrl(Integer shId, Long userId, AsignAuthUrlDto dto) {
        documentPermissionSupport.assertSecretariatAdmin(shId, userId);
        AssertUtils.error(dto == null || StringUtils.isBlank(dto.getCompanyName()), "企业名称不能为空");
        AssertUtils.error(StringUtils.length(dto.getCompanyName()) > 100, "企业名称不能超过100字");
        String mobile = StringUtils.trimToEmpty(dto.getPersonMobile());
        AssertUtils.error(!MOBILE_PATTERN.matcher(mobile).matches(), "经办人手机号格式不正确");
        aiQianClient.assertConfigured();
        Map<String, Object> companyAuthConfig = new LinkedHashMap<>();
        companyAuthConfig.put("companyName", dto.getCompanyName().trim());
        Map<String, Object> transactorAuthConfig = new LinkedHashMap<>();
        transactorAuthConfig.put("mobile", mobile);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("companyAuthConfig", companyAuthConfig);
        body.put("transactorAuthConfig", transactorAuthConfig);
        body.put("authorizedScopes", AUTHORIZED_SCOPES);
        body.put("grantPermission", true);
        // 回跳 console 印章管理页；notifyUrl 带 shId，回调才知道落到哪个协会（回调 body 里没有协会标识）
        body.put("redirectUrl", buildConsoleSealUrl());
        body.put("notifyUrl", buildApiUrl(AiQianProperties.AUTH_NOTIFY_PATH, shId));
        JSONObject data = aiQianClient.post(PATH_AUTH_H5_COMPANY, body);
        String authUrl = firstString(data, "shortUrl", "longUrl");
        AssertUtils.error(StringUtils.isBlank(authUrl), "爱签未返回认证链接，请稍后重试");
        AsignAuthUrlVo vo = new AsignAuthUrlVo();
        vo.setAuthUrl(authUrl);
        vo.setFlowId(firstString(data, "flowId"));
        return vo;
    }

    @Override
    public AsignAuthSyncVo updateAuthSync(Integer shId, Long userId, String companyName) {
        AssertUtils.error(shId == null, "协会ID不能为空");
        documentPermissionSupport.assertSecretariatAdmin(shId, userId);
        // 本地行先取出来：① 名称解析要用落库的企业名；② 下面写 companyId 时复用同一条记录，避免二次查库
        XhyOfficialDocumentAsignAuth existing = getAuthRow(shId);
        String lookupName = resolveCompanyName(shId, companyName, existing == null ? "" : existing.getAsignCompanyName());
        // 名称拿不到（既没传也没有协会档案）就只能按本地状态回答，不猜
        if (StringUtils.isBlank(lookupName)) {
            return buildSyncVoFromLocal(shId);
        }
        if (!aiQianProperties.isConfigured() || StringUtils.isBlank(aiQianProperties.getHost())) {
            return buildSyncVoFromLocal(shId);
        }
        try {
            JSONObject identity = queryIdentityInfoByName(lookupName);
            Boolean usable = isIdentityUsable(identity);
            String companyId = firstString(identity, "companyId", "id");
            // 本接口只回答"能不能用"：查不到企业、只实名未授权都按未认证原样返回，不抛业务异常。
            // 页面「我已认证，刷新」只区分「认证成功 / 还没有认证」两种提示，异常会把可读文案又弹成一个错误。
            log.info("兜底同步爱签认证信息 shId={} companyName={} companyId={} authStatus={} authorizedIdentityInfo={}", shId, lookupName, companyId, firstInt(identity, "authStatus", "status"), firstInt(identity, "authorizedIdentityInfo", "authorized"));
            // 爱签回写的企业名：既回给前端，也随 companyId 一起落库
            String identityCompanyName = firstString(identity, "companyName", "name", "enterpriseName");
            AsignAuthSyncVo vo = new AsignAuthSyncVo();
            vo.setAsignCompanyName(identityCompanyName);
            // 未匹配到企业 / 只实名未授权：不能落 companyId（否则后续建章必然 102024），needReauth 也置 false，
            // 避免页面再叠一条"缺经办人"的提示 —— 未授权本来就没有经办人信息
            if (StringUtils.isBlank(companyId) || !Boolean.TRUE.equals(usable)) {
                vo.setAuthed(false);
                vo.setNeedReauth(false);
                return vo;
            }
            boolean needInsert = existing == null;
            XhyOfficialDocumentAsignAuth update = needInsert ? new XhyOfficialDocumentAsignAuth() : existing;
            update.setShId(shId);
            update.setAsignCompanyId(companyId);
            // 企业名一并落库：下次 authInfo 直接用本地名字，不再按名称反查爱签
            if (StringUtils.isNotBlank(identityCompanyName)) {
                update.setAsignCompanyName(identityCompanyName.trim());
            }
            saveAuth(update, needInsert);
            // personId 只有授权回调能给：本地仍为空说明回调没到 → 页面按"还没有认证"提示
            String personId = StringUtils.trimToEmpty(update.getAsignPersonId());
            vo.setNeedReauth(StringUtils.isBlank(personId));
            vo.setAuthed(StringUtils.isNotBlank(personId));
            return vo;
        } catch (AiQianException e) {
            // 爱签不可用时不能让人卡在"未认证"：按本地状态回答并让前端提示检查授权
            log.warn("兜底同步爱签认证信息失败 shId={} code={}", shId, e.getCode(), e);
            return buildSyncVoFromLocal(shId);
        }
    }

    /**
     * 按本地授权行给出同步结果（爱签不可用/名称未知时的降级口径）
     */
    private AsignAuthSyncVo buildSyncVoFromLocal(Integer shId) {
        XhyOfficialDocumentAsignAuth auth = getAuthRow(shId);
        String personId = auth == null ? "" : StringUtils.trimToEmpty(auth.getAsignPersonId());
        AsignAuthSyncVo vo = new AsignAuthSyncVo();
        vo.setAsignCompanyName(StringUtils.trimToEmpty(resolveCompanyName(shId, null, auth == null ? "" : auth.getAsignCompanyName())));
        vo.setAuthed(hasCompany(auth) && StringUtils.isNotBlank(personId));
        vo.setNeedReauth(StringUtils.isBlank(personId));
        return vo;
    }

    /**
     * 反查爱签用的企业名称，优先级：入参（认证卡里改过的名字） &gt; 本地落库的名字 &gt; 协会名称（zp_chamber.name）。
     * <p>
     * 为什么本地名字排在协会名称之前：identityInfo 按名称**精确匹配**，协会改过名、或当初授权填的不是协会名，
     * 拿 zp_chamber.name 去查必然为空；授权时确认过的那个名字才是爱签侧的真名。
     */
    private String resolveCompanyName(Integer shId, String companyName, String localCompanyName) {
        // 前端显式传的允许覆盖本地：认证卡里改过的名字要能生效
        if (StringUtils.isNotBlank(companyName)) {
            return companyName.trim();
        }
        if (StringUtils.isNotBlank(localCompanyName)) {
            return localCompanyName.trim();
        }
        try {
            TkChamber chamber = chamberService.findById(shId);
            return chamber == null ? "" : StringUtils.trimToEmpty(chamber.getName());
        } catch (Exception e) {
            // 取不到协会名不影响主流程：下面按"名称未知"降级处理
            log.warn("取协会名称失败 shId={}", shId, e);
            return "";
        }
    }

    @Override
    public boolean updateAuthFromCallback(String shIdParam, String rawBody) {
        // 回调 body 里没有协会标识，只能靠 notifyUrl 上的 shId；缺失即无法落库
        Integer shId = parseIntOrNull(shIdParam);
        if (shId == null || shId <= 0) {
            log.error("爱签授权回调缺少有效 shId，无法落库：shIdParam={}", shIdParam);
            return false;
        }
        JSONObject body = JSON.parseObject(StringUtils.defaultString(rawBody, "{}"));
        JSONObject data = body.getJSONObject("data") == null ? body : body.getJSONObject("data");
        String companyId = firstString(data, "companyId", "companyNo");
        String personId = firstString(data, "personId", "userId", "operatorId");
        // 回调若带企业名一并落库：爱签是否返回以实际为准，带了就存，省掉之后按名称反查
        String companyName = firstString(data, "companyName", "enterpriseName", "name");
        if (StringUtils.isBlank(companyId)) {
            log.error("爱签授权回调缺少 companyId shId={} bodyKeys={}", shId, data.keySet());
            return false;
        }
        XhyOfficialDocumentAsignAuth auth = getAuthRow(shId);
        boolean needInsert = auth == null;
        XhyOfficialDocumentAsignAuth update = needInsert ? new XhyOfficialDocumentAsignAuth() : auth;
        update.setShId(shId);
        update.setAsignCompanyId(companyId);
        // 企业名随 companyId 一起落库（回调没带就保留原值，不冲掉授权时填的名字）
        if (StringUtils.isNotBlank(companyName)) {
            update.setAsignCompanyName(companyName.trim());
        }
        // personId 是盖章签署人，回调里没有就保留原值（幂等重推不应把已有值冲掉）
        if (StringUtils.isNotBlank(personId)) {
            update.setAsignPersonId(personId);
        }
        saveAuth(update, needInsert);
        log.info("爱签授权回调落库成功 shId={} companyId={} hasPersonId={}", shId, companyId, StringUtils.isNotBlank(update.getAsignPersonId()));
        return true;
    }

    @Override
    public void saveAsignCompanyName(Integer shId, String companyName) {
        String name = StringUtils.trimToEmpty(companyName);
        // authInfo 每次进页面都会调这个收敛：没有 shId / 没有名字时直接返回，不打无意义的写库
        if (shId == null || shId <= 0 || StringUtils.isBlank(name)) {
            return;
        }
        XhyOfficialDocumentAsignAuth auth = getAuthRow(shId);
        // 值没变就不写：否则每次打开页面都要刷一次 update_time
        if (auth != null && name.equals(StringUtils.trimToEmpty(auth.getAsignCompanyName()))) {
            return;
        }
        boolean needInsert = auth == null;
        XhyOfficialDocumentAsignAuth update = needInsert ? new XhyOfficialDocumentAsignAuth() : auth;
        update.setShId(shId);
        update.setAsignCompanyName(name);
        // 行不存在时先建一条只带名字的记录，companyId/personId 留给授权回调补（uk_sh 保证一协会一行）
        saveAuth(update, needInsert);
    }

    @Override
    public String getAsignCompanyId(Integer shId) {
        XhyOfficialDocumentAsignAuth auth = getAuthRow(shId);
        return auth == null ? null : StringUtils.trimToNull(auth.getAsignCompanyId());
    }

    @Override
    public String getAsignPersonId(Integer shId) {
        XhyOfficialDocumentAsignAuth auth = getAuthRow(shId);
        return auth == null ? null : StringUtils.trimToNull(auth.getAsignPersonId());
    }

    // ──────────────── 内部方法 ────────────────
    /**
     * 取授权行（一协会一行，走 uk_sh）
     */
    private XhyOfficialDocumentAsignAuth getAuthRow(Integer shId) {
        return shId == null ? null : asignAuthMapper.selectByShId(shId);
    }

    private boolean hasCompany(XhyOfficialDocumentAsignAuth auth) {
        return auth != null && StringUtils.isNotBlank(auth.getAsignCompanyId());
    }

    /**
     * 新增或更新授权行：一协会一行，靠 uk_sh 保证唯一
     */
    private void saveAuth(XhyOfficialDocumentAsignAuth record, boolean insert) {
        Date now = new Date();
        record.setUpdateTime(now);
        if (insert) {
            record.setId(null);
            record.setCreateTime(now);
            record.setDeleted(false);
            asignAuthMapper.insertSelective(record);
        } else {
            asignAuthMapper.updateByPrimaryKeySelective(record);
        }
    }

    private JSONObject queryIdentityInfoByName(String companyName) {
        Map<String, Object> query = new LinkedHashMap<>();
        query.put("companyName", companyName.trim());
        return aiQianClient.get(PATH_IDENTITY_INFO, query);
    }

    /**
     * 查授权范围/到期：爱签 data 是数组（元素为 {authorizedScope, effectiveTime, expireTime}），不是对象；
     * 个别版本会包一层对象壳，交给 asArray 按候选 key 兜底。
     */
    private JSONArray queryAuthorizedInfo(String companyId) {
        return aiQianClient.asArray(aiQianClient.getData(PATH_AUTHORIZED_INFO + companyId, null), "authorizedScopes", "scopes", "list");
    }

    /**
     * 补经办人姓名。为什么必须反查：授权回调只给 personId（爱签账号ID），也不带姓名，
     * 页面直接渲染 personId 就是一串 UUID；经办人不是本系统用户，本地用户表也补不出来。
     * <p>
     * 姓名只作展示：查不到（该 appId 无成员查询权限 / 网络失败 / 爱签侧没有这个成员）时留空，
     * 由前端回退显示 personId，且**不能**置 syncError —— 否则页面会误报"爱签同步失败"。
     */
    private void fillPersonName(Integer shId, AsignAuthInfoVo vo, String companyId) {
        String personId = StringUtils.trimToEmpty(vo.getAsignPersonId());
        // 不必查的四种情况：没有经办人、已经拿到姓名（identityInfo 的 adminName 命中）、爱签已不可用、没有企业账号
        if (StringUtils.isBlank(personId) || StringUtils.isNotBlank(vo.getAsignPersonName()) || Boolean.TRUE.equals(vo.getSyncError()) || StringUtils.isBlank(companyId)) {
            return;
        }
        try {
            vo.setAsignPersonName(StringUtils.trimToEmpty(queryPersonName(companyId, personId)));
        } catch (AiQianException e) {
            // 姓名是锦上添花：失败只记日志，认证状态与到期仍按前面查到的结果返回
            log.warn("查询爱签经办人姓名失败 shId={} companyId={} code={}", shId, companyId, e.getCode());
        }
    }

    /**
     * 企业成员查询：按 companyId + personId 精确过滤（一个企业成员可能很多，不筛就得多页翻）
     */
    private String queryPersonName(String companyId, String personId) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("companyId", companyId);
        body.put("personId", personId);
        // 分页参数显式给：爱签该接口是分页接口，缺省行为不确定
        body.put("page", 1);
        body.put("rows", 10);
        JSONArray members = aiQianClient.asArray(aiQianClient.postData(PATH_COMPANY_MEMBERS, body), "list", "records", "members");
        return parsePersonName(members, personId);
    }

    /**
     * 从企业成员列表里取 personId 的姓名：优先精确匹配 personId；
     * 个别版本元素不带 personId 时，只有一条时才敢兜底用，避免张冠李戴。
     */
    private String parsePersonName(JSONArray members, String personId) {
        if (members == null || members.isEmpty()) {
            return "";
        }
        String fallback = "";
        for (int i = 0; i < members.size(); i++) {
            Object item = members.get(i);
            // 元素必须是对象才解析：形状不对就跳过，不能让一个脏元素把整段姓名解析打挂
            if (!(item instanceof JSONObject)) {
                continue;
            }
            JSONObject member = (JSONObject) item;
            String name = StringUtils.trimToEmpty(firstString(member, "name", "personName"));
            if (StringUtils.isBlank(name)) {
                continue;
            }
            String memberPersonId = firstString(member, "personId", "id");
            if (personId.equals(memberPersonId)) {
                return name;
            }
            // 接口没回 id 时只有"唯一一条"才可信：多条无法判断哪条是经办人
            if (StringUtils.isBlank(memberPersonId) && StringUtils.isBlank(fallback)) {
                fallback = name;
            }
        }
        return fallback;
    }

    /**
     * 认证是否可用：authStatus=1 **且** authorizedIdentityInfo=1。
     * 只实名不授权时后者为 0，此时不能算可用（否则建章必失败）。
     */
    private Boolean isIdentityUsable(JSONObject identity) {
        if (identity == null || identity.isEmpty()) {
            return null;
        }
        Integer authStatus = firstInt(identity, "authStatus", "status");
        Integer authorized = firstInt(identity, "authorizedIdentityInfo", "authorized");
        return Integer.valueOf(1).equals(authStatus) && Integer.valueOf(1).equals(authorized);
    }

    /**
     * 授权到期时间：authorizedInfo 每个授权范围一条 {authorizedScope, effectiveTime, expireTime}，
     * 多个 scope 到期时间可能不同，取最晚的那个代表整体有效期（不自己算 365 天）。
     * expireTime 是毫秒时间戳，先格式化成 yyyy-MM-dd HH:mm:ss，字符串比较即等价于时间比较。
     */
    private String parseExpireTime(JSONArray authorizedScopes) {
        if (authorizedScopes == null || authorizedScopes.isEmpty()) {
            return "";
        }
        String latest = "";
        for (int i = 0; i < authorizedScopes.size(); i++) {
            Object item = authorizedScopes.get(i);
            // 元素必须是对象才解析：形状不对就跳过，不能让一个脏元素把整个认证信息接口打挂
            if (!(item instanceof JSONObject)) {
                continue;
            }
            String expire = formatAsignTime(firstString((JSONObject) item, "expireTime", "expiredTime"));
            if (StringUtils.isNotBlank(expire) && expire.compareTo(latest) > 0) {
                latest = expire;
            }
        }
        return latest;
    }

    /**
     * 爱签的时间字段格式不统一：authorizedInfo 的 expireTime 是毫秒时间戳（偶尔秒级），
     * identityInfo 的 certificationTime 是 ISO-8601（如 2026-11-20T16:29:24+08:00）。
     * 统一输出 yyyy-MM-dd HH:mm:ss；认不出的形状原样返回，避免误伤已格式化的值。
     */
    private String formatAsignTime(String raw) {
        String value = StringUtils.trimToEmpty(raw);
        if (StringUtils.isBlank(value)) {
            return value;
        }
        // 10 位（秒）/13 位（毫秒）纯数字：按时间戳换算
        if ((value.length() == 10 || value.length() == 13) && StringUtils.isNumeric(value)) {
            long timestamp = Long.parseLong(value);
            // 10 位是秒级、13 位是毫秒级，不补这个判断少一位就会展示成 1970 年
            long millis = value.length() == 10 ? timestamp * 1000L : timestamp;
            return new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(millis));
        }
        // 带 T 的 ISO-8601：有偏移量（+08:00 / Z）时先换算到服务器时区，直接截前 19 位会按字面显示、跨时区就错了
        if (value.indexOf('T') > 0) {
            try {
                return ASIGN_TIME_FORMATTER.format(OffsetDateTime.parse(value).atZoneSameInstant(ZoneId.systemDefault()));
            } catch (Exception ignored) {
                try {
                    // 少数版本不带偏移量，按本地时间直接格式化
                    return ASIGN_TIME_FORMATTER.format(LocalDateTime.parse(value));
                } catch (Exception e) {
                    // 两种都解析不了就原样返回：不能因为一个时间格式把整个认证信息接口打挂
                    return value;
                }
            }
        }
        return value;
    }

    /**
     * 到期判断：入参已由 formatAsignTime 统一成 yyyy-MM-dd HH:mm:ss，取前 8 位按日期比；仅用于前端标红，真过期以爱签 102023 为准
     */
    private boolean isExpired(String expireTime) {
        if (StringUtils.isBlank(expireTime)) {
            return false;
        }
        String normalized = expireTime.replace("-", "").replace(" ", "").replace(":", "");
        String today = new java.text.SimpleDateFormat("yyyyMMdd").format(new Date());
        return normalized.length() >= 8 && normalized.substring(0, 8).compareTo(today) < 0;
    }

    /**
     * 爱签授权完成后的回跳地址。
     * <p>
     * ⚠️ 这里给的是 console 的 `/process/document/seal`：印章管理已挪到「设置管理-基础设置」页签，
     * **该前端路由只剩一个跳转**（→ `/set/CocSet?tab=seal`）。这条前端路由不能删，
     * 否则已发出的授权回跳链接（以及用户收藏）会 404，只能让用户重新发起授权。
     */
    private String buildConsoleSealUrl() {
        String base = StringUtils.trimToEmpty(aiQianProperties.getConsoleUrl());
        return base.endsWith("/") ? base + "process/document/seal" : base + "/process/document/seal";
    }

    /**
     * 回调地址必须公网可达，并带上 shId（回调 body 无协会标识）
     */
    private String buildApiUrl(String path, Integer shId) {
        String base = StringUtils.trimToEmpty(aiQianProperties.getApiUrl());
        String prefix = base.endsWith("/") ? base.substring(0, base.length() - 1) : base;
        return prefix + path + "?shId=" + shId;
    }

    /**
     * 多候选 key 取字符串：爱签不同接口对同一含义偶有不同命名，避免写死一个就整段失效
     */
    private String firstString(JSONObject json, String... keys) {
        if (json == null) {
            return "";
        }
        for (String key : keys) {
            String value = json.getString(key);
            if (StringUtils.isNotBlank(value)) {
                return value;
            }
        }
        return "";
    }

    private Integer firstInt(JSONObject json, String... keys) {
        if (json == null) {
            return null;
        }
        for (String key : keys) {
            Integer value = json.getInteger(key);
            if (value != null) {
                return value;
            }
        }
        return null;
    }

    private Integer parseIntOrNull(String value) {
        try {
            return Integer.valueOf(StringUtils.trimToEmpty(value));
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
