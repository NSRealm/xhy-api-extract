package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.dto.bizForm.UserFormDto;
import com.shy.common.enums.EmployeeResourceEnum;
import com.shy.common.exception.BizException;
import com.shy.common.itfc.SortDragEnable;
import com.shy.common.mybatis.annotation.DataSource;
import com.shy.common.mybatis.enums.DataSourceType;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.BatchExecutor;
import com.shy.common.util.CommonUtil;
import com.shy.db.dao.XhySignUpFeeMapper;
import com.shy.db.dao.XhySignUpUserMapper;
import com.shy.db.dao.XhySignUserFeeMapper;
import com.shy.db.dto.*;
import com.shy.db.entity.*;
import com.shy.db.enums.MemberTypeEnum;
import com.shy.db.enums.OrderTypeEnum;
import com.shy.db.enums.SignUpTypeEnum;
import com.shy.db.service.*;
import com.shy.db.service.support.SignUpFeeQuerySupport;
import com.shy.db.service.support.SignUpInfoQuerySupport;
import com.shy.db.service.support.SignUpPayQuerySupport;
import com.shy.db.service.support.SignUpRequestQuerySupport;
import com.shy.db.spi.order.PayInvoiceSettingBo;
import com.shy.db.spi.order.PayInvoiceSettingSpi;
import com.shy.db.spi.order.SignUpVoucherBo;
import com.shy.db.spi.order.VoucherSpi;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.SignUpByAdminVo;
import com.shy.db.vo.SingleUserSignFeeVo;
import com.shy.db.vo.StatUserFeeVo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import tk.mybatis.mapper.entity.Example;
import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class SignUpFeeServiceImpl implements SignUpFeeService, SortDragEnable {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(SignUpFeeServiceImpl.class);
    /**
     * 会员端批量费用预览上限，与多人报名列表约定保持一致，防止一次请求携带过多人员数据。
     */
    private static final int MAX_BATCH_USER_FEE_COUNT = 50;
    private static final String DISCOUNT_SOURCE_NONE = "none";
    private static final String DISCOUNT_SOURCE_MEMBER = "member";
    private static final String DISCOUNT_SOURCE_GROUP = "group";
    private static final String DISCOUNT_SOURCE_COMPANY = "company";
    /**
     * 任职折扣来源：前端据此展示「任职X折」
     */
    private static final String DISCOUNT_SOURCE_OFFER = "offer";
    @Resource
    private XhySignUpFeeMapper feeMapper;
    @Resource
    private XhySignUserFeeMapper signUserFeeMapper;
    @Resource
    private ChamberConfigService chamberConfigService;
    @Resource
    private MemberService memberService;
    @Resource
    private MemberQueryService memberQueryService;
    @Resource
    private MemberCompanyService memberCompanyService;
    @Resource
    private ExpertQueryService expertQueryService;
    // 报名信息按 id 查询改走支撑类（只依赖 mapper）：原注入 SignUpInfoService 会与其互注成环（#4049 环2）
    @Resource
    private SignUpInfoQuerySupport signUpInfoQuerySupport;
    // 支付主体 SPI 所需费用明细查询改走支撑类：SignUpPaySubjectResolverImpl 直接依赖它（#4049 环1）
    @Resource
    private SignUpPayQuerySupport signUpPayQuerySupport;
    // 票种读写原语下沉到支撑类：SignUpInfoServiceImpl 直调它们，不再注入本服务（#4049 环1 同层横向依赖）
    @Resource
    private SignUpFeeQuerySupport signUpFeeQuerySupport;
    @Resource
    private SignUpFeeWriteSupport signUpFeeWriteSupport;
    // 报名申请单/费用行只读改走支撑类（#4049 断环：原注入 SignUpRequestService 属 L1→L2 向上依赖）
    @Resource
    private SignUpRequestQuerySupport signUpRequestQuerySupport;
    @Resource
    private ChamberService chamberService;
    @Resource
    private UserService userService;
    @Autowired
    private MemberUserService memberUserService;
    @Resource
    private XhyCompanyEmployeePermissionService companyEmployeePermissionService;
    @Resource
    private CompanyService companyService;
    @Autowired
    private VoucherSpi voucherSpi;
    @Resource
    private PayInvoiceSettingSpi payInvoiceSettingSpi;
    @Resource
    private PayNotifyService payNotifyService;
    @Resource
    private XhySignUpUserMapper signUpUserMapper;
    @Resource
    private SignUpUserBasicService signUpUserBasicService;


    private static class DiscountResult {
        private final BigDecimal discount;
        private final String source;

        private DiscountResult(BigDecimal discount, String source) {
            this.discount = discount;
            this.source = source;
        }
    }


    /**
     * 单条费用成交价、优惠来源及实际生效的比例折扣
     */
    private static class PriceResult {
        private final BigDecimal price;
        private final String source;
        private final BigDecimal appliedRate;

        private PriceResult(BigDecimal price, String source, BigDecimal appliedRate) {
            this.price = price;
            this.source = source;
            this.appliedRate = appliedRate;
        }
    }


    /**
     * 报名人是否享受会员价、最终折扣及其来源（预览与提交落库共用）
     */
    private static class MemberPriceContext {
        private final boolean memberPrice;
        private final BigDecimal memberDiscount;
        private final String discountSource;

        private MemberPriceContext(boolean memberPrice, BigDecimal memberDiscount, String discountSource) {
            this.memberPrice = memberPrice;
            this.memberDiscount = memberDiscount;
            this.discountSource = discountSource;
        }
    }


    /**
     * 单次批量预览的只读数据快照；把重复的身份、权限、折扣和券查询移到人员循环之前。
     */
    private static class BatchUserFeeContext {
        private final XhySignUpInfo signUpInfo;
        private final XhyUser loginUser;
        private final Long authenticatedUserId;
        private XhyMember loginMember;
        private boolean companyMemberLogin;
        private int signUpCount;
        private boolean multiRegister;
        private Map<String, XhyUser> userByMobile = Collections.emptyMap();
        private final Map<UserFormDto, XhyUser> attendeeByIdCard = new IdentityHashMap<>();
        private Set<Long> newlyCreatedUserIds = Collections.emptySet();
        private Map<Long, XhyUser> userById = Collections.emptyMap();
        private Map<String, Long> companyIdMap = Collections.emptyMap();
        private Map<String, XhyCompany> memberCompanyByName = Collections.emptyMap();
        private Map<Long, List<XhyMember>> companyMemberMap = Collections.emptyMap();
        private Map<Long, XhyMember> companyMemberById = Collections.emptyMap();
        private Map<Long, XhyMember> memberById = Collections.emptyMap();
        private Map<Long, ZpExpertInfo> expertMap = Collections.emptyMap();
        private Map<String, Boolean> resourceMap = Collections.emptyMap();
        private XhyGlobalConfig globalConfig;
        private ZpChamberDiscount chamberDiscount;
        private ZpChamberDiscount offerChamberDiscount;
        private Map<Long, SignUpVoucherBo> voucherMap = Collections.emptyMap();
        private List<BatchUserFeePersonContext> personContexts = Collections.emptyList();

        private BatchUserFeeContext(XhySignUpInfo signUpInfo, XhyUser loginUser) {
            this.signUpInfo = signUpInfo;
            this.loginUser = loginUser;
            // 新增的多人本人优惠只认认证会话。历史匿名链（含低于5.4的租户）保留旧计价，不凭OpenID扩权。
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            this.authenticatedUserId = authentication != null && authentication.isAuthenticated() && authentication.getPrincipal() instanceof XhyPrincipal ? ((XhyPrincipal) authentication.getPrincipal()).getUserId() : 0L;
        }
    }


    /**
     * 单个人员在批量请求中的身份快照；算价循环只读取这些字段，不再触发外部查询。
     */
    private static class BatchUserFeePersonContext {
        private final MemberPriceContext price;
        private final MemberPriceContext personalPrice;
        private final String companyName;
        private final boolean directCompanyRegister;
        private final boolean selfRegistration;
        private final boolean activityUnitPricing;

        private BatchUserFeePersonContext(MemberPriceContext price, MemberPriceContext personalPrice, String companyName, boolean directCompanyRegister, boolean selfRegistration, boolean activityUnitPricing) {
            this.price = price;
            this.personalPrice = personalPrice;
            this.companyName = companyName;
            this.directCompanyRegister = directCompanyRegister;
            this.selfRegistration = selfRegistration;
            this.activityUnitPricing = activityUnitPricing;
        }
    }

    @Override
    public Map<Long, XhySignUpFee> getFeeByIds(List<Long> feeIds) {
        if (feeIds.isEmpty()) {
            return new HashMap<>(0);
        }
        // 费用票种数量可能随多人和附加费增长，统一分批查询避免超长 IN 退化为全表扫描。
        return BatchExecutor.batch(feeIds, batch -> feeMapper.getFeeByIdsWithTypeInfo(batch)).stream().collect(Collectors.toMap(XhySignUpFee::getId, e -> e));
    }

    /**
     * 秘书处代报名 价格按实际报名人员身份计算
     */
    @DataSource(DataSourceType.WRITE)
    @Override
    public SingleUserSignFeeVo getSingleUserFee(SingleUserSignFeeDto singleUserSignFeeDto) {
        UserFormDto userInfo = singleUserSignFeeDto.getUserInfo();
        List<Long> feeIds = singleUserSignFeeDto.getMultiFees().stream().map(MultiFeeDto::getFeeId).collect(Collectors.toList());
        if (feeIds.isEmpty()) {
            return new SingleUserSignFeeVo();
        }
        Map<Long, XhySignUpFee> feeMap = getFeeByIds(feeIds);
        validateOnlineFees(feeIds, feeMap);
        // 继续教育套餐等活动票种：suId 必须与费用行上的报名配置 id 一致（客户端可能误传 subjectId）
        normalizeSuIdFromFeeRows(singleUserSignFeeDto, feeMap);
        // 票种 id 不能跨协会或跨报名事项复用；身份字段以 MMS Principal 覆盖后仍需校验目标行归属。
        validateBatchFeeOwnership(singleUserSignFeeDto.getShId(), singleUserSignFeeDto.getSuId(), feeIds, feeMap);
        // 预报名预览由服务端根据“单位报名开启 + 审核开启”确认，不能采信客户端传 isCompanyPre。
        XhySignUpInfo previewSignUpInfo = signUpInfoQuerySupport.getSignUpInfoById(singleUserSignFeeDto.getSuId());
        boolean directCompanyRegister = Boolean.TRUE.equals(singleUserSignFeeDto.getDirectCompanyRegister()) || (userInfo != null && Boolean.TRUE.equals(userInfo.getDirectCompanyRegister()));
        assertDirectCompanyPreviewAllowed(previewSignUpInfo, directCompanyRegister);
        boolean companyPrePricing = Boolean.TRUE.equals(singleUserSignFeeDto.getCompanyPre()) && previewSignUpInfo != null && Boolean.TRUE.equals(previewSignUpInfo.getCanCompanyRegister()) && Boolean.TRUE.equals(previewSignUpInfo.getCompanyAuditRequired());
        if (userInfo != null) {
            userInfo.setIsCompanyPre(companyPrePricing);
        }
        singleUserSignFeeDto.setEstimateLegacyPreCompany(singleUserSignFeeDto.isEstimateLegacyPreCompany() && userInfo != null && companyPrePricing && !directCompanyRegister && Objects.equals(previewSignUpInfo.getType(), SignUpTypeEnum.ACTIVITY.getType()) && Objects.equals(previewSignUpInfo.getShId(), singleUserSignFeeDto.getShId()) && !Boolean.TRUE.equals(previewSignUpInfo.getDeleted()));
        if (userInfo == null && feeMap.values().stream().allMatch(fee -> Objects.equals(fee.getFeeType(), -1))) {
            AssertUtils.error(singleUserSignFeeDto.getUserId() == null || singleUserSignFeeDto.getUserId() <= 0, "请先登录后补考！");
            XhySignUpInfo signUpInfo = signUpInfoQuerySupport.getSignUpInfoById(singleUserSignFeeDto.getSuId());
            AssertUtils.error(signUpInfo == null || Boolean.TRUE.equals(signUpInfo.getDeleted()) || !Objects.equals(signUpInfo.getShId(), singleUserSignFeeDto.getShId()), "未找到当前协会的报名配置！");
            validateBatchFeeOwnership(singleUserSignFeeDto.getShId(), signUpInfo.getId(), feeIds, feeMap);
            // 老版补考页面不传人员表单；与页面获取报名详情使用同一有效报名，按已保存资料算价。
            XhySignUpUser signUpUser = signUpUserBasicService.getEffectiveUser(singleUserSignFeeDto.getShId(), signUpInfo.getId(), singleUserSignFeeDto.getUserId());
            AssertUtils.error(signUpUser == null, "未找到当前用户的有效报名！");
            singleUserSignFeeDto.setUserInfo(toUserFormDto(signUpUser));
            return calMultiSignUpUserFee(singleUserSignFeeDto, feeMap);
        }
        //没有用户信息为购买企业码，此时价格使用登录人计算
        if (userInfo == null) {
            return calCompanyCodeFee(singleUserSignFeeDto, feeMap);
        } else {
            //计算付款金额
            SingleUserSignFeeVo vo = calMultiSignUpUserFee(singleUserSignFeeDto, feeMap);
            //处理代金券金额
            dealVoucher(singleUserSignFeeDto, vo);
            return vo;
        }
    }

    /**
     * @param signUpUsers 被报名对象
     * @param userId      报名提交人
     * @param memberId    报名提交人
     * @return
     */
    @DataSource(DataSourceType.WRITE)
    @Override
    public List<SingleUserSignFeeVo> getUserFee(Integer shId, Long suId, List<XhySignUpUser> signUpUsers, Long userId, Long memberId) {
        return getUserFee(shId, suId, signUpUsers, userId, memberId, false);
    }

    @DataSource(DataSourceType.WRITE)
    @Override
    public List<SingleUserSignFeeVo> getUserFee(Integer shId, Long suId, List<XhySignUpUser> signUpUsers, Long userId, Long memberId, boolean multiRegister) {
        return getUserFee(shId, suId, signUpUsers, userId, memberId, multiRegister, Collections.emptySet());
    }

    @DataSource(DataSourceType.WRITE)
    @Override
    public List<SingleUserSignFeeVo> getUserFee(Integer shId, Long suId, List<XhySignUpUser> signUpUsers, Long userId, Long memberId, boolean multiRegister, Set<Long> newlyCreatedUserIds) {
        List<SingleUserSignFeeVo> result = new ArrayList<>();
        List<Long> feeIds = signUpUsers.stream().flatMap(e -> e.getMultiFees().stream().map(MultiFeeDto::getFeeId)).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (feeIds.isEmpty()) {
            //没有票种信息
            signUpUsers.forEach(e -> {
                e.setMultiFees(null);
                e.setCost(BigDecimal.ZERO);
            });
            return null;
        }
        Map<Long, XhySignUpFee> feeMap = getFeeByIds(feeIds);
        validateOnlineFees(feeIds, feeMap);
        // 提交时同样核对票种所属协会和报名事项，避免用其它事项的票种生成报名费用。
        validateBatchFeeOwnership(shId, suId, feeIds, feeMap);
        Map<XhySignUpUser, String> discountSourceMap = new IdentityHashMap<>();
        XhySignUpInfo signUpInfo = signUpInfoQuerySupport.getSignUpInfoById(suId);
        XhyMember member = memberId == null ? null : memberService.getMemberById(memberId);
        int signUpCount = signUpUsers.size();
        List<UserFormDto> userInfos = signUpUsers.stream().map(this::toUserFormDto).collect(Collectors.toList());
        BatchUserFeeContext feeContext = prepareSignUpFeeContext(shId, signUpInfo, userInfos, userId, member, signUpCount, multiRegister || signUpCount > 1, null);
        feeContext.newlyCreatedUserIds = newlyCreatedUserIds == null ? Collections.emptySet() : newlyCreatedUserIds;
        for (int index = 0; index < signUpUsers.size(); index++) {
            XhySignUpUser e = signUpUsers.get(index);
            UserFormDto userInfo = userInfos.get(index);
            SingleUserSignFeeVo feeVo = calOnePersonSignFee(userInfo, e.getMultiFees(), feeMap, feeContext);
            e.setIsMember(feeVo.getIsMember() ? 1 : 0);
            e.setDiscount(feeVo.getDiscount().doubleValue());
            discountSourceMap.put(e, feeVo.getDiscountSource());
            dealVoucher(Collections.singletonList(e));
            e.setCost(calFeeByTotal(e.getMultiFees()));
        }
        signUpUsers.forEach(e -> {
            SingleUserSignFeeVo vo = new SingleUserSignFeeVo();
            vo.setFee(e.getCost());
            vo.setDiscount(e.getDiscount() == null ? BigDecimal.TEN : BigDecimal.valueOf(e.getDiscount()));
            vo.setDiscountSource(discountSourceMap.getOrDefault(e, DISCOUNT_SOURCE_NONE));
            vo.setIsMember(e.getIsMember() == 1);
            fillGroupPreferType(vo, signUpInfo);
            result.add(vo);
        });
        return result;
    }

    /**
     * 会员端多人报名批量费用预览：只做费用计算，不写报名记录或用户资料。
     */
    @DataSource(DataSourceType.WRITE)
    @Override
    public List<SingleUserSignFeeVo> getBatchUserFee(BatchUserSignFeeDto batchUserSignFeeDto, Long userId, Long memberId) {
        BatchUserFeeContext context = validateBatchUserFeeRequest(batchUserSignFeeDto, userId);
        List<Long> feeIds = collectBatchFeeIds(batchUserSignFeeDto.getUserFeeList());
        Map<Long, XhySignUpFee> feeMap = getFeeByIds(feeIds);
        validateBatchFeeOwnership(batchUserSignFeeDto.getShId(), batchUserSignFeeDto.getSuId(), feeIds, feeMap);
        if (feeIds.isEmpty()) {
            return buildEmptyBatchFeeResult(batchUserSignFeeDto.getUserFeeList().size());
        }
        // 先建立本次请求的只读快照，确保后续人员循环只做内存判断和金额计算。
        prepareBatchUserFeeContext(batchUserSignFeeDto, context, memberId);
        return calculateBatchUserFee(batchUserSignFeeDto, feeMap, context);
    }

    /**
     * 校验批量预览的登录人、报名配置和人员数量，所有失败都在计算前抛出，避免返回部分结果。
     */
    private BatchUserFeeContext validateBatchUserFeeRequest(BatchUserSignFeeDto dto, Long userId) {
        AssertUtils.error(dto == null, "批量费用预览参数不能为空！");
        AssertUtils.error(dto.getShId() == null || dto.getShId() <= 0, "shId不能为空！");
        AssertUtils.error(dto.getSuId() == null || dto.getSuId() <= 0, "suId不能为空！");
        AssertUtils.error(userId == null || userId <= 0, "未找到当前登录用户！");
        List<BatchUserSignFeeItemDto> userFeeList = dto.getUserFeeList();
        AssertUtils.error(CollUtil.isEmpty(userFeeList), "请传入报名人员信息！");
        AssertUtils.error(dto.getSignUpCount() == null || dto.getSignUpCount() < 1, "报名人数参数错误！");
        AssertUtils.error(dto.getSignUpCount() > MAX_BATCH_USER_FEE_COUNT, "一次最多预览{}名报名人员！", MAX_BATCH_USER_FEE_COUNT);
        // userFeeList 可能省略无票种人员，但不能比客户端声明的当前列表总人数更多。
        AssertUtils.error(userFeeList.size() > dto.getSignUpCount(), "报名人数参数错误！");
        AssertUtils.error(!Boolean.TRUE.equals(dto.getMultiRegister()), "批量费用预览必须处于多人报名流程！");
        XhyUser loginUser = userService.getById(userId);
        AssertUtils.error(loginUser == null || !Objects.equals(loginUser.getShId(), dto.getShId()), "当前登录用户不属于该协会！");
        XhySignUpInfo signUpInfo = signUpInfoQuerySupport.getSignUpInfoById(dto.getSuId());
        AssertUtils.error(signUpInfo == null || Boolean.TRUE.equals(signUpInfo.getDeleted()) || !Objects.equals(signUpInfo.getShId(), dto.getShId()), "未找到当前协会的报名配置！");
        boolean hasDirectCompanyRegister = userFeeList.stream().anyMatch(item -> Boolean.TRUE.equals(item.getDirectCompanyRegister()));
        boolean allDirectCompanyRegister = userFeeList.stream().allMatch(item -> Boolean.TRUE.equals(item.getDirectCompanyRegister()));
        assertDirectCompanyPreviewAllowed(signUpInfo, hasDirectCompanyRegister);
        if (hasDirectCompanyRegister) {
            assertDirectCompanyRepresentative(signUpInfo, userFeeList);
        }
        if (!allDirectCompanyRegister) {
            // 历史配置可能为空，按平台默认开启处理；混有普通人员的批量预览仍受多人报名开关限制。
            AssertUtils.error(Boolean.FALSE.equals(signUpInfo.getCanMultiRegister()), "当前报名事项未开启多人报名！");
            // 限报人数属于「多人报名」配置项，整批单位报名不受它约束（活动总人数上限在提交时校验）。
            Integer multiRegisterLimit = signUpInfo.getMultiRegisterLimit();
            AssertUtils.error(multiRegisterLimit != null && multiRegisterLimit > 0 && dto.getSignUpCount() > multiRegisterLimit, "报名人数超过多人报名上限！");
        }
        // 先完整校验所有人员和费用参数，再开始查询票种，保证异常时整批失败。
        userFeeList.forEach(this::validateBatchUserFeeItem);
        return new BatchUserFeeContext(signUpInfo, loginUser);
    }

    private void validateBatchUserFeeItem(BatchUserSignFeeItemDto item) {
        AssertUtils.error(item == null || item.getUserInfo() == null, "报名人员信息不能为空！");
        UserFormDto userInfo = item.getUserInfo();
        AssertUtils.error(StringUtils.isBlank(userInfo.getMobile()) && StringUtils.isBlank(userInfo.getIdCard()), "报名人员手机号/身份证不能为空！");
        AssertUtils.error(item.getMultiFees() == null, "费用信息不能为空！");
        // 票种数量在算价时会参与金额乘法，提前拦截空值或非正数，避免单项异常造成结果错位。
        item.getMultiFees().forEach(fee -> AssertUtils.error(fee == null || fee.getFeeId() == null, "费用票种不能为空！"));
        item.getMultiFees().forEach(fee -> AssertUtils.error(fee.getBuyNum() == null || fee.getBuyNum() <= 0, "费用数量必须大于0！"));
    }

    /**
     * 费用预览也必须和正式提交一样校验直接单位报名开关，避免审核开启时预览出代表单位价、提交却被拒绝。
     */
    private void assertDirectCompanyPreviewAllowed(XhySignUpInfo signUpInfo, boolean directCompanyRegister) {
        if (!directCompanyRegister) {
            return;
        }
        if (!Boolean.TRUE.equals(signUpInfo.getCanCompanyRegister())) {
            throw new ValidateException("未开启单位报名！");
        }
        if (!Boolean.FALSE.equals(signUpInfo.getCompanyAuditRequired())) {
            throw new ValidateException("单位报名审核开启，请走单位预报名！");
        }
    }

    /**
     * 直接单位报名预览仍按正式提交口径校验代表单位，避免关闭多人报名后只移除开关校验而放过缺失/混用单位。
     */
    private void assertDirectCompanyRepresentative(XhySignUpInfo signUpInfo, List<BatchUserSignFeeItemDto> userFeeList) {
        Long directCompanyId = null;
        for (BatchUserSignFeeItemDto item : userFeeList) {
            if (!Boolean.TRUE.equals(item.getDirectCompanyRegister())) {
                continue;
            }
            Long companyId = item.getCompanyId() != null && item.getCompanyId() > 0 ? item.getCompanyId() : item.getDelegateCompany();
            AssertUtils.error(companyId == null || companyId <= 0, "请选择代表单位！");
            if (directCompanyId == null) {
                directCompanyId = companyId;
            } else if (!Objects.equals(directCompanyId, companyId)) {
                throw new ValidateException("同一批单位报名必须选择同一个代表单位！");
            }
        }
        XhyCompany company = companyService.findById(directCompanyId, false);
        AssertUtils.error(company == null || !Objects.equals(company.getShId(), signUpInfo.getShId()), "代表单位不属于当前协会！");
    }

    /**
     * 收集去重后的票种 id，保持第一次出现的顺序，便于稳定复用一次票种查询结果。
     */
    private List<Long> collectBatchFeeIds(List<BatchUserSignFeeItemDto> userFeeList) {
        LinkedHashSet<Long> feeIds = new LinkedHashSet<>();
        userFeeList.forEach(item -> item.getMultiFees().forEach(fee -> feeIds.add(fee.getFeeId())));
        return new ArrayList<>(feeIds);
    }

    private void validateBatchFeeOwnership(Integer shId, Long suId, List<Long> feeIds, Map<Long, XhySignUpFee> feeMap) {
        validateOnlineFees(feeIds, feeMap);
        for (Long feeId : feeIds) {
            XhySignUpFee fee = feeMap.get(feeId);
            // 票种 id 不能跨协会或跨报名事项复用，避免只校验 suId 存在导致租户串数据。
            AssertUtils.error(!Objects.equals(fee.getShId(), shId) || !Objects.equals(fee.getSuId(), suId), "所选票种不属于当前报名事项！");
        }
    }

    private List<SingleUserSignFeeVo> calculateBatchUserFee(BatchUserSignFeeDto batchDto, Map<Long, XhySignUpFee> feeMap, BatchUserFeeContext context) {
        List<SingleUserSignFeeVo> result = new ArrayList<>(batchDto.getUserFeeList().size());
        for (int index = 0; index < batchDto.getUserFeeList().size(); index++) {
            BatchUserSignFeeItemDto item = batchDto.getUserFeeList().get(index);
            if (item.getMultiFees().isEmpty()) {
                // 无票种时沿用单人接口的零费用响应，但仍保留人员下标对应关系。
                result.add(new SingleUserSignFeeVo());
                continue;
            }
            BatchUserFeePersonContext personContext = context.personContexts.get(index);
            SingleUserSignFeeVo feeVo = calPersonFees(item.getMultiFees(), feeMap, context, personContext);
            // 券金额只从快照读取且每人重新计算，保持原有“每人独立抵扣”口径。
            dealVoucher(item.getVoucherId(), feeVo, context.voucherMap);
            result.add(feeVo);
        }
        return result;
    }

    private List<SingleUserSignFeeVo> buildEmptyBatchFeeResult(int size) {
        List<SingleUserSignFeeVo> result = new ArrayList<>(size);
        for (int index = 0; index < size; index++) {
            result.add(new SingleUserSignFeeVo());
        }
        return result;
    }

    private UserFormDto copyBatchUserInfo(UserFormDto source) {
        UserFormDto target = new UserFormDto();
        BeanUtils.copyProperties(source, target);
        // 客户端只提供人员资料，清除身份关联字段，防止伪造 userId/memberId 影响会员价判断。
        target.setShId(null);
        target.setUserId(null);
        target.setCompanyId(null);
        target.setMemberId(null);
        target.setAuthStatus(null);
        target.setIsCompanyPre(null);
        target.setContactTagId(null);
        return target;
    }

    /**
     * 预取批量算价所需的全部只读数据；人员循环不能再向数据库、远程服务或缓存发起调用。
     */
    private void prepareBatchUserFeeContext(BatchUserSignFeeDto batchDto, BatchUserFeeContext context, Long memberId) {
        context.loginMember = memberId == null ? null : memberService.getMemberById(memberId);
        context.companyMemberLogin = isActiveCompanyMember(context.loginMember);
        context.signUpCount = getSignUpCount(batchDto.getSignUpCount());
        context.multiRegister = Boolean.TRUE.equals(batchDto.getMultiRegister()) || context.signUpCount > 1;
        List<UserFormDto> userInfos = copyBatchUserInfos(batchDto);
        preloadBatchUsers(batchDto.getShId(), userInfos, context, true);
        preloadBatchCompanyData(batchDto.getShId(), userInfos, context);
        preloadBatchMemberData(context);
        preloadBatchDiscountData(batchDto.getShId(), userInfos, context);
        context.voucherMap = loadBatchVouchers(batchDto);
        context.personContexts = buildBatchPersonContexts(userInfos, context);
    }

    private List<UserFormDto> copyBatchUserInfos(BatchUserSignFeeDto batchDto) {
        List<UserFormDto> userInfos = new ArrayList<>(batchDto.getUserFeeList().size());
        for (BatchUserSignFeeItemDto item : batchDto.getUserFeeList()) {
            UserFormDto userInfo = copyBatchUserInfo(item.getUserInfo());
            userInfo.setCompanyId(item.getCompanyId() != null ? item.getCompanyId() : item.getDelegateCompany());
            userInfo.setDirectCompanyRegister(item.getDirectCompanyRegister());
            userInfos.add(userInfo);
        }
        return userInfos;
    }

    private void fillSignUpFeeCompanyName(UserFormDto userInfo) {
        // 费用预览与报名快照以实际答案为准；显式清空单位也不能借顶层旧值取得单位优惠。
        if (CollUtil.isNotEmpty(userInfo.getFormAnswers())) {
            for (FormFieldBo answer : userInfo.getFormAnswers()) {
                if (answer != null && Objects.equals(answer.getFieldProperty(), "companyName")) {
                    userInfo.setCompanyName(CollUtil.isEmpty(answer.getAnswerItems()) || answer.getAnswerItems().get(0) == null ? "" : answer.getAnswerItems().get(0).getAnswer());
                    break;
                }
            }
        }
        userInfo.setCompanyName(StringUtils.trimToEmpty(userInfo.getCompanyName()));
    }

    private BatchUserFeeContext prepareSignUpFeeContext(Integer shId, XhySignUpInfo signUpInfo, List<UserFormDto> userInfos, Long loginUserId, XhyMember loginMember, int signUpCount, boolean multiRegister, UserFormDto legacyPreAttendee) {
        // 所有报名预览和提交复用同一份资格数据，避免新账号创建前后或不同入口借用其他单位的认证。
        boolean companyMemberLogin = isActiveCompanyMember(loginMember);
        XhyUser loginUser = loginUserId != null && loginUserId > 0 ? userService.getById(loginUserId) : null;
        AssertUtils.error(loginUser != null && !Objects.equals(loginUser.getShId(), shId), "登录用户不属于当前协会！");
        BatchUserFeeContext context = new BatchUserFeeContext(signUpInfo, loginUser);
        context.loginMember = loginMember;
        context.companyMemberLogin = companyMemberLogin;
        context.signUpCount = signUpCount;
        context.multiRegister = multiRegister;
        preloadBatchUsers(shId, userInfos, context, !companyMemberLogin);
        if (legacyPreAttendee != null && legacyPreAttendee.getCompanyId() == null) {
            estimateLegacyPreCompanyId(shId, legacyPreAttendee, context);
        }
        preloadBatchCompanyData(shId, userInfos, context);
        preloadBatchMemberData(context);
        preloadBatchDiscountData(shId, userInfos, context);
        return context;
    }

    private void normalizeFeeUserMobile(UserFormDto userInfo, XhyUser loginUser) {
        if (StringUtils.isNotBlank(userInfo.getMobile())) {
            userInfo.setMobile(userInfo.getMobile().trim());
            return;
        }
        // 表单可只收身份证：命中登录人时用账号手机号加载其真实身份，保持预览与提交认人一致。
        // 其他人员仍沿用既有身份证兼容逻辑，不能用客户端 userId 领取本人优惠。
        boolean selfIdCard = loginUser != null && StringUtils.isNotBlank(userInfo.getIdCard()) && Objects.equals(userInfo.getIdCard().trim(), loginUser.getIdCard());
        userInfo.setMobile(selfIdCard && StringUtils.isNotBlank(loginUser.getMobile()) ? loginUser.getMobile() : userInfo.getIdCard());
    }

    private void preloadBatchUsers(Integer shId, List<UserFormDto> userInfos, BatchUserFeeContext context, boolean requireMobile) {
        Map<UserFormDto, String> idCardOnly = new IdentityHashMap<>();
        boolean activityPricing = isActivityPricing(context);
        boolean multiAttendeePricing = context.multiRegister && context.loginUser != null;
        for (UserFormDto userInfo : userInfos) {
            fillSignUpFeeCompanyName(userInfo);
            // 认人沿用正式提交的优先级，记录哪些表单原本未填手机号。
            if ((multiAttendeePricing || (activityPricing && (Boolean.TRUE.equals(userInfo.getDirectCompanyRegister()) || Boolean.TRUE.equals(userInfo.getIsCompanyPre())))) && StringUtils.isBlank(userInfo.getMobile()) && StringUtils.isNotBlank(userInfo.getIdCard())) {
                idCardOnly.put(userInfo, userInfo.getIdCard().trim());
            }
            normalizeFeeUserMobile(userInfo, context.loginUser);
            if (requireMobile) {
                AssertUtils.error(StringUtils.isBlank(userInfo.getMobile()), "用户手机号不能为空！");
            }
        }
        context.userByMobile = loadBatchUsersByMobile(shId, userInfos);
        context.userById = buildBatchUserIdMap(context.userByMobile, context.loginUser);
        if (!idCardOnly.isEmpty()) {
            Set<String> idCards = new LinkedHashSet<>(idCardOnly.values());
            Map<String, XhyUser> usersByIdCard = new HashMap<>(userService.getByIdCards(shId, new ArrayList<>(idCards)));
            Set<String> matchedKeys = new HashSet<>(usersByIdCard.keySet());
            for (String idCard : idCards) {
                // 批查按数据库原值建键。疑似排序规则等价的键由正式提交的同一查询复核，避免串人。
                if (!matchedKeys.contains(idCard) && matchedKeys.stream().anyMatch(key -> idCard.equalsIgnoreCase(StringUtils.stripEnd(key, " ")))) {
                    XhyUser matched = userService.getOneByIdCard(shId, idCard);
                    if (matched != null) {
                        usersByIdCard.put(idCard, matched);
                    }
                }
            }
            memberUserService.setMemberInfos(new ArrayList<>(usersByIdCard.values()));
            XhyUser loginUser = context.loginUser;
            XhyUser self = loginUser == null ? null : context.userByMobile.get(loginUser.getMobile());
            idCardOnly.forEach((info, idCard) -> {
                XhyUser attendee = usersByIdCard.get(idCard);
                if (attendee == null && self != null && Objects.equals(self.getId(), loginUser.getId()) && idCard.equals(loginUser.getIdCard())) {
                    attendee = self;
                }
                // 保留证件查无匹配的 null 结果，避免 getOrDefault 采用已查出的手机号匹配结果。
                context.attendeeByIdCard.put(info, attendee);
            });
        }
    }

    private Map<String, XhyUser> loadBatchUsersByMobile(Integer shId, List<UserFormDto> userInfos) {
        List<String> mobiles = userInfos.stream().map(UserFormDto::getMobile).filter(StringUtils::isNotBlank).distinct().collect(Collectors.toList());
        if (mobiles.isEmpty()) {
            return new HashMap<>(0);
        }
        // 一次批量加载会籍、任职和关联会员，替代每个人员的 getOneByMobile/getByIdWithMemberInfo。
        List<XhyUser> users = memberUserService.getListByMobilesWithMemberInfo(shId, mobiles);
        return users.stream().filter(e -> StringUtils.isNotBlank(e.getMobile())).collect(Collectors.toMap(XhyUser::getMobile, e -> e, (a, b) -> a));
    }

    private Map<Long, XhyUser> buildBatchUserIdMap(Map<String, XhyUser> userByMobile, XhyUser loginUser) {
        Map<Long, XhyUser> userById = new HashMap<>();
        userByMobile.values().forEach(e -> userById.put(e.getId(), e));
        if (loginUser != null) {
            // 登录人若也在报名列表中，保留批量查询得到的会籍/任职扩展信息。
            userById.putIfAbsent(loginUser.getId(), loginUser);
        }
        return userById;
    }

    private void preloadBatchCompanyData(Integer shId, List<UserFormDto> userInfos, BatchUserFeeContext context) {
        // 表单没带单位名称时，员工会员价要回退到报名人档案上的单位，所以两种名称都要预取。
        LinkedHashSet<String> companyNameSet = userInfos.stream().map(UserFormDto::getCompanyName).filter(StringUtils::isNotBlank).map(String::trim).collect(Collectors.toCollection(LinkedHashSet::new));
        context.userByMobile.values().stream().map(XhyUser::getCompanyName).filter(StringUtils::isNotBlank).map(String::trim).forEach(companyNameSet::add);
        List<String> companyNames = new ArrayList<>(companyNameSet);
        Map<String, Long> companyIdMap = companyNames.isEmpty() ? Collections.emptyMap() : companyService.getIdMapByCompanyNames(shId, companyNames);
        context.companyIdMap = companyIdMap == null ? new HashMap<>(0) : new HashMap<>(companyIdMap);
        if (!companyNames.isEmpty()) {
            List<XhyCompany> memberCompanies = memberCompanyService.getExistCompanyMemberByCompanyNames(shId, companyNames);
            context.memberCompanyByName = new HashMap<>();
            if (memberCompanies != null) {
                for (XhyCompany company : memberCompanies) {
                    if (company == null || StringUtils.isBlank(company.getCompanyName()) || company.getId() == null) {
                        continue;
                    }
                    context.memberCompanyByName.putIfAbsent(company.getCompanyName(), company);
                    context.memberCompanyByName.putIfAbsent(company.getCompanyName().trim(), company);
                    // 会员单位优先于同名非会员单位，折扣和会员价都按这家单位算。
                    context.companyIdMap.put(company.getCompanyName(), company.getId());
                    context.companyIdMap.put(company.getCompanyName().trim(), company.getId());
                }
            }
        }
        // 单位报名使用所选单位 ID。表单单位名仍供既有个人计价和特惠规则使用。
        userInfos.stream().filter(info -> Boolean.TRUE.equals(info.getDirectCompanyRegister()) || (isActivityPricing(context) && Boolean.TRUE.equals(info.getIsCompanyPre()))).map(UserFormDto::getCompanyId).filter(companyId -> companyId != null && companyId > 0).forEach(companyId -> context.companyIdMap.put("__delegate__" + companyId, companyId));
        Set<Long> companyIds = context.companyIdMap.values().stream().filter(e -> e != null && e > 0).collect(Collectors.toCollection(LinkedHashSet::new));
        if (!companyIds.isEmpty()) {
            Map<Long, List<XhyMember>> companyMemberMap = memberQueryService.getByCompanyIds(shId, new ArrayList<>(companyIds));
            context.companyMemberMap = companyMemberMap == null ? new HashMap<>(0) : companyMemberMap;
        }
    }

    /**
     * 旧包试算活动单位预报名时，归一后的单位 ID 为 {@code null} 才按登录会籍或本人档案估价。
     * 跨单位选报时，估价可能与保存金额不同。
     * 估出的单位进入同一套员工权益和个人身份比价。保存以实际选中或原记录的单位为准。
     */
    private void estimateLegacyPreCompanyId(Integer shId, UserFormDto userInfo, BatchUserFeeContext context) {
        XhyUser loginUser = context.loginUser;
        if (loginUser == null || Boolean.TRUE.equals(loginUser.getDeleted())) {
            return;
        }
        // 旧包自报和代报共用同一标记。常规代报优先按操作人关联的有效登录单位会籍估价。
        XhyMember loginMember = context.loginMember;
        if (context.companyMemberLogin && Objects.equals(shId, loginMember.getShId()) && !Boolean.TRUE.equals(loginMember.getDeleted()) && loginMember.getCompanyId() != null && loginMember.getCompanyId() > 0 && (Objects.equals(loginUser.getId(), loginMember.getUserId()) || memberUserService.getMemberUserByUserIdAndMemberId(loginMember.getId(), loginUser.getId()) != null)) {
            userInfo.setCompanyId(loginMember.getCompanyId());
            return;
        }
        XhyUser attendee = context.attendeeByIdCard.getOrDefault(userInfo, context.userByMobile.get(userInfo.getMobile()));
        if (attendee == null || !Objects.equals(loginUser.getId(), attendee.getId()) || attendee.getCompanyId() == null || attendee.getCompanyId() <= 0) {
            return;
        }
        // 表单单位名只能排除明显冲突，同名单位可能对应多个 ID，因此按档案绑定 ID 校验。
        String companyName = userInfo.getCompanyName();
        if (StringUtils.isNotBlank(companyName)) {
            XhyCompany company = companyService.findById(attendee.getCompanyId(), false);
            if (company == null || !Objects.equals(shId, company.getShId()) || Boolean.TRUE.equals(company.getDeleted()) || !StringUtils.equals(companyName, StringUtils.trimToEmpty(company.getCompanyName()))) {
                return;
            }
        }
        userInfo.setCompanyId(attendee.getCompanyId());
    }

    private void preloadBatchMemberData(BatchUserFeeContext context) {
        Map<Long, XhyMember> memberById = new HashMap<>();
        if (context.loginMember != null && context.loginMember.getId() != null) {
            memberById.put(context.loginMember.getId(), context.loginMember);
        }
        Set<Long> additionalMemberIds = new LinkedHashSet<>();
        context.userById.values().forEach(user -> {
            if (user.getMemberInfos() != null) {
                user.getMemberInfos().forEach(member -> memberById.put(member.getId(), member));
            }
        });
        context.companyMemberMap.values().stream().flatMap(Collection::stream).forEach(member -> memberById.put(member.getId(), member));
        context.memberCompanyByName.values().stream().map(XhyCompany::getMemberId).filter(e -> e != null && e > 0).forEach(additionalMemberIds::add);
        if (!additionalMemberIds.isEmpty()) {
            // 任职关联会员和单位会员统一一次 IN 查询，避免人员循环按会员逐条回查。
            List<XhyMember> additionalMembers = memberQueryService.getByMemberIds(new ArrayList<>(additionalMemberIds));
            additionalMembers.forEach(member -> memberById.put(member.getId(), member));
        }
        context.memberById = memberById;
        Map<Long, XhyMember> companyMemberById = new HashMap<>();
        context.memberCompanyByName.values().forEach(company -> {
            if (company.getId() != null && company.getMemberId() != null) {
                XhyMember member = memberById.get(company.getMemberId());
                if (member != null) {
                    companyMemberById.put(company.getId(), member);
                }
            }
        });
        // 直接单位报名的代表单位可能不在表单单位名称匹配结果里，需从 companyMemberMap 补齐有效单位会员。
        context.companyMemberMap.forEach((companyId, members) -> {
            if (companyId == null || companyId <= 0 || companyMemberById.containsKey(companyId)) {
                return;
            }
            XhyMember companyMember = members.stream().filter(member -> Objects.equals(member.getMemberType(), MemberTypeEnum.COMPANY.getMemberType())).filter(member -> isBatchMemberNotExpired(Collections.singletonList(member))).findFirst().orElse(null);
            if (companyMember != null) {
                companyMemberById.put(companyId, companyMember);
            }
        });
        context.companyMemberById = companyMemberById;
    }

    private void preloadBatchDiscountData(Integer shId, List<UserFormDto> userInfos, BatchUserFeeContext context) {
        // 权限、全球折扣和总会职务折扣均按请求预取，人员循环只读映射。
        context.resourceMap = loadBatchResourceMap(shId);
        context.globalConfig = chamberConfigService.getGlobalConfig(shId);
        if (context.globalConfig != null && Boolean.TRUE.equals(context.globalConfig.getOpenDiscount())) {
            context.chamberDiscount = chamberService.getChamberDiscount(shId);
        }
        // 任职折扣开关独立：全局开关 + 本报名事项开关同时打开才取配置，避免无谓查询
        if (context.globalConfig != null && Boolean.TRUE.equals(context.globalConfig.getOpenOfferDiscount()) && context.signUpInfo != null && Boolean.TRUE.equals(context.signUpInfo.getOpenOfferDiscount())) {
            context.offerChamberDiscount = chamberService.getOfferChamberDiscount(shId);
        }
        // 多人报名和单位报名均按被报名人的专家资格计价，即使操作人以单位会籍登录。
        boolean multiAttendeePricing = context.multiRegister && context.loginUser != null;
        boolean activityUnitAttendeePricing = isActivityPricing(context) && userInfos.stream().anyMatch(info -> Boolean.TRUE.equals(info.getIsCompanyPre()) || (Boolean.TRUE.equals(info.getDirectCompanyRegister()) && info.getCompanyId() != null && info.getCompanyId() > 0));
        if (!context.companyMemberLogin || multiAttendeePricing || activityUnitAttendeePricing) {
            Set<Long> userIds = new HashSet<>(context.userById.keySet());
            context.attendeeByIdCard.values().stream().filter(Objects::nonNull).map(XhyUser::getId).forEach(userIds::add);
            Map<Long, ZpExpertInfo> expertMap = userIds.isEmpty() ? new HashMap<>(0) : expertQueryService.getExpertMapByUserIds(new ArrayList<>(userIds));
            context.expertMap = expertMap == null ? new HashMap<>(0) : expertMap;
        }
    }

    private Map<String, Boolean> loadBatchResourceMap(Integer shId) {
        Map<String, Boolean> resourceMap = new HashMap<>(4);
        List<XhyCompanyEmployeePermission> permissionList = companyEmployeePermissionService.getCompanyEmployeePermissionList(shId);
        if (permissionList == null) {
            return resourceMap;
        }
        // 一次读取两类员工权限，并在内存中计算“继承全部会员权限”，避免每个报名人重复查权限配置。
        for (XhyCompanyEmployeePermission permission : permissionList) {
            Boolean authStatus = Objects.equals(permission.getType(), 1);
            String suffix = authStatus ? "1" : "0";
            resourceMap.put(EmployeeResourceEnum.ENJOY_MEMBER_PRICE.getResourceId() + "_" + suffix, Boolean.TRUE.equals(companyEmployeePermissionService.hasEmployeeResourceAuth(permission, EmployeeResourceEnum.ENJOY_MEMBER_PRICE.getResourceId())));
            resourceMap.put(EmployeeResourceEnum.ENJOY_MEMBER_DISCOUNT_PRICE.getResourceId() + "_" + suffix, Boolean.TRUE.equals(companyEmployeePermissionService.hasEmployeeResourceAuth(permission, EmployeeResourceEnum.ENJOY_MEMBER_DISCOUNT_PRICE.getResourceId())));
        }
        return resourceMap;
    }

    private Map<Long, SignUpVoucherBo> loadBatchVouchers(BatchUserSignFeeDto batchDto) {
        List<Long> voucherIds = batchDto.getUserFeeList().stream().map(BatchUserSignFeeItemDto::getVoucherId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (voucherIds.isEmpty()) {
            return new HashMap<>(0);
        }
        // 预览沿用原按 ID 查询的语义，只把重复单查合并成一次 IN 查询，不提前校验券归属或有效期。
        List<SignUpVoucherBo> vouchers = voucherSpi.getByIds(voucherIds);
        return vouchers.stream().filter(Objects::nonNull).collect(Collectors.toMap(SignUpVoucherBo::getId, e -> e, (a, b) -> a));
    }

    private List<BatchUserFeePersonContext> buildBatchPersonContexts(List<UserFormDto> userInfos, BatchUserFeeContext context) {
        List<BatchUserFeePersonContext> result = new ArrayList<>(userInfos.size());
        for (UserFormDto userInfo : userInfos) {
            result.add(buildBatchPersonContext(userInfo, context));
        }
        return result;
    }

    private BatchUserFeePersonContext buildBatchPersonContext(UserFormDto userInfo, BatchUserFeeContext context) {
        boolean directCompanyRegister = Boolean.TRUE.equals(userInfo.getDirectCompanyRegister());
        Long companyId = userInfo.getCompanyId() != null && userInfo.getCompanyId() > 0 ? userInfo.getCompanyId() : null;
        XhyUser user = context.userByMobile.get(userInfo.getMobile());
        XhyUser attendee = context.attendeeByIdCard.getOrDefault(userInfo, user);
        boolean companyPre = Boolean.TRUE.equals(userInfo.getIsCompanyPre());
        if (isActivityPricing(context) && (companyPre || (directCompanyRegister && companyId != null))) {
            // 活动直报和预报名共用同一口径。单位资格按所选单位和报名人核定，个人资格单独参与比价。
            MemberPriceContext unitPrice = resolveActivityUnitPrice(companyId, attendee, context);
            return new BatchUserFeePersonContext(unitPrice, resolveUnitAttendeePrice(attendee, context), userInfo.getCompanyName(), directCompanyRegister, false, true);
        }
        if (directCompanyRegister && companyId != null) {
            MemberPriceContext unitPrice = resolveDirectCompanyMemberPriceContext(companyId, context);
            return new BatchUserFeePersonContext(unitPrice, null, userInfo.getCompanyName(), true, false, false);
        }
        if (companyPre && context.companyMemberLogin) {
            String companyName = userInfo.getCompanyName();
            BigDecimal discount = getBatchDiscount(context, Collections.singletonList(context.loginMember), context.loginUser == null ? null : context.loginUser.getId(), companyName, null);
            MemberPriceContext unitPrice = new MemberPriceContext(true, discount, DISCOUNT_SOURCE_MEMBER);
            return new BatchUserFeePersonContext(unitPrice, null, companyName, false, false, false);
        }
        // 普通多人（含培训、考试）按报名人的有效关联会籍、在任任职或专家身份判断会员价资格。
        // 明确标记为多人时，名单只有本人也走多人规则。旧端未传模式时按人数识别。
        // 本人报名、后台代报名和其余预报名分支沿用既有规则。
        boolean allowEmployeeBenefits = companyPre || !context.multiRegister || context.loginUser == null;
        XhyUser pricingUser = allowEmployeeBenefits ? user : attendee;
        MemberPriceContext memberPriceContext = resolveBatchMemberPriceContext(pricingUser, userInfo.getCompanyName(), context, allowEmployeeBenefits);
        // 特惠单位减免单独判断是否为当前认证用户，与多人报名的员工权益无关。
        boolean selfRegistration = !companyPre && pricingUser != null && context.loginUser != null && context.authenticatedUserId > 0 && Objects.equals(context.authenticatedUserId, context.loginUser.getId()) && Objects.equals(context.loginUser.getId(), pricingUser.getId());
        return new BatchUserFeePersonContext(memberPriceContext, null, userInfo.getCompanyName(), false, selfRegistration, false);
    }

    private boolean isActivityPricing(BatchUserFeeContext context) {
        return context.signUpInfo != null && Objects.equals(context.signUpInfo.getType(), SignUpTypeEnum.ACTIVITY.getType());
    }

    private MemberPriceContext resolveBatchMemberPriceContext(XhyUser user, String companyName, BatchUserFeeContext context, boolean allowEmployeeBenefits) {
        boolean isMember = isBatchMember(user, companyName, context, allowEmployeeBenefits);
        if (!isMember) {
            return new MemberPriceContext(false, BigDecimal.TEN, DISCOUNT_SOURCE_NONE);
        }
        Long userId = user.getId();
        BigDecimal discount = allowEmployeeBenefits ? getBatchDiscount(context, user.getMemberInfos(), userId, companyName, null) : getBatchMemberDiscount(context, user.getMemberInfos());
        // 会员等级折/单位员工折为基准，与报名人本人在任任职折择优（此处已按会员价算价）
        DiscountResult bestDiscount = resolveBestSignUpDiscount(context, discount, DISCOUNT_SOURCE_MEMBER, user);
        return new MemberPriceContext(true, bestDiscount.discount, bestDiscount.source);
    }

    private MemberPriceContext resolveUnitAttendeePrice(XhyUser user, BatchUserFeeContext context) {
        // 员工继承权益只计入本次所选单位的报价。即使该单位没有会籍，报名人自己的资格也能单独报价。
        if (!isBatchMember(user, null, context, false)) {
            return null;
        }
        BigDecimal discount = getBatchMemberDiscount(context, user.getMemberInfos());
        DiscountResult bestDiscount = resolveBestSignUpDiscount(context, discount, DISCOUNT_SOURCE_MEMBER, user);
        return new MemberPriceContext(true, bestDiscount.discount, bestDiscount.source);
    }

    private MemberPriceContext resolveActivityUnitPrice(Long companyId, XhyUser attendee, BatchUserFeeContext context) {
        List<XhyMember> companyMembers = resolveActiveCompanyMembers(context, companyId);
        if (companyMembers.isEmpty()) {
            return new MemberPriceContext(false, BigDecimal.TEN, DISCOUNT_SOURCE_NONE);
        }
        // 预览查无档案、提交时才自动建档的人员统一按非认证员工计价，避免建档前后权益变化。
        boolean withoutUserProfile = attendee == null || context.newlyCreatedUserIds.contains(attendee.getId());
        // 代表人、联络人通常从会籍取得资格。报名人关联所选单位的有效会籍时，直接采用单位会员报价。
        boolean unitMember = !withoutUserProfile && CollUtil.isNotEmpty(attendee.getMemberInfos()) && attendee.getMemberInfos().stream().anyMatch(member -> isActiveCompanyMember(member) && Objects.equals(companyId, member.getCompanyId()));
        if (unitMember) {
            return new MemberPriceContext(true, getBatchMemberDiscount(context, companyMembers), DISCOUNT_SOURCE_MEMBER);
        }
        // 活动单位报名统一以非认证员工权益为下限，不受报名人是否建档、所属单位和认证状态限制。
        boolean unverifiedPriceAllowed = hasBatchResourceAuth(context, Boolean.FALSE, EmployeeResourceEnum.ENJOY_MEMBER_PRICE.getResourceId());
        // 本单位已认证员工还可使用认证档位；本次自动建档不因创建时绑定单位而改变预览权益。
        boolean verifiedPriceAllowed = !withoutUserProfile && Objects.equals(companyId, attendee.getCompanyId()) && Boolean.TRUE.equals(attendee.getAuthStatus()) && hasBatchResourceAuth(context, Boolean.TRUE, EmployeeResourceEnum.ENJOY_MEMBER_PRICE.getResourceId());
        if (!unverifiedPriceAllowed && !verifiedPriceAllowed) {
            return new MemberPriceContext(false, BigDecimal.TEN, DISCOUNT_SOURCE_NONE);
        }
        // 每个档位的会员价和折扣需同时开启才能使用该档折扣，避免拼接两个档位的不完整授权。
        boolean memberDiscountAllowed = (unverifiedPriceAllowed && hasBatchResourceAuth(context, Boolean.FALSE, EmployeeResourceEnum.ENJOY_MEMBER_DISCOUNT_PRICE.getResourceId())) || (verifiedPriceAllowed && hasBatchResourceAuth(context, Boolean.TRUE, EmployeeResourceEnum.ENJOY_MEMBER_DISCOUNT_PRICE.getResourceId()));
        BigDecimal discount = memberDiscountAllowed ? getBatchMemberDiscount(context, companyMembers) : BigDecimal.TEN;
        return new MemberPriceContext(true, discount, DISCOUNT_SOURCE_MEMBER);
    }

    /**
     * 其它报名类型沿用所选代表单位的整批报价。
     */
    private MemberPriceContext resolveDirectCompanyMemberPriceContext(Long delegateCompanyId, BatchUserFeeContext context) {
        Long companyMemberId = resolveDirectCompanyMemberId(delegateCompanyId, context);
        if (companyMemberId == null || companyMemberId <= 0) {
            return new MemberPriceContext(false, BigDecimal.TEN, DISCOUNT_SOURCE_NONE);
        }
        // 与旧单位预报名一致：代表单位存在有效单位会籍即可按会员价，不再要求报名人个人认证。
        BigDecimal discount = getBatchMemberDiscount(context, resolveActiveCompanyMembers(context, delegateCompanyId));
        return new MemberPriceContext(true, discount, DISCOUNT_SOURCE_MEMBER);
    }

    /**
     * 单位侧候选会籍：该公司全部有效单位会籍（单位会籍可能多条，统一按「取最优」口径，不再只取某一条）。
     */
    private List<XhyMember> resolveActiveCompanyMembers(BatchUserFeeContext context, Long companyId) {
        if (companyId == null || companyId <= 0) {
            return Collections.emptyList();
        }
        Map<Long, XhyMember> distinctMembers = new LinkedHashMap<>();
        XhyMember companyMember = context.companyMemberById.get(companyId);
        if (isActiveCompanyMember(companyMember)) {
            distinctMembers.putIfAbsent(companyMember.getId(), companyMember);
        }
        List<XhyMember> members = context.companyMemberMap.get(companyId);
        if (CollUtil.isNotEmpty(members)) {
            members.stream().filter(this::isActiveCompanyMember).forEach(member -> distinctMembers.putIfAbsent(member.getId(), member));
        }
        return new ArrayList<>(distinctMembers.values());
    }

    private Long resolveDirectCompanyMemberId(Long companyId, BatchUserFeeContext context) {
        if (companyId == null || companyId <= 0) {
            return 0L;
        }
        XhyMember companyMember = context.companyMemberById.get(companyId);
        if (companyMember == null) {
            List<XhyMember> members = context.companyMemberMap.get(companyId);
            companyMember = CollUtil.isEmpty(members) ? null : members.stream().filter(this::isActiveCompanyMember).findFirst().orElse(null);
        }
        if (companyMember == null || !isBatchMemberNotExpired(Collections.singletonList(companyMember))) {
            return 0L;
        }
        return companyMember.getId();
    }

    private boolean isBatchMember(XhyUser user, String companyName, BatchUserFeeContext context, boolean allowEmployeeBenefits) {
        if (user == null) {
            return false;
        }
        // 算价口径：本人有在任任职即按会员价算，不再要求任职关联会籍，也不校验关联会籍有效期
        if (CollUtil.isNotEmpty(user.getOffers())) {
            return true;
        }
        if (context.expertMap.containsKey(user.getId())) {
            return true;
        }
        return isBatchMemberNotExpired(user.getMemberInfos()) || (allowEmployeeBenefits && isBatchMemberByCompanyName(user, companyName, context));
    }

    private boolean isBatchMemberByCompanyName(XhyUser user, String companyName, BatchUserFeeContext context) {
        // 与会员资格判断一致：按员工自己的认证状态看「享受会员价」，不要求档案单位 id 与表单单位 id 相同。
        if (user == null || user.getAuthStatus() == null) {
            return false;
        }
        if (!hasBatchResourceAuth(context, user.getAuthStatus(), EmployeeResourceEnum.ENJOY_MEMBER_PRICE.getResourceId())) {
            return false;
        }
        XhyCompany company = findMemberCompany(context, user, companyName);
        if (company == null) {
            return false;
        }
        // 单位会员资格按单位下全部会籍判断，不能只取公司查询结果中的一条代表会籍。
        return isBatchMemberNotExpired(context.companyMemberMap.get(company.getId()));
    }

    private boolean isBatchMemberNotExpired(Collection<XhyMember> members) {
        if (members == null || members.isEmpty()) {
            return false;
        }
        Date now = new Date();
        for (XhyMember member : members) {
            if (member != null && (member.getExpireTime() == null || member.getExpireTime().after(now))) {
                return true;
            }
        }
        return false;
    }

    private boolean isActiveCompanyMember(XhyMember member) {
        return member != null && member.getMemberType() != null && MemberTypeEnum.COMPANY.getMemberType() == member.getMemberType() && isBatchMemberNotExpired(Collections.singletonList(member));
    }

    private boolean hasBatchResourceAuth(BatchUserFeeContext context, Boolean authStatus, Integer resourceId) {
        String key = resourceId + "_" + (Boolean.TRUE.equals(authStatus) ? 1 : 0);
        return Boolean.TRUE.equals(context.resourceMap.get(key));
    }

    private BigDecimal getBatchDiscount(BatchUserFeeContext context, Collection<XhyMember> members, Long userId, String companyName, Long companyIdOverride) {
        if (!Boolean.TRUE.equals(context.signUpInfo.getOpenDiscount())) {
            return BigDecimal.TEN;
        }
        BigDecimal memberDiscount = getBatchMemberDiscount(context, members);
        BigDecimal companyDiscount = getBatchCompanyDiscount(context, userId, companyName, companyIdOverride);
        return memberDiscount.compareTo(companyDiscount) > 0 ? companyDiscount : memberDiscount;
    }

    /**
     * 报名人/单位侧最优会员职务折：全部有效会籍各自按 jobId 查职务折，取折扣最小（最优）的那份。
     * 未配置该职务折的会籍返回原价，天然不参与择优；结果与入参顺序无关（同折取会籍 id 较小者），
     * 与任职折「多任职取最优」口径一致。没有可用会籍时返回原价。
     * 口径统一：个人侧传本人全部有效会籍，单位侧传该单位全部有效单位会籍，不再传"某一条会籍 id"。
     */
    private BigDecimal getBatchMemberDiscount(BatchUserFeeContext context, Collection<XhyMember> members) {
        if (!Boolean.TRUE.equals(context.signUpInfo.getOpenDiscount())) {
            return BigDecimal.TEN;
        }
        return resolveBestMemberDiscount(members, context.chamberDiscount, context.globalConfig);
    }

    /**
     * 会籍职务折择优的统一实现：会员折与任职折共用同一套「取最小折扣」口径。
     * 不再接受「指定会籍」入参：指定某一条身份没有意义，一律在传入的全部有效会籍里取最优。
     *
     * @param members        候选会籍（调用方传入的会籍集合，可能重复，此处按会籍 id 去重）
     * @param chamberDiscount 会员职务折配置
     * @param globalConfig    协会折扣总开关，未开启（或为空）时视作原价
     */
    private BigDecimal resolveBestMemberDiscount(Collection<XhyMember> members, ZpChamberDiscount chamberDiscount, XhyGlobalConfig globalConfig) {
        if (chamberDiscount == null || globalConfig == null || !Boolean.TRUE.equals(globalConfig.getOpenDiscount())) {
            return BigDecimal.TEN;
        }
        Map<Long, XhyMember> distinctMembers = new LinkedHashMap<>();
        if (!CollUtil.isEmpty(members)) {
            members.stream().filter(member -> member != null && member.getId() != null).forEach(member -> distinctMembers.putIfAbsent(member.getId(), member));
        }
        BigDecimal bestDiscount = BigDecimal.TEN;
        Long bestMemberId = null;
        for (XhyMember member : distinctMembers.values()) {
            if (!isBatchMemberNotExpired(Collections.singletonList(member))) {
                continue;
            }
            BigDecimal discount = chamberDiscount.getDiscount(member.getJobId());
            // 折扣越小越优；同折取会籍 id 较小者，保证多次算价结果稳定
            int rateCompare = discount.compareTo(bestDiscount);
            boolean isBetter = rateCompare < 0 || (rateCompare == 0 && (bestMemberId == null || member.getId() < bestMemberId));
            if (isBetter) {
                bestDiscount = discount;
                bestMemberId = member.getId();
            }
        }
        return bestDiscount;
    }

    /**
     * 报名人最终折扣：身份折（会员等级折/单位会员折/单位员工折）为基准，与报名人本人在任任职折择优，两者不叠加。
     * 用于个人维度报名报价，也用于单位报名的个人报价候选。
     * 调用方须确保本次按会员价算价（非会员价在调用前已返回原价）。
     *
     * @param baseDiscount 身份折算出的折扣
     * @param baseSource   身份折来源（不会叠加任职时返回该来源）
     * @param user         已加载在任任职的报名人
     */
    private DiscountResult resolveBestSignUpDiscount(BatchUserFeeContext context, BigDecimal baseDiscount, String baseSource, XhyUser user) {
        BigDecimal offerDiscount = getBatchOfferDiscount(context, user);
        if (offerDiscount.compareTo(baseDiscount) < 0) {
            return new DiscountResult(offerDiscount, DISCOUNT_SOURCE_OFFER);
        }
        return new DiscountResult(baseDiscount, baseSource);
    }

    /**
     * 报名人本人在任任职对应折扣：未开启任职折扣/无在任任职返回原价10；多条在任任职取折数最小（最优）。
     */
    private BigDecimal getBatchOfferDiscount(BatchUserFeeContext context, XhyUser user) {
        if (context.offerChamberDiscount == null || user == null || CollUtil.isEmpty(user.getOffers())) {
            return BigDecimal.TEN;
        }
        return user.getOffers().stream().map(XhyMemberOffer::getJobId).filter(jobId -> jobId != null && jobId > 0).map(context.offerChamberDiscount::getDiscount).min(Comparator.naturalOrder()).orElse(BigDecimal.TEN);
    }

    /**
     * 表单单位名称优先；没填时用报名人档案上的单位。名称去空格后再对会员单位。
     */
    private XhyCompany findMemberCompany(BatchUserFeeContext context, XhyUser user, String companyName) {
        String resolvedCompanyName = StringUtils.isNotBlank(companyName) ? companyName.trim() : (user == null ? "" : StringUtils.trimToEmpty(user.getCompanyName()));
        if (StringUtils.isBlank(resolvedCompanyName)) {
            return null;
        }
        XhyCompany company = context.memberCompanyByName.get(resolvedCompanyName);
        if (company == null && StringUtils.isNotBlank(companyName)) {
            company = context.memberCompanyByName.get(companyName.trim());
        }
        return company;
    }

    private BigDecimal getBatchCompanyDiscount(BatchUserFeeContext context, Long userId, String companyName, Long companyIdOverride) {
        XhyUser user = context.userById.get(userId);
        if (user == null || user.getAuthStatus() == null) {
            return BigDecimal.TEN;
        }
        Long companyId = companyIdOverride;
        if (companyId == null || companyId <= 0) {
            XhyCompany memberCompany = findMemberCompany(context, user, companyName);
            companyId = memberCompany == null ? null : memberCompany.getId();
        }
        if (companyId == null || companyId <= 0) {
            return BigDecimal.TEN;
        }
        Boolean authStatus = user.getAuthStatus();
        // 单位侧会籍统一按「该公司全部有效单位会籍取最优」，与个人侧口径一致
        List<XhyMember> companyMembers = resolveActiveCompanyMembers(context, companyId);
        if (CollUtil.isEmpty(companyMembers) || !hasBatchResourceAuth(context, authStatus, EmployeeResourceEnum.ENJOY_MEMBER_PRICE.getResourceId()) || !hasBatchResourceAuth(context, authStatus, EmployeeResourceEnum.ENJOY_MEMBER_DISCOUNT_PRICE.getResourceId())) {
            return BigDecimal.TEN;
        }
        return getBatchMemberDiscount(context, companyMembers);
    }

    /**
     * 用票种费用记录上的 su_id 校正报名配置 id，避免继续教育等场景误传事项 subjectId 导致查不到 sign_up_info、折扣计算 NPE。
     */
    private void normalizeSuIdFromFeeRows(SingleUserSignFeeDto dto, Map<Long, XhySignUpFee> feeMap) {
        if (dto == null || feeMap == null || feeMap.isEmpty()) {
            return;
        }
        Set<Long> suIds = feeMap.values().stream().map(XhySignUpFee::getSuId).filter(Objects::nonNull).collect(Collectors.toSet());
        if (suIds.isEmpty()) {
            return;
        }
        if (suIds.size() > 1) {
            throw new BizException("所选费用不属于同一报名事项！");
        }
        dto.setSuId(suIds.iterator().next());
    }

    /**
     * 校验所选票种可用。老版小程序可能缓存已下线/已删除的 feeId，需一并拦截。
     * 不在 getFeeByIds SQL 中过滤 deleted，避免影响历史订单展示票种名称。
     */
    private void validateOnlineFees(List<Long> feeIds, Map<Long, XhySignUpFee> feeMap) {
        for (Long feeId : feeIds) {
            XhySignUpFee fee = feeMap.get(feeId);
            if (fee == null || Boolean.TRUE.equals(fee.getDeleted())) {
                throw new BizException("所选票种已删除，请重新选择！");
            }
            if (Boolean.FALSE.equals(fee.getOnline())) {
                throw new BizException("所选票种已下线，请重新选择！");
            }
        }
    }

    private BigDecimal calTotalFee(List<MultiFeeDto> multiFees) {
        return multiFees.stream().map(e -> e.getChangeFee().multiply(BigDecimal.valueOf(e.getBuyNum()))).reduce(BigDecimal::add).orElse(BigDecimal.ZERO);
    }

    private BigDecimal calFeeByTotal(List<MultiFeeDto> multiFees) {
        //为兼容代金券修改计算总费用逻辑 总费用直接计算totalFee总和 各费用的totalFee放在计算费用时处理
        return multiFees.stream().map(MultiFeeDto::getTotalFee).reduce(BigDecimal::add).orElse(BigDecimal.ZERO);
    }

    /**
     * 计算企业码报名费用
     */
    private SingleUserSignFeeVo calCompanyCodeFee(SingleUserSignFeeDto singleUserSignFeeDto, Map<Long, XhySignUpFee> feeMap) {
        XhyMember member = singleUserSignFeeDto.getMemberId() == null ? null : memberService.getMemberById(singleUserSignFeeDto.getMemberId());
        String companyName = resolveCompanyName(member, singleUserSignFeeDto.getUserInfo(), null, singleUserSignFeeDto.getUserId());
        return calCompanyCodeFeeInternal(singleUserSignFeeDto, feeMap, companyName);
    }

    @DataSource(DataSourceType.WRITE)
    @Override
    public SingleUserSignFeeVo calCompanyCodeFee(Integer shId, Long suId, Long memberId, Long userId, String companyName, List<MultiFeeDto> multiFees) {
        if (CollUtil.isEmpty(multiFees)) {
            return new SingleUserSignFeeVo();
        }
        validatePositiveBuyNums(multiFees);
        List<Long> feeIds = multiFees.stream().map(MultiFeeDto::getFeeId).collect(Collectors.toList());
        Map<Long, XhySignUpFee> feeMap = getFeeByIds(feeIds);
        validateBatchFeeOwnership(shId, suId, feeIds, feeMap);
        // memberId 仅用于定位单位名称，不再作为折扣依据（折扣统一按登录人全部有效会籍择优）
        XhyMember member = memberId == null ? null : memberService.getMemberById(memberId);
        String resolvedCompanyName = resolveCompanyName(member, null, companyName, userId);
        SingleUserSignFeeDto dto = new SingleUserSignFeeDto();
        dto.setShId(shId);
        dto.setSuId(suId);
        dto.setMemberId(memberId);
        dto.setUserId(userId);
        dto.setMultiFees(multiFees);
        return calCompanyCodeFeeInternal(dto, feeMap, resolvedCompanyName);
    }

    private void validatePositiveBuyNums(List<MultiFeeDto> multiFees) {
        for (MultiFeeDto fee : multiFees) {
            AssertUtils.error(fee == null || fee.getBuyNum() == null || fee.getBuyNum() <= 0, "购买数量必须大于0！");
        }
    }

    private SingleUserSignFeeVo calCompanyCodeFeeInternal(SingleUserSignFeeDto singleUserSignFeeDto, Map<Long, XhySignUpFee> feeMap, String companyName) {
        validatePositiveBuyNums(singleUserSignFeeDto.getMultiFees());
        SingleUserSignFeeVo vo = new SingleUserSignFeeVo();
        XhySignUpInfo signUpInfo = signUpInfoQuerySupport.getSignUpInfoById(singleUserSignFeeDto.getSuId());
        // 会员价判定先行：任职折只作用于会员价，非会员价不参与择优
        boolean isMember = isMemberPrice(singleUserSignFeeDto.getUserId());
        // 会员折扣与任职折扣各自独立开关，报名人最终折扣与来源在这里统一择优（会员折按本人全部有效会籍择优）
        DiscountResult personDiscount = resolveSignUpDiscount(singleUserSignFeeDto.getShId(), singleUserSignFeeDto.getUserId(), signUpInfo == null ? null : signUpInfo.getOpenDiscount(), signUpInfo == null ? null : signUpInfo.getOpenOfferDiscount(), null, companyName, isMember);
        MemberPriceContext price = new MemberPriceContext(isMember, personDiscount.discount, personDiscount.source);
        BatchUserFeePersonContext personContext = new BatchUserFeePersonContext(price, null, companyName, false, false, false);
        calActFee(feeMap, personContext, signUpInfo, 1, singleUserSignFeeDto.getMultiFees(), false, vo);
        BigDecimal totalFee = singleUserSignFeeDto.getMultiFees().stream().map(e -> e.getChangeFee().multiply(BigDecimal.valueOf(e.getBuyNum()))).reduce(BigDecimal::add).orElse(BigDecimal.ZERO);
        vo.setFee(totalFee);
        fillGroupPreferType(vo, signUpInfo);
        return vo;
    }

    /**
     * 多人报名
     *
     * @return
     */
    @Override
    public SingleUserSignFeeVo calMultiSignUpUserFee(SingleUserSignFeeDto singleUserSignFeeDto, Map<Long, XhySignUpFee> feeMap) {
        XhyMember member = (singleUserSignFeeDto.getMemberId() == null) ? null : memberService.getMemberById(singleUserSignFeeDto.getMemberId());
        XhySignUpInfo signUpInfo = signUpInfoQuerySupport.getSignUpInfoById(singleUserSignFeeDto.getSuId());
        UserFormDto userInfo = singleUserSignFeeDto.getUserInfo();
        if (userInfo != null) {
            Long companyId = singleUserSignFeeDto.getCompanyId() != null ? singleUserSignFeeDto.getCompanyId() : singleUserSignFeeDto.getDelegateCompany();
            if (companyId != null) {
                userInfo.setCompanyId(companyId);
            }
            if (singleUserSignFeeDto.getDirectCompanyRegister() != null) {
                userInfo.setDirectCompanyRegister(singleUserSignFeeDto.getDirectCompanyRegister());
            }
        }
        BatchUserFeeContext feeContext = prepareSignUpFeeContext(singleUserSignFeeDto.getShId(), signUpInfo, Collections.singletonList(userInfo), singleUserSignFeeDto.getUserId(), member, getSignUpCount(singleUserSignFeeDto.getSignUpCount()), isMultiRegister(singleUserSignFeeDto), singleUserSignFeeDto.isEstimateLegacyPreCompany() ? userInfo : null);
        return calOnePersonSignFee(userInfo, singleUserSignFeeDto.getMultiFees(), feeMap, feeContext);
    }

    /**
     * 处理优惠券金额
     *
     * @return
     */
    public void dealVoucher(SingleUserSignFeeDto singleUserSignFeeDto, SingleUserSignFeeVo vo) {
        BigDecimal totalFee = vo.getFee();
        //如选择了代金券，扣减代金券的金额，最多扣减到0元
        BigDecimal voucherSubAmount = getVoucherSubAmount(singleUserSignFeeDto.getVoucherId());
        totalFee = totalFee.subtract(voucherSubAmount);
        totalFee = totalFee.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : totalFee;
        vo.setFee(totalFee);
    }

    private void dealVoucher(Long voucherId, SingleUserSignFeeVo vo, Map<Long, SignUpVoucherBo> voucherMap) {
        BigDecimal totalFee = vo.getFee();
        // 每个人都从同一份券快照重新取原始额度，不能在人员之间共享剩余抵扣额。
        BigDecimal voucherSubAmount = getVoucherSubAmount(voucherId, voucherMap);
        totalFee = totalFee.subtract(voucherSubAmount);
        totalFee = totalFee.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : totalFee;
        vo.setFee(totalFee);
    }

    @Override
    public void applyVoucherDiscount(List<XhySignUpUser> signUpUsers) {
        if (CollUtil.isEmpty(signUpUsers)) {
            return;
        }
        for (XhySignUpUser signUpUser : signUpUsers) {
            if (signUpUser.getVoucherId() == null || CollUtil.isEmpty(signUpUser.getMultiFees())) {
                continue;
            }
            BigDecimal grossFee = sumFeeTotal(signUpUser.getMultiFees());
            BigDecimal snapshotFee = signUpUser.getCost();
            // 历史预报名可能已把券后净额写进费用行；先按净额快照识别，避免同一张券再次抵扣。
            if (snapshotFee != null && grossFee.compareTo(snapshotFee) == 0) {
                log.warn("单位预报名费用已是净额快照，跳过重复代金券抵扣：signUserId={}, voucherId={}", signUpUser.getId(), signUpUser.getVoucherId());
                continue;
            }
            dealVoucher(Collections.singletonList(signUpUser));
            BigDecimal netFee = sumFeeTotal(signUpUser.getMultiFees());
            if (snapshotFee != null && netFee.compareTo(snapshotFee) != 0) {
                log.warn("单位预报名净额与批量重算不一致，按重算净额生成订单：signUserId={}, snapshot={}, recalculated={}", signUpUser.getId(), snapshotFee, netFee);
            }
            // 订单、支付和人员状态统一使用本次只抵扣一次后的净额。
            signUpUser.setCost(netFee);
        }
    }

    private BigDecimal sumFeeTotal(List<MultiFeeDto> multiFees) {
        return multiFees.stream().map(MultiFeeDto::getTotalFee).filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 处理优惠券金额
     */
    public void dealVoucher(List<XhySignUpUser> signUpUsers) {
        if (CollUtil.isEmpty(signUpUsers)) {
            return;
        }
        for (XhySignUpUser signUpUser : signUpUsers) {
            List<MultiFeeDto> multiFees = signUpUser.getMultiFees();
            if (CollUtil.isEmpty(multiFees)) {
                continue;
            }
            //获取代金券的金额
            BigDecimal voucherSubAmount = getVoucherSubAmount(signUpUser.getVoucherId());
            //如选择了代金券，扣减代金券的金额，最多扣减到0元
            for (MultiFeeDto multiFee : multiFees) {
                BigDecimal totalFee = multiFee.getChangeFee().multiply(BigDecimal.valueOf(multiFee.getBuyNum()));
                //扣减费用
                totalFee = totalFee.subtract(voucherSubAmount);
                totalFee = totalFee.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : totalFee;
                //减少代金券的额度
                voucherSubAmount = voucherSubAmount.subtract(multiFee.getChangeFee().multiply(BigDecimal.valueOf(multiFee.getBuyNum())));
                voucherSubAmount = voucherSubAmount.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : voucherSubAmount;
                multiFee.setTotalFee(totalFee);
            }
        }
    }

    private BigDecimal getVoucherSubAmount(Long voucherId) {
        BigDecimal voucherSubAmount = BigDecimal.valueOf(0, 2);
        if (voucherId != null) {
            SignUpVoucherBo voucher = voucherSpi.getById(voucherId);
            if (voucher != null) {
                voucherSubAmount = voucherSubAmount.add(voucher.getAmount() == null ? BigDecimal.ZERO : voucher.getAmount().setScale(2, RoundingMode.HALF_UP));
            }
        }
        return voucherSubAmount;
    }

    private BigDecimal getVoucherSubAmount(Long voucherId, Map<Long, SignUpVoucherBo> voucherMap) {
        if (voucherId == null) {
            return BigDecimal.valueOf(0, 2);
        }
        SignUpVoucherBo voucher = voucherMap.get(voucherId);
        return voucher == null || voucher.getAmount() == null ? BigDecimal.valueOf(0, 2) : voucher.getAmount().setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * 单人报名费用（预览与提交落库共用）：会员价判断 + calActFee 折扣竞争。
     */
    private SingleUserSignFeeVo calOnePersonSignFee(UserFormDto userInfo, List<MultiFeeDto> multiFees, Map<Long, XhySignUpFee> feeMap, BatchUserFeeContext feeContext) {
        return calPersonFees(multiFees, feeMap, feeContext, buildBatchPersonContext(userInfo, feeContext));
    }

    private SingleUserSignFeeVo calPersonFees(List<MultiFeeDto> multiFees, Map<Long, XhySignUpFee> feeMap, BatchUserFeeContext context, BatchUserFeePersonContext personContext) {
        SingleUserSignFeeVo vo = new SingleUserSignFeeVo();
        calActFee(feeMap, personContext, context.signUpInfo, context.signUpCount, multiFees, context.multiRegister, vo);
        vo.setFee(calTotalFee(multiFees));
        fillGroupPreferType(vo, context.signUpInfo);
        return vo;
    }

    private void fillGroupPreferType(SingleUserSignFeeVo vo, XhySignUpInfo signUpInfo) {
        if (vo == null) {
            return;
        }
        vo.setGroupPreferType(signUpInfo == null || signUpInfo.getGroupPreferType() == null ? 1 : signUpInfo.getGroupPreferType());
    }

    private UserFormDto toUserFormDto(XhySignUpUser signUpUser) {
        UserFormDto userInfo = new UserFormDto();
        userInfo.setUserId(signUpUser.getUserId());
        userInfo.setMobile(signUpUser.getMobile());
        userInfo.setIdCard(signUpUser.getIdCard());
        userInfo.setCompanyName(signUpUser.getCompanyName());
        userInfo.setCompanyId(signUpUser.getCompanyId());
        userInfo.setDirectCompanyRegister(signUpUser.getDirectCompanyRegister());
        userInfo.setIsCompanyPre(signUpUser.getIsCompanyPre());
        if (signUpUser.getFormAnswers() != null) {
            userInfo.setFormAnswers(signUpUser.getFormAnswers().getAnswers());
        }
        return userInfo;
    }

    /**
     * 逐项计算报名费用。活动单位报名的会员基价身份优先取主票，折扣摘要取实际生效的折扣。
     */
    private void calActFee(Map<Long, XhySignUpFee> feeMap, BatchUserFeePersonContext personContext, XhySignUpInfo signUpInfo, int signUpCount, List<MultiFeeDto> multiFees, boolean multiRegister, SingleUserSignFeeVo vo) {
        BigDecimal companyPreferentialAmount = resolveCompanyPreferentialAmount(signUpInfo, signUpCount, personContext.companyName, multiRegister, personContext.directCompanyRegister, personContext.selfRegistration);
        Integer groupPreferType = resolveActiveGroupPreferType(signUpInfo, signUpCount);
        MemberPriceContext price = personContext.price;
        MemberPriceContext personalPrice = personContext.personalPrice;
        DiscountResult rateDiscount = resolveBestRateDiscount(price.memberDiscount, price.discountSource, signUpInfo, groupPreferType);
        DiscountResult personalRate = personalPrice == null ? null : resolveBestRateDiscount(personalPrice.memberDiscount, personalPrice.discountSource, signUpInfo, groupPreferType);
        DiscountResult summaryRate = null;
        Boolean summaryMemberPrice = null;
        boolean hasMainTicketMemberPrice = false;
        boolean hasMainTicketRate = false;
        boolean anyGroupPriceApplied = false;
        boolean anyCompanyPreferentialApplied = false;
        for (MultiFeeDto multiFee : multiFees) {
            XhySignUpFee signUpFee = feeMap.get(multiFee.getFeeId());
            if (signUpFee == null) {
                throw new BizException("票种/费用不存在或已失效，请重新选择");
            }
            boolean mainTicket = Objects.equals(signUpFee.getFeeType(), 0);
            BigDecimal groupFee = Objects.equals(groupPreferType, 2) && mainTicket ? signUpFee.getGroupFee() : null;
            BigDecimal baseFee = price.memberPrice ? signUpFee.getMemberFee() : signUpFee.getNoMemberFee();
            PriceResult finalPrice = baseFee == null ? null : calcFeePrice(baseFee, signUpFee, price.memberDiscount, price.discountSource, rateDiscount, companyPreferentialAmount, groupFee != null);
            boolean personalPriceApplied = false;
            if (personalPrice != null && signUpFee.getMemberFee() != null) {
                // 基价和折扣开关因费用项而异，比较实际应付金额。同价时保留单位报价。
                BigDecimal personalBaseFee = signUpFee.getMemberFee();
                PriceResult personalFee = calcFeePrice(personalBaseFee, signUpFee, personalPrice.memberDiscount, personalPrice.discountSource, personalRate, companyPreferentialAmount, groupFee != null);
                if (finalPrice == null || (personalFee.price.compareTo(finalPrice.price) < 0 && (groupFee == null || personalFee.price.compareTo(groupFee) < 0))) {
                    finalPrice = personalFee;
                    baseFee = personalBaseFee;
                    personalPriceApplied = true;
                }
            }
            if (finalPrice == null) {
                continue;
            }
            if (personalPrice != null && (summaryMemberPrice == null || (mainTicket && !hasMainTicketMemberPrice))) {
                summaryMemberPrice = personalPriceApplied || price.memberPrice;
                hasMainTicketMemberPrice = mainTicket;
            }
            if (groupFee != null && groupFee.compareTo(finalPrice.price) < 0) {
                finalPrice = new PriceResult(groupFee, DISCOUNT_SOURCE_GROUP, null);
                anyGroupPriceApplied = true;
            }
            // 折扣率摘要优先取主票的生效折扣率。主票无生效折扣率时，可取附加费的生效折扣率。
            if (personContext.activityUnitPricing && finalPrice.appliedRate != null && (summaryRate == null || (mainTicket && !hasMainTicketRate))) {
                summaryRate = new DiscountResult(finalPrice.appliedRate, finalPrice.source);
                hasMainTicketRate = mainTicket;
            }
            multiFee.setChangeFee(finalPrice.price);
            multiFee.setOriginalFee(baseFee);
            multiFee.setDiscountSource(finalPrice.source);
            if (DISCOUNT_SOURCE_COMPANY.equals(finalPrice.source)) {
                anyCompanyPreferentialApplied = true;
            }
        }
        if (summaryRate == null) {
            summaryRate = personContext.activityUnitPricing ? new DiscountResult(BigDecimal.TEN, DISCOUNT_SOURCE_NONE) : rateDiscount;
        }
        String ticketDiscountSource = summaryRate.source;
        BigDecimal ticketDiscount = summaryRate.discount;
        // 最终摘要优先采用已生效的团购固定价，其次是单位定额减免，再采用折扣率摘要。
        if (anyGroupPriceApplied) {
            ticketDiscountSource = DISCOUNT_SOURCE_GROUP;
            // 价格模式下前端按 groupPreferType 展示「团购价」，discount 保持其它最优折或 10
            if (ticketDiscount == null) {
                ticketDiscount = BigDecimal.TEN;
            }
        } else if (anyCompanyPreferentialApplied) {
            ticketDiscountSource = DISCOUNT_SOURCE_COMPANY;
            ticketDiscount = companyPreferentialAmount;
        }
        vo.setIsMember(summaryMemberPrice == null ? price.memberPrice : summaryMemberPrice);
        vo.setDiscount(ticketDiscount);
        vo.setDiscountSource(ticketDiscountSource);
    }

    /**
     * 折扣比价：报名人折扣（会员等级/单位员工/任职已在上游择优）与团购折扣取更优（折数更小）。
     * 团购价格模式（groupPreferType=2）不参与折扣比价，团购价在逐项算价时单独比较。
     */
    private DiscountResult resolveBestRateDiscount(BigDecimal memberDiscount, String memberDiscountSource, XhySignUpInfo signUpInfo, Integer groupPreferType) {
        BigDecimal validMemberDiscount = getDiscountOrDefault(memberDiscount);
        BigDecimal groupDiscount = Objects.equals(groupPreferType, 1) ? getDiscountOrDefault(signUpInfo.getGroupDiscount()) : null;
        BigDecimal bestDiscount = validMemberDiscount;
        // 报名人折扣生效时沿用上游来源（会员=member、任职=offer），未生效则为 none
        String source = validMemberDiscount.compareTo(BigDecimal.TEN) < 0 ? (StringUtils.isBlank(memberDiscountSource) ? DISCOUNT_SOURCE_MEMBER : memberDiscountSource) : DISCOUNT_SOURCE_NONE;
        if (groupDiscount != null && groupDiscount.compareTo(bestDiscount) < 0) {
            bestDiscount = groupDiscount;
            source = groupDiscount.compareTo(BigDecimal.TEN) < 0 ? DISCOUNT_SOURCE_GROUP : DISCOUNT_SOURCE_NONE;
        }
        return new DiscountResult(bestDiscount, source);
    }

    /**
     * 特惠单位优惠金额。多人名单仅登录本人可享受，仍与个人/团购优惠取低；其它入口保留单人规则。
     */
    private BigDecimal resolveCompanyPreferentialAmount(XhySignUpInfo signUpInfo, Integer signUpCount, String companyName, boolean multiRegister, boolean directCompanyRegister, boolean selfRegistration) {
        if (signUpInfo == null || StringUtils.isBlank(companyName) || directCompanyRegister || (!selfRegistration && (multiRegister || getSignUpCount(signUpCount) > 1))) {
            return null;
        }
        PayInvoiceSettingBo setting = payInvoiceSettingSpi.getPayInvoiceSetting(signUpInfo.getShId(), signUpInfo.getSubjectId(), OrderTypeEnum.ACTIVITY_FEE.getOrderType());
        if (setting == null || setting.getCompanyDiscount() == null || setting.getCompanyDiscount().compareTo(BigDecimal.ZERO) < 0) {
            return null;
        }
        if (!isCompanyInDiscountList(companyName, setting.getCompanyDiscountCompanies())) {
            return null;
        }
        return setting.getCompanyDiscount();
    }

    private boolean isCompanyInDiscountList(String companyName, String companiesStr) {
        if (StringUtils.isBlank(companyName) || StringUtils.isBlank(companiesStr)) {
            return false;
        }
        String normalizedTarget = companyName.trim();
        return Arrays.stream(companiesStr.split("[,，\\n\\r]+")).map(String::trim).filter(StringUtils::isNotBlank).anyMatch(name -> name.equals(normalizedTarget));
    }

    /**
     * 计算单条费用成交价：折扣价与单位优惠金额取更低。
     *
     * @param excludeGroupRate true=团购价格模式下的非团购备选（排除团购折扣）；false=普通路径
     */
    private PriceResult calcFeePrice(BigDecimal baseFee, XhySignUpFee signUpFee, BigDecimal memberDiscount, String memberDiscountSource, DiscountResult rateDiscount, BigDecimal companyPreferentialAmount, boolean excludeGroupRate) {
        BigDecimal rateValue = resolveFeeRateDiscount(signUpFee, memberDiscount, rateDiscount, excludeGroupRate);
        String rateSource = resolveFeeRateDiscountSource(signUpFee, memberDiscount, memberDiscountSource, rateDiscount, rateValue, excludeGroupRate);
        BigDecimal ratePrice = applyRateDiscount(baseFee, rateValue);
        BigDecimal appliedRate = ratePrice.compareTo(baseFee) < 0 ? rateValue : null;
        // 附加费用不参与单位优惠金额；未开启折扣或无单位优惠时直接返回折扣价
        boolean allowCompanyPreferential = Objects.equals(signUpFee.getFeeType(), 0) && Boolean.TRUE.equals(signUpFee.getDiscountEnable()) && companyPreferentialAmount != null;
        if (!allowCompanyPreferential) {
            return new PriceResult(ratePrice, rateSource, appliedRate);
        }
        // 单位优惠价 = max(原价 - 优惠金额, 0)，与折扣价取更低
        BigDecimal companyPrice = baseFee.subtract(companyPreferentialAmount).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_EVEN);
        if (companyPrice.compareTo(ratePrice) < 0) {
            return new PriceResult(companyPrice, DISCOUNT_SOURCE_COMPANY, null);
        }
        return new PriceResult(ratePrice, rateSource, appliedRate);
    }

    /**
     * 解析费用适用折扣。主票种用最优折扣；附加费与团购备选价用报名人折扣（会员等级折与任职折已在上游择优）；excludeGroupRate 时排除团购折扣。
     */
    private BigDecimal resolveFeeRateDiscount(XhySignUpFee signUpFee, BigDecimal memberDiscount, DiscountResult rateDiscount, boolean excludeGroupRate) {
        if (!Boolean.TRUE.equals(signUpFee.getDiscountEnable())) {
            return BigDecimal.TEN;
        }
        if (!Objects.equals(signUpFee.getFeeType(), 0)) {
            return getDiscountOrDefault(memberDiscount);
        }
        if (excludeGroupRate && DISCOUNT_SOURCE_GROUP.equals(rateDiscount.source)) {
            return getDiscountOrDefault(memberDiscount);
        }
        return rateDiscount.discount;
    }

    /**
     * 与 resolveFeeRateDiscount 对应的优惠来源。
     * 附加费用/团购备选价用的是报名人最终折扣（会员等级折与任职折已择优），来源必须跟着实际生效的折扣走，
     * 不能固定按会员折返回，否则任职折会被显示成「会员折扣」。
     */
    private String resolveFeeRateDiscountSource(XhySignUpFee signUpFee, BigDecimal memberDiscount, String memberDiscountSource, DiscountResult rateDiscount, BigDecimal finalDiscount, boolean excludeGroupRate) {
        if (!Boolean.TRUE.equals(signUpFee.getDiscountEnable()) || finalDiscount.compareTo(BigDecimal.TEN) >= 0) {
            return DISCOUNT_SOURCE_NONE;
        }
        if (!Objects.equals(signUpFee.getFeeType(), 0) || (excludeGroupRate && DISCOUNT_SOURCE_GROUP.equals(rateDiscount.source))) {
            if (getDiscountOrDefault(memberDiscount).compareTo(BigDecimal.TEN) >= 0) {
                return DISCOUNT_SOURCE_NONE;
            }
            // 上游未标来源时按会员折兜底（老口径），否则沿用实际生效的来源（member/offer）
            return StringUtils.isBlank(memberDiscountSource) ? DISCOUNT_SOURCE_MEMBER : memberDiscountSource;
        }
        return rateDiscount.source;
    }

    /**
     * 按折扣折算价格；折扣为空或 >=10 表示不打折
     */
    private BigDecimal applyRateDiscount(BigDecimal fee, BigDecimal discount) {
        if (discount == null || discount.compareTo(BigDecimal.TEN) >= 0) {
            return fee;
        }
        return fee.multiply(discount).divide(BigDecimal.TEN, 2, RoundingMode.HALF_EVEN);
    }

    /**
     * 当前报名人数下实际生效的团购优惠类型。
     *
     * @return 1折扣 2价格；未开启或未达团购人数返回 null
     */
    private Integer resolveActiveGroupPreferType(XhySignUpInfo signUpInfo, Integer signUpCount) {
        if (signUpInfo == null || !Boolean.TRUE.equals(signUpInfo.getGroupDiscountEnable())) {
            return null;
        }
        int groupDiscountNum = signUpInfo.getGroupDiscountNum() == null ? 3 : signUpInfo.getGroupDiscountNum();
        if (getSignUpCount(signUpCount) < groupDiscountNum) {
            return null;
        }
        return signUpInfo.getGroupPreferType() == null ? 1 : signUpInfo.getGroupPreferType();
    }

    private BigDecimal getDiscountOrDefault(BigDecimal discount) {
        return discount == null ? BigDecimal.TEN : discount;
    }

    private boolean isMultiRegister(SingleUserSignFeeDto dto) {
        return Boolean.TRUE.equals(dto.getMultiRegister()) || getSignUpCount(dto.getSignUpCount()) > 1;
    }

    private int getSignUpCount(Integer signUpCount) {
        return signUpCount == null || signUpCount < 1 ? 1 : signUpCount;
    }

    private String resolveCompanyName(XhyMember member, UserFormDto userInfo, String explicitCompanyName, Long userId) {
        if (StringUtils.isNotBlank(explicitCompanyName)) {
            return explicitCompanyName.trim();
        }
        if (userInfo != null && StringUtils.isNotBlank(userInfo.getCompanyName())) {
            return userInfo.getCompanyName().trim();
        }
        if (userId != null) {
            XhyUser user = userService.getById(userId);
            if (user != null && StringUtils.isNotBlank(user.getCompanyName())) {
                return user.getCompanyName().trim();
            }
        }
        return resolveCompanyNameByMember(member);
    }

    private String resolveCompanyNameByMember(XhyMember member) {
        if (member == null || member.getCompanyId() == null || member.getCompanyId() <= 0) {
            return null;
        }
        XhyCompany company = companyService.findById(member.getCompanyId(), false);
        return company != null ? company.getCompanyName() : null;
    }

    @Override
    public BigDecimal getDisCount(Integer shId, Long memberId, Long userId, Long suId, String companyName) {
        Boolean openDiscount = null;
        Boolean openOfferDiscount = null;
        if (suId != null) {
            XhySignUpInfo signUpInfo = signUpInfoQuerySupport.getSignUpInfoById(suId);
            if (signUpInfo != null) {
                openDiscount = signUpInfo.getOpenDiscount();
                openOfferDiscount = signUpInfo.getOpenOfferDiscount();
            }
        }
        return getDisCount(shId, memberId, userId, openDiscount, openOfferDiscount, null, companyName);
    }

    /**
     * @deprecated 展示用折扣口径已废弃：页面折扣一律以算价接口返回的 discount/discountSource 为准（接口本身保留兼容）。
     *             memberId 不再作为折扣依据，内部统一按 userId 全部有效会籍择优。
     */
    @Deprecated
    @Override
    public BigDecimal getDisCount(Integer shId, Long memberId, Long userId, Boolean openDiscount, Boolean openOfferDiscount, Map<String, Boolean> authMap, String companyName) {
        // 任职折只作用于会员价：按同一口径判定会员价（有在任任职也算会员价；无 userId 视为非会员价）
        boolean memberPrice = isMemberPrice(userId);
        return resolveSignUpDiscount(shId, userId, openDiscount, openOfferDiscount, authMap, companyName, memberPrice).discount;
    }

    /**
     * 按报名人身份算最终折扣及来源：会员等级折/单位员工折 与 本人在任任职折择优（不叠加）。
     * 会员折不再采信传入的单个会籍 id，统一按该 userId 全部有效会籍择优（与批量算价同口径）。
     * 两个开关各自独立：openDiscount 只放行会员折，openOfferDiscount 只放行任职折；
     * 任职折与会员等级折同性质，都以会员价为基础，memberPrice=false 时不参与。
     */
    private DiscountResult resolveSignUpDiscount(Integer shId, Long userId, Boolean openDiscount, Boolean openOfferDiscount, Map<String, Boolean> authMap, String companyName, boolean memberPrice) {
        BigDecimal discount = BigDecimal.TEN;
        if (Boolean.TRUE.equals(openDiscount)) {
            // 会员职务折：本人全部有效会籍择优
            BigDecimal memberDiscount = resolveBestMemberDiscount(resolveUserMemberInfos(userId), chamberService.getChamberDiscount(shId), chamberConfigService.getGlobalConfig(shId));
            // 计算单位员工对应的折扣
            BigDecimal companyDiscount = getDiscountByCompany(shId, userId, companyName, authMap);
            discount = memberDiscount.compareTo(companyDiscount) > 0 ? companyDiscount : memberDiscount;
        }
        BigDecimal offerDiscount = getOfferDiscount(shId, userId, openOfferDiscount, memberPrice);
        if (offerDiscount.compareTo(discount) < 0) {
            return new DiscountResult(offerDiscount, DISCOUNT_SOURCE_OFFER);
        }
        return new DiscountResult(discount, DISCOUNT_SOURCE_MEMBER);
    }

    /**
     * 用户全部关联会籍（代表人会籍 + 联络人会籍），按会籍 id 去重后返回；与 member 域 setMemberInfos 的口径一致。
     * 该链路不依赖 member 域的副作用字段，避免用未加载/已过期的 identity 算价。
     */
    private Collection<XhyMember> resolveUserMemberInfos(Long userId) {
        if (userId == null || userId <= 0) {
            return Collections.emptyList();
        }
        Map<Long, XhyMember> memberMap = new LinkedHashMap<>();
        List<XhyMember> directMembers = memberQueryService.getByUserId(userId);
        if (CollUtil.isNotEmpty(directMembers)) {
            directMembers.stream().filter(member -> member != null && member.getId() != null).forEach(member -> memberMap.putIfAbsent(member.getId(), member));
        }
        Map<Long, List<XhyMember>> linkedMembers = memberUserService.getMemberInfoByUserIds(Collections.singletonList(userId));
        if (linkedMembers != null && CollUtil.isNotEmpty(linkedMembers.get(userId))) {
            linkedMembers.get(userId).stream().filter(member -> member != null && member.getId() != null).forEach(member -> memberMap.putIfAbsent(member.getId(), member));
        }
        return memberMap.values();
    }

    /**
     * 算价口径的会员价判定：原有会员资格（有效会籍/单位员工/专家等）之外，本人有在任任职也按会员价算，
     * 不再要求任职关联会籍，也不校验关联会籍有效期（与批量算价 isBatchMember 同口径）。
     */
    private boolean isMemberPrice(Long userId) {
        if (userId == null || userId <= 0) {
            return false;
        }
        if (memberService.getIsMember(userId, true)) {
            return true;
        }
        XhyUser user = memberUserService.getByIdWithMemberInfo(userId);
        return user != null && CollUtil.isNotEmpty(user.getOffers());
    }

    /**
     * 报名人本人在任任职最优折扣：任职折扣未开启/无在任任职返回原价10；多条在任任职取折数最小（最优）。
     */
    private BigDecimal getOfferDiscount(Integer shId, Long userId, Boolean openOfferDiscount, boolean memberPrice) {
        if (!memberPrice || !Boolean.TRUE.equals(openOfferDiscount) || userId == null) {
            return BigDecimal.TEN;
        }
        XhyGlobalConfig globalConfig = chamberConfigService.getGlobalConfig(shId);
        if (globalConfig == null || !Boolean.TRUE.equals(globalConfig.getOpenOfferDiscount())) {
            return BigDecimal.TEN;
        }
        ZpChamberDiscount offerChamberDiscount = chamberService.getOfferChamberDiscount(shId);
        if (offerChamberDiscount == null) {
            return BigDecimal.TEN;
        }
        XhyUser user = memberUserService.getByIdWithMemberInfo(userId);
        if (user == null || CollUtil.isEmpty(user.getOffers())) {
            return BigDecimal.TEN;
        }
        return user.getOffers().stream().map(XhyMemberOffer::getJobId).filter(jobId -> jobId != null && jobId > 0).map(offerChamberDiscount::getDiscount).min(Comparator.naturalOrder()).orElse(BigDecimal.TEN);
    }

    /**
     * 获取折扣 会员折扣是在会员价的基础上才有的 也就是如果不享受活动会员价 那就没有折扣
     * <p>
     * 无报名事项上下文（拿不到该事项的任职折扣开关），故只算会员等级/单位员工折；
     * 任职折以算价接口返回的 discountSource 为准。
     *
     * @deprecated 展示用折扣口径已废弃，页面折扣以算价接口的 discount/discountSource 为准（接口保留兼容）
     * @param shId     商会id
     * @param memberId 会员id（已不再作为折扣依据）
     * @param userId   用户id
     * @return 折扣
     */
    @Deprecated
    @Override
    public BigDecimal getDiscountByMemberIdOrUserId(Integer shId, Long memberId, Long userId) {
        Map<String, Boolean> resourceMap = companyEmployeePermissionService.getAllResourceMap(shId);
        return getDiscountByMemberIdOrUserId(shId, memberId, userId, resourceMap, null);
    }

    /**
     * 获取折扣 会员折扣是在会员价的基础上才有的 也就是如果不享受活动会员价 那就没有折扣
     *
     * @deprecated 展示用折扣口径已废弃，页面折扣以算价接口的 discount/discountSource 为准（接口保留兼容）
     * @param shId     商会id
     * @param memberId 会员id（已不再作为折扣依据）
     * @param userId   用户id
     * @param authMap  权限map
     * @return 折扣
     */
    @Deprecated
    @Override
    public BigDecimal getDiscountByMemberIdOrUserId(Integer shId, Long memberId, Long userId, Map<String, Boolean> authMap, String companyName) {
        // 会员折统一按用户全部有效会籍择优，不再采信传入的会员 id
        Collection<XhyMember> members = resolveUserMemberInfos(userId);
        BigDecimal memberDiscount = resolveBestMemberDiscount(members, chamberService.getChamberDiscount(shId), chamberConfigService.getGlobalConfig(shId));
        // 计算单位员工对应的折扣
        BigDecimal companyDiscount = getDiscountByCompany(shId, userId, companyName, authMap);
        return memberDiscount.compareTo(companyDiscount) > 0 ? companyDiscount : memberDiscount;
    }

    private BigDecimal getDiscountByCompany(Integer shId, Long userId, String companyName, Map<String, Boolean> authMap) {
        Long companyId = null;
        if (CommonUtil.isNotBlank(companyName)) {
            XhyCompany company = companyService.getExistByCompanyName(shId, companyName);
            if (company != null) {
                companyId = company.getId();
            }
        }
        Boolean authStatus = false;
        if (userId != null) {
            XhyUser user = userService.getById(userId);
            if (companyId == null || companyId == 0L) {
                // 查询用户
                if (user != null && Objects.equals(user.getDeleted(), false)) {
                    // 获取关联单位
                    companyId = user.getCompanyId();
                    if (Objects.equals(companyName, user.getCompanyName())) {
                        authStatus = user.getAuthStatus();
                    }
                }
            }
        }
        if (companyId == null || companyId == 0L) {
            return BigDecimal.TEN;
        }
        // 查询单位的会员身份
        XhyMember companyMember = memberService.getByCompanyId(companyId);
        if (companyMember == null) {
            return BigDecimal.TEN;
        }
        // 查询单位员工是否开启了会员价
        String memberPriceKey = EmployeeResourceEnum.ENJOY_MEMBER_PRICE.getResourceId() + "_" + (authStatus ? 1 : 0);
        Boolean hasMemberPriceAuthority = authMap != null && authMap.containsKey(memberPriceKey) ? authMap.get(memberPriceKey) : companyEmployeePermissionService.hasEmployeeResourceAuth(shId, authStatus, EmployeeResourceEnum.ENJOY_MEMBER_PRICE.getResourceId());
        if (!hasMemberPriceAuthority) {
            return BigDecimal.TEN;
        }
        // 查询单位员工是否开启了会员折扣
        String discountKey = EmployeeResourceEnum.ENJOY_MEMBER_DISCOUNT_PRICE.getResourceId() + "_" + (authStatus ? 1 : 0);
        Boolean hasDiscountAuthority = authMap != null && authMap.containsKey(discountKey) ? authMap.get(discountKey) : companyEmployeePermissionService.hasEmployeeResourceAuth(shId, authStatus, EmployeeResourceEnum.ENJOY_MEMBER_DISCOUNT_PRICE.getResourceId());
        if (hasDiscountAuthority) {
            return getDiscountByMemberId(companyMember.getId(), shId);
        }
        return BigDecimal.TEN;
    }

    @Override
    public BigDecimal getDiscountByMemberId(Long memberId, Integer shId) {
        XhyGlobalConfig globalConfig = chamberConfigService.getGlobalConfig(shId);
        ZpChamberDiscount chamberDiscount = null;
        Integer jobId = null;
        if (globalConfig != null && globalConfig.getOpenDiscount()) {
            //获取总会职务
            XhyMember member = memberService.getMemberById(memberId);
            if (member == null) {
                return BigDecimal.TEN;
            }
            // 还要看会员是否过期
            boolean notExpired = memberService.memberNotExpired(Collections.singletonList(member));
            if (!notExpired) {
                return BigDecimal.TEN;
            }
            jobId = member.getJobId();
            if (jobId != null) {
                chamberDiscount = chamberService.getChamberDiscount(shId);
            }
        }
        return chamberDiscount == null ? BigDecimal.TEN : chamberDiscount.getDiscount(jobId);
    }

    @Override
    @DataSource(DataSourceType.WRITE)
    public List<SingleUserSignFeeVo> getUserFee(SignUpByAdminVo signUpByAdminVo) {
        List<SingleUserSignFeeVo> result = new ArrayList<>();
        List<Long> feeIds = signUpByAdminVo.getSignUpUserList().stream().flatMap(e -> e.getMultiFees().stream().map(MultiFeeDto::getFeeId)).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (feeIds.isEmpty()) {
            //没有票种信息
            signUpByAdminVo.getSignUpUserList().forEach(e -> {
                e.setMultiFees(null);
                e.setCost(BigDecimal.ZERO);
            });
            return null;
        }
        signUpByAdminVo.getSignUpUserList().forEach(e -> {
            if (StringUtils.isBlank(e.getMobile())) {
                e.setMobile(e.getIdCard());
            }
        });
        List<String> mobiles = signUpByAdminVo.getSignUpUserList().stream().map(XhySignUpUser::getMobile).filter(StringUtils::isNotBlank).distinct().collect(Collectors.toList());
        AssertUtils.error(mobiles.size() != signUpByAdminVo.getSignUpUserList().size(), "手机号/身份证数量和报名人数不一致！");
        XhySignUpInfo signUpInfo = signUpInfoQuerySupport.getSignUpInfoById(signUpByAdminVo.getSuId());
        Map<Long, XhySignUpFee> feeMap = getFeeByIds(feeIds);
        validateOnlineFees(feeIds, feeMap);
        int signUpCount = signUpByAdminVo.getSignUpUserList().size();
        List<UserFormDto> userInfos = signUpByAdminVo.getSignUpUserList().stream().map(this::toUserFormDto).collect(Collectors.toList());
        BatchUserFeeContext feeContext = prepareSignUpFeeContext(signUpByAdminVo.getShId(), signUpInfo, userInfos, null, null, signUpCount, signUpCount > 1, null);
        for (int index = 0; index < signUpByAdminVo.getSignUpUserList().size(); index++) {
            XhySignUpUser e = signUpByAdminVo.getSignUpUserList().get(index);
            UserFormDto userInfo = userInfos.get(index);
            SingleUserSignFeeVo feeVo = calOnePersonSignFee(userInfo, e.getMultiFees(), feeMap, feeContext);
            e.setIsMember(feeVo.getIsMember() ? 1 : 0);
            e.setDiscount(feeVo.getDiscount().doubleValue());
            result.add(feeVo);
        }
        return result;
    }

    @Override
    public void genFeeCode(Long feeId) {
        XhySignUpFee signUpFee = feeMapper.selectByPrimaryKey(feeId);
        feeMapper.updateByPrimaryKey(signUpFee);
    }

    @Override
    public void createFee(XhySignUpFee fee) {
        // 写实现下沉到 SignUpFeeWriteSupport（对外签名不变）
        signUpFeeWriteSupport.createFee(fee);
    }

    @Override
    public List<XhySignUpFee> getFeeList(Long suId, Integer shId) {
        // 查询实现下沉到 SignUpFeeQuerySupport（对外签名不变）
        return signUpFeeQuerySupport.getFeeList(suId, shId);
    }

    @Override
    public List<XhySignUpFee> getOnlineFeeList(Long suId, Integer shId) {
        // 查询实现下沉到 SignUpFeeQuerySupport（对外签名不变）
        return signUpFeeQuerySupport.getOnlineFeeList(suId, shId);
    }

    @Override
    @DataSource(DataSourceType.WRITE)
    public List<XhySignUpFee> getOnlineFeeListForPay(Long suId, Integer shId) {
        return feeMapper.getOnlineFeeBySuIdWithTypeInfo(shId, suId);
    }

    @Override
    public XhySignUpFee getExistBySuId(Long suId) {
        // 查询实现下沉到 SignUpFeeQuerySupport（对外签名不变）
        return signUpFeeQuerySupport.getExistBySuId(suId);
    }

    @Override
    public void addFeeList(List<XhySignUpFee> feeList, XhySignUpInfo signUpInfo) {
        // 写实现下沉到 SignUpFeeWriteSupport（对外签名不变）
        signUpFeeWriteSupport.addFeeList(feeList, signUpInfo);
    }

    @Override
    public void updateFee(XhySignUpFee fee) {
        // 写实现下沉到 SignUpFeeWriteSupport（对外签名不变）
        signUpFeeWriteSupport.updateFee(fee);
    }

    @Override
    public XhySignUpFee getFeeById(Long feeId) {
        // 查询实现下沉到 SignUpFeeQuerySupport（对外签名不变）
        return signUpFeeQuerySupport.getFeeById(feeId);
    }

    @Override
    public XhySignUpFee getResitFee(Long suId) {
        // 查询实现下沉到 SignUpFeeQuerySupport（对外签名不变）
        return signUpFeeQuerySupport.getResitFee(suId);
    }

    public List<XhySignUpFee> getFeeListByType(Long suId, Integer type) {
        ZPExample example = new ZPExample(XhySignUpFee.class);
        Example.Criteria criteria = example.or().andEqualTo("suId", suId).andEqualTo("deleted", 0);
        if (type == 0) {
            criteria.andEqualTo("feeType", 0);
        } else {
            criteria.andGreaterThan("feeType", 0);
        }
        example.setOrderByClause("sort_order, create_time desc");
        return feeMapper.selectByExample(example);
    }

    @Override
    public void updateFeeSort(Integer shId, Long feeId, Integer sortOrder) {
        XhySignUpFee signUpFee = shId == null ? null : feeMapper.selectByPrimaryKeyWithTenant(feeId, shId);
        if (signUpFee == null) {
            throw new BizException("未找到费用信息！");
        }
        List<XhySignUpFee> feeList = getFeeListByType(signUpFee.getSuId(), signUpFee.getFeeType());
        arrangeSort(feeList, sortOrder, feeId);
        feeMapper.batchUpdateSelective(feeList);
    }

    @Override
    public void updateFeeOnline(Integer shId, Long feeId, Boolean online) {
        AssertUtils.error(online == null, "上下线状态不能为空！");
        XhySignUpFee signUpFee = feeMapper.selectByPrimaryKeyWithTenant(feeId, shId);
        AssertUtils.error(signUpFee == null, "未找到费用信息！");
        AssertUtils.error(Boolean.TRUE.equals(signUpFee.getDeleted()), "费用已删除！");
        signUpFee.setOnline(online);
        signUpFee.setUpdateTime(new Date());
        feeMapper.updateByPrimaryKeySelective(signUpFee);
    }

    // 用户报名费用明细职责：由 SignUpUserServiceImpl 迁移至此，避免费用逻辑散落在报名用户服务
    @Override
    public List<SignUserFeeDto> getFeeListBySignUserIds(Integer shId, List<Long> suIds) {
        return signUserFeeMapper.getFeeListBySignUserIds(shId, suIds);
    }

    @Override
    public List<XhySignUserFee> getUserFeesBySuIds(Integer shId, List<Long> suIds) {
        ZPExample example = new ZPExample(XhySignUserFee.class);
        example.and().andEqualTo("shId", shId).andIn("signUserId", suIds).andEqualTo("deleted", false);
        return signUserFeeMapper.selectByExample(example);
    }

    @Override
    public int deleteSignUserFeeBySuIds(Integer shId, List<Long> suIds) {
        ZPExample example = new ZPExample(XhySignUserFee.class);
        example.and().andEqualTo("shId", shId).andIn("signUserId", suIds).andEqualTo("deleted", false);
        XhySignUserFee updateItem = new XhySignUserFee();
        updateItem.setDeleted(true);
        updateItem.setUpdateTime(new Date());
        return signUserFeeMapper.updateByExampleSelective(updateItem, example);
    }

    @Override
    public void setFeeInfo(List<XhySignUpUser> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        List<Long> signUserIds = list.stream().map(XhySignUpUser::getId).collect(Collectors.toList());
        Map<Long, SignUserFeeNameDto> map = getSignUserFeeDtoBySignUserIds(signUserIds);
        list.forEach(e -> {
            SignUserFeeNameDto dto = map.getOrDefault(e.getId(), new SignUserFeeNameDto());
            e.setFeeNames(dto.feeNamesWithCost(e.getCost()));
            e.setProofUrl(dto.getProofUrl());
            e.setPackageClassHours(dto.getPackageClassHours());
            e.setPackageStudyCredit(dto.getPackageStudyCredit());
            e.setPackageCourses(dto.getPackageCourses());
        });
    }

    @Override
    public List<StatUserFeeVo> statUserFee(Integer shId, List<Long> signUserIds) {
        return signUserFeeMapper.statUserFee(shId, signUserIds);
    }

    @Override
    public Map<Long, String> getSignUserFeeNameBySignUserIds(List<Long> signUserIds) {
        List<SignUserFeeNameDto> dtoList = signUserFeeMapper.getSignUserFeeNameBySignUserIds(signUserIds);
        return dtoList.stream().collect(Collectors.toMap(SignUserFeeNameDto::getSignUserId, SignUserFeeNameDto::getFeeNames));
    }

    @Override
    public Map<Long, SignUserFeeNameDto> getSignUserFeeDtoBySignUserIds(List<Long> signUserIds) {
        List<SignUserFeeNameDto> dtoList = signUserFeeMapper.getSignUserFeeNameBySignUserIds(signUserIds);
        return dtoList.stream().collect(Collectors.toMap(SignUserFeeNameDto::getSignUserId, e -> e));
    }

    @Override
    public List<SignUserFeeDto> getFeeListBySignUserId(Integer shId, Long signUserId) {
        return signUserFeeMapper.getFeeListBySignUserId(shId, signUserId);
    }

    @Override
    public List<XhySignUserFee> getSignUserFees(Integer shId, Integer notifyId, String goodsName) {
        // 查询实现下沉到 SignUpPayQuerySupport（对外签名不变）
        return signUpPayQuerySupport.getSignUserFees(shId, notifyId, goodsName);
    }

    @Override
    public BigDecimal getSignUpFee(Long requestId) {
        XhySignUpRequest signUpRequest = signUpRequestQuerySupport.getRequestById(requestId);
        AssertUtils.error(signUpRequest == null, "未找到报名记录！");
        if (signUpRequest.getPyId() > 0) {
            // 有支付单直接取支付单金额
            TkPayNotify notify = payNotifyService.getById(signUpRequest.getPyId());
            return notify.getTotalFee();
        }
        // 无支付单则取子订单合计
        List<XhySignRequestFee> feeList = signUpRequestQuerySupport.getRequestFeeByRequestId(requestId);
        return feeList.stream().map(XhySignRequestFee::getTotalFee).reduce(BigDecimal::add).orElse(BigDecimal.ZERO);
    }

    @Override
    public void changeSignUpUserFee(Long requestId, BigDecimal changeFee) {
        if (BigDecimal.ZERO.compareTo(changeFee) >= 0) {
            return;
        }
        // 查该请求下未删除的报名人员，按人数均摊改价金额
        ZPExample example = new ZPExample(XhySignUpUser.class);
        example.or().andEqualTo("requestId", requestId).andEqualTo("deleted", 0);
        List<XhySignUpUser> signUpUserList = signUpUserMapper.selectByExample(example);
        if (CollUtil.isEmpty(signUpUserList)) {
            return;
        }
        signUpUserList.forEach(e -> e.setCost(changeFee.divide(new BigDecimal(signUpUserList.size()), 2, RoundingMode.HALF_UP)));
        signUpUserMapper.batchUpdateSelective(signUpUserList);
    }

    @Override
    public List<XhySignRequestFee> signUpFeeDetail(Long requestId) {
        List<XhySignRequestFee> feeList = signUpRequestQuerySupport.getRequestFeeByRequestId(requestId);
        AssertUtils.error(feeList.isEmpty(), "未找到费用信息！");
        List<Long> feeIds = feeList.stream().map(XhySignRequestFee::getFeeId).collect(Collectors.toList());
        Map<Long, XhySignUpFee> feeMap = getFeeByIds(feeIds);
        feeList.forEach(e -> {
            XhySignUpFee signUpFee = feeMap.get(e.getFeeId());
            e.setFeeName(signUpFee.getFeeName());
        });
        return feeList;
    }
}
