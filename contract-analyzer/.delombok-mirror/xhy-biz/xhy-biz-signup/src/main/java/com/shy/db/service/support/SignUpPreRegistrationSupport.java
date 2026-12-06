package com.shy.db.service.support;

import cn.hutool.core.collection.CollUtil;
import com.shy.db.dao.XhySignUpRequestMapper;
import com.shy.db.dao.XhySignUpRequestPreMapper;
import com.shy.db.dto.MultiFeeDto;
import com.shy.db.dto.SignUserFeeDto;
import com.shy.db.entity.*;
import com.shy.db.enums.PayTypeEnum;
import com.shy.db.enums.RegistrationStatusEnum;
import com.shy.db.enums.RequestPreStatusEnum;
import com.shy.db.service.*;
import com.shy.db.spi.activity.ActivityTagReadSpi;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.RegistrationItem;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 「公司代报名预报名」列表项装配支撑（signup 域）。
 * <p>
 * 由 {@code SignUpRequestPreServiceImpl#buildCompanyPreRegistrationItems}（含其私有方法
 * {@code loadBatchNotifyMap / toMultiFeeDtoList / resolveSignUserStatusShow / resolveCompanyPrePayType}，
 * 以及 {@code SignUpRegistrationServiceImpl#setMemberInfo}）原样下沉而来，**逻辑逐行一致**。
 * <p>
 * 目的：{@code SignUpRegistrationServiceImpl} 原先直接注入 {@code SignUpRequestPreService} 调这一个方法，
 * 二者互注成环；本类**刻意避开一切能绕回 SignUpRegistrationServiceImpl 的依赖**（已用可达性工具核查）：
 * <ul>
 *   <li>✅ 可注入（不可达 Registration）：各 Mapper、{@code SignUpUserBasicService}、{@code SignUpFeeService}、
 *       {@code SignUpFormService}、{@code MemberUserService}、{@code ActivityTagReadSpi}、
 *       {@code CompanyService}、{@code PayNotifyService}；</li>
 *   <li>❌ 禁止注入：{@code SignUpUserService} / {@code SignUpRequestService} / {@code SignUpRequestPreService}
 *       （都会经转发绕回 Registration，环会重生）。批量取报名申请因此改为直查 {@link XhySignUpRequestMapper}。</li>
 * </ul>
 * （xhy Bean 循环依赖治理 #4049 环2）
 */
@Component
public class SignUpPreRegistrationSupport {

    /** 我的报名列表：含已纳入正式批次的预报名（与 SignUpRequestPreServiceImpl 的常量保持一致） */
    private static final List<Integer> MY_REGISTRATION_PRE_STATUSES = Arrays.asList(
            RequestPreStatusEnum.PENDING.getStatus(),
            RequestPreStatusEnum.REJECTED.getStatus(),
            RequestPreStatusEnum.BATCHED.getStatus()
    );

    @Autowired
    private XhySignUpRequestPreMapper requestPreMapper;
    @Autowired
    private XhySignUpRequestMapper requestMapper;
    @Autowired
    private SignUpUserBasicService signUpUserBasicService;
    @Autowired
    private SignUpFeeService signUpFeeService;
    @Autowired
    private SignUpFormService signUpFormService;
    @Autowired
    private MemberUserService memberUserService;
    @Autowired
    private ActivityTagReadSpi activityTagReadSpi;
    @Autowired
    private CompanyService companyService;
    @Autowired
    private PayNotifyService payNotifyService;

    /**
     * 装配「公司代报名预报名」列表项（与原 SignUpRequestPreServiceImpl#buildCompanyPreRegistrationItems 等价）
     */
    public List<RegistrationItem> buildCompanyPreRegistrationItems(XhySignUpInfo signUpInfo, Long userId, boolean signWithCode) {
        if (signUpInfo == null || !Boolean.TRUE.equals(signUpInfo.getCanCompanyRegister())) {
            return Collections.emptyList();
        }
        List<XhySignUpRequestPre> preList = requestPreMapper.listPreForMyRegistration(
                signUpInfo.getShId(), signUpInfo.getId(), userId, MY_REGISTRATION_PRE_STATUSES);
        if (CollUtil.isEmpty(preList)) {
            return Collections.emptyList();
        }
        List<Long> signUserIds = preList.stream().map(XhySignUpRequestPre::getSignUserId).filter(Objects::nonNull).collect(Collectors.toList());
        // 原实现走 SignUpUserService.getByIds（该门面会转发，存在绕回 Registration 的路径），改为直接走 basic 服务
        Map<Long, XhySignUpUser> userMap = signUpUserBasicService.getByIds(signUserIds).stream()
                .collect(Collectors.toMap(XhySignUpUser::getId, e -> e, (a, b) -> a));
        // 原实现走 SignUpUserService.getFeeListBySignUserIds（同为转发），改为直接走 fee 服务
        List<SignUserFeeDto> feeRows = signUpFeeService.getFeeListBySignUserIds(signUpInfo.getShId(), signUserIds);
        Map<Long, List<SignUserFeeDto>> feeGroup = feeRows.stream().collect(Collectors.groupingBy(SignUserFeeDto::getSignUserId));
        List<Long> companyIds = preList.stream().map(XhySignUpRequestPre::getCompanyId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, XhyCompany> companyMap = companyService.findByIds(companyIds).stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(XhyCompany::getId, e -> e, (a, b) -> a));
        Map<Long, TkPayNotify> batchNotifyMap = loadBatchNotifyMap(preList);

        List<RegistrationItem> items = new ArrayList<>();
        for (XhySignUpRequestPre pre : preList) {
            XhySignUpUser signUser = userMap.get(pre.getSignUserId());
            if (signUser == null) {
                continue;
            }
            List<XhySignUpUser> userList = Collections.singletonList(signUser);
            setMemberInfo(userList);
            if (!signWithCode) {
                userList.forEach(user -> {
                    user.setScanCode(null);
                    user.setScanCodeUrl(null);
                });
            }
            List<MultiFeeDto> feeDtoList = toMultiFeeDtoList(feeGroup.getOrDefault(pre.getSignUserId(), Collections.emptyList()));
            BigDecimal feeSum = feeDtoList.stream().map(MultiFeeDto::getTotalFee).filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal totalFee = signUser.getCost() != null ? signUser.getCost() : feeSum;

            RegistrationItem item = new RegistrationItem();
            item.setRecordType(RegistrationItem.RECORD_TYPE_COMPANY_PRE);
            item.setPreId(pre.getId());
            item.setCompanyPreStatus(pre.getStatus());
            item.setRejectReason(pre.getRejectReason());
            item.setActivityUsers(userList);
            item.setCreateTime(pre.getCreateTime());
            item.setRegistrationBeginsTime(signUpInfo.getStartTime());
            item.setRegistrationEndTime(signUpInfo.getEndTime());
            item.setCanCancel(signUpInfo.getCanCancel());
            item.setCanMultiRegister(signUpInfo.getCanMultiRegister());
            item.setCanSelfRegister(signUpInfo.getCanSelfRegister());
            item.setSignWithCode(signWithCode);
            item.setSuId(signUpInfo.getId());
            item.setRegisterCount(1);
            item.setBuyNum(1);
            item.setFeeDtoList(feeDtoList);
            item.setTotalFee(totalFee);
            item.setRefundStatus(0);
            item.setCanPay(false);
            item.setCompanyName(companyMap.getOrDefault(pre.getCompanyId(), new XhyCompany()).getCompanyName());
            if (!feeDtoList.isEmpty()) {
                item.setFeeName(feeDtoList.get(0).getFeeName());
                item.setFeeDesc(feeDtoList.get(0).getFeeDesc());
            }
            if (Objects.equals(pre.getStatus(), RequestPreStatusEnum.BATCHED.getStatus())) {
                item.setRequestId(pre.getBatchRequestId());
                item.setCompanyPreStatusShow(resolveSignUserStatusShow(signUser));
            } else {
                item.setCompanyPreStatusShow(RequestPreStatusEnum.getDescByStatus(pre.getStatus()));
            }
            item.setPayType(resolveCompanyPrePayType(signUser, totalFee, pre, batchNotifyMap));
            items.add(item);
        }
        List<XhySignUpUser> users = items.stream()
                .map(RegistrationItem::getActivityUsers)
                .filter(CollUtil::isNotEmpty)
                .flatMap(List::stream)
                .collect(Collectors.toList());
        // 原实现走 SignUpUserService.fillPersonalInfoFromSignFormForList（转发），改为直接走 form 服务
        signUpFormService.fillPersonalInfoFromSignFormForList(signUpInfo.getShId(), signUpInfo.getFormId(), users);
        return items;
    }

    /**
     * 批量加载已纳入批次对应 request 的支付信息（仅用于支付方式展示）
     * <p>
     * 与原实现唯一差异：批量取报名申请由 {@code SignUpRequestService.getRequestByIds} 改为直查 mapper，
     * 查询条件逐字照搬（id IN (...) AND deleted = false）。
     */
    private Map<Long, TkPayNotify> loadBatchNotifyMap(List<XhySignUpRequestPre> preList) {
        List<Long> requestIds = preList.stream()
                .filter(pre -> Objects.equals(pre.getStatus(), RequestPreStatusEnum.BATCHED.getStatus()))
                .map(XhySignUpRequestPre::getBatchRequestId)
                .filter(id -> id != null && id > 0)
                .distinct()
                .collect(Collectors.toList());
        if (CollUtil.isEmpty(requestIds)) {
            return Collections.emptyMap();
        }
        ZPExample example = new ZPExample(XhySignUpRequest.class);
        example.and().andIn("id", requestIds).andEqualTo("deleted", false);
        List<XhySignUpRequest> requests = requestMapper.selectByExample(example);
        List<Integer> payIds = requests.stream()
                .map(XhySignUpRequest::getPyId)
                .filter(pyId -> pyId != null && pyId > 0)
                .distinct()
                .collect(Collectors.toList());
        if (CollUtil.isEmpty(payIds)) {
            return Collections.emptyMap();
        }
        Map<Integer, TkPayNotify> notifyByPayId = payNotifyService.getByIds(payIds);
        Map<Long, TkPayNotify> result = new HashMap<>();
        for (XhySignUpRequest request : requests) {
            if (request.getPyId() != null && request.getPyId() > 0) {
                TkPayNotify notify = notifyByPayId.get(request.getPyId());
                if (notify != null) {
                    result.put(request.getId(), notify);
                }
            }
        }
        return result;
    }

    /**
     * 回填会员信息（复刻 SignUpRegistrationServiceImpl#setMemberInfo 的实现，逐行一致）
     */
    private void setMemberInfo(List<XhySignUpUser> list) {
        if (list.isEmpty()) {
            return;
        }
        List<Long> userIds = list.stream().map(XhySignUpUser::getUserId).filter(e -> e != null && e > 0)
                .collect(Collectors.toList());
        Map<Long, XhyUser> userMap = memberUserService.getByIdsWithMemberInfo(userIds);
        list.forEach(e -> {
            XhyUser user = userMap.getOrDefault(e.getUserId(), new XhyUser());
            e.setMemberType(user.getMemberType());
            e.setUserType(user.getUserType());
            e.setMobile(user.getMobile());
            e.setUsername(user.getUsername());
            e.setCompanyName(user.getCompanyName());
            e.setCompanyJob(user.getCompanyJob());
            e.setIsMember(user.getMemberId() != null && user.getMemberId() > 0 ? 1 : 0);
        });
        activityTagReadSpi.setTagInfo(list);
    }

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
            dto.setOriginalFee(f.getChangeFee());
            dto.setSignUserId(f.getSignUserId());
            BigDecimal buyNum = f.getBuyNum() == null ? BigDecimal.ONE : BigDecimal.valueOf(f.getBuyNum());
            dto.setTotalFee(f.getChangeFee() == null ? BigDecimal.ZERO : f.getChangeFee().multiply(buyNum));
            return dto;
        }).collect(Collectors.toList());
    }

    private String resolveSignUserStatusShow(XhySignUpUser signUser) {
        Integer registrationStatus = signUser.getRegistrationStatus();
        if (registrationStatus == null) {
            return RegistrationStatusEnum.WAIT_AUDIT.getDesc();
        }
        String desc = RegistrationStatusEnum.getDescByStatus(registrationStatus);
        return desc.isEmpty() ? RegistrationStatusEnum.WAIT_AUDIT.getDesc() : desc;
    }

    private String resolveCompanyPrePayType(XhySignUpUser signUser, BigDecimal totalFee, XhySignUpRequestPre pre,
                                            Map<Long, TkPayNotify> batchNotifyMap) {
        if (totalFee == null || totalFee.compareTo(BigDecimal.ZERO) == 0) {
            return PayTypeEnum.FREE.getDesc();
        }
        if (!Objects.equals(pre.getStatus(), RequestPreStatusEnum.BATCHED.getStatus())) {
            return "未支付";
        }
        Integer registrationStatus = signUser.getRegistrationStatus();
        if (registrationStatus != null
                && registrationStatus == RegistrationStatusEnum.SUCCESS_LIVE_PAY.getStatus()) {
            return PayTypeEnum.LIVE_PAY.getDesc();
        }
        TkPayNotify notify = pre.getBatchRequestId() == null ? null : batchNotifyMap.get(pre.getBatchRequestId());
        if (notify != null && notify.getPayStatus() != null && notify.getPayStatus() > 0) {
            return PayTypeEnum.getInstance(notify.getPayType()).getDesc();
        }
        return "未支付";
    }
}
