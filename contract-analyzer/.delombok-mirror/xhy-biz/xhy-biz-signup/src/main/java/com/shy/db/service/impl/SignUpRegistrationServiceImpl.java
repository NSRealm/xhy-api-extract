package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.util.ObjUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.read.builder.ExcelReaderBuilder;
import com.alibaba.excel.util.BooleanUtils;
import com.alibaba.excel.write.handler.CellWriteHandler;
import com.alibaba.excel.write.handler.SheetWriteHandler;
import com.alibaba.excel.write.handler.context.CellWriteHandlerContext;
import com.alibaba.excel.write.handler.context.SheetWriteHandlerContext;
import com.alibaba.excel.write.metadata.style.WriteCellStyle;
import com.alibaba.excel.write.metadata.style.WriteFont;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Lists;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.PageFieldBo;
import com.shy.common.bo.SignUpSceneUserBo;
import com.shy.common.bo.TkPayNotifyBo;
import com.shy.common.dto.CertLevelInfo;
import com.shy.common.dto.bizForm.UserFormDto;
import com.shy.common.entity.FormOption;
import com.shy.common.enums.*;
import com.shy.common.event.*;
import com.shy.common.export.excel.ExcelUtils;
import com.shy.common.util.*;
import com.shy.db.bo.*;
import com.shy.db.bo.listener.SignUpFieldInfoImportListener;
import com.shy.db.bo.listener.SignUpUserImportListener;
import com.shy.db.dao.XhySignUpUserMapper;
import com.shy.db.dao.XhySignUpRequestMapper;
import com.shy.db.dao.XhySignUserFeeMapper;
import com.shy.db.dto.*;
import com.shy.db.entity.*;
import com.shy.db.enums.*;
import com.shy.db.event.SignUpAdminBatchPushEvent;
import com.shy.db.event.SignUpAuditResultEvent;
import com.shy.db.notice.VarReplaceBo;
import com.shy.db.service.*;
import com.shy.db.service.support.SignUpActOrderSupport;
import com.shy.db.service.support.SignUpPreRegistrationSupport;
import com.shy.db.service.support.SignUpUserQuerySupport;
import com.shy.db.spi.activity.ActivityAgendaReadSpi;
import com.shy.db.spi.activity.ActivitySignUpBo;
import com.shy.db.spi.activity.ActivitySignUpReadSpi;
import com.shy.db.spi.activity.ActivityTagBo;
import com.shy.db.spi.activity.ActivityTagReadSpi;
import com.shy.db.spi.member.MemberUserSpi;
import com.shy.db.spi.order.SignUpPaySpi;
import com.shy.db.spi.order.SignUpVoucherBo;
import com.shy.db.spi.order.SignUpVoucherUseBo;
import com.shy.db.spi.order.VoucherRecordInfo;
import com.shy.db.spi.order.VoucherSpi;
import com.shy.db.util.RegPayTimeUtils;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.*;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.DataValidation;
import org.apache.poi.ss.usermodel.DataValidationConstraint;
import org.apache.poi.ss.usermodel.DataValidationHelper;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.util.CellRangeAddressList;
import org.redisson.api.RLock;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.multipart.MultipartFile;
import tk.mybatis.mapper.entity.Example;
import javax.annotation.Nullable;
import javax.annotation.Resource;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;
import static com.shy.common.enums.SystemMessageTypeEnum.*;

/**
 * 报名主流程子服务实现（自 SignUpUserServiceImpl 拆出）。
 * 负责报名提交/审核/取消/订单/导入/赠票/抽签/企业预报名等报名核心流程。
 */
@Service
public class SignUpRegistrationServiceImpl implements SignUpRegistrationService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(SignUpRegistrationServiceImpl.class);
    private static final String DISCOUNT_SOURCE_GROUP = "group";
    private static final String DISCOUNT_SOURCE_COMPANY = "company";
    private static final String DISCOUNT_SOURCE_MEMBER = "member";
    private static final String DISCOUNT_SOURCE_OFFER = "offer";
    private static final String DISCOUNT_SOURCE_NONE = "none";
    /**
     * 多人报名固定人数上限，导入、费用预览和最终提交必须使用同一口径。
     */
    private static final int MAX_MULTI_SIGN_USERS = 50;
    /**
     * 会员端导入限制为 5MB，避免解析大文件占用服务资源。
     */
    private static final long MAX_SIGN_UP_IMPORT_FILE_SIZE = 5 * 1024 * 1024;
    /**
     * 会员端一次最多解析 50 条数据，超出时整批失败。
     */
    private static final int MAX_SIGN_UP_IMPORT_ROWS = MAX_MULTI_SIGN_USERS;
    /**
     * 批量生成签到码时每个异步任务处理的报名人数。
     * 任务内每人一次 COS 上传（按 2s 估算）+ 一次二维码生成，30 人约 1 分钟，仍低于异步池 120s 的慢任务打栈阈值；
     * 批太小会让任务数重新逼近人数，批太大则单任务占用线程过久。
     */
    private static final int SCAN_CODE_BATCH_SIZE = 30;
    /**
     * Excel 内联下拉列表的长度硬限是 255 字符，留点余量；超出的列干脆不加下拉
     */
    private static final int MAX_INLINE_OPTION_LENGTH = 250;
    /**
     * 动态报名导入模板的提示行文案
     */
    private static final String IMPORT_HEAD_NOTE = "提示：标红表头为必填字段。请在此模板基础上填充数据，勿改动表头行号！";
    @Autowired
    private SignUpInfoService signUpInfoService;
    // 代报名「已付款」是否必须带凭证读协会级配置；chamber 域不反向依赖报名，直接注入不会成环
    @Autowired
    private ChamberConfigService chamberConfigService;
    @Autowired
    private XhySignUpUserMapper signUpUserMapper;
    @Autowired
    private XhySignUpRequestMapper signUpRequestMapper;
    @Autowired
    private UserService userService;
    @Autowired
    private UserWriteService userWriteService;
    @Autowired
    private MemberUserService memberUserService;
    @Autowired
    private MemberUserSpi memberUserSpi;
    // 原为 @Lazy 遮蔽「本服务 ⇄ SignUpRequestService」互注环（#4049 最后一环）；批13 把 RequestService 侧的
    // 9 处薄查询 / 软删 / 生成支付单改走只读、写、编排支撑后，RequestService 已不再注入本服务，
    // 双向边消失，此处保持 eager 也不会闭环
    @Autowired
    private SignUpRequestService signUpRequestService;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private PayNotifyService payNotifyService;
    @Autowired
    private SignUpPaySpi signUpPaySpi;
    @Autowired
    private FormService formService;
    @Autowired
    private TagService tagService;
    @Autowired
    private ActivityTagReadSpi activityTagReadSpi;
    @Autowired
    private ActivityAgendaReadSpi activityAgendaReadSpi;
    @Autowired
    private SubscribeTemplateService subscribeTemplateService;
    @Autowired
    private MemberCertService memberCertService;
    @Autowired
    private CompanyService companyService;
    @Autowired
    private MemberService memberService;
    @Resource
    private UserAttendWriteService userAttendWriteService;
    @Autowired
    private COSClientUtils cosClientUtils;
    @Autowired
    private XhySignUserFeeMapper signUserFeeMapper;
    /**
     * 审核等场景需要"事务外先做外部调用、再开事务写库"，用 TransactionTemplate 显式开事务（避免自调用绕过 @Transactional）
     */
    @Autowired
    private TransactionTemplate transactionTemplate;
    @Autowired
    private ActivitySignUpReadSpi activitySignUpReadSpi;
    // 公司代报名列表项装配改走支撑类（只依赖 mapper 与不回指本类的服务）：原注入 SignUpRequestPreService 会与其互注成环（#4049 环2）
    @Autowired
    private SignUpPreRegistrationSupport signUpPreRegistrationSupport;
    // 报名人按报名申请维度的只读查询、行级写、支付单构造下沉到支撑类（#4049 最后一环：
    // 让 SignUpRequestServiceImpl 不必再反向依赖本服务）
    @Autowired
    private SignUpUserQuerySupport signUpUserQuerySupport;
    @Autowired
    private SignUpUserWriteSupport signUpUserWriteSupport;
    @Autowired
    private SignUpActOrderSupport signUpActOrderSupport;
    @Autowired
    private ApplicationContext applicationContext;
    @Resource
    private SignUpFeeService signUpFeeService;
    @Autowired
    private OrganizationService organizationService;
    @Autowired
    private VoucherSpi voucherSpi;
    @Autowired
    private SignUpUserBasicService signUpUserBasicService;
    @Autowired
    private SignUpCertService signUpCertService;
    @Autowired
    private SignUpFormService signUpFormService;

    @Override
    public List<XhySignUpUser> getListByRequestId(Long requestId) {
        // 查询实现下沉到 SignUpUserQuerySupport（对外签名不变）
        return signUpUserQuerySupport.getListByRequestId(requestId);
    }

    @Override
    public void deleteByRequestId(XhySignUpRequest request) {
        // 写实现下沉到 SignUpUserWriteSupport（对外签名不变）
        signUpUserWriteSupport.deleteByRequestId(request);
    }

    @Override
    public void updateRegisterStatusByIds(List<Long> ids, Integer registerStatus) {
        if (ids.isEmpty()) {
            return;
        }
        ZPExample example = new ZPExample(XhySignUpUser.class);
        example.or().andIn("id", ids);
        XhySignUpUser record = new XhySignUpUser();
        record.setRegistrationStatus(registerStatus);
        signUpUserMapper.updateByExampleSelective(record, example);
        if (registerStatus == RegistrationStatusEnum.SUCCESS.getStatus()) {
            userAttendWriteService.syncRegistrationAttendsByIds(ids);
        }
        if (registerStatus == RegistrationStatusEnum.SUCCESS.getStatus() || registerStatus == RegistrationStatusEnum.SUCCESS_LIVE_PAY.getStatus()) {
            List<XhySignUpUser> successUsers = signUpUserMapper.selectByExample(example);
            Map<Long, List<XhySignUpUser>> usersBySignUp = successUsers.stream().filter(user -> user.getSuId() != null).collect(Collectors.groupingBy(XhySignUpUser::getSuId));
            Map<Long, XhySignUpInfo> signUpInfoMap = signUpInfoService.getByIds(new ArrayList<>(usersBySignUp.keySet()));
            // 批量状态入口可能跨多个报名事项，先批量取事项，再只为培训、考试发布事件。
            usersBySignUp.forEach((suId, users) -> publishTrainingStudentEvent(signUpInfoMap.get(suId), users));
        }
    }

    @Override
    public void deleteByIds(List<Long> ids, Long optUserId) {
        if (ids.isEmpty()) {
            return;
        }
        ZPExample example = new ZPExample(XhySignUpUser.class);
        example.and().andIn("id", ids);
        XhySignUpUser record = new XhySignUpUser();
        record.setUpdateTime(new Date());
        record.setDeleted(1);
        signUpUserMapper.updateByExampleSelective(record, example);
        List<XhySignUpUser> list = signUpUserBasicService.getByIds(ids);
        List<Long> requestIds = list.stream().map(XhySignUpUser::getRequestId).distinct().collect(Collectors.toList());
        Map<Long, List<XhySignUpUser>> requestMap = list.stream().collect(Collectors.groupingBy(XhySignUpUser::getRequestId));
        List<XhySignUpRequest> requests = signUpRequestService.getRequestByIds(requestIds);
        requests.forEach(e -> {
            e.setBuyNum(e.getBuyNum() - requestMap.getOrDefault(e.getId(), new ArrayList<>()).size());
        });
        signUpRequestService.batchUpdateRequest(requests);
        list.forEach(e -> {
            //移除考号，抽签号
            if (e.getDrawNo() > 0) {
                redisUtil.setRemove(Constants.ACTIVITY_DRAW + e.getSuId(), e.getDrawNo());
            }
            //恢复表单选项计数
            XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(e.getSuId());
            formService.recoverOptionCounter(signUpInfo.getShId(), Collections.singletonList(e.getId()), signUpInfo.getFormId());
        });
        //如使用了代金券 恢复代金券次数
        for (Map.Entry<Long, List<XhySignUpUser>> entry : requestMap.entrySet()) {
            Long requestId = entry.getKey();
            List<Long> signUserIds = entry.getValue().stream().map(XhySignUpUser::getId).collect(Collectors.toList());
            voucherSpi.recoverVoucherRecord(requestId, signUserIds, optUserId);
        }
        //删除报名同时清空会议排座座位（交给 activity 域处理）
        publishCanceledSceneEvent(list.get(0).getShId(), ids);
    }

    @Override
    public Map<String, Object> getGivenList(Integer shId, Long suId, Integer page, Integer size, Integer buyType, String keyword, Integer type) {
        PageHelper.startPage(page, size);
        List<RegistrationItem> givenList = signUpUserMapper.getGivenList(shId, suId, buyType, keyword, type);
        // 设置 渠道信息
        setDistributeInfo(shId, givenList);
        setFeeName(givenList);
        //企业码已报名人数
        givenList.forEach(e -> {
            // 非分销码设置
            if (CommonUtil.isBlank(e.getDisCompanyName())) {
                e.setRegisterCount(e.getBuyNum() - e.getAvailableNum());
            }
        });
        Integer givenBuyNum = signUpUserMapper.getGivenBuyNum(shId, suId, buyType, keyword, type);
        Map<String, Object> map = new HashMap<>();
        map.put("total", ((int) PageInfo.of(givenList).getTotal()));
        map.put("list", givenList);
        map.put("givenBuyNum", givenBuyNum);
        return map;
    }

    private void setFeeName(List<RegistrationItem> givenList) {
        List<Long> requestIds = givenList.stream().map(RegistrationItem::getRequestId).filter(e -> e != null && e > 0).distinct().collect(Collectors.toList());
        Map<Long, String> orderFeeMap = signUpRequestService.getFeeNamesByRequestIds(requestIds);
        givenList.forEach(e -> {
            e.setFeeName(orderFeeMap.get(e.getRequestId()));
        });
    }

    // 设置 渠道信息
    private void setDistributeInfo(Integer shId, List<RegistrationItem> givenList) {
        // 获取分销码已报名人次
        List<Long> disCodeIds = givenList.stream().filter(e -> CommonUtil.isNotBlank(e.getDisCompanyName())).map(RegistrationItem::getCodeId).distinct().collect(Collectors.toList());
        if (disCodeIds.isEmpty()) {
            return;
        }
        // 查询报名情况
        List<XhySignUpRequest> requests = signUpRequestService.getRequestByCodeIds(shId, disCodeIds);
        Map<Long, List<XhySignUpRequest>> codeIdMapNum = requests.stream().filter(e -> e.getCodeId() != null).collect(Collectors.groupingBy(XhySignUpRequest::getCodeId));
        // 设置分销码信息
        for (RegistrationItem eachItem : givenList) {
            if (CommonUtil.isNotBlank(eachItem.getDisCompanyName())) {
                // 分销渠道码信息设置
                eachItem.setPyId(-2);
                eachItem.setRequestId(null);
                eachItem.setJobName("分销单位");
                eachItem.setCompanyName(eachItem.getDisCompanyName());
                eachItem.setUsername("");
                eachItem.setMobile("");
                eachItem.setFeeName("不限");
                // 不限名额
                eachItem.setBuyNum(-1);
                // 处理渠道码报名人数
                List<XhySignUpRequest> requestNum = codeIdMapNum.getOrDefault(eachItem.getCodeId(), new ArrayList<>());
                eachItem.setRegisterCount(requestNum.size());
            }
        }
    }

    @Override
    public XhySignUpRequest multipartRegistration(List<XhySignUpUser> signUpUsers, Long userId, Long memberId, Boolean isLive, Long codeId, Integer codeNum, Long subjectId, Integer subjectType, Long shareUser, List<MultiFeeDto> multiFees, Integer selfRegister) {
        return multipartRegistration(signUpUsers, userId, memberId, isLive, codeId, codeNum, subjectId, subjectType, shareUser, multiFees, selfRegister, false);
    }

    private XhySignUpRequest multipartRegistration(List<XhySignUpUser> signUpUsers, Long userId, Long memberId, Boolean isLive, Long codeId, Integer codeNum, Long subjectId, Integer subjectType, Long shareUser, List<MultiFeeDto> multiFees, Integer selfRegister, boolean mmsSelfService) {
        // 报名只关联已有账号；新账号仍先独立创建，报名事实在后面的事务中保存。
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndType(subjectId, subjectType);
        AssertUtils.error(signUpInfo == null, "提交失败，未找到报名配置！");
        if (!Objects.equals(signUpInfo.getAuditStatus(), 1)) {
            throw new ValidateException("提交失败，活动审核中！");
        }
        // 根据 codeId 获取是否为分销码报名
        boolean isDisCode = getSignUpType(codeId);
        // 不是分销码 且 携带了 codeId 认为是企业码报名
        boolean isGivenCode = !isDisCode && codeId != null && codeId > 0;
        if (codeNum > 0) {
            AssertUtils.error(codeNum > 200, "企业码数量不能超过200！");
            AssertUtils.error(!Boolean.TRUE.equals(signUpInfo.getCanCodeBuy()), "当前报名未开启企业码购买！");
            // 分销码允许携带进入并购买企业码，仅拦截企业码换票与购买企业码混用。
            AssertUtils.error(isGivenCode, "购买企业码不能同时使用企业码报名！");
            AssertUtils.error(CollUtil.isNotEmpty(signUpUsers), "购买企业码/多人报名不能同时进行");
        }
        if (selfRegister != null) {
            AssertUtils.error(selfRegister != 0 && selfRegister != 1, "报名模式参数错误！");
            // 仅 MMS 入口按协会报名模式开关拦截；WX/mina 历史入口（含活动重新报名与非活动报名）保持原有兼容口径。
            // 企业码申领、企业码/分销码换票不套用人员报名模式开关。
            if (mmsSelfService && codeNum <= 0 && (codeId == null || codeId <= 0)) {
                if (selfRegister == 1) {
                    // can_self_register 仅活动配置存在且库默认值为 false，培训/考试/展会/继续教育不校验该开关。
                    AssertUtils.error(Objects.equals(signUpInfo.getType(), SignUpTypeEnum.ACTIVITY.getType()) && Boolean.FALSE.equals(signUpInfo.getCanSelfRegister()), "当前报名未开启本人报名！");
                } else {
                    // 直接单位报名走多人页但不受多人报名开关限制；单位报名配置和代表单位在 validDelegateCompany 中校验。
                    boolean directCompanyRegister = CollUtil.isNotEmpty(signUpUsers) && signUpUsers.stream().allMatch(this::isDirectCompanyRegister);
                    AssertUtils.error(Boolean.FALSE.equals(signUpInfo.getCanMultiRegister()) && !directCompanyRegister, "当前报名未开启多人报名！");
                }
            }
        }
        Set<Long> newlyCreatedUserIds = new HashSet<>();
        if (CollUtil.isNotEmpty(signUpUsers)) {
            signUpUsers.forEach(e -> {
                e.setId(SequenceUtils.getLongSequence());
                e.setShId(signUpInfo.getShId());
                e.setIsCompanyPre(false);
            });
            XhyUser loginUser = getUserInSh(userId, signUpInfo.getShId());
            if (Objects.equals(selfRegister, 1)) {
                AssertUtils.error(signUpUsers.size() != 1 || !Objects.equals(buildUserFormDto(signUpUsers.get(0)).getMobile(), loginUser.getMobile()), "本人报名只能提交登录人，手机号不可修改！");
            }
            if (signUpUsers.size() > 1) {
                validateDuplicateSignUpUsers(signUpUsers);
            }
            linkRegistrationUsers(signUpUsers, signUpInfo, newlyCreatedUserIds);
            if (mmsSelfService) {
                // 证书必须按最终报名账号逐人校验；MMS 新入口执行，旧 WX/旧 mina 保持原操作人口径。
                signUpUsers.forEach(signUpUser -> assertNeedCert(signUpInfo, signUpUser.getUserId(), signUpUser.getUsername()));
            }
        }
        //校验报名人员（事务外：全部只读，失败无需回滚写）
        validRegistration(isLive, signUpInfo, signUpUsers, userId, memberId, codeNum, subjectType, isGivenCode, mmsSelfService);
        //校验参会代表
        validDelegateCompany(signUpInfo, signUpUsers, userId);
        //校验代金券
        Map<Long, SignUpVoucherBo> voucherMap = validVoucher(signUpUsers, userId, signUpInfo, mmsSelfService);
        Boolean needAudit = signUpInfoService.getNeedAudit(signUpInfo.getId(), userId, isLive);
        // ===== 事务段：只包写（表单答案 / 报名请求 / 费用 / 报名人 / 代金券核销 / 企业码核销）=====
        return transactionTemplate.execute(status -> {
            if (CollUtil.isNotEmpty(signUpUsers)) {
                // 表单答案是报名核心数据，必须与报名写段同事务，否则会出现"报名成功但表单答案缺失"
                saveRegisterAnswer(signUpUsers, signUpInfo);
            }
            if (isGivenCode) {
                // 企业码报名必须提供报名人，防止空列表触发下标越界。
                AssertUtils.error(CollUtil.isEmpty(signUpUsers), "请填写报名人员信息！");
                return doRegisterWithCode(signUpUsers.get(0), codeId, signUpInfo, memberId);
            }
            //多人报名或者购买企业码
            int signUpNum = signUpUsers.size();
            AssertUtils.error(signUpNum > 0 && codeNum > 0, "购买企业码/多人报名不能同时进行");
            //如果是购买的企业码，添加一条报名提交记录即可
            if (codeNum > 0) {
                AssertUtils.error(multiFees == null, "请选择购买票种");
                validAddFeeRequired(signUpInfo, multiFees, null);
                return buyCompanyCode(signUpInfo, userId, memberId, codeId, codeNum, shareUser, multiFees, needAudit);
            }
            //添加报名提交记录（isLive 落库到 is_live：只有现场扫码提交的单才允许财务确认到账后自动签到）
            XhySignUpRequest request = signUpRequestService.signUp(signUpNum, userId, memberId, signUpInfo, needAudit, shareUser, false, codeId, isLive);
            // 显式多人流程即使仅一人也沿用多人优惠；旧端未传模式时仍按实际人数计价。
            saveSignUserFee(signUpInfo.getShId(), signUpInfo.getId(), signUpUsers, userId, memberId, Objects.equals(selfRegister, 0), newlyCreatedUserIds);
            boolean hasFee = signUpRequestService.saveRequestFee(request, signUpUsers);
            //记录费用信息
            for (XhySignUpUser signUpUser : signUpUsers) {
                if (userId.equals(signUpUser.getUserId())) {
                    signUpUser.setRegistrationId(-1L);
                    signUpUser.setMemberId(memberId);
                } else {
                    signUpUser.setRegistrationId(userId);
                }
                signUpUser.setSubjectId(signUpInfo.getSubjectId());
                signUpUser.setShId(signUpInfo.getShId());
                signUpUser.setSuId(signUpInfo.getId());
                doRegister(signUpUser, signUpInfo, needAudit, request.getId(), hasFee);
            }
            //扣减代金券次数
            voucherSpi.useVouchers(buildVoucherNumMap(signUpUsers));
            //增加代金券使用记录
            voucherSpi.addVoucherRecords(buildVoucherUses(signUpUsers), voucherMap, request.getId(), userId);
            if (needAudit) {
                // 需要审核：通知商会审核管理员查看（管理员查询、去重标记、短信发送全部在监听器里
                // 提交后异步执行；报名事务内只发一个事件，不再产生多次 Redis 往返）
                applicationContext.publishEvent(new AdminAuditSmsEvent(signUpInfo.getShId()));
            }
            request.setNextToPay(hasFee && (!signUpInfo.getPayAfterAudit() || !needAudit));
            return request;
        });
    }

    /**
     * 校验代金券是否合法
     * @return 代金券投影映射（voucherId -> 券信息）
     */
    private Map<Long, SignUpVoucherBo> validVoucher(List<XhySignUpUser> signUpUsers, Long loginUserId, XhySignUpInfo signUpInfo, boolean mmsSelfService) {
        //获取所有代金券信息
        List<Long> voucherIds = signUpUsers.stream().map(XhySignUpUser::getVoucherId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (CollUtil.isEmpty(voucherIds)) {
            return new HashMap<>();
        }
        //经 VoucherSpi 查询有效券（报名类型 -> 券类型下沉到实现侧，signup 不感知 VoucherTypeEnum）
        Map<Long, SignUpVoucherBo> voucherMap = voucherSpi.getUsefulVouchers(voucherIds, signUpInfo.getType(), signUpInfo.getSubjectId(), signUpInfo.getShId()).stream().collect(Collectors.toMap(SignUpVoucherBo::getId, e -> e));
        for (XhySignUpUser signUpUser : signUpUsers) {
            if (signUpUser.getVoucherId() == null) {
                continue;
            }
            SignUpVoucherBo voucher = voucherMap.get(signUpUser.getVoucherId());
            if (voucher == null) {
                throw new ValidateException("代金券已失效！请刷新页面后重试");
            }
            assertVoucherOwner(voucher, signUpUser, loginUserId, mmsSelfService);
        }
        //判断代金券数量是否足够
        Map<Long, Long> voucherNumMap = signUpUsers.stream().filter(e -> e.getVoucherId() != null).collect(Collectors.groupingBy(XhySignUpUser::getVoucherId, Collectors.counting()));
        for (Map.Entry<Long, Long> entry : voucherNumMap.entrySet()) {
            Long voucherId = entry.getKey();
            SignUpVoucherBo voucher = voucherMap.get(voucherId);
            Long needUsedNum = entry.getValue();
            if (voucher != null && (voucher.getQuantity() - voucher.getUsedQuantity()) < needUsedNum) {
                throw new ValidateException("代金券数量不足！请刷新页面后重试");
            }
        }
        return voucherMap;
    }

    /**
     * 个人券只核对自己；单位券只允许单位报名，且必须是本次所选单位的券。
     * MMS 入口额外校验当前登录人归属该单位（与 MmsVoucherController 选券范围一致）；
     * WX/mina 入口允许未绑定单位的员工使用所选单位代金券，不要求报名人属于该单位。
     */
    private void assertVoucherOwner(SignUpVoucherBo voucher, XhySignUpUser signUpUser, Long loginUserId, boolean mmsSelfService) {
        if (voucher.isPersonalVoucher()) {
            if (!ObjUtil.equals(voucher.getOwnerId(), loginUserId)) {
                throw new ValidateException("代金券与当前用户不匹配！请刷新页面后重试");
            }
            return;
        }
        if (!voucher.isCompanyVoucher()) {
            throw new ValidateException("代金券已失效！请刷新页面后重试");
        }
        boolean companyRegister = Boolean.TRUE.equals(signUpUser.getDirectCompanyRegister()) || Boolean.TRUE.equals(signUpUser.getIsCompanyPre());
        if (!companyRegister) {
            throw new ValidateException("单位代金券仅限单位报名使用！");
        }
        if (signUpUser.getCompanyId() == null || !signUpUser.getCompanyId().equals(voucher.getOwnerId())) {
            throw new ValidateException("代金券与报名单位不匹配！请刷新页面后重试");
        }
        if (mmsSelfService && !memberUserSpi.belongsToCompany(signUpUser.getShId(), loginUserId, voucher.getOwnerId())) {
            throw new ValidateException("当前用户无权使用该单位的代金券！");
        }
    }

    /**
     * 预报名入池时先占用单位券数量，避免多人同时选同一张券。
     */
    private void writeOffCompanyPreVoucher(XhySignUpUser signUpUser, Long operatorUserId, XhySignUpInfo signUpInfo, boolean mmsSelfService) {
        if (signUpUser.getVoucherId() == null) {
            return;
        }
        List<XhySignUpUser> signUpUsers = Collections.singletonList(signUpUser);
        Map<Long, SignUpVoucherBo> voucherMap = validVoucher(signUpUsers, operatorUserId, signUpInfo, mmsSelfService);
        List<SignUpVoucherUseBo> uses = buildVoucherUses(signUpUsers);
        if (CollUtil.isEmpty(uses)) {
            return;
        }
        voucherSpi.useVouchers(buildVoucherNumMap(signUpUsers));
        voucherSpi.addVoucherRecords(uses, voucherMap, null, operatorUserId);
    }

    /**
     * 修改预报名时按已占用的券记录比对：券、受益人都对上才不重复核销。
     * 换人后即使还是同一张券，也要先退再占，使用记录才能改到新报名人，否则原报名人的券一直占着。
     */
    private void adjustCompanyPreVoucher(XhySignUpUser signUpUser, List<VoucherRecordInfo> heldRecords, Long operatorUserId, XhySignUpInfo signUpInfo, boolean mmsSelfService) {
        if (CollUtil.isEmpty(heldRecords)) {
            writeOffCompanyPreVoucher(signUpUser, operatorUserId, signUpInfo, mmsSelfService);
            return;
        }
        // 历史脏数据可能对同一人留下多条占用，多出的一条也要一并退掉
        boolean needRewrite = heldRecords.size() > 1 || heldRecords.stream().anyMatch(record -> !Objects.equals(record.getVoucherId(), signUpUser.getVoucherId()) || !Objects.equals(record.getBeneficiaryUserId(), signUpUser.getUserId()));
        if (!needRewrite) {
            return;
        }
        voucherSpi.releaseVoucherBySignUsers(Collections.singletonList(signUpUser.getId()), operatorUserId);
        writeOffCompanyPreVoucher(signUpUser, operatorUserId, signUpInfo, mmsSelfService);
    }

    /**
     * 统计各代金券需要使用的数量（voucherId -> 使用张数）
     */
    private Map<Long, Long> buildVoucherNumMap(List<XhySignUpUser> signUpUsers) {
        return signUpUsers.stream().filter(e -> e.getVoucherId() != null).collect(Collectors.groupingBy(XhySignUpUser::getVoucherId, Collectors.counting()));
    }

    /**
     * 构造代金券使用记录参数（SPI 简化入参）。
     * 汇总原始应付金额（多票种 originalFee 求和）供实现侧计算抵扣金额。
     */
    private List<SignUpVoucherUseBo> buildVoucherUses(List<XhySignUpUser> signUpUsers) {
        return 
        //汇总原始应付金额（多票种 originalFee 求和）
        signUpUsers.stream().filter(e -> e.getVoucherId() != null && CollUtil.isNotEmpty(e.getMultiFees())).map(e -> {
            SignUpVoucherUseBo use = new SignUpVoucherUseBo();
            use.setSignUpUserId(e.getId());
            use.setVoucherId(e.getVoucherId());
            use.setBeneficiaryUserId(e.getUserId());
            use.setShId(e.getShId());
            BigDecimal originFee = e.getMultiFees().stream().map(MultiFeeDto::getOriginalFee).filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
            use.setOriginFee(originFee);
            return use;
        }).collect(Collectors.toList());
    }

    private void validDelegateCompany(XhySignUpInfo signUpInfo, List<XhySignUpUser> signUpUsers, Long loginUserId) {
        if (signUpInfo.getType() != 1) {
            return;
        }
        boolean hasDirectCompanyRegister = signUpUsers.stream().anyMatch(user -> Boolean.TRUE.equals(user.getDirectCompanyRegister()));
        if (hasDirectCompanyRegister) {
            validDirectCompanyRegister(signUpInfo, signUpUsers, loginUserId);
            return;
        }
        ActivitySignUpBo activity = activitySignUpReadSpi.getSignUpInfo(signUpInfo.getShId(), signUpInfo.getSubjectId());
        if (activity.getOrgId() == 0) {
            return;
        }
        Set<Long> companyIds = new HashSet<>();
        for (XhySignUpUser signUpUser : signUpUsers) {
            // 老“参会代表”迁到“投票人”口径：仅 company_delegate_sign_up=true 的人按 companyId 判重。
            if (Boolean.TRUE.equals(signUpUser.getCompanyDelegateSignUp()) && signUpUser.getCompanyId() != null && signUpUser.getCompanyId() > 0 && !companyIds.add(signUpUser.getCompanyId())) {
                throw new ValidateException("参会单位重复！");
            }
        }
        if (companyIds.isEmpty()) {
            return;
        }
        ZPExample example = new ZPExample(XhySignUpUser.class);
        example.or().andEqualTo("suId", signUpInfo.getId()).andEqualTo("deleted", 0).andIn("companyId", companyIds).andEqualTo("companyDelegateSignUp", true).andNotIn("registrationStatus", Arrays.asList(-2, 0));
        XhySignUpUser exist = signUpUserMapper.selectByExampleLimitOne(example);
        if (exist != null) {
            XhyCompany company = companyService.findById(exist.getCompanyId(), false);
            throw new ValidateException("单位：{}已有指定的参会代表！", company.getCompanyName());
        }
        //查询是否有单位不在组织架构中
        List<XhyMember> memberList = organizationService.getMemberList(signUpInfo.getShId(), activity.getOrgId());
        List<Long> orgCompanyIds = memberList.stream().map(XhyMember::getCompanyId).distinct().collect(Collectors.toList());
        for (Long companyId : companyIds) {
            if (!orgCompanyIds.contains(companyId)) {
                XhyCompany company = companyService.findById(companyId, false);
                throw new ValidateException("单位：{}不在参与范围内！", company.getCompanyName());
            }
        }
    }

    /**
     * 直接单位报名只能在“单位报名开启 + 审核关闭”时走正式提交，不能信任前端标记跳过待报名池。
     * 与 Mina #choseDirectCompany 及单位预报名一致，允许未绑定员工为所选商会企业批量报名，因此不校验 belongsToCompany；
     * 若指定投票人，则须校验证明该单位处于会员大会参与组织范围内且未重复指定。
     */
    private void validDirectCompanyRegister(XhySignUpInfo signUpInfo, List<XhySignUpUser> signUpUsers, Long loginUserId) {
        if (!Boolean.TRUE.equals(signUpInfo.getCanCompanyRegister())) {
            throw new ValidateException("未开启单位报名！");
        }
        if (!Boolean.FALSE.equals(signUpInfo.getCompanyAuditRequired())) {
            throw new ValidateException("单位报名审核开启，请走单位预报名！");
        }
        Long directCompanyId = null;
        for (XhySignUpUser signUpUser : signUpUsers) {
            if (!Boolean.TRUE.equals(signUpUser.getDirectCompanyRegister())) {
                throw new ValidateException("单位报名参数异常！");
            }
            if (signUpUser.getCompanyId() == null || signUpUser.getCompanyId() <= 0) {
                throw new ValidateException("请选择代表单位！");
            }
            if (directCompanyId == null) {
                directCompanyId = signUpUser.getCompanyId();
            } else if (!directCompanyId.equals(signUpUser.getCompanyId())) {
                throw new ValidateException("同一批单位报名必须选择同一个代表单位！");
            }
        }
        XhyCompany company = companyService.findById(directCompanyId, false);
        if (company == null || !Objects.equals(company.getShId(), signUpInfo.getShId())) {
            throw new ValidateException("代表单位不属于当前协会！");
        }
        long delegateCount = signUpUsers.stream().filter(user -> Boolean.TRUE.equals(user.getCompanyDelegateSignUp())).count();
        if (delegateCount > 1) {
            throw new ValidateException("同一批单位报名只能指定一个投票人！");
        }
        if (delegateCount == 1) {
            ActivitySignUpBo activity = activitySignUpReadSpi.getSignUpInfo(signUpInfo.getShId(), signUpInfo.getSubjectId());
            if (activity == null || activity.getOrgId() == 0) {
                throw new ValidateException("当前活动未开启会员大会，不能指定投票人！");
            }
            List<XhyMember> memberList = organizationService.getMemberList(signUpInfo.getShId(), activity.getOrgId());
            List<Long> orgCompanyIds = memberList.stream().map(XhyMember::getCompanyId).distinct().collect(Collectors.toList());
            if (!orgCompanyIds.contains(directCompanyId)) {
                throw new ValidateException("单位：{}不在参与范围内！", company.getCompanyName());
            }
            ZPExample example = new ZPExample(XhySignUpUser.class);
            example.or().andEqualTo("suId", signUpInfo.getId()).andEqualTo("companyId", directCompanyId).andEqualTo("companyDelegateSignUp", true).andEqualTo("deleted", 0).andNotIn("registrationStatus", Arrays.asList(-2, 0));
            XhySignUpUser exist = signUpUserMapper.selectByExampleLimitOne(example);
            if (exist != null) {
                throw new ValidateException("该单位已有代表报名");
            }
        }
    }

    /**
     * 购买企业码
     */
    private XhySignUpRequest buyCompanyCode(XhySignUpInfo signUpInfo, Long userId, Long memberId, Long codeId, Integer codeNum, Long shareUser, List<MultiFeeDto> multiFees, boolean needAudit) {
        // 企业码购买是线上行为，is_live 固定 false（财务确认到账不自动签到）
        XhySignUpRequest request = signUpRequestService.signUp(codeNum, userId, memberId, signUpInfo, needAudit, shareUser, true, codeId, false);
        //记录费用信息；仅当确实存在应付费用时才引导支付
        boolean hasFee = signUpRequestService.addRequestFee(request, multiFees);
        request.setNextToPay(hasFee && (!signUpInfo.getPayAfterAudit() || !needAudit));
        // 仅免费且免审企业码在提交事务后生成分享码；收费企业码必须待支付回调/对公确认到账后再发布生码事件。
        if (!hasFee && !needAudit && request.getCodeId() != null && request.getCodeId() > 0) {
            applicationContext.publishEvent(new SignUpQrCodeEvent(request.getCodeId(), signUpInfo.getSubjectId(), signUpInfo.getType()));
        }
        return request;
    }

    private void saveSignUserFee(Integer shId, Long suId, List<XhySignUpUser> signUpUsers, Long userId, Long memberId, boolean multiRegister, Set<Long> newlyCreatedUserIds) {
        signUpFeeService.getUserFee(shId, suId, signUpUsers, userId, memberId, multiRegister, newlyCreatedUserIds);
        for (XhySignUpUser signUpUser : signUpUsers) {
            saveSignFee(signUpUser);
        }
    }

    /**
     * 校验登录用户属于目标协会，复用多人报名和会员端导入的同一租户边界。
     */
    private XhyUser getUserInSh(Long userId, Integer shId) {
        XhyUser user = userService.getById(userId);
        AssertUtils.error(user == null || !Objects.equals(user.getShId(), shId), "未找到当前登录用户！");
        return user;
    }

    /**
     * 新端传 directCompanyRegister；旧 mina 不传该字段，用 delegateCompany/代表单位名识别，不能把普通员工 companyId 当成单位报名。
     */
    private boolean isDirectCompanyRegister(XhySignUpUser signUpUser) {
        return Boolean.TRUE.equals(signUpUser.getDirectCompanyRegister()) || (signUpUser.getDelegateCompany() != null && signUpUser.getDelegateCompany() > 0) || StringUtils.isNotBlank(signUpUser.getDelegateCompanyName());
    }

    /**
     * 报名只借用账号标识；代表单位和本次填写资料不能覆盖长期档案。
     */
    private List<XhyUser> linkRegistrationUsers(List<XhySignUpUser> signUpUsers, XhySignUpInfo info) {
        return linkRegistrationUsers(signUpUsers, info, null);
    }

    private List<XhyUser> linkRegistrationUsers(List<XhySignUpUser> signUpUsers, XhySignUpInfo info, Set<Long> newlyCreatedUserIds) {
        List<XhyUser> users = new ArrayList<>();
        // 字段收敛：代表单位统一落 companyId。老端/旧字段仍传 delegateCompany，这里先映射到 companyId，
        // 后续一律以 companyId 为单位口径；delegateCompany 仅作兼容读取，观察后随列一起退场。
        for (XhySignUpUser signUpUser : signUpUsers) {
            if (signUpUser.getCompanyId() == null && signUpUser.getDelegateCompany() != null && signUpUser.getDelegateCompany() > 0) {
                signUpUser.setCompanyId(signUpUser.getDelegateCompany());
            }
        }
        // 直接单位报名整批共用同一代表单位，预取一次代表单位名，供新建用户档案使用，避免循环内重复查公司。
        String directDelegateCompanyName = resolveDirectDelegateCompanyName(signUpUsers);
        // 已有账号的补空动作收集后批量处理，避免批量报名里逐用户 UPDATE xhy_user 拖长事务
        List<UserFormDto> fillMissingUserInfos = new ArrayList<>();
        for (XhySignUpUser signUpUser : signUpUsers) {
            signUpUser.setShId(info.getShId());
            signUpUser.setSuId(info.getId());
            UserFormDto submitted = buildUserFormDto(signUpUser);
            signUpUser.setUsername(submitted.getUsername());
            signUpUser.setMobile(submitted.getMobile());
            signUpUser.setIdCard(submitted.getIdCard());
            signUpUser.setCompanyName(submitted.getCompanyName());
            signUpUser.setCompanyJob(submitted.getCompanyJob());
            // 老版本小程序（未传 directCompanyRegister）仍按老语义：delegateCompany>0 即“单位代表/投票人”，
            // 新列默认 0 会让老端报的代表失去会员大会表决权，这里补记投票人标记。
            if (!Boolean.TRUE.equals(signUpUser.getDirectCompanyRegister()) && signUpUser.getDelegateCompany() != null && signUpUser.getDelegateCompany() > 0) {
                signUpUser.setCompanyDelegateSignUp(true);
            }
            XhyUser user = findSignUpUser(info.getShId(), signUpUser);
            if (user == null) {
                // 新建用户：同步全部个人信息字段（姓名/手机号/单位名称/职务及表单里配置的个人资料字段）。
                UserFormDto account = submitted;
                account.setShId(info.getShId());
                removeConflictingIdCard(account, null, info.getShId());
                // 直接单位报名：把账号档案的单位名称落到代表单位，insertUser 会同时把
                // xhy_user 列和用户池表单「单位名称」字段都写成代表单位。
                if (Boolean.TRUE.equals(signUpUser.getDirectCompanyRegister()) && directDelegateCompanyName != null) {
                    account.setCompanyName(directDelegateCompanyName);
                }
                // insertUser 直接返回创建后的账号（含 bindUserCompany 计算出的 companyId/authStatus），不再按 id 回查。
                // multipartRegistration 在事务外建账号：insertUser 单独提交后会清掉线程数据源标记，
                // 紧接着 getById 会走到从库，主从延迟时读到 null 并空指针。外层已有事务的调用方与 insertUser 同一事务，同样用返回值。
                user = userService.insertUser(info.getShId(), account);
                if (newlyCreatedUserIds != null) {
                    // 标记本次自动建档的账号，使活动单位报名保存与查无档案时的非认证员工计价保持一致。
                    newlyCreatedUserIds.add(user.getId());
                }
            } else {
                // 已有账号：本次填写只用来「补空」—— 个人信息里为空的字段才补，已有值一律不覆盖。
                // 报名可能一次带上很多与档案无关的填写，直接写会把会员长期维护的资料冲掉。
                // 身份证若已被别的账号占用，先摘掉再补，避免把别人的档案抢过来。
                removeConflictingIdCard(submitted, user.getId(), info.getShId());
                submitted.setUserId(user.getId());
                fillMissingUserInfos.add(submitted);
            }
            signUpUser.setUserId(user.getId());
            users.add(user);
        }
        userWriteService.fillMissingUserInfoBatch(info.getShId(), fillMissingUserInfos);
        validateDuplicateUserIds(signUpUsers);
        return users;
    }

    /**
     * 直接单位报名：取整批共用的代表单位名；无代表单位报名时返回 null。
     * 直接单位报名已由 validDirectCompanyRegister 保证同一批只能是同一个代表单位，这里取第一个即可。
     */
    private String resolveDirectDelegateCompanyName(List<XhySignUpUser> signUpUsers) {
        Long companyId = signUpUsers.stream().filter(user -> Boolean.TRUE.equals(user.getDirectCompanyRegister())).map(XhySignUpUser::getCompanyId).filter(id -> id != null && id > 0).findFirst().orElse(null);
        if (companyId == null) {
            return null;
        }
        // 以代表单位 id 回查正式单位名，保证与 xhy_company.company_name 完全一致，
        // 使 insertUser 的 bindUserCompany 能按名解析回同一个 companyId。
        XhyCompany company = companyService.findById(companyId, false);
        if (company == null || StringUtils.isBlank(company.getCompanyName())) {
            return null;
        }
        return company.getCompanyName();
    }

    /**
     * 有手机号时只按手机号识别账号；无手机号时兼容按身份证关联。
     */
    private XhyUser findSignUpUser(Integer shId, XhySignUpUser signUpUser) {
        if (StringUtils.isNotBlank(signUpUser.getMobile())) {
            return userService.getOneByMobileWithoutMemberInfo(shId, signUpUser.getMobile());
        }
        if (StringUtils.isNotBlank(signUpUser.getIdCard())) {
            return userService.getOneByIdCard(shId, signUpUser.getIdCard());
        }
        throw new ValidateException("手机号/身份证不能为空");
    }

    private UserFormDto buildUserFormDto(XhySignUpUser signUpUser) {
        UserFormDto userFormDto = new UserFormDto();
        BeanUtils.copyProperties(signUpUser, userFormDto);
        // 报名记录中的关联标识不能反向覆盖用户主体关系。
        userFormDto.setCompanyId(null);
        userFormDto.setMemberId(null);
        userFormDto.setAuthStatus(null);
        userFormDto.setContactTagId(null);
        if (signUpUser.getFormAnswers() != null && CollUtil.isNotEmpty(signUpUser.getFormAnswers().getAnswers())) {
            // 复用「用户资料编辑」同一套回填：按 fieldProperty 把报名表单里引用用户个人信息字段的答案全量回填。
            // 先按 fieldProperty 去重（保留第一条），兼容老表单/老版本小程序，避免 fillPropertyValues 内部
            // mapMergeThrow 因重复字段抛「字段重复」导致整单提交失败。
            List<FormFieldBo> dedupAnswers = signUpUser.getFormAnswers().getAnswers().stream().filter(Objects::nonNull).filter(field -> StringUtils.isNotBlank(field.getFieldProperty())).collect(Collectors.toMap(FormFieldBo::getFieldProperty, field -> field, (first, last) -> first, LinkedHashMap::new)).values().stream().collect(Collectors.toList());
            userFormDto.setFormAnswers(dedupAnswers);
            userFormDto.fillPropertyValues();
            // 报名表单答案只用于回填标量字段，不随 DTO 进入用户池表单，避免把报名自定义字段写进用户池。
            userFormDto.setFormAnswers(null);
        }
        trimUserFormDto(userFormDto);
        return userFormDto;
    }

    private void trimUserFormDto(UserFormDto userFormDto) {
        userFormDto.setUsername(StringUtils.trimToNull(userFormDto.getUsername()));
        userFormDto.setMobile(StringUtils.trimToNull(userFormDto.getMobile()));
        userFormDto.setCompanyName(StringUtils.trimToNull(userFormDto.getCompanyName()));
        userFormDto.setCompanyJob(StringUtils.trimToNull(userFormDto.getCompanyJob()));
        userFormDto.setGender(StringUtils.trimToNull(userFormDto.getGender()));
        userFormDto.setIdCard(StringUtils.trimToNull(userFormDto.getIdCard()));
        userFormDto.setOwnAvatar(StringUtils.trimToNull(userFormDto.getOwnAvatar()));
    }

    /**
     * 身份证被其他账号使用时仅跳过用户资料同步，报名答案仍保留原值。
     */
    private void removeConflictingIdCard(UserFormDto userFormDto, Long currentUserId, Integer shId) {
        if (StringUtils.isBlank(userFormDto.getIdCard())) {
            return;
        }
        XhyUser existIdCard = userService.getOneByIdCard(shId, userFormDto.getIdCard());
        if (existIdCard == null || Objects.equals(existIdCard.getId(), currentUserId)) {
            return;
        }
        userFormDto.setIdCard(null);
        if (CollUtil.isNotEmpty(userFormDto.getFormAnswers())) {
            userFormDto.setFormAnswers(userFormDto.getFormAnswers().stream().filter(field -> !Objects.equals(field.getFieldProperty(), StaticFieldPool.ID_CARD.getFieldProperty()) && !Objects.equals(field.getRefId(), StaticFieldPool.ID_CARD.getId()) && !Objects.equals(field.getId(), StaticFieldPool.ID_CARD.getId())).collect(Collectors.toList()));
        }
    }

    private void validateDuplicateSignUpUsers(List<XhySignUpUser> signUpUsers) {
        Set<String> mobiles = new HashSet<>();
        Set<String> idCards = new HashSet<>();
        for (XhySignUpUser signUpUser : signUpUsers) {
            UserFormDto submitted = buildUserFormDto(signUpUser);
            String mobile = submitted.getMobile();
            String idCard = submitted.getIdCard();
            if (mobile != null && !mobiles.add(mobile)) {
                throw new ValidateException("提交的信息中存在重复手机号/身份证：{}", mobile);
            }
            if (idCard != null && !idCards.add(idCard)) {
                throw new ValidateException("提交的信息中存在重复手机号/身份证：{}", idCard);
            }
        }
    }

    private void validateDuplicateUserIds(List<XhySignUpUser> signUpUsers) {
        signUpUsers.stream().collect(Collectors.groupingBy(XhySignUpUser::getUserId)).entrySet().stream().filter(e -> e.getValue().size() > 1).findAny().ifPresent(e -> {
            throw new ValidateException("提交的信息中存在重复手机号/身份证：{}", StringUtils.isNotBlank(e.getValue().get(0).getMobile()) ? e.getValue().get(0).getMobile() : e.getValue().get(0).getIdCard());
        });
    }

    /**
     * 根据 outTradeNo 获取是否为分销码报名
     */
    private boolean getSignUpType(Long codeId) {
        // 没携带 直接不是分销码报名
        if (codeId == null) {
            return false;
        }
        // 查询code对应的request 没有对应request 则是分销码
        try {
            XhySignUpCode code = signUpRequestService.getCodeById(codeId);
            if (code != null && CommonUtil.isNotBlank(code.getDisCompanyName())) {
                return true;
            }
        } catch (Exception e) {
            log.info(e.getMessage(), e);
        }
        return false;
    }

    @Override
    public void auditRequest(Long requestId, Integer auditStatus, String note, Long optUserId) {
        if (auditStatus == 0) {
            throw new ValidateException("审核状态值不合法！");
        }
        // 退款要调支付网关（外部 HTTP），按约定前置到事务外先执行：
        // 退款成功后才开事务写审核结果；退款失败直接抛异常中止，审核结果不落库（与改造前"事务回滚"的结果一致）。
        // 注意：本方法必须在「无事务上下文」中调用，否则退款会重新落回外层事务内；已核实 3 个入口均无 @Transactional。
        boolean wechatRefunded = refundBeforeAudit(requestId, auditStatus);
        // 事务内只做审核写库（含本地状态写），不再包含任何外部调用
        transactionTemplate.executeWithoutResult(status -> doAuditRequest(requestId, auditStatus, note, optUserId, wechatRefunded));
    }

    /**
     * 事务外：审核拒绝时的退款前置处理。
     * <p>
     * 微信支付退款需要发 HTTP 到支付网关，放在事务外先执行，避免数据库事务持有行锁等待第三方；
     * 退款失败直接抛出，由调用方重试（重试时 refund_status 已非 0，会自动跳过退款、直接完成审核写库）。
     *
     * @return true 表示已在事务外完成微信退款（事务段内需复刻原「退款分支直接 return」的语义）
     */
    private boolean refundBeforeAudit(Long requestId, Integer auditStatus) {
        // 只有审核拒绝才可能触发退款
        if (!Integer.valueOf(-1).equals(auditStatus)) {
            return false;
        }
        XhySignUpRequest request = signUpRequestService.getRequestById(requestId);
        if (request == null || request.getPyId() == null || request.getPyId() <= 0) {
            return false;
        }
        TkPayNotify notify = payNotifyService.getById(request.getPyId());
        // 与改造前同一判定条件：未进入退款流程 且 订单已支付
        if (notify == null || notify.getRefundStatus() != 0 || notify.getPayStatus() != 1) {
            return false;
        }
        // 非微信支付只在事务内标记「待退款」（本地写），这里不处理
        if (!notify.getPayType().equals(PayTypeEnum.MINA_PAY.getPayType())) {
            return false;
        }
        log.info("审核拒绝发起退款（事务外），requestId：{}，pyId：{}", requestId, request.getPyId());
        // 统一走 initiateOrderRefund：幂等（3/5 直接返回）+ supportRefund 校验，避免直连 autoRefund 绕过校验
        signUpPaySpi.initiateOrderRefund(request.getPyId());
        return true;
    }

    /**
     * 审核写库（事务内）：原 auditRequest 方法体，入口校验与退款外部调用已提到事务外。
     *
     * @param wechatRefunded 事务外是否已完成微信退款
     */
    private void doAuditRequest(Long requestId, Integer auditStatus, String note, Long optUserId, boolean wechatRefunded) {
        XhySignUpRequest request = signUpRequestService.getRequestById(requestId);
        request.setAuditStatus(auditStatus);
        request.setNote(note);
        Date now = new Date();
        request.setAuditTime(now);
        request.setUpdateTime(now);
        // 记录本次审核操作人
        request.setAuditUserId(optUserId);
        signUpRequestService.updateRequest(request);
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(request.getSuId());
        //判断报名是否有订单
        if (request.getPyId() > 0) {
            TkPayNotify notify = payNotifyService.getById(request.getPyId());
            //不是审核后缴费，并且不是现场支付，如果审核要通过，此时订单必须是已支付的状态
            if (!signUpInfo.getPayAfterAudit() && auditStatus == 1 && notify.getPayStatus() != 1 && !notify.getPayType().equals(PayTypeEnum.LIVE_PAY.getPayType())) {
                throw new ValidateException("报名所需支付金额尚未到账！");
            }
            // 退款分支：微信支付的退款已在事务外完成（wechatRefunded=true），非微信支付在这里标记「待退款」。
            // 两种情况都复刻改造前「退款分支直接 return」的语义：只写审核字段，不改报名人状态、不恢复表单计数。
            if (auditStatus == -1 && notify.getPayStatus() == 1 && (wechatRefunded || notify.getRefundStatus() == 0)) {
                if (!notify.getPayType().equals(PayTypeEnum.MINA_PAY.getPayType())) {
                    signUpPaySpi.markWaitRefund(request.getPyId());
                }
                return;
            }
        }
        //处理忽略状态
        if (auditStatus == SignUpAuditStatusEnum.IGNORE.getType()) {
            request.setAuditStatus(SignUpAuditStatusEnum.IGNORE.getType());
            signUpRequestService.updateRequest(request);
            return;
        }
        TkPayNotify notify = null;
        if (request.getPyId() > 0 && auditStatus == SignUpAuditStatusEnum.APPROVE.getType()) {
            notify = payNotifyService.getById(request.getPyId());
            checkPayStatus(notify);
        }
        //消息通知类型
        SystemMessageTypeEnum auditMessage;
        SystemMessageTypeEnum signUpMessage;
        if (signUpInfo.getType() == SignUpTypeEnum.ACTIVITY.getType()) {
            auditMessage = auditStatus == 1 ? ACTIVITY_AUDIT : ACTIVITY_AUDIT_FAIL;
            signUpMessage = ACTIVITY_OTHER_REGISTRATION;
        } else if (signUpInfo.getType() == SignUpTypeEnum.TRAINING.getType()) {
            auditMessage = auditStatus == 1 ? TRAINING_AUDIT : TRAINING_AUDIT_FAIL;
            signUpMessage = TRAINING_OTHER_REGISTRATION;
        } else if (signUpInfo.getType() == SignUpTypeEnum.EXHIBITION.getType()) {
            auditMessage = auditStatus == 1 ? EXHIBITION_AUDIT : EXHIBITION_AUDIT_FAIL;
            signUpMessage = TRAINING_OTHER_REGISTRATION;
        } else {
            auditMessage = auditStatus == 1 ? EXAMINATION_AUDIT : EXAMINATION_AUDIT_FAIL;
            signUpMessage = EXAMINATION_OTHER_REGISTRATION;
        }
        //审核通过
        if (auditStatus == 1) {
            //直接报名，修改报名状态，并且生成入场码
            boolean isCompanyCode = signUpRequestService.checkIsCompanyCode(request.getCodeId());
            // 分销码也需要走进这个分支
            if (request.getCodeId() == 0 || !isCompanyCode) {
                List<XhySignUpUser> userList = getListByRequestId(requestId);
                //判断是否需要缴费
                boolean needPay = (notify != null && notify.getPayStatus() != 1) || (notify == null && signUpFeeService.getSignUpFee(requestId).doubleValue() > 0);
                boolean livePay = notify != null && notify.getPayType() == 7;
                int registerStatus = livePay ? RegistrationStatusEnum.SUCCESS_LIVE_PAY.getStatus() : needPay ? RegistrationStatusEnum.AFTER_TO_PAY.getStatus() : RegistrationStatusEnum.SUCCESS.getStatus();
                userList.forEach(e -> {
                    e.setRegistrationStatus(registerStatus);
                    e.setExpireTime(signUpInfo.getValidDays() == -1 ? null : DateUtil.offsetDay(new Date(), signUpInfo.getValidDays()));
                    //报名审核备注 自动带入到报名人员的管理员备注字段
                    if (StrUtil.isBlank(e.getAdminNote()) && StrUtil.isNotBlank(note)) {
                        e.setAdminNote(note);
                    }
                });
                signUpUserBasicService.batchUpdate(userList);
                publishTrainingStudentEvent(signUpInfo, userList);
                if (Objects.equals(signUpInfo.getType(), SignUpTypeEnum.EXHIBITION.getType())) {
                    userList.forEach(this::ensureExhibitionCompany);
                }
                publishScanCodeEvents(userList);
                //通知被代报名人员
                for (XhySignUpUser signUpUser : userList) {
                    if (!signUpUser.getUserId().equals(request.getUserId())) {
                        applicationContext.publishEvent(new SignUpAgentSmsEvent(signUpUser.getId(), signUpMessage));
                    }
                }
                if (registerStatus == RegistrationStatusEnum.SUCCESS.getStatus()) {
                    userAttendWriteService.syncRegistrationAttends(userList);
                    userList.forEach(e -> addToCertAward(signUpInfo, e));
                    // 现场单审核通过且已经是已报名：提交后按整单补签（含提交人本人；本人报名单也签，
                    // 审核通过时人可能已离场）。待支付、现场缴费不在这里签。
                    if (Boolean.TRUE.equals(request.getIsLive())) {
                        applicationContext.publishEvent(new SignUpOfflinePayConfirmedEvent(request.getShId(), request.getId(), notify == null ? null : notify.getId(), optUserId, SignUpOfflinePayConfirmedEvent.SCENE_AUDIT));
                    }
                }
            } else {
                //购买企业码，此时需要生成小程序码
                applicationContext.publishEvent(new SignUpQrCodeEvent(request.getCodeId(), signUpInfo.getSubjectId(), signUpInfo.getType()));
            }
            signUpPaySpi.autoInvoice(notify == null ? null : notify.getId());
        } else {
            //审核拒绝/取消，直接报名的将报名人员报名状态置为取消
            boolean isCompanyCode = signUpRequestService.checkIsCompanyCode(request.getCodeId());
            // 分销码也需要走进这个分支
            if (request.getCodeId() == 0 || !isCompanyCode) {
                List<XhySignUpUser> userList = getListByRequestId(requestId);
                userList.forEach(e -> {
                    e.setRegistrationStatus(-2);
                    //报名审核备注 自动带入到报名人员的管理员备注字段
                    if (StrUtil.isBlank(e.getAdminNote()) && StrUtil.isNotBlank(note)) {
                        e.setAdminNote(note);
                    }
                });
                signUpUserBasicService.batchUpdate(userList);
                //恢复表单选项计数
                List<Long> signUserIds = userList.stream().map(XhySignUpUser::getId).collect(Collectors.toList());
                formService.recoverOptionCounter(signUpInfo.getShId(), signUserIds, signUpInfo.getFormId());
            }
        }
        // 通知报名人员查看审核结果：推送属外部副作用，改为发布领域事件，由 SignUpAsyncListener
        // 在事务提交后异步推送（失败只记日志、不影响审核结果，也不占用事务内连接/线程）。
        applicationContext.publishEvent(new SignUpAuditResultEvent(request.getShId(), request.getUserId(), signUpInfo.getSubjectId(), auditMessage, signUpInfo.getTitle(), auditStatus == 1 ? "已通过" : "未通过"));
    }

    private void checkPayStatus(TkPayNotify notify) {
        if (notify.getPayType().equals(PayTypeEnum.OFFLINE_PAY.getPayType())) {
            if (notify.getPayStatus() != 1) {
                throw new ValidateException("请先处理对公转账审核！");
            }
        }
    }

    @Override
    public RegistrationItem getRegistrationItem(Long requestId, Integer pageNum, Integer pageSize) {
        XhySignUpRequest signUpRequest = signUpRequestService.getRequestWithCode(requestId);
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(signUpRequest.getSuId());
        RegistrationItem item = new RegistrationItem();
        PageHelper.startPage(pageNum, pageSize);
        List<XhySignUpUser> userList = getListByRequestId(requestId);
        setMemberInfo(userList);
        item.setActivityUsers(userList);
        item.setTotal(((int) PageInfo.of(userList).getTotal()));
        item.setRegisterCount(item.getTotal());
        item.setFormId(signUpInfo.getFormId());
        item.setSubjectId(signUpInfo.getSubjectId());
        item.setCancelStatus(signUpRequest.getCancelStatus());
        item.setAuditStatus(signUpRequest.getAuditStatus());
        item.setQrCode(signUpRequest.getCode() != null ? signUpRequest.getCode().getQrUrl() : null);
        item.setBuyNum(signUpRequest.getBuyNum());
        return item;
    }

    /**
     * 根据分销码获取报名请求详情
     *
     * @param codeId   分销码id
     * @param pageNum  页码
     * @param pageSize 页面大小
     */
    @Override
    public RegistrationItem getSignUpDetailByDisCodeId(Long codeId, Integer pageNum, Integer pageSize) {
        RegistrationItem item = new RegistrationItem();
        // 查询该分销码信息
        XhySignUpCode disCode = signUpRequestService.getCodeById(codeId);
        if (disCode == null) {
            throw new ValidateException("分销码异常!");
        }
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(disCode.getSuId());
        if (signUpInfo == null) {
            throw new ValidateException("活动报名信息异常!");
        }
        item.setDisCompanyName(disCode.getDisCompanyName());
        item.setQrCode(disCode.getQrUrl());
        // 设置分销码信息
        item.setSubjectId(signUpInfo.getSubjectId());
        item.setFormId(signUpInfo.getFormId());
        PageHelper.startPage(pageNum, pageSize);
        // 查询用该码报名的用户
        List<XhySignUpUser> userList = signUpUserMapper.getSignUpDetailByDisCodeId(codeId);
        if (userList.isEmpty()) {
            item.setActivityUsers(userList);
            item.setTotal(0);
            item.setRegisterCount(0);
            return item;
        }
        // 设置用户信息
        setMemberInfo(userList);
        item.setActivityUsers(userList);
        item.setTotal(((int) PageInfo.of(userList).getTotal()));
        item.setRegisterCount(userList.size());
        return item;
    }

    @Override
    public void setMemberInfo(List<XhySignUpUser> list) {
        setMemberInfo(list, true);
    }

    private void setMemberInfo(List<XhySignUpUser> list, boolean withTagInfo) {
        if (list.isEmpty()) {
            return;
        }
        List<Long> userIds = list.stream().map(XhySignUpUser::getUserId).filter(e -> e != null && e > 0).collect(Collectors.toList());
        Map<Long, XhyUser> userMap = memberUserService.getByIdsWithMemberInfo(userIds);
        list.forEach(e -> {
            XhyUser user = userMap.getOrDefault(e.getUserId(), new XhyUser());
            e.setMemberType(user.getMemberType());
            e.setUserType(user.getUserType());
            e.setIsMember(user.getMemberId() != null && user.getMemberId() > 0 ? 1 : 0);
        });
        if (withTagInfo) {
            activityTagReadSpi.setTagInfo(list);
        }
    }

    @Override
    public void deleteSignRequest(Long requestId) {
        XhySignUpRequest request = new XhySignUpRequest();
        request.setId(requestId);
        request.setDeleted(true);
        signUpRequestService.updateRequest(request);
        List<XhySignUpUser> userList = getListByRequestId(requestId);
        //移除缓存中的已抽签号
        for (XhySignUpUser signUpUser : userList) {
            if (signUpUser.getDrawNo() > 0) {
                redisUtil.setRemove(Constants.ACTIVITY_DRAW + signUpUser.getSuId(), signUpUser.getDrawNo());
            }
        }
        deleteByRequestId(request);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchSignUpByAdmin(SignUpByAdminVo signUpByAdminVo) {
        Integer shId = signUpByAdminVo.getShId();
        List<XhySignUpUser> impList = signUpByAdminVo.getSignUpUserList();
        if (CollUtil.isEmpty(impList)) {
            throw new ValidateException("请传入报名人员信息！");
        }
        //校验手机号
        impList.forEach(e -> {
            // 设置统一的管理员备注
            e.setAdminNote(signUpByAdminVo.getAdminNote());
        });
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(signUpByAdminVo.getSuId());
        if (signUpInfo == null) {
            throw new ValidateException("请先选择需要代报名的事项！");
        }
        AssertUtils.error(!Objects.equals(shId, signUpInfo.getShId()), "报名配置不属于当前协会！");
        List<XhyUser> users = linkRegistrationUsers(impList, signUpInfo);
        Map<Long, XhyUser> userMap = users.stream().collect(Collectors.toMap(XhyUser::getId, e -> e, (o1, o2) -> o1));
        //考级和棋类赛事需要设置证书等级
        Integer activityType = null;
        Integer branchId = 0;
        if (signUpInfo.getType() == 1) {
            ActivitySignUpBo activity = activitySignUpReadSpi.getSignUpInfo(signUpInfo.getShId(), signUpInfo.getSubjectId());
            activityType = activity.getActivityType();
            branchId = activity.getBranchId();
        }
        //计算报名费用
        signUpFeeService.getUserFee(shId, signUpByAdminVo.getSuId(), impList, null, null);
        //比较前后端的总金额，如果不一致说明改过价，改价之后
        BigDecimal totalFee = impList.stream().map(XhySignUpUser::getCost).reduce(BigDecimal::add).orElse(BigDecimal.ZERO);
        //只有合并订单才能改价
        if (signUpByAdminVo.getMergeOrder() && totalFee.compareTo(signUpByAdminVo.getCost()) != 0) {
            int size = impList.size();
            impList.forEach(e -> e.setCost(signUpByAdminVo.getCost().divide(new BigDecimal(size), 2, RoundingMode.HALF_UP)));
        }
        // 协会级开关（超管「客户详情-其他设置」）：代报名勾了「已付款」且订单有金额时必须带支付凭证，
        // 否则订单会被置成「已到账且无凭证」。0 元（免费）代报名不要求凭证，与 0 元单自动已支付的口径一致。
        if (Boolean.TRUE.equals(signUpByAdminVo.getHasPayed()) && totalFee.compareTo(BigDecimal.ZERO) > 0 && StrUtil.isBlank(signUpByAdminVo.getPayTicket())) {
            XhyGlobalConfig payTicketConfig = chamberConfigService.getGlobalConfig(shId);
            AssertUtils.error(payTicketConfig != null && Boolean.TRUE.equals(payTicketConfig.getAdminPayTicketMust()), "请先上传支付凭证");
        }
        Date now = new Date();
        Integer finalActivityType = activityType;
        impList.forEach(e -> {
            e.setTagIds(signUpByAdminVo.getTagIds());
            e.setGroupId(signUpByAdminVo.getGroupId());
            e.setRegistrationId(0L);
            e.setSubjectId(signUpInfo.getSubjectId());
            e.setRegistrationTime(now);
            e.setSuId(signUpInfo.getId());
            e.setRegistrationStatus(e.getCost().doubleValue() > 0 && !signUpByAdminVo.getHasPayed() ? 3 : 1);
            if (signUpInfo.getValidDays() > 0) {
                e.setExpireTime(DateUtil.offsetDay(now, signUpInfo.getValidDays()));
            }
            //考级和棋类赛事需要设置证书等级
            if (finalActivityType != null && signUpInfo.getCertId() != null && (finalActivityType == 2 || finalActivityType == 5)) {
                CertLevelInfo certLevelInfo = memberCertService.getCertLevelInfo(signUpInfo.getShId(), signUpInfo.getCertId(), e.getIdCard());
                e.setCertLevel(certLevelInfo.getCertLevel());
            }
        });
        //对已报名的人员进行处理（培训过期记录不再算「已有报名」，可重新代报名；其他报名类型不过滤）
        List<XhySignUpUser> effectiveUsers = getEffectiveUser(shId, signUpInfo.getId(), signUpInfo.getType());
        Map<Long, XhySignUpUser> existMap = effectiveUsers.stream().filter(e -> e.getUserId() != null).collect(Collectors.toMap(XhySignUpUser::getUserId, e -> e, (a, b) -> a));
        List<Long> existReqIds = effectiveUsers.stream().map(XhySignUpUser::getRequestId).distinct().collect(Collectors.toList());
        Map<Long, XhySignUpRequest> existReqMap = signUpRequestService.getRequestMapByIds(existReqIds);
        //如果合并订单，此次提交的报名人员必须是未报名状态
        if (signUpByAdminVo.getMergeOrder() && impList.size() > 1) {
            impList.stream().filter(e -> existMap.containsKey(e.getUserId())).findAny().ifPresent(e -> {
                throw new ValidateException("提交人员中{}已有报名信息，无法合并订单！", e.getUsername());
            });
            doMergeOrder(signUpByAdminVo, signUpInfo, userMap);
            return;
        }
        //订单信息
        List<Integer> payIds = existReqMap.values().stream().map(XhySignUpRequest::getPyId).filter(e -> e != null && e > 0).collect(Collectors.toList());
        Map<Integer, TkPayNotify> notifyMap = payNotifyService.getByIds(payIds);
        //查询已有的报名记录，如果有付了钱的，不让覆盖
        impList.stream().filter(e -> existMap.containsKey(e.getUserId())).findAny().ifPresent(e -> {
            XhySignUpUser signUpUser = existMap.get(e.getUserId());
            XhySignUpRequest request = existReqMap.get(signUpUser.getRequestId());
            if (request != null && request.getBuyNum() > 1) {
                throw new ValidateException("导入失败，提交人员中{}已属于另外一条多人报名订单！", e.getUsername());
            }
            if (signUpByAdminVo.getRecoverExist() && request != null && notifyMap.containsKey(request.getPyId())) {
                TkPayNotify payNotify = notifyMap.get(request.getPyId());
                if (payNotify.getPayStatus() == 1) {
                    throw new ValidateException("提交失败，提交人员中{}已支付报名费用！", e.getUsername());
                }
            }
        });
        Set<Long> existIds = new HashSet<>();
        existReqIds = new ArrayList<>();
        Set<Integer> existPayIds = new HashSet<>();
        //修改（新增）报名请求和报名人员
        upsertRequestAndUser(signUpByAdminVo, impList, signUpInfo, existMap, existReqMap, existIds, existPayIds, existReqIds);
        //保存表单：导入补充场景下空答案不覆盖已有人员已有值
        saveRegisterAnswer(impList, signUpInfo, true);
        signUpFormService.refreshRegistrationProfiles(signUpInfo, impList);
        //如果不覆盖已报名人员信息，需要过滤已报名人员，不进行后续处理
        if (!signUpByAdminVo.getRecoverExist()) {
            impList = impList.stream().filter(e -> !existIds.contains(e.getId())).collect(Collectors.toList());
        }
        if (signUpInfo.getType() == 1) {
            //活动标签
            delTags(signUpByAdminVo, shId, impList);
        }
        //如果选择覆盖，删除已有的费用信息
        if (signUpByAdminVo.getRecoverExist()) {
            deleteSignFees(existIds, existPayIds, existReqIds);
        }
        //生成入场码
        publishScanCodeEvents(impList);
        //购买费用
        addSignUserFee(signUpByAdminVo, impList, now);
        //处理活动环节、活动身份
        upsertAgendaInfoAndTagInfo(signUpByAdminVo, signUpInfo, impList);
        //订单
        Integer finalBranchId = branchId;
        List<TkPayNotifyBo> payNotifies = impList.stream().filter(e -> e.getCost() != null && e.getCost().compareTo(BigDecimal.ZERO) > 0).map(e -> genActOrder(e, signUpInfo.getType(), signUpByAdminVo, finalBranchId)).collect(Collectors.toList());
        payNotifies = signUpPaySpi.batchInsertOrders(payNotifies);
        if (signUpByAdminVo.getInvoiceRecord() != null) {
            signUpPaySpi.batchCreateInvoices(payNotifies, signUpByAdminVo.getInvoiceRecord());
        }
        Map<Long, Long> userRequestMap = impList.stream().filter(e -> e.getCost() != null && e.getCost().compareTo(BigDecimal.ZERO) > 0).collect(Collectors.toMap(XhySignUpUser::getUserId, XhySignUpUser::getRequestId));
        List<XhySignUpRequest> requestList = new ArrayList<>();
        for (TkPayNotifyBo notify : payNotifies) {
            XhySignUpRequest request = new XhySignUpRequest();
            request.setId(userRequestMap.get(notify.getUserId()));
            request.setPyId(notify.getId());
            request.setBuyNum(1);
            requestList.add(request);
        }
        signUpRequestService.batchUpdateRequest(requestList);
        //如果不覆盖，跳过已有的订单
        if (!signUpByAdminVo.getRecoverExist()) {
            requestList = requestList.stream().filter(e -> !existPayIds.contains(e.getPyId())).collect(Collectors.toList());
        }
        //子订单
        addSubOrder(signUpByAdminVo, now, requestList);
        //发布用户参与事件
        List<XhySignUpUser> userList = impList.stream().filter(e -> e.getRegistrationStatus() == 1).collect(Collectors.toList());
        // 后台代报名成功人员进入培训/考试学员表，待支付人员由 helper 的状态过滤排除。
        publishTrainingStudentEvent(signUpInfo, userList);
        userAttendWriteService.syncRegistrationAttends(userList);
        userList.forEach(user -> signUpCertService.addToCertAward(signUpInfo, user));
        //发消息通知
        sendMsg(signUpByAdminVo, signUpInfo, impList, userMap);
    }

    private void sendMsg(SignUpByAdminVo signUpByAdminVo, XhySignUpInfo signUpInfo, List<XhySignUpUser> impList, Map<Long, XhyUser> userMap) {
        if (!Boolean.FALSE.equals(signUpByAdminVo.getNotifyAttendees())) {
            try {
                SystemMessageTypeEnum messageTypeEnum = getAdminRegisterMsgByOrderType(signUpInfo.getType());
                VarReplaceBo replaceBo = VarReplaceBo.builder().activityName(signUpInfo.getTitle()).content(messageTypeEnum.getSmsContent()).build();
                List<XhyUserMessage> messageList = impList.stream().map(e -> {
                    XhyUserMessage message = new XhyUserMessage();
                    message.setShId(signUpInfo.getShId());
                    message.setUserId(e.getUserId());
                    message.setLinkId(signUpInfo.getSubjectId());
                    message.setTitle(messageTypeEnum.getTitle());
                    message.setType(messageTypeEnum.getType());
                    message.setSmsContent(replaceBo.formatContent());
                    return message;
                }).collect(Collectors.toList());
                if (!messageList.isEmpty()) {
                    // 推送属外部副作用：改为发布领域事件，由 SignUpAsyncListener 在事务提交后异步批量推送
                    // （失败只记日志、不影响代报名结果；消息体已在提交前组装好随事件传递，异步线程无需再查库）。
                    applicationContext.publishEvent(new SignUpAdminBatchPushEvent(signUpInfo.getShId(), messageTypeEnum.getType(), messageList, userMap));
                }
            } catch (Exception e) {
                log.error("=====代报名发送消息失败，suId：{}", signUpInfo.getId());
            }
        }
    }

    private void addSubOrder(SignUpByAdminVo signUpByAdminVo, Date now, List<XhySignUpRequest> requestList) {
        Map<Long, List<XhySignUpUser>> reqUserMap = signUpByAdminVo.getSignUpUserList().stream().collect(Collectors.groupingBy(XhySignUpUser::getRequestId));
        for (XhySignUpRequest request : requestList) {
            List<XhySignUpUser> signUpUserList = reqUserMap.getOrDefault(request.getId(), new ArrayList<>());
            Map<Long, List<MultiFeeDto>> feeMap = signUpUserList.stream().flatMap(e -> e.getMultiFees().stream()).collect(Collectors.groupingBy(MultiFeeDto::getFeeId));
            List<XhySignRequestFee> requestFeeList = feeMap.entrySet().stream().map(e -> {
                BigDecimal totalFee = e.getValue().stream().map(f -> f.getChangeFee().multiply(BigDecimal.valueOf(f.getBuyNum()))).reduce(BigDecimal::add).orElse(BigDecimal.ZERO);
                Integer buyNum = e.getValue().stream().map(MultiFeeDto::getBuyNum).reduce(Integer::sum).orElse(0);
                XhySignRequestFee subOrder = new XhySignRequestFee();
                subOrder.setRequestId(request.getId());
                subOrder.setShId(signUpByAdminVo.getShId());
                subOrder.setId(SequenceUtils.getLongSequence());
                subOrder.setFeeId(e.getKey());
                subOrder.setBuyNum(buyNum);
                subOrder.setTotalFee(totalFee);
                subOrder.setDiscountSource(getDiscountSource(e.getValue()));
                subOrder.setCreateTime(now);
                subOrder.setUpdateTime(now);
                return subOrder;
            }).collect(Collectors.toList());
            signUpRequestService.batchInsertRequestFee(requestFeeList);
        }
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
        // 任职折扣：同一订单里可能有会员折/任职折混排，先于 none 判定，避免整单来源被判成无折扣
        if (multiFees.stream().map(MultiFeeDto::getDiscountSource).anyMatch(DISCOUNT_SOURCE_OFFER::equals)) {
            return DISCOUNT_SOURCE_OFFER;
        }
        if (multiFees.stream().map(MultiFeeDto::getDiscountSource).anyMatch(DISCOUNT_SOURCE_NONE::equals)) {
            return DISCOUNT_SOURCE_NONE;
        }
        return multiFees.stream().map(MultiFeeDto::getDiscountSource).filter(StringUtils::isNotBlank).findFirst().orElse(null);
    }

    private void addSignUserFee(SignUpByAdminVo signUpByAdminVo, List<XhySignUpUser> impList, Date now) {
        List<XhySignUserFee> userFeeList = impList.stream().flatMap(e -> e.getMultiFees().stream().filter(f -> f.getFeeId() != null).map(f -> {
            XhySignUserFee signUserFee = new XhySignUserFee();
            signUserFee.setSignUserId(e.getId());
            signUserFee.setBuyNum(f.getBuyNum());
            signUserFee.setFeeId(f.getFeeId());
            signUserFee.setChangeFee(f.getChangeFee());
            signUserFee.setOriginalFee(f.getChangeFee());
            signUserFee.setShId(signUpByAdminVo.getShId());
            signUserFee.setCreateTime(now);
            signUserFee.setId(SequenceUtils.getLongSequence());
            signUserFee.setUpdateTime(now);
            return signUserFee;
        })).collect(Collectors.toList());
        if (!userFeeList.isEmpty()) {
            signUserFeeMapper.batchInsertSelectiveWithoutGeneratedKeys(userFeeList);
        }
    }

    private void doMergeOrder(SignUpByAdminVo vo, XhySignUpInfo signUpInfo, Map<Long, XhyUser> userMap) {
        //保存订单
        Integer branchId = 0;
        if (signUpInfo.getType() == 1) {
            ActivitySignUpBo activity = activitySignUpReadSpi.getSignUpInfo(signUpInfo.getShId(), signUpInfo.getSubjectId());
            branchId = activity.getBranchId();
        }
        List<XhySignUpUser> signUpUserList = vo.getSignUpUserList();
        TkPayNotifyBo order = genActOrder(signUpUserList.get(0), signUpInfo.getType(), vo, branchId);
        order.setTotalFee(vo.getCost());
        BigDecimal orderFee = vo.getSignUpUserList().stream().map(XhySignUpUser::getCost).reduce(BigDecimal::add).orElse(BigDecimal.ZERO);
        order.setOrderFee(orderFee);
        signUpPaySpi.saveOrder(order);
        //保存报名请求
        XhySignUpRequest request = new XhySignUpRequest();
        request.setSuId(signUpInfo.getId());
        request.setId(SequenceUtils.getLongSequence());
        request.setAuditStatus(SignUpAuditStatusEnum.APPROVE.getType());
        request.setMemberId(-1L);
        request.setPyId(order.getId());
        request.setBuyNum(signUpUserList.size());
        request.setUserId(signUpUserList.get(0).getUserId());
        request.setShId(vo.getShId());
        request.setCreateTime(new Date());
        request.setUpdateTime(new Date());
        signUpRequestService.batchInsert(Collections.singletonList(request));
        //设置考号
        //需要写入的报名人员
        signUpUserList.forEach(e -> {
            e.setId(SequenceUtils.getLongSequence());
            e.setRequestId(request.getId());
        });
        signUpUserBasicService.batchInsert(signUpUserList);
        //保存报名表单
        saveRegisterAnswer(signUpUserList, signUpInfo);
        if (signUpInfo.getType() == 1) {
            delTags(vo, vo.getShId(), signUpUserList);
        }
        //生成入场码
        publishScanCodeEvents(signUpUserList);
        //购买费用
        addSignUserFee(vo, signUpUserList, new Date());
        //处理活动环节、活动身份
        upsertAgendaInfoAndTagInfo(vo, signUpInfo, signUpUserList);
        //发票
        if (vo.getInvoiceRecord() != null) {
            signUpPaySpi.createInvoice(order, vo.getInvoiceRecord());
        }
        addSubOrder(vo, new Date(), Collections.singletonList(request));
        //发消息通知
        sendMsg(vo, signUpInfo, signUpUserList, userMap);
        //发布用户参与事件
        List<XhySignUpUser> userList = signUpUserList.stream().filter(e -> e.getRegistrationStatus() == 1).collect(Collectors.toList());
        // 合并订单同样是后台代报名成功路径，必须补齐学员冗余记录。
        publishTrainingStudentEvent(signUpInfo, userList);
        userAttendWriteService.syncRegistrationAttends(userList);
        userList.forEach(user -> signUpCertService.addToCertAward(signUpInfo, user));
    }

    private void upsertAgendaInfoAndTagInfo(SignUpByAdminVo vo, XhySignUpInfo signUpInfo, List<XhySignUpUser> signUpUserList) {
        //活动环节
        List<Long> agendaIds = vo.getAgendaIds();
        signUpUserList.forEach(e -> e.setAgendaIds(agendaIds));
        //活动议程/标签联动交给 activity 域处理
        publishSignedUpSceneEvent(signUpInfo, signUpUserList);
        //更新活动身份
        signUpUserBasicService.batchUpdate(signUpUserList);
    }

    /**
     * 发布「报名成功」场景联动事件（加议程/标签交给 activity 域）
     */
    private void publishSignedUpSceneEvent(XhySignUpInfo signUpInfo, List<XhySignUpUser> signUpUsers) {
        List<SignUpSceneUserBo> users = signUpUsers.stream().map(e -> {
            SignUpSceneUserBo bo = new SignUpSceneUserBo();
            bo.setSignUserId(e.getId());
            bo.setUserId(e.getUserId());
            bo.setSuId(signUpInfo.getId());
            bo.setShId(e.getShId());
            bo.setAgendaIds(e.getAgendaIds());
            bo.setTagIds(e.getTagIds());
            return bo;
        }).collect(Collectors.toList());
        applicationContext.publishEvent(new SignUpSceneEvent(SignUpSceneOperateEnum.SIGNED_UP, signUpInfo.getShId(), signUpInfo.getSubjectId(), signUpInfo.getType(), users, null));
    }

    /**
     * 培训、考试报名首次成功后发布学员事件；待支付、待审核和取消状态不能进入名单。
     */
    private void publishTrainingStudentEvent(XhySignUpInfo signUpInfo, List<XhySignUpUser> signUpUsers) {
        if (signUpInfo == null || CollUtil.isEmpty(signUpUsers) || (!Objects.equals(signUpInfo.getType(), SignUpTypeEnum.TRAINING.getType()) && !Objects.equals(signUpInfo.getType(), SignUpTypeEnum.EXAM.getType()))) {
            return;
        }
        List<Long> userIds = signUpUsers.stream().filter(user -> Objects.equals(user.getRegistrationStatus(), RegistrationStatusEnum.SUCCESS.getStatus()) || Objects.equals(user.getRegistrationStatus(), RegistrationStatusEnum.SUCCESS_LIVE_PAY.getStatus())).map(XhySignUpUser::getUserId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (userIds.isEmpty()) {
            return;
        }
        // 培训域在当前事务提交后幂等写学员表，报名域只发布业务事实。
        applicationContext.publishEvent(TrainingStudentChangedEvent.registrationSucceeded(signUpInfo.getShId(), userIds, signUpInfo.getType()));
    }

    /**
     * 发布「取消报名」场景联动事件（清座位/删资源交给 activity 域）
     */
    private void publishCanceledSceneEvent(Integer shId, List<Long> signUpUserIds) {
        List<SignUpSceneUserBo> users = signUpUserIds.stream().map(id -> {
            SignUpSceneUserBo bo = new SignUpSceneUserBo();
            bo.setSignUserId(id);
            bo.setShId(shId);
            return bo;
        }).collect(Collectors.toList());
        applicationContext.publishEvent(new SignUpSceneEvent(SignUpSceneOperateEnum.CANCELED, shId, null, null, users, null));
    }

    /**
     * 发布「删除报名」场景联动事件（清座位交给 activity、删考试记录交给 examination）
     */
    private void publishDeletedSceneEvent(XhySignUpInfo signUpInfo, XhySignUpUser signUpUser, Long userId) {
        SignUpSceneUserBo bo = new SignUpSceneUserBo();
        bo.setSignUserId(signUpUser.getId());
        bo.setUserId(signUpUser.getUserId());
        bo.setSuId(signUpUser.getSuId());
        bo.setShId(signUpUser.getShId());
        applicationContext.publishEvent(new SignUpSceneEvent(SignUpSceneOperateEnum.DELETED, signUpInfo.getShId(), signUpInfo.getSubjectId(), signUpInfo.getType(), Collections.singletonList(bo), userId));
    }

    /**
     * 发布「生成签到码」事件（批量），监听器事务提交后异步生成二维码并回写。
     * <p>
     * 按批投递而不是逐人投递：一次批量审核/代报名/导入可能上千人，逐人投递会在瞬间往异步池灌入与人数同量级的任务
     * （默认异步池队列只有 500），导致尾部任务排队上百秒、超出容量的任务被拒绝，拒绝异常还会抛回已提交的业务接口。
     * 改为每 {@link #SCAN_CODE_BATCH_SIZE} 人一个任务后，任务数降为「人数 / 批大小」。
     */
    private void publishScanCodeEvents(List<XhySignUpUser> signUpUsers) {
        if (CollUtil.isEmpty(signUpUsers)) {
            return;
        }
        List<Long> signUpUserIds = signUpUsers.stream().map(XhySignUpUser::getId).filter(Objects::nonNull).collect(Collectors.toList());
        for (List<Long> batchIds : CollUtil.split(signUpUserIds, SCAN_CODE_BATCH_SIZE)) {
            applicationContext.publishEvent(new ActivityUserScanCodeBatchEvent(batchIds));
        }
    }

    private void upsertRequestAndUser(SignUpByAdminVo signUpByAdminVo, List<XhySignUpUser> impList, XhySignUpInfo signUpInfo, Map<Long, XhySignUpUser> existMap, Map<Long, XhySignUpRequest> existReqMap, Set<Long> existIds, Set<Integer> existPayIds, List<Long> existReqIds) {
        //需要更新的报名请求
        List<XhySignUpRequest> updateRequests = 
        //覆盖已有数据，报名请求设置为审核通过
        impList.stream().filter(e -> existMap.containsKey(e.getUserId())).map(e -> {
            XhySignUpUser exist = existMap.get(e.getUserId());
            e.setId(exist.getId());
            e.setRequestId(exist.getRequestId());
            existIds.add(exist.getId());
            XhySignUpRequest request = existReqMap.get(exist.getRequestId());
            if (request.getPyId() > 0) {
                existPayIds.add(request.getPyId());
            }
            existReqIds.add(request.getId());
            if (signUpByAdminVo.getRecoverExist()) {
                request.setAuditStatus(SignUpAuditStatusEnum.APPROVE.getType());
                request.setMemberId(-1L);
            }
            return request;
        }).collect(Collectors.toList());
        signUpRequestService.batchUpdateRequest(updateRequests);
        //需要写入的报名请求
        List<XhySignUpRequest> addRequest = impList.stream().filter(e -> !existMap.containsKey(e.getUserId())).map(e -> {
            XhySignUpRequest request = new XhySignUpRequest();
            request.setSuId(signUpInfo.getId());
            request.setId(SequenceUtils.getLongSequence());
            request.setAuditStatus(SignUpAuditStatusEnum.APPROVE.getType());
            request.setMemberId(-1L);
            request.setUserId(e.getUserId());
            request.setShId(e.getShId());
            request.setCreateTime(new Date());
            request.setUpdateTime(new Date());
            e.setRequestId(request.getId());
            return request;
        }).collect(Collectors.toList());
        signUpRequestService.batchInsert(addRequest);
        //需要写入的报名人员
        List<XhySignUpUser> addSignUsers = impList.stream().filter(e -> !existMap.containsKey(e.getUserId())).peek(e -> {
            e.setSuId(signUpInfo.getId());
            e.setRegistrationTime(new Date());
            e.setId(SequenceUtils.getLongSequence());
        }).collect(Collectors.toList());
        signUpUserBasicService.batchInsert(addSignUsers);
    }

    private void deleteSignFees(Set<Long> existIds, Set<Integer> existPayIds, List<Long> existReqIds) {
        //删除报名费用信息
        if (!existIds.isEmpty()) {
            deleteSignUserFeeBySignUserIds(existIds);
        }
        if (!existReqIds.isEmpty()) {
            signUpRequestService.deleteRequestFeeByRequestIds(existReqIds);
        }
        //删除订单和子订单
        if (!existPayIds.isEmpty()) {
            signUpPaySpi.deletePayNotifies(new ArrayList<>(existPayIds));
        }
    }

    private void deleteSignUserFeeBySignUserIds(Set<Long> hasPayedIds) {
        ZPExample example = new ZPExample(XhySignUserFee.class);
        example.or().andIn("signUserId", hasPayedIds);
        XhySignUserFee userFee = new XhySignUserFee();
        userFee.setUpdateTime(new Date());
        userFee.setDeleted(true);
        signUserFeeMapper.updateByExampleSelective(userFee, example);
    }

    private void insert(XhySignUpUser signUpUser, XhySignUpInfo signUpInfo) {
        if (signUpInfo.getType() == 1 && signUpInfo.getCertId() != null) {
            CertLevelInfo certLevelInfo = memberCertService.getCertLevelInfo(signUpInfo.getShId(), signUpInfo.getCertId(), signUpUser.getIdCard());
            signUpUser.setCertLevel(certLevelInfo.getCertLevel());
        }
        signUpUserBasicService.fillRegistrationProfileSnapshot(signUpInfo, Collections.singletonList(signUpUser));
        signUpUser.setSuId(signUpInfo.getId());
        signUpUser.setRegistrationTime(new Date());
        signUpUserMapper.insertSelective(signUpUser);
    }

    private void delTags(SignUpByAdminVo signUpByAdminVo, Integer shId, List<XhySignUpUser> signUpUserList) {
        if (signUpByAdminVo.getTagIds() == null || signUpByAdminVo.getTagIds().isEmpty()) {
            fillDefaultJobTags(shId, signUpUserList);
        } else {
            signUpUserList.forEach(e -> e.setTagIds(signUpByAdminVo.getTagIds()));
        }
    }

    /**
     * 未指定标签时按职务同步活动身份标签：优先个人会籍职务，无会籍时回退为单位会员职务（单位员工）。
     */
    private void fillDefaultJobTags(Integer shId, List<XhySignUpUser> signUpUserList) {
        List<ActivityTagBo> activityTagList = activityTagReadSpi.getList(shId, 2);
        Map<Integer, Long> activityTagMap = activityTagList.stream().filter(e -> e.getJobId() != null).collect(Collectors.toMap(ActivityTagBo::getJobId, ActivityTagBo::getId, (a, b) -> a));
        List<Long> memberIds = signUpUserList.stream().map(XhySignUpUser::getMemberId).filter(e -> e != null && e > 0).distinct().collect(Collectors.toList());
        Map<Long, Integer> memberJobMap = memberService.getByIds(memberIds).stream().filter(e -> e.getJobId() != null).collect(Collectors.toMap(XhyMember::getId, XhyMember::getJobId, (a, b) -> a));
        // 活动单位已在报名写入时确定；空单位不得从账号当前单位补回。
        List<Long> companyIds = signUpUserList.stream().filter(e -> e.getMemberId() == null || e.getMemberId() == 0).map(XhySignUpUser::getCompanyId).filter(e -> e != null && e > 0).distinct().collect(Collectors.toList());
        Map<Long, Integer> companyJobMap = new HashMap<>();
        if (!companyIds.isEmpty()) {
            memberService.getByCompanyIds(shId, companyIds).forEach((companyId, members) -> {
                Integer jobId = members.stream().map(XhyMember::getJobId).filter(Objects::nonNull).findFirst().orElse(null);
                if (jobId != null) {
                    companyJobMap.put(companyId, jobId);
                }
            });
        }
        for (XhySignUpUser signUpUser : signUpUserList) {
            Integer jobId = resolveSignUpJobId(signUpUser, memberJobMap, companyJobMap);
            Long tag = jobId == null ? null : activityTagMap.get(jobId);
            signUpUser.setTagIds(tag == null ? Collections.emptyList() : Collections.singletonList(tag));
        }
    }

    private Integer resolveSignUpJobId(XhySignUpUser signUpUser, Map<Long, Integer> memberJobMap, Map<Long, Integer> companyJobMap) {
        Long memberId = signUpUser.getMemberId();
        if (memberId != null && memberId > 0) {
            return memberJobMap.get(memberId);
        }
        Long companyId = signUpUser.getCompanyId();
        if (companyId == null || companyId <= 0) {
            return null;
        }
        return companyJobMap.get(companyId);
    }

    @Override
    public TkPayNotifyBo genActOrder(XhySignUpUser user, Integer type, SignUpByAdminVo vo, Integer branchId) {
        // 构造逻辑下沉到 SignUpActOrderSupport（对外签名不变）
        return signUpActOrderSupport.buildActOrder(user, type, vo, branchId);
    }

    @Override
    public void batchAuditRequest(Integer shId, List<Long> requestIds, Integer auditStatus, String note, Long optUserId) {
        // 上提自 SignUpRequestServiceImpl（该实现属"报名主流程"语义：批量审核/批量取消报名），
        // 使 RequestService 不必反向依赖本服务（#4049 最后一环）
        if (requestIds == null || requestIds.isEmpty()) {
            return;
        }
        List<XhySignUpRequest> requests = signUpRequestService.getRequestByIds(requestIds);
        for (XhySignUpRequest item : requests) {
            Long requestId = item.getId();
            // 取消报名审核
            if (item.getCancelStatus() == 0) {
                if (Objects.equals(auditStatus, 1)) {
                    cancelRegistrationAll(requestId, -1L);
                } else if (Objects.equals(auditStatus, 0)) {
                    signUpRequestService.cancelRefuse(requestId, note);
                }
                continue;
            }
            // 审核报名
            if (item.getAuditStatus() == 0 || item.getAuditStatus() == 2) {
                auditRequest(requestId, auditStatus, note, optUserId);
            }
        }
    }

    /**
     * 代报名用的「已有报名」查询，培训时排除已过有效期的记录。
     * <p>
     * 培训课程可配「有效天数」，报名过期后应允许重新报名（与提交报名、单位预报名的重复校验口径一致）。
     * 基础条件与有效期条件是两个 criteria、用 and 连接，等价于
     * {@code (基础条件) and (expire_time is null or expire_time > now)}：
     * 「expire_time is null 或 expire_time 有效」必须在同一个 and 分组内，若与基础条件平铺成
     * {@code a and b or c}，SQL 优先级会退化成 {@code (a and b) or c}，把全表过期记录都捞进来。
     * 有效天数是培训专属配置（报名配置仅培训/继续教育暴露该字段，而本次只处理培训），
     * 所以用报名类型显式收口，其他报名类型不参与该条件、走原口径。
     */
    private List<XhySignUpUser> getEffectiveUser(Integer shId, Long suId, Integer subjectType) {
        ZPExample example = new ZPExample(XhySignUpUser.class);
        example.or().andEqualTo("shId", shId).andEqualTo("suId", suId).andEqualTo("deleted", 0).andNotIn("registrationStatus", Arrays.asList(0, -2)).andGreaterThan("requestId", 0);
        if (Objects.equals(subjectType, SignUpTypeEnum.TRAINING.getType())) {
            // expire_time 为 null 表示不过期，只排除「已过期」的记录；必须整组用 and 挂上去
            Example.Criteria expireCriteria = example.createCriteria().andIsNull("expireTime").orGreaterThan("expireTime", new Date());
            example.and(expireCriteria);
        }
        return signUpUserMapper.selectByExample(example);
    }

    @Override
    public List<RegistrationItem> getMyRegistration(Long userId, Long subjectId, Integer type) {
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndType(subjectId, type);
        if (signUpInfo == null) {
            return new ArrayList<>(0);
        }
        boolean activitySignWithCode = false;
        boolean activityEnded = false;
        if (Objects.equals(type, SignUpTypeEnum.ACTIVITY.getType())) {
            ActivitySignUpBo activity = activitySignUpReadSpi.getSignUpInfo(signUpInfo.getShId(), subjectId);
            activitySignWithCode = activity != null && Boolean.TRUE.equals(activity.getSignWithCode());
            activityEnded = activity != null && activity.getActivityEndTime() != null && activity.getActivityEndTime().before(new Date());
        }
        final boolean signWithCode = activitySignWithCode;
        List<XhySignUpRequest> requestList = signUpRequestService.getRequestByUserIdAndSuId(userId, signUpInfo.getId());
        List<RegistrationItem> formalItems = buildFormalRegistrationItems(signUpInfo, userId, requestList, signWithCode);
        List<RegistrationItem> preItems = signUpPreRegistrationSupport.buildCompanyPreRegistrationItems(signUpInfo, userId, signWithCode);
        if (formalItems.isEmpty() && preItems.isEmpty()) {
            return new ArrayList<>();
        }
        List<RegistrationItem> merged = new ArrayList<>(formalItems.size() + preItems.size());
        merged.addAll(formalItems);
        merged.addAll(preItems);
        // 活动结束后支付处理器不再收款，报名列表和续费直链保持同一可支付口径。
        if (activityEnded) {
            merged.forEach(item -> item.setCanPay(false));
        }
        merged.sort(Comparator.comparing(RegistrationItem::getCreateTime, Comparator.nullsLast(Comparator.reverseOrder())));
        return merged;
    }

    @Override
    public List<RegistrationItem> getMyRegistration(Integer shId, Long userId, String title, Date startTime, Date endTime) {
        // 1. 主表查询：报名人记录（XhySignUpUser）按租户+用户查，时间段筛选报名时间（registrationTime）
        ZPExample example = new ZPExample(XhySignUpUser.class);
        ZPExample.Criteria criteria = example.createCriteria().andEqualTo("shId", shId).andEqualTo("userId", userId).andNotEqualTo("registrationStatus", 0).andEqualTo("deleted", 0);
        // 活动名关键词：服务端过滤——先按标题查报名信息得 suIds 再 andIn（在分页前命中目标，避免 agent 内存筛选漏数据）
        if (StringUtils.isNotBlank(title)) {
            List<XhySignUpInfo> infos = signUpInfoService.lastSignInfos(shId, null, title.trim());
            if (infos.isEmpty()) {
                return new ArrayList<>();
            }
            criteria.andIn("suId", infos.stream().map(XhySignUpInfo::getId).distinct().collect(Collectors.toList()));
        }
        if (startTime != null) {
            criteria.andGreaterThanOrEqualTo("registrationTime", startTime);
        }
        if (endTime != null) {
            criteria.andLessThanOrEqualTo("registrationTime", endTime);
        }
        example.setOrderByClause("registration_time desc");
        example.setLimit(20);
        List<XhySignUpUser> registers = signUpUserMapper.selectByExampleWithLimit(example);
        if (registers.isEmpty()) {
            return new ArrayList<>();
        }
        // 2. 批量反查报名请求与报名信息（报名人 → requestId → 请求；suId → 报名信息）
        List<Long> requestIds = registers.stream().map(XhySignUpUser::getRequestId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, XhySignUpRequest> requestMap = signUpRequestService.getRequestMapByIds(requestIds);
        List<Long> suIds = registers.stream().map(XhySignUpUser::getSuId).distinct().collect(Collectors.toList());
        Map<Long, XhySignUpInfo> infoMap = signUpInfoService.getByIds(suIds);
        List<Long> registrationUserIds = registers.stream().map(XhySignUpUser::getRegistrationId).distinct().filter(e -> e > 0).collect(Collectors.toList());
        Map<Long, XhyUser> userMap = userService.getByIds(registrationUserIds);
        List<Integer> payIds = requestMap.values().stream().map(XhySignUpRequest::getPyId).distinct().collect(Collectors.toList());
        Map<Integer, TkPayNotify> notifyMap = payNotifyService.getByIds(payIds);
        List<Long> signUserIds = registers.stream().map(XhySignUpUser::getId).distinct().collect(Collectors.toList());
        List<SignUserFeeDto> userFees = signUserFeeMapper.getFeeListBySignUserIds(shId, signUserIds);
        Map<Long, List<SignUserFeeDto>> userFeeMap = userFees.stream().collect(Collectors.groupingBy(SignUserFeeDto::getSignUserId));
        List<RegistrationItem> items = 
        // 关联主体（开放接口卡片「查看活动」跳转依赖 subjectId；suId/subjectType 一并补齐）
        // 提交人：代报名（registrationId 非空且非本人）时反查 username，本人报名不展示
        //是否可以支付 未进入退款和取消流程，且订单未支付，如果审核后付款，记录必须是审核通过状态
        registers.stream().map(e -> {
            XhySignUpRequest request = requestMap.get(e.getRequestId());
            XhySignUpInfo signUpInfo = infoMap.get(e.getSuId());
            RegistrationItem item = new RegistrationItem();
            TkPayNotify notify = notifyMap.get(request.getPyId());
            item.setTitle(signUpInfo.getTitle());
            item.setActivityUsers(Collections.singletonList(e));
            item.setSuId(e.getSuId());
            item.setSubjectId(signUpInfo.getSubjectId());
            item.setSubjectType(signUpInfo.getType());
            item.setCancelStatus(request.getCancelStatus());
            item.setPyId(request.getPyId());
            if (notify != null) {
                item.setPayStatus(notify.getPayStatus());
            }
            item.setPayTicket(notify == null ? null : notify.getPayTicket());
            item.setTips(notify == null ? null : notify.getTips());
            item.setRequestId(request.getId());
            item.setAuditStatus(request.getAuditStatus());
            item.setRefundStatus(notify == null ? 0 : notify.getRefundStatus());
            item.setCreateTime(request.getCreateTime());
            item.setNote(request.getNote());
            item.setRegistrationBeginsTime(signUpInfo.getStartTime());
            item.setRegistrationEndTime(signUpInfo.getEndTime());
            item.setCanCancel(signUpInfo.getCanCancel());
            item.setCanMultiRegister(signUpInfo.getCanMultiRegister());
            item.setCanSelfRegister(signUpInfo.getCanSelfRegister());
            if (e.getRegistrationId() != null && e.getRegistrationId() > 0 && !e.getRegistrationId().equals(userId)) {
                item.setCommitter(userMap.getOrDefault(e.getRegistrationId(), new XhyUser()).getUsername());
            }
            List<SignUserFeeDto> feeDtoList = userFeeMap.getOrDefault(e.getId(), new ArrayList<>(0));
            String feeName = feeDtoList.stream().map(SignUserFeeDto::getFeeName).collect(Collectors.joining(","));
            item.setFeeName(feeName);
            item.setTotalFee(e.getCost());
            item.setCanPay(item.getRefundStatus() == 0 && request.getCancelStatus() < 0 && item.getTotalFee().doubleValue() > 0 && (notify == null || notify.getPayStatus() <= 0) && (!signUpInfo.getPayAfterAudit() || e.getAuditStatus() == SignUpAuditStatusEnum.APPROVE.getType()));
            item.setPayType(item.getTotalFee().doubleValue() == 0 ? PayTypeEnum.FREE.getDesc() : notify == null ? "未支付" : PayTypeEnum.getInstance(notify.getPayType()).getDesc());
            return item;
        }).collect(Collectors.toList());
        // 活动起止时间：报名记录本身不含该字段——不补的话智能体只能再调一次活动接口，
        // 而且很容易把行里的「报名时间」当成「活动开始时间」作答（用户会拿到错误日期）
        fillActivityTime(shId, items);
        return items;
    }

    /**
     * 批量回填活动起止时间（开放接口列表场景用）。
     * 走 {@link ActivitySignUpReadSpi} 一次批量查（不在循环内查库）；查不到的活动保持原样（字段为空）。
     */
    private void fillActivityTime(Integer shId, List<RegistrationItem> items) {
        if (CollUtil.isEmpty(items)) {
            return;
        }
        List<Long> subjectIds = items.stream().map(RegistrationItem::getSubjectId).filter(Objects::nonNull).filter(id -> id > 0).distinct().collect(Collectors.toList());
        if (subjectIds.isEmpty()) {
            return;
        }
        Map<Long, ActivitySignUpBo> activityMap = activitySignUpReadSpi.getSignUpInfoMap(shId, subjectIds);
        for (RegistrationItem item : items) {
            ActivitySignUpBo activity = activityMap.get(item.getSubjectId());
            if (activity == null) {
                continue;
            }
            item.setActivityStartTime(activity.getActivityStartTime());
            item.setActivityEndTime(activity.getActivityEndTime());
        }
    }

    private List<RegistrationItem> buildFormalRegistrationItems(XhySignUpInfo signUpInfo, Long userId, List<XhySignUpRequest> requestList, boolean signWithCode) {
        if (requestList.isEmpty()) {
            return new ArrayList<>();
        }
        List<Long> requestIds = requestList.stream().map(XhySignUpRequest::getId).collect(Collectors.toList());
        List<Long> codeIds = requestList.stream().map(XhySignUpRequest::getCodeId).filter(e -> e > 0).collect(Collectors.toList());
        List<Integer> payIds = requestList.stream().map(XhySignUpRequest::getPyId).filter(e -> e > 0).collect(Collectors.toList());
        Map<Long, List<XhySignUpUser>> map = signUpUserQuerySupport.getByRequestIds(requestIds);
        Map<Integer, TkPayNotify> notifyMap = payNotifyService.getByIds(payIds);
        List<Long> invoiceIds = notifyMap.values().stream().map(TkPayNotify::getInvoiceId).distinct().collect(Collectors.toList());
        Map<Long, Integer> invoiceStatusMap = signUpPaySpi.getInvoiceStatuses(invoiceIds);
        List<XhySignUpCode> codeList = signUpRequestService.getCodeByIds(codeIds);
        // 只获取企业码
        Map<Long, XhySignUpCode> codeMap = codeList.stream().filter(e -> CommonUtil.isBlank(e.getDisCompanyName())).collect(Collectors.toMap(XhySignUpCode::getId, e -> e));
        List<RegistrationItem> items = 
        // 暂不缴费等场景：已提交报名但未创建支付订单，按待支付展示
        //是否可以支付 未进入退款和取消流程，且订单未支付，如果审核后付款，记录必须是审核通过状态
        requestList.stream().map(e -> {
            RegistrationItem item = new RegistrationItem();
            item.setRecordType(RegistrationItem.RECORD_TYPE_FORMAL);
            List<XhySignUpUser> userList = map.getOrDefault(e.getId(), new ArrayList<>());
            TkPayNotify notify = notifyMap.get(e.getPyId());
            setMemberInfo(userList);
            if (!signWithCode) {
                userList.forEach(user -> {
                    user.setScanCode(null);
                    user.setScanCodeUrl(null);
                });
            }
            item.setActivityUsers(userList);
            item.setCancelStatus(e.getCancelStatus());
            item.setPyId(e.getPyId());
            item.setTimer((int) redisUtil.getExpire(Constants.SIGN_REQUEST + e.getId()));
            if (notify != null) {
                item.setPayStatus(notify.getPayStatus());
            } else if (userList.stream().anyMatch(u -> Objects.equals(u.getRegistrationStatus(), RegistrationStatusEnum.AFTER_TO_PAY.getStatus()))) {
                item.setPayStatus(-2);
            } else {
                item.setPayStatus(null);
            }
            item.setPayTicket(notify == null ? null : notify.getPayTicket());
            item.setTips(notify == null ? null : notify.getTips());
            item.setInvoice(invoiceStatusMap.getOrDefault(notify == null ? null : notify.getInvoiceId(), -1));
            item.setRequestId(e.getId());
            item.setAuditStatus(e.getAuditStatus());
            item.setRefundStatus(notify == null ? 0 : notify.getRefundStatus());
            item.setCreateTime(e.getCreateTime());
            if (codeMap.containsKey(e.getCodeId())) {
                item.setQrCode(codeMap.get(e.getCodeId()).getQrUrl());
            }
            item.setNote(e.getNote());
            item.setBuyNum(e.getBuyNum() != null && e.getBuyNum() > 0 ? e.getBuyNum() : userList.size());
            item.setRegistrationBeginsTime(signUpInfo.getStartTime());
            item.setRegistrationEndTime(signUpInfo.getEndTime());
            item.setCanCancel(signUpInfo.getCanCancel());
            item.setCanMultiRegister(signUpInfo.getCanMultiRegister());
            item.setSignWithCode(signWithCode);
            item.setCanSelfRegister(signUpInfo.getCanSelfRegister());
            long count = userList.stream().filter(a -> a.getRegistrationStatus() >= 1).count();
            item.setRegisterCount((int) count);
            List<MultiFeeDto> feeDtoList = signUpRequestService.getFeeListByRequestId(e.getId());
            if (!feeDtoList.isEmpty()) {
                item.setFeeName(feeDtoList.get(0).getFeeName());
                item.setFeeDesc(feeDtoList.get(0).getFeeDesc());
            }
            item.setFeeDtoList(feeDtoList);
            BigDecimal totalFee = feeDtoList.stream().map(MultiFeeDto::getTotalFee).reduce(BigDecimal::add).orElse(BigDecimal.ZERO);
            item.setTotalFee(notify == null ? totalFee : notify.getTotalFee());
            item.setCanPay(item.getRefundStatus() == 0 && e.getCancelStatus() < 0 && item.getTotalFee().doubleValue() > 0 && (notify == null || notify.getPayStatus() <= 0) && (!signUpInfo.getPayAfterAudit() || e.getAuditStatus() == SignUpAuditStatusEnum.APPROVE.getType()));
            item.setPayType(item.getTotalFee().doubleValue() == 0 ? PayTypeEnum.FREE.getDesc() : notify == null ? "未支付" : PayTypeEnum.getInstance(notify.getPayType()).getDesc());
            return item;
        }).collect(Collectors.toList());
        fillListPersonalInfoFromSignForm(signUpInfo, items);
        return items;
    }

    /**
     * 列表姓名/手机/单位以报名表单为准，不用用户表兜底
     */
    private void fillListPersonalInfoFromSignForm(XhySignUpInfo signUpInfo, List<RegistrationItem> items) {
        if (signUpInfo == null || CollUtil.isEmpty(items)) {
            return;
        }
        List<XhySignUpUser> users = items.stream().map(RegistrationItem::getActivityUsers).filter(CollUtil::isNotEmpty).flatMap(List::stream).collect(Collectors.toList());
        signUpFormService.fillPersonalInfoFromSignFormForList(signUpInfo.getShId(), signUpInfo.getFormId(), users);
    }

    @Override
    public Integer draw(Long signUserId, Long requestUser) {
        XhySignUpUser signUpUser = signUpUserMapper.selectByPrimaryKey(signUserId);
        if (signUpUser == null) {
            throw new ValidateException("参数错误-938");
        }
        // 抽签会写入签到状态和抽签号，只能由报名人本人触发；管理员代操作走独立入口
        if (requestUser == null || !Objects.equals(signUpUser.getUserId(), requestUser)) {
            throw new ValidateException("无权操作他人的报名记录！");
        }
        if (signUpUser.getDrawNo() > 0) {
            throw new ValidateException("您已抽签，请勿重复操作！");
        }
        String key = Constants.ACTIVITY_DRAW + signUpUser.getSuId();
        //获取报名总人数
        int registrationCount = signUpUserMapper.getRegistrationNum(signUpUser.getShId(), signUpUser.getSuId());
        if (redisUtil.sGetSetSize(key) >= registrationCount) {
            throw new ValidateException("抽签号已用完！");
        }
        ThreadLocalRandom random = RandomUtil.getRandom();
        //获取随机抽签号
        int drawNo = random.nextInt(registrationCount) + 1;
        //防止重号
        RLock lock = redisUtil.getLock(Constants.CONTRIBUTE_LOCK + key);
        try {
            lock.lock();
            int randomTimes = 1;
            int maxDrawTimes = registrationCount * registrationCount;
            while (redisUtil.sHasKey(key, drawNo) && redisUtil.sGetSetSize(key) < registrationCount) {
                drawNo = random.nextInt(registrationCount) + 1;
                //给一个最大循环次数，防止死循环
                if (randomTimes++ > maxDrawTimes) {
                    throw new ValidateException("抽签失败，请稍后重试！");
                }
            }
            //此次抽签号放入redis set
            redisUtil.sSet(key, drawNo);
        } finally {
            lock.unlock();
        }
        //更新数据库
        signUpUser.setDrawNo(drawNo);
        signUpUser.setUpdateTime(new Date());
        signUpUser.setCheckTime(new Date());
        signUpUser.setCheckStatus(1);
        signUpUserMapper.updateByPrimaryKeySelective(signUpUser);
        return drawNo;
    }

    @Override
    public int getDrawCount(Integer shId, Long suId) {
        ZPExample example = new ZPExample(XhySignUpUser.class);
        example.or().andEqualTo("shId", shId).andEqualTo("suId", suId).andEqualTo("deleted", 0).andGreaterThanOrEqualTo("registrationStatus", 1).andGreaterThan("drawNo", 0);
        return signUpUserMapper.selectCountByExample(example);
    }

    @Override
    public List<XhySignUpUser> getWxConsoleUsers(Integer shId, Long suId, Integer registerStatus, Integer checkStatus, String keyword) {
        return signUpUserMapper.getWxConsoleUsers(shId, suId, registerStatus, checkStatus, keyword);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void signUpCancel(XhySignUpRequest request, @Nullable Long optUserId) {
        //报名人员的报名状态置为取消
        List<XhySignUpUser> userList = getListByRequestId(request.getId());
        signUpCancel(userList, request, false);
        //如使用了代金券 恢复代金券次数
        voucherSpi.recoverVoucherRecord(request.getId(), null, optUserId);
        redisUtil.del(Constants.SIGN_REQUEST + request.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void signUpRecover(Integer pyId) {
        XhySignUpRequest request = signUpRequestService.getRequestByPyId(pyId);
        if (request == null) {
            throw new ValidateException("未找到报名信息！");
        }
        request.setAuditStatus(SignUpAuditStatusEnum.APPROVE.getType());
        request.setCancelStatus(-1);
        signUpRequestService.updateRequest(request);
        //报名人员的报名状态
        List<XhySignUpUser> userList = getListByRequestId(request.getId());
        List<Long> actUserIds = userList.stream().map(XhySignUpUser::getId).collect(Collectors.toList());
        updateRegisterStatusByIds(actUserIds, 1);
        if (!userList.isEmpty()) {
            XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(request.getSuId());
            if (signUpInfo != null) {
                for (XhySignUpUser signUpUser : userList) {
                    signUpUser.setRegistrationStatus(RegistrationStatusEnum.SUCCESS.getStatus());
                    signUpCertService.addToCertAward(signUpInfo, signUpUser);
                }
            }
        }
        // 恢复企业码
        if (request.getCode() != null || request.getCodeId() > 0) {
            if (request.getCode() == null) {
                XhySignUpCode signUpCode = signUpRequestService.getCodeById(request.getCodeId());
                request.setCode(signUpCode);
            }
            request.getCode().setDeleted(false);
            signUpRequestService.updateCode(request.getCode());
        }
        //如果有抽签号，恢复抽签号
        for (XhySignUpUser signUpUser : userList) {
            if (signUpUser.getDrawNo() > 0) {
                redisUtil.sSet(Constants.ACTIVITY_DRAW + signUpUser.getSuId(), signUpUser.getDrawNo());
            }
        }
    }

    @Override
    public boolean signUpCancel(List<XhySignUpUser> signUpUsers, XhySignUpRequest request, boolean isPart) {
        List<Long> signUpUserIds = signUpUsers.stream().map(XhySignUpUser::getId).collect(Collectors.toList());
        //取消报名联动（删资源/清座位）交给 activity 域处理
        publishCanceledSceneEvent(request.getShId(), signUpUserIds);
        updateRegisterStatusByIds(signUpUserIds, RegistrationStatusEnum.CANCEL.getStatus());
        //恢复表单选项计数
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(request.getSuId());
        formService.recoverOptionCounter(signUpInfo.getShId(), signUpUserIds, signUpInfo.getFormId());
        // 将企业码作废
        // 查询码的类型 企业码 分销码
        boolean isCompanyCode = signUpRequestService.checkIsCompanyCode(request.getCodeId());
        // 非分销码的处理
        if ((request.getCode() != null || request.getCodeId() > 0) && isCompanyCode) {
            if (request.getCode() == null) {
                XhySignUpCode signUpCode = signUpRequestService.getCodeById(request.getCodeId());
                request.setCode(signUpCode);
            }
            request.getCode().setDeleted(true);
            signUpRequestService.updateCode(request.getCode());
        }
        //如果有抽签号，抽签号作废
        for (XhySignUpUser signUpUser : signUpUsers) {
            if (signUpUser.getDrawNo() > 0) {
                redisUtil.setRemove(Constants.ACTIVITY_DRAW + signUpUser.getSuId(), signUpUser.getDrawNo());
            }
        }
        //判断是否还有报名成功人员，如果没有，则将订单状态置为已取消
        isPart = isPart && checkHasSignUpUser(request.getId());
        XhySignUpRequest updateRequest = new XhySignUpRequest();
        updateRequest.setId(request.getId());
        updateRequest.setBuyNum(request.getBuyNum() - signUpUsers.size());
        if (!isPart) {
            updateRequest.setCancelStatus(1);
        }
        signUpRequestService.updateRequest(updateRequest);
        List<Long> userIds = signUpUsers.stream().map(XhySignUpUser::getUserId).collect(Collectors.toList());
        userAttendWriteService.syncRegistrationCancel(request.getShId(), signUpInfo.getType(), signUpInfo.getSubjectId(), userIds);
        return isPart;
    }

    @Override
    public boolean checkHasSignUpUser(Long requestId) {
        ZPExample example = new ZPExample(XhySignUpUser.class);
        example.and().andEqualTo("requestId", requestId).andEqualTo("registrationStatus", RegistrationStatusEnum.SUCCESS.getStatus()).andEqualTo("deleted", 0);
        return signUpUserMapper.selectByExampleLimitOne(example) != null;
    }

    @Override
    public void updateBuyNum(Integer shId, Long requestId, Integer buyNum) {
        XhySignUpRequest requestWithCode = signUpRequestService.getRequestWithCode(requestId);
        if (requestWithCode == null || requestWithCode.getCode() == null) {
            throw new ValidateException("更新失败，未找到数据！");
        }
        int registrationCount = getRegistrationCountByRequestId(shId, requestId);
        if (buyNum < registrationCount) {
            throw new ValidateException("更新失败，名额不能小于已报名数！");
        }
        requestWithCode.setBuyNum(buyNum);
        requestWithCode.getCode().setInitNum(buyNum);
        requestWithCode.getCode().setAvailableNum(buyNum - registrationCount);
        signUpRequestService.updateRequest(requestWithCode);
        signUpRequestService.updateCode(requestWithCode.getCode());
    }

    /**
     * 添加代金券使用记录
     * @param signUpUsers
     */
    private void setVoucherRecord(List<XhySignUpUser> signUpUsers, Long requestId) {
        if (CollUtil.isEmpty(signUpUsers)) {
            return;
        }
        //获取优惠券记录
        List<VoucherRecordInfo> voucherRecordVos = voucherSpi.queryRecordWithVoucherInfo(requestId);
        Map<Long, VoucherRecordInfo> recordMap = voucherRecordVos.stream().collect(Collectors.toMap(VoucherRecordInfo::getSignUpUserId, e -> e, (o1, o2) -> o1));
        //根据signUpUserId设置到报名记录中
        for (XhySignUpUser signUpUser : signUpUsers) {
            signUpUser.setVoucherRecordInfo(recordMap.get(signUpUser.getId()));
        }
    }

    @Override
    public List<XhySignUpUser> getOrderDetail(Long requestId, Integer shId) {
        if (shId == null) {
            return new ArrayList<>();
        }
        ZPExample example = new ZPExample(XhySignUpUser.class);
        // 报名人员也必须带租户条件，避免只凭 requestId 读到其他协会的报名详情
        example.or().andEqualTo("requestId", requestId).andEqualTo("shId", shId);
        List<XhySignUpUser> signUpUsers = signUpUserMapper.selectByExample(example);
        if (CollUtil.isNotEmpty(signUpUsers)) {
            memberUserService.disposeJobName(shId, signUpUsers);
            signUpFeeService.setFeeInfo(signUpUsers);
            //添加代金券使用记录
            setVoucherRecord(signUpUsers, requestId);
        }
        return signUpUsers;
    }

    @Override
    public XhySignUpRequest signUpCommit(SignUpCommitDto signUpCommit, Long userId, Long memberId) {
        // 本方法只做入口级只读校验（参数 / 报名配置 / 多人报名人数上限）；账号关联与报名写段
        // 分别在 multipartRegistration 里按"事务外校验 + TransactionTemplate 事务段"处理，
        // 所以这里不能加 @Transactional（否则整段校验会被重新包回事务内）
        // 无票种免费企业码只传 codeNum，不能与“未填写人员/票种”的普通报名混为一谈。
        if (CollUtil.isEmpty(signUpCommit.getSignUpUsers()) && CollUtil.isEmpty(signUpCommit.getMultiFees()) && signUpCommit.getCodeNum() <= 0) {
            throw new ValidateException("请输入报名人员信息或选择报名购买的企业码！");
        }
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(signUpCommit.getSuId());
        AssertUtils.error(signUpInfo == null, "提交失败，未找到报名配置！");
        // 最终提交再次校验固定人数上限，避免绕过小程序列表直接调用接口提交超限人员。
        AssertUtils.error(signUpCommit.getSignUpUsers() != null && signUpCommit.getSignUpUsers().size() > MAX_MULTI_SIGN_USERS, "超过人数限制！多人报名不能超过{}人", MAX_MULTI_SIGN_USERS);
        // 单位报名不受多人报名的限报人数约束：整批由单位代表代报，人数由上面的固定上限兜底。
        // 与批量算费预览保持同一口径：整批都是单位报名时才跳过限报人数，混有普通人员的批次仍按多人报名校验。
        boolean allDirectCompanyCommit = signUpCommit.getSignUpUsers() != null && !signUpCommit.getSignUpUsers().isEmpty() && signUpCommit.getSignUpUsers().stream().allMatch(user -> Boolean.TRUE.equals(user.getDirectCompanyRegister()));
        if (!allDirectCompanyCommit && signUpCommit.getSignUpUsers() != null && signUpInfo.getMultiRegisterLimit() != null && signUpCommit.getSignUpUsers().size() > signUpInfo.getMultiRegisterLimit()) {
            throw new ValidateException("超过人数限制！多人报名不能超过{}人", signUpInfo.getMultiRegisterLimit());
        }
        return multipartRegistration(signUpCommit.getSignUpUsers(), userId, memberId, signUpCommit.getIsLive() == 1, signUpCommit.getCodeId(), signUpCommit.getCodeNum(), signUpInfo.getSubjectId(), signUpInfo.getType(), signUpCommit.getShareUser(), signUpCommit.getMultiFees(), signUpCommit.getSelfRegister(), Boolean.TRUE.equals(signUpCommit.getMmsSelfService()));
    }

    @Override
    public void updateRegisterStatusByRequestId(Long requestId, int registrationStatus) {
        ZPExample example = new ZPExample(XhySignUpUser.class);
        example.or().andEqualTo("requestId", requestId).andEqualTo("deleted", 0);
        XhySignUpUser signUpUser = new XhySignUpUser();
        signUpUser.setRegistrationStatus(registrationStatus);
        signUpUser.setUpdateTime(new Date());
        signUpUserMapper.updateByExampleSelective(signUpUser, example);
        if (registrationStatus == RegistrationStatusEnum.SUCCESS.getStatus()) {
            List<XhySignUpUser> userList = getListByRequestId(requestId);
            userAttendWriteService.syncRegistrationAttends(userList);
        }
        if (registrationStatus == RegistrationStatusEnum.SUCCESS.getStatus() || registrationStatus == RegistrationStatusEnum.SUCCESS_LIVE_PAY.getStatus()) {
            List<XhySignUpUser> userList = getListByRequestId(requestId);
            if (!userList.isEmpty()) {
                // 请求内人员属于同一报名事项，先确认类型，避免为活动等无关报名发布学员事件。
                XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(userList.get(0).getSuId());
                publishTrainingStudentEvent(signUpInfo, userList);
            }
        }
    }

    @Override
    public SignUpUserDetailVo getSignUpUserList(Long requestId) {
        SignUpUserDetailVo detailVo = new SignUpUserDetailVo();
        List<XhySignUpUser> signUpUsers = getListByRequestId(requestId);
        XhySignUpRequest request = signUpRequestService.getRequestWithCode(requestId);
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(request.getSuId());
        detailVo.setCancelStatus(request.getCancelStatus());
        detailVo.setAuditStatus(request.getAuditStatus());
        detailVo.setQrCode(request.getCode() != null ? request.getCode().getQrUrl() : null);
        detailVo.setBuyNum(request.getBuyNum());
        detailVo.setFormId(signUpInfo.getFormId());
        detailVo.setSubjectId(signUpInfo.getSubjectId());
        signUpUsers.stream().filter(e -> e.getRegistrationId() == -1).findFirst().ifPresent(registrationUser -> detailVo.setRegistrationUserId(registrationUser.getId()));
        if (CollUtil.isNotEmpty(signUpUsers)) {
            List<Long> signUserIds = signUpUsers.stream().map(XhySignUpUser::getId).collect(Collectors.toList());
            List<XhyFormAnswer> answerList = formService.getAnsByRecordIds(signUpInfo.getShId(), signUpInfo.getFormId(), signUserIds);
            Map<Long, Map<Long, List<FormAnswerItem>>> detailMap = answerList.stream().collect(Collectors.toMap(XhyFormAnswer::getRecordId, e -> e.getAnswers().stream().collect(Collectors.toMap(FormFieldBo::getId, FormFieldBo::getAnswerItems)), (a, b) -> a));
            signUpUsers.forEach(e -> {
                e.setFieldAnswers(detailMap.get(e.getId()));
            });
            detailVo.setSignUpUsers(signUpUsers);
            signUpUserBasicService.setDelegateCompanyName(signUpUsers);
        }
        return detailVo;
    }

    @Override
    public SignUpRequestInfoVo getSignUpInfoByRequestId(Integer shId, Long requestId) {
        SignUpRequestInfoVo requestInfoVo = new SignUpRequestInfoVo();
        List<XhySignUpUser> signUpUsers = getListByRequestId(requestId);
        if (CollUtil.isNotEmpty(signUpUsers)) {
            XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(signUpUsers.get(0).getSuId());
            // 详情页需要展示赛事身份；复用活动 tag 的批量回填，保留 tagIds 与 tagName。
            setMemberInfo(signUpUsers);
            setMultiFees(shId, signUpUsers);
            setAgendaIds(shId, signUpInfo.getSubjectId(), signUpUsers);
            setFormAnswer(signUpInfo, signUpUsers);
        }
        requestInfoVo.setSignUpUserList(signUpUsers);
        return requestInfoVo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changeSignUser(XhySignUpUser signUpUser) {
        AssertUtils.error(signUpUser.getId() == null, "id不能为空");
        AssertUtils.error(StringUtils.isBlank(signUpUser.getMobile()) && StringUtils.isBlank(signUpUser.getIdCard()), "手机号/身份证不能为空");
        XhySignUpUser existing = signUpUserBasicService.getById(signUpUser.getId());
        AssertUtils.error(existing == null || Objects.equals(existing.getDeleted(), 1) || !Objects.equals(existing.getShId(), signUpUser.getShId()) || !Objects.equals(existing.getSuId(), signUpUser.getSuId()), "报名记录不匹配！");
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(existing.getSuId());
        AssertUtils.error(signUpInfo == null, "报名配置不存在！");
        linkRegistrationUsers(Collections.singletonList(signUpUser), signUpInfo);
        XhySignUpUser duplicate = signUpUserBasicService.getEffectiveUser(existing.getShId(), existing.getSuId(), signUpUser.getUserId());
        // 已过有效期的报名不再算「已报名」，允许换人时占用该名额（与提交报名 3229、单位预报名 3492 的重复校验同一口径）；
        // 本次换人不重算 expire_time，被换入人沿用原记录的到期时间。
        AssertUtils.error(duplicate != null && !Objects.equals(duplicate.getId(), existing.getId()) && !Boolean.TRUE.equals(duplicate.expired()), "该用户已报名！");
        XhySignUpUser update = new XhySignUpUser();
        update.setId(existing.getId());
        update.setUserId(signUpUser.getUserId());
        signUpUserBasicService.updateById(update);
        saveRegisterAnswer(Collections.singletonList(signUpUser), signUpInfo);
        signUpFormService.refreshRegistrationProfiles(signUpInfo, Collections.singletonList(signUpUser));
        if (!Objects.equals(existing.getUserId(), signUpUser.getUserId()) && Arrays.asList(1, 6).contains(existing.getRegistrationStatus())) {
            // 换人前已成功的报名要为新用户建立学员身份；事件在外层事务提交后消费，避免回滚残留。
            applicationContext.publishEvent(TrainingStudentChangedEvent.registrationSucceeded(existing.getShId(), Collections.singletonList(signUpUser.getUserId()), signUpInfo.getType()));
            userAttendWriteService.syncRegistrationCancel(existing.getShId(), signUpInfo.getType(), signUpInfo.getSubjectId(), Collections.singletonList(existing.getUserId()));
            userAttendWriteService.syncRegistrationAttendsByIds(Collections.singletonList(existing.getId()));
        }
    }

    @Override
    public void validUserMobile(XhySignUpUser signUpUser, int type) {
        XhySignUpUser exist = getActUserByMobile(signUpUser.getShId(), signUpUser.getSuId(), signUpUser.getMobile());
        if (exist != null && !exist.getId().equals(signUpUser.getId())) {
            if (exist.getRegistrationStatus() >= 1) {
                throw new ValidateException("该手机号已报名此活动！");
            }
            if (exist.getRegistrationStatus() == -1) {
                throw new ValidateException("该手机号已报名活动，处于待审核状态，请前往-活动审核/对公转账页面处理！");
            }
            // 对公待复核(4)不能走下面的软删逻辑：会顶掉用户正在等财务确认到账的报名单
            if (exist.getRegistrationStatus() == RegistrationStatusEnum.WAIT_PAY_AUDIT.getStatus()) {
                throw new ValidateException("该手机号已报名活动，对公转账待审核，请前往-对公转账页面处理！");
            }
            //其余状态直接删除
            exist.setDeleted(1);
            exist.setUpdateTime(new Date());
            signUpUserBasicService.updateById(exist);
        }
    }

    @Override
    public List<Long> givenTicket(Long suId, List<MultiFeeDto> fees, List<Long> userIds, Integer codeNum, String remark) {
        if (codeNum < 1) {
            throw new ValidateException("请输入合法的赠送数量！");
        }
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(suId);
        userIds = userIds.stream().filter(Objects::nonNull).collect(Collectors.toList());
        Map<Long, XhyUser> userMap = memberUserService.getByIdsWithMemberInfo(userIds);
        if (userMap.isEmpty()) {
            throw new ValidateException("会员单位未找到人员信息！");
        }
        List<XhyUser> memberUserList = userMap.values().stream().filter(e -> e.getMemberId() != 0).collect(Collectors.toList());
        if (!memberUserList.isEmpty()) {
            List<XhyUser> user = memberUserList.stream().filter(m -> m.getUserType() == 3 && StringUtils.isNotBlank(m.getMobile())).collect(Collectors.toList());
            if (user.isEmpty()) {
                user = memberUserList.stream().filter(m -> m.getUserType() == 1 && StringUtils.isNotBlank(m.getMobile())).collect(Collectors.toList());
            }
            if (user.isEmpty()) {
                throw new ValidateException("会员单位人员手机号未填写，赠送失败！");
            }
            memberUserList = user;
        }
        List<XhyUser> guideUserList = userMap.values().stream().filter(e -> e.getMemberId() == 0).collect(Collectors.toList());
        memberUserList.addAll(guideUserList);
        if (memberUserList.isEmpty()) {
            throw new ValidateException("未找到赠票人信息！");
        }
        Map<Long, Long> umMap = memberUserList.stream().collect(Collectors.toMap(XhyUser::getId, XhyUser::getMemberId, (a, b) -> a));
        return signUpRequestService.givenCode(signUpInfo.getShId(), suId, fees, codeNum, umMap, remark);
    }

    @Override
    public List<Long> batchGivenTicket(Long suId, List<MultiFeeDto> feeId, List<ActivityTicketGivenBo> bos, String remark) {
        for (ActivityTicketGivenBo bo : bos) {
            if (bo.getCodeNum() < 1) {
                throw new ValidateException("请输入合法的赠送数量！");
            }
        }
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(suId);
        List<Integer> jobIds = bos.stream().map(ActivityTicketGivenBo::getJobId).collect(Collectors.toList());
        Map<Integer, List<XhyUser>> userMap = memberService.getUsersByJobIds(signUpInfo.getShId(), jobIds);
        return bos.stream().map(e -> {
            List<XhyUser> userList = userMap.getOrDefault(e.getJobId(), new ArrayList<>());
            Map<Long, Long> umMap = userList.stream().collect(Collectors.toMap(XhyUser::getId, XhyUser::getMemberId, (a, b) -> a));
            if (!umMap.isEmpty()) {
                return signUpRequestService.givenCode(signUpInfo.getShId(), suId, feeId, e.getCodeNum(), umMap, remark);
            }
            return umMap.keySet();
        }).flatMap(Collection::stream).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteUser(Long signUserId, @Nullable Long optUserId) {
        XhySignUpUser signUpUser = signUpUserBasicService.getById(signUserId);
        AssertUtils.check(signUpUser != null, "未找到报名记录！");
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(signUpUser.getSuId());
        // 删除报名联动（清座位交给 activity、删考试记录交给 examination）
        publishDeletedSceneEvent(signUpInfo, signUpUser, optUserId);
        signUpUserMapper.logicDeleteById(signUserId);
        XhySignUpRequest signUpRequest = signUpRequestService.getRequestById(signUpUser.getRequestId());
        AssertUtils.check(signUpRequest != null, "未找到报名请求！");
        //更新报名中的报名数量
        signUpRequest.setBuyNum(signUpRequest.getBuyNum() - 1);
        signUpRequestService.updateRequest(signUpRequest);
        //移除考号，抽签号
        if (signUpUser.getDrawNo() != null && signUpUser.getDrawNo() > 0) {
            redisUtil.setRemove(Constants.ACTIVITY_DRAW + signUpUser.getSuId(), signUpUser.getDrawNo());
        }
        //恢复表单选项计数
        formService.recoverOptionCounter(signUpInfo.getShId(), Collections.singletonList(signUserId), signUpInfo.getFormId());
        //如使用了代金券 恢复代金券次数
        voucherSpi.recoverVoucherRecord(signUpRequest.getId(), Collections.singletonList(signUserId), optUserId);
    }

    private void saveRegisterAnswer(List<XhySignUpUser> signUpUsers, XhySignUpInfo signUpInfo) {
        saveRegisterAnswer(signUpUsers, signUpInfo, false);
    }

    /**
     * @param ignoreEmpty true 时更新已有表单答案不覆盖已有值（空答案跳过），用于代报名导入补充已有人员信息
     */
    private void saveRegisterAnswer(List<XhySignUpUser> signUpUsers, XhySignUpInfo signUpInfo, boolean ignoreEmpty) {
        signUpUsers.stream().filter(e -> e.getFormAnswers() == null).findAny().ifPresent(e -> {
            throw new ValidateException("请升级小程序版本！");
        });
        List<XhyFormAnswer> formAnswerList = signUpUsers.stream().map(signUpUser -> {
            XhyFormAnswer formAnswers = signUpUser.getFormAnswers();
            formAnswers.setShId(signUpUser.getShId());
            formAnswers.setFormId(signUpInfo.getFormId());
            formAnswers.setUserId(signUpUser.getUserId());
            formAnswers.setRecordId(signUpUser.getId());
            return formAnswers;
        }).collect(Collectors.toList());
        formService.batchUpsertAnswer(formAnswerList, ignoreEmpty);
        // 子表单先按份数拆成独立答案，再按表单批量保存，避免同字段的多份答案合并时只保留第一份。
        Map<Long, List<XhyFormAnswer>> subAnsMap = formAnswerList.stream().flatMap(parentAnswer -> parentAnswer.getAnswers().stream().filter(field -> CollUtil.isNotEmpty(field.getSubFormAnswers())).flatMap(field -> buildRegisterSubFormAnswers(parentAnswer, field).stream())).collect(Collectors.groupingBy(XhyFormAnswer::getFormId));
        subAnsMap.values().forEach(e -> {
            formService.batchUpsertAnswer(e, ignoreEmpty);
        });
    }

    private List<XhyFormAnswer> buildRegisterSubFormAnswers(XhyFormAnswer parentAnswer, FormFieldBo subFormField) {
        // 子表单页固定为 0，只按 idx 区分份数；getIdx() 兼容旧客户端未传份数时默认取 1。
        Map<Integer, List<FormFieldBo>> idxAnswers = subFormField.getSubFormAnswers().stream().collect(Collectors.groupingBy(FormFieldBo::getIdx));
        return 
        // 每份继承服务端已确定的协会、报名记录和用户，显式设置 idx 供批量保存匹配已有答案。
        idxAnswers.entrySet().stream().map(entry -> {
            XhyFormAnswer subAnswer = new XhyFormAnswer();
            subAnswer.setShId(parentAnswer.getShId());
            subAnswer.setFormId(subFormField.getRefForm());
            subAnswer.setUserId(parentAnswer.getUserId());
            subAnswer.setRecordId(parentAnswer.getRecordId());
            subAnswer.setPageId(0L);
            subAnswer.setIdx(entry.getKey());
            subAnswer.setAnswers(entry.getValue());
            return subAnswer;
        }).collect(Collectors.toList());
    }

    private void doRegister(XhySignUpUser signUpUser, XhySignUpInfo signUpInfo, Boolean needAudit, Long requestId, boolean hasFee) {
        // 整单仍有待支付费用时，0 费用人员与付费人员保持同一状态，支付完成后再统一报名成功
        if (signUpUser.getCost().compareTo(BigDecimal.ZERO) == 0 && !hasFee) {
            signUpUser.setRegistrationStatus(needAudit ? -1 : 1);
        } else {
            //需要支付费用，或整单待支付但此人免费
            //如果是审核后缴费，看是否需要审核，如果不用审核直接变成待支付状态，否则需要等待后台审核，此时状态为-1
            //如果没开启审核后缴费，不管要不要审核，下一步都是缴费
            signUpUser.setRegistrationStatus(!signUpInfo.getPayAfterAudit() || !needAudit ? 3 : -1);
        }
        signUpUser.setRegistrationTime(new Date());
        signUpUser.setRequestId(requestId);
        Long memberId = signUpUser.getMemberId();
        if (memberId == null) {
            memberId = memberService.getMemberIdByUserId(signUpUser.getUserId());
            signUpUser.setMemberId(memberId);
        }
        if (signUpUser.getRegistrationStatus() == 1) {
            signUpUser.setExpireTime(signUpInfo.getValidDays() == -1 ? null : DateUtil.offsetDay(new Date(), signUpInfo.getValidDays()));
        }
        if (Lists.newArrayList(1, 3, 4).contains(signUpUser.getRegistrationStatus())) {
            //异步生成签到码
            applicationContext.publishEvent(new ActivityUserScanCodeEvent(signUpUser.getId()));
        }
        if (signUpUser.getSuId() == null) {
            signUpUser.setSuId(signUpInfo.getId());
        }
        // 添加记录到数据库
        insert(signUpUser, signUpInfo);
        publishTrainingStudentEvent(signUpInfo, Collections.singletonList(signUpUser));
        if (!needAudit && Objects.equals(signUpInfo.getType(), SignUpTypeEnum.EXHIBITION.getType())) {
            ensureExhibitionCompany(signUpUser);
        }
        if (signUpInfo.getType() == 1 && CollUtil.isEmpty(signUpUser.getTagIds())) {
            Long tagId = resolveActivityTagId(signUpUser);
            signUpUser.setTagIds(tagId == null ? Collections.emptyList() : Collections.singletonList(tagId));
        }
        // 单位快照确定后再计算默认身份，避免借用账号当前单位。
        publishSignedUpSceneEvent(signUpInfo, Collections.singletonList(signUpUser));
        if (signUpUser.getRegistrationStatus() == 1) {
            userAttendWriteService.syncRegistrationAttendsByIds(Collections.singletonList(signUpUser.getId()));
            //添加到发证队列
            addToCertAward(signUpInfo, signUpUser);
        }
    }

    /**
     * 展品管理依赖单位主体及管理员关系；仅关联本次展会报名，不改变报名人的长期单位档案。
     * 由报名或审核的写事务调用，关联失败时与报名状态一起回滚。
     */
    private void ensureExhibitionCompany(XhySignUpUser signUpUser) {
        String companyName = StrUtil.trimToEmpty(signUpUser.getCompanyName());
        if (StrUtil.isBlank(companyName)) {
            return;
        }
        XhyCompany company = companyService.getExistByCompanyName(signUpUser.getShId(), companyName);
        if (company == null) {
            company = new XhyCompany();
            company.setId(SequenceUtils.getLongSequence());
            company.setShId(signUpUser.getShId());
            company.setCompanyName(companyName);
            company.setAdminId(signUpUser.getUserId());
            company.setCreateTime(new Date());
            company.setUpdateTime(new Date());
            companyService.insert(company);
        } else if (company.getAdminId() == null) {
            // 沿用展会对无管理员单位的认领规则，已有管理员不因他人报名而变更。
            XhyCompany updateCompany = new XhyCompany();
            updateCompany.setId(company.getId());
            updateCompany.setAdminId(signUpUser.getUserId());
            updateCompany.setUpdateTime(new Date());
            companyService.simpleUpdate(updateCompany);
        }
        if (!Objects.equals(signUpUser.getCompanyId(), company.getId())) {
            XhySignUpUser update = new XhySignUpUser();
            update.setId(signUpUser.getId());
            update.setCompanyId(company.getId());
            signUpUserBasicService.updateById(update);
            signUpUser.setCompanyId(company.getId());
        }
    }

    private void saveSignFee(XhySignUpUser signUpUser) {
        Date now = new Date();
        if (CollUtil.isNotEmpty(signUpUser.getMultiFees())) {
            List<XhySignUserFee> list = 
            //上传凭证图片地址
            signUpUser.getMultiFees().stream().map(e -> {
                XhySignUserFee userFee = new XhySignUserFee();
                userFee.setFeeId(e.getFeeId());
                userFee.setSignUserId(signUpUser.getId());
                userFee.setBuyNum(e.getBuyNum());
                userFee.setChangeFee(e.getChangeFee());
                userFee.setOriginalFee(e.getOriginalFee());
                userFee.setShId(signUpUser.getShId());
                userFee.setId(SequenceUtils.getLongSequence());
                userFee.setCreateTime(now);
                userFee.setUpdateTime(now);
                userFee.setProofUrl(e.getProofUrl());
                return userFee;
            }).collect(Collectors.toList());
            signUserFeeMapper.batchInsertSelectiveWithoutGeneratedKeys(list);
        }
    }

    /**
     * 生成导入模板：必填表头标红 + 单选选项列下拉。dropdown 由 appendFieldHeads 顺带产出，保证列号与表头一致
     */
    private String getImportExcel(List<XhyFormField> formFields, List<List<String>> heads, String title, SheetWriteHandler dropdown) {
        Set<String> mustNames = formFields.stream().filter(XhyFormField::getRequired).map(XhyFormField::getFieldName).collect(Collectors.toSet());
        byte[] bytes = ExcelUtils.writeExcel(Collections.emptyList(), title, heads, null, new CellWriteHandler() {
            @Override
            public void afterCellDispose(CellWriteHandlerContext context) {
                // 当前事件会在 数据设置到poi的cell里面才会回调
                // 判断不是头的情况 如果是fill 的情况 这里会==null 所以用true
                if (BooleanUtils.isTrue(context.getHead())) {
                    // 第一个单元格
                    // 只要不是头 一定会有数据 当然fill的情况 可能要context.getCellDataList() ,这个需要看模板，因为一个单元格会有多个 WriteCellData
                    WriteCellData<?> cellData = context.getFirstCellData();
                    // 这里需要去cellData 获取样式
                    // 很重要的一个原因是 WriteCellStyle 和 dataFormatData绑定的 简单的说 比如你加了 DateTimeFormat
                    // ，已经将writeCellStyle里面的dataFormatData 改了 如果你自己new了一个WriteCellStyle，可能注解的样式就失效了
                    // 然后 getOrCreateStyle 用于返回一个样式，如果为空，则创建一个后返回
                    if (mustNames.contains(cellData.getStringValue())) {
                        WriteCellStyle writeCellStyle = cellData.getOrCreateStyle();
                        WriteFont font = new WriteFont();
                        font.setFontHeightInPoints((short) 14);
                        font.setColor(IndexedColors.RED1.getIndex());
                        writeCellStyle.setWriteFont(font);
                        // 这里需要指定 FillPatternType 为FillPatternType.SOLID_FOREGROUND
                        writeCellStyle.setFillPatternType(FillPatternType.SOLID_FOREGROUND);
                    }
                }
                // 这样样式就设置好了 后面有个FillStyleCellWriteHandler 默认会将 WriteCellStyle 设置到 cell里面去 所以可以不用管了
            }
        }, dropdown);
        return cosClientUtils.uploadTmpFile(bytes, CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }

    @Override
    public String getSignUpImportExcel(Integer shId, Long suId) {
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(suId);
        List<XhyFormField> formFields = formService.getFields(shId, signUpInfo.getFormId(), true);
        List<List<String>> heads = new ArrayList<>();
        SheetWriteHandler dropdown = appendFieldHeads(heads, IMPORT_HEAD_NOTE, formFields);
        return getImportExcel(formFields, heads, signUpInfo.getTitle(), dropdown);
    }

    @Override
    public String getSignUpImportExcel(Integer shId, Long userId, Long subjectId, Integer subjectType) {
        XhySignUpInfo signUpInfo = getWxImportSignUpInfo(shId, userId, subjectId, subjectType);
        // 统一复用既有动态模板生成逻辑，保证会员端与秘书处模板字段始终一致。
        return getSignUpImportExcel(shId, signUpInfo.getId());
    }

    @Override
    public List<SignUpUserImportVo> importSignUpInfo(Integer shId, Long subjectId, Integer subjectType, MultipartFile file) throws IOException {
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndShId(shId, subjectId);
        AssertUtils.error(signUpInfo == null, "未找到报名配置信息！");
        List<SignUpUserImportVo> list = new ArrayList<>();
        ExcelReaderBuilder read = EasyExcel.read(file.getInputStream(), new SignUpUserImportListener(list, shId, signUpInfo, formService, userService, memberUserService));
        read.headRowNumber(2);
        read.autoTrim(true);
        read.autoCloseStream(true);
        read.sheet().doReadSync();
        return list;
    }

    @Override
    public List<SignUpUserImportVo> parseSignUpImport(Integer shId, Long userId, Long subjectId, Integer subjectType, MultipartFile file) throws IOException {
        XhySignUpInfo signUpInfo = getWxImportSignUpInfo(shId, userId, subjectId, subjectType);
        validateSignUpImportFile(file);
        return parseSignUpImportFile(shId, signUpInfo, file);
    }

    private XhySignUpInfo getWxImportSignUpInfo(Integer shId, Long userId, Long subjectId, Integer subjectType) {
        AssertUtils.error(shId == null || shId <= 0, "协会参数错误！");
        // @RequestUser 已完成登录态解析，这里只校验登录用户标识存在，避免按导入名单反查用户。
        AssertUtils.error(userId == null || userId <= 0, "请登录后再导入！");
        // 复用多人报名的用户归属校验，禁止登录用户通过修改 shId 跨协会读取报名配置。
        getUserInSh(userId, shId);
        AssertUtils.error(subjectId == null || subjectId <= 0, "subjectId不能为空！");
        AssertUtils.error(subjectType == null, "subjectType不能为空！");
        SignUpTypeEnum signUpType = SignUpTypeEnum.getByType(subjectType);
        AssertUtils.error(signUpType == null || signUpType == SignUpTypeEnum.SKILL_CERTIFICATION, "当前报名类型不支持批量导入！");
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndType(subjectId, subjectType);
        AssertUtils.error(signUpInfo == null || !Objects.equals(signUpInfo.getShId(), shId), "未找到报名配置信息！");
        // 旧配置未设置导入开关时继续允许；模板下载和文件解析共用此限制。
        AssertUtils.error(Boolean.FALSE.equals(signUpInfo.getCanImportRegister()), "当前报名未开启批量导入！");
        // 单位报名同样支持导入，且不受「多人报名」开关约束：任一批量场景开启即允许导入，
        // 避免后台关闭多人报名后单位报名页的导入入口整体不可用。
        AssertUtils.error(!Boolean.TRUE.equals(signUpInfo.getCanMultiRegister()) && !Boolean.TRUE.equals(signUpInfo.getCanCompanyRegister()), "当前报名未开启多人报名或单位报名，无法导入！");
        return signUpInfo;
    }

    private void validateSignUpImportFile(MultipartFile file) {
        AssertUtils.error(file == null || file.isEmpty() || file.getSize() <= 0, "文件为空！");
        AssertUtils.error(file.getSize() > MAX_SIGN_UP_IMPORT_FILE_SIZE, "文件不能超过5MB！");
        String fileName = file.getOriginalFilename();
        boolean supported = StringUtils.endsWithIgnoreCase(fileName, ".xls") || StringUtils.endsWithIgnoreCase(fileName, ".xlsx");
        AssertUtils.error(!supported, "仅支持xls或xlsx格式文件！");
    }

    private List<SignUpUserImportVo> parseSignUpImportFile(Integer shId, XhySignUpInfo signUpInfo, MultipartFile file) throws IOException {
        List<SignUpUserImportVo> list = new ArrayList<>();
        SignUpUserImportListener listener = new SignUpUserImportListener(list, shId, signUpInfo, formService, userService, memberUserService, true, MAX_SIGN_UP_IMPORT_ROWS);
        ExcelReaderBuilder read = EasyExcel.read(file.getInputStream(), listener);
        read.headRowNumber(2);
        read.autoTrim(true);
        read.autoCloseStream(true);
        read.sheet().doReadSync();
        AssertUtils.error(list.isEmpty(), "文件为空，未读取到报名数据！");
        return list;
    }

    /**
     * 报名信息导入：匹配列名-身份证（优先）
     */
    private static final String FIELD_INFO_HEAD_ID_CARD = "身份证";
    /**
     * 报名信息导入：匹配列名-手机号（兜底）
     */
    private static final String FIELD_INFO_HEAD_MOBILE = "手机号";

    @Override
    public String getFieldInfoImportExcel(Integer shId, Long suId) {
        XhySignUpInfo signUpInfo = getFieldInfoSignUpInfo(shId, suId);
        List<XhyFormField> importFields = getFieldInfoImportableFields(shId, signUpInfo.getFormId());
        AssertUtils.error(importFields.isEmpty(), "该活动没有可导入的字段：请先把需要回填的字段在报名设置中设为「用户不可见」");
        // 表头两行（第 1 行提示、第 2 行列名）：匹配键列 + 该活动对 C 端隐藏的字段列
        List<List<String>> heads = new ArrayList<>();
        heads.add(Arrays.asList("匹配键：身份证优先，手机号兜底", FIELD_INFO_HEAD_ID_CARD));
        heads.add(Arrays.asList("匹配键：身份证为空时用手机号匹配", FIELD_INFO_HEAD_MOBILE));
        SheetWriteHandler dropdown = appendFieldHeads(heads, "可回填字段（对 C 端隐藏）", importFields);
        // sheet 名有 31 字符上限，超长直接截断，避免导出报错
        String sheetName = StrUtil.sub(signUpInfo.getTitle() + "报名信息导入模板", 0, 28);
        byte[] bytes = ExcelUtils.writeExcel(Collections.emptyList(), sheetName, heads, null, dropdown);
        return cosClientUtils.uploadTmpFile(bytes, CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }

    @Override
    public List<SignUpFieldInfoImportVo> precheckFieldInfoImport(Integer shId, Long suId, MultipartFile file) throws IOException {
        // 预检只校验不落库，返回逐行匹配情况与值变化
        return parseFieldInfoImport(shId, suId, file);
    }

    @Override
    public SignUpFieldInfoImportResultVo importFieldInfo(Integer shId, Long suId, MultipartFile file, Boolean overwrite, Boolean notify) throws IOException {
        XhySignUpInfo signUpInfo = getFieldInfoSignUpInfo(shId, suId);
        List<XhyFormField> importFields = getFieldInfoImportableFields(shId, signUpInfo.getFormId());
        // 重新解析一遍（与预检同一套逻辑），保证确认时用的就是文件当前内容
        List<SignUpFieldInfoImportVo> rows = parseFieldInfoImport(shId, suId, file);
        Map<Long, XhyFormField> fieldMap = importFields.stream().collect(Collectors.toMap(XhyFormField::getId, e -> e, (a, b) -> a));
        boolean allowOverwrite = Boolean.TRUE.equals(overwrite);
        SignUpFieldInfoImportResultVo result = new SignUpFieldInfoImportResultVo();
        result.setTotal(rows.size());
        result.setRows(rows);
        int success = 0;
        int failed = 0;
        int changedRows = 0;
        List<SignUpFieldInfoImportVo> notifyRows = new ArrayList<>();
        // 1. 先算出每行要写哪些字段（已有值未勾选覆盖的标记 skipped），并按「报名记录+表单页+下标」聚合
        List<XhyFormAnswer> writeList = collectFieldInfoWrites(signUpInfo, fieldMap, rows, allowOverwrite);
        // 2. 一次批量落库：batchUpsertAnswer 内部批量新增/批量更新，并与已有答案合并（不覆盖其它字段）
        try {
            if (!writeList.isEmpty()) {
                formService.batchUpsertAnswer(writeList, true);
            }
        } catch (Exception e) {
            log.error("报名信息导入落库失败，shId：{}，suId：{}，涉及答案记录数：{}", shId, suId, writeList.size(), e);
            // 批量写失败时回退本次写入标记，按行返回失败原因
            rows.stream().filter(row -> Boolean.TRUE.equals(row.getChanged())).forEach(row -> {
                row.setChanged(Boolean.FALSE);
                row.setError("导入失败：" + e.getMessage());
            });
        }
        // 3. 统计结果：错误行/未匹配行计失败，其余计成功；实际写入的计入变化并参与通知
        for (SignUpFieldInfoImportVo row : rows) {
            if (StringUtils.isNotBlank(row.getError()) || !Boolean.TRUE.equals(row.getMatched())) {
                failed++;
                continue;
            }
            success++;
            if (Boolean.TRUE.equals(row.getChanged())) {
                changedRows++;
                notifyRows.add(row);
            }
        }
        result.setSuccess(success);
        result.setFailed(failed);
        result.setChanged(changedRows);
        // 通知失败只记日志，不影响导入结果
        int notified = 0;
        if (Boolean.TRUE.equals(notify) && !notifyRows.isEmpty()) {
            notified = notifyFieldInfoChanged(signUpInfo, notifyRows);
        }
        result.setNotified(notified);
        return result;
    }

    /**
     * 校验活动归属并取回报名配置
     */
    private XhySignUpInfo getFieldInfoSignUpInfo(Integer shId, Long suId) {
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(suId);
        AssertUtils.error(signUpInfo == null || !Objects.equals(signUpInfo.getShId(), shId), "未找到报名配置信息！");
        return signUpInfo;
    }

    /**
     * 可导入字段 = 该活动对 C 端隐藏（onShow=0）且支持导入的字段。
     * 身份证/手机号用作匹配键不作为导入字段；附件类、长文本、地址、子表单、手写签名不支持导入。
     */
    private List<XhyFormField> getFieldInfoImportableFields(Integer shId, Long formId) {
        List<XhyFormField> fields = formService.getFields(shId, formId, false);
        if (CollUtil.isEmpty(fields)) {
            return new ArrayList<>(0);
        }
        return fields.stream().filter(e -> Objects.equals(e.getOnShow(), 0)).filter(e -> !StaticFieldPool.ID_CARD.getFieldProperty().equals(e.getFieldProperty()) && !StaticFieldPool.MOBILE.getFieldProperty().equals(e.getFieldProperty())).filter(e -> e.getParamType() != null && !e.getParamType().contains("Upload") && !"fullInput".equals(e.getParamType()) && !"inputMore".equals(e.getParamType()) && !"address".equals(e.getParamType()) && !FormFieldTypeEnum.SUB_FORM.getCode().equals(e.getParamType()) && !FormFieldTypeEnum.HAND_SIGN.getCode().equals(e.getParamType())).collect(Collectors.toList());
    }

    /**
     * 解析 excel + 匹配报名记录 + 计算值差异（预检与导入共用，保证两次结论一致）
     */
    private List<SignUpFieldInfoImportVo> parseFieldInfoImport(Integer shId, Long suId, MultipartFile file) throws IOException {
        XhySignUpInfo signUpInfo = getFieldInfoSignUpInfo(shId, suId);
        List<XhyFormField> importFields = getFieldInfoImportableFields(shId, signUpInfo.getFormId());
        AssertUtils.error(importFields.isEmpty(), "该活动没有可导入的字段：请先把需要回填的字段在报名设置中设为「用户不可见」");
        List<SignUpFieldInfoImportVo> rows = new ArrayList<>();
        ExcelReaderBuilder read = EasyExcel.read(file.getInputStream(), new SignUpFieldInfoImportListener(rows, importFields));
        read.headRowNumber(2);
        read.autoTrim(true);
        read.autoCloseStream(true);
        read.sheet().doReadSync();
        matchFieldInfoRows(shId, suId, signUpInfo.getFormId(), importFields, rows);
        return rows;
    }

    /**
     * 按身份证优先、手机号兜底匹配本活动的报名记录，并读取原值算出差异
     */
    private void matchFieldInfoRows(Integer shId, Long suId, Long formId, List<XhyFormField> importFields, List<SignUpFieldInfoImportVo> rows) {
        // 1. 匹配键 -> 用户：与代报名导入保持同一口径（先按身份证，再按手机号兜底）
        List<String> idCards = rows.stream().map(SignUpFieldInfoImportVo::getIdCard).filter(StringUtils::isNotBlank).distinct().collect(Collectors.toList());
        List<String> mobiles = rows.stream().map(SignUpFieldInfoImportVo::getMobile).filter(StringUtils::isNotBlank).distinct().collect(Collectors.toList());
        Map<String, XhyUser> idCardUserMap = idCards.isEmpty() ? Collections.emptyMap() : userService.getByIdCards(shId, idCards);
        Map<String, XhyUser> mobileUserMap = mobiles.isEmpty() ? Collections.emptyMap() : userService.getByMobiles(shId, mobiles);
        // 2. 用户 -> 本活动报名记录：行数可能上千，统一用 BatchExecutor 分批查询
        Set<Long> userIds = new LinkedHashSet<>();
        idCardUserMap.values().forEach(e -> userIds.add(e.getId()));
        mobileUserMap.values().forEach(e -> userIds.add(e.getId()));
        List<XhySignUpUser> signUpUsers = userIds.isEmpty() ? new ArrayList<>(0) : BatchExecutor.batch(log, new ArrayList<>(userIds), CallerStackUtil.DEFAULT_BATCH_SIZE, batch -> signUpUserBasicService.findByUserIds(shId, suId, batch));
        Map<Long, List<XhySignUpUser>> signUpUserMap = signUpUsers.stream().collect(Collectors.groupingBy(XhySignUpUser::getUserId));
        for (SignUpFieldInfoImportVo row : rows) {
            // 解析阶段已报错的行保留原错误原因，不再覆盖
            if (StringUtils.isNotBlank(row.getError())) {
                continue;
            }
            XhyUser user;
            if (StringUtils.isNotBlank(row.getIdCard())) {
                row.setMatchKeyType(FIELD_INFO_HEAD_ID_CARD);
                row.setMatchKey(row.getIdCard());
                user = idCardUserMap.get(row.getIdCard());
            } else {
                row.setMatchKeyType(FIELD_INFO_HEAD_MOBILE);
                row.setMatchKey(row.getMobile());
                user = mobileUserMap.get(row.getMobile());
            }
            if (user == null) {
                row.setError("未匹配到该活动的报名记录");
                continue;
            }
            List<XhySignUpUser> matched = signUpUserMap.get(user.getId());
            if (CollUtil.isEmpty(matched)) {
                row.setError("未匹配到该活动的报名记录");
                continue;
            }
            if (matched.size() > 1) {
                // 同一人在本活动有多条报名记录时无法判断改哪条 → 报错跳过，由人工处理
                row.setError("匹配到多条报名记录，无法确定导入对象");
                continue;
            }
            XhySignUpUser signUpUser = matched.get(0);
            row.setMatched(Boolean.TRUE);
            row.setSignUpUserId(signUpUser.getId());
            row.setUserId(signUpUser.getUserId());
            row.setUserName(user.getUsername());
        }
        // 3. 批量读已有答案，算出每个字段的差异
        List<Long> recordIds = rows.stream().filter(e -> Boolean.TRUE.equals(e.getMatched())).map(SignUpFieldInfoImportVo::getSignUpUserId).distinct().collect(Collectors.toList());
        Map<Long, List<XhyFormAnswer>> answerMap = recordIds.isEmpty() ? Collections.emptyMap() : BatchExecutor.batch(log, recordIds, CallerStackUtil.DEFAULT_BATCH_SIZE, batch -> formService.getAnsByRecordIds(shId, formId, batch)).stream().collect(Collectors.groupingBy(XhyFormAnswer::getRecordId));
        Map<Long, XhyFormField> fieldMap = importFields.stream().collect(Collectors.toMap(XhyFormField::getId, e -> e, (a, b) -> a));
        for (SignUpFieldInfoImportVo row : rows) {
            if (!Boolean.TRUE.equals(row.getMatched())) {
                continue;
            }
            fillFieldInfoDiff(row, fieldMap, answerMap.get(row.getSignUpUserId()));
        }
    }

    /**
     * 组装行内字段差异：原值取报名表单已存答案，新值取 excel 填写值
     */
    private void fillFieldInfoDiff(SignUpFieldInfoImportVo row, Map<Long, XhyFormField> fieldMap, List<XhyFormAnswer> answers) {
        boolean changed = false;
        List<SignUpFieldInfoImportItemVo> items = new ArrayList<>();
        for (Map.Entry<Long, String> entry : row.getRawValues().entrySet()) {
            XhyFormField field = fieldMap.get(entry.getKey());
            if (field == null) {
                continue;
            }
            String oldValue = StringUtils.trimToEmpty(getStoredAnswerValue(answers, field));
            String newValue = StringUtils.trimToEmpty(entry.getValue());
            SignUpFieldInfoImportItemVo item = new SignUpFieldInfoImportItemVo();
            item.setFieldId(field.getId());
            item.setFieldName(field.getFieldName());
            item.setOldValue(oldValue);
            item.setNewValue(newValue);
            // 记录原答案行所在的页与下标：批量更新时按「记录+页+下标」命中同一条答案，避免写错行或产生重复行
            XhyFormAnswer targetAnswer = resolveAnswerTarget(answers, field);
            item.setPageId(targetAnswer != null ? targetAnswer.safePageId() : (field.getPageId() == null ? 0L : field.getPageId()));
            item.setIdx(targetAnswer != null ? targetAnswer.safeIdx() : 1);
            // 仅大小写/首尾空格差异不算变化，避免无意义的覆盖与通知
            boolean diff = !StringUtils.equalsIgnoreCase(oldValue, newValue);
            item.setChanged(diff);
            if (diff) {
                changed = true;
            }
            items.add(item);
        }
        row.setItems(items);
        row.setChanged(changed);
    }

    /**
     * 取报名表单已存答案：按 answer_map_key 取，兼容历史用字段 id 作为 key 的数据；多页合并取第一个有值的
     */
    private String getStoredAnswerValue(List<XhyFormAnswer> answers, XhyFormField field) {
        if (CollUtil.isEmpty(answers)) {
            return "";
        }
        for (XhyFormAnswer answer : answers) {
            if (answer.getAnswer() == null) {
                continue;
            }
            List<FormAnswerItem> items = answer.getAnswer().get(field.getAnswerMapKey());
            if (CollUtil.isEmpty(items)) {
                items = answer.getAnswer().get(field.getId().toString());
            }
            if (CollUtil.isNotEmpty(items)) {
                return items.stream().map(FormAnswerItem::getAnswer).filter(Objects::nonNull).collect(Collectors.joining(","));
            }
        }
        return "";
    }

    /**
     * 定位字段原答案所在的答案行：先按字段答案 key 命中，再按字段所属页匹配，最后退化到唯一答案行
     */
    private XhyFormAnswer resolveAnswerTarget(List<XhyFormAnswer> answers, XhyFormField field) {
        if (CollUtil.isEmpty(answers)) {
            return null;
        }
        for (XhyFormAnswer answer : answers) {
            if (answer.getAnswer() == null) {
                continue;
            }
            if (answer.getAnswer().containsKey(field.getAnswerMapKey()) || answer.getAnswer().containsKey(field.getId().toString())) {
                return answer;
            }
        }
        long fieldPageId = field.getPageId() == null ? 0L : field.getPageId();
        return answers.stream().filter(e -> e.safePageId() == fieldPageId).findFirst().orElse(answers.size() == 1 ? answers.get(0) : null);
    }

    /**
     * 收集本次要写入的答案，聚合成批量更新对象：同一报名记录同一表单页的多个字段合并为一条，
     * 全程只在最后调用一次 {@code batchUpsertAnswer} 落库（避免循环内逐字段写库）。
     *
     * <p>ignoreEmpty=true 保证空值不覆盖已有值；已有值且未勾选覆盖的字段标记 skipped 后跳过。</p>
     */
    private List<XhyFormAnswer> collectFieldInfoWrites(XhySignUpInfo signUpInfo, Map<Long, XhyFormField> fieldMap, List<SignUpFieldInfoImportVo> rows, boolean allowOverwrite) {
        // key = 报名记录id:表单页id:页内下标，与 batchUpsertAnswer 的匹配维度保持一致
        Map<String, XhyFormAnswer> writeMap = new LinkedHashMap<>();
        for (SignUpFieldInfoImportVo row : rows) {
            boolean written = false;
            for (SignUpFieldInfoImportItemVo item : row.getItems()) {
                if (!Boolean.TRUE.equals(item.getChanged())) {
                    continue;
                }
                if (StringUtils.isNotBlank(item.getOldValue()) && !allowOverwrite) {
                    // 已有值且未勾选覆盖：保留原值，标记为已存在跳过（不是错误；changed 仍表示「值与原值不同」）
                    item.setSkipped(Boolean.TRUE);
                    continue;
                }
                XhyFormField field = fieldMap.get(item.getFieldId());
                List<FormAnswerItem> answerItems = row.getFieldAnswers().get(item.getFieldId());
                if (field == null || CollUtil.isEmpty(answerItems)) {
                    continue;
                }
                Long pageId = item.getPageId();
                Integer idx = item.getIdx() == null ? 1 : item.getIdx();
                String key = row.getSignUpUserId() + ":" + pageId + ":" + idx;
                XhyFormAnswer formAnswer = writeMap.computeIfAbsent(key, k -> {
                    XhyFormAnswer answer = new XhyFormAnswer();
                    answer.setShId(signUpInfo.getShId());
                    answer.setFormId(signUpInfo.getFormId());
                    answer.setUserId(row.getUserId());
                    answer.setRecordId(row.getSignUpUserId());
                    answer.setPageId(pageId);
                    answer.setIdx(idx);
                    answer.setAnswers(new ArrayList<>());
                    return answer;
                });
                // 只提交本次变更的字段，落库时与已有答案合并，其它字段不受影响
                FormFieldBo fieldBo = field.trans2Bo();
                fieldBo.setIdx(idx);
                fieldBo.setAnswerItems(answerItems);
                formAnswer.getAnswers().add(fieldBo);
                written = true;
            }
            row.setChanged(written);
        }
        return new ArrayList<>(writeMap.values());
    }

    /**
     * 通知值真正发生变化的学员：按人去重、只发变化者，发送失败只记日志不阻塞导入
     */
    private int notifyFieldInfoChanged(XhySignUpInfo signUpInfo, List<SignUpFieldInfoImportVo> rows) {
        try {
            SystemMessageTypeEnum messageTypeEnum = SystemMessageTypeEnum.SIGN_UP_FIELD_INFO_UPDATE;
            VarReplaceBo replaceBo = VarReplaceBo.builder().activityName(signUpInfo.getTitle()).content(messageTypeEnum.getSmsContent()).build();
            // 同一人本次导入命中多行时只发 1 条
            Map<Long, SignUpFieldInfoImportVo> userRowMap = new LinkedHashMap<>();
            for (SignUpFieldInfoImportVo row : rows) {
                if (row.getUserId() != null) {
                    userRowMap.putIfAbsent(row.getUserId(), row);
                }
            }
            if (userRowMap.isEmpty()) {
                return 0;
            }
            List<XhyUserMessage> messageList = userRowMap.values().stream().map(e -> {
                XhyUserMessage message = new XhyUserMessage();
                message.setShId(signUpInfo.getShId());
                message.setUserId(e.getUserId());
                message.setLinkId(signUpInfo.getSubjectId());
                message.setTitle(messageTypeEnum.getTitle());
                message.setType(messageTypeEnum.getType());
                message.setSmsContent(replaceBo.formatContent());
                return message;
            }).collect(Collectors.toList());
            // 一次批量取用户，避免循环查库
            Map<Long, XhyUser> userMap = userService.getByIds(new ArrayList<>(userRowMap.keySet()));
            subscribeTemplateService.batchPush(signUpInfo.getShId(), messageTypeEnum.getType(), messageList, ReceiptSendTypeEnum.ALL.getId(), userMap);
            return messageList.size();
        } catch (Exception e) {
            log.error("报名信息更新通知发送失败，suId：{}", signUpInfo.getId(), e);
            return 0;
        }
    }

    /**
     * 追加两行表头（第 1 行提示、第 2 行列名），并在同一趟里产出单选选项列的下拉。
     * 列号直接取 heads.size()，与表头天然对齐，不会出现下拉挂错列。
     */
    private SheetWriteHandler appendFieldHeads(List<List<String>> heads, String note, List<XhyFormField> fields) {
        Map<Integer, List<String>> optionMap = new HashMap<>();
        Set<Integer> lenientColumns = new HashSet<>();
        for (XhyFormField field : fields) {
            String paramType = field.getParamType();
            // 这些类型前端处理起来比较麻烦，先不支持导入
            if (paramType == null || paramType.contains("Upload") || "fullInput".equals(paramType) || "inputMore".equals(paramType) || "address".equals(paramType)) {
                continue;
            }
            int columnIndex = heads.size();
            heads.add(Arrays.asList(note, field.getFieldName()));
            List<String> labels = singleSelectLabels(field);
            if (labels == null) {
                continue;
            }
            optionMap.put(columnIndex, labels);
            // 选项带输入框（如「其他____」）时要允许「选项⏎补充说明」两段式手输，该列改用非严格下拉
            if (field.getOption().stream().anyMatch(option -> Objects.equals(option.getI(), 1))) {
                lenientColumns.add(columnIndex);
            }
        }
        return optionDropdown(optionMap, lenientColumns);
    }

    /**
     * 单选（radio/select）列的选项文案；不能安全内联时返回 null，该列就不加下拉。
     * 文案必须原样使用（导入端按文案精确匹配），所以只去空文案，不做去空格等改写。
     */
    private List<String> singleSelectLabels(XhyFormField field) {
        String paramType = field.getParamType();
        // 多选不处理：Excel/WPS 原生下拉无法在一个单元格里多选
        boolean singleSelect = FormFieldTypeEnum.RADIO.getCode().equals(paramType) || FormFieldTypeEnum.SELECT.getCode().equals(paramType);
        if (!singleSelect || CollUtil.isEmpty(field.getOption())) {
            return null;
        }
        List<String> labels = field.getOption().stream().map(FormOption::getT).filter(StringUtils::isNotBlank).distinct().collect(Collectors.toList());
        int length = 0;
        for (String label : labels) {
            // 含英文逗号会被 Excel 拆成两项、含双引号会破坏公式，这类列一律不加下拉
            if (label.indexOf(',') >= 0 || label.indexOf('\"') >= 0) {
                return null;
            }
            length += label.length() + 1;
        }
        return labels.isEmpty() || length > MAX_INLINE_OPTION_LENGTH ? null : labels;
    }

    /**
     * 单选选项列下拉：只挂配置正常的列；出问题只丢下拉，不能连累模板生成
     */
    private SheetWriteHandler optionDropdown(Map<Integer, List<String>> optionMap, Set<Integer> lenientColumns) {
        return new SheetWriteHandler() {
            @Override
            public void afterSheetCreate(SheetWriteHandlerContext context) {
                if (optionMap.isEmpty()) {
                    return;
                }
                Sheet sheet = context.getWriteSheetHolder().getSheet();
                try {
                    for (Map.Entry<Integer, List<String>> entry : optionMap.entrySet()) {
                        DataValidationHelper helper = sheet.getDataValidationHelper();
                        DataValidationConstraint constraint = helper.createExplicitListConstraint(entry.getValue().toArray(new String[0]));
                        // 数据从第 3 行起（两行表头不能覆盖）到第 10001 行；允许空单元格，必填与否由导入端校验
                        DataValidation validation = helper.createValidation(constraint, new CellRangeAddressList(2, 10000, entry.getKey(), entry.getKey()));
                        validation.setEmptyCellAllowed(true);
                        if (lenientColumns.contains(entry.getKey())) {
                            validation.setShowErrorBox(false);
                            validation.setShowPromptBox(true);
                            validation.createPromptBox("可选值", "请优先从下拉中选择；需补充说明时，请在选项后用换行填写。");
                        } else {
                            validation.setShowErrorBox(true);
                            validation.setErrorStyle(DataValidation.ErrorStyle.STOP);
                            validation.createErrorBox("只能下拉选择", "该列只能从下拉列表中选择，请勿手工输入其它内容。");
                        }
                        sheet.addValidationData(validation);
                    }
                } catch (Exception e) {
                    // 下拉只是填写引导：ExcelUtils 出错会返回空文件，那比没有下拉严重得多
                    log.error("生成导入模板下拉失败，已跳过下拉，列：{}", optionMap.keySet(), e);
                }
            }
        };
    }

    private Long getActivityTagId(Long memberId) {
        if (memberId == null || memberId == 0) {
            return null;
        }
        ActivityTagBo activityTag = null;
        try {
            XhyMember member = memberService.getMemberById(memberId);
            activityTag = activityTagReadSpi.findByJobId(member.getShId(), member.getJobId());
        } catch (Exception e) {
            log.error("根据jobId获取活动标签ID异常：{}", e.getMessage());
        }
        return activityTag != null ? activityTag.getId() : null;
    }

    /**
     * 个人会籍职务优先；无会籍时用本场单位会员职务。
     */
    private Long resolveActivityTagId(XhySignUpUser signUpUser) {
        Long memberId = signUpUser.getMemberId();
        if (memberId != null && memberId > 0) {
            return getActivityTagId(memberId);
        }
        if (signUpUser.getCompanyMemberId() != null) {
            return signUpUser.getCompanyMemberId() > 0 ? getActivityTagId(signUpUser.getCompanyMemberId()) : null;
        }
        Long companyId = signUpUser.getCompanyId();
        if (companyId == null || companyId <= 0) {
            return null;
        }
        XhyMember companyMember = memberService.getByCompanyId(companyId);
        return companyMember == null ? null : getActivityTagId(companyMember.getId());
    }

    private XhySignUpRequest doRegisterWithCode(XhySignUpUser signUpUser, Long codeId, XhySignUpInfo signUpInfo, Long memberId) {
        // 先按 codeId「无锁读」报名请求用于构造报名数据；真正的名额核销挪到方法末尾（见下方 useCode 调用），
        // 避免 xhy_sign_up_code 那行的行锁从"事务开头"一直持有到提交 —— 否则同一企业码并发报名会被串行化
        XhySignUpRequest request = signUpRequestService.getRequestByCodeId(codeId);
        AssertUtils.error(request == null, "企业码错误或名额已用完！");
        AssertUtils.error(!Objects.equals(request.getSuId(), signUpInfo.getId()) || !Objects.equals(request.getShId(), signUpInfo.getShId()), "企业码不属于当前活动！");
        AssertUtils.error(!Objects.equals(request.getAuditStatus(), SignUpAuditStatusEnum.APPROVE.getType()), "企业码尚未审核通过！");
        signUpUser.setRegistrationId(Objects.equals(request.getPyId(), -1) ? -2 : request.getUserId());
        if (request.getPyId() != null && request.getPyId() > 0) {
            TkPayNotify notify = payNotifyService.getById(request.getPyId());
            AssertUtils.error(notify == null || !Objects.equals(notify.getPayStatus(), 1), "企业码订单尚未支付完成！");
            AssertUtils.error(request.getBuyNum() == null || request.getBuyNum() <= 0, "企业码名额配置异常！");
            signUpUser.setCost(notify.getTotalFee().divide(BigDecimal.valueOf(request.getBuyNum()), 2, RoundingMode.HALF_EVEN));
        } else if (!Objects.equals(request.getPyId(), -1)) {
            AssertUtils.error(hasPositiveRequestFee(request.getId()), "企业码订单尚未支付完成！");
        }
        XhyUser user = userService.getById(signUpUser.getUserId());
        signUpUser.setRegistrationStatus(1);
        signUpUser.setRegistrationTime(new Date());
        signUpUser.setCreateTime(new Date());
        signUpUser.setShId(user.getShId());
        signUpUser.setUpdateTime(new Date());
        signUpUser.setExpireTime(signUpInfo.getValidDays() == -1 ? null : DateUtil.offsetDay(new Date(), signUpInfo.getValidDays()));
        signUpUser.setMemberId(memberId);
        signUpUser.setRequestId(request.getId());
        if (signUpUser.getSuId() == null) {
            signUpUser.setSuId(signUpInfo.getId());
        }
        signUpUser.setSubjectId(signUpInfo.getSubjectId());
        insert(signUpUser, signUpInfo);
        // 企业码报名已成功落库后发布事实事件，由培训域在提交后幂等写入学员表。
        publishTrainingStudentEvent(signUpInfo, Collections.singletonList(signUpUser));
        if (signUpInfo.getType() == 1 && CollUtil.isEmpty(signUpUser.getTagIds())) {
            Long tagId = resolveActivityTagId(signUpUser);
            signUpUser.setTagIds(tagId == null ? Collections.emptyList() : Collections.singletonList(tagId));
        }
        //活动议程/标签联动交给 activity 域处理
        publishSignedUpSceneEvent(signUpInfo, Collections.singletonList(signUpUser));
        //异步生成签到码
        applicationContext.publishEvent(new ActivityUserScanCodeEvent(signUpUser.getId()));
        //保存活动费用
        saveSignFee(request, signUpUser);
        //添加到发证队列
        addToCertAward(signUpInfo, signUpUser);
        userAttendWriteService.syncRegistrationAttendsByIds(Collections.singletonList(signUpUser.getId()));
        // 末尾再原子核销企业码名额（update xhy_sign_up_code set available_num = available_num - 1
        // where available_num > 0 and deleted = 0 and id = #{codeId}）：影响 0 行说明名额已被并发抢完，
        // 抛异常让整个报名事务回滚（提示语与改造前一致）；行锁只需持有到本次提交
        return signUpRequestService.useCode(codeId);
    }

    private void addToCertAward(XhySignUpInfo signUpInfo, XhySignUpUser signUpUser) {
        signUpCertService.addToCertAward(signUpInfo, signUpUser);
    }

    private void saveSignFee(XhySignUpRequest request, XhySignUpUser signUpUser) {
        Date now = new Date();
        //获取报名的票种信息
        List<XhySignRequestFee> requestFees = signUpRequestService.getRequestFeeByRequestId(request.getId());
        List<XhySignUserFee> list = requestFees.stream().map(e -> {
            XhySignUserFee userFee = new XhySignUserFee();
            userFee.setFeeId(e.getFeeId());
            userFee.setSignUserId(signUpUser.getId());
            userFee.setBuyNum(e.getBuyNum() / request.getBuyNum());
            userFee.setChangeFee(e.getTotalFee().divide(new BigDecimal(e.getBuyNum()), 2, RoundingMode.HALF_EVEN));
            userFee.setShId(signUpUser.getShId());
            userFee.setId(SequenceUtils.getLongSequence());
            userFee.setCreateTime(now);
            userFee.setUpdateTime(now);
            return userFee;
        }).collect(Collectors.toList());
        if (!list.isEmpty()) {
            signUserFeeMapper.batchInsertSelectiveWithoutGeneratedKeys(list);
        }
    }

    private void validRegistration(Boolean live, XhySignUpInfo signUpInfo, List<XhySignUpUser> signUpUsers, Long userId, Long memberId, Integer codeNum, Integer subjectType, Boolean isGivenCode) {
        validRegistration(live, signUpInfo, signUpUsers, userId, memberId, codeNum, subjectType, isGivenCode, false);
    }

    private void validRegistration(Boolean live, XhySignUpInfo signUpInfo, List<XhySignUpUser> signUpUsers, Long userId, Long memberId, Integer codeNum, Integer subjectType, Boolean isGivenCode, boolean enforceNeedProof) {
        validRegistration(live, signUpInfo, signUpUsers, userId, memberId, codeNum, subjectType, isGivenCode, enforceNeedProof, false);
    }

    private void validRegistration(Boolean live, XhySignUpInfo signUpInfo, List<XhySignUpUser> signUpUsers, Long userId, Long memberId, Integer codeNum, Integer subjectType, Boolean isGivenCode, boolean enforceNeedProof, boolean companyMemberEligible) {
        if (signUpInfo == null) {
            throw new ValidateException("未找到报名配置！");
        }
        if (!live && signUpInfo.getStartTime() != null && signUpInfo.getStartTime().after(new Date())) {
            throw new ValidateException("报名尚未开始！");
        }
        if (!live && signUpInfo.getEndTime() != null && signUpInfo.getEndTime().before(new Date())) {
            throw new ValidateException("报名时间已截止！");
        }
        // 报名缴费时段：用户端报名一律按每天时段拦截（含免费报名、单位预报名）；
        // 管理端代报名走 batchSignUpByAdmin，不经过本方法；
        // 现场扫码进入的报名完全豁免该时段（现场报到不受"每天时段"限制），非现场入口照旧拦
        if (!Boolean.TRUE.equals(live)) {
            RegPayTimeUtils.assertCanRegister(signUpInfo);
        }
        boolean isMember = companyMemberEligible || memberService.getIsMember(userId, false);
        if ((signUpInfo.getNeedAudit() == 3 || signUpInfo.getNeedAudit() == 4) && !isMember) {
            throw new ValidateException("活动仅限会员参加，请先申请入会成为会员或者续交会费！");
        }
        // 企业码 跳过校验费用
        if (!isGivenCode) {
            validFee(signUpUsers, signUpInfo, enforceNeedProof);
        }
        if (signUpInfo.getRegistrationLimit() != null && !isGivenCode) {
            // 活动已报名且通过审核的人数（培训再扣掉「报名人都已过期」的历史报名占位，与支付校验共用同一口径）
            int registrationAlready = signUpUserBasicService.getEffectiveRegisterAlreadyNum(signUpInfo.getShId(), signUpInfo.getId(), signUpInfo.getType());
            // 判断人数是否超出
            if (registrationAlready + signUpUsers.size() > signUpInfo.getRegistrationLimit()) {
                throw new ValidateException("现有报名人数已满");
            }
            if (registrationAlready + codeNum > signUpInfo.getRegistrationLimit()) {
                throw new ValidateException("现有报名人数已满");
            }
        }
        for (XhySignUpUser activityUser : signUpUsers) {
            if (activityUser.getUserId() == null || activityUser.getUserId() == 0) {
                log.error("=====报名数据未生成userId:{},提交人：{},suId:{}", activityUser.getMobile(), userId, signUpInfo.getId());
                continue;
            }
            //如果报名设置了黑名单，则黑名单中的人无法提交
            if (signUpInfo.getBlacklistTag() != -1) {
                checkUserTag(activityUser, signUpInfo.getBlacklistTag());
            }
            //判断活动报名状态
            XhySignUpUser exist = signUpUserBasicService.getUserLastSignUp(signUpInfo.getShId(), signUpInfo.getId(), activityUser.getUserId());
            if (exist != null) {
                if (exist.getRegistrationStatus() >= 1 && (exist.getExpireTime() == null || exist.getExpireTime().after(new Date()))) {
                    throw new ValidateException("提交失败，" + activityUser.getUsername() + "已报名，请勿重复操作！");
                }
                if (exist.getRegistrationStatus() == -1) {
                    throw new ValidateException("提交失败，" + activityUser.getUsername() + "已报名，请耐心等待秘书处审核！");
                }
                // 对公待复核(4)尚未落成已报名，同样不能重复提交，否则会出现两条并行报名单
                if (exist.getRegistrationStatus() == RegistrationStatusEnum.WAIT_PAY_AUDIT.getStatus()) {
                    throw new ValidateException("提交失败，" + activityUser.getUsername() + "已提交报名并上传转账凭证，请等待财务确认到账！");
                }
                if (exist.getRegistrationStatus() == 0) {
                    XhySignUpRequest signUpRequest = signUpRequestService.getRequestById(exist.getRequestId());
                    if (signUpRequest != null && signUpRequest.getPyId() > 0) {
                        TkPayNotify notify = payNotifyService.getById(signUpRequest.getPyId());
                        if (notify.getRefundStatus().equals(RefundStatusEnum.WAIT_REFUND.getStatus())) {
                            throw new ValidateException("提交失败，" + activityUser.getUsername() + "的报名等待退款中，请耐心等待秘书处审核！");
                        }
                    }
                }
            }
        }
        if (subjectType == SignUpTypeEnum.EXHIBITION.getType()) {
            //展会报名校验
            SpringUtil.publishEvent(new ExhibitionRegistrationRegistrationEvent(signUpInfo.getShId(), signUpUsers.stream().map(XhySignUpUser::getId).collect(java.util.stream.Collectors.toList()), userId, memberId, signUpInfo.getId()));
        }
    }

    @Override
    public void validCompanyPreFinalize(XhySignUpInfo signUpInfo, List<XhySignUpUser> signUpUsers, boolean isLive, boolean mmsSelfService) {
        if (signUpInfo == null) {
            throw new ValidateException("未找到报名配置！");
        }
        if (!isLive && signUpInfo.getStartTime() != null && signUpInfo.getStartTime().after(new Date())) {
            throw new ValidateException("报名尚未开始！");
        }
        if (!isLive && signUpInfo.getEndTime() != null && signUpInfo.getEndTime().before(new Date())) {
            throw new ValidateException("报名时间已截止！");
        }
        RegPayTimeUtils.assertCanRegister(signUpInfo);
        for (XhySignUpUser signUpUser : signUpUsers) {
            if (signUpUser == null || signUpUser.getUserId() == null || signUpUser.getUserId() <= 0) {
                throw new ValidateException("预报名人员账号异常，请刷新后重试！");
            }
            // 批量转正式时，若报名人员自身不是会员但所代表预报名单位是有效单位会员，同样认可其会员准入资格。
            boolean memberOnly = signUpInfo.getNeedAudit() == 3 || signUpInfo.getNeedAudit() == 4;
            if (memberOnly && !memberService.getIsMember(signUpUser.getUserId(), false) && !isCompanyActiveMember(signUpInfo.getShId(), signUpUser.getCompanyId())) {
                throw new ValidateException("报名人员：" + signUpUser.getUsername() + " 不是会员，活动仅限会员参加！");
            }
            if (mmsSelfService) {
                assertNeedCert(signUpInfo, signUpUser.getUserId(), signUpUser.getUsername());
            }
        }
        if (signUpInfo.getRegistrationLimit() != null) {
            int registrationAlready = signUpUserBasicService.getEffectiveRegisterAlreadyNum(signUpInfo.getShId(), signUpInfo.getId(), signUpInfo.getType());
            if (registrationAlready + signUpUsers.size() > signUpInfo.getRegistrationLimit()) {
                throw new ValidateException("现有报名人数已满");
            }
        }
        validFee(signUpUsers, signUpInfo, mmsSelfService);
    }

    /**
     * 报名所需证书校验。与会员端 certUtils 保持一致：证书查询异常只记录日志并放行，
     * 查询成功但没有有效证书时拒绝。仅 MMS 新入口调用；旧 WX/mina 多人、单位预报名保持原操作人校验口径。
     * Console 未选择证书时默认落库 need_cert_id = 0，因此 null 或 <= 0 均视为无证书门槛。
     */
    private void assertNeedCert(XhySignUpInfo signUpInfo, Long userId, String username) {
        if (signUpInfo == null || signUpInfo.getNeedCertId() == null || signUpInfo.getNeedCertId() <= 0) {
            return;
        }
        List<ZpMemberCert> memberCerts;
        try {
            memberCerts = memberCertService.getEffectiveMemberCertByUserId(signUpInfo.getNeedCertId(), userId);
        } catch (Exception e) {
            log.warn("报名证书校验异常，按会员端兼容口径放行：shId={}, suId={}, userId={}, certId={}", signUpInfo.getShId(), signUpInfo.getId(), userId, signUpInfo.getNeedCertId(), e);
            return;
        }
        if (CollUtil.isEmpty(memberCerts)) {
            String namePrefix = StringUtils.isNotBlank(username) ? "报名人员「" + username + "」" : "";
            String certSuffix = StringUtils.isNotBlank(signUpInfo.getNeedCertName()) ? "（" + signUpInfo.getNeedCertName() + "）" : "";
            throw new ValidateException(namePrefix + "未拥有报名所需证书" + certSuffix + "，无法报名！");
        }
    }

    private void checkUserTag(XhySignUpUser signUpUser, Integer blacklistTag) {
        List<Integer> userTags = tagService.getTagIdsBySubjectId(signUpUser.getUserId(), 3);
        AssertUtils.error(userTags.contains(blacklistTag), "报名失败，" + signUpUser.getUsername() + "无法参与此活动！");
    }

    /**
     * 校验附加费用必选（企业码购买等无报名人员列表场景）
     */
    private void validAddFeeRequired(XhySignUpInfo signUpInfo, List<MultiFeeDto> multiFees, String username) {
        if (!Boolean.TRUE.equals(signUpInfo.getAddFeeRequired())) {
            return;
        }
        List<XhySignUpFee> feeList = signUpInfoService.getOnlineFeeList(signUpInfo.getId(), signUpInfo.getShId());
        feeList.removeIf(e -> e.getFeeType() != null && e.getFeeType() == -1);
        Map<Long, XhySignUpFee> feeMap = feeList.stream().collect(Collectors.toMap(XhySignUpFee::getId, e -> e, (a, b) -> a));
        validAddFeeRequired(feeMap, multiFees, username);
    }

    /**
     * 存在上线附加费且开启必选时，multiFees 至少包含一项 feeType > 0
     */
    private void validAddFeeRequired(Map<Long, XhySignUpFee> feeMap, List<MultiFeeDto> multiFees, String username) {
        boolean hasOnlineAddFee = feeMap.values().stream().anyMatch(e -> e.getFeeType() != null && e.getFeeType() > 0);
        if (!hasOnlineAddFee) {
            return;
        }
        boolean selected = CollUtil.isNotEmpty(multiFees) && multiFees.stream().anyMatch(f -> {
            XhySignUpFee fee = feeMap.get(f.getFeeId());
            return fee != null && fee.getFeeType() != null && fee.getFeeType() > 0;
        });
        if (!selected) {
            String prefix = StringUtils.isNotBlank(username) ? "报名人员：" + username + "," : "";
            throw new ValidateException(prefix + "请至少选择一项附加费用！");
        }
    }

    private void validFee(List<XhySignUpUser> signUpUsers, XhySignUpInfo signUpInfo) {
        validFee(signUpUsers, signUpInfo, false);
    }

    private void validFee(List<XhySignUpUser> signUpUsers, XhySignUpInfo signUpInfo, boolean enforceNeedProof) {
        // 仅校验上线票种；空列表（含全部下线）与历史一致，按免费活动放行
        List<XhySignUpFee> feeList = signUpInfoService.getOnlineFeeList(signUpInfo.getId(), signUpInfo.getShId());
        //移除补考费用
        feeList.removeIf(e -> e.getFeeType() == -1);
        if (feeList.isEmpty()) {
            return;
        }
        Map<Long, XhySignUpFee> feeMap = feeList.stream().collect(Collectors.toMap(XhySignUpFee::getId, e -> e));
        signUpUsers.stream().filter(e -> CollUtil.isEmpty(e.getMultiFees())).findAny().ifPresent(e -> {
            throw new ValidateException("报名人员：" + e.getUsername() + ",未选择报名费用！");
        });
        signUpUsers.stream().filter(e -> e.getMultiFees().stream().anyMatch(fee -> !feeMap.containsKey(fee.getFeeId()))).findAny().ifPresent(e -> {
            throw new ValidateException("报名人员：" + e.getUsername() + ",选择的票种已下线，请重新选择！");
        });
        //报名费用只能选择一项
        signUpUsers.stream().filter(e -> {
            long count = e.getMultiFees().stream().filter(f -> feeMap.get(f.getFeeId()).getFeeType() == 0).count();
            return count != 1;
        }).findAny().ifPresent(e -> {
            throw new ValidateException("报名人员：" + e.getUsername() + ",报名费只能选择一项");
        });
        if (enforceNeedProof) {
            // MMS 新入口要求逐费用上传凭证；旧 WX/旧 mina 多人页没有凭证采集，保持兼容。
            for (XhySignUpUser signUpUser : signUpUsers) {
                for (MultiFeeDto multiFee : signUpUser.getMultiFees()) {
                    XhySignUpFee fee = feeMap.get(multiFee.getFeeId());
                    if (fee != null && Boolean.TRUE.equals(fee.getNeedProof()) && StringUtils.isBlank(multiFee.getProofUrl())) {
                        throw new ValidateException("报名人员：" + signUpUser.getUsername() + ",费用：" + fee.getFeeName() + "，请上传凭证后再提交！");
                    }
                }
            }
        }
        // 附加费用必选：存在上线附加费时，每人至少选择一项 feeType > 0
        if (Boolean.TRUE.equals(signUpInfo.getAddFeeRequired())) {
            signUpUsers.forEach(e -> validAddFeeRequired(feeMap, e.getMultiFees(), e.getUsername()));
        }
    }

    private XhySignUpUser getActUserByMobile(Integer shId, Long suId, String mobile) {
        XhyUser user = userService.getOneByMobileWithoutMemberInfo(shId, mobile);
        if (user == null) {
            return null;
        }
        ZPExample example = new ZPExample(XhySignUpUser.class);
        example.or().andEqualTo("suId", suId).andEqualTo("userId", user.getId()).andEqualTo("deleted", 0);
        return signUpUserMapper.selectByExampleLimitOne(example);
    }

    private int getRegistrationCountByRequestId(Integer shId, Long requestId) {
        ZPExample example = new ZPExample(XhySignUpUser.class);
        example.or().andEqualTo("requestId", requestId).andEqualTo("shId", shId).andEqualTo("deleted", 0).andGreaterThanOrEqualTo("registrationStatus", 1);
        return signUpUserMapper.selectCountByExample(example);
    }

    private void setFormAnswer(XhySignUpInfo signUpInfo, List<XhySignUpUser> signUpUsers) {
        List<Long> signUserIds = signUpUsers.stream().map(XhySignUpUser::getId).collect(Collectors.toList());
        List<XhyFormAnswer> answerList = formService.getAnsByRecordIds(signUpInfo.getShId(), signUpInfo.getFormId(), signUserIds);
        Map<Long, XhyFormAnswer> answerMap = answerList.stream().collect(Collectors.toMap(XhyFormAnswer::getRecordId, e -> e, (a, b) -> a));
        List<Long> subFormIds = answerList.stream().flatMap(answer -> answer.getAnswers().stream()).filter(field -> Objects.equals(field.getParamType(), FormFieldTypeEnum.SUB_FORM.getCode())).map(FormFieldBo::getRefForm).filter(id -> id != null && id > 0).distinct().collect(Collectors.toList());
        Map<Long, Map<Long, List<PageFieldBo>>> subAnswersByForm = new HashMap<>();
        // 子表单按引用表单和原报名人员记录存储；每个引用表单一次查齐，保留各人员的份数与顺序。
        for (Long subFormId : subFormIds) {
            List<XhyFormAnswer> subAnswers = formService.getAnsByRecordIds(signUpInfo.getShId(), subFormId, signUserIds);
            subAnswersByForm.put(subFormId, subAnswers.stream().collect(Collectors.groupingBy(XhyFormAnswer::getRecordId, Collectors.mapping(XhyFormAnswer::toPageFieldAnswerBo, Collectors.toList()))));
        }
        signUpUsers.forEach(e -> {
            XhyFormAnswer formAnswer = answerMap.getOrDefault(e.getId(), null);
            if (formAnswer != null) {
                formAnswer.getAnswers().stream().filter(field -> Objects.equals(field.getParamType(), FormFieldTypeEnum.SUB_FORM.getCode())).forEach(field -> field.setSubFieldAnswers(subAnswersByForm.getOrDefault(field.getRefForm(), Collections.emptyMap()).getOrDefault(e.getId(), Collections.emptyList())));
                formAnswer.setAnswer(null);
                formAnswer.setId(null);
                e.setFormAnswers(formAnswer);
            }
        });
    }

    /**
     * 加载活动议程
     */
    private void setAgendaIds(Integer shId, Long activityId, List<XhySignUpUser> signUpUsers) {
        List<Long> suIds = signUpUsers.stream().map(XhySignUpUser::getId).collect(Collectors.toList());
        Map<Long, List<Long>> agendaMap = activityAgendaReadSpi.getByActUserIdsAndActivityId(shId, activityId.intValue(), suIds);
        if (CollUtil.isNotEmpty(agendaMap)) {
            signUpUsers.forEach(e -> {
                e.setAgendaIds(agendaMap.getOrDefault(e.getId(), null));
            });
        }
    }

    /**
     * 加载票种
     */
    private void setMultiFees(Integer shId, List<XhySignUpUser> signUpUsers) {
        List<Long> signUserIds = signUpUsers.stream().map(XhySignUpUser::getId).collect(Collectors.toList());
        List<SignUserFeeDto> userFees = signUserFeeMapper.getFeeListBySignUserIds(shId, signUserIds);
        if (CollUtil.isNotEmpty(userFees)) {
            List<MultiFeeDto> feeDtos = userFees.stream().map(e -> {
                MultiFeeDto feeDto = new MultiFeeDto();
                BeanUtils.copyProperties(e, feeDto);
                BigDecimal buyNum = BigDecimal.valueOf(e.getBuyNum() == null ? 1 : e.getBuyNum());
                feeDto.setTotalFee(e.getChangeFee() == null ? BigDecimal.ZERO : e.getChangeFee().multiply(buyNum));
                return feeDto;
            }).collect(Collectors.toList());
            Map<Long, List<MultiFeeDto>> userFeeMap = feeDtos.stream().collect(Collectors.groupingBy(MultiFeeDto::getSignUserId));
            signUpUsers.forEach(e -> {
                e.setMultiFees(userFeeMap.getOrDefault(e.getId(), null));
            });
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createCompanyPreUser(XhySignUpUser signUpUser, List<MultiFeeDto> multiFees, Long companyId, Long operatorUserId, Long operatorMemberId, int source, boolean mmsSelfService) {
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(signUpUser.getSuId());
        if (signUpInfo == null || !Boolean.TRUE.equals(signUpInfo.getCanCompanyRegister())) {
            throw new ValidateException("未开启单位预报名！");
        }
        signUpUser.setId(SequenceUtils.getLongSequence());
        signUpUser.setMultiFees(multiFees);
        // 预报名必须由服务端标记，避免个人报名请求伪造 isCompanyPre 后享受单位会员价。
        signUpUser.setIsCompanyPre(true);
        // 活动的单位报价和单位券校验都以提交时选中的单位为准。旧小程序的单位估价只用于试算。
        signUpUser.setCompanyId(companyId);
        Set<Long> newlyCreatedUserIds = new HashSet<>();
        linkRegistrationUsers(Collections.singletonList(signUpUser), signUpInfo, newlyCreatedUserIds);
        // linkRegistrationUsers 会按手机号/身份证重查账号；员工本人预报名必须仍落在当前登录人。
        if (source == 0) {
            AssertUtils.error(!Objects.equals(signUpUser.getUserId(), operatorUserId), "单位预报名只能提交当前登录人信息！");
        }
        // 管理员代加时按目标账号解析并落库 signUpUser.memberId，避免把操作管理员的 memberId 写入被报名人记录。
        Long signUpMemberId = operatorMemberId;
        if (source == 1) {
            Long targetMemberId = memberService.getMemberIdByUserId(signUpUser.getUserId());
            signUpMemberId = targetMemberId != null && targetMemberId > 0 ? targetMemberId : null;
        }
        signUpUser.setMemberId(signUpMemberId);
        if (mmsSelfService) {
            assertNeedCert(signUpInfo, signUpUser.getUserId(), signUpUser.getUsername());
        }
        saveRegisterAnswer(Collections.singletonList(signUpUser), signUpInfo);
        boolean companyMemberEligible = isCompanyActiveMember(signUpInfo.getShId(), companyId);
        validRegistration(false, signUpInfo, Collections.singletonList(signUpUser), signUpUser.getUserId(), signUpMemberId, 0, signUpInfo.getType(), false, mmsSelfService, companyMemberEligible);
        saveSignUserFee(signUpInfo.getShId(), signUpInfo.getId(), Collections.singletonList(signUpUser), operatorUserId, operatorMemberId, false, newlyCreatedUserIds);
        //活动议程联动交给 activity 域处理
        publishSignedUpSceneEvent(signUpInfo, Collections.singletonList(signUpUser));
        signUpUser.setRegistrationStatus(RegistrationStatusEnum.WAIT_AUDIT.getStatus());
        signUpUser.setCompanyId(companyId);
        signUpUser.setRequestId(null);
        signUpUser.setRegistrationId(operatorUserId);
        signUpUser.setMemberId(signUpMemberId);
        signUpUser.setSubjectId(signUpInfo.getSubjectId());
        signUpUser.setShId(signUpInfo.getShId());
        signUpUser.setSuId(signUpInfo.getId());
        signUpUser.setRegistrationTime(new Date());
        if (signUpUser.getCost() == null) {
            BigDecimal cost = CollUtil.isEmpty(multiFees) ? BigDecimal.ZERO : multiFees.stream().map(MultiFeeDto::getTotalFee).filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
            signUpUser.setCost(cost);
        }
        insert(signUpUser, signUpInfo);
        writeOffCompanyPreVoucher(signUpUser, operatorUserId, signUpInfo, mmsSelfService);
        return signUpUser.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCompanyPreUser(Long signUserId, XhySignUpUser signUpUser, List<MultiFeeDto> multiFees, Long operatorUserId, Long operatorMemberId, boolean mmsSelfService) {
        XhySignUpUser existing = signUpUserMapper.selectByPrimaryKey(signUserId);
        if (existing == null || Objects.equals(existing.getDeleted(), 1)) {
            throw new ValidateException("预报名人员不存在！");
        }
        if (existing.getRequestId() != null && existing.getRequestId() > 0) {
            throw new ValidateException("当前人员已提交正式报名，无法修改！");
        }
        if (!Objects.equals(existing.getRegistrationStatus(), RegistrationStatusEnum.WAIT_AUDIT.getStatus())) {
            throw new ValidateException("当前状态不可修改！");
        }
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(existing.getSuId());
        if (signUpInfo == null || !Boolean.TRUE.equals(signUpInfo.getCanCompanyRegister())) {
            throw new ValidateException("未开启单位预报名！");
        }
        // 修改预报名同样按单位预报名口径计费，不采信客户端传入的 isCompanyPre。
        signUpUser.setIsCompanyPre(true);
        if (!Objects.equals(signUpUser.getId(), signUserId)) {
            throw new ValidateException("报名人员信息不匹配！");
        }
        signUpUser.setShId(existing.getShId());
        signUpUser.setSuId(existing.getSuId());
        // 修改待审人员时，活动的单位报价仍按原预报名单位计算。表单可单独修改工作单位资料。
        signUpUser.setCompanyId(existing.getCompanyId());
        signUpUser.setSubjectId(existing.getSubjectId());
        signUpUser.setRequestId(null);
        signUpUser.setRegistrationId(existing.getRegistrationId());
        signUpUser.setRegistrationStatus(RegistrationStatusEnum.WAIT_AUDIT.getStatus());
        signUpUser.setMultiFees(multiFees);
        Set<Long> newlyCreatedUserIds = new HashSet<>();
        linkRegistrationUsers(Collections.singletonList(signUpUser), signUpInfo, newlyCreatedUserIds);
        // 编辑按实际报名人更新会籍，registrationId 仍保留原操作人。
        Long targetMemberId = memberService.getMemberIdByUserId(signUpUser.getUserId());
        Long signUpMemberId = targetMemberId != null && targetMemberId > 0 ? targetMemberId : null;
        signUpUser.setMemberId(signUpMemberId);
        if (mmsSelfService) {
            assertNeedCert(signUpInfo, signUpUser.getUserId(), signUpUser.getUsername());
        }
        validCompanyPreUpdate(signUpUser, signUpInfo, signUserId);
        validFee(Collections.singletonList(signUpUser), signUpInfo, mmsSelfService);
        saveRegisterAnswer(Collections.singletonList(signUpUser), signUpInfo);
        deleteSignUserFeeBySignUserIds(Collections.singleton(signUserId));
        saveSignUserFee(signUpInfo.getShId(), signUpInfo.getId(), Collections.singletonList(signUpUser), operatorUserId, operatorMemberId, false, newlyCreatedUserIds);
        BigDecimal cost = CollUtil.isEmpty(multiFees) ? BigDecimal.ZERO : multiFees.stream().map(MultiFeeDto::getTotalFee).filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
        signUpUser.setCost(cost);
        signUpUser.setUpdateTime(new Date());
        // 已保存的答案统一刷新快照，先保留旧单位以识别是否真的换了本场单位。
        signUpUser.setCompanyName(existing.getCompanyName());
        signUpUser.setCompanyMemberId(existing.getCompanyMemberId());
        signUpUserMapper.updateByPrimaryKeySelective(signUpUser);
        // xhy_sign_up_user 不存券 id，原券只能从已占用的核销记录里还原
        adjustCompanyPreVoucher(signUpUser, voucherSpi.queryHeldRecords(Collections.singletonList(signUserId)), operatorUserId, signUpInfo, mmsSelfService);
        signUpFormService.refreshRegistrationProfiles(signUpInfo, Collections.singletonList(signUpUser));
    }

    /**
     * 修改单位预报名时校验是否与其他有效报名冲突（排除当前记录）。
     */
    private void validCompanyPreUpdate(XhySignUpUser signUpUser, XhySignUpInfo signUpInfo, Long signUserId) {
        if (signUpUser.getUserId() == null || signUpUser.getUserId() <= 0) {
            throw new ValidateException("请填写有效的手机号或身份证号！");
        }
        XhySignUpUser exist = signUpUserBasicService.getUserLastSignUp(signUpInfo.getShId(), signUpInfo.getId(), signUpUser.getUserId());
        if (exist == null || Objects.equals(exist.getId(), signUserId)) {
            return;
        }
        if (exist.getRegistrationStatus() >= 1 && (exist.getExpireTime() == null || exist.getExpireTime().after(new Date()))) {
            throw new ValidateException("提交失败，" + signUpUser.getUsername() + "已报名，请勿重复操作！");
        }
        if (exist.getRegistrationStatus() == RegistrationStatusEnum.WAIT_AUDIT.getStatus()) {
            throw new ValidateException("提交失败，" + signUpUser.getUsername() + "已有预报名待单位审核！");
        }
        // 对公待复核(4)：正式报名已提交、只等财务确认到账，不能再占用单位预报名名额
        if (exist.getRegistrationStatus() == RegistrationStatusEnum.WAIT_PAY_AUDIT.getStatus()) {
            throw new ValidateException("提交失败，" + signUpUser.getUsername() + "已报名该活动，对公转账待审核！");
        }
    }

    @Override
    public void fillAgendaIdsForActivitySignUp(Integer shId, Long activityId, List<XhySignUpUser> signUpUsers) {
        if (CollUtil.isEmpty(signUpUsers) || shId == null || activityId == null) {
            return;
        }
        setAgendaIds(shId, activityId, signUpUsers);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void finalizeCompanyPreUsers(XhySignUpInfo signUpInfo, List<XhySignUpUser> signUpUsers, XhySignUpRequest request, Long adminUserId, boolean isLive, boolean mmsSelfService) {
        Boolean needAudit = signUpInfoService.getNeedAudit(signUpInfo.getId(), adminUserId, isLive);
        for (XhySignUpUser signUpUser : signUpUsers) {
            if (signUpUser.getRequestId() != null && signUpUser.getRequestId() > 0) {
                throw new ValidateException("存在非预报名待审人员，无法提交！");
            }
            if (mmsSelfService) {
                assertNeedCert(signUpInfo, signUpUser.getUserId(), signUpUser.getUsername());
            }
            finalizeSingleCompanyPreUser(signUpUser, signUpInfo, needAudit, request.getId(), adminUserId);
        }
    }

    private void finalizeSingleCompanyPreUser(XhySignUpUser signUpUser, XhySignUpInfo signUpInfo, Boolean needAudit, Long requestId, Long adminUserId) {
        BigDecimal cost = signUpUser.getCost() == null ? BigDecimal.ZERO : signUpUser.getCost();
        int registrationStatus;
        if (cost.compareTo(BigDecimal.ZERO) == 0) {
            registrationStatus = needAudit ? -1 : 1;
        } else {
            registrationStatus = !signUpInfo.getPayAfterAudit() || !needAudit ? 3 : -1;
        }
        signUpUser.setRegistrationStatus(registrationStatus);
        signUpUser.setRequestId(requestId);
        signUpUser.setRegistrationId(adminUserId);
        signUpUser.setRegistrationTime(new Date());
        Long memberId = signUpUser.getMemberId();
        if (memberId == null) {
            memberId = memberService.getMemberIdByUserId(signUpUser.getUserId());
            signUpUser.setMemberId(memberId);
        }
        if (signUpInfo.getType() == 1 && CollUtil.isEmpty(signUpUser.getTagIds())) {
            Long tagId = resolveActivityTagId(signUpUser);
            signUpUser.setTagIds(tagId == null ? Collections.emptyList() : Collections.singletonList(tagId));
        }
        if (registrationStatus == 1) {
            signUpUser.setExpireTime(signUpInfo.getValidDays() == -1 ? null : DateUtil.offsetDay(new Date(), signUpInfo.getValidDays()));
        }
        signUpUser.setUpdateTime(new Date());
        signUpUserMapper.updateByPrimaryKeySelective(signUpUser);
        if (Lists.newArrayList(1, 3, 4).contains(registrationStatus)) {
            applicationContext.publishEvent(new ActivityUserScanCodeEvent(signUpUser.getId()));
        }
        //活动议程/标签联动交给 activity 域处理
        publishSignedUpSceneEvent(signUpInfo, Collections.singletonList(signUpUser));
        if (registrationStatus == 1) {
            userAttendWriteService.syncRegistrationAttendsByIds(Collections.singletonList(signUpUser.getId()));
            addToCertAward(signUpInfo, signUpUser);
        }
    }

    @Override
    public void cancelRegistration(Long id, Long userId) {
        // 本方法自身没有写库，不加 @Transactional：否则会把 cancelRegistrationAll 里
        // 「事务外先退款」的退款段重新包回事务内（自调用不会开启新事务，只会沿用外层事务）
        XhySignUpUser signUpUser = signUpUserMapper.selectByPrimaryKey(id);
        if (signUpUser == null) {
            throw new ValidateException("未找到您的活动报名信息!");
        }
        if (signUpUser.getRegistrationId() != -1 && !signUpUser.getRegistrationId().equals(userId)) {
            throw new ValidateException("您是他人代报名，无法取消，请联系报名人取消!");
        }
        cancelRegistrationAll(signUpUser.getRequestId(), userId);
    }

    @Override
    public void cancelRegistrationAll(Long requestId, Long userId) {
        // 退款要调支付网关（外部 HTTP），按约定前置到事务外先执行：退款成功后才开事务；
        // 退款失败直接抛出，与原「事务回滚」的结果一致（重试时 refund_status 已非 0 会跳过退款）。
        // 注意：本方法必须在「无事务上下文」中调用，否则退款会重新落回外层事务内。
        if (refundBeforeCancel(requestId, userId)) {
            return;
        }
        // 事务内只做取消相关的写库（含订单状态写），不再包含任何外部调用
        transactionTemplate.executeWithoutResult(status -> doCancelRegistrationAll(requestId, userId));
    }

    /**
     * 事务外：秘书处发起的「已支付的微信报名」取消，先发起退款。
     * <p>
     * 微信退款需要发 HTTP 到支付网关，放在事务外先执行，避免数据库事务持有行锁等待第三方；
     * 退款失败直接抛出，由调用方重试（重试时 refund_status 已非 0 会自动跳过退款）。
     *
     * @return true 表示已发起退款 —— 复刻原「退款分支直接 return」语义：不写任何报名/订单状态
     */
    private boolean refundBeforeCancel(Long requestId, Long userId) {
        XhySignUpRequest request = signUpRequestService.getRequestWithCode(requestId);
        if (request == null || request.getPyId() == null || request.getPyId() <= 0) {
            return false;
        }
        TkPayNotify payNotify = payNotifyService.getById(request.getPyId());
        boolean isFree = payNotify == null || payNotify.getTotalFee().compareTo(BigDecimal.ZERO) == 0;
        // 与改造前同一判定：有费用 + 已支付 + 微信支付 + 秘书处发起（userId = -1）
        if (isFree || payNotify.getPayStatus() != 1 || payNotify.getPayType() != 1 || userId != -1) {
            return false;
        }
        log.info("秘书处取消报名发起退款（事务外），requestId：{}，pyId：{}", requestId, request.getPyId());
        // 统一走 initiateOrderRefund：幂等（3/5 直接返回）+ supportRefund 校验，避免直连 autoRefund 绕过校验
        signUpPaySpi.initiateOrderRefund(request.getPyId());
        return true;
    }

    /**
     * 取消报名的写库逻辑（事务内）：原 cancelRegistrationAll 方法体，退款分支已提到事务外。
     */
    private void doCancelRegistrationAll(Long requestId, Long userId) {
        // 先读快照定位支付单，再按“支付单 → 报名请求”的既有顺序加锁，避免与确认到账流程反序死锁。
        XhySignUpRequest snapshot = signUpRequestService.getRequestWithCode(requestId);
        if (snapshot == null || Boolean.TRUE.equals(snapshot.getDeleted())) {
            throw new ValidateException("未找到报名记录！");
        }
        if (!snapshot.getUserId().equals(userId) && userId != -1) {
            throw new ValidateException("没有取消报名的权限！");
        }
        if (Objects.equals(snapshot.getCancelStatus(), 1)) {
            // 重复提交/网络重试按幂等成功处理，不能再扣一次 buyNum 或恢复一次表单计数。
            return;
        }
        if (Objects.equals(snapshot.getCancelStatus(), 0) && userId != -1) {
            throw new ValidateException("取消申请正在审核中，请勿重复提交！");
        }
        TkPayNotify payNotify = snapshot.getPyId() != null && snapshot.getPyId() > 0 ? payNotifyService.getByIdForUpdate(snapshot.getPyId()) : null;
        // 报名请求行锁串行化重复/并发取消；状态必须在锁内复核。
        XhySignUpRequest request = signUpRequestMapper.selectByIdForUpdate(requestId);
        if (request == null || Boolean.TRUE.equals(request.getDeleted())) {
            throw new ValidateException("未找到报名记录！");
        }
        if (!request.getUserId().equals(userId) && userId != -1) {
            throw new ValidateException("没有取消报名的权限！");
        }
        if (Objects.equals(request.getCancelStatus(), 1)) {
            return;
        }
        if (Objects.equals(request.getCancelStatus(), 0) && userId != -1) {
            throw new ValidateException("取消申请正在审核中，请勿重复提交！");
        }
        if (!Objects.equals(request.getPyId(), snapshot.getPyId())) {
            // 加锁前支付单被其它流程改写，本次锁错对象；提示重试，避免在错误锁下继续取消。
            throw new ValidateException("报名支付状态已变化，请重试！");
        }
        if (userId != -1) {
            assertUserCancelable(request, payNotify);
        }
        boolean isFree = payNotify == null || payNotify.getTotalFee().compareTo(BigDecimal.ZERO) == 0;
        //取消是否需要审核
        boolean needAudit = false;
        if (request.getPyId() > 0 && !isFree) {
            //报名已支付费用，或者已确认到账
            if (payNotify.getPayStatus() == 1) {
                //订单状态设置为等待退款
                signUpPaySpi.markWaitRefund(request.getPyId());
                //用户自己发起的取消，需要审核
                needAudit = true;
            } else {
                //不是已支付状态，删除订单
                signUpPaySpi.deletePayNotify(request.getPyId());
            }
        }
        //不需要审核，直接执行取消逻辑
        if (!needAudit) {
            //进行取消操作
            signUpCancel(request, userId);
        } else {
            //等待秘书处审核取消操作，如果是秘书处操作的直接取消成功
            request.setCancelStatus(userId == -1 ? 1 : 0);
            Date now = new Date();
            // 秘书处操作更新审核时间 用户则不更新审核时间
            request.setAuditTime(userId == -1 ? now : null);
            request.setUpdateTime(now);
            signUpRequestService.updateRequest(request);
        }
    }

    /**
     * 用户自助取消必须与配置和现场状态一致；秘书处审批沿用原有管理端权限，不受报名窗口限制。
     */
    private void assertUserCancelable(XhySignUpRequest request, TkPayNotify payNotify) {
        List<XhySignUpUser> signUpUsers = getListByRequestId(request.getId());
        boolean pendingPayUser = signUpUsers.stream().anyMatch(user -> Objects.equals(user.getRegistrationStatus(), RegistrationStatusEnum.AFTER_TO_PAY.getStatus()));
        boolean pendingPayCode = request.getCodeId() != null && request.getCodeId() > 0 && hasPositiveRequestFee(request.getId());
        Integer payStatus = payNotify == null ? ((pendingPayUser || pendingPayCode) ? -2 : null) : payNotify.getPayStatus();
        // 与 RegistrationItem.getShowCancelBtn 一致：待支付、对公驳回允许直接取消。
        if (Objects.equals(payStatus, -2) || Objects.equals(payStatus, -4)) {
            return;
        }
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(request.getSuId());
        AssertUtils.error(signUpInfo == null, "未找到报名配置！");
        boolean checked = signUpUsers.stream().filter(user -> !Objects.equals(user.getDeleted(), 1)).anyMatch(user -> Objects.equals(user.getCheckStatus(), 1));
        // 未签到的对公待审核/未到账订单若所选票种已下线或删除，允许直接取消以便重新选票报名，不受取消开关和报名窗口限制。
        if (payNotify != null && Objects.equals(payNotify.getPayType(), PayTypeEnum.OFFLINE_PAY.getPayType()) && (Objects.equals(payStatus, 0) || Objects.equals(payStatus, -3)) && hasOfflineRequestFee(request.getId(), signUpInfo)) {
            AssertUtils.error(checked, "报名人员已签到，无法取消！");
            return;
        }
        AssertUtils.error(Boolean.FALSE.equals(signUpInfo.getCanCancel()), "当前报名不支持取消！");
        Integer refundStatus = payNotify == null ? 0 : payNotify.getRefundStatus();
        AssertUtils.error(refundStatus == null || refundStatus != 0, "报名当前退款状态不支持取消！");
        Integer auditStatus = request.getAuditStatus();
        AssertUtils.error(auditStatus == null || (auditStatus != 0 && auditStatus != 1), "报名当前审核状态不支持取消！");
        AssertUtils.error(!Objects.equals(request.getCancelStatus(), -2), "报名当前取消状态不支持取消！");
        Date now = new Date();
        if (signUpInfo.getStartTime() != null && signUpInfo.getEndTime() != null) {
            AssertUtils.error(!now.after(signUpInfo.getStartTime()) || !now.before(signUpInfo.getEndTime()), "不在报名有效期内，无法取消！");
        }
        AssertUtils.error(checked, "报名人员已签到，无法取消！");
    }

    private boolean hasOfflineRequestFee(Long requestId, XhySignUpInfo signUpInfo) {
        List<XhySignRequestFee> requestFees = signUpRequestService.getRequestFeeByRequestId(requestId);
        if (CollUtil.isEmpty(requestFees)) {
            return false;
        }
        List<XhySignUpFee> onlineFees = signUpInfoService.getOnlineFeeList(signUpInfo.getId(), signUpInfo.getShId());
        Set<Long> onlineFeeIds = CollUtil.isEmpty(onlineFees) ? Collections.emptySet() : onlineFees.stream().map(XhySignUpFee::getId).filter(Objects::nonNull).collect(Collectors.toSet());
        return requestFees.stream().map(XhySignRequestFee::getFeeId).filter(Objects::nonNull).anyMatch(feeId -> !onlineFeeIds.contains(feeId));
    }

    private boolean hasPositiveRequestFee(Long requestId) {
        List<XhySignRequestFee> requestFees = signUpRequestService.getRequestFeeByRequestId(requestId);
        if (CollUtil.isEmpty(requestFees)) {
            return false;
        }
        BigDecimal totalFee = requestFees.stream().map(XhySignRequestFee::getTotalFee).filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
        return totalFee.compareTo(BigDecimal.ZERO) > 0;
    }

    private boolean isCompanyActiveMember(Integer shId, Long companyId) {
        if (shId == null || companyId == null || companyId <= 0) {
            return false;
        }
        List<XhyMember> companyMembers = memberService.getByCompanyId(shId, companyId);
        if (CollUtil.isEmpty(companyMembers)) {
            return false;
        }
        List<XhyMember> activeMembers = companyMembers.stream().filter(m -> m != null && !Boolean.TRUE.equals(m.getIsSettle())).collect(Collectors.toList());
        return Boolean.TRUE.equals(memberService.memberNotExpired(activeMembers));
    }
}
