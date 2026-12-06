package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.PageHelper;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.bo.ChamberBo;
import com.shy.common.bo.ChamberBranchBo;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.MemberFeePriceConfig;
import com.shy.common.enums.Constants;
import com.shy.common.enums.StaticFieldPool;
import com.shy.common.event.BranchAddEvent;
import com.shy.common.event.BranchDeleteEvent;
import com.shy.common.event.ChamberInitEvent;
import com.shy.common.itfc.JobNameExternalDisplay;
import com.shy.common.itfc.SortDragEnable;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.RedisUtil;
import com.shy.db.dao.TKJobMapper;
import com.shy.db.dao.ZpStaticJobMapper;
import com.shy.db.entity.*;
import com.shy.common.enums.ChamberTypeEnum;
import com.shy.db.enums.MemberTypeEnum;
import com.shy.db.enums.OrderTypeEnum;
import com.shy.db.service.*;
import com.shy.db.service.support.MemberOfferQuerySupport;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.JobMemberList;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import javax.annotation.Nullable;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/6
 */
@Service
public class JobServiceImpl implements JobService, SortDragEnable {

    private static final int MEMBER_FEE_PRICING_VERSION_V2 = 2;

    private static final Set<String> MEMBER_FEE_PRICE_CONFIG_FIELDS = new HashSet<>(Arrays.asList(
            "applyPrice", "year1Price", "year2Price", "year3Price", "year4Price", "year5Price"));

    private static final Set<String> MEMBER_FEE_PRICE_CONFIG_V2_FIELDS;

    static {
        Set<String> fields = new HashSet<>(MEMBER_FEE_PRICE_CONFIG_FIELDS);
        fields.add("pricingVersion");
        fields.add("lifetimePrice");
        MEMBER_FEE_PRICE_CONFIG_V2_FIELDS = Collections.unmodifiableSet(fields);
    }

    @Autowired
    private TKJobMapper jobMapper;
    @Autowired
    private MemberQueryService memberQueryService;
    @Autowired
    private MemberOfferQuerySupport memberOfferQuerySupport;
    // 会员行批量更新走 mapper-only 写支撑（#4049 断环：不再注入 MemberWriteService）
    @Autowired
    private MemberRowWriteSupport memberRowWriteSupport;
    @Autowired
    private ZpStaticJobMapper staticJobMapper;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private ChamberBranchService chamberBranchService;
    @Autowired
    private ChamberConfigService chamberConfigService;
    @Autowired
    private FormService formService;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void addJobNew(TKJob job) {
        normalizeJobMemberTypeAndCanApply(job, null);
        normalizeAndValidateMemberFeePriceConfig(job, null);
        normalizeMaxCommitteeFollow(job);
        TKJob existJob = getIdByShIdAndJobName(job.getShId(), job.getJobName(), job.getBranchId(), job.getType(), job.getBranchType());
        AssertUtils.error(existJob != null, "此职务已经存在");

        int sort = getSortByRoleCode(job.getShId(), job.getRoleCode(), job.getBranchId(), job.getType(), job.getBranchType());
        job.setSortOrder(sort + 1);

        jobMapper.updateDownSort(job.getShId(), job.getSortOrder(), job.getBranchId(), job.getType());

        job.setCreateTime(new Date());
        job.setUpdateTime(new Date());
        if (job.getSkipElection() == null) {
            job.setSkipElection(false);
        }
        jobMapper.insertSelective(job);

        //新增职务会影响官网导航目录与会员风采 tab，清理对外缓存
        clearJobExternalCache(job.getShId());
    }

    /**
     * 会员等级保存前归一：
     * 1) 适用类型按超管「协会会员类型」收敛：单类型协会强制为该类型，混合协会允许 1/2/3；
     * 2) 开放申请收敛为 0/1：新增默认 1，编辑未传则保留原值。
     * 任职职务不参与会员等级口径，统一存共用。
     */
    private void normalizeJobMemberTypeAndCanApply(TKJob job, TKJob oldJob) {
        if (!Objects.equals(job.getType(), 1)) {
            job.setMemberType(3);
            return;
        }

        Integer chamberMemberType = getChamberMemberType(oldJob != null ? oldJob.getShId() : job.getShId());
        Integer memberType = job.getMemberType();
        if (chamberMemberType == 1 || chamberMemberType == 2) {
            // 单类型协会：不信任前端传值，直接取协会会员类型，避免出现该协会不存在的等级类型
            memberType = chamberMemberType;
        } else {
            // 混合协会：缺省按共用兼容老接口，仅允许 1/2/3
            memberType = memberType == null ? 3 : memberType;
            AssertUtils.error(memberType < 1 || memberType > 3, "适用会员类型参数不正确");
        }
        job.setMemberType(memberType);

        Integer canApply = job.getCanApply();
        if (canApply == null) {
            // 新增默认开放申请；编辑未传则保留原值，避免老前端漏传被清成 0
            canApply = oldJob == null || oldJob.getCanApply() == null ? 1 : oldJob.getCanApply();
        }
        job.setCanApply(canApply > 0 ? 1 : 0);
    }

    /**
     * 会员等级「可关注专委会数」归一（bug 8295，2026-11-30 口径调整）：
     * 1) 只有会员等级（type=1）使用该列，任职职务一律写 null；
     * 2) 空值 = 不限制（存 null）；0 = 不允许关注（原样存 0）；1-999 = 上限；
     * 3) 负数、超过 999 一律报错，避免误填被静默改成其它含义；
     * 4) 本列 0 的语义与 max_committee_offer 不同：max_committee_offer 的 0 是「不限制」，本列不是。
     */
    private void normalizeMaxCommitteeFollow(TKJob job) {
        if (!Objects.equals(job.getType(), 1)) {
            job.setMaxCommitteeFollow(null);
            return;
        }
        Integer maxFollow = job.getMaxCommitteeFollow();
        if (maxFollow == null) {
            return;
        }
        AssertUtils.error(maxFollow < 0, "可关注专委会数不能小于 0（0 表示不允许关注，留空表示不限制）");
        AssertUtils.error(maxFollow > 999, "可关注专委会数不能大于 999");
    }

    /**
     * 读取协会的会员类型配置：1个人 2单位 3个人+单位；未配置按混合处理
     */
    private Integer getChamberMemberType(Integer shId) {
        if (shId == null) {
            return 3;
        }
        XhyGlobalConfig config = chamberConfigService.getGlobalConfig(shId);
        if (config == null || config.getMemberTypeExist() == null) {
            return 3;
        }
        return config.getMemberTypeExist();
    }

    private int getSortByRoleCode(Integer shId, Integer roleCode, Integer branchId, Integer type, Integer branchType) {
        ZPExample example = new ZPExample(TKJob.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andLessThanOrEqualTo("roleCode", roleCode)
                .andEqualTo("type", type)
                .andEqualTo("branchId", branchId).andEqualTo("deleted", 0);
        if(branchType != null){
            criteria.andEqualTo("branchType", branchType);
        }
        return jobMapper.selectCountByExample(example);
    }

    @Override
    public Map<String, Object> getJobList(Integer shId, Integer roleCode, Integer branchId, Integer type, Integer branchType) {
        return getJobList(shId, roleCode, branchId, type, branchType, null, null);
    }

    @Override
    public Map<String, Object> getJobList(Integer shId, Integer roleCode, Integer branchId, Integer type, Integer branchType,
                                          Integer memberType, List<Integer> includeJobIds) {
        List<TKJob> jobList = getByShId(shId, branchId, type, roleCode, branchType);
        // 会员等级按会员类型过滤：只保留“该类型 + 共用”；includeJobIds 用于回显存量不一致的当前等级
        if (Objects.equals(type, 1) && memberType != null) {
            Set<Integer> includeIds = includeJobIds == null ? Collections.emptySet()
                    : includeJobIds.stream().filter(Objects::nonNull).collect(Collectors.toSet());
            jobList = jobList.stream()
                    .filter(e -> isLevelApplicableToMemberType(e.getMemberType(), memberType)
                            || includeIds.contains(e.getId()))
                    .collect(Collectors.toList());
        }

        Map<String, Object> map = new HashMap<>();
        map.put("list", jobList);
        map.put("count", jobList.size());
        return map;
    }

    /**
     * 等级适用类型是否包含指定会员类型：1个人 2单位 3共用；为空视为共用（兼容未回填数据）
     */
    private boolean isLevelApplicableToMemberType(Integer levelMemberType, Integer memberType) {
        if (levelMemberType == null || levelMemberType == 3) {
            return true;
        }
        return Objects.equals(levelMemberType, memberType);
    }

    @Override
    public List<TKJob> getSettleJobs(Integer shId, Integer branchId) {
        // 企业入驻按“单位 + 共用”且已开放申请过滤，避免入驻选到个人等级
        return findByShId(shId, branchId, 1).stream()
                .filter(e -> isLevelApplicableToMemberType(e.getMemberType(), MemberTypeEnum.COMPANY.getMemberType()))
                // 兼容迁移前的旧位值（1/2/3 都视为已开放），迁移后均为 0/1
                .filter(e -> e.getCanApply() != null && e.getCanApply() > 0)
                .collect(Collectors.toList());
    }


    private List<TKJob> getByShId(Integer shId, Integer branchId, Integer type,Integer roleCode,Integer branchType) {
        ZPExample example = new ZPExample(TKJob.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId)
                .andEqualTo("deleted", 0);
        if (roleCode != null) {
            criteria.andEqualTo("roleCode", roleCode);
        }
        //如果职务类型不为空
        if (type != null) {
            criteria.andEqualTo("type", type);
            //任职职务只有一套，数据库存储的branchId=0，通过branchType区分，一类是专委会类型的任职，一类是分会任职
            if (type == 2) {
                //根据branchId查询分支机构类型
                if (branchType == null) {
                    branchType = chamberBranchService.getBranchType(branchId);
                }
                if (branchType > 0) {
                    criteria.andEqualTo("branchType", branchType);
                }
                branchId = 0;
            }
        }
        branchId = branchId == null ? 0 : branchId;
        criteria.andEqualTo("branchId", branchId);

        example.setOrderByClause("sort_order");
        return jobMapper.selectByExample(example);
    }

    @Override
    public List<TKJob> findByShId(Integer shId, @Nullable Integer branchId, Integer type) {
        return getByShId(shId, branchId, type, null, null);
    }

    @Override
    public TKJob findById(Integer jobId) {
        return jobMapper.selectByPrimaryKey(jobId);
    }

    @Override
    public Integer updateJobForbidden(Integer shId, Integer id, Integer isForbid) {
        XhyMember member = memberQueryService.getExistByJobId(shId, id);
        if (member != null && isForbid == 1) {
            throw new ValidateException("当前职务有会员任职中，请先前往修改该会员的职务！");
        }
        TKJob job = jobMapper.selectByPrimaryKeyWithTenant(id, shId);
        if (job == null) {
            throw new ValidateException("职务不存在！");
        }
        job.setForbidden(isForbid);

        int updated = jobMapper.updateByPrimaryKeySelective(job);
        //先落库再清缓存，避免"清理与写入"之间被并发读回填旧数据
        clearJobExternalCache(job.getShId());

        return updated;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateJob(Integer jobId, TKJob job, XhyPrincipal principal) {
        TKJob oldJob = jobMapper.selectByPrimaryKey(jobId);
        AssertUtils.error(oldJob == null, "职务不存在！");
        normalizeAndValidateMemberFeePriceConfig(job, oldJob);
        TKJob existJob = getIdByShIdAndJobName(job.getShId(), job.getJobName(), job.getBranchId(), job.getType(), job.getBranchType());
        if (existJob != null && !existJob.getId().equals(jobId)) {
            throw new ValidateException("职务名称已经存在！");
        }

        job.setId(jobId);
        job.setUpdateTime(new Date());
        job.setType(oldJob.getType());
        normalizeJobMemberTypeAndCanApply(job, oldJob);
        normalizeMaxCommitteeFollow(job);

        jobMapper.updateByPrimaryKeySelective(job);
        // 留空 = 不限制，归一是 null；selective 更新会跳过 null，必须显式置 NULL，否则旧值残留。
        // 0 = 不允许关注，是非 null，selective 会正常写入，不要在这里清掉。
        if (job.getMaxCommitteeFollow() == null) {
            jobMapper.clearMaxCommitteeFollow(jobId);
        }

        //如果职务已经有会员任职，不让修改
        if (!oldJob.getJobName().equals(job.getJobName())) {
            updateMemberJobName(job.getShId(), job, principal);
        }

        //仅职务名/对外显示名称变化才影响官网对外展示；会费、说明等字段无需清缓存
        boolean displayChanged = !StrUtil.equals(StrUtil.trimToEmpty(oldJob.getJobName()), StrUtil.trimToEmpty(job.getJobName()))
                || !StrUtil.equals(StrUtil.trimToEmpty(oldJob.getExternalDisplayName()), StrUtil.trimToEmpty(job.getExternalDisplayName()));
        if (displayChanged) {
            //职务名或对外显示名称变更后清理官网缓存，避免对外名称不即时生效
            clearJobExternalCache(job.getShId());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateJob(Integer jobId, TKJob job, XhyPrincipal principal, Integer shId) {
        // 修改前按 id + 登录租户确认职务归属
        TKJob oldJob = jobMapper.selectByPrimaryKeyWithTenant(jobId, shId);
        if (oldJob == null) {
            throw new ValidateException("职务不存在！");
        }
        job.setShId(shId);
        updateJob(jobId, job, principal);
    }

    /**
     * 职务变更后清理官网对外缓存。
     * 官网导航缓存实际 key 为 PC_WEB_NAVIGATION:{shId}:{siteId}；官网按职务会员风采为 PC_MEMBER_GUIDE:{shId}:...。
     * 二者都带维度后缀，必须按前缀批量删除——只 del 不带维度后缀的 key 删不掉，会导致对外名称/目录不即时生效。
     */
    private void clearJobExternalCache(Integer shId) {
        if (shId == null) {
            return;
        }
        redisUtil.batchDel(Constants.PC_WEB_NAVIGATION + shId + ":");
        redisUtil.batchDel(Constants.PC_MEMBER_GUIDE + shId + ":");
    }

    private void normalizeAndValidateMemberFeePriceConfig(TKJob job, TKJob oldJob) {
        MemberFeePriceConfig oldConfig = parseMemberFeePriceConfig(
                oldJob == null ? null : oldJob.getMemberFeePriceConfig(), false);
        boolean oldV2Config = oldConfig != null
                && Objects.equals(oldConfig.getPricingVersion(), MEMBER_FEE_PRICING_VERSION_V2);
        boolean legacyFeeModeSwitchRequested = oldV2Config
                && oldJob != null
                && Objects.equals(oldJob.getFeeType(), 1)
                && isLegacyNonAnnualFeeType(job.getFeeType());
        BigDecimal requestedAnnualStandardPrice = job.getMemberFeeAnnualStandardPrice();
        AssertUtils.error(requestedAnnualStandardPrice != null
                        && requestedAnnualStandardPrice.compareTo(BigDecimal.ZERO) < 0,
                "会费年度标准价不能小于0！");

        String configJson = job.getMemberFeePriceConfig();
        if (StrUtil.isBlank(configJson)) {
            if (legacyFeeModeSwitchRequested) {
                disableV2ForLegacyFeeMode(job, "{}");
                return;
            }
            syncAnnualStandardPriceFromLegacyRequest(job);
            boolean zeroAnnualStandardPrice = job.getMemberFeeAnnualStandardPrice() != null
                    && job.getMemberFeeAnnualStandardPrice().compareTo(BigDecimal.ZERO) == 0;
            if (zeroAnnualStandardPrice) {
                if (isLegacyAnnualFeeRequest(job)) {
                    job.setMemberFeePriceConfig("{}");
                    return;
                }
                clearMemberFeePriceConfig(job, oldJob);
                return;
            }
            if (oldV2Config) {
                job.setMemberFeePriceConfig(oldJob.getMemberFeePriceConfig());
                return;
            }
            if (job.getMembershipFees() != null && job.getMembershipFees().compareTo(BigDecimal.ZERO) <= 0) {
                job.setMemberFeePriceConfig("{}");
            }
            return;
        }

        JSONObject requestConfigObject = parseMemberFeePriceConfigObject(configJson);
        MemberFeePriceConfig requestConfig = requestConfigObject.toJavaObject(MemberFeePriceConfig.class);
        boolean v2Request = Objects.equals(requestConfig.getPricingVersion(), MEMBER_FEE_PRICING_VERSION_V2);
        Set<String> requestFields = v2Request
                ? MEMBER_FEE_PRICE_CONFIG_V2_FIELDS : MEMBER_FEE_PRICE_CONFIG_FIELDS;
        AssertUtils.error(!requestFields.containsAll(requestConfigObject.keySet()), "会费优惠价配置格式错误！");
        boolean legacyFeeModeSwitch = legacyFeeModeSwitchRequested && !v2Request;
        if (legacyFeeModeSwitch) {
            disableV2ForLegacyFeeMode(job, requestConfigObject.toJSONString());
        }
        if (!v2Request) {
            syncAnnualStandardPriceFromLegacyRequest(job);
        }

        boolean zeroAnnualStandardPrice = job.getMemberFeeAnnualStandardPrice() != null
                && job.getMemberFeeAnnualStandardPrice().compareTo(BigDecimal.ZERO) == 0;
        if (zeroAnnualStandardPrice && requestConfigObject.isEmpty()) {
            if (legacyFeeModeSwitch || (!v2Request && isLegacyAnnualFeeRequest(job))) {
                return;
            }
            clearMemberFeePriceConfig(job, oldJob);
            return;
        }

        JSONObject effectiveConfigObject = requestConfigObject;
        if (oldV2Config && !v2Request && !legacyFeeModeSwitch) {
            JSONObject oldConfigObject = parseMemberFeePriceConfigObject(oldJob.getMemberFeePriceConfig());
            MEMBER_FEE_PRICE_CONFIG_FIELDS.forEach(oldConfigObject::remove);
            oldConfigObject.putAll(requestConfigObject);
            effectiveConfigObject = oldConfigObject;
            job.setMemberFeePriceConfig(effectiveConfigObject.toJSONString());
        }

        MemberFeePriceConfig config = effectiveConfigObject.toJavaObject(MemberFeePriceConfig.class);
        boolean v2Config = Objects.equals(config.getPricingVersion(), MEMBER_FEE_PRICING_VERSION_V2);
        BigDecimal standardPrice = resolveMemberFeeStandardPrice(job, oldJob, v2Config);
        boolean hasConfiguredPrice = config.configuredPrices().stream().anyMatch(Objects::nonNull);

        if (v2Config) {
            validateMemberFeePrice(standardPrice, "会费年度标准价", false);
            syncLegacyAnnualStandardPrice(job, oldJob, standardPrice);
        } else if (standardPrice == null || standardPrice.compareTo(BigDecimal.ZERO) <= 0) {
            AssertUtils.error(hasConfiguredPrice, "会费标准大于0时才可设置优惠价！");
            job.setMemberFeePriceConfig("{}");
            return;
        }

        if (config.getApplyPrice() != null) {
            // 零元入会依赖 V2 套餐及免费订单；旧端单值计价不具备该提交契约。
            validateMemberFeePrice(config.getApplyPrice(), "入会价", v2Config);
        }
        for (BigDecimal price : Arrays.asList(config.getYear1Price(), config.getYear2Price(),
                config.getYear3Price(), config.getYear4Price(), config.getYear5Price(), config.getLifetimePrice())) {
            if (price == null) {
                continue;
            }
            validateMemberFeePrice(price, "会费实价", false);
        }
    }

    private boolean isLegacyNonAnnualFeeType(Integer feeType) {
        return Objects.equals(feeType, 2) || Objects.equals(feeType, 3) || Objects.equals(feeType, 4);
    }

    private boolean isLegacyAnnualFeeRequest(TKJob job) {
        return Objects.equals(job.getFeeType(), 1) && job.getMembershipFees() != null;
    }

    private void syncAnnualStandardPriceFromLegacyRequest(TKJob job) {
        // 旧端的按年 membershipFees 是年度价，包括退出 v2 后再次切回按年的场景。
        if (job.getMemberFeeAnnualStandardPrice() == null
                && Objects.equals(job.getFeeType(), 1)
                && job.getMembershipFees() != null
                && job.getMembershipFees().compareTo(BigDecimal.ZERO) >= 0) {
            job.setMemberFeeAnnualStandardPrice(job.getMembershipFees());
        }
    }

    private void disableV2ForLegacyFeeMode(TKJob job, String legacyConfigJson) {
        // 旧端显式切换缴费模式时必须退出 v2，否则旧 feeType 会被年度投影静默覆盖。
        job.setMemberFeeAnnualStandardPrice(BigDecimal.ZERO);
        job.setMemberFeePriceConfig(legacyConfigJson);
    }

    private void clearMemberFeePriceConfig(TKJob job, TKJob oldJob) {
        job.setMemberFeePriceConfig("{}");
        Integer legacyFeeType = oldJob == null ? job.getFeeType() : oldJob.getFeeType();
        if (legacyFeeType == null || legacyFeeType == 1) {
            job.setFeeType(1);
            job.setMembershipFees(BigDecimal.ZERO);
        } else if (oldJob != null) {
            job.setFeeType(oldJob.getFeeType());
            job.setMembershipFees(oldJob.getMembershipFees());
        }
    }

    private MemberFeePriceConfig parseMemberFeePriceConfig(String configJson, boolean required) {
        if (StrUtil.isBlank(configJson)) {
            if (required) {
                throw new ValidateException("会费优惠价配置格式错误！");
            }
            return null;
        }
        return parseMemberFeePriceConfigObject(configJson).toJavaObject(MemberFeePriceConfig.class);
    }

    private JSONObject parseMemberFeePriceConfigObject(String configJson) {
        try {
            JSONObject configObject = JSONObject.parseObject(configJson);
            AssertUtils.error(configObject == null, "会费优惠价配置格式错误！");
            return configObject;
        } catch (ValidateException e) {
            throw e;
        } catch (Exception e) {
            throw new ValidateException("会费优惠价配置格式错误！");
        }
    }

    private BigDecimal resolveMemberFeeStandardPrice(TKJob job, TKJob oldJob, boolean v2Config) {
        if (v2Config) {
            return job.getMemberFeeAnnualStandardPrice() != null
                    ? job.getMemberFeeAnnualStandardPrice()
                    : oldJob == null ? null : oldJob.getMemberFeeAnnualStandardPrice();
        }
        return job.getMembershipFees() != null
                ? job.getMembershipFees()
                : oldJob == null ? null : oldJob.getMembershipFees();
    }

    private void syncLegacyAnnualStandardPrice(TKJob job, TKJob oldJob, BigDecimal standardPrice) {
        Integer feeType = oldJob == null ? job.getFeeType() : oldJob.getFeeType();
        if (oldJob != null && feeType != null && feeType != 1) {
            job.setMembershipFees(oldJob.getMembershipFees());
            return;
        }
        if (feeType == null || feeType == 1) {
            job.setFeeType(1);
            job.setMembershipFees(standardPrice);
        }
    }

    private void validateMemberFeePrice(BigDecimal price, String fieldName, boolean allowZeroPrice) {
        AssertUtils.error(price == null || (allowZeroPrice
                        ? price.compareTo(BigDecimal.ZERO) < 0 : price.compareTo(BigDecimal.ZERO) <= 0),
                fieldName + (allowZeroPrice ? "不能小于0！" : "必须大于0！"));
        AssertUtils.error(price.compareTo(MemberFeePriceConfig.MAX_PRICE) > 0,
                fieldName + "不能超过1000000元！");
        AssertUtils.error(price.stripTrailingZeros().scale() > 2, fieldName + "最多保留2位小数！");
    }

    /**
     * 职务改名后同步冗余名称：会员表 job_name + 会员/任职表单 JOB_ID 答案。
     */
    private void updateMemberJobName(Integer shId, TKJob job, XhyPrincipal principal) {
        List<Integer> jobIds = Collections.singletonList(job.getId());
        List<XhyMember> members = memberQueryService.getByJobIds(shId, jobIds);
        List<XhyMemberOffer> offers = memberOfferQuerySupport.getByJobIds(shId, jobIds);

        if (principal.getIsAdmin() < 3 && (!members.isEmpty() || !offers.isEmpty())) {
            throw new ValidateException("无法修改职务名称！");
        }
        if (members.isEmpty() && offers.isEmpty()) {
            return;
        }

        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        List<XhyFormAnswer> formAnswersToUpdate = new ArrayList<>();

        if (!members.isEmpty()) {
            Map<Integer, String> branchMap = chamberBranchService.getBranchMap(job.getShId(), false);
            List<Long> memberIds = members.stream().map(XhyMember::getId).collect(Collectors.toList());
            List<XhyFormAnswer> memberFormAnswers = formService.getAnsByRecordIds(shId, formConfig.getMemberPool(), memberIds);
            Map<Long, XhyFormAnswer> answerMap = memberFormAnswers.stream()
                    .collect(Collectors.toMap(XhyFormAnswer::getRecordId, e -> e));

            List<TKJob> jobs = findByShId(shId, job.getBranchId(), job.getType());
            Map<Integer, String> jobMap = jobs.stream().collect(Collectors.toMap(TKJob::getId, TKJob::getJobName));

            for (XhyMember member : members) {
                Integer branchId = job.getBranchId();
                String jobName = Stream.of(member.getJobId(), member.getJob2(), member.getJob3())
                        .filter(e -> e != null && e > 0)
                        .map(e -> branchMap.get(branchId) + jobMap.getOrDefault(e, ""))
                        .collect(Collectors.joining(","));
                member.setJobName(jobName);
                List<FormAnswerItem> itemList = Stream.of(member.getJobId(), member.getJob2(), member.getJob3())
                        .filter(e -> e != null && e > 0)
                        .map(e -> {
                            FormAnswerItem answerItem = new FormAnswerItem();
                            answerItem.setAnswer(jobMap.get(e));
                            answerItem.setBizValue(e.toString());
                            return answerItem;
                        }).collect(Collectors.toList());
                XhyFormAnswer answer = answerMap.get(member.getId());
                if (answer != null) {
                    answer.getAnswer().put(StaticFieldPool.JOB_ID.getId().toString(), itemList);
                }
            }

            memberRowWriteSupport.batchUpdateSelective(members);
            formAnswersToUpdate.addAll(memberFormAnswers);
        }

        if (!offers.isEmpty()) {
            List<Long> offerIds = offers.stream().map(XhyMemberOffer::getId).collect(Collectors.toList());
            List<XhyFormAnswer> offerFormAnswers = formService.getAnsByRecordIds(shId, formConfig.getMemberPool(), offerIds);
            Map<Long, XhyFormAnswer> offerAnswerMap = offerFormAnswers.stream()
                    .collect(Collectors.toMap(XhyFormAnswer::getRecordId, e -> e, (a, b) -> a));

            List<FormAnswerItem> itemList = Collections.singletonList(
                    new FormAnswerItem(job.getJobName(), job.getId().toString()));
            for (XhyMemberOffer offer : offers) {
                XhyFormAnswer answer = offerAnswerMap.get(offer.getId());
                if (answer != null && answer.getAnswer() != null) {
                    answer.getAnswer().put(StaticFieldPool.JOB_ID.getId().toString(), itemList);
                }
            }
            formAnswersToUpdate.addAll(offerFormAnswers);
        }

        formService.batchUpdateAnswer(formAnswersToUpdate);
    }

    @Override
    public List<JobMemberList> getJobMembers(Integer shId, Integer branchId, String keyword, Integer memberType, Long memberId) {
        branchId = chamberConfigService.getBranchIdNeed2Null(shId,branchId);
        PageHelper.startPage(1, 10);
        return jobMapper.selectJobList(shId, branchId, keyword, memberType, memberId);
    }

    @Override
    public void move(Integer id, Integer sortOrder) {
        TKJob job = jobMapper.selectByPrimaryKey(id);
        AssertUtils.error(job == null, "未找到职务信息！");
        List<TKJob> jobs = getByShId(job.getShId(), job.getBranchId(), job.getType(), null, job.getBranchType());
        arrangeSort(jobs, sortOrder, id);
        jobMapper.batchUpdateSelective(jobs);

        //职务排序变更影响官网导航目录与会员风采 tab 顺序，清理对外缓存
        clearJobExternalCache(job.getShId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void move(Integer id, Integer sortOrder, Integer shId) {
        // 排序前按 id + 登录租户确认职务归属
        TKJob job = jobMapper.selectByPrimaryKeyWithTenant(id, shId);
        if (job == null) {
            throw new ValidateException("职务不存在！");
        }
        move(id, sortOrder);
    }

    @Override
    public List<Integer> getJobIdsByRoleCode(Integer shId, Integer roleCode, Integer branchId) {
        ZPExample example = new ZPExample(TKJob.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId)
                .andEqualTo("deleted", 0).andEqualTo("forbidden", 0)
                .andEqualTo("roleCode", roleCode);

        if (branchId != null) {
            criteria.andEqualTo("branchId", branchId);
        }
        List<TKJob> jobList = jobMapper.selectByExample(example);
        return jobList.stream().map(TKJob::getId).collect(Collectors.toList());
    }

    @EventListener(BranchDeleteEvent.class)
    public void deleteByShIdAndBranchId(BranchDeleteEvent event) {
        ZPExample example = new ZPExample(TKJob.class);
        example.or().andEqualTo("shId", event.getShId())
                .andEqualTo("type", 1)
                .andEqualTo("branchId", event.getBranchId());
        TKJob record = new TKJob();
        record.setDeleted(1);
        jobMapper.updateByExampleSelective(record, example);
    }

    @Override
    public List<TKJob> getMemberGuideJobList(Integer shId, Integer branchId) {
        //会员风采职务目录对外展示：已设对外显示名称的职务用其对外名展示
        return fillExternalDisplayJobName(jobMapper.getMemberGuideJobList(shId, branchId));
    }

    @Override
    public void updateApplyJobs(List<Integer> jobIds, Integer showType) {
        Map<Integer, TKJob> jobMap = getByIds(jobIds);
        List<TKJob> jobs = new ArrayList<>(jobMap.values());
        for (TKJob job : jobs) {
            assertApplyTypeCompatible(job, showType);
            // 开放申请已收敛为 0/1：这里只置 1，不再按个人/单位位叠加
            job.setCanApply(1);
            job.setUpdateTime(new Date());
        }
        if (!jobs.isEmpty()) {
            jobMapper.batchUpdateSelective(jobs);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateApplyJobs(List<Integer> jobIds, Integer showType, Integer shId) {
        // 批量开放申请前一次性确认职务属于当前租户，避免逐条查库与跨租户改配置
        ZPExample example = new ZPExample(TKJob.class);
        example.or().andIn("id", jobIds).andEqualTo("shId", shId).andEqualTo("deleted", false);
        List<TKJob> jobs = jobMapper.selectByExample(example);
        if (jobs.size() != new HashSet<>(jobIds).size()) {
            throw new ValidateException("职务不存在！");
        }
        updateApplyJobs(jobIds, showType);
    }

    @Override
    public void deleteApplyJob(Integer jobId, Integer showType) {
        TKJob job = jobMapper.selectByPrimaryKey(jobId);
        AssertUtils.error(job == null, "会员等级不存在");
        assertApplyTypeCompatible(job, showType);
        job.setCanApply(0);
        job.setUpdateTime(new Date());
        jobMapper.updateByPrimaryKeySelective(job);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteApplyJob(Integer jobId, Integer showType, Integer shId) {
        // 关闭申请前按 id + 登录租户确认职务归属
        TKJob job = jobMapper.selectByPrimaryKeyWithTenant(jobId, shId);
        if (job == null) {
            throw new ValidateException("职务不存在！");
        }
        deleteApplyJob(jobId, showType);
    }

    /**
     * 校验等级是否适用于当前申请类型：1个人、2单位、3入驻（单位+共用）
     */
    private void assertApplyTypeCompatible(TKJob job, Integer showType) {
        if (showType == null || job.getMemberType() == null || job.getMemberType() == 3) {
            return;
        }
        boolean compatible;
        if (showType == 3) {
            compatible = Objects.equals(job.getMemberType(), MemberTypeEnum.COMPANY.getMemberType());
        } else {
            compatible = Objects.equals(job.getMemberType(), showType);
        }
        AssertUtils.error(!compatible, "该会员等级不适用于当前申请类型");
    }

    @Override
    public List<TKJob> getJobsWithUsed(Integer shId, Integer branchId, Boolean isOffer) {
        List<Integer> jobIds;
        if (isOffer) {
            jobIds = memberOfferQuerySupport.getJobsWithUsed(shId, branchId);
        } else {
           jobIds = memberQueryService.getJobIdsByShIdAndBranchId(shId, branchId);
        }
        return findByIds(jobIds);
    }

    @Override
    public List<TKJob> getAddressBookDisplayJobs(Integer shId, Integer branchId, Boolean isOffer) {
        List<TKJob> jobList = getJobsWithUsed(shId, branchId, isOffer);
        //仅保留通讯录允许对外展示的职务
        jobList = jobList.stream().filter(TKJob::getAddressBookDisplay).collect(Collectors.toList());
        //会员等级（非任职）场景：已设对外显示名称的职务，对外展示用其对外名替换
        if (!Boolean.TRUE.equals(isOffer)) {
            fillExternalDisplayJobName(jobList);
        }
        return jobList;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteJob(Integer shId, Integer id) {
        XhyMember member = memberQueryService.getExistByJobId(shId, id);
        if (member != null) {
            throw new ValidateException("当前职务有会员任职中，请先前往修改该会员的职务！");
        }
        TKJob job = jobMapper.selectByPrimaryKeyWithTenant(id, shId);
        if (job == null) {
            throw new ValidateException("职务不存在！");
        }

        jobMapper.logicDeleteById(id);
        //维护职务顺序
        jobMapper.updateSortByDelete(job.getShId(), job.getSortOrder(), job.getBranchId(), job.getType());

        //删除职务会影响官网导航目录与会员风采 tab，清理对外缓存
        clearJobExternalCache(job.getShId());
    }

    @Override
    public List<TKJob> getLevelUpJobs(Integer shId, Integer branchId, Long memberId) {
        //获取当前用户的职务id
        XhyMember xhyMember = memberQueryService.getMemberById(memberId);
        if (xhyMember != null) {
            TKJob job = jobMapper.selectByPrimaryKey(xhyMember.getJobId());
            //查询比当前职务排序小，且收费的职务列表
            ZPExample example = new ZPExample(TKJob.class);
            example.or().andEqualTo("shId", shId).andEqualTo("branchId", branchId)
                    .andEqualTo("deleted", 0).andEqualTo("forbidden", 0)
                    .andEqualTo("type", job.getType())
                    .andLessThanOrEqualTo("sortOrder", job.getSortOrder())
                    .andGreaterThan("membershipFees", 0);
            return jobMapper.selectByExample(example);
        }
        return getApplyJobs(shId, branchId, 1, 1);
    }

    @Override
    public List<TKJob> findNeedFee(Integer shId) {
        ZPExample example = new ZPExample(TKJob.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", 0)
                .andEqualTo("branchId", 0).andGreaterThan("membershipFees", 0);
        example.setOrderByClause("sort_order asc ");
        return jobMapper.selectByExample(example);
    }

    @Override
    public List<Integer> getJobIdsByLessOrEqSort(Integer shId, Integer branchId, Integer sortOrder, Integer type, Integer branchType) {
        ZPExample example = new ZPExample(TKJob.class);
        example.or().andEqualTo("shId", shId)
                .andEqualTo("branchId", branchId)
                .andEqualTo("branchType", branchType)
                .andEqualTo("deleted", 0).andEqualTo("forbidden", 0)
                .andEqualTo("type", type).andLessThanOrEqualTo("sortOrder", sortOrder);
        return jobMapper.selectByExample(example).stream().map(TKJob::getId).collect(Collectors.toList());
    }

    @Override
    public List<Integer> filterNotDisplayMember(Integer shId, Integer branchId) {
        List<TKJob> jobList = getJobsWithUsed(shId, branchId, false);
        List<Integer> notShownJobIds = jobList.stream().filter(e -> e.getJobName() != null)
                .filter(e -> !e.getAddressBookDisplay())
                .map(TKJob::getId).distinct().collect(Collectors.toList());
        return notShownJobIds.isEmpty() ? null : notShownJobIds;
    }

    @Override
    public Map<Integer, TKJob> getByIds(List<Integer> jobIds) {
        if (jobIds.isEmpty()) {
            return new HashMap<>(0);
        }

        ZPExample example = new ZPExample(TKJob.class);
        example.or().andIn("id", jobIds).andEqualTo("deleted", 0);
        return jobMapper.selectByExample(example).stream().collect(Collectors.toMap(TKJob::getId, e -> e));
    }

    @Override
    public void resetJobSort(Integer shId, Integer branchId) {
        ZPExample example = new ZPExample(TKJob.class);
        example.or().andEqualTo("shId", shId).andEqualTo("branchId", branchId).andEqualTo("deleted", 0);
        List<TKJob> jobs = jobMapper.selectByExample(example);
        AtomicInteger sort = new AtomicInteger(1);
        jobs.stream().sorted(Comparator.comparingInt(TKJob::getSortOrder))
                .forEach(e -> e.setSortOrder(sort.getAndIncrement()));
        if (!jobs.isEmpty()) {
            jobMapper.batchUpdateSelective(jobs);
        }
        //重置职务排序会影响官网导航目录与会员风采 tab 顺序，清理对外缓存
        clearJobExternalCache(shId);
    }

    @Override
    public List<TKJob> findByIds(List<Integer> jobIds) {
        if (jobIds.isEmpty()) {
            return new ArrayList<>(0);
        }
        ZPExample example = new ZPExample(TKJob.class);
        example.or().andIn("id", jobIds).andEqualTo("deleted", 0);
        example.setOrderByClause("sort_order");
        return jobMapper.selectByExample(example);
    }

    @Override
    public TKJob getIdByShIdAndJobName(Integer shId, String jobName, Integer branchId, Integer type, Integer branchType) {
        ZPExample example = new ZPExample(TKJob.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId)
                .andEqualTo("deleted", 0)
                .andEqualTo("type", type)
                .andEqualTo("jobName", jobName);
        if(branchType != null){
            criteria.andEqualTo("branchType", branchType);
        }
        if (branchId != null) {
            criteria.andEqualTo("branchId", branchId);
        }
        return jobMapper.selectByExampleLimitOne(example);
    }

    @Override
    public List<TKJob> getApplyJobs(Integer shId, Integer branchId, Integer showType, Integer type) {
        List<TKJob> jobList = findByShId(shId, branchId, type);
        // 任职职务（type=2）不参与会员等级“适用类型”口径，沿用旧的 can_apply 判断
        if (type != null && type != 1) {
            return jobList.stream()
                    .filter(e -> e.getCanApply() != null
                            && (e.getCanApply() == 3 || e.getCanApply().equals(showType)))
                    .collect(Collectors.toList());
        }
        int memberType = showType == null ? MemberTypeEnum.PERSONAL.getMemberType()
                : (showType == 3 ? MemberTypeEnum.COMPANY.getMemberType() : showType);
        return jobList.stream()
                // 兼容迁移前的旧位值（1/2/3 都视为已开放），迁移后均为 0/1
                .filter(e -> e.getCanApply() != null && e.getCanApply() > 0)
                .filter(e -> isLevelApplicableToMemberType(e.getMemberType(), memberType))
                .collect(Collectors.toList());
    }

    @Override
    public List<TKJob> getNeedPayJobs(Integer shId, Integer branchId) {
        return jobMapper.getNeedPayJobs(shId, branchId);
    }

    @Override
    public List<Integer> getJobIdsByLessRoleCode(Integer roleCode, Integer shId, Integer branchId) {
        ZPExample example = new ZPExample(TKJob.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId)
                .andEqualTo("type", 1)
                .andEqualTo("deleted", 0).andEqualTo("forbidden", 0)
                .andLessThanOrEqualTo("roleCode", roleCode);
        if (branchId != null) {
            criteria.andEqualTo("branchId", branchId);
        }
        List<TKJob> jobList = jobMapper.selectByExample(example);
        return jobList.stream().map(TKJob::getId).collect(Collectors.toList());
    }

    @EventListener(BranchAddEvent.class)
    public void initBranchJob(BranchAddEvent event) {
        List<XhyStaticJob> staticJobs = staticJobMapper.selectAll();
        ChamberBranchBo chamberBranchBo = event.getChamberBranchBo();
        Integer branchId = chamberBranchBo.getId();
        Integer chamberMemberType = getChamberMemberType(chamberBranchBo.getShId());
        Date now = new Date();
        List<TKJob> jobList = staticJobs.stream()
                //总会初始化所有职务
                .filter(e -> Objects.equals(e.getBranchType(), chamberBranchBo.getBranchType()))
                .map(e -> {
                    TKJob job = new TKJob();
                    BeanUtils.copyProperties(e, job);
                    job.setShId(chamberBranchBo.getShId());
                    job.setBranchId(branchId);
                    // 静态模板只有旧的 can_apply 位值：初始化时补适用类型并把开放申请归一为 0/1
                    if (Objects.equals(job.getType(), 1)) {
                        job.setMemberType(chamberMemberType == 1 || chamberMemberType == 2 ? chamberMemberType : 3);
                        job.setCanApply(job.getCanApply() != null && job.getCanApply() > 0 ? 1 : 0);
                    } else {
                        job.setMemberType(3);
                    }
                    job.setCreateTime(now);
                    job.setUpdateTime(now);
                    return job;
                }).collect(Collectors.toList());
        //分支机构不初始化任职，任职职务全局一套，仅在创建协会时初始化
        jobList.removeIf(e -> e.getType() == 2);
        if (!jobList.isEmpty()) {
            jobMapper.batchInsertSelective(jobList);
        }
    }

    @EventListener(ChamberInitEvent.class)
    public void initChamberJob(ChamberInitEvent event) {
        List<XhyStaticJob> staticJobs = staticJobMapper.selectAll();
        Date now = new Date();
        ChamberBo chamberBo = event.getChamberBo();
        Integer chamberMemberType = getChamberMemberType(chamberBo.getId());
        List<TKJob> jobList = staticJobs.stream()
                //总会初始化所有职务
                .map(e -> {
                    TKJob job = new TKJob();
                    BeanUtils.copyProperties(e, job);
                    job.setShId(chamberBo.getId());
                    job.setBranchId(0);
                    // 静态模板只有旧的 can_apply 位值：初始化时补适用类型并把开放申请归一为 0/1
                    if (Objects.equals(job.getType(), 1)) {
                        job.setMemberType(chamberMemberType == 1 || chamberMemberType == 2 ? chamberMemberType : 3);
                        job.setCanApply(job.getCanApply() != null && job.getCanApply() > 0 ? 1 : 0);
                    } else {
                        job.setMemberType(3);
                    }
                    job.setCreateTime(now);
                    job.setUpdateTime(now);
                    if (chamberBo.getChamberType() != ChamberTypeEnum.COMMERCE.getType()) {
                        job.setJobName(job.getJobName().replace(ChamberTypeEnum.COMMERCE.getName(), ChamberTypeEnum.getNameByType(chamberBo.getChamberType())));
                        job.setDesc(job.getDesc().replace(ChamberTypeEnum.COMMERCE.getName(), ChamberTypeEnum.getNameByType(chamberBo.getChamberType())));
                    }
                    return job;
                }).collect(Collectors.toList());
        if (!jobList.isEmpty()) {
            jobMapper.batchInsertSelective(jobList);
        }
    }

    @Override
    public Map<String, String> getTitleMapByIds(List<? extends Number> ids, Integer shId) {
        if (ids.isEmpty()) {
            return new HashMap<>();
        }
        ZPExample example = new ZPExample(TKJob.class);
        example.or().andIn("id", ids);
        return jobMapper.selectByExample(example).stream().collect(Collectors.toMap(e -> e.getId().toString(), TKJob::getJobName));
    }

    @Override
    public TKJob getMaxJob(List<Integer> jobIds){
        if(CommonUtil.collectionIsNull(jobIds)){
            return null;
        }

        // 获取这些职务id中职级最高的 jobLevelId
        List<TKJob> jobList = findByIds(jobIds);
        if(CommonUtil.collectionIsNull(jobList)){
            return null;
        }

        // 筛选出职级最高的（roleCode最小的）
        return jobList.stream()
                .filter(e -> e.getRoleCode() != null)
                .min(Comparator.comparingInt(TKJob::getRoleCode))
                .orElse(jobList.get(0));
    }

    @Override
    public List<TKJob> findJobWithDeleted(Integer shId, Integer branchId, Integer type) {
        ZPExample example = new ZPExample(TKJob.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId);
        if (branchId != null) {
            criteria.andEqualTo("branchId", branchId);
        }
        if (type != null) {
            criteria.andEqualTo("type", type);
        }
        example.setOrderByClause("sort_order");
        return jobMapper.selectByExample(example);
    }

    @Override
    public List<TKJob> branchAllJob(Integer shId, Integer branchId) {
        if (branchId == 0) {
            return getByShId(shId, branchId, 1, null, null);
        }
        Integer branchType = chamberBranchService.getBranchType(branchId);
        ZPExample example = new ZPExample(TKJob.class);
        example.or().andEqualTo("branchType", branchType)
                .andEqualTo("type", 2).andEqualTo("shId", shId)
                .andEqualTo("deleted", 0);
        example.setOrderByClause("sort_order");
        List<TKJob> jobs = jobMapper.selectByExample(example);
        List<TKJob> jobList = getByShId(shId, branchId, 1, null, null);
        jobList.addAll(jobs);
        return jobList;
    }

    @Override
    public List<TKJob> getOfferApplyJobs(Integer shId, Integer jobId, Integer branchId) {
        List<TKJob> jobList = getByShId(shId, branchId, 2, null, null);
        //移除不允许申请的职务
        jobList.removeIf(e -> e.getApplyLimitJobId() == 0);
        TKJob job = jobId == null ? null : jobMapper.selectByPrimaryKey(jobId);
        //当前没有会员等级，则设置了会员等级的职务都需要过滤
        if (job == null) {
            jobList.removeIf(e -> e.getApplyLimitJobId() > 0);
        } else {
            //过滤限制等级的排序小于当前会员等级的职务
            List<Integer> jobIds = jobList.stream().map(TKJob::getApplyLimitJobId).collect(Collectors.toList());
            Map<Integer, TKJob> jobMap = getByIds(jobIds);
            jobList.removeIf(e -> {
                TKJob limitJob = jobMap.get(e.getApplyLimitJobId());
                return e.getApplyLimitJobId() > 0 && limitJob != null && limitJob.getSortOrder() < job.getSortOrder();
            });
        }
        return jobList;
    }

    /**
     * 处理职务对外展示名称 需要实现JobNameExternalDisplay接口
     * @param list
     */
    @Override
    public void dealExternalJobName(List<? extends JobNameExternalDisplay> list){
        if(CollUtil.isEmpty(list)){
            return;
        }
        //获取会员信息
        List<Long> memberIds = list.stream().map(JobNameExternalDisplay::getMemberId)
                .filter(Objects::nonNull).collect(Collectors.toList());
        Map<Long, XhyMember> memberMap = memberQueryService.getByIds(memberIds).stream()
                .collect(Collectors.toMap(XhyMember::getId, e->e, (a,b)->a));
        //获取职务信息
        List<Integer> jobIds = memberMap.values().stream().map(XhyMember::getJobId).collect(Collectors.toList());
        Map<Integer, TKJob> jobMap = getByIds(jobIds);
        //遍历待处理对象
        for (JobNameExternalDisplay dto : list) {
            Long memberId = dto.getMemberId();
            if(memberId == null){
                continue;
            }
            XhyMember member = memberMap.get(memberId);
            if(member == null){
                continue;
            }
            TKJob job = jobMap.get(member.getJobId());
            if(job == null){
                continue;
            }
            dto.setJobName(StrUtil.isNotBlank(job.getExternalDisplayName()) ? job.getExternalDisplayName() : job.getJobName());
        }
    }

    @Override
    public List<TKJob> fillExternalDisplayJobName(List<TKJob> jobs) {
        if (CollUtil.isEmpty(jobs)) {
            return jobs;
        }
        //已设置对外显示名称的职务，对外展示用对外显示名称替换 jobName
        for (TKJob job : jobs) {
            if (job != null && StrUtil.isNotBlank(job.getExternalDisplayName())) {
                job.setJobName(job.getExternalDisplayName());
            }
        }
        return jobs;
    }

    /**
     * 处理职务对外展示名称 直接返回职务名称
     * @param memberId
     */
    @Override
    public String dealExternalJobName(Long memberId){
        if(memberId == null){
            return null;
        }
        XhyMember member = memberQueryService.getMemberById(memberId);
        if(member == null){
            return null;
        }
        TKJob job = findById(member.getJobId());
        if(job == null){
            return null;
        }
        return StrUtil.isNotBlank(job.getExternalDisplayName()) ? job.getExternalDisplayName() : job.getJobName();
    }

    /**
     * 处理动态表单里会员职务字段（{@link StaticFieldPool#JOB_ID}），答案改写为对外展示职务名称。
     */
    @Override
    public void dealExternalJobNameForm(List<? extends JobNameExternalDisplay> list) {
        //获取会员信息
        List<Long> memberIds = list.stream().map(JobNameExternalDisplay::getMemberId)
                .filter(Objects::nonNull).collect(Collectors.toList());
        Map<Long, XhyMember> memberMap = memberQueryService.getByIds(memberIds).stream()
                .collect(Collectors.toMap(XhyMember::getId, e->e, (a,b)->a));
        //获取职务信息
        List<Integer> jobIds = memberMap.values().stream().map(XhyMember::getJobId).collect(Collectors.toList());
        Map<Integer, TKJob> jobMap = getByIds(jobIds);
        //遍历待处理对象
        for (JobNameExternalDisplay dto : list) {
            Long memberId = dto.getMemberId();
            if(memberId == null){
                continue;
            }
            XhyMember member = memberMap.get(memberId);
            if(member == null){
                continue;
            }
            TKJob job = jobMap.get(member.getJobId());
            if(job == null){
                continue;
            }
            //获取对外展示职务名称 存在则需要设置表单答案
            if(StrUtil.isBlank(job.getExternalDisplayName())){
                continue;
            }
            //设置会员等级字段答案
            String jobProp = StaticFieldPool.JOB_ID.getFieldProperty();
            String jobAnswerKey = StaticFieldPool.JOB_ID.getId().toString();
            for (FormFieldBo field : dto.getFormAnswers()) {
                boolean isJobField = jobProp.equals(field.getFieldProperty()) || jobAnswerKey.equals(field.getAnswerMapKey());
                if (!isJobField) {
                    continue;
                }
                if (CollUtil.isEmpty(field.getAnswerItems())) {
                    continue;
                }
                field.getAnswerItems().get(0).setAnswer(job.getExternalDisplayName());
            }
        }
    }


    @Override
    public List<Integer> getSupportedOrderTypes() {
        return Arrays.asList(OrderTypeEnum.MEMBER_FEE.getOrderType(), OrderTypeEnum.MEMBER_APPLY.getOrderType());
    }
}
