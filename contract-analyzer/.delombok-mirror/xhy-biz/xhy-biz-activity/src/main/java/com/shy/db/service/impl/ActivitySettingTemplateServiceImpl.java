package com.shy.db.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.enums.HomeIconLocationEnum;
import com.shy.common.enums.SubjectEnum;
import com.shy.common.enums.UserPointEnum;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.CommonUtil;
import com.shy.db.dao.XhyActivityInfoMapper;
import com.shy.db.dao.XhyActivityMapper;
import com.shy.db.dao.XhyActivitySettingTemplateMapper;
import com.shy.db.dto.ActivitySettingTemplateAddDto;
import com.shy.db.dto.ActivitySettingTemplateSaveDto;
import com.shy.db.dto.ActivitySettingTemplateUpdateDto;
import com.shy.db.entity.XhyActivity;
import com.shy.db.entity.XhyActivityInfo;
import com.shy.db.entity.XhyActivitySettingTemplate;
import com.shy.db.entity.XhyPointRelation;
import com.shy.db.entity.XhySignUpInfo;
import com.shy.db.entity.ZpPayInvoiceSetting;
import com.shy.db.enums.ActivityTypeEnum;
import com.shy.db.enums.OrderTypeEnum;
import com.shy.db.enums.SignUpTypeEnum;
import com.shy.db.service.ActivitySettingTemplateService;
import com.shy.db.service.FormService;
import com.shy.db.service.HomeIconService;
import com.shy.db.service.PayInvoiceSettingService;
import com.shy.db.service.SignUpInfoService;
import com.shy.db.service.UserPointService;
import com.shy.db.support.ActivitySettingDefaults;
import com.shy.db.util.RegPayTimeUtils;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.ActivitySettingTemplateVo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import javax.annotation.Resource;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ActivitySettingTemplateServiceImpl implements ActivitySettingTemplateService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ActivitySettingTemplateServiceImpl.class);
    @Resource
    private XhyActivitySettingTemplateMapper templateMapper;
    @Resource
    private XhyActivityMapper activityMapper;
    @Resource
    private XhyActivityInfoMapper activityInfoMapper;
    @Resource
    private FormService formService;
    @Resource
    private SignUpInfoService signUpInfoService;
    @Resource
    private PayInvoiceSettingService payInvoiceSettingService;
    @Resource
    private UserPointService userPointService;
    @Resource
    private HomeIconService homeIconService;

    @Override
    public JSONObject getDefaults() {
        return ActivitySettingDefaults.buildSettings();
    }

    @Override
    public List<ActivitySettingTemplateVo> getList(Integer shId, Integer activityType, Integer belongType, Boolean forAdd, XhyPrincipal principal) {
        AssertUtils.notNull(shId, "shId");
        Integer belong;
        if (Boolean.TRUE.equals(forAdd)) {
            // 创建活动选模板：总会看总会模板，分支看分支机构模板
            belong = belongTypeOf(principal);
        } else {
            // 管理列表只给总会；未传所属则看全部（含分支机构模板）
            assertHqCanConfig(principal);
            belong = belongType;
        }
        ZPExample example = buildListExample(shId, activityType, belong, principal);
        List<XhyActivitySettingTemplate> rows = templateMapper.selectByExample(example);
        // tk 通常返回空列表；null 时不能 stream，避免列表接口 NPE
        if (rows == null || rows.isEmpty()) {
            return Collections.emptyList();
        }
        return rows.stream().map(this::toListVo).collect(Collectors.toList());
    }

    @Override
    public ActivitySettingTemplateVo getDetail(Integer id, Integer shId, XhyPrincipal principal) {
        XhyActivitySettingTemplate row = getOwned(id, shId);
        assertCanView(row, principal);
        return toDetailVo(row);
    }

    @Override
    public ActivitySettingTemplateVo getTemplateSnapshot(Integer id, Integer shId) {
        if (id == null || shId == null) {
            // 主题未关联模板时调用方直接走平台默认，这里不报错
            return null;
        }
        XhyActivitySettingTemplate row = templateMapper.selectByExampleLimitOne(buildOwnedExample(id, shId));
        // 与 getOwned 的区别：模板被删时返回 null 交给业务提示"模板已失效"，而不是抛"无权查看"
        return row == null ? null : toDetailVo(row);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ActivitySettingTemplateVo add(ActivitySettingTemplateAddDto dto, Long userId, XhyPrincipal principal) {
        // 分支只允许创建活动时套用，不能新建模板
        assertHqCanConfig(principal);
        int belong = resolveBelongType(dto.getBelongType(), principal);
        assertActivityType(dto.getActivityType());
        assertNameUnique(dto.getShId(), belong, dto.getActivityType(), dto.getName(), null);
        JSONObject settings;
        Long formId;
        Integer sourceId = dto.getSourceActivityId();
        if (sourceId != null) {
            Snapshot snapshot = copyFromActivity(dto.getShId(), dto.getActivityType(), sourceId);
            settings = sanitizeSettings(snapshot.settings);
            formId = snapshot.formId;
        } else {
            settings = sanitizeSettings(null);
            formId = createEmptyForm(dto.getShId(), dto.getActivityType());
        }
        Date now = new Date();
        XhyActivitySettingTemplate row = new XhyActivitySettingTemplate();
        row.setShId(dto.getShId());
        row.setName(dto.getName().trim());
        row.setBelongType(belong);
        row.setActivityType(dto.getActivityType());
        row.setFormId(formId);
        row.setSettings(settings.toJSONString());
        row.setSourceActivityId(sourceId);
        row.setCreateUserId(userId);
        row.setUpdateUserId(userId);
        row.setCreateTime(now);
        row.setUpdateTime(now);
        row.setDeleted(false);
        templateMapper.insertSelective(row);
        // 从活动生成模板时，把来源活动的「活动工具栏」(location=3) 复制成模板工具栏 (location=8)，
        // 这样新模板才有工具栏，之后套用模板建活动时才有东西可带；insert 之后 row.getId() 才可用
        if (sourceId != null) {
            homeIconService.addToolbarCopy(dto.getShId(), HomeIconLocationEnum.ACTIVITY_TOOLBAR.getType(), sourceId.longValue(), HomeIconLocationEnum.ACTIVITY_TEMPLATE_TOOLBAR.getType(), row.getId().longValue());
        }
        ActivitySettingTemplateVo vo = new ActivitySettingTemplateVo();
        vo.setId(row.getId());
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Integer id, Integer shId, ActivitySettingTemplateUpdateDto dto, Long userId, XhyPrincipal principal) {
        XhyActivitySettingTemplate row = getOwned(id, shId);
        // 改名称/所属只给总会，分支不能改模板
        assertHqCanConfig(principal);
        boolean belongChanged = dto.getBelongType() != null && !dto.getBelongType().equals(row.getBelongType());
        if (belongChanged) {
            // 仅总会能在两档之间改所属
            AssertUtils.error(isBranchAdmin(principal), "分支不能修改所属");
            row.setBelongType(resolveBelongType(dto.getBelongType(), principal));
        }
        boolean nameChanged = CommonUtil.isNotBlank(dto.getName()) && !dto.getName().trim().equals(row.getName());
        if (nameChanged) {
            row.setName(dto.getName().trim());
        }
        // 所属或名称变了都要按变更后的所属做唯一校验
        if (belongChanged || nameChanged) {
            assertNameUnique(shId, row.getBelongType(), row.getActivityType(), row.getName(), id);
        }
        // 修改只改名称/所属，formId 和设置不动；从活动复制只允许新建
        row.setUpdateUserId(userId);
        row.setUpdateTime(new Date());
        templateMapper.updateByPrimaryKeySelective(row);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveSettings(Integer id, Integer shId, ActivitySettingTemplateSaveDto dto, Long userId, XhyPrincipal principal) {
        XhyActivitySettingTemplate row = getOwned(id, shId);
        // 改设置快照只给总会
        assertHqCanConfig(principal);
        JSONObject settings = sanitizeSettings(dto.getSettings());
        // 报名缴费时段：模板保存同样做严格校验（成对、HH:mm、开始早于结束），
        // 避免绕过前端直接调接口时把倒置/半截的时段存进快照
        XhySignUpInfo regPayConfig = new XhySignUpInfo();
        regPayConfig.setRegPayStartTime(settings.getString("regPayStartTime"));
        regPayConfig.setRegPayEndTime(settings.getString("regPayEndTime"));
        RegPayTimeUtils.assertValidConfig(regPayConfig);
        boolean regPayEmpty = CommonUtil.isBlank(regPayConfig.getRegPayStartTime()) && CommonUtil.isBlank(regPayConfig.getRegPayEndTime());
        // 未配置统一落 null（快照里缺失即按平台默认"不限制"处理）
        settings.put("regPayStartTime", regPayEmpty ? null : regPayConfig.getRegPayStartTime());
        settings.put("regPayEndTime", regPayEmpty ? null : regPayConfig.getRegPayEndTime());
        row.setSettings(settings.toJSONString());
        row.setUpdateUserId(userId);
        row.setUpdateTime(new Date());
        templateMapper.updateByPrimaryKeySelective(row);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Integer id, Integer shId, Long userId, XhyPrincipal principal) {
        XhyActivitySettingTemplate row = getOwned(id, shId);
        // 删除模板只给总会
        assertHqCanConfig(principal);
        row.setDeleted(true);
        row.setUpdateUserId(userId);
        row.setUpdateTime(new Date());
        templateMapper.updateByPrimaryKeySelective(row);
        // 模板删掉后它的工具栏行就没有归属了，一并软删，避免 xhy_home_icon 里留下无主数据
        homeIconService.deleteToolbarBySubject(row.getShId(), HomeIconLocationEnum.ACTIVITY_TEMPLATE_TOOLBAR.getType(), id.longValue());
    }

    @Override
    public void saveNewActivitySettings(XhyActivity activity, XhyPrincipal principal) {
        // 添加页不提交表单 id；忽略夹带的 pendingFormId，避免直接挂模板本体
        activity.setPendingFormId(null);
        JSONObject settings = ActivitySettingDefaults.buildSettings();
        if (activity.getSettingTemplateId() != null) {
            // 套用校验看登录身份所属，不看活动表单上的 branchId
            int belong = belongTypeOf(principal);
            XhyActivitySettingTemplate row = getUsable(activity.getSettingTemplateId(), activity.getShId(), belong, activity.getActivityType());
            // parseSettings 已铺平台默认再叠快照，缺字段仍有兜底
            settings = parseSettings(row.getSettings());
            // 只记下母本 formId，copyForm 交给创建活动 dealForm，与复制活动同一路径
            if (row.getFormId() != null) {
                activity.setPendingFormId(row.getFormId());
            }
            // 模板工具栏复制到新活动（location 8 → 3）。本方法只由 addActivityWithAgenda 在
            // insert 活动之后调用（addSignUpInfo 内），此时 activity.getId() 已有值；
            // 编辑活动、复制活动都不走本方法，所以不会覆盖活动自己配的工具栏
            if (activity.getId() != null) {
                homeIconService.addToolbarCopy(activity.getShId(), HomeIconLocationEnum.ACTIVITY_TEMPLATE_TOOLBAR.getType(), row.getId().longValue(), HomeIconLocationEnum.ACTIVITY_TOOLBAR.getType(), activity.getId().longValue());
            } else {
                // 理论上不会发生；真出现时只跳过工具栏，不把建活动主流程带崩
                log.warn("套用模板建活动时活动 id 为空，跳过模板工具栏复制：shId={}, templateId={}", activity.getShId(), row.getId());
            }
        }
        Integer addNeedRegistration = activity.getNeedRegistration();
        Integer addNeedSign = activity.getNeedSign();
        Boolean addPublicStatus = activity.getPublicStatus();
        Integer addRegistrationNum = activity.getRegistrationNum();
        Boolean addShowUserNum = activity.getShowUserNum();
        Integer addPointRuleId = activity.getPointRuleId();
        String addNote = activity.getNote();
        // 添加页也能填缴费时段（参会设置里），先记下请求值，避免被模板预填覆盖
        String addRegPayStartTime = activity.getRegPayStartTime();
        String addRegPayEndTime = activity.getRegPayEndTime();
        fillActivityFromSettings(activity, settings);
        // 添加页能改的参会项以请求为准，模板只作预填
        restoreAddPageAttendFields(activity, addNeedRegistration, addNeedSign, addPublicStatus, addRegistrationNum, addShowUserNum, addPointRuleId, addNote);
        // 缴费时段同理，但判空用 null 而不是 blank：添加页会把字段一并提交（清空时是空串），
        // 空串代表管理员主动清掉了模板预填值；两个都是 null 才说明客户端没带该字段，沿用模板值
        if (addRegPayStartTime != null || addRegPayEndTime != null) {
            // 空串落库前统一成 null，避免库里同时出现 '' 和 NULL 两种“不限制”
            activity.setRegPayStartTime(CommonUtil.isBlank(addRegPayStartTime) ? null : addRegPayStartTime);
            activity.setRegPayEndTime(CommonUtil.isBlank(addRegPayEndTime) ? null : addRegPayEndTime);
        }
        // 残缺快照缺 wxPay 时按账户推断，避免创建活动被当成关微信支付
        normalizePaySetWxPay(settings);
        // 支付开票不在添加页填写，一律用模板/平台默认快照
        activity.setPaySet(settings.getJSONObject("paySet"));
        // 「不用报名」仍强制免审，高于模板/平台默认
        if (Integer.valueOf(0).equals(activity.getNeedRegistration())) {
            activity.setNeedAudit(0);
        }
    }

    private Snapshot copyFromActivity(Integer shId, Integer activityType, Integer sourceActivityId) {
        // 主键条件带 shId/未删除，避免先查出再比租户（越权窗口 + 不符合 ZPExample 封装约定）
        XhyActivity source = activityMapper.selectByExampleLimitOne(buildSourceActivityExample(shId, sourceActivityId));
        AssertUtils.error(source == null, "来源活动不存在或无权查看");
        AssertUtils.error(!activityType.equals(source.getActivityType()), "来源活动类别与模板不一致");
        XhySignUpInfo signUp = signUpInfoService.getSignUpInfoBySubjectIdAndType(sourceActivityId.longValue(), SignUpTypeEnum.ACTIVITY.getType());
        JSONObject settings = ActivitySettingDefaults.buildSettings();
        if (signUp != null) {
            fillSettingsFromSignUp(settings, signUp, source);
            fillSettingsFromActivity(settings, source);
            fillSettingsFromActivityInfo(settings, source);
            ZpPayInvoiceSetting pay = payInvoiceSettingService.getPayInvoiceSetting(shId, sourceActivityId.longValue(), OrderTypeEnum.ACTIVITY_FEE.getOrderType());
            settings.put("paySet", payToJson(pay));
            if (signUp.getFormId() != null) {
                // 新建模板必须自备表单母本；创建活动套用时再 copy，不在这里提前复制
                Long formId = formService.copyForm(signUp.getFormId(), source.getTitle());
                return new Snapshot(settings, formId);
            }
        }
        Long formId = createEmptyForm(shId, activityType);
        return new Snapshot(settings, formId);
    }

    private void fillSettingsFromSignUp(JSONObject settings, XhySignUpInfo signUp, XhyActivity source) {
        putIfPresent(settings, "needAudit", signUp.getNeedAudit());
        putIfPresent(settings, "canCancel", signUp.getCanCancel());
        putIfPresent(settings, "canMultiRegister", signUp.getCanMultiRegister());
        putIfPresent(settings, "canImportRegister", signUp.getCanImportRegister());
        putIfPresent(settings, "multiRegisterLimit", signUp.getMultiRegisterLimit());
        putIfPresent(settings, "canSelfRegister", signUp.getCanSelfRegister());
        putIfPresent(settings, "canCompanyRegister", signUp.getCanCompanyRegister());
        putIfPresent(settings, "companyAuditRequired", signUp.getCompanyAuditRequired());
        putIfPresent(settings, "canCodeBuy", signUp.getCanCodeBuy());
        putIfPresent(settings, "liveAudit", signUp.getLiveAudit());
        putIfPresent(settings, "payAfterAudit", signUp.getPayAfterAudit());
        putIfPresent(settings, "openDiscount", signUp.getOpenDiscount());
        putIfPresent(settings, "offerDiscount", signUp.getOpenOfferDiscount());
        putIfPresent(settings, "groupDiscountEnable", signUp.getGroupDiscountEnable());
        putIfPresent(settings, "groupDiscountNum", signUp.getGroupDiscountNum());
        putIfPresent(settings, "groupDiscount", signUp.getGroupDiscount());
        putIfPresent(settings, "groupPreferType", signUp.getGroupPreferType());
        putIfPresent(settings, "needRegistration", source.getNeedRegistration());
        putIfPresent(settings, "needSign", source.getNeedSign());
        putIfPresent(settings, "expertShow", signUp.getExpertShow());
        putIfPresent(settings, "blacklistTag", signUp.getBlacklistTag());
        putIfPresent(settings, "needSignCredit", signUp.getNeedSignCredit());
        Integer certAwardCondition = signUp.getCertAwardCondition();
        if (certAwardCondition == null) {
            certAwardCondition = Boolean.TRUE.equals(signUp.getNeedSignCredit()) ? 3 : 1;
        }
        settings.put("certAwardCondition", certAwardCondition);
        putIfPresent(settings, "feeRemark", signUp.getFeeRemark());
        // 报名缴费时段（每天 HH:mm）随快照保存，模板建活动时再落到报名配置行
        putIfPresent(settings, "regPayStartTime", signUp.getRegPayStartTime());
        putIfPresent(settings, "regPayEndTime", signUp.getRegPayEndTime());
        // 人数上限在报名行 registration_limit，模板字段名与添加页一致
        putIfPresent(settings, "registrationNum", signUp.getRegistrationLimit());
    }

    /**
     * 签到/界面等活动表字段；参会场景已废弃，不写入快照
     */
    private void fillSettingsFromActivity(JSONObject settings, XhyActivity source) {
        putIfPresent(settings, "publicStatus", source.getPublicStatus());
        putIfPresent(settings, "signWithCode", source.getSignWithCode());
        putIfPresent(settings, "handSigned", source.getHandSigned());
        putIfPresent(settings, "gps", source.getGps());
        putIfPresent(settings, "checkOutGps", source.getCheckOutGps());
        putIfPresent(settings, "checkRange", source.getCheckRange());
        putIfPresent(settings, "checkRepeat", source.getCheckRepeat());
        putIfPresent(settings, "checkIn", source.getCheckIn());
        putIfPresent(settings, "relateType", source.getRelateType());
        putIfPresent(settings, "showAgenda", source.getShowAgenda());
        putIfPresent(settings, "searchRegisterEnable", source.getSearchRegisterEnable());
        putIfPresent(settings, "forbidComment", source.getForbidComment());
        putIfPresent(settings, "showRegisters", source.getShowRegisters());
        putIfPresent(settings, "showRegistersType", source.getShowRegistersType());
        putIfPresent(settings, "allowDonate", source.getAllowDonate());
        putIfPresent(settings, "memberServiceId", source.getMemberServiceId());
        putIfPresent(settings, "memberServiceBtnText", source.getMemberServiceBtnText());
        putIfPresent(settings, "note", source.getNote());
        putIfPresent(settings, "showUserNum", source.getShowUserNum());
        putPointRuleFromActivity(settings, source);
        putPassCardFromActivity(settings, source);
    }

    private void fillSettingsFromActivityInfo(JSONObject settings, XhyActivity source) {
        XhyActivityInfo info = findActivityInfo(source.getShId(), source.getId());
        if (info == null) {
            return;
        }
        putIfPresent(settings, "disclaimer", info.getDisclaimer());
        putIfPresent(settings, "registrationNotice", info.getRegistrationNotice());
        putIfPresent(settings, "cancelNotice", info.getCancelNotice());
    }

    private XhyActivityInfo findActivityInfo(Integer shId, Integer activityId) {
        return activityInfoMapper.selectByExampleLimitOne(buildActivityInfoExample(shId, activityId));
    }

    private ZPExample buildActivityInfoExample(Integer shId, Integer activityId) {
        ZPExample example = new ZPExample(XhyActivityInfo.class);
        example.and().andEqualTo("shId", shId).andEqualTo("activityId", activityId).andEqualTo("deleted", false);
        return example;
    }

    private ZPExample buildSourceActivityExample(Integer shId, Integer activityId) {
        ZPExample example = new ZPExample(XhyActivity.class);
        // 活动 deleted 是 Short，与 ActivityServiceImpl 一致用 0
        example.and().andEqualTo("id", activityId).andEqualTo("shId", shId).andEqualTo("deleted", 0);
        return example;
    }

    private void putPassCardFromActivity(JSONObject settings, XhyActivity source) {
        if (CommonUtil.isBlank(source.getSignUpCardConfig())) {
            return;
        }
        try {
            settings.put("signUpCardConfig", JSON.parseObject(source.getSignUpCardConfig()));
        } catch (Exception e) {
            log.warn("parse signUpCardConfig failed activityId={}", source.getId());
        }
    }

    /**
     * 加分规则不在活动表，从积分关联反查
     */
    private void putPointRuleFromActivity(JSONObject settings, XhyActivity source) {
        if (source.getId() == null) {
            return;
        }
        XhyPointRelation relation = userPointService.findBySubjectId(source.getId().longValue(), UserPointEnum.ACTIVITY_ACTIVE.getAutoType());
        if (relation != null) {
            putIfPresent(settings, "pointRuleId", relation.getPointRuleId());
        }
    }

    /**
     * 添加页人数/加分/须知/报名方式/公开以请求为准（含显式 null/空串）。Jackson 无法区分没传和清空，前端必须把清空也提交上来
     */
    private void restoreAddPageAttendFields(XhyActivity activity, Integer needRegistration, Integer needSign, Boolean publicStatus, Integer registrationNum, Boolean showUserNum, Integer pointRuleId, String note) {
        if (needRegistration != null) {
            activity.setNeedRegistration(needRegistration);
        }
        if (needSign != null) {
            activity.setNeedSign(needSign);
        }
        if (publicStatus != null) {
            activity.setPublicStatus(publicStatus);
        }
        // 空人数/加分/须知也要覆盖，避免用户清空后仍套用模板
        activity.setRegistrationNum(registrationNum);
        if (showUserNum != null) {
            activity.setShowUserNum(showUserNum);
        }
        activity.setPointRuleId(pointRuleId);
        if (note != null) {
            activity.setNote(note);
        }
    }

    /**
     * 报名/签到/界面习惯由模板写入；不信任添加请求夹带的这些字段
     */
    private void fillActivityFromSettings(XhyActivity activity, JSONObject settings) {
        fillSignUpHabitFromSettings(activity, settings);
        fillCheckInFromSettings(activity, settings);
        fillInterfaceFromSettings(activity, settings);
        fillNoticeFromSettings(activity, settings);
    }

    private void fillSignUpHabitFromSettings(XhyActivity activity, JSONObject settings) {
        activity.setNeedAudit(settings.getInteger("needAudit"));
        activity.setCanMultiRegister(settings.getBoolean("canMultiRegister"));
        activity.setCanImportRegister(settings.getBoolean("canImportRegister"));
        activity.setCanCancel(settings.getBoolean("canCancel"));
        activity.setCanSelfRegister(settings.getBoolean("canSelfRegister"));
        activity.setCanCompanyRegister(settings.getBoolean("canCompanyRegister"));
        activity.setCompanyAuditRequired(settings.getBoolean("companyAuditRequired"));
        activity.setCanCodeBuy(settings.getBoolean("canCodeBuy"));
        activity.setLiveAudit(settings.getBoolean("liveAudit"));
        activity.setOpenDiscount(settings.getBoolean("openDiscount"));
        activity.setOpenOfferDiscount(settings.getBoolean("offerDiscount"));
        activity.setMultiRegisterLimit(settings.getInteger("multiRegisterLimit"));
        activity.setPayAfterAudit(settings.getBoolean("payAfterAudit"));
        activity.setGroupDiscountEnable(settings.getBoolean("groupDiscountEnable"));
        activity.setGroupDiscountNum(settings.getInteger("groupDiscountNum"));
        activity.setGroupDiscount(settings.getBigDecimal("groupDiscount"));
        activity.setGroupPreferType(settings.getInteger("groupPreferType"));
        activity.setNeedRegistration(settings.getInteger("needRegistration"));
        activity.setNeedSign(settings.getInteger("needSign"));
        activity.setPublicStatus(settings.getBoolean("publicStatus"));
        activity.setBlacklistTag(settings.getInteger("blacklistTag"));
        activity.setExpertShow(settings.getBoolean("expertShow"));
        activity.setFeeRemark(settings.getString("feeRemark"));
        Integer certAwardCondition = settings.getInteger("certAwardCondition");
        activity.setCertAwardCondition(certAwardCondition == null ? 1 : certAwardCondition);
        activity.setNeedSignCredit(Integer.valueOf(3).equals(certAwardCondition));
        // 报名缴费时段：快照里是 HH:mm 字符串，原样带到活动上，由 addSignUpInfo 落库
        activity.setRegPayStartTime(settings.getString("regPayStartTime"));
        activity.setRegPayEndTime(settings.getString("regPayEndTime"));
        activity.setRegistrationNum(settings.getInteger("registrationNum"));
        activity.setShowUserNum(settings.getBoolean("showUserNum"));
        Integer pointRuleId = settings.getInteger("pointRuleId");
        activity.setPointRuleId(pointRuleId != null && pointRuleId > 0 ? pointRuleId : null);
        activity.setNote(settings.getString("note"));
    }

    private void fillCheckInFromSettings(XhyActivity activity, JSONObject settings) {
        activity.setSignWithCode(settings.getBoolean("signWithCode"));
        activity.setHandSigned(settings.getInteger("handSigned"));
        activity.setGps(settings.getInteger("gps"));
        activity.setCheckOutGps(settings.getInteger("checkOutGps"));
        activity.setCheckRange(settings.getInteger("checkRange"));
        activity.setCheckRepeat(settings.getBoolean("checkRepeat"));
        activity.setCheckIn(settings.getBoolean("checkIn"));
        activity.setRelateType(settings.getInteger("relateType"));
        JSONObject card = settings.getJSONObject("signUpCardConfig");
        if (card != null) {
            activity.setSignUpCardConfig(card.toJSONString());
        }
    }

    private void fillInterfaceFromSettings(XhyActivity activity, JSONObject settings) {
        activity.setShowAgenda(settings.getBoolean("showAgenda"));
        activity.setSearchRegisterEnable(settings.getBoolean("searchRegisterEnable"));
        activity.setForbidComment(settings.getInteger("forbidComment"));
        activity.setShowRegisters(settings.getBoolean("showRegisters"));
        activity.setShowRegistersType(settings.getBoolean("showRegistersType"));
        activity.setAllowDonate(settings.getInteger("allowDonate"));
        Integer memberServiceId = settings.getInteger("memberServiceId");
        activity.setMemberServiceId(memberServiceId != null && memberServiceId > 0 ? memberServiceId : null);
        activity.setMemberServiceBtnText(settings.getString("memberServiceBtnText"));
    }

    private void fillNoticeFromSettings(XhyActivity activity, JSONObject settings) {
        activity.setDisclaimer(settings.getString("disclaimer"));
        activity.setRegistrationNotice(settings.getString("registrationNotice"));
        activity.setCancelNotice(settings.getString("cancelNotice"));
    }

    private Long createEmptyForm(Integer shId, Integer activityType) {
        // 空模板用系统字段，不再复制协会旧默认表单
        SubjectEnum subject = ActivityTypeEnum.getTypeName(activityType).getSubjectForm();
        return formService.initForm(shId, subject, 1);
    }

    private JSONObject payToJson(ZpPayInvoiceSetting pay) {
        if (pay == null) {
            return ActivitySettingDefaults.buildPaySet();
        }
        JSONObject json = (JSONObject) JSON.toJSON(pay);
        json.put("wxPay", pay.getPayAccountId() != null && pay.getPayAccountId() != -1);
        JSONObject merged = ActivitySettingDefaults.buildPaySet();
        ActivitySettingDefaults.overlayPaySet(merged, json);
        return merged;
    }

    /**
     * 已带 wxPay 则保留（明确关闭为 false）；缺省时按是否绑了账户推断
     */
    private void normalizePaySetWxPay(JSONObject settings) {
        if (settings == null) {
            return;
        }
        JSONObject paySet = settings.getJSONObject("paySet");
        if (paySet == null || paySet.get("wxPay") != null) {
            return;
        }
        Integer accountId = paySet.getInteger("payAccountId");
        paySet.put("wxPay", accountId != null && accountId != -1);
    }

    /**
     * 保存/回显共用：平台默认打底，只 overlay 白名单字段
     */
    private JSONObject sanitizeSettings(JSONObject incoming) {
        JSONObject settings = ActivitySettingDefaults.buildSettings();
        ActivitySettingDefaults.overlaySettings(settings, incoming);
        if (incoming == null || !incoming.containsKey("certAwardCondition")) {
            settings.put("certAwardCondition", Boolean.TRUE.equals(settings.getBoolean("needSignCredit")) ? 3 : 1);
        }
        Integer certAwardCondition = settings.getInteger("certAwardCondition");
        if (certAwardCondition == null || (certAwardCondition != 0 && certAwardCondition != 1 && certAwardCondition != 3)) {
            certAwardCondition = 1;
        }
        if (certAwardCondition == 3 && !Integer.valueOf(1).equals(settings.getInteger("needSign"))) {
            certAwardCondition = 1;
        }
        settings.put("certAwardCondition", certAwardCondition);
        settings.put("needSignCredit", certAwardCondition == 3);
        settings.remove("attendScene");
        normalizePaySetWxPay(settings);
        return settings;
    }

    private XhyActivitySettingTemplate getOwned(Integer id, Integer shId) {
        AssertUtils.notNull(id, "id");
        AssertUtils.notNull(shId, "shId");
        XhyActivitySettingTemplate row = templateMapper.selectByExampleLimitOne(buildOwnedExample(id, shId));
        AssertUtils.error(row == null, "模板不存在或无权查看");
        return row;
    }

    /**
     * 创建活动套用前校验：同协会、所属与活动类别一致且未删除
     */
    private XhyActivitySettingTemplate getUsable(Integer id, Integer shId, Integer belongType, Integer activityType) {
        XhyActivitySettingTemplate row = getOwned(id, shId);
        AssertUtils.error(!row.getBelongType().equals(belongType), "模板所属与当前身份不符");
        AssertUtils.error(!row.getActivityType().equals(activityType), "模板活动类别与当前创建类型不符");
        return row;
    }

    private ZPExample buildOwnedExample(Integer id, Integer shId) {
        ZPExample example = new ZPExample(XhyActivitySettingTemplate.class);
        example.and().andEqualTo("id", id).andEqualTo("shId", shId).andEqualTo("deleted", false);
        return example;
    }

    private void assertCanView(XhyActivitySettingTemplate row, XhyPrincipal principal) {
        if (isBranchAdmin(principal)) {
            AssertUtils.error(!Integer.valueOf(ActivitySettingDefaults.BELONG_BRANCH).equals(row.getBelongType()), "模板不存在或无权查看");
        }
    }

    /**
     * 模板增删改和管理列表仅总会；分支只能在创建活动时套用
     */
    private void assertHqCanConfig(XhyPrincipal principal) {
        AssertUtils.error(isBranchAdmin(principal), "仅总会可配置活动模板");
    }

    private int resolveBelongType(Integer requested, XhyPrincipal principal) {
        if (isBranchAdmin(principal)) {
            return ActivitySettingDefaults.BELONG_BRANCH;
        }
        if (requested == null) {
            return ActivitySettingDefaults.BELONG_HQ;
        }
        AssertUtils.error(!requested.equals(ActivitySettingDefaults.BELONG_HQ) && !requested.equals(ActivitySettingDefaults.BELONG_BRANCH), "所属不合法");
        return requested;
    }

    private int belongTypeOf(XhyPrincipal principal) {
        return isBranchAdmin(principal) ? ActivitySettingDefaults.BELONG_BRANCH : ActivitySettingDefaults.BELONG_HQ;
    }

    private boolean isBranchAdmin(XhyPrincipal principal) {
        Integer adminBranch = principal == null ? null : principal.getAdminBranch();
        return adminBranch != null && adminBranch != 0;
    }

    private void assertActivityType(Integer activityType) {
        AssertUtils.error(activityType == null || activityType < 1 || activityType > 6, "活动类别不合法");
    }

    private void assertNameUnique(Integer shId, Integer belongType, Integer activityType, String name, Integer excludeId) {
        ZPExample example = buildNameExample(shId, belongType, activityType, name.trim(), excludeId);
        AssertUtils.error(templateMapper.selectByExampleLimitOne(example) != null, "同所属同类别下模板名称已存在");
    }

    private ZPExample buildListExample(Integer shId, Integer activityType, Integer belong, XhyPrincipal principal) {
        ZPExample example = new ZPExample(XhyActivitySettingTemplate.class);
        ZPExample.Criteria criteria = example.and().andEqualTo("shId", shId).andEqualTo("deleted", false);
        if (isBranchAdmin(principal)) {
            criteria.andEqualTo("belongType", ActivitySettingDefaults.BELONG_BRANCH);
        } else if (belong != null) {
            criteria.andEqualTo("belongType", belong);
        }
        if (activityType != null) {
            criteria.andEqualTo("activityType", activityType);
        }
        // 列表不展示快照，避免把免责声明等富文本整包读进内存
        example.selectProperties("id", "name", "belongType", "activityType", "updateTime");
        example.orderBy("updateTime").desc();
        return example;
    }

    private ZPExample buildNameExample(Integer shId, Integer belongType, Integer activityType, String name, Integer excludeId) {
        ZPExample example = new ZPExample(XhyActivitySettingTemplate.class);
        ZPExample.Criteria criteria = example.and().andEqualTo("shId", shId).andEqualTo("belongType", belongType).andEqualTo("activityType", activityType).andEqualTo("name", name).andEqualTo("deleted", false);
        if (excludeId != null) {
            criteria.andNotEqualTo("id", excludeId);
        }
        return example;
    }

    private ActivitySettingTemplateVo toListVo(XhyActivitySettingTemplate row) {
        ActivitySettingTemplateVo vo = new ActivitySettingTemplateVo();
        vo.setId(row.getId());
        vo.setName(row.getName());
        vo.setBelongType(row.getBelongType());
        vo.setActivityType(row.getActivityType());
        vo.setUpdateTime(row.getUpdateTime());
        return vo;
    }

    private ActivitySettingTemplateVo toDetailVo(XhyActivitySettingTemplate row) {
        ActivitySettingTemplateVo vo = toListVo(row);
        vo.setFormId(row.getFormId());
        vo.setSettings(parseSettings(row.getSettings()));
        vo.setSourceActivityId(row.getSourceActivityId());
        return vo;
    }

    private JSONObject parseSettings(String json) {
        if (CommonUtil.isBlank(json)) {
            return sanitizeSettings(null);
        }
        return sanitizeSettings(JSON.parseObject(json));
    }

    private void putIfPresent(JSONObject settings, String key, Object value) {
        if (value != null) {
            settings.put(key, value);
        }
    }


    private static class Snapshot {
        private final JSONObject settings;
        private final Long formId;

        private Snapshot(JSONObject settings, Long formId) {
            this.settings = settings;
            this.formId = formId;
        }
    }
}
