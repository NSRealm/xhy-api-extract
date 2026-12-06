package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.bo.TkPayNotifyBo;
import com.shy.common.enums.Constants;
import com.shy.common.enums.CosFilePathEnum;
import com.shy.common.enums.FileSuffixEnum;
import com.shy.common.enums.SignUpAuditStatusEnum;
import com.shy.common.event.ActivityUserScanCodeEvent;
import com.shy.common.event.SignUpCompanyCodeEvent;
import com.shy.common.event.TrainingStudentChangedEvent;
import com.shy.common.export.excel.ExcelUtils;
import com.shy.common.util.*;
import com.shy.db.bo.ActivityFeeAuditingExportBo;
import com.shy.db.bo.SignUpOrderExportInfoBo;
import com.shy.db.bo.SignUpRequestInfoBo;
import com.shy.db.bo.SignUpUserInfoBo;
import com.shy.db.dao.XhySignRequestFeeMapper;
import com.shy.db.dao.XhySignUpCodeMapper;
import com.shy.db.dao.XhySignUpRequestMapper;
import com.shy.db.dto.MultiFeeDto;
import com.shy.db.dto.SignUserFeeDto;
import com.shy.db.entity.*;
import com.shy.db.enums.*;
import com.shy.db.service.*;
import com.shy.db.service.support.SignUpActOrderSupport;
import com.shy.db.service.support.SignUpPayQuerySupport;
import com.shy.db.service.support.SignUpRequestQuerySupport;
import com.shy.db.service.support.SignUpUserQuerySupport;
import com.shy.db.spi.activity.ActivitySignUpBo;
import com.shy.db.spi.activity.ActivitySignUpReadSpi;
import com.shy.db.spi.order.SignUpPaySpi;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.SignUpByAdminVo;
import com.shy.db.vo.SignUpRequestOrderVo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author lxl
 * @Description 报名请求api
 * @createTime 2023年02月09日 10:42:00
 */
@Service
public class SignUpRequestServiceImpl implements SignUpRequestService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(SignUpRequestServiceImpl.class);
    private static final String DISCOUNT_SOURCE_GROUP = "group";
    private static final String DISCOUNT_SOURCE_COMPANY = "company";
    private static final String DISCOUNT_SOURCE_MEMBER = "member";
    private static final String DISCOUNT_SOURCE_OFFER = "offer";
    private static final String DISCOUNT_SOURCE_NONE = "none";
    @Autowired
    private XhySignUpRequestMapper requestMapper;
    // 报名申请/企业码只读查询支撑：本类三个方法转发给它，SignUpCertServiceImpl 直接依赖它（#4049 环2）
    @Autowired
    private SignUpRequestQuerySupport signUpRequestQuerySupport;
    // 支付主体 SPI 所需只读查询支撑（只依赖 mapper）：本类相关方法转发给它，SignUpPaySubjectResolverImpl 直接依赖它（#4049 环1）
    @Autowired
    private SignUpPayQuerySupport signUpPayQuerySupport;
    @Autowired
    private MemberUserService MemberUserService;
    @Autowired
    private XhySignUpCodeMapper codeMapper;
    @Autowired
    private SignUpInfoService signUpInfoService;
    @Autowired
    private SignUpPaySpi signUpPaySpi;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private COSClientUtils cosClientUtils;
    @Autowired
    private XhySignRequestFeeMapper requestFeeMapper;
    // 报名人按报名申请维度的只读/行级写、支付单构造一律走 mapper-only 支撑：
    // 本服务不再依赖 SignUpRegistrationService（#4049 最后一环：断掉"报名申请单 → 报名主流程"的反向依赖）
    @Autowired
    private SignUpUserQuerySupport signUpUserQuerySupport;
    @Autowired
    private SignUpUserWriteSupport signUpUserWriteSupport;
    @Autowired
    private SignUpActOrderSupport signUpActOrderSupport;
    @Autowired
    private SignUpUserBasicService signUpUserBasicService;
    @Autowired
    private SignUpCheckService signUpCheckService;
    // 证书发放只做 Redis 集合入队（幂等），证书服务不反向依赖报名主流程，此处注入不会形成循环依赖
    @Autowired
    private SignUpCertService signUpCertService;
    @Autowired
    private UserService userService;
    @Autowired
    private ActivitySignUpReadSpi activitySignUpReadSpi;
    @Resource
    private SignUpFeeService signUpFeeService;
    @Resource
    private UserAttendWriteService userAttendWriteService;
    @Autowired
    private ApplicationContext applicationContext;
    // 上提方法所需 order 域服务：signup→order 方向合法，@Lazy 规避装配期循环
    @Autowired
    private PayNotifyService payNotifyService;
    @Autowired
    private ShipAddressService shipAddressService;
    @Autowired
    private InvoiceService invoiceService;
    // 确认支付是否必须上传支付凭证读的是协会级配置；chamber 域不反向依赖报名服务，直接注入不会成环
    @Autowired
    private ChamberConfigService chamberConfigService;

    @Override
    public XhySignUpRequest signUp(int signUpNum, Long userId, Long memberId, XhySignUpInfo signUpInfo, Boolean needAudit, Long shareUser, Boolean buyCode, Long codeId, Boolean isLive) {
        XhySignUpRequest request = new XhySignUpRequest();
        request.setSuId(signUpInfo.getId());
        request.setMemberId(memberId);
        request.setShareUser(shareUser);
        request.setId(SequenceUtils.getLongSequence());
        request.setAuditStatus(needAudit ? SignUpAuditStatusEnum.AUDITING.getType() : SignUpAuditStatusEnum.APPROVE.getType());
        request.setBuyNum(signUpNum);
        request.setUserId(userId);
        //渠道码id
        request.setCodeId(codeId);
        // 现场扫码来源：只有扫现场签到码提交的单才落 1，财务确认对公到账时据此自动签到
        request.setIsLive(Boolean.TRUE.equals(isLive));
        request.setShId(signUpInfo.getShId());
        request.setCreateTime(new Date());
        request.setUpdateTime(new Date());
        if (buyCode) {
            XhySignUpCode code = genCodeByRequest(request);
            codeMapper.insertSelective(code);
        }
        requestMapper.insertSelective(request);
        return request;
    }

    @Override
    public int getRequestAuditCountByShId(Integer shId) {
        return requestMapper.getRequestAuditCountByShId(shId);
    }

    @Override
    public void batchUpdateRequest(List<XhySignUpRequest> requestList) {
        if (!requestList.isEmpty()) {
            requestMapper.batchUpdateSelective(requestList);
        }
    }

    @Override
    public Map<String, Object> requestList(Long suId, String keyword, Integer shId, Integer page, Integer size, Integer auditStatus, Integer type, Integer keyType, Long feeId) {
        List<Long> userIds = null;
        List<Long> requestIds = null;
        if (CommonUtil.isNotBlank(keyword)) {
            if (keyType == 2) {
                userIds = payNotifyService.getUserIdsByCondition(keyword, shId, null);
                if (CollUtil.isEmpty(userIds)) {
                    return new HashMap<>(0);
                }
            } else if (keyType == 1) {
                requestIds = signUpUserQuerySupport.getRequestIdByCondition(keyword, shId, suId);
                if (CollUtil.isEmpty(requestIds)) {
                    return new HashMap<>(0);
                }
            }
        }
        PageHelper.startPage(page, size);
        List<ActivityFeeAuditingExportBo> list = requestMapper.getActivityAuditing(shId, suId, userIds, auditStatus, type, requestIds, feeId);
        setSignUpUsername(list);
        fillAuditUserNames(list);
        MemberUserService.disposeJobName(shId, list);
        // 给列表的码 增加分销码标识
        setSignUpCodePro(list);
        setFeeName(list);
        HashMap<String, Object> map = new HashMap<>(2);
        map.put("list", list);
        map.put("total", ((int) PageInfo.of(list).getTotal()));
        return map;
    }

    private void setSignUpUsername(List<ActivityFeeAuditingExportBo> list) {
        if (CollUtil.isNotEmpty(list)) {
            List<Long> requestIds = list.stream().map(ActivityFeeAuditingExportBo::getRequestId).collect(Collectors.toList());
            Map<Long, List<XhySignUpUser>> map = signUpUserQuerySupport.getByRequestIds(requestIds);
            list.forEach(e -> {
                if (map.containsKey(e.getRequestId())) {
                    e.setSignUpUsername(map.get(e.getRequestId()).stream().map(XhySignUpUser::getUsername).collect(Collectors.joining(",")));
                }
            });
        }
    }

    /**
     * 根据 audit_user_id 批量解析审核人展示名（协会后台管理员对应 xhy_user）
     */
    private void fillAuditUserNames(List<ActivityFeeAuditingExportBo> list) {
        if (CollUtil.isEmpty(list)) {
            return;
        }
        List<Long> auditIds = list.stream().map(ActivityFeeAuditingExportBo::getAuditUserId).filter(id -> id != null && id > 0).distinct().collect(Collectors.toList());
        if (auditIds.isEmpty()) {
            return;
        }
        Map<Long, XhyUser> userMap = MemberUserService.getByIds(auditIds);
        list.forEach(item -> {
            Long aid = item.getAuditUserId();
            if (aid == null || aid <= 0) {
                return;
            }
            XhyUser u = userMap.get(aid);
            if (u == null) {
                item.setAuditUserName("-");
                return;
            }
            String name = StringUtils.defaultString(u.getUsername());
            if (StringUtils.isNotBlank(u.getMobile())) {
                item.setAuditUserName(name + "(" + u.getMobile() + ")");
            } else {
                item.setAuditUserName(StringUtils.isNotBlank(name) ? name : "-");
            }
        });
    }

    /**
     * 给列表的码 增加分销码标识
     */
    private void setSignUpCodePro(List<ActivityFeeAuditingExportBo> activityAuditing) {
        // 过滤出用码报名的codeId
        List<Long> codeIds = activityAuditing.stream().map(ActivityFeeAuditingExportBo::getCodeId).filter(e -> e != null && e != 0L).collect(Collectors.toList());
        List<Long> shareUserIds = activityAuditing.stream().map(ActivityFeeAuditingExportBo::getShareUser).filter(e -> e != null && e != 0L).collect(Collectors.toList());
        // 查询这些码
        List<XhySignUpCode> signUpCodes = getCodeByIds(codeIds);
        Map<Long, XhyUser> userMap = MemberUserService.getByIds(shareUserIds);
        // 构建码Id 映射 是否是分销码的映射
        Map<Long, XhySignUpCode> codeMap = signUpCodes.stream().collect(Collectors.toMap(XhySignUpCode::getId, e -> e));
        // 设置报名属性 是否是分销码
        for (ActivityFeeAuditingExportBo item : activityAuditing) {
            XhySignUpCode code = codeMap.get(item.getCodeId());
            Optional.ofNullable(code).ifPresent(e -> {
                item.setSignByDisCode(StringUtils.isNotBlank(e.getDisCompanyName()));
                item.setChannelSource(e.getDisCompanyName());
            });
            if (StringUtils.isNotBlank(item.getChannelSource())) {
                continue;
            }
            XhyUser user = userMap.get(item.getShareUser());
            Optional.ofNullable(user).ifPresent(e -> {
                if (StringUtils.isNotBlank(e.getUsername())) {
                    item.setChannelSource(e.getUsername() + "(" + e.getMobile() + ")");
                }
            });
        }
    }

    @Override
    public String exportActivityFeeAuditing(Long suId, String keyword, Integer shId, Integer auditStatus, Integer type, Integer keyType, Long feeId) {
        List<Long> userIds = null;
        List<Long> requestIds = null;
        if (CommonUtil.isNotBlank(keyword)) {
            if (keyType == 2) {
                userIds = payNotifyService.getUserIdsByCondition(keyword, shId, null);
                if (CollUtil.isEmpty(userIds)) {
                    throw new ValidateException("暂无数据！");
                }
            } else if (keyType == 1) {
                requestIds = signUpUserQuerySupport.getRequestIdByCondition(keyword, shId, suId);
                if (CollUtil.isEmpty(requestIds)) {
                    throw new ValidateException("暂无数据！");
                }
            }
        }
        List<ActivityFeeAuditingExportBo> activityAuditing = requestMapper.getActivityAuditing(shId, suId, userIds, auditStatus, type, requestIds, feeId);
        setFeeName(activityAuditing);
        setSignUpUsername(activityAuditing);
        fillAuditUserNames(activityAuditing);
        byte[] bytes = ExcelUtils.writeExcel(activityAuditing, "活动审核列表", null, ActivityFeeAuditingExportBo.class);
        return cosClientUtils.uploadFile(bytes, shId, CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }

    private void setFeeName(List<ActivityFeeAuditingExportBo> activityAuditing) {
        List<Long> requestIds = activityAuditing.stream().map(ActivityFeeAuditingExportBo::getRequestId).filter(e -> e > 0).distinct().collect(Collectors.toList());
        if (!requestIds.isEmpty()) {
            Map<Long, List<MultiFeeDto>> map = getRequestFeeByRequestIds(requestIds);
            activityAuditing.forEach(e -> {
                List<MultiFeeDto> dtoList = map.getOrDefault(e.getRequestId(), new ArrayList<>(0));
                String feeName = dtoList.stream().map(MultiFeeDto::feeNameWithNum).collect(Collectors.joining(","));
                e.setFeeName(feeName);
                if (e.getTotalFee() == null) {
                    BigDecimal fee = dtoList.stream().map(MultiFeeDto::getTotalFee).reduce(BigDecimal::add).orElse(BigDecimal.ZERO);
                    e.setTotalFee(fee);
                }
            });
        }
    }

    private Map<Long, List<MultiFeeDto>> getRequestFeeByRequestIds(List<Long> requestIds) {
        List<MultiFeeDto> feeDtoList = requestFeeMapper.getFeeListByRequestIds(requestIds);
        return feeDtoList.stream().collect(Collectors.groupingBy(MultiFeeDto::getRequestId));
    }

    /**
     * 根据分销码获取 request
     *
     * @param shId       商会id
     * @param disCodeIds 分销码id
     */
    @Override
    public List<XhySignUpRequest> getRequestByCodeIds(Integer shId, List<Long> disCodeIds) {
        return requestMapper.getRequestByCodeIds(shId, disCodeIds);
    }

    /**
     * 检测二维码是否是企业码
     *
     * @param codeId sign_up_code的id
     * @return 是否是企业码
     */
    @Override
    public boolean checkIsCompanyCode(Long codeId) {
        // 实现已下沉到 SignUpRequestQuerySupport，此处转发（对外签名不变）
        return signUpRequestQuerySupport.checkIsCompanyCode(codeId);
    }

    @Override
    public Map<Long, String> getFeeNamesByRequestIds(List<Long> requestIds) {
        // 查询实现下沉到 SignUpPayQuerySupport（对外签名不变）
        return signUpPayQuerySupport.getFeeNamesByRequestIds(requestIds);
    }

    @Override
    public SignUpRequestInfoBo getRequestInfo(Integer shId, Long requestId) {
        SignUpRequestInfoBo requestInfoBo = new SignUpRequestInfoBo();
        XhySignUpRequest request = getByIdAndShId(requestId, shId);
        if (request == null) {
            throw new ValidateException("报名请求不存在！");
        }
        requestInfoBo.setShId(shId);
        requestInfoBo.setRequestId(requestId);
        if (request.getPyId() > 0) {
            TkPayNotify payNotify = payNotifyService.getById(request.getPyId());
            requestInfoBo.setTotalFee(payNotify.getActualFee());
        }
        //获取报名人员信息
        List<SignUpUserInfoBo> userList = new ArrayList<>();
        List<XhySignUpUser> list = signUpUserQuerySupport.getListByRequestId(requestId);
        if (list != null && !list.isEmpty()) {
            //获取票种信息
            List<Long> suIds = list.stream().map(XhySignUpUser::getId).collect(Collectors.toList());
            List<SignUserFeeDto> userFees = signUpFeeService.getFeeListBySignUserIds(shId, suIds);
            Map<Long, List<SignUserFeeDto>> userFeeGroup = new HashMap<>();
            if (!userFees.isEmpty()) {
                userFeeGroup = userFees.stream().collect(Collectors.groupingBy(SignUserFeeDto::getSignUserId));
            }
            Map<Long, XhySignUpUser> signUpUserMap = list.stream().collect(Collectors.toMap(XhySignUpUser::getUserId, e -> e));
            List<Long> userIds = list.stream().map(XhySignUpUser::getUserId).collect(Collectors.toList());
            Map<Long, XhyUser> userMap = MemberUserService.getByIds(userIds);
            for (Long userId : userMap.keySet()) {
                SignUpUserInfoBo userInfoBo = new SignUpUserInfoBo();
                Long signUserId = signUpUserMap.get(userId).getId();
                userInfoBo.setSignUserId(signUserId);
                userInfoBo.setUserId(userId);
                userInfoBo.setUserName(userMap.get(userId).getUsername());
                userInfoBo.setMobile(userMap.get(userId).getMobile());
                userInfoBo.setUserFeeDtos(userFeeGroup.get(signUserId));
                userList.add(userInfoBo);
            }
        }
        requestInfoBo.setUserList(userList);
        return requestInfoBo;
    }

    @Override
    public XhySignUpRequest getByIdAndShId(Long requestId, Integer shId) {
        if (requestId == null || shId == null) {
            return null;
        }
        // 按 id + sh_id 查询，避免只凭 requestId 读到其他协会报名
        return requestMapper.selectByPrimaryKeyWithTenant(requestId, shId);
    }

    @Override
    public void cancelRefuse(Long requestId, String note, Integer shId) {
        AssertUtils.error(getByIdAndShId(requestId, shId) == null, "报名请求不存在！");
        cancelRefuse(requestId, note);
    }

    @Override
    public void updateNote(Long requestId, String note, Integer shId) {
        AssertUtils.error(getByIdAndShId(requestId, shId) == null, "报名请求不存在！");
        updateNote(requestId, note);
    }

    @Override
    public void updateShareUser(Long requestId, Long shareUser, Integer shId) {
        AssertUtils.error(getByIdAndShId(requestId, shId) == null, "报名请求不存在！");
        updateShareUser(requestId, shareUser);
    }

    @Override
    public void payByAdmin(Long requestId, String payTicket, Long userId, boolean needCheck, Integer shId) {
        AssertUtils.error(getByIdAndShId(requestId, shId) == null, "报名请求不存在！");
        payByAdmin(requestId, payTicket, userId, needCheck);
    }

    @Override
    public void modifyTotalFee(Long requestId, BigDecimal totalFee, Long userId, Integer shId) {
        AssertUtils.error(getByIdAndShId(requestId, shId) == null, "报名请求不存在！");
        modifyTotalFee(requestId, totalFee, userId);
    }

    @Override
    public void cancelRefuse(Long requestId, String note) {
        XhySignUpRequest request = requestMapper.selectByPrimaryKey(requestId);
        if (request == null) {
            throw new ValidateException("未找到报名记录！");
        }
        TkPayNotify notify = payNotifyService.getById(request.getPyId());
        if (notify == null) {
            throw new ValidateException("未找到支付记录！");
        }
        request.setNote(note);
        request.setCancelStatus(-1);
        request.setAuditTime(new Date());
        updateRequest(request);
        notify.setRefundStatus(RefundStatusEnum.REFUND_REJECT.getStatus());
        payNotifyService.updateById(notify);
    }

    @Override
    public Map<Long, XhySignUpRequest> getRequestMapByIds(List<Long> requestIds) {
        // 查询实现下沉到 SignUpPayQuerySupport（对外签名不变）
        return signUpPayQuerySupport.getRequestMapByIds(requestIds);
    }

    @Override
    public List<XhySignUpRequest> getRequestByIds(List<Long> requestIds) {
        // 查询实现下沉到 SignUpPayQuerySupport（对外签名不变）
        return signUpPayQuerySupport.getRequestByIds(requestIds);
    }

    @Override
    public void batchInsert(List<XhySignUpRequest> addRequest) {
        if (!addRequest.isEmpty()) {
            requestMapper.batchInsertSelectiveWithoutGeneratedKeys(addRequest);
        }
    }

    @Override
    public SignUpRequestOrderVo getRequestOrderInfo(Integer shId, Long requestId) {
        XhySignUpRequest request = getByIdAndShId(requestId, shId);
        if (request == null) {
            throw new ValidateException("报名请求不存在！");
        }
        XhyUser user = userService.getById(request.getUserId());
        SignUpRequestOrderVo orderVo = new SignUpRequestOrderVo();
        orderVo.setAuditStatus(request.getAuditStatus());
        orderVo.setCancelStatus(request.getCancelStatus());
        orderVo.setUsername(user.getUsername());
        orderVo.setRegistrationTime(request.getCreateTime());
        orderVo.setCompanyName(user.getCompanyName());
        orderVo.setPayId(request.getPyId());
        orderVo.setGroupDiscountOrder(isGroupDiscountOrder(request.getId()));
        List<XhySignRequestFee> requestFees = getRequestFeeByRequestId(request.getId());
        List<Long> feeIds = requestFees.stream().map(XhySignRequestFee::getFeeId).distinct().collect(Collectors.toList());
        Map<Long, XhySignUpFee> feeMap = signUpFeeService.getFeeByIds(feeIds);
        String feeInfo = requestFees.stream().map(e -> {
            XhySignUpFee fee = feeMap.getOrDefault(e.getFeeId(), new XhySignUpFee());
            return e.feeNameWithNum(fee.getFeeName());
        }).collect(Collectors.joining(System.lineSeparator()));
        orderVo.setFeeInfo(feeInfo);
        if (request.getPyId() > 0) {
            TkPayNotify payNotify = payNotifyService.getByIdWithInvoiceInfo(request.getPyId());
            orderVo.setPayStatus(payNotify.getPayStatus());
            orderVo.setPayType(payNotify.getPayType());
            orderVo.setRefundStatus(payNotify.getRefundStatus());
            orderVo.setInvoiceId(payNotify.getInvoiceId());
            orderVo.setInvoice(payNotify.getInvoiceStatus());
            orderVo.setTotalFee(payNotify.getTotalFee());
            orderVo.setOrderFee(payNotify.getOrderFee());
            orderVo.setRefundFee(payNotify.getRefundFee());
        } else {
            orderVo.setOrderFee(requestFees.stream().map(XhySignRequestFee::getTotalFee).reduce(BigDecimal::add).orElse(BigDecimal.ZERO));
            orderVo.setTotalFee(orderVo.getOrderFee());
            orderVo.setPayType(PayTypeEnum.OTHER_PAY.getPayType());
            orderVo.setPayStatus(-2);
        }
        return orderVo;
    }

    @Override
    public boolean isGroupDiscountOrder(Long requestId) {
        if (requestId == null) {
            return false;
        }
        return getGroupDiscountOrderMap(Collections.singletonList(requestId)).getOrDefault(requestId, false);
    }

    @Override
    public Map<Long, Boolean> getGroupDiscountOrderMap(List<Long> requestIds) {
        // 查询实现下沉到 SignUpPayQuerySupport（对外签名不变）
        return signUpPayQuerySupport.getGroupDiscountOrderMap(requestIds);
    }

    @Override
    public XhySignUpRequest getRequestById(Long requestId) {
        // 查询实现下沉到 SignUpRequestQuerySupport（对外签名不变）
        return signUpRequestQuerySupport.getRequestById(requestId);
    }

    @Override
    public void updateNote(Long requestId, String note) {
        XhySignUpRequest request = new XhySignUpRequest();
        request.setId(requestId);
        request.setNote(note);
        updateRequest(request);
    }

    @Override
    public void updateShareUser(Long requestId, Long shareUser) {
        XhyUser user = userService.getById(shareUser);
        AssertUtils.error(user == null, "用户不存在");
        XhySignUpRequest request = new XhySignUpRequest();
        request.setId(requestId);
        request.setShareUser(shareUser);
        updateRequest(request);
    }

    @Override
    public void setChannelSource(Integer shId, List<XhySignUpUser> list) {
        List<Long> requestIds = list.stream().map(XhySignUpUser::getRequestId).distinct().collect(Collectors.toList());
        Map<Long, XhySignUpRequest> requestMap = getRequestMapByIds(requestIds);
        List<Long> codeIds = requestMap.values().stream().map(XhySignUpRequest::getCodeId).filter(e -> e != null && e > 0).collect(Collectors.toList());
        List<Long> userIds = requestMap.values().stream().map(XhySignUpRequest::getShareUser).filter(e -> e != null && e > 0).collect(Collectors.toList());
        List<XhySignUpCode> signUpCodes = getCodeByIds(codeIds);
        Map<Long, XhyUser> userMap = MemberUserService.getByIds(userIds);
        // 构建码Id 映射 是否是分销码的映射
        Map<Long, XhySignUpCode> codeMap = signUpCodes.stream().collect(Collectors.toMap(XhySignUpCode::getId, e -> e));
        // 设置报名属性 是否是分销码
        for (XhySignUpUser item : list) {
            XhySignUpRequest request = requestMap.get(item.getRequestId());
            if (request == null) {
                continue;
            }
            XhySignUpCode code = codeMap.get(request.getCodeId());
            Optional.ofNullable(code).ifPresent(e -> item.setChannelSource(e.getDisCompanyName()));
            if (StringUtils.isNotBlank(item.getChannelSource())) {
                continue;
            }
            XhyUser user = userMap.get(request.getShareUser());
            Optional.ofNullable(user).ifPresent(e -> {
                if (StringUtils.isNotBlank(e.getUsername())) {
                    item.setChannelSource(String.format("%s(%s, %s)", e.getUsername(), e.getMobile(), e.getCompanyName()));
                }
            });
        }
    }

    @Override
    public void generateDisCode(Integer shId, Long suId, String disCompanyName) {
        if (CommonUtil.isBlank(disCompanyName)) {
            throw new ValidateException("分销单位名称不能为空!");
        }
        Date now = new Date();
        XhySignUpCode code = new XhySignUpCode();
        code.setId(SequenceUtils.getLongSequence());
        code.setShId(shId);
        code.setUserId(0L);
        code.setInitNum(0);
        code.setAvailableNum(0);
        code.setCreateTime(now);
        code.setUpdateTime(now);
        code.setSuId(suId);
        code.setDisCompanyName(disCompanyName);
        codeMapper.insertSelective(code);
        applicationContext.publishEvent(new SignUpCompanyCodeEvent(shId, suId, Collections.singletonList(code.getId()), true));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCode(Integer shId, Long codeId) {
        //删除码
        codeMapper.logicDeleteById(codeId);
        XhySignUpRequest signUpRequest = getRequestByCodeId(codeId);
        if (signUpRequest == null) {
            return;
        }
        //删除报名请求和报名记录
        requestMapper.logicDeleteById(signUpRequest.getId());
        signUpUserWriteSupport.deleteByRequestId(signUpRequest);
    }

    @Override
    public boolean addRequestFee(XhySignUpRequest request, List<MultiFeeDto> multiFees) {
        if (CollUtil.isEmpty(multiFees)) {
            return false;
        }
        signUpFeeService.calCompanyCodeFee(request.getShId(), request.getSuId(), request.getMemberId(), request.getUserId(), null, multiFees);
        Map<Long, List<MultiFeeDto>> feeGroupMap = multiFees.stream().collect(Collectors.groupingBy(MultiFeeDto::getFeeId));
        Date now = new Date();
        List<XhySignRequestFee> requestFees = feeGroupMap.entrySet().stream().map(e -> {
            Integer buyNum = e.getValue().stream().map(MultiFeeDto::getBuyNum).reduce(Integer::sum).orElse(0);
            BigDecimal totalFee = e.getValue().stream().map(f -> f.getChangeFee().multiply(BigDecimal.valueOf(f.getBuyNum()))).reduce(BigDecimal.ZERO, BigDecimal::add);
            XhySignRequestFee requestFee = new XhySignRequestFee();
            requestFee.setId(SequenceUtils.getLongSequence());
            requestFee.setRequestId(request.getId());
            requestFee.setFeeId(e.getKey());
            requestFee.setBuyNum(buyNum);
            requestFee.setTotalFee(totalFee);
            requestFee.setDiscountSource(getDiscountSource(e.getValue()));
            requestFee.setCreateTime(now);
            requestFee.setUpdateTime(now);
            requestFee.setShId(request.getShId());
            return requestFee;
        }).collect(Collectors.toList());
        if (!requestFees.isEmpty()) {
            requestFeeMapper.batchInsertSelectiveWithoutGeneratedKeys(requestFees);
        }
        BigDecimal totalFee = requestFees.stream().map(XhySignRequestFee::getTotalFee).filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
        return totalFee.compareTo(BigDecimal.ZERO) > 0;
    }

    @Override
    public List<XhySignRequestFee> getRequestFeeByRequestId(Long requestId) {
        // 查询实现下沉到 SignUpRequestQuerySupport（对外签名不变）
        return signUpRequestQuerySupport.getRequestFeeByRequestId(requestId);
    }

    @Override
    public void batchInsertRequestFee(List<XhySignRequestFee> requestFees) {
        if (!requestFees.isEmpty()) {
            requestFeeMapper.batchInsertSelectiveWithoutGeneratedKeys(requestFees);
        }
    }

    @Override
    public List<MultiFeeDto> getFeeListByRequestId(Long requestId) {
        return requestFeeMapper.getFeeListByRequestId(requestId);
    }

    @Override
    public void deleteRequestFeeByRequestIds(List<Long> requestIds) {
        if (requestIds.isEmpty()) {
            return;
        }
        ZPExample example = new ZPExample(XhySignRequestFee.class);
        example.or().andIn("requestId", requestIds);
        XhySignRequestFee requestFee = new XhySignRequestFee();
        requestFee.setUpdateTime(new Date());
        requestFee.setDeleted(true);
        requestFeeMapper.updateByExampleSelective(requestFee, example);
    }

    @Override
    public boolean saveRequestFee(XhySignUpRequest request, List<XhySignUpUser> signUpUsers) {
        Map<Long, List<MultiFeeDto>> feeMap = signUpUsers.stream().flatMap(e -> e.getMultiFees().stream()).collect(Collectors.groupingBy(MultiFeeDto::getFeeId));
        if (feeMap.isEmpty()) {
            return false;
        }
        Date now = new Date();
        List<XhySignRequestFee> requestFeeList = 
        //为兼容代金券修改计算总费用逻辑 总费用直接计算totalFee总和 各费用的totalFee放在计算费用时处理
        feeMap.entrySet().stream().map(e -> {
            Integer buyNum = e.getValue().stream().map(MultiFeeDto::getBuyNum).reduce(Integer::sum).orElse(0);
            BigDecimal totalFee = e.getValue().stream().map(MultiFeeDto::getTotalFee).reduce(BigDecimal.ZERO, BigDecimal::add);
            XhySignRequestFee subOrder = new XhySignRequestFee();
            subOrder.setId(SequenceUtils.getLongSequence());
            subOrder.setRequestId(request.getId());
            subOrder.setFeeId(e.getKey());
            subOrder.setBuyNum(buyNum);
            subOrder.setTotalFee(totalFee);
            subOrder.setDiscountSource(getDiscountSource(e.getValue()));
            subOrder.setCreateTime(now);
            subOrder.setUpdateTime(now);
            subOrder.setShId(request.getShId());
            return subOrder;
        }).collect(Collectors.toList());
        requestFeeMapper.batchInsertSelectiveWithoutGeneratedKeys(requestFeeList);
        BigDecimal totalFee = requestFeeList.stream().map(XhySignRequestFee::getTotalFee).reduce(BigDecimal::add).orElse(BigDecimal.ZERO);
        return totalFee.compareTo(BigDecimal.ZERO) > 0;
    }

    private String getDiscountSource(List<MultiFeeDto> multiFees) {
        if (CollUtil.isEmpty(multiFees)) {
            return null;
        }
        if (multiFees.stream().map(MultiFeeDto::getDiscountSource).anyMatch(DISCOUNT_SOURCE_GROUP::equals)) {
            return DISCOUNT_SOURCE_GROUP;
        }
        if (multiFees.stream().map(MultiFeeDto::getDiscountSource).anyMatch(DISCOUNT_SOURCE_COMPANY::equals)) {
            return DISCOUNT_SOURCE_COMPANY;
        }
        if (multiFees.stream().map(MultiFeeDto::getDiscountSource).anyMatch(DISCOUNT_SOURCE_MEMBER::equals)) {
            return DISCOUNT_SOURCE_MEMBER;
        }
        // 任职折扣：先于 none 判定，避免会员折/任职折混排时整单来源被判成无折扣
        if (multiFees.stream().map(MultiFeeDto::getDiscountSource).anyMatch(DISCOUNT_SOURCE_OFFER::equals)) {
            return DISCOUNT_SOURCE_OFFER;
        }
        if (multiFees.stream().map(MultiFeeDto::getDiscountSource).anyMatch(DISCOUNT_SOURCE_NONE::equals)) {
            return DISCOUNT_SOURCE_NONE;
        }
        return multiFees.stream().map(MultiFeeDto::getDiscountSource).filter(StringUtils::isNotBlank).findFirst().orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void payByAdmin(Long requestId, String payTicket, Long userId, boolean needCheck) {
        XhySignUpRequest request = requestMapper.selectByPrimaryKey(requestId);
        AssertUtils.error(request == null, "报名记录不存在");
        // 只处理未删除的报名人：软删的报名行不能被后台缴费顺手恢复
        List<XhySignUpUser> signUpUsers = signUpUserQuerySupport.getListByRequestId(requestId).stream().filter(e -> !Objects.equals(1, e.getDeleted())).collect(Collectors.toList());
        AssertUtils.error(CollUtil.isEmpty(signUpUsers), "报名人员不能为空");
        Integer registrationStatus = signUpUsers.get(0).getRegistrationStatus();
        boolean isLive = Objects.equals(registrationStatus, RegistrationStatusEnum.WAIT_AUDIT_LIVE_PAY.getStatus()) || Objects.equals(registrationStatus, RegistrationStatusEnum.SUCCESS_LIVE_PAY.getStatus());
        Date now = new Date();
        // 整单取消（cancel_status=1）时报名人被整体置为取消，代缴费要把整单恢复；
        // 部分退款/部分取消不会置 1，只能恢复待支付/待审核的人，见下方报名人循环
        boolean wholeCancelled = Objects.equals(request.getCancelStatus(), 1);
        List<String> repairs = new ArrayList<>();
        // ===== 1. 订单侧：加行锁读单；已到账订单只修业务侧，支付状态一概不动 =====
        TkPayNotify payNotify = null;
        if (request.getPyId() != null && request.getPyId() > 0) {
            payNotify = payNotifyService.getByIdForUpdate(request.getPyId());
            if (payNotify == null) {
                repairs.add("订单缺失(pyId=" + request.getPyId() + ")");
            }
        }
        // 协会级开关（超管「客户详情-其他设置」）：确认支付必须上传支付凭证，避免秘书处漏传凭证、财务无法核销。
        // 已到账订单只走重复确认/修复链路，不再要求凭证，否则历史上无凭证的到账订单会被反复点击卡死。
        XhyGlobalConfig payTicketConfig = chamberConfigService.getGlobalConfig(request.getShId());
        boolean payTicketMissing = payTicketConfig != null && Boolean.TRUE.equals(payTicketConfig.getAdminPayTicketMust()) && StringUtils.isBlank(payTicket) && (payNotify == null || !Objects.equals(payNotify.getPayStatus(), 1));
        AssertUtils.error(payTicketMissing, "请先上传支付凭证");
        if (payNotify == null) {
            // 无订单或 pyId 指向的订单已被删除：补建一张已支付订单，否则报名成功没有支付依据
            TkPayNotifyBo newOrder = genOrder(null, request, true);
            request.setPyId(newOrder.getId());
            repairs.add("补建订单(pyId=" + newOrder.getId() + ")");
        } else {
            // 退款流程中的订单不能再确认到账，否则同一张单会同时是「已退款/退款中」和「已到账」
            if (!Objects.equals(payNotify.getPayStatus(), 1) && (Objects.equals(payNotify.getRefundStatus(), RefundStatusEnum.WAIT_REFUND.getStatus()) || Objects.equals(payNotify.getRefundStatus(), RefundStatusEnum.REFUND_SUCCESS.getStatus()) || Objects.equals(payNotify.getRefundStatus(), RefundStatusEnum.REFUNDING.getStatus()))) {
                throw new ValidateException("订单已进入退款流程，不能确认到账！");
            }
            if (Objects.equals(payNotify.getPayStatus(), 1)) {
                // 已到账订单不允许再改支付状态，这里只继续修复报名侧，保证重复点击是幂等的
                repairs.add("订单已到账，支付状态保持不变");
            } else {
                payNotify.setPayStatus(1);
                payNotify.setPayTime(now);
                // 只在不属于对公/现场支付时才纠正支付方式，避免把现场支付单改回对公转账
                if (!Objects.equals(payNotify.getPayType(), PayTypeEnum.OFFLINE_PAY.getPayType()) && !Objects.equals(payNotify.getPayType(), PayTypeEnum.LIVE_PAY.getPayType())) {
                    payNotify.setPayType(isLive ? PayTypeEnum.LIVE_PAY.getPayType() : PayTypeEnum.OFFLINE_PAY.getPayType());
                }
            }
            // 取消报名会把未到账订单逻辑删除，确认到账后必须复活，否则财务列表/对账看不到这笔钱
            if (Objects.equals(payNotify.getDeleted(), 1)) {
                payNotify.setDeleted(0);
                repairs.add("订单复活(deleted=1→0)");
            }
            // 传了凭证才覆盖，避免重复确认时把已上传的凭证清空
            if (StringUtils.isNotBlank(payTicket) && !Objects.equals(payTicket, payNotify.getPayTicket())) {
                payNotify.setPayTicket(payTicket);
            }
            payNotify.setUpdateTime(now);
            payNotifyService.updateById(payNotify);
        }
        // ===== 2. 报名申请侧：取消态、名额、审核态逐项对齐 =====
        int userCount = signUpUsers.size();
        int buyNum = request.getBuyNum() == null ? 0 : request.getBuyNum();
        if (wholeCancelled) {
            // 取消时 buy_num 按人数减过，恢复报名时按本次人数加回
            buyNum += userCount;
            request.setCancelStatus(-2);
            repairs.add("取消态恢复(cancel_status=1→-2)");
        }
        if (buyNum < userCount) {
            // 名额不允许小于实际报名人数，否则人数上限统计会少算（原始名额没有留痕，只能保证下限）
            buyNum = userCount;
        }
        if (!Objects.equals(buyNum, request.getBuyNum())) {
            request.setBuyNum(buyNum);
            repairs.add("名额修正(buy_num=" + buyNum + ")");
        }
        if (!Objects.equals(request.getAuditStatus(), SignUpAuditStatusEnum.APPROVE.getType())) {
            request.setAuditStatus(SignUpAuditStatusEnum.APPROVE.getType());
            repairs.add("审核态修复(audit_status→1)");
        }
        request.setAuditTime(now);
        updateRequest(request);
        //删除订单倒计时
        redisUtil.del(Constants.SIGN_REQUEST + requestId);
        // ===== 3. 报名人侧：确认到账即报名成功，有效期与支付回调/审核通过同一口径 =====
        Date expireTime = resolveSignUpExpireTime(request.getSuId(), now);
        List<XhySignUpUser> updateUsers = new ArrayList<>();
        List<XhySignUpUser> turnedSuccess = new ArrayList<>();
        for (XhySignUpUser signUpUser : signUpUsers) {
            boolean cancelled = Objects.equals(signUpUser.getRegistrationStatus(), RegistrationStatusEnum.CANCEL.getStatus());
            if (cancelled && !wholeCancelled) {
                // 部分退款/部分取消的人已被单独取消，不能因为整单代缴费被拉回成功
                continue;
            }
            if (!Objects.equals(signUpUser.getRegistrationStatus(), RegistrationStatusEnum.SUCCESS.getStatus())) {
                turnedSuccess.add(signUpUser);
            }
            signUpUser.setRegistrationStatus(RegistrationStatusEnum.SUCCESS.getStatus());
            signUpUser.setExpireTime(expireTime);
            if (needCheck) {
                signUpUser.setCheckStatus(1);
                signUpUser.setCheckTime(now);
            }
            signUpUser.setCheckAdmin(userId);
            signUpUser.setUpdateTime(now);
            updateUsers.add(signUpUser);
        }
        if (!updateUsers.isEmpty()) {
            signUpUserBasicService.batchUpdate(updateUsers);
            publishTrainingStudentEvent(request.getSuId(), updateUsers);
            //添加参与记录
            userAttendWriteService.syncRegistrationAttends(updateUsers);
            if (needCheck) {
                signUpCheckService.batchInsertCheckRecord(updateUsers);
            }
        }
        // ===== 4. 到账后派生数据：签到码只在缺码时补（重发会换码，让已发出的码失效）；证书入队天然幂等 =====
        if (!turnedSuccess.isEmpty()) {
            XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(request.getSuId());
            for (XhySignUpUser signUpUser : turnedSuccess) {
                if (StringUtils.isBlank(signUpUser.getScanCode())) {
                    applicationContext.publishEvent(new ActivityUserScanCodeEvent(signUpUser.getId()));
                }
                if (signUpInfo != null) {
                    signUpCertService.addToCertAward(signUpInfo, signUpUser);
                }
            }
        }
        if (!repairs.isEmpty()) {
            log.info("代缴费状态修复：requestId={}, pyId={}, 操作人={}, 修复项={}", requestId, request.getPyId(), userId, String.join("；", repairs));
        }
    }

    @Override
    public XhySignUpCode getCodeById(long codeId) {
        // 实现已下沉到 SignUpRequestQuerySupport，此处转发（对外签名不变）
        return signUpRequestQuerySupport.getCodeById(codeId);
    }

    @Override
    public XhySignUpRequest useCode(long codeId) {
        int update = codeMapper.useCode(codeId);
        if (update == 0) {
            throw new ValidateException("企业码错误或名额已用完！");
        }
        return getRequestByCodeId(codeId);
    }

    @Override
    public XhySignUpRequest getRequestByCodeId(long codeId) {
        ZPExample example = new ZPExample(XhySignUpRequest.class);
        example.or().andEqualTo("codeId", codeId);
        return requestMapper.selectOneByExample(example);
    }

    @Override
    public XhySignUpRequest getRequestByPyId(Integer pyId) {
        ZPExample example = new ZPExample(XhySignUpRequest.class);
        example.or().andEqualTo("pyId", pyId);
        return requestMapper.selectOneByExample(example);
    }

    @Override
    public void updateCode(XhySignUpCode signUpCode) {
        codeMapper.updateByPrimaryKeySelective(signUpCode);
    }

    @Override
    public List<XhySignUpRequest> getRequestByUserIdAndSuId(Long userId, Long suId) {
        ZPExample example = new ZPExample(XhySignUpRequest.class);
        example.or().andEqualTo("userId", userId).andEqualTo("suId", suId).andEqualTo("deleted", 0);
        example.setOrderByClause("create_time desc");
        return requestMapper.selectByExample(example);
    }

    @Override
    public XhySignUpRequest getRequestWithCode(Long requestId) {
        // 实现已下沉到 SignUpRequestQuerySupport（只依赖 mapper），此处保留对外方法做转发：
        // SignUpCertServiceImpl 改为直接依赖支撑类，从而断开 SignUpCertService ⇄ SignUpRequestService 环（#4049 环2）
        return signUpRequestQuerySupport.getRequestWithCode(requestId);
    }

    @Override
    public XhySignUpRequest findById(Long requestId) {
        return requestMapper.selectByPrimaryKey(requestId);
    }

    @Override
    public void updateRequest(XhySignUpRequest request) {
        request.setUpdateTime(new Date());
        requestMapper.updateByPrimaryKeySelective(request);
    }

    @Override
    public List<XhySignUpCode> getCodeByIds(List<Long> codeIds) {
        if (codeIds.isEmpty()) {
            return new ArrayList<>();
        }
        ZPExample example = new ZPExample(XhySignUpCode.class);
        example.or().andIn("id", codeIds);
        return codeMapper.selectByExample(example);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<Long> givenCode(Integer shId, Long suId, List<MultiFeeDto> fees, Integer codeNum, Map<Long, Long> umMap, String remark) {
        Date now = new Date();
        List<XhySignUpCode> codes = new ArrayList<>();
        List<XhySignUpRequest> requestList = new ArrayList<>();
        List<XhySignRequestFee> feeList = new ArrayList<>();
        for (Map.Entry<Long, Long> entry : umMap.entrySet()) {
            XhySignUpRequest request = new XhySignUpRequest();
            request.setSuId(suId);
            request.setId(SequenceUtils.getLongSequence());
            request.setAuditStatus(SignUpAuditStatusEnum.APPROVE.getType());
            request.setBuyNum(codeNum);
            request.setUserId(entry.getKey());
            request.setMemberId(entry.getValue());
            request.setNote(remark);
            request.setShId(shId);
            request.setPyId(-1);
            request.setCreateTime(now);
            request.setUpdateTime(now);
            XhySignUpCode code = genCodeByRequest(request);
            List<XhySignRequestFee> requestFees = genGivenCodeFee(request, fees);
            requestList.add(request);
            codes.add(code);
            feeList.addAll(requestFees);
        }
        requestMapper.batchInsertSelectiveWithoutGeneratedKeys(requestList);
        codeMapper.batchInsertSelectiveWithoutGeneratedKeys(codes);
        requestFeeMapper.batchInsertSelectiveWithoutGeneratedKeys(feeList);
        return codes.stream().map(XhySignUpCode::getId).collect(Collectors.toList());
    }

    private List<XhySignRequestFee> genGivenCodeFee(XhySignUpRequest request, List<MultiFeeDto> fees) {
        return fees.stream().map(e -> {
            XhySignRequestFee requestFee = new XhySignRequestFee();
            requestFee.setRequestId(request.getId());
            requestFee.setFeeId(e.getFeeId());
            requestFee.setBuyNum(e.getBuyNum());
            requestFee.setDiscountSource(e.getDiscountSource());
            requestFee.setId(SequenceUtils.getLongSequence());
            requestFee.setCreateTime(request.getCreateTime());
            requestFee.setUpdateTime(request.getUpdateTime());
            requestFee.setShId(request.getShId());
            return requestFee;
        }).collect(Collectors.toList());
    }

    @Override
    public int getSignUpRegisterCount(Long userId, Long suId) {
        ZPExample example = new ZPExample(XhySignUpRequest.class);
        example.or().andEqualTo("userId", userId).andEqualTo("suId", suId).andEqualTo("deleted", 0);
        return requestMapper.selectByExampleLimitOne(example) == null ? 0 : 1;
    }

    private XhySignUpCode genCodeByRequest(XhySignUpRequest request) {
        XhySignUpCode code = new XhySignUpCode();
        code.setAvailableNum(request.getBuyNum());
        code.setShId(request.getShId());
        code.setInitNum(request.getBuyNum());
        code.setCreateTime(request.getCreateTime());
        code.setUpdateTime(request.getUpdateTime());
        code.setId(SequenceUtils.getLongSequence());
        code.setUserId(request.getUserId());
        request.setCodeId(code.getId());
        return code;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void modifyTotalFee(Long requestId, BigDecimal totalFee, Long userId) {
        XhySignUpRequest request = requestMapper.selectByPrimaryKey(requestId);
        AssertUtils.error(request == null, "订单不存在");
        Date now = new Date();
        if (request.getPyId() > 0) {
            TkPayNotify payNotify = payNotifyService.getById(request.getPyId());
            AssertUtils.error(payNotify.getPayStatus() == 1, "订单已支付");
            //更新支付状态
            payNotify.setTotalFee(totalFee);
            if (totalFee.compareTo(BigDecimal.ZERO) == 0) {
                payNotify.setPayStatus(1);
                payNotify.setPayType(PayTypeEnum.FREE.getPayType());
            }
            payNotify.setUpdateTime(now);
            payNotifyService.updateById(payNotify);
        } else {
            TkPayNotifyBo payNotify = genOrder(totalFee, request, false);
            request.setPyId(payNotify.getId());
            updateRequest(request);
        }
        //删除倒计时
        redisUtil.del(Constants.SIGN_REQUEST + request.getId());
        List<XhySignUpUser> signUpUserList = signUpUserQuerySupport.getListByRequestId(requestId);
        if (!signUpUserList.isEmpty()) {
            BigDecimal cost = totalFee.divide(new BigDecimal(signUpUserList.size()), 2, RoundingMode.HALF_UP);
            // 改价为 0 元时报名直接成功，有效期同样需要补齐，否则过期时间为空（与支付回调/审核通过同一口径）
            Date expireTime = cost.compareTo(BigDecimal.ZERO) == 0 ? resolveSignUpExpireTime(request.getSuId(), now) : null;
            signUpUserList.forEach(e -> {
                e.setCost(cost);
                if (cost.compareTo(BigDecimal.ZERO) == 0) {
                    e.setRegistrationStatus(1);
                    e.setExpireTime(expireTime);
                }
            });
            signUpUserBasicService.batchUpdate(signUpUserList);
            if (cost.compareTo(BigDecimal.ZERO) == 0) {
                publishTrainingStudentEvent(request.getSuId(), signUpUserList);
                XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(request.getSuId());
                if (signUpInfo != null) {
                    signUpUserList.forEach(u -> signUpCertService.addToCertAward(signUpInfo, u));
                }
            }
        }
    }

    /**
     * 计算报名成功后的有效期：validDays=-1（不限期）返回 null，否则为「当前时间 + 有效期天数」。
     * 确认到账、改价为 0 等「直接置为报名成功」的入口统一走这里，避免各自漏设导致报名列表过期时间为空。
     */
    private Date resolveSignUpExpireTime(Long suId, Date now) {
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(suId);
        AssertUtils.error(signUpInfo == null, "报名信息不存在");
        return signUpInfo.getValidDays() == -1 ? null : DateUtil.offsetDay(now, signUpInfo.getValidDays());
    }

    /**
     * 后台确认到账或改价免费使报名成功后发布事件，培训域在提交后维护学员表。
     */
    private void publishTrainingStudentEvent(Long suId, List<XhySignUpUser> signUpUsers) {
        if (CollUtil.isEmpty(signUpUsers)) {
            return;
        }
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(suId);
        if (signUpInfo == null || (!Objects.equals(signUpInfo.getType(), SignUpTypeEnum.TRAINING.getType()) && !Objects.equals(signUpInfo.getType(), SignUpTypeEnum.EXAM.getType()))) {
            return;
        }
        List<Long> userIds = signUpUsers.stream().filter(user -> Objects.equals(user.getRegistrationStatus(), RegistrationStatusEnum.SUCCESS.getStatus()) || Objects.equals(user.getRegistrationStatus(), RegistrationStatusEnum.SUCCESS_LIVE_PAY.getStatus())).map(XhySignUpUser::getUserId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (!userIds.isEmpty()) {
            applicationContext.publishEvent(TrainingStudentChangedEvent.registrationSucceeded(signUpInfo.getShId(), userIds, signUpInfo.getType()));
        }
    }

    private TkPayNotifyBo genOrder(BigDecimal totalFee, XhySignUpRequest request, Boolean hasPay) {
        List<XhySignUpUser> signUpUsers = signUpUserQuerySupport.getListByRequestId(request.getId());
        AssertUtils.error(CollUtil.isEmpty(signUpUsers), "未找到报名人员信息！");
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(request.getSuId());
        //没有支付订单，则创建订单
        BigDecimal orderFee = signUpUsers.stream().map(XhySignUpUser::getCost).reduce(BigDecimal::add).orElse(BigDecimal.ZERO);
        SignUpByAdminVo vo = new SignUpByAdminVo();
        vo.setHasPayed(hasPay);
        vo.setCost(orderFee);
        XhySignUpUser userItem = signUpUsers.get(0);
        userItem.setSubjectId(signUpInfo.getSubjectId());
        Integer branchId = 0;
        if (signUpInfo.getType() == 1) {
            ActivitySignUpBo activity = activitySignUpReadSpi.getSignUpInfo(signUpInfo.getShId(), signUpInfo.getSubjectId());
            branchId = activity.getBranchId();
        }
        TkPayNotifyBo payNotify = signUpActOrderSupport.buildActOrder(signUpUsers.get(0), SignUpTypeEnum.ACTIVITY.getType(), vo, branchId);
        payNotify.setOrderFee(orderFee);
        payNotify.setTotalFee(totalFee == null ? orderFee : totalFee);
        //如果不要是免费的，将订单设置为已支付
        if (payNotify.getTotalFee().compareTo(BigDecimal.ZERO) == 0) {
            payNotify.setPayStatus(1);
            payNotify.setPayType(PayTypeEnum.FREE.getPayType());
        }
        signUpPaySpi.saveOrder(payNotify);
        return payNotify;
    }

    @Override
    public TkPayNotify getPayNotifyByRequestId(Long requestId) {
        // 报名请求在 signup 域内反查，支付单经 order 的 PayNotifyService 读取（业务→支付方向）
        XhySignUpRequest request = findById(requestId);
        if (request == null || request.getPyId() == null || request.getPyId() <= 0) {
            return null;
        }
        TkPayNotify payNotify = payNotifyService.getById(request.getPyId());
        return payNotify == null || payNotify.getDeleted() == 1 ? null : payNotify;
    }

    @Override
    public Map<Long, SignUpOrderExportInfoBo> getOrderExportInfoByRequestIds(Integer shId, List<Long> requestIds) {
        // 上提自 PayNotifyServiceImpl：报名请求→订单/发票/收件地址导出展示聚合
        if (CollUtil.isEmpty(requestIds)) {
            return Collections.emptyMap();
        }
        List<Long> distinctRequestIds = requestIds.stream().filter(Objects::nonNull).filter(id -> id > 0).distinct().collect(Collectors.toList());
        if (distinctRequestIds.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<Long, XhySignUpRequest> requestMap = getRequestMapByIds(distinctRequestIds);
        List<Integer> pyIds = requestMap.values().stream().map(XhySignUpRequest::getPyId).filter(pyId -> pyId != null && pyId > 0).distinct().collect(Collectors.toList());
        if (pyIds.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<Integer, TkPayNotify> payNotifyMap = payNotifyService.getByIds(pyIds);
        List<Long> invoiceIds = payNotifyMap.values().stream().map(TkPayNotify::getInvoiceId).filter(Objects::nonNull).filter(id -> id > 0).distinct().collect(Collectors.toList());
        List<Integer> addressIds = payNotifyMap.values().stream().map(TkPayNotify::getAddressId).filter(Objects::nonNull).filter(id -> id > 0).distinct().collect(Collectors.toList());
        Map<Integer, XhyShipAddress> addressMap = shipAddressService.getByIds(addressIds);
        Map<Long, ZpInvoiceRecord> invoiceMap = invoiceIds.isEmpty() ? Collections.emptyMap() : invoiceService.getByIdsWithFormAnswer(shId, invoiceIds);
        Map<Long, SignUpOrderExportInfoBo> result = new HashMap<>(requestMap.size());
        for (Map.Entry<Long, XhySignUpRequest> entry : requestMap.entrySet()) {
            Integer pyId = entry.getValue().getPyId();
            if (pyId == null || pyId <= 0) {
                continue;
            }
            TkPayNotify payNotify = payNotifyMap.get(pyId);
            if (payNotify == null) {
                continue;
            }
            SignUpOrderExportInfoBo bo = new SignUpOrderExportInfoBo();
            if (payNotify.getPayTime() != null) {
                bo.setPayTime(DateUtil.format(payNotify.getPayTime(), Constants.STANDARD_DATE_TIME_FORMAT));
            }
            bo.setOutTradeNo(payNotify.getOutTradeNo());
            bo.setOrderAmount(formatExportOrderAmount(payNotify.getTotalFee()));
            bo.setPayType(PayTypeEnum.getInstance(payNotify.getPayType()).getDesc());
            bo.setPayResult(payNotify.getPayResult());
            bo.setExpressNo(payNotify.getExpressNo());
            XhyShipAddress address = addressMap.get(payNotify.getAddressId());
            if (address != null) {
                bo.setShipMobile(address.getMobile());
                bo.setShipUser(address.getUsername());
                bo.setShipAddress(address.getAddress());
            }
            try {
                fillInvoiceExportInfo(bo, invoiceMap.get(payNotify.getInvoiceId()));
            } catch (Exception exception) {
                log.error(exception.getMessage(), exception);
            }
            result.put(entry.getKey(), bo);
        }
        return result;
    }

    /**
     * 填充开票导出展示字段（随上提方法自 PayNotifyServiceImpl 迁入）
     * 本方法仅在已有支付单时调用：无发票或 status=-1 写「无需开票」；无订单不会进入，开票状态保持空。
     */
    private void fillInvoiceExportInfo(SignUpOrderExportInfoBo bo, ZpInvoiceRecord invoiceRecord) {
        if (invoiceRecord == null || invoiceRecord.getStatus() == null || invoiceRecord.getStatus() == -1) {
            bo.setInvoice(InvoiceStatusEnum.getDescByStatus(InvoiceStatusEnum.NO_NEED.getInvoiceStatus()));
            return;
        }
        bo.setInvoiceHeader(invoiceRecord.getInvoiceHeader());
        bo.setTaxNumber(invoiceRecord.getTaxNumber());
        bo.setInvoiceEmail(invoiceRecord.getEmail());
        if (invoiceRecord.getInvoiceReceiverAnswer() != null) {
            String receiveInfo = invoiceRecord.getInvoiceReceiverAnswer().getAnswers().stream().filter(e -> StringUtils.isNotBlank(e.getAnswer())).map(e -> e.getFieldName() + ":" + e.getAnswer() + System.lineSeparator()).collect(Collectors.joining());
            bo.setInvoiceContactInfo(receiveInfo);
        }
        bo.setInvoice(InvoiceStatusEnum.getDescByStatus(invoiceRecord.getStatus()));
        Integer invoicingTo = invoiceRecord.getInvoicingTo();
        String invoiceTo = Objects.equals(invoicingTo, 1) ? "个人" : "单位";
        if (Objects.equals(invoicingTo, 1)) {
            bo.setTaxNumber(invoiceRecord.getPayerIdCard());
        }
        if (Boolean.TRUE.equals(invoiceRecord.getSpecialTicket())) {
            bo.setInvoiceType(invoiceTo + "-专票");
        } else {
            bo.setInvoiceType(invoiceTo + "-普票");
        }
        bo.setRegisterPlace(invoiceRecord.getRegisterPlace());
        bo.setInvoiceCompanyPhone(invoiceRecord.getCompanyPhone());
        bo.setInvoiceBank(invoiceRecord.getBank());
        bo.setInvoiceNote(invoiceRecord.getInvoiceRemark());
        bo.setBankAccount(invoiceRecord.getBankAccount());
        bo.setInvoiceNum(invoiceRecord.getInvoiceNum());
    }

    /**
     * 导出订单金额格式化（与参会者票种金额导出一致）
     */
    private String formatExportOrderAmount(BigDecimal amount) {
        if (amount == null) {
            return "";
        }
        if (amount.stripTrailingZeros().scale() <= 0) {
            return amount.toBigInteger().toString();
        }
        return amount.toString();
    }
}
