package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.util.StrUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.MemberFeePriceConfig;
import com.shy.common.dto.bizForm.MemberFormDto;
import com.shy.common.enums.Constants;
import com.shy.common.enums.SubjectEnum;
import com.shy.common.util.DateUtils;
import com.shy.common.util.JsonUtils;
import com.shy.common.vo.MemberOverviewVo;
import com.shy.db.entity.XhyFormAnswer;
import com.shy.db.entity.XhyGlobalFormConfig;
import com.shy.db.dao.XhyCompanyEmployeePermissionMapper;
import com.shy.db.dao.XhyMemberMapper;
import com.shy.db.dao.XhyMemberUserMapper;
import com.shy.db.dto.MemberShipJobStatDto;
import com.shy.db.dto.MemberFeePaymentPlan;
import com.shy.db.entity.*;
import com.shy.db.service.UserQueryService;
import com.shy.db.service.*;
import com.shy.db.util.ZPExample;
import com.shy.db.service.support.MemberDisplayNameSupport;
import com.shy.db.vo.DefaultMemberFeePayYearsVo;
import com.shy.db.vo.MemberExpireInfo;
import com.shy.db.vo.MemberFeeBackPayInfoVo;
import com.shy.db.vo.MemberFeeBackPayYearVo;
import com.shy.db.vo.ZpMyJobMemShipList;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;
import static com.shy.common.enums.StaticFieldPool.BRANCH_ID;
import static com.shy.common.enums.StaticFieldPool.EXPIRE_TIME;
import static com.shy.common.enums.StaticFieldPool.PAYED_TO;

@Service
public class MemberFeeServiceImpl implements MemberFeeService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(MemberFeeServiceImpl.class);
    private static final Set<String> CUSTOM_MEMBER_FEE_PRICE_CONFIG_FIELDS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList("pricingVersion", "year1Price", "year2Price", "year3Price", "year4Price", "year5Price", "lifetimePrice")));
    @Autowired
    private XhyMemberMapper memberMapper;
    @Autowired
    private XhyMemberUserMapper memberUserMapper;
    @Autowired
    private XhyCompanyEmployeePermissionMapper companyEmployeePermissionMapper;
    @Autowired
    private MemberQueryService memberQueryService;
    @Autowired
    private MemberJobQueryService memberJobQueryService;
    @Autowired
    private UserQueryService userQueryService;
    @Autowired
    private ChamberConfigService chamberConfigService;
    @Autowired
    private FormService formService;
    @Autowired
    private MemberDisplayNameSupport memberDisplayNameSupport;
    @Autowired
    private MemberRoleService memberRoleService;
    @Autowired
    private MemberOfferService memberOfferService;
    @Autowired
    private OrganizationService organizationService;
    @Autowired
    private ChamberBranchService chamberBranchService;
    @Autowired
    private UserArchivesService userArchivesService;
    // 往年会费只读缴费记录改走 MembershipPaymentQueryService：本类只读，不必注入承担写路径的
    // MembershipPaymentService（它反向注入 MemberFeeService，互注即成环），故原 @Lazy 已无必要（#4049 环3）
    @Autowired
    private MembershipPaymentQueryService membershipPaymentQueryService;

    @Override
    public BigDecimal getTotalFeeByMemberIds(List<Long> memberIds) {
        List<XhyMember> members = memberQueryService.getByIds(memberIds);
        List<Integer> jobIds = members.stream().map(XhyMember::getJobId).collect(Collectors.toList());
        Map<Integer, TKJob> jobMap = memberJobQueryService.getByIds(jobIds);
        Map<Integer, XhyGlobalConfig> chamberSettingMap = new HashMap<>();
        for (XhyMember member : members) {
            Integer shId = member.getShId();
            if (shId != null && !chamberSettingMap.containsKey(shId)) {
                chamberSettingMap.put(shId, chamberConfigService.getGlobalConfig(shId));
            }
        }
        return members.stream().map(e -> getMembershipPayFeeByMember(e, jobMap.get(e.getJobId()), 1, false, chamberSettingMap.get(e.getShId()))).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public BigDecimal getMembershipFeeByMemberId(XhyMember member) {
        TKJob job = memberJobQueryService.findById(member.getJobId());
        return getMembershipFeeByMemberId(member, job);
    }

    @Override
    public BigDecimal getMembershipFeeByMemberId(XhyMember member, TKJob job) {
        MemberFeePriceConfig customConfig = getV2CustomMemberFeePriceConfig(member);
        if (customConfig != null && customConfig.getYear1Price() == null) {
            // 缺少1年套餐时，旧版跟随等级标准价；旧按届、多年和终身仍保留原总价单位。
            return Objects.equals(job.getFeeType(), 1) ? resolveAnnualStandardPrice(job) : job.getMembershipFees();
        }
        if (member.getCustomFee() != null && member.getCustomFee().intValue() != -1) {
            return member.getCustomFee();
        }
        if (member.getMemberType() == 1) {
            try {
                XhyUser user = userQueryService.getById(member.getUserId());
                return getMembershipFeeByUser(member.getShId(), user, job.getMembershipFees(), member.getBranchId());
            } catch (Exception e) {
                return BigDecimal.ZERO;
            }
        }
        return job.getMembershipFees();
    }

    @Override
    public BigDecimal getMembershipFeeByMemberApply(XhyMemberApply memberApply, TKJob job) {
        if (job == null) {
            return null;
        }
        if (memberApply.getMemberType() == 1) {
            XhyUser user = userQueryService.getById(memberApply.getSubjectId());
            return user == null ? job.getMembershipFees() : getMembershipFeeByUser(memberApply.getShId(), user, job.getMembershipFees(), memberApply.getBranchId());
        }
        return job.getMembershipFees();
    }

    @Override
    public BigDecimal getMembershipPayFeeByMember(XhyMember member, TKJob job, Integer payYear, boolean jobChanged) {
        BigDecimal baseFee = jobChanged ? job.getMembershipFees() : getMembershipFeeByMemberId(member, job);
        boolean excludeMemberFeePrice = jobChanged || hasCustomFee(member) || hasV2CustomMemberFeePriceConfig(member);
        XhyGlobalConfig chamberSetting = resolveMemberFeePriceSetting(job, excludeMemberFeePrice);
        return calculateMembershipPayFee(job, baseFee, payYear, false, excludeMemberFeePrice, chamberSetting);
    }

    @Override
    public BigDecimal getMembershipPayFeeByMember(XhyMember member, TKJob job, Integer payYear, boolean jobChanged, XhyGlobalConfig chamberSetting) {
        BigDecimal baseFee = jobChanged ? job.getMembershipFees() : getMembershipFeeByMemberId(member, job);
        boolean excludeMemberFeePrice = jobChanged || hasCustomFee(member) || hasV2CustomMemberFeePriceConfig(member);
        return calculateMembershipPayFee(job, baseFee, payYear, false, excludeMemberFeePrice, chamberSetting);
    }

    @Override
    public BigDecimal getMembershipPayFeeByApply(XhyMemberApply memberApply, TKJob job, Integer payYear) {
        BigDecimal baseFee = getMembershipFeeByMemberApply(memberApply, job);
        XhyGlobalConfig chamberSetting = resolveMemberFeePriceSetting(job, false);
        return calculateMembershipPayFee(job, baseFee, payYear, true, false, chamberSetting);
    }

    @Override
    public BigDecimal getMembershipPayFeeByApply(XhyMemberApply memberApply, TKJob job, Integer payYear, XhyGlobalConfig chamberSetting) {
        BigDecimal baseFee = getMembershipFeeByMemberApply(memberApply, job);
        return calculateMembershipPayFee(job, baseFee, payYear, true, false, chamberSetting);
    }

    @Override
    public BigDecimal getEffectiveAnnualStandardPrice(XhyMember member, TKJob job) {
        if (!Objects.equals(job.getFeeType(), 1)) {
            // 迁移后的旧模式需沿用原总价的会员折扣口径，避免折算年度价后产生金额偏差。
            return member == null ? job.getMembershipFees() : getMembershipFeeByMemberId(member, job);
        }
        BigDecimal annualStandardPrice = resolveAnnualStandardPrice(job);
        if (annualStandardPrice == null || member == null) {
            return annualStandardPrice;
        }
        if (hasCustomFee(member) || hasV2CustomMemberFeePriceConfig(member)) {
            return getMembershipFeeByMemberId(member, job);
        }
        if (member.getMemberType() == 1) {
            try {
                XhyUser user = userQueryService.getById(member.getUserId());
                return getMembershipFeeByUser(member.getShId(), user, annualStandardPrice, member.getBranchId());
            } catch (Exception e) {
                return BigDecimal.ZERO;
            }
        }
        return annualStandardPrice;
    }

    @Override
    public BigDecimal getEffectiveAnnualStandardPrice(XhyMemberApply memberApply, TKJob job) {
        if (!Objects.equals(job.getFeeType(), 1)) {
            return memberApply == null ? job.getMembershipFees() : getMembershipFeeByMemberApply(memberApply, job);
        }
        BigDecimal annualStandardPrice = resolveAnnualStandardPrice(job);
        if (annualStandardPrice == null || memberApply == null) {
            return annualStandardPrice;
        }
        if (memberApply.getMemberType() == 1) {
            XhyUser user = userQueryService.getById(memberApply.getSubjectId());
            return user == null ? annualStandardPrice : getMembershipFeeByUser(memberApply.getShId(), user, annualStandardPrice, memberApply.getBranchId());
        }
        return annualStandardPrice;
    }

    @Override
    public BigDecimal getJobLifetimeStandardPrice(TKJob job) {
        if (job == null) {
            return null;
        }
        MemberFeePriceConfig config = getV2MemberFeePriceConfig(job);
        if (config != null && isValidMemberFeePrice(config.getLifetimePrice())) {
            return config.getLifetimePrice();
        }
        if (Objects.equals(job.getFeeType(), 3) && isValidMemberFeePrice(job.getMembershipFees())) {
            return job.getMembershipFees();
        }
        return null;
    }

    private BigDecimal calculateMembershipPayFee(TKJob job, BigDecimal baseFee, Integer payYear, boolean memberApply, boolean excludeMemberFeePrice, XhyGlobalConfig chamberSetting) {
        int years = payYear == null ? 1 : payYear;
        if (years <= 0) {
            throw new ValidateException("缴费年数必须大于0！");
        }
        MemberFeePriceConfig v2ApplyConfig = memberApply && years == 1 ? getV2MemberFeePriceConfig(job) : null;
        // 代缴金额查询仍走单值计价，零元 V2 入会价需与套餐入口一致，不受旧版动态缴费开关影响。
        if (v2ApplyConfig != null && v2ApplyConfig.getApplyPrice() != null && v2ApplyConfig.getApplyPrice().compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        if (job.getFeeType() == 2 || job.getFeeType() == 3 || job.getFeeType() == 4) {
            return baseFee;
        }
        BigDecimal effectiveTotal = baseFee.multiply(BigDecimal.valueOf(years));
        if (job.getFeeType() != 1 || excludeMemberFeePrice || !memberFeePriceEnabled(job, chamberSetting)) {
            return effectiveTotal;
        }
        MemberFeePriceConfig config = JsonUtils.jsonToPojo(job.getMemberFeePriceConfig(), MemberFeePriceConfig.class);
        if (config == null) {
            log.warn("会费优惠价配置解析失败，按基础价计算，jobId：{}", job.getId());
            return effectiveTotal;
        }
        BigDecimal configuredPrice = config.getPrice(years, memberApply);
        if (configuredPrice == null) {
            return effectiveTotal;
        }
        boolean zeroApplyPriceSupported = memberApply && years == 1 && Objects.equals(config.getPricingVersion(), MemberFeePriceConfig.PRICING_VERSION_V2);
        if (!isValidConfiguredMemberFeePrice(configuredPrice, zeroApplyPriceSupported)) {
            log.warn("会费优惠价配置值无效，按基础价计算，jobId：{}，payYear：{}", job.getId(), years);
            return effectiveTotal;
        }
        // V1/V2 统一取 min：套餐价高于折后价（baseFee×年限，已含员工折扣）时按折后价收，保住员工折扣
        return configuredPrice.min(effectiveTotal);
    }

    private XhyGlobalConfig resolveMemberFeePriceSetting(TKJob job, boolean excludeMemberFeePrice) {
        if (excludeMemberFeePrice || job == null || job.getFeeType() == null || job.getFeeType() != 1 || StrUtil.isBlank(job.getMemberFeePriceConfig())) {
            return null;
        }
        return chamberConfigService.getGlobalConfig(job.getShId());
    }

    private boolean memberFeePriceEnabled(TKJob job, XhyGlobalConfig chamberSetting) {
        return job != null && job.getFeeType() != null && job.getFeeType() == 1 && chamberSetting != null && Boolean.TRUE.equals(chamberSetting.getMemberFeeYearDynamic()) && StrUtil.isNotBlank(job.getMemberFeePriceConfig());
    }

    private boolean hasCustomFee(XhyMember member) {
        return member.getCustomFee() != null && member.getCustomFee().intValue() != -1;
    }

    @Override
    public Date getJobExpireTime(Date startTime, Integer payYear, TKJob job) {
        XhyGlobalConfig chamberSetting = chamberConfigService.getGlobalConfig(job.getShId());
        return getJobExpireTime(startTime, payYear, chamberSetting, job);
    }

    @Override
    public Date getJobExpireTime(Date startTime, Integer payYear, XhyGlobalConfig chamberSetting, TKJob job) {
        Date expireTime;
        if (job.getFeeType() == 2) {
            expireTime = DateUtils.addYears(startTime, chamberSetting.getSessionYears());
        } else if (job.getFeeType() == 4) {
            expireTime = DateUtils.addYears(startTime, job.getPayYear());
        } else if (job.getFeeType() == 1) {
            expireTime = DateUtils.addYears(startTime, payYear);
        } else {
            expireTime = Constants.FOREVER;
        }
        return DateUtils.addDay(expireTime, -1);
    }

    @Override
    public Date getJobExpireTime(Date startTime, Integer payYear, String memberFeeTermType, XhyGlobalConfig chamberSetting, TKJob job) {
        if (MemberFeePriceConfig.TERM_TYPE_LIFETIME.equals(memberFeeTermType)) {
            return Constants.FOREVER;
        }
        if (MemberFeePriceConfig.TERM_TYPE_YEAR.equals(memberFeeTermType)) {
            if (payYear == null || payYear <= 0) {
                throw new ValidateException("缴费年数必须大于0！");
            }
            return DateUtils.addDay(DateUtils.addYears(startTime, payYear), -1);
        }
        return getJobExpireTime(startTime, payYear, chamberSetting, job);
    }

    @Override
    public boolean hasV2MemberFeePriceConfig(TKJob job) {
        return getV2MemberFeePriceConfig(job) != null;
    }

    @Override
    public boolean hasV2CustomMemberFeePriceConfig(XhyMember member) {
        return getV2CustomMemberFeePriceConfig(member) != null;
    }

    @Override
    public MemberFeePriceConfig.PriceOption validateMemberFeePriceOption(XhyMemberApply memberApply, TKJob job, XhyGlobalConfig chamberSetting, Integer memberModel, String optionKey, BigDecimal fee) {
        if (StrUtil.isBlank(optionKey) || fee == null) {
            throw new ValidateException("会费套餐参数不完整，请重新选择！");
        }
        MemberFeePriceConfig.PriceOption option = findMemberFeePriceOption(memberApply, job, chamberSetting, memberModel, optionKey);
        if (fee.compareTo(option.getAmount()) != 0) {
            throw new ValidateException("会费套餐金额有误，请重新选择！");
        }
        return option;
    }

    @Override
    public MemberFeePaymentPlan resolveMemberFeePaymentPlan(XhyMember member, TKJob job, XhyGlobalConfig chamberSetting, String optionKey) {
        return resolveMemberFeePaymentPlan(member, job, chamberSetting, optionKey, false);
    }

    @Override
    public MemberFeePaymentPlan resolveMemberFeePaymentPlan(XhyMember member, TKJob job, XhyGlobalConfig chamberSetting, String optionKey, boolean jobChanged) {
        if (member == null || job == null || chamberSetting == null || StrUtil.isBlank(optionKey)) {
            throw new ValidateException("会费套餐参数不完整，请重新选择！");
        }
        return getMemberFeePaymentPlans(member, job, chamberSetting, jobChanged).stream().filter(plan -> optionKey.equals(plan.getOptionKey())).findFirst().orElseThrow(() -> new ValidateException("会费套餐已变更，请重新选择！"));
    }

    @Override
    public List<MemberFeePaymentPlan> getMemberFeePaymentPlans(XhyMember member, TKJob job, XhyGlobalConfig chamberSetting) {
        return getMemberFeePaymentPlans(member, job, chamberSetting, false);
    }

    @Override
    public List<MemberFeePaymentPlan> getMemberFeePaymentPlans(XhyMember member, TKJob job, XhyGlobalConfig chamberSetting, boolean jobChanged) {
        if (member == null || job == null || chamberSetting == null) {
            throw new ValidateException("会费套餐参数不完整，请重新选择！");
        }
        if (Constants.isForever(member.getPayedTo())) {
            return Collections.emptyList();
        }
        ZpRole role = memberRoleService.getRoleByMemberId(member.getId(), member.getShId());
        if (role == null || role.getMemberModel() == null) {
            throw new ValidateException("未找到会员当前职务角色！");
        }
        // 职务变更沿用原规则，不使用一人一费和会员折扣。
        MemberFeePriceConfig customConfig = jobChanged ? null : getV2CustomMemberFeePriceConfig(member);
        BigDecimal employeeDiscount = jobChanged || customConfig != null ? BigDecimal.ONE : getEmployeeFeeDiscount(member);
        List<MemberFeePriceConfig.PriceOption> options = customConfig == null ? buildMemberFeePriceOptions(job, chamberSetting, false, role.getMemberModel(), 1, employeeDiscount) : buildMemberFeePriceOptions(job, chamberSetting, false, role.getMemberModel(), 1, employeeDiscount, customConfig, true);
        Date startTime = resolveMemberFeeStartTime(member, job, chamberSetting, role.getMemberModel());
        return options.stream().map(option -> buildMemberFeePaymentPlan(option, startTime, chamberSetting, job)).collect(Collectors.toList());
    }

    private Date resolveMemberFeeStartTime(XhyMember member, TKJob job, XhyGlobalConfig chamberSetting, Integer memberModel) {
        Date startTime;
        if (Objects.equals(memberModel, 1)) {
            startTime = member.getPayedTo() == null ? new Date() : DateUtil.offsetDay(member.getPayedTo(), 1);
        } else if (Objects.equals(memberModel, 3)) {
            startTime = member.getPayedTo() == null || Boolean.TRUE.equals(chamberSetting.getMemberFeeNaturalYearCurrentOnly()) ? DateUtil.beginOfYear(new Date()) : DateUtil.beginOfYear(DateUtil.offset(member.getPayedTo(), DateField.YEAR, 1));
        } else {
            startTime = member.getExpireTime() == null || member.getExpireTime().before(new Date()) ? new Date() : DateUtil.offsetDay(member.getExpireTime(), 1);
            if (Boolean.TRUE.equals(chamberSetting.getMemberFeeChosen())) {
                startTime = Objects.equals(member.getJobId(), job.getId()) ? (member.getPayedTo() == null || member.getPayedTo().before(new Date()) ? new Date() : member.getPayedTo()) : new Date();
            }
        }
        return startTime;
    }

    private MemberFeePaymentPlan buildMemberFeePaymentPlan(MemberFeePriceConfig.PriceOption option, Date startTime, XhyGlobalConfig chamberSetting, TKJob job) {
        MemberFeePaymentPlan plan = new MemberFeePaymentPlan();
        plan.setOptionKey(option.getOptionKey());
        plan.setTermType(option.getTermType());
        plan.setPayYear(option.getPayYear());
        plan.setAmount(option.getAmount());
        plan.setDefaultOption(option.getIsDefault());
        plan.setStartTime(startTime);
        plan.setEndTime(getJobExpireTime(startTime, option.getPayYear(), option.getTermType(), chamberSetting, job));
        return plan;
    }

    @Override
    public MemberFeePriceConfig.PriceOption findMemberFeePriceOption(XhyMemberApply memberApply, TKJob job, XhyGlobalConfig chamberSetting, Integer memberModel, String optionKey) {
        if (StrUtil.isBlank(optionKey)) {
            throw new ValidateException("请选择会费套餐！");
        }
        return buildMemberFeePriceOptions(job, chamberSetting, true, memberModel, 1, getEmployeeFeeDiscount(memberApply)).stream().filter(item -> optionKey.equals(item.getOptionKey())).findFirst().orElseThrow(() -> new ValidateException("会费套餐已变更，请重新选择！"));
    }

    @Override
    public void attachJobChangeMemberFeePriceOptions(XhyMember member, TKJob job, XhyGlobalConfig chamberSetting) {
        if (member == null || job == null || chamberSetting == null) {
            return;
        }
        ZpRole role = memberRoleService.getRoleByMemberId(member.getId(), member.getShId());
        if (role == null || role.getMemberModel() == null) {
            return;
        }
        int recommendedPayYear = resolveRecommendedPayYear(member, job, chamberSetting, role.getMemberModel());
        attachMemberFeePriceOptions(job, chamberSetting, false, role.getMemberModel(), recommendedPayYear, BigDecimal.ONE);
    }

    @Override
    public void attachApplyMemberFeePriceOptions(XhyMemberApply memberApply, TKJob job) {
        if (job == null) {
            return;
        }
        XhyGlobalConfig chamberSetting = chamberConfigService.getGlobalConfig(job.getShId());
        attachMemberFeePriceOptions(job, chamberSetting, true, job.getMemberModel(), 1, getEmployeeFeeDiscount(memberApply));
    }

    private void attachMemberFeePriceOptions(TKJob job, XhyGlobalConfig chamberSetting, boolean memberApply, Integer memberModel, int recommendedPayYear, BigDecimal employeeDiscount) {
        MemberFeePriceConfig config = getV2MemberFeePriceConfig(job);
        if (config == null) {
            return;
        }
        job.setMemberFeePricingVersion(MemberFeePriceConfig.PRICING_VERSION_V2);
        job.setMemberFeePriceOptions(buildMemberFeePriceOptions(job, chamberSetting, memberApply, memberModel, recommendedPayYear, employeeDiscount));
    }

    private List<MemberFeePriceConfig.PriceOption> buildMemberFeePriceOptions(TKJob job, XhyGlobalConfig chamberSetting, boolean memberApply, Integer memberModel, int recommendedPayYear, BigDecimal employeeDiscount) {
        MemberFeePriceConfig config = getV2MemberFeePriceConfig(job);
        if (config == null) {
            return Collections.emptyList();
        }
        return buildMemberFeePriceOptions(job, chamberSetting, memberApply, memberModel, recommendedPayYear, employeeDiscount, config, false);
    }

    private List<MemberFeePriceConfig.PriceOption> buildMemberFeePriceOptions(TKJob job, XhyGlobalConfig chamberSetting, boolean memberApply, Integer memberModel, int recommendedPayYear, BigDecimal employeeDiscount, MemberFeePriceConfig config, boolean allowZeroPrice) {
        List<MemberFeePriceConfig.PriceOption> options = new ArrayList<>();
        boolean currentOnly = memberFeeCurrentYearOnly(job, chamberSetting, memberModel);
        if (currentOnly) {
            // 自然年只缴当前年：可选列表仅 1 年档
            MemberFeePriceConfig.PriceOption yearOne = buildYearOnePriceOption(config, memberApply, allowZeroPrice);
            if (yearOne != null) {
                options.add(yearOne);
            }
            applyEmployeeFeeDiscount(options, employeeDiscount);
            applyDefaultOption(options, memberApply, recommendedPayYear);
            return options;
        }
        MemberFeePriceConfig.PriceOption yearOne = buildYearOnePriceOption(config, memberApply, allowZeroPrice);
        if (yearOne != null) {
            options.add(yearOne);
        }
        for (int payYear = 2; payYear <= 5; payYear++) {
            BigDecimal price = config.getPrice(payYear, memberApply);
            if (isValidConfiguredMemberFeePrice(price, allowZeroPrice)) {
                options.add(buildYearPriceOption(payYear, price, MemberFeePriceConfig.yearPriceSource(payYear)));
            }
        }
        addLifetimePriceOption(options, config, allowZeroPrice);
        applyEmployeeFeeDiscount(options, employeeDiscount);
        applyDefaultOption(options, memberApply, recommendedPayYear);
        return options;
    }

    private void applyEmployeeFeeDiscount(List<MemberFeePriceConfig.PriceOption> options, BigDecimal employeeDiscount) {
        if (employeeDiscount == null || employeeDiscount.compareTo(BigDecimal.ONE) == 0) {
            return;
        }
        options.forEach(option -> option.setAmount(option.getAmount().multiply(employeeDiscount).setScale(2, RoundingMode.HALF_EVEN)));
    }

    private void addLifetimePriceOption(List<MemberFeePriceConfig.PriceOption> options, MemberFeePriceConfig config, boolean allowZeroPrice) {
        if (!isValidConfiguredMemberFeePrice(config.getLifetimePrice(), allowZeroPrice)) {
            return;
        }
        addLifetimePriceOption(options, config.getLifetimePrice());
    }

    private void addLifetimePriceOption(List<MemberFeePriceConfig.PriceOption> options, BigDecimal lifetimePrice) {
        MemberFeePriceConfig.PriceOption option = new MemberFeePriceConfig.PriceOption();
        option.setOptionKey(MemberFeePriceConfig.OPTION_KEY_LIFETIME);
        option.setTermType(MemberFeePriceConfig.TERM_TYPE_LIFETIME);
        option.setAmount(lifetimePrice);
        option.setIsDefault(false);
        option.setPriceSource(MemberFeePriceConfig.PRICE_SOURCE_LIFETIME);
        options.add(option);
    }

    /**
     * 1 年档（套餐展示/校验层）：入会优先入会价，入会价未配或无效则回退一年价；仅真正取到入会价时来源记为入会价。
     */
    private MemberFeePriceConfig.PriceOption buildYearOnePriceOption(MemberFeePriceConfig config, boolean memberApply, boolean allowZeroPrice) {
        BigDecimal applyPrice = config.getApplyPrice();
        // 明确配置的零元入会价仍是一年套餐；续费只读取 year1Price，保留收费标准。
        boolean applySource = memberApply && isValidConfiguredMemberFeePrice(applyPrice, true);
        // 入会且入会价有效才用入会价，否则（含非入会）取一年价，不再回退年度标准价
        BigDecimal yearOnePrice = applySource ? applyPrice : config.getYear1Price();
        if (!isValidConfiguredMemberFeePrice(yearOnePrice, allowZeroPrice || applySource)) {
            return null;
        }
        return buildYearPriceOption(1, yearOnePrice, applySource ? MemberFeePriceConfig.PRICE_SOURCE_APPLY : MemberFeePriceConfig.yearPriceSource(1));
    }

    private MemberFeePriceConfig.PriceOption buildYearPriceOption(int payYear, BigDecimal amount, String priceSource) {
        MemberFeePriceConfig.PriceOption option = new MemberFeePriceConfig.PriceOption();
        option.setOptionKey(MemberFeePriceConfig.yearOptionKey(payYear));
        option.setTermType(MemberFeePriceConfig.TERM_TYPE_YEAR);
        option.setPayYear(payYear);
        option.setAmount(amount);
        option.setIsDefault(false);
        option.setPriceSource(priceSource);
        return option;
    }

    private void applyDefaultOption(List<MemberFeePriceConfig.PriceOption> options, boolean memberApply, int recommendedPayYear) {
        if (memberApply) {
            if (options.size() == 1 && MemberFeePriceConfig.TERM_TYPE_YEAR.equals(options.get(0).getTermType())) {
                options.get(0).setIsDefault(true);
            }
            return;
        }
        MemberFeePriceConfig.PriceOption defaultOption = 
        // 等距时优先较短套餐，避免默认推荐超过任职届期。
        options.stream().filter(option -> MemberFeePriceConfig.TERM_TYPE_YEAR.equals(option.getTermType())).filter(option -> option.getPayYear() != null).min(Comparator.comparingInt((MemberFeePriceConfig.PriceOption option) -> Math.abs(option.getPayYear() - recommendedPayYear)).thenComparing(MemberFeePriceConfig.PriceOption::getPayYear)).orElse(null);
        if (defaultOption != null) {
            defaultOption.setIsDefault(true);
        }
    }

    private MemberFeePriceConfig getV2MemberFeePriceConfig(TKJob job) {
        if (job == null || StrUtil.isBlank(job.getMemberFeePriceConfig())) {
            return null;
        }
        MemberFeePriceConfig config = JsonUtils.jsonToPojo(job.getMemberFeePriceConfig(), MemberFeePriceConfig.class);
        return config != null && Objects.equals(config.getPricingVersion(), MemberFeePriceConfig.PRICING_VERSION_V2) ? config : null;
    }

    private MemberFeePriceConfig getV2CustomMemberFeePriceConfig(XhyMember member) {
        if (member == null || StrUtil.isBlank(member.getCustomFeePriceConfig())) {
            return null;
        }
        MemberFeePriceConfig config = JsonUtils.jsonToPojo(member.getCustomFeePriceConfig(), MemberFeePriceConfig.class);
        if (config == null || !Objects.equals(config.getPricingVersion(), MemberFeePriceConfig.PRICING_VERSION_V2) || config.getApplyPrice() != null || getCustomMemberFeePrices(config).stream().noneMatch(Objects::nonNull) || getCustomMemberFeePrices(config).stream().filter(Objects::nonNull).anyMatch(price -> !isValidConfiguredMemberFeePrice(price, true))) {
            log.warn("一人一费V2配置无效，按旧版单值处理，memberId：{}", member.getId());
            return null;
        }
        return config;
    }

    private List<BigDecimal> getCustomMemberFeePrices(MemberFeePriceConfig config) {
        return Arrays.asList(config.getYear1Price(), config.getYear2Price(), config.getYear3Price(), config.getYear4Price(), config.getYear5Price(), config.getLifetimePrice());
    }

    private MemberFeePriceConfig parseAndValidateCustomMemberFeePriceConfig(String configJson) {
        if (StrUtil.isBlank(configJson)) {
            return null;
        }
        Map<?, ?> configObject = JsonUtils.jsonToPojo(configJson, Map.class);
        if (configObject == null) {
            throw new ValidateException("一人一费配置格式错误！");
        }
        if (configObject.isEmpty()) {
            return null;
        }
        boolean unsupportedField = configObject.keySet().stream().anyMatch(key -> !(key instanceof String) || !CUSTOM_MEMBER_FEE_PRICE_CONFIG_FIELDS.contains(key));
        if (unsupportedField) {
            throw new ValidateException("一人一费配置仅支持1年至5年及终身套餐！");
        }
        MemberFeePriceConfig config = JsonUtils.jsonToPojo(configJson, MemberFeePriceConfig.class);
        if (config == null || !Objects.equals(config.getPricingVersion(), MemberFeePriceConfig.PRICING_VERSION_V2)) {
            throw new ValidateException("一人一费配置版本错误！");
        }
        if (getCustomMemberFeePrices(config).stream().noneMatch(Objects::nonNull)) {
            throw new ValidateException("请至少配置一个会费套餐！");
        }
        for (BigDecimal price : getCustomMemberFeePrices(config)) {
            if (price != null && !isValidConfiguredMemberFeePrice(price, true)) {
                throw new ValidateException("一人一费金额应不小于0、不超过1000000元且最多保留2位小数！");
            }
        }
        return config;
    }

    private String serializeCustomMemberFeePriceConfig(MemberFeePriceConfig config) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("pricingVersion", MemberFeePriceConfig.PRICING_VERSION_V2);
        if (config.getYear1Price() != null) result.put("year1Price", config.getYear1Price());
        if (config.getYear2Price() != null) result.put("year2Price", config.getYear2Price());
        if (config.getYear3Price() != null) result.put("year3Price", config.getYear3Price());
        if (config.getYear4Price() != null) result.put("year4Price", config.getYear4Price());
        if (config.getYear5Price() != null) result.put("year5Price", config.getYear5Price());
        if (config.getLifetimePrice() != null) result.put("lifetimePrice", config.getLifetimePrice());
        return JsonUtils.objectToJson(result);
    }

    private BigDecimal resolveAnnualStandardPrice(TKJob job) {
        if (isValidMemberFeePrice(job.getMemberFeeAnnualStandardPrice())) {
            return job.getMemberFeeAnnualStandardPrice();
        }
        return Objects.equals(job.getFeeType(), 1) ? job.getMembershipFees() : null;
    }

    private boolean isValidMemberFeePrice(BigDecimal price) {
        return price != null && price.compareTo(BigDecimal.ZERO) > 0 && price.compareTo(MemberFeePriceConfig.MAX_PRICE) <= 0 && price.stripTrailingZeros().scale() <= 2;
    }

    private boolean isValidConfiguredMemberFeePrice(BigDecimal price, boolean allowZeroPrice) {
        return allowZeroPrice ? price != null && price.compareTo(BigDecimal.ZERO) >= 0 && price.compareTo(MemberFeePriceConfig.MAX_PRICE) <= 0 && price.stripTrailingZeros().scale() <= 2 : isValidMemberFeePrice(price);
    }

    private boolean memberFeeCurrentYearOnly(TKJob job, XhyGlobalConfig chamberSetting, Integer memberModel) {
        return job != null && Objects.equals(memberModel, 3) && chamberSetting != null && Boolean.TRUE.equals(chamberSetting.getMemberFeeNaturalYearCurrentOnly());
    }

    @Override
    public Map<String, Object> memberShipStatusList(Integer shId, Boolean payed, String year, Integer page, Integer size, String keyword, Integer branchId, Integer jobId) {
        branchId = chamberConfigService.getBranchIdNeed2Null(shId, branchId);
        PageHelper.startPage(page, size);
        List<MemberExpireInfo> shipStatusList = memberMapper.memberShipStatusList(shId, payed, year, keyword, branchId, jobId);
        Map<String, Object> map = new HashMap<>(2);
        map.put("list", shipStatusList);
        map.put("total", ((int) PageInfo.of(shipStatusList).getTotal()));
        return map;
    }

    @Override
    public Map<String, Object> statMemberFee(Integer shId, String year, Integer branchId, Integer jobId) {
        branchId = chamberConfigService.getBranchIdNeed2Null(shId, branchId);
        MemberOverviewVo memberExpireInfo = memberMapper.statAllMemberShip(shId, year, branchId, jobId);
        Map<String, Object> map = new HashMap<>(3);
        map.put("totalFee", memberExpireInfo.getTotalFee());
        map.put("hasPayedFee", memberExpireInfo.getHasPayedFee());
        map.put("noPayedFee", memberExpireInfo.getNoPayedFee());
        return map;
    }

    @Override
    public List<Long> getOweFeeMembersByCompanyIds(Integer shId, List<Long> companyIds) {
        return memberMapper.getOweFeeMembersByCompanyIds(shId, companyIds);
    }

    @Override
    public List<Long> getOweFeeMembersByUserIds(Integer shId, List<Long> userIds) {
        return memberMapper.getOweFeeMembersByUserIds(shId, userIds);
    }

    @Override
    public boolean checkOweFee(Integer shId, Long userId, Long companyId) {
        List<Long> list;
        if (companyId != null && companyId > 0) {
            list = getOweFeeMembersByCompanyIds(shId, Collections.singletonList(companyId));
        } else {
            list = getOweFeeMembersByUserIds(shId, Collections.singletonList(userId));
        }
        return list != null && !list.isEmpty();
    }

    @Override
    public List<MemberShipJobStatDto> statMemberFeeByJob(Integer shId, Integer branchId, String year, Integer jobId) {
        branchId = chamberConfigService.getBranchIdNeed2Null(shId, branchId);
        return memberMapper.statAllMemberShipByJob(shId, year, branchId, jobId);
    }

    @Override
    public void updateCustomFee(Integer shId, Long memberId, BigDecimal customFee, String customFeePriceConfig) {
        MemberFeePriceConfig config = parseAndValidateCustomMemberFeePriceConfig(customFeePriceConfig);
        String normalizedConfig = null;
        BigDecimal legacyCustomFee = customFee;
        if (config != null) {
            // -1 沿用跟随等级的旧字段语义，不把兼容金额写成可售的1年套餐。
            legacyCustomFee = config.getYear1Price() == null ? BigDecimal.valueOf(-1) : config.getYear1Price();
            normalizedConfig = serializeCustomMemberFeePriceConfig(config);
        } else if (legacyCustomFee == null || (legacyCustomFee.compareTo(BigDecimal.valueOf(-1)) != 0 && !isValidConfiguredMemberFeePrice(legacyCustomFee, true))) {
            throw new ValidateException("会费标准应为-1，或不小于0、不超过1000000元且最多保留2位小数！");
        }
        int updated = memberMapper.updateCustomFeeConfig(shId, memberId, legacyCustomFee, normalizedConfig);
        if (updated != 1) {
            throw new ValidateException("会员不存在或已失效！");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePayedTo(Integer shId, Long memberId, Date payedTo) {
        // 先按 id + sh_id 查回；查不到说明会员不属于当前协会
        XhyMember member = memberMapper.selectByPrimaryKeyWithTenant(memberId, shId);
        if (member == null) {
            throw new ValidateException("会员不存在！");
        }
        member.setPayedTo(payedTo);
        member.setHasSync(false);
        member.setUpdateTime(new Date());
        memberMapper.updateByPrimaryKeySelective(member);
        formService.upsertSingleFieldAnswer(member.getShId(), PAYED_TO, SubjectEnum.MEMBER_FIELD_FORM, memberId, new FormAnswerItem(DateUtil.format(member.getPayedTo(), "yyyy-MM-dd")));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchUpdatePayedTo(Integer shId, List<Long> memberIds, Date payedTo) {
        if (CollUtil.isEmpty(memberIds)) {
            return;
        }
        Date now = new Date();
        // 批量更新下推 shId 条件，避免按 id 批量改到其他协会
        ZPExample example = new ZPExample(XhyMember.class);
        example.or().andIn("id", memberIds).andEqualTo("shId", shId);
        List<XhyMember> scopedMembers = memberMapper.selectByExample(example);
        if (CollUtil.isEmpty(scopedMembers)) {
            return;
        }
        // 表单答案也要只写当前协会命中的会员，避免拿跨租户 id 写坏本协会表单
        List<Long> scopedMemberIds = scopedMembers.stream().map(XhyMember::getId).collect(Collectors.toList());
        XhyMember member = new XhyMember();
        member.setHasSync(false);
        member.setPayedTo(payedTo);
        member.setUpdateTime(now);
        memberMapper.updateByExampleSelective(member, example);
        formService.upsertSingleFieldAnswerByRecordIds(shId, PAYED_TO, SubjectEnum.MEMBER_FIELD_FORM, scopedMemberIds, Collections.singletonList(new FormAnswerItem(DateUtil.format(payedTo, "yyyy-MM-dd"))));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateExpireTime(Integer shId, List<Long> memberIds, Date expireTime) {
        if (CollUtil.isEmpty(memberIds)) {
            return;
        }
        ZPExample example = new ZPExample(XhyMember.class);
        example.or().andIn("id", memberIds).andEqualTo("shId", shId);
        List<XhyMember> scopedMembers = memberMapper.selectByExample(example);
        if (CollUtil.isEmpty(scopedMembers)) {
            return;
        }
        // 表单答案只写当前协会命中的会员，避免跨租户 id 写坏本协会表单
        List<Long> scopedMemberIds = scopedMembers.stream().map(XhyMember::getId).collect(Collectors.toList());
        if (expireTime == null) {
            formService.upsertSingleFieldAnswerByRecordIds(shId, EXPIRE_TIME, SubjectEnum.MEMBER_FIELD_FORM, scopedMemberIds, Collections.singletonList(new FormAnswerItem("")));
            memberMapper.updateExpireTime2Null(scopedMemberIds, shId);
            return;
        }
        XhyMember member = new XhyMember();
        member.setExpireTime(expireTime);
        member.setUpdateTime(new Date());
        member.setHasSync(false);
        memberMapper.updateByExampleSelective(member, example);
        formService.upsertSingleFieldAnswerByRecordIds(shId, EXPIRE_TIME, SubjectEnum.MEMBER_FIELD_FORM, scopedMemberIds, Collections.singletonList(new FormAnswerItem(DateUtil.format(expireTime, "yyyy-MM-dd"))));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateMemberPayedToAndExpireTime(Long memberId, Date endTime, Date effectiveTime) {
        // 不同订单可能同时推进同一会员，比较与写入必须基于当前锁读而非事务旧快照。
        XhyMember member = memberMapper.selectByIdForUpdate(memberId);
        if (member == null) {
            log.error("========会费缴纳更新会员时间失败，memberId：{}, endTime:{}", memberId, endTime);
            return;
        }
        ZpRole role = memberRoleService.getRoleByMemberId(memberId, member.getShId());
        boolean payedToExtended = false;
        if (endTime != null) {
            if (member.getPayedTo() == null || member.getPayedTo().before(endTime)) {
                member.setPayedTo(endTime);
                payedToExtended = true;
            }
        }
        if (effectiveTime == null) {
            effectiveTime = endTime;
        }
        if (!applyConfiguredArrearsExpire(member, role, payedToExtended)) {
            applyLegacyExpireTime(member, role, effectiveTime);
        }
        if (Constants.isForever(member.getPayedTo())) {
            memberMapper.clearTime(memberId, member.getJoinTime(), null);
            member.setExpireTime(null);
        }
        member.setHasSync(false);
        member.setUpdateTime(new Date());
        memberMapper.updateByPrimaryKeySelective(member);
        MemberFormDto memberFormDto = new MemberFormDto();
        memberFormDto.setMemberId(memberId);
        BeanUtils.copyProperties(member, memberFormDto);
        Integer shId = member.getShId();
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        Map<String, List<FormAnswerItem>> answerMap = memberFormDto.assembleAnswerMap();
        // 终身会籍已清空有效期时答案里不再带 expireTime，而保存是合并语义，这里显式写空避免残留原试用期日期
        if (member.getExpireTime() == null) {
            answerMap.put(EXPIRE_TIME.getId().toString(), Collections.singletonList(new FormAnswerItem("")));
        }
        XhyFormAnswer ans = new XhyFormAnswer();
        ans.setRecordId(memberId);
        ans.setShId(shId);
        ans.setAnswer(answerMap);
        ans.setFormId(formConfig.getMemberPool());
        formService.saveUserFieldAnswer(ans);
    }

    /**
     * 固定期限、自然年配置了允许欠费时长时，按「已缴费至 + 天数」计算。
     * 仅本次把已缴费至往后推了才写有效期。算出的有效期比当前更晚，或当前还没有有效期，才覆盖。不缩短。
     * 已缴费至没被这次往后推时有效期不动，也不再走原有效期分支。
     *
     * @param payedToExtended 本次是否把已缴费至往后推了
     * @return true 表示本配置已接管，调用方不再走原有效期分支
     */
    private boolean applyConfiguredArrearsExpire(XhyMember member, ZpRole role, boolean payedToExtended) {
        Integer memberModel = role.getMemberModel();
        if (!Objects.equals(memberModel, 1) && !Objects.equals(memberModel, 3)) {
            return false;
        }
        XhyGlobalConfig config = chamberConfigService.getGlobalConfig(member.getShId());
        Integer arrearsDays = config == null ? null : config.getMemberFeeArrearsDays();
        if (arrearsDays == null) {
            return false;
        }
        if (member.getPayedTo() == null || Constants.isForever(member.getPayedTo())) {
            return false;
        }
        if (!payedToExtended) {
            return true;
        }
        Date calculated = DateUtil.offsetDay(member.getPayedTo(), arrearsDays);
        if (member.getExpireTime() == null || calculated.after(member.getExpireTime())) {
            member.setExpireTime(calculated);
        }
        return true;
    }

    /**
     * 未配置允许欠费时长，或动态会费：沿用原规则。往年缴费不把有效期改成过去时间。
     */
    private void applyLegacyExpireTime(XhyMember member, ZpRole role, Date effectiveTime) {
        if (effectiveTime == null) {
            return;
        }
        boolean isBackPayPast = effectiveTime.before(DateUtil.beginOfDay(new Date()));
        if (role.getMemberModel() >= 2) {
            if (!isBackPayPast && (member.getExpireTime() == null || effectiveTime.after(member.getExpireTime()))) {
                member.setExpireTime(effectiveTime);
            }
        } else if (!isBackPayPast && member.getExpireTime() != null && member.getExpireTime().before(effectiveTime)) {
            member.setExpireTime(effectiveTime);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateMemberBranchId(Long memberId, Integer branchId) {
        if (branchId == null || branchId < 0) {
            return;
        }
        XhyMember member = memberQueryService.getMemberById(memberId);
        if (member == null) {
            log.error("========会费缴纳更新会员机构失败，memberId：{}, branchId:{}", memberId, branchId);
            return;
        }
        if (branchId.equals(member.getBranchId())) {
            return;
        }
        Integer oldBranchId = member.getBranchId();
        member.setBranchId(branchId);
        member.setHasSync(false);
        member.setUpdateTime(new Date());
        memberMapper.updateByPrimaryKeySelective(member);
        MemberFormDto memberFormDto = new MemberFormDto();
        memberFormDto.setMemberId(memberId);
        BeanUtils.copyProperties(member, memberFormDto);
        Integer shId = member.getShId();
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        XhyFormAnswer ans = new XhyFormAnswer();
        ans.setRecordId(memberId);
        ans.setShId(shId);
        ans.setAnswer(memberFormDto.assembleAnswerMap());
        ans.setFormId(formConfig.getMemberPool());
        formService.saveUserFieldAnswer(ans);
        Map<Integer, String> branchMap = chamberBranchService.getBranchMap(shId, true);
        String branchName = branchMap.getOrDefault(branchId, "");
        formService.upsertSingleFieldAnswer(shId, BRANCH_ID, SubjectEnum.MEMBER_FIELD_FORM, memberId, new FormAnswerItem(branchName, branchId.toString()));
        userArchivesService.addArchivesWhenBranchChange(shId, memberId, oldBranchId, branchId);
    }

    private BigDecimal getMembershipFeeByUser(Integer shId, XhyUser user, BigDecimal jobFee, Integer branchId) {
        return getEmployeeFeeDiscountByUser(shId, user, branchId).multiply(jobFee);
    }

    private BigDecimal getEmployeeFeeDiscount(XhyMember member) {
        if (member == null || !Objects.equals(member.getMemberType(), 1)) {
            return BigDecimal.ONE;
        }
        try {
            XhyUser user = userQueryService.getById(member.getUserId());
            return getEmployeeFeeDiscountByUser(member.getShId(), user, member.getBranchId());
        } catch (Exception e) {
            log.warn("单位员工会费折扣计算失败，按套餐原价生成，memberId：{}", member.getId(), e);
            return BigDecimal.ONE;
        }
    }

    private BigDecimal getEmployeeFeeDiscount(XhyMemberApply memberApply) {
        if (memberApply == null || !Objects.equals(memberApply.getMemberType(), 1)) {
            return BigDecimal.ONE;
        }
        XhyUser user = userQueryService.getById(memberApply.getSubjectId());
        return user == null ? BigDecimal.ONE : getEmployeeFeeDiscountByUser(memberApply.getShId(), user, memberApply.getBranchId());
    }

    private BigDecimal getEmployeeFeeDiscountByUser(Integer shId, XhyUser user, Integer branchId) {
        XhyCompanyEmployeePermission authPermission = getPermissionConfig(shId, true);
        if (hasEmployeeFeeDiscount(authPermission)) {
            if (Boolean.TRUE.equals(user.getAuthStatus()) && user.getCompanyId() != null && user.getCompanyId() > 0) {
                XhyMember companyMember = memberQueryService.getByCompanyId(user.getCompanyId(), branchId);
                if (memberQueryService.memberNotExpired(Collections.singletonList(companyMember))) {
                    return authPermission.getEmployeeDiscount();
                }
            }
            List<XhyMember> members = getMemberInfoByUserId(user.getId());
            if (CollUtil.isNotEmpty(members) && memberQueryService.memberNotExpired(members)) {
                return authPermission.getEmployeeDiscount();
            }
        }
        XhyCompanyEmployeePermission noAuthPermission = getPermissionConfig(shId, false);
        if (hasEmployeeFeeDiscount(noAuthPermission) && !Boolean.TRUE.equals(user.getAuthStatus()) && user.getCompanyId() != null && user.getCompanyId() > 0) {
            XhyMember companyMember = memberQueryService.getByCompanyId(user.getCompanyId(), branchId);
            if (memberQueryService.memberNotExpired(Collections.singletonList(companyMember))) {
                return noAuthPermission.getEmployeeDiscount();
            }
        }
        return BigDecimal.ONE;
    }

    private List<XhyMember> getMemberInfoByUserId(Long userId) {
        List<XhyMember> members = memberUserMapper.getMemberInfoByUserId(userId);
        List<XhyMember> memberList = memberQueryService.getByUserId(userId);
        memberList.addAll(members);
        memberList.removeIf(e -> !e.getMemberType().equals(2));
        return memberList;
    }

    private XhyCompanyEmployeePermission getPermissionConfig(Integer shId, Boolean authStatus) {
        ZPExample example = new ZPExample(XhyCompanyEmployeePermission.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", 0).andEqualTo("type", authStatus ? 1 : 0);
        return companyEmployeePermissionMapper.selectByExampleLimitOne(example);
    }

    private boolean hasEmployeeFeeDiscount(XhyCompanyEmployeePermission permissionConfig) {
        if (permissionConfig == null) {
            return false;
        }
        return Boolean.TRUE.equals(permissionConfig.getMemberPermission()) || Boolean.TRUE.equals(permissionConfig.getEnjoyEmployeeDiscount());
    }

    @Override
    public ZpMyJobMemShipList buildJobMembershipDetail(Long memberId, Integer shId) {
        ZpMyJobMemShipList jobMembership = memberQueryService.getJobMembership(memberId, shId);
        XhyGlobalConfig chamberSetting = chamberConfigService.getGlobalConfig(shId);
        Date payedTo = null;
        BigDecimal memberFee = null;
        if (jobMembership != null) {
            XhyMember member = memberQueryService.getMemberById(memberId);
            TKJob job = memberJobQueryService.findById(jobMembership.getJobId());
            memberFee = getMembershipFeeByMemberId(member, job);
            BigDecimal employeeDiscount = getEmployeeFeeDiscount(member);
            boolean customMemberFee = hasCustomFee(member);
            MemberFeePriceConfig customConfig = getV2CustomMemberFeePriceConfig(member);
            boolean customV2MemberFeePricing = customConfig != null;
            boolean jobV2MemberFeePricing = getV2MemberFeePriceConfig(job) != null;
            boolean v2MemberFeePricing = customV2MemberFeePricing || jobV2MemberFeePricing;
            if (memberFee != null) {
                jobMembership.setRealFee(memberFee);
                jobMembership.setMembershipFees(memberFee);
            }
            jobMembership.setMemberFeeAnnualStandardPrice(job.getMemberFeeAnnualStandardPrice() != null ? job.getMemberFeeAnnualStandardPrice() : resolveAnnualStandardPrice(job));
            if (chamberSetting.getMemberFeeChosen()) {
                jobMembership.setCustomFee(BigDecimal.valueOf(-1));
            }
            if (customV2MemberFeePricing) {
                jobMembership.setMemberFeePriceConfig(member.getCustomFeePriceConfig());
                if (customConfig.getYear1Price() == null) {
                    // 旧客户端通过单值标记跳过套餐优惠，避免展示金额与旧版下单校验不一致。
                    jobMembership.setCustomFee(memberFee);
                }
            } else if (!customMemberFee && (jobV2MemberFeePricing || memberFeePriceEnabled(job, chamberSetting))) {
                jobMembership.setMemberFeePriceConfig(job.getMemberFeePriceConfig());
            }
            if ((!customMemberFee || customV2MemberFeePricing) && v2MemberFeePricing) {
                jobMembership.setMemberFeePricingVersion(MemberFeePriceConfig.PRICING_VERSION_V2);
                if (Constants.isForever(member.getPayedTo())) {
                    jobMembership.setMemberFeePriceOptions(Collections.emptyList());
                } else {
                    int recommendedPayYear = resolveRecommendedPayYear(member, job, chamberSetting, jobMembership.getMemberModel());
                    jobMembership.setMemberFeePriceOptions(customV2MemberFeePricing ? buildMemberFeePriceOptions(job, chamberSetting, false, jobMembership.getMemberModel(), recommendedPayYear, BigDecimal.ONE, customConfig, true) : buildMemberFeePriceOptions(job, chamberSetting, false, jobMembership.getMemberModel(), recommendedPayYear, employeeDiscount));
                }
            }
            if (jobMembership.getFeeType() == 2) {
                jobMembership.setPayYear(chamberSetting.getSessionYears());
            }
            jobMembership.setMemberName(memberDisplayNameSupport.resolveDisplayName(member));
            if (jobMembership.getMemberModel() == 2) {
                if (jobMembership.getExpireTime() == null) {
                    jobMembership.setExpireTime(jobMembership.getPayedTo());
                }
                payedTo = jobMembership.getExpireTime();
            }
        }
        if (jobMembership != null && payedTo != null && !Constants.isForever(payedTo) && payedTo.after(new Date())) {
            long remainDays = DateUtil.between(payedTo, DateUtil.beginOfDay(new Date()), DateUnit.DAY);
            if (memberFee != null) {
                BigDecimal remainFee = memberFee.multiply(new BigDecimal(remainDays)).divide(BigDecimal.valueOf(365), 2, RoundingMode.HALF_EVEN);
                jobMembership.setRemainFee(remainFee);
            }
            jobMembership.setRemainDays((int) remainDays);
        }
        return jobMembership;
    }

    @Override
    public DefaultMemberFeePayYearsVo getDefaultMemberFeePayYears(Long memberId, Integer shId) {
        DefaultMemberFeePayYearsVo result = new DefaultMemberFeePayYearsVo();
        result.setPayYears(1);
        result.setSessionEndTime(resolveMaxOfferSessionEndTime(memberId, shId));
        XhyGlobalConfig chamberSetting = chamberConfigService.getGlobalConfig(shId);
        // 未开启按年可选时长、或开启「只缴本年」、或非按年缴费 → 默认 1 年
        if (!Boolean.TRUE.equals(chamberSetting.getMemberFeeYearDynamic()) || Boolean.TRUE.equals(chamberSetting.getMemberFeeNaturalYearCurrentOnly())) {
            return result;
        }
        ZpMyJobMemShipList jobMembership = memberQueryService.getJobMembership(memberId, shId);
        if (jobMembership == null || jobMembership.getFeeType() == null || jobMembership.getFeeType() != 1) {
            return result;
        }
        XhyMember member = memberQueryService.getMemberById(memberId);
        if (member == null || member.getPayedTo() == null) {
            return result;
        }
        result.setPayYears(calcDefaultPayYearsByOffers(member, result.getSessionEndTime()));
        return result;
    }

    private int resolveRecommendedPayYear(XhyMember member, TKJob job, XhyGlobalConfig chamberSetting, Integer memberModel) {
        if (member == null || member.getPayedTo() == null || memberFeeCurrentYearOnly(job, chamberSetting, memberModel)) {
            return 1;
        }
        return calcDefaultPayYearsByOffers(member, resolveMaxOfferSessionEndTime(member.getId(), member.getShId()));
    }

    /**
     * 取会籍下在任任职对应分支机构「当前届」截止时间的最大值
     */
    private Date resolveMaxOfferSessionEndTime(Long memberId, Integer shId) {
        List<XhyMemberOffer> offers = memberOfferService.getByMemberId(shId, memberId);
        if (CollUtil.isEmpty(offers)) {
            return null;
        }
        return offers.stream().map(offer -> resolveOfferValidityEndByBranchSession(shId, offer)).filter(Objects::nonNull).max(Date::compareTo).orElse(null);
    }

    /**
     * 按当前届截止时间最大值，计算自己缴费至起还需缴纳的年数。
     * 用年份推移避免闰年导致的天数误差（366 / 365 会多算一年）。
     */
    private Integer calcDefaultPayYearsByOffers(XhyMember member, Date maxValidityEnd) {
        if (maxValidityEnd == null) {
            return 1;
        }
        Date startTime = member.getPayedTo();
        if (maxValidityEnd.before(startTime)) {
            return 1;
        }
        int years = (int) DateUtil.betweenYear(startTime, maxValidityEnd, false);
        if (DateUtil.offsetYear(startTime, years).before(maxValidityEnd)) {
            years++;
        }
        return Math.max(1, Math.min(50, years));
    }

    /**
     * 任职有效期：该任职所属分支机构当前届的截止时间（总会 branchId=0）
     */
    private Date resolveOfferValidityEndByBranchSession(Integer shId, XhyMemberOffer offer) {
        Integer branchId = offer.getBranchId() != null ? offer.getBranchId() : 0;
        XhyOrgSession session = organizationService.getCurrentOrgSession(shId, branchId);
        if (session == null || session.getEndTime() == null) {
            return null;
        }
        return session.getEndTime();
    }

    @Override
    public MemberFeeBackPayInfoVo getBackPayInfo(Integer shId, Long memberId) {
        BackPayContext ctx = loadBackPayContext(shId, memberId);
        MemberFeeBackPayInfoVo vo = new MemberFeeBackPayInfoVo();
        vo.setJobId(ctx.job.getId());
        vo.setJobName(ctx.job.getJobName());
        vo.setAnnualFee(ctx.annualFee);
        vo.setMemberFeeOptionKey(ctx.memberFeeOptionKey);
        vo.setSessionStartTime(ctx.session.getStartTime());
        vo.setSessionEndTime(ctx.session.getEndTime());
        vo.setSessionNum(ctx.session.getSessionNum());
        vo.setYears(ctx.years);
        return vo;
    }

    @Override
    public void validateBackPayOrder(XhyMember member, Integer jobId, Integer backPayYear, BigDecimal fee, String memberFeeOptionKey) {
        if (member == null) {
            throw new ValidateException("未找到会员信息！");
        }
        BackPayContext ctx = loadBackPayContext(member.getShId(), member.getId());
        if (!Objects.equals(ctx.job.getId(), jobId)) {
            throw new ValidateException("往年会费仅支持当前职务！");
        }
        if (backPayYear == null) {
            throw new ValidateException("请选择缴费年份！");
        }
        MemberFeeBackPayYearVo yearVo = ctx.years.stream().filter(item -> Objects.equals(item.getYear(), backPayYear)).findFirst().orElseThrow(() -> new ValidateException("该年份不在本届可缴费范围内！"));
        if (Boolean.TRUE.equals(yearVo.getPaid())) {
            throw new ValidateException("该年度会费已缴纳！");
        }
        // pending 已在 loadBackPayContext 算好，避免再查库；与列表「处理中」口径一致
        if (Boolean.TRUE.equals(yearVo.getPending())) {
            throw new ValidateException("该年度会费正在处理中，请勿重复提交！");
        }
        validateBackPayFee(ctx.annualFee, ctx.memberFeeOptionKey, fee, memberFeeOptionKey);
    }

    private void validateBackPayFee(BigDecimal annualFee, String expectedOptionKey, BigDecimal fee, String memberFeeOptionKey) {
        if (fee == null || annualFee == null || fee.compareTo(annualFee) != 0) {
            throw new ValidateException("缴费金额有误！");
        }
        if (StrUtil.isNotBlank(expectedOptionKey)) {
            if (!expectedOptionKey.equals(memberFeeOptionKey)) {
                throw new ValidateException("请选择会费套餐！");
            }
            return;
        }
        if (StrUtil.isNotBlank(memberFeeOptionKey)) {
            throw new ValidateException("会费套餐已变更，请重新选择！");
        }
    }

    /**
     * 列表与下单共用：准入 + 本届年份状态 + 1 年金额，避免 validate 再全量查一遍。
     */
    private BackPayContext loadBackPayContext(Integer shId, Long memberId) {
        XhyMember member = requireBackPayMember(shId, memberId);
        TKJob job = requireBackPayJob(member);
        XhyOrgSession session = requireBackPaySession(member);
        BigDecimal annualFee = resolveBackPayAnnualFee(member, job);
        String memberFeeOptionKey = resolveBackPayOptionKey(member, job);
        List<MemberFeeBackPayYearVo> years = buildBackPayYears(member, session, job);
        return new BackPayContext(job, session, annualFee, memberFeeOptionKey, years);
    }


    private static final class BackPayContext {
        private final TKJob job;
        private final XhyOrgSession session;
        private final BigDecimal annualFee;
        private final String memberFeeOptionKey;
        private final List<MemberFeeBackPayYearVo> years;

        private BackPayContext(TKJob job, XhyOrgSession session, BigDecimal annualFee, String memberFeeOptionKey, List<MemberFeeBackPayYearVo> years) {
            this.job = job;
            this.session = session;
            this.annualFee = annualFee;
            this.memberFeeOptionKey = memberFeeOptionKey;
            this.years = years;
        }
    }

    /**
     * 自然年角色 + 非终身
     */
    private XhyMember requireBackPayMember(Integer shId, Long memberId) {
        if (memberId == null || memberId <= 0) {
            throw new ValidateException("请先登录会员");
        }
        XhyMember member = memberQueryService.getMemberById(memberId);
        if (member == null || !Objects.equals(member.getShId(), shId)) {
            throw new ValidateException("未找到会员信息！");
        }
        if (Constants.isForever(member.getPayedTo())) {
            throw new ValidateException("已终身缴费，无需再缴");
        }
        ZpRole role = memberRoleService.getRoleByMemberId(member.getId(), member.getShId());
        if (role == null || !Objects.equals(role.getMemberModel(), 3)) {
            throw new ValidateException("仅自然年会费模式支持往年缴费");
        }
        return member;
    }

    /**
     * 仅职务 fee_type=1（按年）可缴往年，避免按届/多年整段金额被 1 年区间误收
     */
    private TKJob requireBackPayJob(XhyMember member) {
        TKJob job = memberJobQueryService.findById(member.getJobId());
        if (job == null || Objects.equals(job.getForbidden(), 1)) {
            throw new ValidateException("创建订单失败，请确认职务是否存在！");
        }
        if (!Objects.equals(job.getFeeType(), 1)) {
            throw new ValidateException("当前职务缴费模式不支持缴纳往年会费");
        }
        return job;
    }

    /**
     * 本届必须今天落在届期内（getActiveOrgSession）；分会无当前届再回退总会。
     * 不用届数最大回退，避免展示已结束届次的年份。
     */
    private XhyOrgSession requireBackPaySession(XhyMember member) {
        Integer branchId = member.getBranchId() == null ? 0 : member.getBranchId();
        XhyOrgSession session = organizationService.getActiveOrgSession(member.getShId(), branchId);
        if (session == null && branchId != 0) {
            session = organizationService.getActiveOrgSession(member.getShId(), 0);
        }
        if (session == null) {
            throw new ValidateException("请先设置本届时间");
        }
        return session;
    }

    /**
     * 可缴年份：本届开始年 ～ min(本届结束年, 今年-1)，不含当年。
     * 已缴/处理中职务名取缴费记录 job；金额仅单自然年记录回填，多年合并不填以免整笔误导。
     */
    private List<MemberFeeBackPayYearVo> buildBackPayYears(XhyMember member, XhyOrgSession session, TKJob currentJob) {
        int startYear = DateUtil.year(session.getStartTime());
        int endYear = Math.min(DateUtil.year(session.getEndTime()), DateUtil.thisYear() - 1);
        List<XhyMembershipPayment> payments = membershipPaymentQueryService.findByMemberId(member.getShId(), Collections.singletonList(member.getId()), null);
        // inFlight 是 payments 子集，jobMap 直接用全量即可
        List<XhyMembershipPayment> inFlightPayments = membershipPaymentQueryService.findInFlightUneffectivePayments(payments);
        Map<Integer, TKJob> jobMap = membershipPaymentQueryService.getJobMap(payments);
        List<MemberFeeBackPayYearVo> years = new ArrayList<>();
        // startYear > endYear 时不进循环 → 前端「暂无往年会费可缴」
        for (int year = startYear; year <= endYear; year++) {
            years.add(buildBackPayYearItem(year, payments, inFlightPayments, jobMap, currentJob));
        }
        return years;
    }

    private MemberFeeBackPayYearVo buildBackPayYearItem(int year, List<XhyMembershipPayment> payments, List<XhyMembershipPayment> inFlightPayments, Map<Integer, TKJob> jobMap, TKJob currentJob) {
        MemberFeeBackPayYearVo item = new MemberFeeBackPayYearVo();
        item.setYear(year);
        XhyMembershipPayment paidPayment = findCoveringPayment(payments, year, true);
        boolean paid = paidPayment != null;
        item.setPaid(paid);
        // 已缴优先；未缴再看处理中（对公待审/未到账/已付未生效）
        XhyMembershipPayment pendingPayment = paid ? null : findCoveringPayment(inFlightPayments, year, false);
        item.setPending(pendingPayment != null);
        fillBackPayYearDisplay(item, year, paidPayment, pendingPayment, jobMap, currentJob);
        return item;
    }

    /**
     * 已缴/处理中：展示该笔职务；金额仅起止都在该自然年时回填。
     * 未缴：职务用当前职务（往年按当前职务 1 年标准价缴）。
     */
    private void fillBackPayYearDisplay(MemberFeeBackPayYearVo item, int year, XhyMembershipPayment paidPayment, XhyMembershipPayment pendingPayment, Map<Integer, TKJob> jobMap, TKJob currentJob) {
        if (paidPayment != null) {
            item.setJobName(resolvePaymentJobName(jobMap, paidPayment.getJobId()));
            if (isExactNaturalYearPayment(paidPayment, year)) {
                item.setPayment(paidPayment.getPayment());
            }
            return;
        }
        if (pendingPayment != null) {
            item.setJobName(resolvePaymentJobName(jobMap, pendingPayment.getJobId()));
            if (isExactNaturalYearPayment(pendingPayment, year)) {
                item.setPayment(pendingPayment.getPayment());
            }
            return;
        }
        item.setJobName(currentJob.getJobName());
    }

    private String resolvePaymentJobName(Map<Integer, TKJob> jobMap, Integer jobId) {
        if (jobId == null) {
            return null;
        }
        TKJob job = jobMap.get(jobId);
        return job != null ? job.getJobName() : null;
    }

    /**
     * 起止年份都落在目标自然年 → 可展示该笔金额；跨年覆盖则只标已缴不展示整笔总额
     */
    private boolean isExactNaturalYearPayment(XhyMembershipPayment payment, int year) {
        if (payment == null || payment.getStartTime() == null || payment.getEndTime() == null) {
            return false;
        }
        return DateUtil.year(payment.getStartTime()) == year && DateUtil.year(payment.getEndTime()) == year;
    }

    /**
     * 覆盖该年 12-31 的缴费记录；requireEffective=true 只取已生效。
     * 优先返回单自然年记录，否则任意覆盖记录（用于标记已缴，金额另判）。
     */
    private XhyMembershipPayment findCoveringPayment(List<XhyMembershipPayment> payments, int year, boolean requireEffective) {
        if (CollUtil.isEmpty(payments)) {
            return null;
        }
        List<XhyMembershipPayment> covering = payments.stream().filter(payment -> coversYearEnd(payment, year)).filter(payment -> !requireEffective || Boolean.TRUE.equals(payment.getEffective())).collect(Collectors.toList());
        if (covering.isEmpty()) {
            return null;
        }
        return covering.stream().filter(payment -> isExactNaturalYearPayment(payment, year)).findFirst().orElse(covering.get(0));
    }

    /**
     * 是否覆盖该年 12-31，口径与 {@code existsPaymentCoveringYear} 一致。
     */
    private boolean coversYearEnd(XhyMembershipPayment payment, int year) {
        if (payment == null || payment.getStartTime() == null || payment.getEndTime() == null) {
            return false;
        }
        Date yearEnd = DateUtil.parse(year + "-12-31");
        return !payment.getStartTime().after(yearEnd) && !payment.getEndTime().before(yearEnd);
    }

    /**
     * v2 取 YEAR_1；否则按年 1 年标准价（含一人一费/折扣）
     */
    private BigDecimal resolveBackPayAnnualFee(XhyMember member, TKJob job) {
        XhyGlobalConfig chamberSetting = chamberConfigService.getGlobalConfig(member.getShId());
        if (canUseV2BackPayPricing(member, job)) {
            MemberFeePaymentPlan yearOne = findBackPayYearOnePlan(member, job, chamberSetting);
            if (yearOne == null || yearOne.getAmount() == null) {
                throw new ValidateException("当前职务未配置年度会费");
            }
            return yearOne.getAmount();
        }
        BigDecimal fee = getMembershipPayFeeByMember(member, job, 1, false, chamberSetting);
        if (fee == null) {
            throw new ValidateException("当前职务未配置年度会费");
        }
        return fee;
    }

    private String resolveBackPayOptionKey(XhyMember member, TKJob job) {
        return canUseV2BackPayPricing(member, job) ? MemberFeePriceConfig.yearOptionKey(1) : null;
    }

    private boolean canUseV2BackPayPricing(XhyMember member, TKJob job) {
        boolean customV2 = hasV2CustomMemberFeePriceConfig(member);
        if (hasCustomFee(member) && !customV2) {
            return false;
        }
        return customV2 || hasV2MemberFeePriceConfig(job);
    }

    private MemberFeePaymentPlan findBackPayYearOnePlan(XhyMember member, TKJob job, XhyGlobalConfig chamberSetting) {
        String yearOneKey = MemberFeePriceConfig.yearOptionKey(1);
        return getMemberFeePaymentPlans(member, job, chamberSetting, false).stream().filter(plan -> yearOneKey.equals(plan.getOptionKey())).findFirst().orElse(null);
    }
}
