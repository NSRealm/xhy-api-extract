package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.util.StrUtil;
import com.shy.common.enums.SystemMessageTypeEnum;
import com.shy.common.mybatis.annotation.DataSource;
import com.shy.common.mybatis.enums.DataSourceType;
import com.shy.common.util.SequenceUtils;
import com.shy.db.bo.UserSignStateBo;
import com.shy.db.dao.XhySignUpRequestPreMapper;
import com.shy.db.dao.XhySignUpUserMapper;
import com.shy.db.dto.CompanyPreUpdateDto;
import com.shy.db.dto.CompanyPreBatchSubmitDto;
import com.shy.db.dto.CompanyPreRejectDto;
import com.shy.db.dto.CompanyPreSubmitDto;
import com.shy.db.dto.MultiFeeDto;
import com.shy.db.dto.SignUserFeeDto;
import com.shy.db.entity.XhyCompany;
import com.shy.db.entity.XhyFormAnswer;
import com.shy.db.entity.XhySignUpInfo;
import com.shy.db.entity.XhySignUpRequest;
import com.shy.db.entity.XhySignUpRequestPre;
import com.shy.db.entity.XhySignUpUser;
import com.shy.db.entity.XhyUser;
import com.shy.db.enums.RegistrationStatusEnum;
import com.shy.db.enums.RequestPreStatusEnum;
import com.shy.db.notice.VarReplaceBo;
import com.shy.db.service.*;
import com.shy.db.service.support.SignUpPreRegistrationSupport;
import com.shy.db.spi.activity.ActivitySignUpBo;
import com.shy.db.spi.activity.ActivitySignUpReadSpi;
import com.shy.db.spi.member.MemberUserSpi;
import com.shy.db.spi.order.VoucherRecordInfo;
import com.shy.db.spi.order.VoucherSpi;
import com.shy.db.util.RegPayTimeUtils;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.CompanyPrePendingItemVo;
import com.shy.db.vo.CompanyPrePendingPoolVo;
import com.shy.db.vo.RegistrationItem;
import com.shy.db.vo.SignUpRequestInfoVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class SignUpRequestPreServiceImpl implements SignUpRequestPreService {

    /**
     * 直接单位报名（关闭单位审核）从该版本开始上线；更早版本仍按旧预报名逻辑处理。
     */
    private static final String DIRECT_COMPANY_MINA_VERSION = "5.9.0";

    private static final List<Integer> VISIBLE_PRE_STATUSES = Arrays.asList(
            RequestPreStatusEnum.PENDING.getStatus(),
            RequestPreStatusEnum.REJECTED.getStatus()
    );
    /** 我的报名列表：含已纳入正式批次的预报名 */
    private static final List<Integer> MY_REGISTRATION_PRE_STATUSES = Arrays.asList(
            RequestPreStatusEnum.PENDING.getStatus(),
            RequestPreStatusEnum.REJECTED.getStatus(),
            RequestPreStatusEnum.BATCHED.getStatus()
    );
    private static final List<Integer> PENDING_PRE_STATUSES = Collections.singletonList(
            RequestPreStatusEnum.PENDING.getStatus()
    );

    @Autowired
    private XhySignUpRequestPreMapper requestPreMapper;
    // 公司代报名列表项装配下沉后的支撑类（本类转发调用；SignUpRegistrationServiceImpl 直接依赖它，#4049 环2）
    @Autowired
    private SignUpPreRegistrationSupport signUpPreRegistrationSupport;
    @Autowired
    private XhySignUpUserMapper signUpUserMapper;
    @Autowired
    private SignUpUserService signUpUserService;
    @Autowired
    private CompanyService companyService;
    @Autowired
    private MemberCompanyQueryService memberCompanyQueryService;
    @Autowired
    private MemberUserSpi memberUserSpi;
    @Autowired
    private SignUpInfoService signUpInfoService;
    @Autowired
    private SignUpRequestService signUpRequestService;
    @Autowired
    private SignUpFeeService signUpFeeService;
    @Autowired
    private UserService userService;
    @Autowired
    private FormService formService;
    @Autowired
    private SubscribeTemplateService subscribeTemplateService;
    @Autowired
    private ActivitySignUpReadSpi activitySignUpReadSpi;
    @Autowired
    private VoucherSpi voucherSpi;

    @Override
    public UserSignStateBo resolveUserSignState(Integer shId, Long suId, Long userId, Boolean canCompanyRegister) {
        XhySignUpUser formalUser = signUpUserService.getEffectiveUser(shId, suId, userId);
        if (formalUser != null) {
            return UserSignStateBo.formal(formalUser);
        }
        if (!Boolean.TRUE.equals(canCompanyRegister)) {
            return UserSignStateBo.none();
        }
        return resolveCompanyPreState(shId, suId, userId);
    }

    @Override
    public UserSignStateBo resolveUserSignState(XhySignUpInfo signUpInfo, Long userId, String minaVersion) {
        if (signUpInfo == null || userId == null || userId <= 0) {
            return UserSignStateBo.none();
        }
        boolean companyAuditRequired = isCompanyAuditRequired(signUpInfo, minaVersion, false);
        return resolveUserSignState(signUpInfo.getShId(), signUpInfo.getId(), userId, companyAuditRequired);
    }

    /**
     * 计算当前客户端版本下是否应按“单位预报名”处理。
     * 老版本小程序不认识“直接单位报名”，关闭审核时仍走预报名。MMS 已支持单位直报，空版本也按实际审核开关处理。
     */
    private boolean isCompanyAuditRequired(XhySignUpInfo signUpInfo, String minaVersion, boolean mmsSelfService) {
        if (!Boolean.TRUE.equals(signUpInfo.getCanCompanyRegister())) {
            return false;
        }
        return Boolean.TRUE.equals(signUpInfo.getCompanyAuditRequired()) || (!mmsSelfService && isLegacyMina(minaVersion));
    }

    /**
     * 是否老版本小程序（低于 5.9.0 或未传版本）。
     */
    private boolean isLegacyMina(String minaVersion) {
        return StrUtil.isBlank(minaVersion) || StrUtil.compareVersion(minaVersion, DIRECT_COMPANY_MINA_VERSION) < 0;
    }

    private UserSignStateBo resolveCompanyPreState(Integer shId, Long suId, Long userId) {
        XhySignUpRequestPre pre = requestPreMapper.getLatestPre(shId, suId, userId, VISIBLE_PRE_STATUSES);
        if (pre == null) {
            return UserSignStateBo.none();
        }
        XhySignUpUser preUser = signUpUserMapper.selectByPrimaryKey(pre.getSignUserId());
        if (RequestPreStatusEnum.PENDING.getStatus() == pre.getStatus()) {
            return UserSignStateBo.companyPrePending(pre, preUser);
        }
        return UserSignStateBo.companyPreRejected(pre, preUser);
    }

    @Override
    public List<XhySignUpRequestPre> listActivePreByUser(Integer shId, Long suId, Long userId) {
        return requestPreMapper.listActivePreByUser(shId, suId, userId, VISIBLE_PRE_STATUSES);
    }

    @Override
    public List<XhySignUpRequestPre> listPreForMyRegistration(Integer shId, Long suId, Long userId) {
        return requestPreMapper.listPreForMyRegistration(shId, suId, userId, MY_REGISTRATION_PRE_STATUSES);
    }

    @Override
    public int countVisibleCompanyPreByUser(XhySignUpInfo signUpInfo, Long userId, String minaVersion) {
        if (signUpInfo == null || userId == null || userId <= 0
                || !isCompanyAuditRequired(signUpInfo, minaVersion, false)) {
            return 0;
        }
        return listPreForMyRegistration(signUpInfo.getShId(), signUpInfo.getId(), userId).size();
    }

    @Override
    public List<RegistrationItem> buildCompanyPreRegistrationItems(XhySignUpInfo signUpInfo, Long userId, boolean signWithCode) {
        // 实现已下沉到 SignUpPreRegistrationSupport（刻意避开会绕回 SignUpRegistrationServiceImpl 的依赖，
        // 且已用可达性工具核查），此处保留对外方法做转发（#4049 环2）
        return signUpPreRegistrationSupport.buildCompanyPreRegistrationItems(signUpInfo, userId, signWithCode);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelCompanyPre(Long preId, Long userId) {
        XhySignUpRequestPre pre = requestPreMapper.selectByIdForUpdate(preId);
        if (pre == null || Boolean.TRUE.equals(pre.getDeleted())) {
            throw new ValidateException("预报名记录不存在！");
        }
        if (!Objects.equals(pre.getUserId(), userId)) {
            throw new ValidateException("无操作权限！");
        }
        if (!Objects.equals(pre.getStatus(), RequestPreStatusEnum.PENDING.getStatus())) {
            throw new ValidateException("当前状态不可取消！");
        }
        Date now = new Date();
        int updated = requestPreMapper.updateStatusByIdAndStatus(preId,
                RequestPreStatusEnum.PENDING.getStatus(), RequestPreStatusEnum.CANCELLED.getStatus(),
                null, null, null, null, now);
        if (updated != 1) {
            throw new ValidateException("预报名状态已变化，请刷新后重试！");
        }

        XhySignUpUser updateUser = new XhySignUpUser();
        updateUser.setId(pre.getSignUserId());
        updateUser.setRegistrationStatus(RegistrationStatusEnum.CANCEL.getStatus());
        updateUser.setUpdateTime(now);
        signUpUserMapper.updateByPrimaryKeySelective(updateUser);
        voucherSpi.releaseVoucherBySignUsers(Collections.singletonList(pre.getSignUserId()), userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long submitCompanyPre(CompanyPreSubmitDto dto, Long userId, Long memberId, String minaVersion,
                                 boolean mmsSelfService) {
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(dto.getSuId());
        if (signUpInfo == null || !isCompanyAuditRequired(signUpInfo, minaVersion, mmsSelfService)) {
            throw new ValidateException("未开启单位预报名！");
        }
        boolean asAdmin = Boolean.TRUE.equals(dto.getAsAdmin());
        if (asAdmin) {
            assertCompanyAdmin(dto.getShId(), dto.getCompanyId(), userId);
        } else {
            assertUserBelongsToCompany(dto.getShId(), dto.getCompanyId(), userId);
            XhySignUpRequestPre pendingPre = requestPreMapper.getLatestPre(dto.getShId(), dto.getSuId(), userId,
                    PENDING_PRE_STATUSES);
            if (pendingPre != null) {
                throw new ValidateException("您已有预报名待单位审核，请勿重复提交！");
            }
        }
        int source = asAdmin ? 1 : 0;
        XhySignUpUser signUpUser = dto.getSignUpUser();
        signUpUser.setShId(dto.getShId());
        signUpUser.setSuId(dto.getSuId());
        signUpUser.setMultiFees(dto.getMultiFees());
        Long signUserId = signUpUserService.createCompanyPreUser(signUpUser, dto.getMultiFees(), dto.getCompanyId(),
                userId, memberId, source, mmsSelfService);

        Date now = new Date();
        XhySignUpRequestPre pre = new XhySignUpRequestPre();
        pre.setId(SequenceUtils.getLongSequence());
        pre.setShId(dto.getShId());
        pre.setSuId(dto.getSuId());
        pre.setUserId(asAdmin ? signUpUser.getUserId() : userId);
        pre.setCompanyId(dto.getCompanyId());
        pre.setMemberId(asAdmin ? signUpUser.getMemberId() : memberId);
        pre.setSignUserId(signUserId);
        pre.setStatus(RequestPreStatusEnum.PENDING.getStatus());
        pre.setSource(source);
        pre.setCreateTime(now);
        pre.setUpdateTime(now);
        pre.setDeleted(false);
        requestPreMapper.insertSelective(pre);
        return pre.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCompanyPre(CompanyPreUpdateDto dto, Long adminUserId, Long adminMemberId, String minaVersion,
                                 boolean mmsSelfService) {
        XhySignUpRequestPre pre = requestPreMapper.selectByIdForUpdate(dto.getPreId());
        if (pre == null || Boolean.TRUE.equals(pre.getDeleted())) {
            throw new ValidateException("预报名记录不存在！");
        }
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(pre.getSuId());
        if (signUpInfo == null || !isCompanyAuditRequired(signUpInfo, minaVersion, mmsSelfService)) {
            throw new ValidateException("未开启单位预报名！");
        }
        assertCompanyAdmin(pre.getShId(), pre.getCompanyId(), adminUserId);
        if (!Objects.equals(pre.getStatus(), RequestPreStatusEnum.PENDING.getStatus())) {
            throw new ValidateException("当前状态不可修改！");
        }
        XhySignUpUser signUpUser = dto.getSignUpUser();
        if (signUpUser == null || signUpUser.getId() == null) {
            throw new ValidateException("报名人员信息不完整！");
        }
        if (!Objects.equals(pre.getSignUserId(), signUpUser.getId())) {
            throw new ValidateException("预报名人员不匹配！");
        }
        signUpUserService.updateCompanyPreUser(pre.getSignUserId(), signUpUser, dto.getMultiFees(),
                adminUserId, adminMemberId, mmsSelfService);

        Long newUserId = signUpUser.getUserId();
        if (newUserId != null && !Objects.equals(pre.getUserId(), newUserId)) {
            XhySignUpRequestPre otherPre = requestPreMapper.getLatestPre(pre.getShId(), pre.getSuId(), newUserId,
                    PENDING_PRE_STATUSES);
            if (otherPre != null && !Objects.equals(otherPre.getId(), pre.getId())) {
                throw new ValidateException("该人员已有预报名待单位审核！");
            }
            XhySignUpRequestPre updatePre = new XhySignUpRequestPre();
            updatePre.setId(pre.getId());
            updatePre.setUserId(newUserId);
            XhyUser newUser = userService.getById(newUserId);
            if (newUser != null && newUser.getMemberId() != null && newUser.getMemberId() > 0) {
                updatePre.setMemberId(newUser.getMemberId());
            }
            updatePre.setUpdateTime(new Date());
            requestPreMapper.updateByPrimaryKeySelective(updatePre);
        }
    }

    @Override
    public CompanyPrePendingPoolVo listPendingPool(Integer shId, Long suId, Long companyId, Long adminUserId) {
        XhyCompany adminCompany = assertCompanyAdmin(shId, companyId, adminUserId);
        List<XhySignUpRequestPre> preList = requestPreMapper.listPendingPool(shId, suId, adminCompany.getId());
        CompanyPrePendingPoolVo poolVo = new CompanyPrePendingPoolVo();
        poolVo.setCompanyId(adminCompany.getId());
        poolVo.setCompanyName(adminCompany.getCompanyName());
        poolVo.setCount(preList.size());
        if (CollUtil.isEmpty(preList)) {
            poolVo.setTotalFee(BigDecimal.ZERO);
            return poolVo;
        }
        List<Long> signUserIds = preList.stream().map(XhySignUpRequestPre::getSignUserId).filter(Objects::nonNull).collect(Collectors.toList());
        List<XhySignUpUser> signUpUsers = signUpUserService.getByIds(signUserIds);
        signUpUserService.setMemberInfo(signUpUsers);
        // 补回预报名已占用的券，修改页才能带出原来选的券
        fillHeldVouchers(signUpUsers);
        Map<Long, XhySignUpUser> userMap = signUpUsers.stream()
                .collect(Collectors.toMap(XhySignUpUser::getId, e -> e, (a, b) -> a));
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(suId);
        if (signUpInfo != null && signUpInfo.getFormId() != null) {
            for (XhySignUpUser signUpUser : signUpUsers) {
                signUpUser.setFormAnswers(formService.getAnsByRecordIdLimitOne(shId, signUpInfo.getFormId(), signUpUser.getId()));
            }
        }
        if (signUpInfo != null && signUpInfo.getSubjectId() != null && Objects.equals(signUpInfo.getType(), 1)) {
            signUpUserService.fillAgendaIdsForActivitySignUp(shId, signUpInfo.getSubjectId(), signUpUsers);
        }
        List<SignUserFeeDto> feeRows = signUpUserService.getFeeListBySignUserIds(shId, signUserIds);
        Map<Long, List<SignUserFeeDto>> feeGroup = feeRows.stream().collect(Collectors.groupingBy(SignUserFeeDto::getSignUserId));

        List<CompanyPrePendingItemVo> items = new ArrayList<>();
        BigDecimal totalFee = BigDecimal.ZERO;
        for (XhySignUpRequestPre pre : preList) {
            XhySignUpUser signUser = userMap.get(pre.getSignUserId());
            if (signUser == null) {
                continue;
            }
            List<MultiFeeDto> feeDtoList = toMultiFeeDtoList(feeGroup.getOrDefault(pre.getSignUserId(), Collections.emptyList()));
            BigDecimal feeSum = feeDtoList.stream().map(MultiFeeDto::getTotalFee).filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            // cost 在保存预报名时已扣过代金券；费用行只存折后单价，不能再按单价汇总。
            BigDecimal itemTotal = signUser.getCost() != null ? signUser.getCost() : feeSum;
            totalFee = totalFee.add(itemTotal);

            CompanyPrePendingItemVo item = new CompanyPrePendingItemVo();
            item.setPreId(pre.getId());
            item.setSignUserId(pre.getSignUserId());
            item.setUserId(pre.getUserId());
            item.setUsername(signUser.getUsername());
            item.setMobile(signUser.getMobile());
            item.setSource(pre.getSource());
            item.setMultiFees(feeDtoList);
            item.setTotalFee(itemTotal);
            item.setCreateTime(pre.getCreateTime());
            item.setSignUpUser(signUser);
            items.add(item);
        }
        poolVo.setList(items);
        poolVo.setTotalFee(totalFee);
        poolVo.setCount(items.size());
        return poolVo;
    }

    @DataSource(DataSourceType.WRITE)
    @Override
    public SignUpRequestInfoVo getCompanyPreDetail(Integer shId, Long preId, Long userId) {
        XhySignUpRequestPre pre = preId == null ? null : requestPreMapper.selectByPrimaryKey(preId);
        if (pre == null || Boolean.TRUE.equals(pre.getDeleted())
                || !Objects.equals(pre.getShId(), shId)
                || !Objects.equals(pre.getUserId(), userId)) {
            throw new ValidateException("未找到当前用户的预报名记录！");
        }
        // 仅允许尚未转正式的待审核(0)/已拒绝(1)预报名通过本接口查看；已转正式记录应走 requestId 详情接口，已取消不开放。
        if (!VISIBLE_PRE_STATUSES.contains(pre.getStatus())) {
            throw new ValidateException("当前预报名状态不支持查看详情，请刷新后重试！");
        }
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(pre.getSuId());
        if (signUpInfo == null || Boolean.TRUE.equals(signUpInfo.getDeleted())
                || !Objects.equals(signUpInfo.getShId(), shId)) {
            throw new ValidateException("未找到当前协会的报名配置！");
        }
        XhySignUpUser signUser = pre.getSignUserId() == null ? null : signUpUserMapper.selectByPrimaryKey(pre.getSignUserId());
        if (signUser == null || Objects.equals(signUser.getDeleted(), 1)
                || !Objects.equals(signUser.getShId(), shId)
                || !Objects.equals(signUser.getSuId(), pre.getSuId())) {
            throw new ValidateException("未找到预报名人员信息！");
        }
        List<XhySignUpUser> userList = Collections.singletonList(signUser);
        signUpUserService.setMemberInfo(userList);
        fillHeldVouchers(userList);
        attachMultiFees(shId, userList);
        if (signUpInfo.getSubjectId() != null && Objects.equals(signUpInfo.getType(), 1)) {
            signUpUserService.fillAgendaIdsForActivitySignUp(shId, signUpInfo.getSubjectId(), userList);
        }
        if (signUpInfo.getFormId() != null) {
            XhyFormAnswer formAnswer = formService.getAnsByRecordIdLimitOne(shId, signUpInfo.getFormId(), signUser.getId());
            if (formAnswer != null) {
                formAnswer.setAnswer(null);
                formAnswer.setId(null);
                signUser.setFormAnswers(formAnswer);
            }
        }
        signUser.setIsCompanyPre(true);
        signUser.setCompanyPreId(pre.getId());
        signUser.setCompanyPreStatus(pre.getStatus());
        signUser.setCompanyPreRejectReason(pre.getRejectReason());
        SignUpRequestInfoVo requestInfoVo = new SignUpRequestInfoVo();
        requestInfoVo.setSignUpUserList(userList);
        return requestInfoVo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rejectCompanyPre(CompanyPreRejectDto dto, Long adminUserId) {
        XhySignUpRequestPre pre = requestPreMapper.selectByIdForUpdate(dto.getPreId());
        if (pre == null || Boolean.TRUE.equals(pre.getDeleted())) {
            throw new ValidateException("预报名记录不存在！");
        }
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(pre.getSuId());
        if(signUpInfo == null){
            throw new ValidateException("报名信息不存在！");
        }
        assertCompanyAdmin(pre.getShId(), pre.getCompanyId(), adminUserId);
        if (!Objects.equals(pre.getStatus(), RequestPreStatusEnum.PENDING.getStatus())) {
            throw new ValidateException("当前状态不可拒绝！");
        }
        Date now = new Date();
        int updated = requestPreMapper.updateStatusByIdAndStatus(pre.getId(),
                RequestPreStatusEnum.PENDING.getStatus(), RequestPreStatusEnum.REJECTED.getStatus(),
                null, dto.getRejectReason(), adminUserId, now, now);
        if (updated != 1) {
            throw new ValidateException("预报名状态已变化，请刷新后重试！");
        }

        XhySignUpUser updateUser = new XhySignUpUser();
        updateUser.setId(pre.getSignUserId());
        updateUser.setRegistrationStatus(RegistrationStatusEnum.CANCEL.getStatus());
        updateUser.setUpdateTime(now);
        signUpUserMapper.updateByPrimaryKeySelective(updateUser);
        voucherSpi.releaseVoucherBySignUsers(Collections.singletonList(pre.getSignUserId()), adminUserId);

        //如果是用户自己提交的预报名则发送通知
        if(pre.getSource() != null && pre.getSource() == 0){
            VarReplaceBo replaceBo = VarReplaceBo.builder()
                    .activityName(signUpInfo.getTitle())
                    .auditResult("未通过")
                    .build();
            //通知报名人员查看审核结果
            subscribeTemplateService.push(pre.getShId(), pre.getUserId(), signUpInfo.getSubjectId(), SystemMessageTypeEnum.ACTIVITY_AUDIT_FAIL, replaceBo, null);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public XhySignUpRequest batchSubmitCompanyPre(CompanyPreBatchSubmitDto dto, Long adminUserId, Long adminMemberId,
                                                  String minaVersion, boolean mmsSelfService) {
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(dto.getSuId());
        if (signUpInfo == null || !isCompanyAuditRequired(signUpInfo, minaVersion, mmsSelfService)) {
            throw new ValidateException("未开启单位预报名！");
        }
        XhyCompany adminCompany = assertCompanyAdmin(dto.getShId(), dto.getCompanyId(), adminUserId);
        // 单位管理员批量提交也属于用户端报名：该入口不经过 validRegistration，时段外必须在这里拦，
        // 否则会生成占用报名名额的待支付正式报名单。放在权限校验之后，先拦越权再拦时段。
        RegPayTimeUtils.assertCanRegister(signUpInfo);
        List<XhySignUpRequestPre> preList = loadPendingPreForBatch(dto, adminCompany.getId());
        if (CollUtil.isEmpty(preList)) {
            throw new ValidateException("暂无待提交的预报名！");
        }
        List<Long> signUserIds = preList.stream().map(XhySignUpRequestPre::getSignUserId).collect(Collectors.toList());
        List<XhySignUpUser> signUpUsers = signUpUserService.getByIds(signUserIds);
        if (signUpUsers.size() != preList.size()) {
            throw new ValidateException("预报名数据异常，请刷新后重试！");
        }
        boolean isLive = dto.getIsLive() == 1;
        attachMultiFees(dto.getShId(), signUpUsers);
        // 订单金额按报名人员上带的券扣减；券 id 不落 xhy_sign_up_user，必须先按核销记录补回
        fillHeldVouchers(signUpUsers);
        signUpUserService.validCompanyPreFinalize(signUpInfo, signUpUsers, isLive, mmsSelfService);
        // 只对预报名保存的未折价费用行应用一次券；applyVoucherDiscount 会识别已是净额的历史快照并跳过。
        signUpFeeService.applyVoucherDiscount(signUpUsers);

        // v4：单位管理员在待报名池指定唯一投票人；员工预报名阶段不自行勾选。
        signUpUsers.forEach(user -> user.setCompanyDelegateSignUp(false));
        if (dto.getDelegateSignUpPreId() != null) {
            XhySignUpRequestPre delegatePre = preList.stream()
                    .filter(pre -> Objects.equals(pre.getId(), dto.getDelegateSignUpPreId()))
                    .findFirst().orElseThrow(() -> new ValidateException("指定的投票人不在本次预报名范围内！"));
            ActivitySignUpBo activity = activitySignUpReadSpi.getSignUpInfo(signUpInfo.getShId(), signUpInfo.getSubjectId());
            if (activity == null || activity.getOrgId() == 0) {
                throw new ValidateException("当前活动未开启会员大会，不能指定投票人！");
            }
            signUpUsers.stream()
                    .filter(user -> Objects.equals(user.getId(), delegatePre.getSignUserId()))
                    .forEach(user -> user.setCompanyDelegateSignUp(true));
            ZPExample example = new ZPExample(XhySignUpUser.class);
            example.or().andEqualTo("suId", signUpInfo.getId())
                    .andEqualTo("companyId", dto.getCompanyId())
                    .andEqualTo("companyDelegateSignUp", true)
                    .andEqualTo("deleted", 0)
                    .andNotIn("registrationStatus", Arrays.asList(-2, 0));
            XhySignUpUser exist = signUpUserMapper.selectByExampleLimitOne(example);
            if (exist != null) {
                throw new ValidateException("该单位已有代表报名");
            }
        }

        Boolean needAudit = signUpInfoService.getNeedAudit(signUpInfo.getId(), adminUserId, isLive);
        // 单位预报名单的来源固定按线上（is_live=false）：它不是「扫现场签到码本人报名」，
        // 且整单位名单走对公到账，若标记现场会被财务一键签到，风险更大
        XhySignUpRequest request = signUpRequestService.signUp(signUpUsers.size(), adminUserId, adminMemberId,
                signUpInfo, needAudit, null, false, null, false);
        signUpUserService.finalizeCompanyPreUsers(signUpInfo, signUpUsers, request, adminUserId, isLive,
                mmsSelfService);
        voucherSpi.attachVoucherRecordRequest(signUserIds, request.getId());
        boolean hasFee = signUpRequestService.saveRequestFee(request, signUpUsers);
        request.setNextToPay(hasFee && (!signUpInfo.getPayAfterAudit() || !needAudit));

        Date now = new Date();
        for (XhySignUpRequestPre pre : preList) {
            int updated = requestPreMapper.updateStatusByIdAndStatus(pre.getId(),
                    RequestPreStatusEnum.PENDING.getStatus(), RequestPreStatusEnum.BATCHED.getStatus(),
                    request.getId(), null, null, null, now);
            if (updated != 1) {
                throw new ValidateException("预报名状态已变化，请刷新后重试！");
            }
        }
        return request;
    }

    private List<XhySignUpRequestPre> loadPendingPreForBatch(CompanyPreBatchSubmitDto dto, Long companyId) {
        if (CollUtil.isEmpty(dto.getPreIds())) {
            return requestPreMapper.listPendingPoolForUpdate(dto.getShId(), dto.getSuId(), companyId);
        }
        List<XhySignUpRequestPre> result = new ArrayList<>();
        List<Long> preIds = dto.getPreIds().stream().filter(Objects::nonNull).distinct().sorted()
                .collect(Collectors.toList());
        for (Long preId : preIds) {
            XhySignUpRequestPre pre = requestPreMapper.selectByIdForUpdate(preId);
            if (pre == null || Boolean.TRUE.equals(pre.getDeleted())) {
                throw new ValidateException("预报名记录不存在！");
            }
            if (!Objects.equals(pre.getShId(), dto.getShId()) || !Objects.equals(pre.getSuId(), dto.getSuId())
                    || !Objects.equals(pre.getCompanyId(), companyId)) {
                throw new ValidateException("预报名记录不属于当前单位！");
            }
            if (!Objects.equals(pre.getStatus(), RequestPreStatusEnum.PENDING.getStatus())) {
                throw new ValidateException("存在不可提交的预报名记录！");
            }
            result.add(pre);
        }
        return result;
    }

    private void attachMultiFees(Integer shId, List<XhySignUpUser> signUpUsers) {
        List<Long> signUserIds = signUpUsers.stream().map(XhySignUpUser::getId).collect(Collectors.toList());
        List<SignUserFeeDto> feeRows = signUpUserService.getFeeListBySignUserIds(shId, signUserIds);
        Map<Long, List<SignUserFeeDto>> feeGroup = feeRows.stream().collect(Collectors.groupingBy(SignUserFeeDto::getSignUserId));
        for (XhySignUpUser signUpUser : signUpUsers) {
            signUpUser.setMultiFees(toMultiFeeDtoList(feeGroup.getOrDefault(signUpUser.getId(), Collections.emptyList())));
        }
    }

    /**
     * 按已占用的核销记录把券补到报名人员上。
     * xhy_sign_up_user 不存券 id，待报名池回显、改价和提交订单的金额扣减都靠这份还原。
     */
    private void fillHeldVouchers(List<XhySignUpUser> signUpUsers) {
        if (CollUtil.isEmpty(signUpUsers)) {
            return;
        }
        List<Long> signUserIds = signUpUsers.stream().map(XhySignUpUser::getId)
                .filter(Objects::nonNull).collect(Collectors.toList());
        // 同一人员可能留下多条历史占用，按核销时间倒序取首条作为当前占用的券
        Map<Long, VoucherRecordInfo> heldMap = voucherSpi.queryHeldRecords(signUserIds).stream()
                .collect(Collectors.toMap(VoucherRecordInfo::getSignUpUserId, e -> e, (o1, o2) -> o1));
        for (XhySignUpUser signUpUser : signUpUsers) {
            VoucherRecordInfo heldVoucher = heldMap.get(signUpUser.getId());
            if (heldVoucher != null) {
                signUpUser.setVoucherId(heldVoucher.getVoucherId());
                signUpUser.setVoucherRecordInfo(heldVoucher);
            }
        }
    }

    private XhyCompany assertCompanyAdmin(Integer shId, Long companyId, Long adminUserId) {
        List<Long> adminIds = memberCompanyQueryService.getAdminIds(shId, companyId);
        if(!adminIds.contains(adminUserId)){
            throw new ValidateException("无操作权限！");
        }
        XhyCompany adminCompany = companyService.findById(companyId, false);
        if (adminCompany == null || !Objects.equals(adminCompany.getShId(), shId)) {
            throw new ValidateException("单位不存在！");
        }
        return adminCompany;
    }

    private void assertUserBelongsToCompany(Integer shId, Long companyId, Long userId) {
        XhyCompany company = companyService.findById(companyId, false);
        if (company == null || !Objects.equals(company.getShId(), shId)) {
            throw new ValidateException("单位不存在！");
        }
        XhyUser user = userService.getById(userId);
        if (user == null) {
            throw new ValidateException("用户不存在！");
        }
        // 小程序与 MMS 均允许未预先绑定单位档案的用户从协会单位列表中选择预报名单位，单位管理员再在待报名池审核准入。
    }

    /**
     * 预报名费用行保存的是券前单价，券后净额在 signUpUser.cost；批量提交只能对这里汇总的总额抵扣一次。
     */
    private List<MultiFeeDto> toMultiFeeDtoList(List<SignUserFeeDto> feeRows) {
        if (CollUtil.isEmpty(feeRows)) {
            return Collections.emptyList();
        }
        return feeRows.stream().map(f -> {
            MultiFeeDto dto = new MultiFeeDto();
            dto.setFeeId(f.getFeeId());
            dto.setFeeName(f.getFeeName());
            dto.setFeeDesc(f.getFeeDesc());
            dto.setBuyNum(f.getBuyNum());
            dto.setChangeFee(f.getChangeFee());
            dto.setProofUrl(f.getProofUrl());
            dto.setOriginalFee(f.getOriginalFee() == null ? f.getChangeFee() : f.getOriginalFee());
            dto.setSignUserId(f.getSignUserId());
            BigDecimal buyNum = f.getBuyNum() == null ? BigDecimal.ONE : BigDecimal.valueOf(f.getBuyNum());
            dto.setTotalFee(f.getChangeFee() == null ? BigDecimal.ZERO : f.getChangeFee().multiply(buyNum));
            return dto;
        }).collect(Collectors.toList());
    }
}
