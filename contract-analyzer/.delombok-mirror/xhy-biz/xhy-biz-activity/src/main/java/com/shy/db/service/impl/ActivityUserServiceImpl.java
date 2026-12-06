package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.util.DesensitizedUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.core.util.URLUtil;
import cn.hutool.extra.pinyin.PinyinUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.dto.SingleFieldAnswer;
import com.shy.common.entity.Pair;
import com.shy.common.bo.UserBo;
import com.shy.common.dto.export.FormExportDto;
import com.shy.common.enums.*;
import com.shy.common.exception.BizException;
import com.shy.common.export.excel.exp.SignUpUserExportBo;
import com.shy.common.util.COSClientUtils;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.RedisUtil;
import com.shy.common.vo.ActivityResourceVo;
import com.shy.common.vo.SearchFieldVo;
import com.shy.db.bo.CompanyMembersBo;
import com.shy.db.bo.CompanySignStatBo;
import com.shy.db.bo.SignBatchResultBo;
import com.shy.db.bo.SignUpOrderExportInfoBo;
import com.shy.db.bo.SignUpSearchBo;
import com.shy.db.bo.UserSignStateBo;
import com.shy.db.bo.ZpActivityUserListForReport;
import com.shy.db.dao.TkActivityAgendaMapper;
import com.shy.db.dao.TkActivityPrizeUserMapper;
import com.shy.db.dao.ZpActivityAgendaUserMapper;
import com.shy.db.dto.SignUserFeeDto;
import com.shy.db.dto.SignUserFeeNameDto;
import com.shy.db.entity.*;
import com.shy.db.enums.ActivityCheckStatusEnum;
import com.shy.db.enums.ActivitySignTypeEnum;
import com.shy.db.enums.ActivityTypeEnum;
import com.shy.db.enums.PayTypeEnum;
import com.shy.db.enums.RegistrationStatusEnum;
import com.shy.db.enums.SignBatchBlockReasonEnum;
import com.shy.db.enums.SignUpTypeEnum;
import com.shy.db.enums.UserTypeEnum;
import com.shy.db.service.*;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.ActivityPass;
import com.shy.db.vo.ActivityUserVo;
import com.shy.db.vo.ReceiptSendUserVO;
import com.shy.db.vo.ZpActivityDonateUserNameList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.redisson.api.RLock;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.util.CollectionUtils;

import javax.annotation.Nullable;
import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/7
 */
@Service
public class ActivityUserServiceImpl implements ActivityUserService {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    /** 参会者导出硬加的订单/支付/开票列（仅设置了票种的活动导出，无票种活动不导出） */
    private static final String[] ORDER_EXPORT_PROPS = {
            "payTime", "outTradeNo", "orderAmount", "payType", "payResult",
            "invoice", "invoiceType", "invoiceHeader", "taxNumber", "invoiceEmail",
            "registerPlace", "invoiceCompanyPhone", "invoiceBank", "bankAccount", "invoiceNote",
            "invoiceContactInfo", "shipUser", "shipMobile", "shipAddress", "expressNo", "invoiceNum"
    };
    /**
     * 订单列中文表头，须与 {@link #ORDER_EXPORT_PROPS} 一一对应。
     * <p>仅设置了票种的活动才导出这批列（无票种活动没有订单/开票）。
     * <p>单元格合并按「最终 Excel 表头叶子名」匹配（见 mergeColumnHeaders），
     * 因此改本数组文案时必须同步：customerHeaders 追加处、mergeColumnHeaders（含「报名id」）、
     * 以及 showColumns 里「报名id」的 fieldName；否则合并列会解析失败或合错列。</p>
     */
    private static final String[] ORDER_EXPORT_LABELS = {
            "支付时间", "订单编号", "订单金额", "支付方式", "支付结果",
            "开票状态", "开票类型", "发票抬头", "纳税人识别号", "邮箱",
            "注册地址", "单位电话", "开户银行", "银行账户", "用户开票备注",
            "发票接收信息", "收件人", "收件电话", "收件地址", "快递单号", "发票号码"
    };

    /**
     * 现场多人报名「整单代签」的报名单新鲜度窗口（60 分钟）。
     * 正常流程是提交/支付成功后立刻调用，创建时间只有几秒；这个窗口只用来挡住
     * 「拿几天前旧报名单号直调接口、把不在场的人一起签掉」。
     */
    private static final long SIGN_BATCH_WINDOW_MILLIS = 60L * 60L * 1000L;

    /** 同一张现场单的页面代签和到账自动签到共用，避免两边同时读到「未签到」再各写一条签到记录（积分按活动去重、不会重复） */
    private static final String LIVE_SIGN_LOCK_PREFIX = "liveSignRequest:";

    /**
     * 页面代签的单次抢锁等待（4s）。这条链路后端是用户在等结果，宁可多等一点也不要把
     * 「签到处理中，请稍后重试」误报给他；只等一轮，所以最坏占 servlet 线程 4s。
     */
    private static final long LIVE_SIGN_PAGE_LOCK_WAIT_SECONDS = 4L;

    /**
     * 自动签到的单次抢锁等待（2s），刻意比页面短：锁被页面代签持有时，页面签的本来就是同一批
     * 报名人，自动签早放弃并不漏签；而三轮等待最长要占 @Async 默认池（core=8）的线程 6s，
     * 活动现场并发确认到账时容易把池吃光。
     */
    private static final long LIVE_SIGN_AUTO_LOCK_WAIT_SECONDS = 2L;

    /** 自动签到抢不到锁时的尝试次数（含第一次，最坏 3×2s=6s）。页面代签只等一轮，失败提示用户重试 */
    private static final int LIVE_SIGN_AUTO_LOCK_ATTEMPTS = 3;

    @Autowired
    private SignUpUserService signUpUserService;
    @Autowired
    private SignUpUserBasicService signUpUserBasicService;
    @Resource
    private UserAttendWriteService userAttendWriteService;
    @Autowired
    private ActivityService activityService;
    @Autowired
    private UserPointAutoGrantService userPointAutoGrantService;

    @Autowired
    private CommentService commentService;
    @Autowired
    private ActivityDonateService activityDonateService;
    @Autowired
    private ActivityResourceService banquetService;
    @Autowired
    private MeetingSeatService meetingSeatService;
    // 只按活动+领奖人取奖品（原 ActivityPrizeUserService#getByActUserId 就是一行 mapper 透传）：
    // 直调 mapper 以断开 ActivityPrizeUserService ⇄ ActivityUserService 环（#4049 环7）
    @Autowired
    private TkActivityPrizeUserMapper activityPrizeUserMapper;
    @Autowired
    private UserService userService;
    @Autowired
    private MemberUserService MemberUserService;

    @Autowired
    private MemberUserService memberUserService;
    @Autowired
    private PayNotifyService payNotifyService;
    @Autowired
    private ActivityTagService activityTagService;
    @Autowired
    private ActivityAgendaService activityAgendaService;
    @Autowired
    private TkActivityAgendaMapper activityAgendaMapper;
    @Autowired
    private ZpActivityAgendaUserMapper activityAgendaUserMapper;
    @Autowired
    private JobService jobService;
    @Autowired
    private FormService formService;
    @Autowired
    private SignUpInfoService signUpInfoService;
    @Autowired
    private SignUpCertService signUpCertService;
    @Autowired
    private SignUpRequestService signUpRequestService;
    @Autowired
    private SignUpRequestPreService signUpRequestPreService;
    @Autowired
    private SignUpCardShowService signUpCardShowService;
    @Autowired
    private RedisUtil redisUtil;
    /** 签到写库单独开事务：等 Redis 锁不能包在事务里 */
    @Autowired
    private TransactionTemplate transactionTemplate;
    @Autowired
    private CertService certService;
    @Autowired
    private MemberService memberService;
    @Resource
    private PayInvoiceSettingExtService payInvoiceSettingExtService;
    @Resource
    private ListColumnConfigService listColumnConfigService;
    @Resource
    private ChamberConfigService chamberConfigService;
    @Resource
    private ChamberService chamberService;
    @Resource
    private ChamberBranchService branchService;
    @Autowired
    private COSClientUtils cosClientUtils;

    @Override
    public Map<String, Object> getList(SignUpSearchBo searchBo) {
        List<XhySignUpUser> list = getList(searchBo, true, true);
        if (CollUtil.isEmpty(list)) {
            return null;
        }
        HashMap<String, Object> map = Maps.newHashMap();
        map.put("list", list);
        map.put("total", ((int) PageInfo.of(list).getTotal()));
        return map;
    }

    /**
     * 查询活动报名列表
     *
     * @param searchBo           查询条件
     * @param needPage           是否分页
     * @param isCheckCoverMobile 是否检查手机号掩码
     * @return
     */
    private List<XhySignUpUser> getList(SignUpSearchBo searchBo, Boolean needPage, Boolean isCheckCoverMobile) {
        Integer shId = searchBo.getShId();
        Integer activityId = searchBo.getActivityId();
        List<Long> userIds;
        if (searchBo.getAdminId() != null) {
            userIds = memberUserService.getUserIdsByAdminId(shId, searchBo.getAdminId());
            if (userIds.isEmpty()) {
                return null;
            }
            searchBo.setUserIds(userIds);
        }
        List<Long> actUserIds;
        if (searchBo.getAgendaId() != null) {
            actUserIds = activityAgendaService.getActUserByAgendaId(shId, searchBo.getAgendaId(), activityId);
            if (actUserIds.isEmpty()) {
                return null;
            }
            searchBo.setActUserIds(actUserIds);
        }
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndShId(shId, activityId.longValue());
        searchBo.setSuId(signUpInfo.getId());
        searchBo.setFormId(signUpInfo.getFormId());

        if (searchBo.getChannelSource() != null) {
            List<Long> channelActUserIds = signUpUserService.getActUserByChannelSource(shId, signUpInfo.getId(), searchBo.getChannelSource());
            if (channelActUserIds.isEmpty()) {
                return null;
            }
            if(CollUtil.isEmpty(searchBo.getActUserIds())){
                searchBo.setActUserIds(channelActUserIds);
            }else{
                //取交集
                channelActUserIds.retainAll(searchBo.getActUserIds());
                if(CollUtil.isEmpty(channelActUserIds)){
                    return null;
                }
                searchBo.setActUserIds(channelActUserIds);
            }
        }

        List<XhySignUpUser> list = selectList(searchBo, needPage);
        if (list.isEmpty()) {
            return null;
        }
        // 与小程序报名列表保持一致：无任职时优先展示代表人会籍对应的会员等级
        MemberUserService.disposeJobName(searchBo.getShId(), list, true);

        // 是否存在历史记录（签到/签退/打卡任一）：一次 IN 查询批量回填，参会者列表据此决定是否显示入口
        List<Long> listSignUserIds = list.stream().map(XhySignUpUser::getId).filter(Objects::nonNull)
                .distinct().collect(Collectors.toList());
        Set<Long> hasCheckRecordSignUserIds = signUpUserService.getHasCheckRecordSignUserIds(listSignUserIds);
        for (XhySignUpUser signUpUser : list) {
            signUpUser.setHasCheckRecord(hasCheckRecordSignUserIds.contains(signUpUser.getId()));
        }

        //适配前端的处理
        list.forEach(e -> e.setAdminNote(e.getAdminNote() == null ? "" : e.getAdminNote()));
        setAgendaInfo(shId, activityId, list);
        signUpUserService.setFeeInfo(list);
        activityTagService.setTagInfo(list);

        //设置签到管理员姓名、会员管理员姓名、报名审核人姓名
        List<Long> adminIds = list.stream().map(p -> Arrays.asList(p.getCheckAdmin(), p.getAdminId(), p.getSignUpAuditUserId()))
                .flatMap(Collection::stream).filter(e -> e != null && e > 0).distinct().collect(Collectors.toList());
        Map<Long, XhyUser> userMap = MemberUserService.getByIds(adminIds);
        for (XhySignUpUser signUpUser : list) {
            signUpUser.setCheckAdminName(userMap.getOrDefault(signUpUser.getCheckAdmin(), new XhyUser()).getUsername());
            signUpUser.setAdminName(userMap.getOrDefault(signUpUser.getAdminId(), new XhyUser()).getUsername());
            signUpUser.setAuditUserName(userMap.getOrDefault(signUpUser.getSignUpAuditUserId(), new XhyUser()).getUsername());
        }

        //设置渠道来源
        signUpRequestService.setChannelSource(shId, list);

        //填充表单信息
        formService.setListColumnFormAnswers(searchBo.getShId(), signUpInfo.getFormId(), list, false);

        //根据配置判断是否添加掩码
        checkListCover(shId, list, isCheckCoverMobile, signUpInfo.getFormId());

        return list;
    }

    /**
     * 根据配置判断是否添加掩码
     *
     * @param shId               协会id
     * @param list               报名信息列表
     * @param isCheckCoverMobile 是否检查手机号掩码
     * @param formId
     */
    private void checkListCover(Integer shId, List<XhySignUpUser> list, Boolean isCheckCoverMobile, Long formId) {
        if(CollectionUtils.isEmpty(list)){
            return;
        }
        //判断手机号是否需要掩码
        boolean isCoverMobile;
        if(isCheckCoverMobile==null || !isCheckCoverMobile){
            isCoverMobile = false;
        }else{
            //如需要检查 则获取配置
            XhyGlobalConfig chamberSetting = chamberConfigService.getGlobalConfig(shId);
            if (chamberSetting != null && chamberSetting.getListCoverMobile() != null) {
                isCoverMobile = chamberSetting.getListCoverMobile();
            } else {
                isCoverMobile = true;
            }
        }
        List<XhyFormField> fields = formService.getFields(shId, formId, false);
        Long mobileField = fields.stream().filter(e -> StaticFieldPool.MOBILE.getFieldProperty().equals(e.getFieldProperty()))
                .map(XhyFormField::getId)
                .findAny().orElse(null);
        Long idCardField = fields.stream().filter(e -> StaticFieldPool.ID_CARD.getFieldProperty().equals(e.getFieldProperty()))
                .map(XhyFormField::getId)
                .findAny().orElse(null);
        //遍历添加掩码
        for (XhySignUpUser item : list) {
            //手机号添加掩码
            if(isCoverMobile && StrUtil.isNotBlank(item.getMobile())){
                item.setMobile(DesensitizedUtil.mobilePhone(item.getMobile()));
            }
            //身份证添加掩码
            if(isCoverMobile && StrUtil.isNotBlank(item.getIdCard())){
                item.setIdCard(DesensitizedUtil.idCardNum(item.getIdCard(), 3, 4));
            }
            // 表单答案只有列表查询（setListColumnFormAnswers）才会回填；
            // 参会者列表「单位视图」的人员只查实体列、没有表单答案，这里必须判空，否则 NPE
            Map<Long, List<FormAnswerItem>> fieldAnswers = item.getFieldAnswers();
            if (fieldAnswers == null) {
                continue;
            }
            fieldAnswers.forEach((key, value) -> {
                if (isCoverMobile && Objects.equals(mobileField, key)) {
                    value.forEach(f -> f.setAnswer(DesensitizedUtil.mobilePhone(f.getAnswer())));
                }
                if (isCoverMobile && Objects.equals(idCardField, key)) {
                    value.forEach(f -> f.setAnswer(DesensitizedUtil.idCardNum(f.getAnswer(), 3, 4)));
                }
            });
        }
    }


    /**
     * 查询 参与活动的用户
     *
     * @param shId           商会id
     * @param activityId     活动id 也是subject_id
     * @param suId           sign_up_info 的主键
     * @param registerStatus 报名状态
     * @param checkStatus    签到状态
     * @param keyword        查询关键字
     * @param page           分页参数 页码
     * @param size           分页参数 页面数量
     */
    @Override
    public Map<String, Object> getWxConsoleUsers(Integer shId, Integer activityId, Long suId, Integer registerStatus, Integer checkStatus, String keyword, Integer page, Integer size) {
        PageHelper.startPage(page, size);
        if (CommonUtil.isBlank(keyword)) {
            keyword = null;
        } else {
            keyword = "%" + keyword + "%";
        }
        List<XhySignUpUser> list = signUpUserService.getWxConsoleUsers(shId, suId, registerStatus, checkStatus, keyword);
        if (list.isEmpty()) {
            return null;
        }
        signUpUserService.setMemberInfo(list);
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(suId);
        if (signUpInfo != null) {
            signUpUserService.fillPersonalInfoFromSignFormForList(shId, signUpInfo.getFormId(), list);
        }
        setAgendaInfo(shId, activityId, list);
        signUpUserService.setFeeInfo(list);

        HashMap<String, Object> map = Maps.newHashMap();
        map.put("list", list);
        map.put("total", ((int) PageInfo.of(list).getTotal()));
        return map;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchDelete(Integer shId, List<Long> ids, Long optUserId) {
        // 查询待删除的报名用户列表
        List<XhySignUpUser> signUpUserList = getByIds(ids);
        if (signUpUserList == null || signUpUserList.isEmpty()) {
            throw new ValidateException("报名用户为空!");
        }

        // 删除用户报名记录
        signUpUserService.deleteByIds(ids, optUserId);
        // 删除用户资源
        banquetService.deleteByActUserIds(shId, ids);

        // 查询出待删除用户填写的表单
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(signUpUserList.get(0).getSuId());
        // 删除报名表单记录
        formService.deleteAnswerByRecordIds(shId, signUpInfo.getFormId(), ids);

        // 移除redis的记录
        Long suId = signUpUserList.get(0).getSuId();
        Object[] needRemoveValues = signUpUserList.stream().map(XhySignUpUser::getDrawNo)
                .filter(drawNo -> drawNo > 0).toArray();
        redisUtil.setRemove(Constants.ACTIVITY_DRAW + suId, needRemoveValues);

    }

    @Override
    public List<ReceiptSendUserVO> getResourceUsersToNotice(Integer shId, Integer resourceId, Integer activityId) {
        return signUpUserService.getResourceUsersToNotice(shId, resourceId, activityId);
    }

    @Override
    public List<Long> getUserIdsByResourceId(Integer shId, Integer activityId, Integer resourceId) {
        return signUpUserService.getUserIdsByResourceId(shId, activityId, resourceId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmLivePay(Long signUpUserId, Long userId, String payTicket, BigDecimal changeFee, Integer adminBranch) {
        confirmLivePay(signUpUserId, userId, payTicket, changeFee, adminBranch, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmLivePay(Long signUpUserId, Long userId, String payTicket, BigDecimal changeFee, Integer adminBranch, Integer shId) {
        //更改报名状态
        XhySignUpUser signUpUser = shId == null
                ? signUpUserService.getById(signUpUserId)
                : signUpUserService.getByIdAndShId(signUpUserId, shId);
        if (signUpUser == null) {
            throw new ValidateException("报名信息不存在！");
        }
        Integer activityId = signUpUser.getActivityId();
        if (activityId == null) {
            XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(signUpUser.getSuId());
            if (signUpInfo == null || signUpInfo.getSubjectId() == null) {
                throw new ValidateException("报名信息不存在！");
            }
            activityId = signUpInfo.getSubjectId().intValue();
            signUpUser.setActivityId(activityId);
        }
        assertCanOperateActivity(activityId, adminBranch);
        Integer existedCheckStatus = signUpUser.getCheckStatus();
        boolean alreadyCheckedIn = existedCheckStatus != null
                && !Objects.equals(existedCheckStatus, ActivityCheckStatusEnum.ACTIVITY_CHECK_STATUS_NO_CHECK.getKey());
        signUpUser.setRegistrationStatus(RegistrationStatusEnum.SUCCESS.getStatus());
        signUpUserService.updateById(signUpUser);

        //更改支付状态
        XhySignUpRequest request = signUpRequestService.findById(signUpUser.getRequestId());
        BigDecimal totalFee = signUpUserService.getSignUpFee(request.getId());
        if (totalFee.doubleValue() > 0) {
            if (request.getPyId() != null && request.getPyId() > 0) {
                TkPayNotify payNotify = payNotifyService.getById(request.getPyId());
                if (payNotify.getPayStatus() == -2 || payNotify.getPayStatus() == 0) {
                    payNotify.setPayStatus(1);
                    payNotify.setPayTime(new Date());
                    payNotify.setPayTicket(payTicket);
                    payNotify.setPayType(PayTypeEnum.LIVE_PAY.getPayType());
                    payNotify.setUpdateTime(new Date());
                    //支持改价
                    if(changeFee != null && changeFee.doubleValue() > 0) {
                        payNotify.setTotalFee(changeFee);
                    }
                    payNotifyService.updateById(payNotify);
                }
            } else {
                XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(signUpUser.getSuId());
                XhyUser user = userService.getById(signUpUser.getUserId());
                TkPayNotify payNotify = new TkPayNotify();
                payNotify.setShId(signUpUser.getShId());
                payNotify.setOrderType(3);
                payNotify.setOrderSn(signUpInfo.getSubjectId().toString());
                payNotify.setPayStatus(1);
                payNotify.setPayTime(new Date());
                payNotify.setTotalFee(totalFee);
                payNotify.setPayTicket(payTicket);
                payNotify.setPayType(PayTypeEnum.LIVE_PAY.getPayType());
                payNotify.setUserId(user.getId());
                //支持改价
                if(changeFee != null && changeFee.doubleValue() > 0) {
                    payNotify.setTotalFee(changeFee);
                }
                payNotifyService.saveOrUpdate(payNotify);

                request.setPyId(payNotify.getId());
                signUpRequestService.updateRequest(request);
            }
        }

        //如存在改价 需要重新计算报名人员的金额
        if(changeFee != null && changeFee.doubleValue() > 0) {
            signUpUserService.changeSignUpUserFee(request.getId(), changeFee);
        }

        // 未签到时与扫码页一致：确认缴费同时签到。已签到/已签退只记账，不刷新签到时间、不加记录
        if (!alreadyCheckedIn) {
            updateCheckStatus(signUpUserId, 1, userId);
        }
        XhySignUpInfo liveSignUpInfo = signUpInfoService.getSignUpInfoById(signUpUser.getSuId());
        if (liveSignUpInfo != null) {
            signUpCertService.addToCertAward(liveSignUpInfo, signUpUser);
        }

        //发送参与事件
        userAttendWriteService.syncRegistrationAttendsByIds(Collections.singletonList(signUpUser.getId()));
    }

    @Override
    public void updateSignPic(Long id, String signPic, Long userId) {
        XhySignUpUser user = new XhySignUpUser();
        user.setId(id);
        user.setSignPic(signPic);
        user.setCheckTime(new Date());
        user.setCheckAdmin(userId);
        signUpUserService.updateById(user);
    }

    private XhySignUpUser getByScanCode(String scanCode) {
        XhySignUpUser activityUser = signUpUserService.getByScanCode(scanCode);
        if (activityUser == null) {
            throw new ValidateException("无效入场码！");
        }
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(activityUser.getSuId());
        if (signUpInfo == null) {
            throw new ValidateException("报名信息不存在！");
        }
        activityUser.setActivityId(signUpInfo.getSubjectId().intValue());
        setTagInfo(Collections.singletonList(activityUser));

        Map<Long, String> map = signUpUserService.getSignUserFeeNameBySignUserIds(Collections.singletonList(activityUser.getId()));
        activityUser.setFeeNames(map.getOrDefault(activityUser.getId(), ""));
        // 姓名/手机/单位等只取报名表单答案，不回退用户表/用户池
        signUpUserService.fillPersonalInfoFromSignForm(activityUser.getShId(), signUpInfo.getFormId(),
                Collections.singletonList(activityUser));
        XhyUser user = userService.getById(activityUser.getUserId());
        if (user != null) {
            activityUser.setOwnAvatar(user.getOwnAvatar());
        }
        activityUser.setTagName(activityUser.getTagName());

        //查询支付状态
        XhySignUpRequest request = signUpRequestService.findById(activityUser.getRequestId());
        if (request == null) {
            return activityUser;
        }
        BigDecimal totalFee = signUpUserService.getSignUpFee(request.getId());
        if (totalFee.doubleValue() > 0) {
            if (request.getPyId() > 0) {
                TkPayNotify payNotify = payNotifyService.getById(request.getPyId());
                if (payNotify != null) {
                    activityUser.setPayStatus(payNotify.getPayStatus());
                    activityUser.setPayType(payNotify.getPayType());
                }
            } else {
                activityUser.setPayStatus(-2);
            }
        }
        return activityUser;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCheckTime(Long id, Date checkTime, Long userId) {
        updateCheckTime(id, checkTime, userId, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCheckTime(Long id, Date checkTime, Long userId, Integer shId) {
        if (shId != null && signUpUserService.getByIdAndShId(id, shId) == null) {
            throw new ValidateException("报名信息不存在！");
        }
        signUpUserService.updateLastCheckTime(id, checkTime);
        XhySignUpUser user = new XhySignUpUser();
        user.setCheckTime(checkTime);
        user.setId(id);
        signUpUserService.updateById(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Date markNameCardPrinted(Integer shId, Long id) {
        XhySignUpUser exist = signUpUserService.getById(id);
        if (exist == null || !Objects.equals(exist.getShId(), shId)) {
            throw new ValidateException("未找到报名记录或无权操作");
        }
        Date now = new Date();
        XhySignUpUser update = new XhySignUpUser();
        update.setId(id);
        update.setNameCardPrintTime(now);
        signUpUserService.updateById(update);
        return now;
    }

    @Override
    public XhySignUpUser getActivityUserByUserIdWithPayInfo(Integer shId, Integer activityId, Long userId, String minaVersion) {
        if (StrUtil.compareVersion(minaVersion, "3.1.0") < 0) {
            return getActivityUserByUserId(shId, activityId, userId);
        }
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndShId(shId, activityId.longValue());
        if (signUpInfo == null) {
            return null;
        }
        UserSignStateBo signState = signUpRequestPreService.resolveUserSignState(signUpInfo, userId, minaVersion);
        switch (signState.getDisplayMode()) {
            case FORMAL:
                return signState.getFormalUser();
            case COMPANY_PRE_PENDING:
            case COMPANY_PRE_REJECTED:
                return enrichCompanyPreUser(signState);
            default:
                return null;
        }
    }

    private XhySignUpUser enrichCompanyPreUser(UserSignStateBo signState) {
        XhySignUpUser user = signState.getCompanyPreUser();
        if (user == null || signState.getCompanyPre() == null) {
            return null;
        }
        user.setIsCompanyPre(true);
        user.setCompanyPreId(signState.getCompanyPre().getId());
        user.setCompanyPreStatus(signState.getCompanyPre().getStatus());
        user.setCompanyPreRejectReason(signState.getCompanyPre().getRejectReason());
        return user;
    }

    @Override
    public Map<String, Object> companyMembers(Integer shId, Integer activityId, Integer page, Integer limit,
                                              Integer jobId, Integer registrationStatus) {
        XhyActivity activity = activityService.findById(activityId);
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndShId(shId, activityId.longValue());
        // 分页由 Service 内部处理（该查询已改为拆分查询：集合查询必须先于 startPage 执行），
        // 调用方不能再 startPage，否则分页参数会被集合查询消费掉
        List<CompanyMembersBo> companyMembersBos = signUpUserService.getCompanyMembers(shId, signUpInfo.getId(), jobId, registrationStatus, activity.getBranchId(), page, limit);

        List<Long> adminIds = companyMembersBos.stream().map(CompanyMembersBo::getAdminId).collect(Collectors.toList());
        if(CollUtil.isNotEmpty(adminIds)){
            Map<Long, XhyUser> adminMap = MemberUserService.getByIds(adminIds);
            companyMembersBos.forEach(e -> e.setAdminName(adminMap.getOrDefault(e.getAdminId(), new XhyUser()).getUsername()));
        }

        Map<String, Object> map = new HashMap<>();
        map.put("count", ((int) PageInfo.of(companyMembersBos).getTotal()));
        map.put("list", companyMembersBos);
        return map;
    }

    @Override
    public Map<String, Object> companyMemberNotifyList(Integer shId, Integer activityId, Integer page, Integer limit, Integer jobId, Integer registrationStatus) {
        XhyActivity activity = activityService.findById(activityId);
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndShId(shId, activityId.longValue());
        // 分页由 Service 内部处理（拆分查询的集合查询必须先于 startPage 执行），调用方不能再 startPage
        List<CompanyMembersBo> companyMembersBos = signUpUserService.getCompanyMembers(shId, signUpInfo.getId(), jobId, registrationStatus, activity.getBranchId(), page, limit);
        List<Long> memberIds = companyMembersBos.stream().map(CompanyMembersBo::getMemberId).collect(Collectors.toList());
        List<XhyUser> userList = memberUserService.getByMemberIds(memberIds);
        Map<Long, List<XhyUser>> map = userList.stream().collect(Collectors.groupingBy(XhyUser::getMemberId));
        companyMembersBos.forEach(e -> {
            List<XhyUser> users = map.getOrDefault(e.getMemberId(), new ArrayList<>());
            List<UserBo> boList = users.stream().sorted(Comparator.comparingInt(XhyUser::getUserType)).map(XhyUser::toBo).collect(Collectors.toList());
            e.setUsers(boList);
        });
        Map<String, Object> res = new HashMap<>();
        res.put("list", companyMembersBos);
        res.put("total", PageInfo.of(companyMembersBos).getTotal());
        return res;
    }

    @Override
    public Map<String, Object> companySignStat(Integer shId, Integer activityId, Integer page, Integer limit,
                                               String keyword, Integer jobId) {
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndShId(shId, activityId.longValue());
        if (signUpInfo == null) {
            throw new ValidateException("报名配置不存在！");
        }
        // 分页由报名域在聚合查询上执行，调用方不能再 startPage
        List<CompanySignStatBo> statList = signUpUserService.getCompanySignStat(shId, signUpInfo.getId(),
                keyword, jobId, page, limit);
        List<Long> companyIds = statList.stream().map(CompanySignStatBo::getCompanyId)
                .filter(Objects::nonNull).filter(id -> id > 0).distinct().collect(Collectors.toList());

        // 当页单位的报名人员一次查完（不是逐个单位查），随列表一起返回，前端展开无需再请求
        Map<Long, List<XhySignUpUser>> companyUserMap = new HashMap<>();
        if (CollUtil.isNotEmpty(companyIds)) {
            List<XhySignUpUser> signUsers = signUpUserService.getCompanySignUsers(shId, signUpInfo.getId(), companyIds);
            if (CollUtil.isNotEmpty(signUsers)) {
                // 票种名称由报名费用域批量回填，与个人视图「报名票种」同源
                signUpUserService.setFeeInfo(signUsers);
                // 手机号/身份证掩码沿用列表同一套规则（协会开启「列表隐藏手机号」时同样打码）
                checkListCover(shId, signUsers, true, signUpInfo.getFormId());
                companyUserMap = signUsers.stream().collect(Collectors.groupingBy(XhySignUpUser::getCompanyId));
            }
        }

        // 管理员姓名批量回填，避免循环查库
        List<Long> adminIds = statList.stream().map(CompanySignStatBo::getAdminId)
                .filter(Objects::nonNull).filter(id -> id > 0).distinct().collect(Collectors.toList());
        if (CollUtil.isNotEmpty(adminIds)) {
            Map<Long, XhyUser> adminMap = MemberUserService.getByIds(adminIds);
            statList.forEach(stat -> {
                XhyUser admin = adminMap.get(stat.getAdminId());
                stat.setAdminName(admin == null ? null : admin.getUsername());
            });
        }
        Map<String, Object> result = new HashMap<>();
        result.put("count", (int) PageInfo.of(statList).getTotal());
        result.put("list", statList);
        result.put("userMap", companyUserMap);
        return result;
    }

    @Override
    public String updateCompanyDelegateSignUp(Integer shId, Long signUpUserId, Boolean delegate, String opName) {
        // 用底层 getById：需要自定义「报名记录不存在」文案，且要能判别 deleted / 跨租户
        XhySignUpUser signUpUser = signUpUserService.getById(signUpUserId);
        if (signUpUser == null || !Objects.equals(signUpUser.getShId(), shId)
                || Boolean.TRUE.equals(signUpUser.getDeleted())) {
            throw new ValidateException("报名记录不存在！");
        }
        if (signUpUser.getCompanyId() == null || signUpUser.getCompanyId() <= 0) {
            throw new ValidateException("该人员不是单位报名，不能设置参会代表！");
        }
        // 仅「报名成功(1)」与「报名成功-现场支付(6)」可设/取消参会代表
        if (!Arrays.asList(1, 6).contains(signUpUser.getRegistrationStatus())) {
            throw new ValidateException("仅报名成功的人员可设置参会代表！");
        }
        // 参会代表只在会员大会场景（活动配置了参会会员组织架构）下有意义
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(signUpUser.getSuId());
        XhyActivity activity = signUpInfo == null ? null : activityService.findById(signUpInfo.getSubjectId().intValue());
        if (activity == null || activity.getOrgId() == null || activity.getOrgId() == 0) {
            throw new ValidateException("当前活动未开启会员大会，不能设置参会代表！");
        }
        return signUpUserService.updateCompanyDelegateSignUp(shId, signUpUser.getSuId(), signUpUser.getCompanyId(),
                signUpUserId, delegate, opName);
    }

    private void setAgendaInfo(Integer shId, Integer activityId, List<XhySignUpUser> list) {        List<Long> actUserIds = list.stream().map(XhySignUpUser::getId).collect(Collectors.toList());
        Map<Long, List<Long>> map = activityAgendaService
                .getByActUserIdsAndActivityId(shId, activityId, actUserIds);
        list.forEach(e -> {
            List<Long> agendaIds = map.getOrDefault(e.getId(), new ArrayList<>());
            e.setAgendaIds(agendaIds);
        });
    }

    private void setTagInfo(List<XhySignUpUser> list) {
        activityTagService.setTagInfo(list);
    }

    /**
     * 活动报名列表
     */
    private List<XhySignUpUser> selectList(SignUpSearchBo searchBo, Boolean needPage) {
        searchBo.checkSortField();
        if (CollUtil.isNotEmpty(searchBo.getSearchCondition())) {
            List<Long> recordIds;
            try {
                recordIds = formService.searchRecord(searchBo.getShId(), searchBo.getFormId(), searchBo.getSearchCondition(), true);
            } catch (Exception e) {
                return new ArrayList<>(0);
            }
            recordIds = searchBo.getActUserIds() == null ? recordIds : new ArrayList<>(CollUtil.intersection(recordIds, searchBo.getActUserIds()));
            if (recordIds.isEmpty()) {
                return new ArrayList<>(0);
            }
            searchBo.setActUserIds(recordIds);
        }
        // bug 8014：综合搜索改为由 SQL 按报名时快照列（姓名/手机号/单位名称/姓名首字母）匹配，
        // 不再反查报名表单答案，因此关键字原样保留给 SQL（旧实现会清空 keyword 导致首字母搜不到）
        if (needPage) {
            PageHelper.startPage(searchBo.getPage(), searchBo.getSize());
        }

        return signUpUserService.getActivityUserList(searchBo);
    }


    @Override
    public Map<String, Integer> getNum(Integer shId, Integer activityId) {
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndShId(shId, activityId.longValue());
        int registrationCount = signUpUserService.getRegistrationNum(shId, signUpInfo.getId());
        int registrationCompanyCount = signUpUserService.getRegistrationCompanyNum(shId, signUpInfo.getId());
        int checkCompanyCount = signUpUserService.getCheckCompanyCount(shId, signUpInfo.getId());
        int checkCount = signUpUserService.getCheckCount(shId, signUpInfo.getId(), false);
        int checkOutCount = signUpUserService.getCheckOutCount(shId, signUpInfo.getId(), false);
        int drawCount = signUpUserService.getDrawCount(shId, signUpInfo.getId());
        int cancelUserCount = signUpUserService.getCancelUserCount(shId, signUpInfo.getId());

        Map<String, Integer> map = new HashMap<>();
        map.put("registrationNum", registrationCount);
        map.put("registrationCompanyNum", registrationCompanyCount);
        map.put("checkNum", checkCount);
        // 返回增加签退人数
        map.put("checkOutNum", checkOutCount);
        map.put("drawCount", drawCount);
        map.put("cancelUserCount", cancelUserCount);
        map.put("checkCompanyCount", checkCompanyCount);

        return map;
    }

    @Override
    public List<ActivityUserVo> getCheckUserList(Integer shId, Integer activityId, Date checkTime) {
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndShId(shId, activityId.longValue());
        if (signUpInfo == null) {
            logger.error("========未找到活动信息，activityId:{}", activityId);
            throw new ValidateException("未找到活动信息！");
        }
        return signUpUserService.getCheckUserList(shId, signUpInfo.getId(), checkTime);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer update(XhySignUpUser signUpUser) {
        XhySignUpUser old = getById(signUpUser.getId());
        if (old == null || Objects.equals(old.getDeleted(), 1)) {
            throw new ValidateException("未找到报名信息！");
        }
        XhySignUpInfo info = signUpInfoService.getSignUpInfoById(old.getSuId());
        if (info == null || !Objects.equals(info.getType(), SignUpTypeEnum.ACTIVITY.getType())) {
            throw new ValidateException("未找到活动报名信息！");
        }
        signUpUser.setShId(old.getShId());
        signUpUser.setSuId(old.getSuId());
        signUpUser.setUserId(old.getUserId());
        signUpUser.setMemberId(old.getMemberId());
        if (signUpUser.getMobile() != null) {
            signUpUserService.validUserMobile(signUpUser, 1);
        }
        Map<String, String> values = new HashMap<>();
        values.put(StaticFieldPool.USERNAME.getFieldProperty(), signUpUser.getUsername());
        values.put(StaticFieldPool.MOBILE.getFieldProperty(), signUpUser.getMobile());
        values.put(StaticFieldPool.COMPANY_NAME.getFieldProperty(), signUpUser.getCompanyName());
        values.put(StaticFieldPool.COMPANY_JOB.getFieldProperty(), signUpUser.getCompanyJob());
        // 旧端只传核心属性，也必须同步本场答案，不能再写回用户档案。
        for (XhyFormField field : formService.getFields(old.getShId(), info.getFormId(), false)) {
            String value = values.get(field.getFieldProperty());
            if (value != null) {
                SingleFieldAnswer answer = new SingleFieldAnswer();
                answer.setRecordId(old.getId());
                answer.setFieldId(field.getId());
                answer.setAnswers(Collections.singletonList(new FormAnswerItem(value)));
                formService.upsertSingleFieldAnswer(field, answer);
            }
        }
        boolean companyChanged = signUpUser.getCompanyName() != null
                && !Objects.equals(StrUtil.trimToEmpty(old.getCompanyName()), StrUtil.trimToEmpty(signUpUser.getCompanyName()));
        if (companyChanged) {
            old.setCompanyName(signUpUser.getCompanyName());
            signUpUserBasicService.fillRegistrationProfileSnapshot(info, Collections.singletonList(old));
            signUpUser.setCompanyName(old.getCompanyName());
        }
        signUpUser.setCompanyId(old.getCompanyId());
        signUpUser.setCompanyMemberId(old.getCompanyMemberId());
        if (signUpUser.getUsername() != null) {
            signUpUser.setFirstLetter(StrUtil.isBlank(signUpUser.getUsername()) ? "" : PinyinUtil.getFirstLetter(signUpUser.getUsername(), ""));
        }
        activityTagService.updateUserTag(signUpUser);
        Integer updated = signUpUserService.updateById(signUpUser);
        if (companyChanged) {
            userAttendWriteService.updateRegistrationCompany(Collections.singletonList(signUpUser));
        }
        return updated;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer deleteLogic(Integer shId, Long id, @Nullable Long optUserId) {
        signUpUserService.deleteUser(id, optUserId);

        banquetService.deleteByActUserId(shId, id);

        //删除参加信息
        XhySignUpUser signUpUser = getById(id);
        if(signUpUser != null) {
            XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(signUpUser.getSuId());
            userAttendWriteService.syncRegistrationCancel(signUpUser.getShId(), signUpInfo.getType(), signUpInfo.getSubjectId(), Collections.singletonList(signUpUser.getUserId()));
        }

        return 1;
    }

    @Override
    public Map<String, Object> getActivityReport(Integer shId, Integer activityId) {
        Map<String, Object> map = new HashMap<>();
        XhyActivity activity = activityService.findById(activityId);
        if (null == activity) {
            return null;
        }
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndShId(shId, activityId.longValue());

        map.put("activityName", activity.getTitle());
        map.put("registrationBeginsTime", DateUtil.format(activity.getRegistrationBeginsTime(), "yyyy-MM-dd HH:mm:ss"));
        map.put("registrationEndTime", DateUtil.format(activity.getRegistrationEndTime(), "yyyy-MM-dd HH:mm:ss"));
        map.put("activityStartTime", DateUtil.format(activity.getActivityStartTime(), "yyyy-MM-dd HH:mm:ss"));
        map.put("activityEndTime", DateUtil.format(activity.getActivityEndTime(), "yyyy-MM-dd HH:mm:ss"));
        map.put("activityAddress", activity.getActivityAddress());
        map.put("replyCount", commentService.getCountBySubjectId(activityId.longValue(), 1));

        // 捐款的情况统计
        List<ZpActivityDonateUserNameList> donateUserList = activityDonateService
                .selectActivityDonateUserForReport(activityId, shId, 1);

        BigDecimal activityDonateMoney = donateUserList.stream().map(ZpActivityDonateUserNameList::getTotalValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        map.put("activityDonateMoney", activityDonateMoney.doubleValue());
        map.put("activityDonateUserCount", donateUserList.size());
        map.put("activityDonateUserList", donateUserList);
        // 参与人员统计
        SignUpSearchBo searchBo = new SignUpSearchBo();
        searchBo.setShId(shId);
        searchBo.setActivityId(signUpInfo.getSubjectId().intValue());
        searchBo.setRegistrationStatus(1);
        searchBo.setSuId(signUpInfo.getId());
        List<ZpActivityUserListForReport> userList = signUpUserService
                .getUserListForReport(searchBo);
        map.put("registrationUserCount", userList.size());
        // 总人数包含带的其他人
        List<ZpActivityUserListForReport> unCheckUserList = userList.stream().filter(e -> e.getCheckStatus() == 0)
                .sorted(ZpActivityUserListForReport::compareTo).collect(Collectors.toList());
        List<ZpActivityUserListForReport> checkUserList = userList.stream().filter(e -> e.getCheckStatus() == 1)
                .sorted(ZpActivityUserListForReport::compareTo).collect(Collectors.toList());

        map.put("registrationUserCountWithOther", userList.size());
        map.put("checkUserCount", checkUserList.size());
        map.put("unCheckUserCount", unCheckUserList.size());
        map.put("checkUserList", checkUserList);
        map.put("unCheckUserList", unCheckUserList);
        return map;

    }

    @Override
    public List<Long> selectCheckUserIdList(Integer shId, Integer activityId, boolean isMember) {
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndShId(shId, activityId.longValue());
        return signUpUserService.selectCheckUserIdList(shId, signUpInfo.getId(), isMember);
    }

    @Override
    public Integer findCheckedUserNum(Boolean isMember, Integer activityId, Integer shId) {
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndShId(shId, activityId.longValue());
        return signUpUserService.getCheckCount(shId, signUpInfo.getId(), isMember);
    }

    /**
     * 批量导出数据 不带压缩包 直接将数据导出到目标路径
     */
    @Override
    public void activityUserExportWithNoZip(Integer shId, Date startTime, Date endTime, Long taskId, String saveKey){
        //先获取哪些活动在时间范围内
        List<XhyActivity> activityList = activityService.getActivityList(shId, startTime, endTime);
        if(CollUtil.isEmpty(activityList)){
            return;
        }

        //获取所有的报名信息
        List<Integer> activityIds = activityList.stream().map(XhyActivity::getId).collect(Collectors.toList());
        List<XhySignUpInfo> signUpInfoList = signUpInfoService.getListBySubjectIds(activityIds, SignUpTypeEnum.ACTIVITY.getType());
        if(CollUtil.isEmpty(activityList)){
            return;
        }

        //获取所有有效的报名人员
        List<Long> suIds = signUpInfoList.stream().map(XhySignUpInfo::getId).collect(Collectors.toList());
        Map<Long, List<XhySignUpUser>> signUpUserMap = signUpUserService.findSignUpSucUserBySuIds(shId, suIds);
        if(CollUtil.isEmpty(signUpUserMap)){
            return;
        }

        //构造活动和报名人员的映射关系
        Map<Long, Long> signUpIdMap = signUpInfoList.stream().collect(Collectors.toMap(XhySignUpInfo::getId, XhySignUpInfo::getSubjectId, (a, b) -> a));
        Map<Long, List<XhySignUpUser>> activitySignUpUserMap = signUpUserMap.entrySet().stream()
                .filter(e -> signUpIdMap.containsKey(e.getKey()))
                .collect(Collectors.toMap(e -> signUpIdMap.get(e.getKey()), Map.Entry::getValue));

        //遍历每个活动 每个活动导出一个文件
        for (XhyActivity activity : activityList) {
            //无报名人员的则跳过
            List<XhySignUpUser> xhySignUpUsers = activitySignUpUserMap.get(Long.valueOf(activity.getId()));
            if(CollUtil.isEmpty(xhySignUpUsers)){
                continue;
            }
            SignUpSearchBo searchBo = new SignUpSearchBo();
            searchBo.setShId(shId);
            searchBo.setActivityId(activity.getId());
            searchBo.setRegistrationStatus(RegistrationStatusEnum.SUCCESS.getStatus());
            searchBo.setNeedAttachments(false);
            //生成excel文件 并复制到指定目录下
            String exportUrl = activityUserListForExport(searchBo, taskId, false);
            if(StrUtil.isBlank(exportUrl)){
                continue;
            }
            cosClientUtils.copyFile(COSClientUtils.getKey(URLUtil.decode(exportUrl)), saveKey + activity.getTitle() + ".xlsx");
        }

    }

    @Override
    public String activityUserListForExport(SignUpSearchBo searchBo, Long taskId, boolean throwException) {
        Integer shId = searchBo.getShId();
        Integer activityId = searchBo.getActivityId();

        List<XhySignUpUser> userList = getList(searchBo, false, false);

        if (CollUtil.isEmpty(userList)) {
            if(throwException){
                throw new ValidateException("暂无数据！");
            }else{
                return "";
            }
        }

        // 同订单参会者排在一起，便于订单列纵向合并
        userList = sortUsersByRequestIdFirstSeen(userList);

        XhyActivity activity = activityService.getById(activityId);
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(searchBo.getSuId());
        if (signUpInfo == null) {
            throw new ValidateException("报名信息不存在！");
        }
        // 附件文件名用报名表单姓名/证件号，不用用户表
        signUpUserService.fillPersonalInfoFromSignForm(shId, signUpInfo.getFormId(), userList);
        // 未设置票种（报名配置下无票种记录）的活动不产生缴费/订单/开票，导出时不追加订单/支付/发票列
        boolean hasTicketType = CollUtil.isNotEmpty(signUpInfoService.getFeeList(signUpInfo.getId(), shId));

        //获取表头
        List<XhyListColumnConfig> columnConfigs = listColumnConfigService.getListColumns(shId, activity.getActivityType(),
                ListColumnTypeEnum.SIGNUP.getType(), activityId.longValue());

        if (CollUtil.isNotEmpty(searchBo.getColumnIds())) {
            Map<Long, XhyListColumnConfig> colMap = columnConfigs.stream().collect(Collectors.toMap(XhyListColumnConfig::getFieldId, e -> e));
            columnConfigs = searchBo.getColumnIds().stream().map(colMap::get).collect(Collectors.toList());
        }

        // 添加空值检查，防止空指针异常
        if (CollUtil.isEmpty(columnConfigs)) {
            return "";
        }

        //获取需要导出的字段
        List<FormFieldBo> showColumns = columnConfigs.stream()
                .filter(config -> config != null && Boolean.TRUE.equals(config.getShow()))
                .filter(e -> !Objects.equals("checkButton", e.getProp()))
                .filter(e -> !Objects.equals("registrationId", e.getProp()))
                .map(XhyListColumnConfig::trans2Field)
                .collect(Collectors.toList());
        // 去掉票种金额，保留票种名称
        splitFeeColumnsForExport(showColumns);
        //导出字段默认添加报名id（fieldName 参与合并列匹配，改名须同步 mergeColumnHeaders）
        showColumns.add(new FormFieldBo("requestId", "报名id"));
        //在表格前面添加活动信息字段
        showColumns.add(0, new FormFieldBo("activityTitle", "活动名称"));
        showColumns.add(1, new FormFieldBo("branchName", "所属"));
        showColumns.add(2, new FormFieldBo("activityStartTime", "活动时间"));

        //获取活动信息
        String activityTitle = activity.getTitle();
        Map<Integer, String> branchMap = branchService.getBranchMap(activity.getShId(), true);

        String activityStartTime = "";
        if(activity.getActivityStartTime() != null){
            activityStartTime = DateUtil.format(activity.getActivityStartTime(), DatePattern.NORM_DATETIME_PATTERN);
        }

        //获取用户对应的活动环节id
        Map<Long, List<ZpActivityAgendaUser>> agendaUserMap = getAgendaUserMap(shId, activityId);

        //获取环节id对应的环节名 --
        Map<Long, String> agendaMap = getAgendaMap(shId, activityId);
        List<String> customerHeaders = new ArrayList<>(agendaMap.values());
        customerHeaders.add("签到管理员");
        // 订单/支付/开票列放在表格最后（签到管理员之后）；无票种活动不导出这些列
        if (hasTicketType) {
            customerHeaders.addAll(Arrays.asList(ORDER_EXPORT_LABELS));
        }

        List<Long> signUserIds = userList.stream().map(XhySignUpUser::getId).collect(Collectors.toList());
        Map<Long, List<XhyCheckRecord>> checkMap = signUpUserService.getCheckRecordBySignUserIds(signUserIds);
        Map<Long, SignUserFeeNameDto> feeDtoMap = signUpUserService.getSignUserFeeDtoBySignUserIds(signUserIds);
        // 订单/开票信息仅在有票种的活动下才查：无票种活动没有支付单，避免无谓查询
        Map<Long, SignUpOrderExportInfoBo> orderInfoMap = Collections.emptyMap();
        if (hasTicketType) {
            List<Long> requestIds = userList.stream().map(XhySignUpUser::getRequestId)
                    .filter(Objects::nonNull).filter(id -> id > 0).distinct().collect(Collectors.toList());
            orderInfoMap = signUpRequestService.getOrderExportInfoByRequestIds(shId, requestIds);
        }

        //修改为lambda
        Map<Long, List<String>> agenda = agendaUserMap.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey,
                p -> p.getValue().stream().map(ZpActivityAgendaUser::getAgendaId).map(agendaMap::get)
                        .collect(Collectors.toList())));

        Map<Long, List<Object>> customerData = new HashMap<>();
        List<SignUpUserExportBo> exportBos = new ArrayList<>();
        Map<Long, Object> mergeGroupKeyByRecordId = new HashMap<>(userList.size());
        for (int rowIndex = 0; rowIndex < userList.size(); rowIndex++) {
            XhySignUpUser signUpUser = userList.get(rowIndex);
            SignUpUserExportBo exportBo = new SignUpUserExportBo();
            BeanUtils.copyProperties(signUpUser, exportBo);
            List<XhyCheckRecord> checkRecords = checkMap.get(signUpUser.getId());
            String checkTime = "", checkOutTime = "";
            if (CollUtil.isNotEmpty(checkRecords)) {
                checkTime = checkRecords.stream().filter(e -> e.getType() == 1)
                        .map(e -> DateUtil.format(e.getCreateTime(), "yyyy-MM-dd HH:mm:ss"))
                        .collect(Collectors.joining(System.lineSeparator()));
                checkOutTime = checkRecords.stream().filter(e -> e.getType() == 2)
                        .map(e -> DateUtil.format(e.getCreateTime(), "yyyy-MM-dd HH:mm:ss"))
                        .collect(Collectors.joining(System.lineSeparator()));
            }
            checkTime = StrUtil.isNotBlank(checkTime) ? checkTime : signUpUser.getCheckTime() != null ? DateUtil.format(signUpUser.getCheckTime(), "yyyy-MM-dd HH:mm:ss") : "";
            checkOutTime = StrUtil.isNotBlank(checkOutTime) ? checkOutTime : signUpUser.getCheckOutTime() != null ? DateUtil.format(signUpUser.getCheckOutTime(), "yyyy-MM-dd HH:mm:ss") : "";
            exportBo.setCheckTime(checkTime);
            exportBo.setCheckOutTime(checkOutTime);
            exportBo.setRegistrationTime(DateUtil.format(signUpUser.getRegistrationTime(), "yyyy-MM-dd HH:mm:ss"));
            exportBo.setRegistrationStatus(RegistrationStatusEnum.getDescByStatus(signUpUser.getRegistrationStatus()));
            exportBo.setCost(formatExportCost(signUpUser.getCost()));
            SignUserFeeNameDto feeDto = feeDtoMap.getOrDefault(signUpUser.getId(), new SignUserFeeNameDto());
            exportBo.setFeeNames(feeDto.getFeeNames());
            exportBo.setGender(GenderEnum.getByGender(signUpUser.getGender()));
            exportBo.setActivityDuration(signUpUser.getActivityDuration(checkRecords));
            exportBo.setGroupInfo(CommonUtil.isNotBlank(signUpUser.getScanCode()) ? signUpUser.getScanCode().split("-")[0] : "");
            exportBo.setRequestId(signUpUser.getRequestId() == null ? "" : String.valueOf(signUpUser.getRequestId()));
            exportBo.setAdminName(signUpUser.getAdminName());
            exportBo.setActivityTitle(activityTitle);
            exportBo.setBranchName(branchMap.get(signUpUser.getBranchId()));
            exportBo.setActivityStartTime(activityStartTime);

            SignUpOrderExportInfoBo orderInfo = orderInfoMap.get(signUpUser.getRequestId());
            if (orderInfo != null) {
                BeanUtils.copyProperties(orderInfo, exportBo);
            }
            // 同报名单合并；加前缀避免与无订单行的 userId 字符串碰撞
            if (signUpUser.getRequestId() != null && signUpUser.getRequestId() > 0) {
                mergeGroupKeyByRecordId.put(signUpUser.getId(), "req:" + signUpUser.getRequestId());
            } else {
                mergeGroupKeyByRecordId.put(signUpUser.getId(), "user:" + signUpUser.getId());
            }

            exportBos.add(exportBo);
            List<Object> columnData = new ArrayList<>();
            //处理环节
            for (String agendaName : agendaMap.values()) {
                List<String> agendaList = agenda.get(signUpUser.getId());
                if (agendaList != null && agendaList.contains(agendaName)) {
                    columnData.add(agendaName);
                } else {
                    columnData.add("");
                }
            }
            columnData.add(signUpUser.getCheckAdminName());
            // 订单信息追加在最后（与 customerHeaders 对齐，无票种活动不追加）
            if (hasTicketType) {
                Map<String, String> orderPropMap = exportBo.getPropValueMap();
                for (String prop : ORDER_EXPORT_PROPS) {
                    columnData.add(orderPropMap.getOrDefault(prop, ""));
                }
            }
            customerData.put(signUpUser.getId(), columnData);
        }

        // 合并列按最终表头叶子中文名解析列号（非 prop）。
        // 改列名时须与 ORDER_EXPORT_LABELS、上方 customerHeaders、showColumns 中「报名id」保持一致；
        // 无票种活动不导出订单列，合并列里也不能带上它们，否则匹配不到列号
        List<String> mergeColumnHeaders = new ArrayList<>();
        mergeColumnHeaders.add("报名id");
        if (hasTicketType) {
            mergeColumnHeaders.addAll(Arrays.asList(ORDER_EXPORT_LABELS));
        }
        FormExportDto formExportDto = FormExportDto.builder().shId(shId)
                .columnConfigs(showColumns)
                .formId(signUpInfo.getFormId())
                .recordIds(signUserIds)
                .customerData(customerData)
                .customerHeaders(customerHeaders)
                .exportTitle(activity.getTitle())
                .needCommitInfo(false)
                .isUpdateAttachmentSize(true)
                .taskId(taskId)
                .bizProps(exportBos)
                .needAttachments(searchBo.getNeedAttachments())
                .mergeGroupKeyByRecordId(mergeGroupKeyByRecordId)
                .mergeColumnHeaders(mergeColumnHeaders)
                .build();
        return formService.exportByColumn(formExportDto);
    }

    /**
     * 导出时去掉 cost（票种金额），保留/补齐「票种名称」
     */
    private void splitFeeColumnsForExport(List<FormFieldBo> showColumns) {
        for (int i = 0; i < showColumns.size(); i++) {
            FormFieldBo column = showColumns.get(i);
            if (!Objects.equals("cost", column.getFieldProperty())) {
                continue;
            }
            boolean hasFeeNames = showColumns.stream().anyMatch(c -> Objects.equals("feeNames", c.getFieldProperty()));
            if (!hasFeeNames) {
                showColumns.set(i, new FormFieldBo("feeNames", "票种名称"));
            } else {
                showColumns.remove(i);
                showColumns.stream()
                        .filter(c -> Objects.equals("feeNames", c.getFieldProperty()))
                        .forEach(c -> c.setFieldName("票种名称"));
            }
            return;
        }
        showColumns.stream()
                .filter(c -> Objects.equals("feeNames", c.getFieldProperty()))
                .forEach(c -> c.setFieldName("票种名称"));
    }

    /**
     * 按 requestId 首次出现顺序分组，同组内保持原相对顺序
     */
    private List<XhySignUpUser> sortUsersByRequestIdFirstSeen(List<XhySignUpUser> userList) {
        Map<Long, List<XhySignUpUser>> groups = new LinkedHashMap<>();
        long lonelySeq = 0;
        for (XhySignUpUser user : userList) {
            Long key = (user.getRequestId() != null && user.getRequestId() > 0)
                    ? user.getRequestId()
                    : --lonelySeq;
            groups.computeIfAbsent(key, k -> new ArrayList<>()).add(user);
        }
        return groups.values().stream().flatMap(Collection::stream).collect(Collectors.toList());
    }

    private String formatExportCost(BigDecimal cost) {
        if (cost == null) {
            return "";
        }
        if (cost.stripTrailingZeros().scale() <= 0) {
            return cost.toBigInteger().toString();
        }
        return cost.toString();
    }


    private Map<Long, String> getAgendaMap(Integer shId, Integer activityId) {
        ZPExample example1 = new ZPExample(TkActivityAgenda.class);
        example1.or().andEqualTo("shId", shId).andEqualTo("activityId", activityId)
                .andEqualTo("deleted", 0)
                .andEqualTo("needChosen", true);
        example1.selectProperties("id", "title");
        List<TkActivityAgenda> tkActivityAgenda = activityAgendaMapper.selectByExample(example1);
        return tkActivityAgenda.stream()
                .collect(Collectors.toMap(TkActivityAgenda::getId, TkActivityAgenda::getTitle, (a, b) -> a));
    }

    private Map<Long, List<ZpActivityAgendaUser>> getAgendaUserMap(Integer shId, Integer activityId) {
        ZPExample example = new ZPExample(ZpActivityAgendaUser.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0).andEqualTo("activityId", activityId);
        example.selectProperties("actUserId", "agendaId");
        List<ZpActivityAgendaUser> agendaUser = activityAgendaUserMapper.selectByExample(example);
        return agendaUser.stream()
                .collect(Collectors.groupingBy(ZpActivityAgendaUser::getActUserId));
    }

    @Override
    public XhySignUpUser getActivityUserByUserId(Integer shId, Integer activityId, Long userId) {
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndShId(shId, activityId.longValue());

        XhySignUpUser signUpUser = signUpUserService.getEffectiveUser(shId, signUpInfo.getId(), userId);
        if (signUpUser != null) {
            signUpUser.setActivityId(activityId);
        }
        return signUpUser;
    }

    @Override
    public List<XhySignUpUser> getByIds(List<Long> actUserIds) {
        return signUpUserService.getByIds(actUserIds);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int sign(Integer shId, Integer activityId, Long userId, String signPic) {
        XhySignUpUser signUpUser = getActivityUserByUserId(shId, activityId, userId);
        if (signUpUser == null || signUpUser.getRegistrationStatus() != 1) {
            throw new BizException("您未报名或审核未通过，无法签到！");
        }
        XhyActivity activity = activityService.findById(activityId);
        // 开启重复签到校验且已签到：通行证「补签/重签」仍走本接口，但只更新签名图，不能当成一次新签到拦掉
        if (activity.getCheckRepeat() && signUpUser.getCheckStatus() == 1) {
            if (StrUtil.isNotBlank(signPic)) {
                XhySignUpUser signPicPatch = new XhySignUpUser();
                signPicPatch.setId(signUpUser.getId());
                signPicPatch.setSignPic(signPic);
                return signUpUserService.updateById(signPicPatch);
            }
            throw new BizException("请勿重复签到！");
        }
        if (activity.getActivityEndTime() != null && activity.getActivityEndTime().before(new Date())) {
            throw new BizException("活动已结束，无法签到！");
        }
        signUpUser.setSignPic(signPic);
        signUpUser.setCheckStatus(1);
        signUpUser.setCheckTime(new Date());
        signUpUserService.addCheckRecord(signUpUser, 1);

        userPointAutoGrantService.addUserPoint(shId, signUpUser.getMemberId(), userId,
                activityId.longValue(), UserPointEnum.ACTIVITY_ACTIVE, signUpUser.getCompanyMemberId());
        int count = signUpUserService.updateById(signUpUser);

        if (needSignCreditAfterSign(activity)) {
            signUpCertService.enqueueCertAward(signUpUser.getId());
        }

        userAttendWriteService.updateAttendTime(signUpUser.getShId(), activity.getId().longValue(),
                resolveActivityAttendSubjectType(activity), Lists.newArrayList(signUpUser.getUserId()), signUpUser.getCheckTime());
        tryAutoAssignSeatOnCheckIn(signUpUser.getShId(), activityId, signUpUser.getId());
        return count;
    }

    /**
     * 活动签到打卡：扫码即完成，免签名、免提交。
     * 与签到分开处理——只写签到记录（type=3）作为一次到场凭据，不回写报名记录的签到状态，
     * 因此「已签到人数/签到率」等既有统计口径不受影响；允许重复打卡，每次调用新增一条记录。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Date checkIn(Integer shId, Integer activityId, Long userId) {
        XhyActivity activity = activityService.findById(activityId);
        if (activity == null || Objects.equals(activity.getDeleted(), 1)) {
            throw new ValidateException("活动异常！");
        }
        if (!Boolean.TRUE.equals(activity.getCheckIn())) {
            throw new BizException("该活动未开启打卡！");
        }
        // 报名人合法性检测：与签到同口径，未报名/审核未通过不产生打卡记录
        XhySignUpUser signUpUser = getActivityUserByUserId(shId, activityId, userId);
        if (signUpUser == null || signUpUser.getRegistrationStatus() != 1) {
            throw new BizException("您未报名或审核未通过，无法打卡！");
        }
        // 打卡受活动时间限制：未开始/已结束都不可打卡
        Date now = new Date();
        if (activity.getActivityStartTime() != null && now.before(activity.getActivityStartTime())) {
            throw new BizException("活动未开始，无法打卡！");
        }
        if (activity.getActivityEndTime() != null && now.after(activity.getActivityEndTime())) {
            throw new BizException("活动已结束，无法打卡！");
        }
        // 打卡记录只落 xhy_check_record(type=3)，不动 signUpUser 的 checkStatus/checkTime
        return signUpUserService.addCheckInRecord(signUpUser);
    }

    /**
     * 活动签退
     *
     * @param shId       商会id
     * @param activityId 活动id
     * @param userId     用户id
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void signOut(Integer shId, Integer activityId, Long userId) {
        XhyActivity activity = activityService.findById(activityId);
        // 合法性检测
        if (activity == null || activity.getDeleted() == 1) {
            throw new ValidateException("活动异常！");
        }

        // 报名用户合法性检测
        XhySignUpUser activityUser = getActivityUserByUserId(shId, activityId, userId);
        if (activityUser == null || activityUser.getRegistrationStatus() < 1) {
            throw new ValidateException("您未报名或审核未通过，无法签退！");
        }
        // 未签到不允许签退
        Integer checkStatus = activityUser.getCheckStatus();
        if (checkStatus == null || Objects.equals(checkStatus, ActivityCheckStatusEnum.ACTIVITY_CHECK_STATUS_NO_CHECK.getKey())) {
            throw new ValidateException("您未签到，无法签退！");
        }
        // 签退只允许一次：已签退再扫码不再新增签退记录，避免出现多次签退记录
        if (Objects.equals(checkStatus, ActivityCheckStatusEnum.ACTIVITY_CHECK_STATUS_CHECK_OUT.getKey())) {
            throw new ValidateException("您已签退，请勿重复签退！");
        }

        // 活动未开始 无法签退
        Date now = new Date();
        Date startTime = activity.getActivityStartTime();
        if (startTime == null || now.before(startTime)) {
            throw new ValidateException("活动未开始，无法签退");
        }

        // 签退
        activityUser.setCheckStatus(2);
        activityUser.setCheckOutTime(now);
        signUpUserService.updateById(activityUser);

        signUpUserService.addCheckRecord(activityUser, 2);
    }

    @Override
    public ActivityPass getPass(Long id) {
        return buildPass(id, getById(id));
    }

    @Override
    public ActivityPass getPass(Long id, Integer shId) {
        if (shId == null) {
            return getPass(id);
        }
        XhySignUpUser activityUser = signUpUserService.getByIdAndShId(id, shId);
        if (activityUser == null) {
            throw new ValidateException("报名信息不存在！");
        }
        return buildPass(id, activityUser);
    }

    /**
     * 会员端通行证：匿名与登录按不同规则校验。
     * 匿名访问（该接口在会员端免签名单内）必须带报名配置 id（suId）且与记录归属一致，
     * 否则只靠报名记录 id 顺序遍历就能读取他人通行证；
     * 已登录访问只允许查看本人的通行证——活动详情页按当前登录用户取报名记录，传的就是本人 id，
     * 校验归属可以堵住"用自己的 token 按 id 横向读他人通行证"。
     */
    @Override
    public ActivityPass getPass(Long id, Long suId, Long userId) {
        XhySignUpUser activityUser = getById(id);
        boolean anonymous = userId == null || userId == 0L;
        if (anonymous) {
            if (suId == null || !suId.equals(activityUser.getSuId())) {
                throw new ValidateException("通行证参数不匹配！");
            }
        } else {
            if (!userId.equals(activityUser.getUserId())) {
                throw new ValidateException("无权查看该通行证！");
            }
            // 已登录时 suId 非必填，但传了也要与记录一致，避免参数前后不一致
            if (suId != null && !suId.equals(activityUser.getSuId())) {
                throw new ValidateException("通行证参数不匹配！");
            }
        }
        return buildPass(id, activityUser);
    }

    private ActivityPass buildPass(Long id, XhySignUpUser activityUser) {
        if (!Arrays.asList(RegistrationStatusEnum.SUCCESS.getStatus(),
                RegistrationStatusEnum.SUCCESS_LIVE_PAY.getStatus()).contains(activityUser.getRegistrationStatus())) {
            return null;
        }
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(activityUser.getSuId());

        setTagInfo(Collections.singletonList(activityUser));

        XhyUser user = userService.getById(activityUser.getUserId());
        XhyMember member = memberService.getMemberById(activityUser.getMemberId());
        XhyActivity activity = activityService.getById(signUpInfo.getSubjectId().intValue());
        payInvoiceSettingExtService.setActivitySetting(activity);
        List<SignUserFeeDto> feeDtoList = signUpUserService.getFeeListBySignUserId(activityUser.getShId(), activityUser.getId());

        ActivityPass pass = new ActivityPass();
        pass.setId(id);
        pass.setRequestId(activityUser.getRequestId());
        pass.setHandSigned(activity.getHandSigned());
        pass.setFeeList(feeDtoList);
        BeanUtils.copyProperties(activityUser, pass);
        BeanUtils.copyProperties(user, pass);
        if (member != null && !member.getDeleted()) {
            pass.setJobName(member.getJobName());
            // 设置用户关联的会员的已缴费至
            setMemberPayInfo(member, pass);
        } else if (user.getCompanyId() != null && user.getCompanyId() > 0) {
            XhyMember companyMember = memberService.getByCompanyId(user.getCompanyId());
            if (companyMember != null) {
                setMemberPayInfo(companyMember, pass);
                pass.setJobName(companyMember.getJobName() + UserTypeEnum.STAFF.getDesc());
            }
        }

        pass.setDrawNo(activityUser.getDrawNo());
        if (signUpInfo.getCertId() != null && signUpInfo.getCertId() > 0) {
            String certLevel = certService.getCertLevelByUserIdAndCertId(activityUser.getUserId(), signUpInfo.getCertId());
            pass.setCertLevel(certLevel == null ? "无等级" : certLevel);
        }
        pass.setIsMember(member == null ? 0 : 1);
        pass.setActivityName(activity.getTitle());
        pass.setActivityNumber("0".equals(activityUser.getScanCode()) ? null : activityUser.getScanCode());
        pass.setTagName(activityUser.getTagName());
        pass.setFeeName(feeDtoList.isEmpty() ? "" : feeDtoList.get(0).getFeeName());
        pass.setFeeDesc(feeDtoList.isEmpty() ? "" : feeDtoList.get(0).getFeeDesc());

        pass.setCanWxPay(activity.getPayAccountId() != null && activity.getPayAccountId() > 0);
        //选择参与的议程/环节
        Map<Long, Long> agendaMap = activityAgendaService.getAgendaIdsByActUserId(activityUser.getId(), activity.getId());
        pass.setChosenAgenda(new ArrayList<>(agendaMap.keySet()));

        pass.setStartTime(activity.getActivityStartTime());
        //资源分配信息
        List<ActivityResourceVo> resourceInfos = banquetService.getSignUserAllocateResource(activity.getShId(), activity.getId(), id);
        pass.setResourceInfos(resourceInfos);
        XhyMeetingSeat meetingSeat = meetingSeatService.getSeatByActUserId(activityUser.getId());
        if (meetingSeat != null) {
            pass.setMeetingSeat(meetingSeatService.formatMeetingSeatLabel(
                    activity.getShId(), activity.getId(), meetingSeat));
            XhyMeetingSeatLayout layout = meetingSeatService.getLayout(activity.getId(), activity.getShId());
            if (layout != null && layout.getGuideArticleId() != null && layout.getGuideArticleId() > 0) {
                pass.setMeetingSeatGuideArticleId(layout.getGuideArticleId());
            }
        }
        List<TkActivityPrize> prize = activityPrizeUserMapper.getByActUserId(activity.getId(), id);
        pass.setPrizeList(prize);

        setFeeName(pass, activityUser);
        setSignUpFormInfo(pass, activityUser);

        return pass;
    }

    /**
     * 通行证展示表单回填（上提自 SignUpCardShowService，避免 signup 域引用 activity 的 ActivityPass/TkActivityPrize）。
     */
    public void setSignUpFormInfo(ActivityPass pass, XhySignUpUser activityUser) {
        List<Long> cardShowIds = signUpCardShowService.getPassCardShowIds(activityUser.getSuId());
        List<Long> cardShowIdsStar = signUpCardShowService.getPassCardShowIdsStar(activityUser.getSuId());
        if (cardShowIds.isEmpty()) {
            return;
        }
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(activityUser.getSuId());
        if (SignUpTypeEnum.getByType(signUpInfo.getType()) == null) {
            return;
        }
        XhyFormAnswer answers = formService.getAnsByRecordIdLimitOne(signUpInfo.getShId(), signUpInfo.getFormId(), activityUser.getId());
        if (answers == null) {
            return;
        }
        //通过Fields查询 泛型为字段类的List集合
        List<XhyFormField> formQuestion = formService.getFields(signUpInfo.getShId(), signUpInfo.getFormId(), false);
        if (formQuestion.isEmpty()) {
            return;
        }

        Map<Long, FormFieldBo> map = formQuestion.stream().map(e -> {
            FormFieldBo formFieldBo = new FormFieldBo();
            BeanUtils.copyProperties(e, formFieldBo);
            formFieldBo.setStar(cardShowIdsStar.contains(e.getId()));
            return formFieldBo;
        }).collect(Collectors.toMap(FormFieldBo::getId, e -> e));
        //返回字段类型渲染富文本；value 使用 FormFieldBo.getAnswer()，内部会将 otherOption 以 "答案:其他内容" 的格式拼接
        List<Pair<FormFieldBo, String>> signInfos = answers.getAnswers().stream().filter(e -> cardShowIds.contains(e.getId()))
                .map(e -> new Pair<>(map.getOrDefault(e.getId(), new FormFieldBo()), e.getAnswer()))
                .collect(Collectors.toList());

        pass.setSignInfos(signInfos);
    }

    private void setMemberPayInfo(XhyMember member, ActivityPass pass) {
        Date payedTo = member.getPayedTo();
        TKJob job = jobService.findById(member.getJobId());
        BigDecimal fee = memberService.getMembershipFeeByMemberId(member, job);
        boolean needPay = fee != null && fee.doubleValue() > 0;
        pass.setMemberPayTo(payedTo);
        // 为空或者逾期了 就是欠费待交
        pass.setMemberArrears(needPay && (payedTo == null || payedTo.before(new Date())));
    }

    private void setFeeName(ActivityPass pass, XhySignUpUser signUpUser) {
        Long requestId = signUpUser.getRequestId();
        if (requestId == null || requestId <= 0) {
            return;
        }
        BigDecimal totalFee = signUpUserService.getSignUpFee(requestId);
        if (totalFee.doubleValue() > 0) {
            XhySignUpRequest request = signUpRequestService.findById(signUpUser.getRequestId());
            Map<Long, String> map = signUpRequestService.getFeeNamesByRequestIds(Collections.singletonList(request.getId()));
            pass.setOrderInfo(map.getOrDefault(request.getId(), ""));
            pass.setTotalFee(totalFee);
            if (request.getPyId() <= 0) {
                pass.setPayStatus(-2);
            } else {
                TkPayNotify payNotify = payNotifyService.getById(request.getPyId());
                if (payNotify != null) {
                    pass.setPayStatus(payNotify.getPayStatus());
                    pass.setNotifyId(payNotify.getId());
                }
            }
        }
    }

    @Override
    public void updateById(XhySignUpUser activityUser) {
        signUpUserService.updateById(activityUser);
    }

    @Override
    public XhySignUpUser getById(Long id) {
        XhySignUpUser signUpUser = signUpUserService.getById(id);
        if (signUpUser == null) {
            throw new ValidateException("未找到报名人员信息！");
        }
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(signUpUser.getSuId());
        signUpUser.setActivityId(signUpInfo.getSubjectId().intValue());
        return signUpUser;
    }

    @Override
    public void updateNote(Long id, String note, Integer shId) {
        if (shId != null && signUpUserService.getByIdAndShId(id, shId) == null) {
            throw new ValidateException("报名信息不存在！");
        }
        XhySignUpUser activityUser = new XhySignUpUser();
        activityUser.setId(id);
        activityUser.setAdminNote(note);
        signUpUserService.updateById(activityUser);
    }

    @Override
    public void batchUpdateNote(List<Long> ids, String note, Integer shId) {
        if (CollUtil.isEmpty(ids)) {
            throw new ValidateException("请先选择报名人员");
        }
        if (shId != null) {
            for (Long id : ids) {
                if (signUpUserService.getByIdAndShId(id, shId) == null) {
                    throw new ValidateException("报名信息不存在！");
                }
            }
        }
        signUpUserService.updateAdminNote(ids, note);
    }

    @Override
    public int getIncrease(Integer shId, Integer activityId, Date lastTime) {
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndShId(shId, activityId.longValue());
        return signUpUserService.getIncrease(signUpInfo.getId(), lastTime);
    }

    @Override
    public Map<Long, Long> getRegisteredUser(Integer shId, Integer activityId, Boolean isMember) {
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndShId(shId, activityId.longValue());
        return signUpUserService.getRegisteredUserByIsMember(shId, signUpInfo.getId(), isMember, null, null, null, null);
    }

    @Override
    public List<XhySignUpUser> getAgentList(Integer shId, Long userId, Integer activityId) {
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndShId(shId, activityId.longValue());
        return signUpUserService.getAgentList(signUpInfo.getId(), userId);
    }

    @Override
    public Map<String, XhySignUpUser> getByActivityId(Integer shId, Integer activityId) {
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndShId(shId, activityId.longValue());

        List<XhySignUpUser> activityUsers = signUpUserService.getRegisteredList(shId, signUpInfo.getId());
        signUpUserService.setMemberInfo(activityUsers);
        return activityUsers.stream().collect(Collectors.toMap(XhySignUpUser::getMobile, e -> e));
    }

    @Override
    public void batchUpdate(List<XhySignUpUser> needUpdates) {
        signUpUserService.batchUpdate(needUpdates);
    }

    @Override
    public void batchInsert(List<XhySignUpUser> importList) {
        signUpUserService.batchInsert(importList);
    }

    @Override
    public List<XhySignUpUser> getListByActivityIdAndRegisterId(Long requestId, Integer page, Integer size) {
        PageHelper.startPage(page, size);
        List<XhySignUpUser> activityUsers = signUpUserService.getListByRequestId(requestId);
        signUpUserService.setMemberInfo(activityUsers);
        return activityUsers;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public XhySignUpUser scanCode(String scanCode, Integer activityId, Long userId, Integer adminBranch) {
        return scanCode(scanCode, activityId, userId, adminBranch, null);
    }

    @Override
    public XhySignUpUser scanCode(String scanCode, Integer activityId, Long userId, Integer adminBranch, Integer shId) {
        if (shId != null && activityService.getByIdAndShId(activityId, shId) == null) {
            throw new ValidateException("活动不存在！");
        }
        if (!redisUtil.tryLock(Constants.ACTIVITY_SCAN_CODE + scanCode, 5000)) {
            throw new ValidateException("后台正在处理中，请勿频繁扫码！");
        }
        assertCanOperateActivity(activityId, adminBranch);
        XhySignUpUser signUpUser = getByScanCode(scanCode);
        if (!Objects.equals(signUpUser.getActivityId(), activityId)) {
            throw new ValidateException("入场码不属于本场活动！");
        }
        if (Lists.newArrayList(3, 4, 6).contains(signUpUser.getRegistrationStatus()) ||
                (signUpUser.getPayStatus() != null && signUpUser.getPayStatus() != 1)) {
            // 未缴费 提前返回 不修改签到状态
            return signUpUser;
        }
        updateCheckStatus(signUpUser.getId(), 1, userId);
        return signUpUser;
    }

    /**
     * 分支管理员只能操作本分支活动；总会身份不限制。
     */
    private void assertCanOperateActivity(Integer activityId, Integer adminBranch) {
        if (adminBranch == null || adminBranch == 0) {
            return;
        }
        if (activityId == null) {
            throw new ValidateException("活动不存在！");
        }
        XhyActivity activity = activityService.findById(activityId);
        if (activity == null) {
            throw new ValidateException("活动不存在！");
        }
        Integer activityBranchId = activity.getBranchId() == null ? 0 : activity.getBranchId();
        if (!Objects.equals(activityBranchId, adminBranch)) {
            throw new ValidateException("只能核销本分支活动");
        }
    }

    @Override
    public void updateCheckStatus(Long id, Integer checkStatus, Long userId) {
        updateCheckStatus(id, checkStatus, userId, null);
    }

    @Override
    public void updateCheckStatus(Long id, Integer checkStatus, Long userId, Integer shId) {
        if (shId != null && signUpUserService.getByIdAndShId(id, shId) == null) {
            throw new ValidateException("报名信息不存在！");
        }
        XhySignUpUser signUpUser = getById(id);
        // 未签到不允许签退
        if (Objects.equals(checkStatus, ActivityCheckStatusEnum.ACTIVITY_CHECK_STATUS_CHECK_OUT.getKey())) {
            Integer currentStatus = signUpUser.getCheckStatus();
            if (currentStatus == null || Objects.equals(currentStatus, ActivityCheckStatusEnum.ACTIVITY_CHECK_STATUS_NO_CHECK.getKey())) {
                throw new ValidateException("未签到，无法签退！");
            }
        }
        signUpUser.setId(id);
        signUpUser.setCheckStatus(checkStatus);
        boolean needSignCredit = false;
        if (checkStatus == 1) {
            signUpUser.setCheckTime(new Date());
            signUpUserService.addCheckRecord(signUpUser, 1);
            XhyActivity activity = activityService.findById(signUpUser.getActivityId());
            needSignCredit = needSignCreditAfterSign(activity);
            userPointAutoGrantService.addUserPoint(signUpUser.getShId(), signUpUser.getMemberId(), signUpUser.getUserId(),
                    signUpUser.getActivityId().longValue(), UserPointEnum.ACTIVITY_ACTIVE, signUpUser.getCompanyMemberId());
            userAttendWriteService.updateAttendTime(signUpUser.getShId(), activity.getId().longValue(),
                    resolveActivityAttendSubjectType(activity), Lists.newArrayList(signUpUser.getUserId()), signUpUser.getCheckTime());
        }
        if (checkStatus == 2) {
            // 设置签退时间
            signUpUser.setCheckOutTime(new Date());
        }
        signUpUser.setCheckAdmin(userId);

        updateById(signUpUser);
        if (checkStatus == 1) {
            if (needSignCredit) {
                signUpCertService.enqueueCertAward(signUpUser.getId());
            }
            tryAutoAssignSeatOnCheckIn(signUpUser.getShId(), signUpUser.getActivityId(), signUpUser.getId());
        }
    }

    @Override
    public void updateCheckStatus(List<Long> ids, Integer checkStatus, Long userId) {
        updateCheckStatus(ids, checkStatus, userId, null);
    }

    @Override
    public void updateCheckStatus(List<Long> ids, Integer checkStatus, Long userId, String note) {
        List<XhySignUpUser> signUpUsers = getByIds(ids);
        if (signUpUsers == null || signUpUsers.isEmpty()) {
            return;
        }
        Integer activityId = signUpUsers.get(0).getActivityId();
        Date now = new Date();
        XhyActivity activity = activityService.findById(activityId);
        boolean needSignCredit = checkStatus == 1 && needSignCreditAfterSign(activity);
        List<XhySignUpUser> updateList = new ArrayList<>();
        if (checkStatus == 1) {
            for (XhySignUpUser signUpUser : signUpUsers) {
                XhySignUpUser updateItem = new XhySignUpUser();
                updateItem.setId(signUpUser.getId());
                updateItem.setCheckStatus(checkStatus);
                updateItem.setCheckTime(now);
                updateItem.setCheckAdmin(userId);
                if (StrUtil.isNotBlank(note)) {
                    updateItem.setAdminNote(note);
                }
                updateList.add(updateItem);

                //这里不循环跑SQL的话，要改的地方太多了，也不好改，看他是异步的，先凑活着用吧
                userPointAutoGrantService.addUserPoint(signUpUser.getShId(), signUpUser.getMemberId(), signUpUser.getUserId(),
                        signUpUser.getActivityId().longValue(), UserPointEnum.ACTIVITY_ACTIVE, signUpUser.getCompanyMemberId());
            }
            List<Long> userIds = signUpUsers.stream().map(XhySignUpUser::getUserId).collect(Collectors.toList());
            userAttendWriteService.updateAttendTime(activity.getShId(), activity.getId().longValue(),
                    resolveActivityAttendSubjectType(activity), userIds, now);
            //签到记录
            signUpUserService.batchInsertCheckRecord(signUpUsers);
        }
        if (checkStatus == 2) {
            // 设置签退时间（未签到不允许签退）
            for (XhySignUpUser signUpUser : signUpUsers) {
                Integer currentStatus = signUpUser.getCheckStatus();
                if (currentStatus == null || Objects.equals(currentStatus, ActivityCheckStatusEnum.ACTIVITY_CHECK_STATUS_NO_CHECK.getKey())) {
                    throw new ValidateException("存在未签到人员，无法签退！");
                }
                XhySignUpUser updateItem = new XhySignUpUser();
                updateItem.setId(signUpUser.getId());
                updateItem.setCheckStatus(checkStatus);
                updateItem.setCheckOutTime(now);
                updateList.add(updateItem);
            }
        }
        batchUpdate(updateList);
        if (checkStatus == 1) {
            if (needSignCredit) {
                signUpUsers.stream()
                        .filter(e -> Objects.equals(e.getRegistrationStatus(), 1))
                        .forEach(e -> signUpCertService.enqueueCertAward(e.getId()));
            }
            for (XhySignUpUser signUpUser : signUpUsers) {
                tryAutoAssignSeatOnCheckIn(signUpUser.getShId(), signUpUser.getActivityId(), signUpUser.getId());
            }
        }
    }

    @Override
    public void updateCheckStatus(List<Long> ids, Integer checkStatus, Long userId, String note, Integer shId) {
        if (shId != null && CollUtil.isNotEmpty(ids)) {
            for (Long id : ids) {
                if (signUpUserService.getByIdAndShId(id, shId) == null) {
                    throw new ValidateException("报名信息不存在！");
                }
            }
        }
        updateCheckStatus(ids, checkStatus, userId, note);
    }

    private boolean needSignCreditAfterSign(XhyActivity activity) {
        XhySignUpInfo signUpInfo = signUpInfoService.getActivitySignUpInfo(
                activity.getShId(), activity.getId().longValue());
        if (signUpInfo == null) {
            return Boolean.TRUE.equals(activity.getNeedSignCredit());
        }
        if (signUpInfo.getCertAwardCondition() != null) {
            return signUpInfo.getCertAwardCondition() == 3;
        }
        return Boolean.TRUE.equals(signUpInfo.getNeedSignCredit())
                || Boolean.TRUE.equals(activity.getNeedSignCredit());
    }

    /**
     * 现场多人报名：按「本人刚提交的那张报名单」整单批量代签一次（不区分本人与同行人）。
     * <p>
     * 报名单按整体处理：单内「已报名(1) 且从没签过」的人一起签，提交人本人那一行也在其中；
     * 详情页会按「整单已签」跳过本人自动签到，不会重复。
     * <p>
     * 两道闸门：
     * ① 签到方式——手写签名、拍照打卡、定位、入场码都是「本人到场」的现场校验，替别人批量做掉等于绕过校验，
     *    因此这几种活动只报名、不代签；
     * ② 报名状态——只有「已报名(1)」能签；对公待复核(4)、现场支付(6)、待审核(-1/5)、待支付(3) 各有自己的
     *    后续流程，签不上，只能按成因给前端一句提示（不允许静默）。
     * <p>
     * 方法名用 update 前缀：项目按方法名前缀路由读写库，本方法要写库；同时方法内的查询必须读主库
     * （报名单是刚提交/刚支付的，从库可能还没同步）。
     * 不在方法上加事务：等 Redis 锁可能要数秒，事务只包真正的签到写入。
     */
    @Override
    public SignBatchResultBo updateCheckStatusByRequest(Integer shId, Integer activityId, Long requestId, Long userId) {
        // 报名单必须存在、未删除、属于本协会，且是当前登录人自己提交的（挡住秘书处后台代建的单）。
        // findById 是主键查询、不过滤 deleted，这里显式判断
        XhySignUpRequest request = signUpRequestService.findById(requestId);
        if (request == null || Boolean.TRUE.equals(request.getDeleted()) || !Objects.equals(request.getShId(), shId)) {
            throw new ValidateException("报名信息不存在！");
        }
        if (!Objects.equals(request.getUserId(), userId)) {
            throw new ValidateException("只能为本人提交的报名单签到！");
        }
        // member_id=-1 是「秘书处代报名」的权威标识（见 SignUpRegistrationServiceImpl#doMergeOrder / 批量代报名）：
        // 这类单的 user_id 是名单里第一个报名人、不是工作人员，只靠 user_id 挡不住——
        // 同单第一个人扫码就可能把其余人一起签掉，所以按 member_id 再拒一次
        if (Objects.equals(request.getMemberId(), -1L)) {
            throw new ValidateException("秘书处代报名的报名单不支持代签！");
        }
        // 线上报名不能代签。is_live 只在扫现场签到码提交时落下，不信调用方再传一次标记。
        if (!Boolean.TRUE.equals(request.getIsLive())) {
            throw new ValidateException("仅现场扫码报名支持代签！");
        }
        // 报名事项必须就是本场活动，而且必须是「活动」类报名：subjectId 只是个按 type 解释的裸 id，
        // 培训/考试/展会的课程、考试 id 与活动 id 在不同表里，撞 id 时会把非活动报名人当活动报名人写签到；
        // 到账自动签到那条链路（updateCheckStatusByOfflinePaid）判的就是这个口径，两处必须一致。
        // suId 为空说明单不完整，一并拒绝
        XhySignUpInfo signUpInfo = request.getSuId() == null ? null : signUpInfoService.getSignUpInfoById(request.getSuId());
        if (signUpInfo == null
                || !Objects.equals(signUpInfo.getType(), SignUpTypeEnum.ACTIVITY.getType())
                || !Objects.equals(signUpInfo.getSubjectId(), activityId.longValue())) {
            throw new ValidateException("报名单不属于本场活动！");
        }
        // 活动必须存在、未删除、属于本协会，且未结束（与到账自动签到共用同一闸门）
        XhyActivity activity = activityService.findById(activityId);
        String activityBlockMessage = resolveActivityBlockMessage(activity, shId);
        if (activityBlockMessage != null) {
            throw new ValidateException(activityBlockMessage);
        }

        // 先抢锁再开事务。锁要等另一路提交后才放，不能在等锁时占着数据库连接
        RLock lock = lockLiveSign(requestId, true);
        try {
            return transactionTemplate.execute(status -> signCompanions(shId, activityId, requestId, userId, activity));
        } finally {
            unlockLiveSign(lock, requestId);
        }
    }

    /**
     * 锁内分拣并代签。调用方已确认这是本人刚提交的现场单。
     * <p>
     * 本人报名单（单内只有提交人自己）不代签：本人回详情页走原有签到（签名页/定位/入场码都在那里）；
     * 多人报名单按整单处理：单内「已报名 + 从没签过」的人一起签，提交人本人那一行也在其中。
     */
    private SignBatchResultBo signCompanions(Integer shId, Integer activityId, Long requestId, Long userId,
                                             XhyActivity activity) {
        XhySignUpRequest request = signUpRequestService.findById(requestId);
        // 单内报名人在锁内再查一次：另一路自动签到可能刚把人签上
        List<XhySignUpUser> members = listRequestMembers(signUpUserService.getListByRequestId(requestId));
        // 本人这一行是否已签到（含已签退）：随结果下发，前端据此决定回详情页要不要再自动签到本人
        boolean selfChecked = hasSelfChecked(members, userId);

        // 本人报名单：后端不代签，本人由详情页 autoSign 自己签，所以 signed/notSigned 都返回 0（前端不会误提示）；
        // 只有他恰好已经签过（重复调用）才把 selfChecked 置 true，让前端跳过这一次自动签到。
        if (!hasOtherMembers(members, userId)) {
            return buildAndLogSignBatchResult(shId, activityId, requestId, userId, 0, 0,
                    new SignBatchResultBo(0, 0, SignBatchBlockReasonEnum.NONE.getKey(), selfChecked));
        }

        int unsigned = countUnsignedMembers(members);
        // 锁内统计调用前单内已签人数（例如微信支付回调 SCENE_PAY 抢先签完），用于对外合并回报整单已签数
        int alreadySigned = countSignedMembers(members);

        // 闸门①：活动要求本人现场签到（签名/拍照/定位/入场码）→ 一个人都不签
        if (needSelfCheckIn(activity)) {
            return buildAndLogSignBatchResult(shId, activityId, requestId, userId, 0, alreadySigned,
                    new SignBatchResultBo(0, unsigned, SignBatchBlockReasonEnum.SELF_CHECK_IN.getKey(), selfChecked));
        }

        // 先分拣再看时间窗：待支付/待审核/待到账要返回真实原因，不能被「时间窗已过」盖掉
        List<Long> toSignIds = new ArrayList<>();
        String blockReason = resolveBlockReason(members, toSignIds);
        if (isSignBatchExpired(request)) {
            String reason = resolveExpiredReason(request, toSignIds, blockReason);
            // 已报名的人不算进「待支付/待审核」人数：有支付单时由到账监听补签
            int notSigned = hasSpecificBlockReason(blockReason) ? unsigned - toSignIds.size() : unsigned;
            return buildAndLogSignBatchResult(shId, activityId, requestId, userId, 0, alreadySigned,
                    new SignBatchResultBo(0, notSigned, reason, selfChecked));
        }

        // 待签非空才写库；复用后台「批量签到」，与后台补签同一口径
        // （签到记录、积分、参与记录、排座、签到发证入队都由该方法统一处理，这里不要重复入队）
        int newlySigned = 0;
        if (!toSignIds.isEmpty()) {
            updateCheckStatus(toSignIds, ActivityCheckStatusEnum.ACTIVITY_CHECK_STATUS_IS_CHECK.getKey(), userId, null);
            newlySigned = toSignIds.size();
            // 本次代签包含提交人本人那一行时，同样算「本人已签到」
            selfChecked = selfChecked || isSelfInSignList(members, userId, toSignIds);
        }

        // 对外 signed 返回「本单当前已签总数」（含微信回调 SCENE_PAY 抢先签完的人），
        // 避免异步监听跑赢 /signBatch 时返回 signed=0 导致前端吞掉「已为 N 位报名人员签到」提示；
        // 未签人数只扣减本次新签 newlySigned，不与 alreadySigned 重叠扣减
        int totalSigned = alreadySigned + newlySigned;
        return buildAndLogSignBatchResult(shId, activityId, requestId, userId, newlySigned, alreadySigned,
                new SignBatchResultBo(totalSigned, unsigned - newlySigned, blockReason, selfChecked));
    }

    /**
     * 超过 60 分钟不再当场代签。
     * 待支付、待审核、待到账、现场缴费仍返回原原因：后续流程会补签或由秘书处确认。
     * 人已经是已报名时，有支付单交给到账监听补签；没有支付单才告诉用户窗口已过。
     */
    private String resolveExpiredReason(XhySignUpRequest request, List<Long> toSignIds, String blockReason) {
        if (toSignIds.isEmpty() || hasSpecificBlockReason(blockReason)) {
            return blockReason;
        }
        boolean paidOrder = request != null && request.getPyId() != null && request.getPyId() > 0;
        return paidOrder ? SignBatchBlockReasonEnum.AUTO_SIGN.getKey() : SignBatchBlockReasonEnum.EXPIRED.getKey();
    }

    /** 报名单创建超过当场代签窗口。创建时间为空也按过期处理，避免空窗口被拿来直调 */
    private boolean isSignBatchExpired(XhySignUpRequest request) {
        Date createTime = request == null ? null : request.getCreateTime();
        return createTime == null || createTime.before(new Date(System.currentTimeMillis() - SIGN_BATCH_WINDOW_MILLIS));
    }

    /** 待支付/待审核/待到账/现场缴费：页面要按这个原因提示，不能改成时间窗已过 */
    private boolean hasSpecificBlockReason(String blockReason) {
        return blockReason != null && !SignBatchBlockReasonEnum.NONE.getKey().equals(blockReason);
    }

    /**
     * 组装代签结果并打一条 info 日志。
     * <p>
     * 为什么单独记日志：代签是写操作，而 `xhy_check_record` 没有「操作人」列（只有报名人的 check_admin），
     * 出问题时（"我没到场怎么被签了"）只能靠这条日志追溯是哪个账号、哪张单、本次签了几人、此前已签几人、为什么没签。
     */
    private SignBatchResultBo buildAndLogSignBatchResult(Integer shId, Integer activityId, Long requestId, Long userId,
                                                         int newlySigned, int alreadySigned, SignBatchResultBo result) {
        logger.info("现场多人报名整单代签 shId={}, activityId={}, requestId={}, operator={}, signed={}, newlySigned={}, alreadySigned={}, notSigned={}, selfChecked={}, reason={}",
                shId, activityId, requestId, userId, result.getSigned(), newlySigned, alreadySigned,
                result.getNotSigned(), result.getSelfChecked(), result.getBlockReason());
        return result;
    }

    /**
     * 现场扫码报名单变为已报名后自动签到（对公到账、支付到账、审核通过）。
     * <p>
     * 为什么单独一条：{@link #updateCheckStatusByRequest} 要求登录人=提交人 + 60 分钟窗口；
     * 到账和审核是事后触发的，只能按来源（is_live）判断。
     * 签谁：多人报名单按整单签（含提交人本人）；本人报名单只有 {@code signSingleOrder=true}（对公到账、审核通过）
     * 才签，支付到账不签——那种单的本人由详情页 /sign 自己签，后端签了会和它重复。
     * 要求签名/拍照/定位/入场码，或活动已结束时不签。
     * 不在方法上加事务：等锁在事务外，写入再用 {@link TransactionTemplate}。
     *
     * @param signSingleOrder 是否也签「本人报名单」：支付到账传 false，对公到账/审核通过传 true
     */
    @Override
    public int updateCheckStatusByOfflinePaid(Long requestId, Long operatorUserId, boolean signSingleOrder) {
        XhySignUpRequest request = signUpRequestService.findById(requestId);
        if (request == null || Boolean.TRUE.equals(request.getDeleted()) || request.getSuId() == null) {
            return 0;
        }
        // 只有扫现场签到码提交的单才自动签到；线上正常报名保持「只改状态、不签到」
        if (!Boolean.TRUE.equals(request.getIsLive())) {
            return 0;
        }
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(request.getSuId());
        // 只处理活动报名；培训/考试/展会、配置缺失或没有 subjectId 的一律不签
        if (signUpInfo == null || signUpInfo.getSubjectId() == null
                || !Objects.equals(signUpInfo.getType(), SignUpTypeEnum.ACTIVITY.getType())) {
            return 0;
        }
        XhyActivity activity = activityService.findById(signUpInfo.getSubjectId().intValue());
        // 与页面代签同一闸门：活动缺失/已删除/跨协会/已结束都不补签。
        // 这里只记日志跳过——到账或审核已经在别的域提交成功，不能因为活动配置问题把它们回滚
        String activityBlockMessage = resolveActivityBlockMessage(activity, request.getShId());
        if (activityBlockMessage != null) {
            logger.info("现场自动签到跳过：{} shId={}, activityId={}, requestId={}",
                    activityBlockMessage, request.getShId(), signUpInfo.getSubjectId(), requestId);
            return 0;
        }
        // 活动要求本人现场签到（签名/拍照/定位/入场码）→ 到账也不批量签，等本人到场
        if (needSelfCheckIn(activity)) {
            return 0;
        }

        // 抢不到锁就短重试。页面代签签的是同一批人，重试是为了另一路失败或还没开始时自己补上
        RLock lock = lockLiveSign(requestId, false);
        if (lock == null) {
            // 没有自动重试队列：抢不到只能在这里报错，运营按这行日志去后台签到列表补签（requestId 即报名单号）
            logger.error("现场自动签到未抢到锁，本次放弃，需人工补签 shId={}, activityId={}, requestId={}, operator={}",
                    request.getShId(), signUpInfo.getSubjectId(), requestId, operatorUserId);
            return 0;
        }
        try {
            Integer signed = transactionTemplate.execute(status ->
                    signLiveRequestMembers(requestId, operatorUserId, signSingleOrder, request.getUserId()));
            return signed == null ? 0 : signed;
        } finally {
            unlockLiveSign(lock, requestId);
        }
    }

    /**
     * 锁内签「已报名且从没签过」的人。
     * 有同行人的单整单签（含提交人本人）；本人报名单仅在 {@code signSingleOrder=true}（对公到账、审核通过）时签。
     */
    private int signLiveRequestMembers(Long requestId, Long operatorUserId, boolean signSingleOrder, Long submitterUserId) {
        List<XhySignUpUser> members = listRequestMembers(signUpUserService.getListByRequestId(requestId));
        if (members.isEmpty()) {
            return 0;
        }
        // 支付到账不签本人报名单：那种单的本人由详情页 /sign 自己签，后端签了会和它重复
        if (!signSingleOrder && !hasOtherMembers(members, submitterUserId)) {
            return 0;
        }
        List<Long> toSignIds = members.stream()
                .filter(item -> Objects.equals(item.getRegistrationStatus(), RegistrationStatusEnum.SUCCESS.getStatus()))
                .filter(this::isNeverChecked)
                .map(XhySignUpUser::getId)
                .collect(Collectors.toList());
        if (toSignIds.isEmpty()) {
            return 0;
        }
        // 写签到：记录/积分/参与记录/排座/签到发证入队统一由 updateCheckStatus 处理，不要在这里再补发证队列
        updateCheckStatus(toSignIds, ActivityCheckStatusEnum.ACTIVITY_CHECK_STATUS_IS_CHECK.getKey(), operatorUserId, null);
        return toSignIds.size();
    }

    /**
     * 同一张报名单的代签串行。页面代签（required）抢不到就提示重试。
     * 自动签到抢不到会再试几次，仍失败返回 null —— 由调用方记 error 转人工补签（这里只有 requestId，日志定位不了现场单）。
     */
    private RLock lockLiveSign(Long requestId, boolean required) {
        RLock lock = redisUtil.getLock(LIVE_SIGN_LOCK_PREFIX + requestId);
        int attempts = required ? 1 : LIVE_SIGN_AUTO_LOCK_ATTEMPTS;
        // 页面代签后端有用户在等，等久一点避免误报；自动签到没人等，短等即可，省下的是共享默认池的线程
        long waitSeconds = required ? LIVE_SIGN_PAGE_LOCK_WAIT_SECONDS : LIVE_SIGN_AUTO_LOCK_WAIT_SECONDS;
        for (int attempt = 1; attempt <= attempts; attempt++) {
            boolean locked;
            try {
                // 等另一路提交并放锁后再进来，才能读到它已经签过的人
                locked = lock.tryLock(waitSeconds, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                locked = false;
                break;
            }
            if (locked) {
                return lock;
            }
            if (!required && attempt < attempts) {
                logger.info("现场自动签到未抢到锁，准备重试 requestId={}, attempt={}", requestId, attempt);
            }
        }
        if (required) {
            throw new ValidateException("签到处理中，请稍后重试！");
        }
        // 放弃：不在本方法里记日志（缺 shId/活动/操作人上下文），统一由调用方记 error 转人工补签
        return null;
    }

    /** 事务已提交或回滚后再放锁，第二路才能读到已签到的人 */
    private void unlockLiveSign(RLock lock, Long requestId) {
        if (lock == null) {
            return;
        }
        // 租约已丢（看门狗断过：长 STW / Redis 抖动）说明临界区可能和另一路重叠过，要留痕才能查重复签到
        if (!lock.isHeldByCurrentThread()) {
            logger.warn("现场签到锁租约已丢失，跳过放锁，可能存在重复签到 requestId={}", requestId);
            return;
        }
        lock.unlock();
    }

    /** 单内有效报名人：只排除已删除 */
    private List<XhySignUpUser> listRequestMembers(List<XhySignUpUser> members) {
        if (members == null || members.isEmpty()) {
            return new ArrayList<>();
        }
        return members.stream()
                .filter(item -> !Objects.equals(item.getDeleted(), 1))
                .collect(Collectors.toList());
    }

    /**
     * 单内是否有「同行人」：存在 userId 不是提交人本人的行。
     * 没有则视为「本人报名单」——后端不代签，本人回详情页由 autoSign 自己签。
     * 不按 registration_id 判断：该列在本人报名的不同入口取值不统一（-1 / 提交人 userId 都有）。
     */
    private boolean hasOtherMembers(List<XhySignUpUser> members, Long submitterUserId) {
        return members.stream()
                .anyMatch(item -> !Objects.equals(item.getUserId(), submitterUserId));
    }

    /** 报名单里「提交人本人那一行」：registration_id=-1 是权威标识；userId 与提交人相同也按本人处理 */
    private boolean isSelfSignUpRow(XhySignUpUser item, Long submitterUserId) {
        return Objects.equals(item.getRegistrationId(), -1L) || Objects.equals(item.getUserId(), submitterUserId);
    }

    /**
     * 提交人本人这一行是否已签到（check_status 为 1 或 2）。
     * 只用于下发给前端的 {@code selfChecked}：签名/定位/入场码活动不代签时它必须是 false，
     * 否则前端会以为本人已经签了、跳过详情页的本人签到，造成漏签。
     */
    private boolean hasSelfChecked(List<XhySignUpUser> members, Long submitterUserId) {
        return members.stream()
                .filter(item -> isSelfSignUpRow(item, submitterUserId))
                .anyMatch(item -> item.getCheckStatus() != null
                        && !Objects.equals(item.getCheckStatus(), ActivityCheckStatusEnum.ACTIVITY_CHECK_STATUS_NO_CHECK.getKey()));
    }

    /** 提交人本人那一行是否落在本次代签名单里 */
    private boolean isSelfInSignList(List<XhySignUpUser> members, Long submitterUserId, List<Long> toSignIds) {
        return members.stream()
                .filter(item -> isSelfSignUpRow(item, submitterUserId))
                .anyMatch(item -> toSignIds.contains(item.getId()));
    }

    /**
     * 整单未签到人数：只统计「报名仍有效」的人。
     * 已取消(0)/已驳回(-2)/退款中(-4) 不算"没签上"，否则会出现 signed=0、notSigned>0 却没有任何原因可说的静默。
     */
    private int countUnsignedMembers(List<XhySignUpUser> members) {
        return (int) members.stream()
                .filter(this::isNeverChecked)
                .filter(item -> isRegistrationStillValid(item.getRegistrationStatus()))
                .count();
    }

    /**
     * 整单已签到人数（含已签退）：只统计「报名仍有效」的人，与 {@link #countUnsignedMembers} 互补。
     * 用于把微信回调 SCENE_PAY 抢先签完的人数合并回报给前端，避免返回 signed=0 吞掉签到提示。
     */
    private int countSignedMembers(List<XhySignUpUser> members) {
        return (int) members.stream()
                .filter(item -> !isNeverChecked(item))
                .filter(item -> isRegistrationStillValid(item.getRegistrationStatus()))
                .count();
    }

    /**
     * 分拣：把「已报名(1) 且从没签过」的人放进 toSignIds，其余按状态归一个原因返回。
     * 原因优先级：对公待复核 > 现场支付 > 待支付 > 待审核 —— 同一场景只出一句，避免把用户指去重扫。
     */
    private String resolveBlockReason(List<XhySignUpUser> members, List<Long> toSignIds) {
        boolean hasOfflineAudit = false;
        boolean hasLivePay = false;
        boolean hasPendingPay = false;
        boolean hasAuditing = false;
        for (XhySignUpUser item : members) {
            Integer status = item.getRegistrationStatus();
            if (Objects.equals(status, RegistrationStatusEnum.SUCCESS.getStatus()) && isNeverChecked(item)) {
                toSignIds.add(item.getId());
                continue;
            }
            if (Objects.equals(status, RegistrationStatusEnum.WAIT_PAY_AUDIT.getStatus())) {
                hasOfflineAudit = true;
            } else if (Objects.equals(status, RegistrationStatusEnum.SUCCESS_LIVE_PAY.getStatus())) {
                hasLivePay = true;
            } else if (Objects.equals(status, RegistrationStatusEnum.AFTER_TO_PAY.getStatus())) {
                hasPendingPay = true;
            } else if (Objects.equals(status, RegistrationStatusEnum.WAIT_AUDIT.getStatus())
                    || Objects.equals(status, RegistrationStatusEnum.WAIT_AUDIT_LIVE_PAY.getStatus())) {
                hasAuditing = true;
            }
        }
        if (hasOfflineAudit) {
            return SignBatchBlockReasonEnum.OFFLINE_AUDIT.getKey();
        }
        if (hasLivePay) {
            return SignBatchBlockReasonEnum.LIVE_PAY.getKey();
        }
        if (hasPendingPay) {
            return SignBatchBlockReasonEnum.PENDING_PAY.getKey();
        }
        if (hasAuditing) {
            return SignBatchBlockReasonEnum.AUDITING.getKey();
        }
        return SignBatchBlockReasonEnum.NONE.getKey();
    }

    /** 从没签过：check_status 为空或 0。已签退(2) 的人不能再被翻回签到 */
    private boolean isNeverChecked(XhySignUpUser item) {
        return item.getCheckStatus() == null
                || Objects.equals(item.getCheckStatus(), ActivityCheckStatusEnum.ACTIVITY_CHECK_STATUS_NO_CHECK.getKey());
    }

    /** 报名仍有效：不是已取消(0)/已驳回(-2)/退款中(-4) */
    private boolean isRegistrationStillValid(Integer registrationStatus) {
        return Objects.equals(registrationStatus, RegistrationStatusEnum.SUCCESS.getStatus())
                || Objects.equals(registrationStatus, RegistrationStatusEnum.AFTER_TO_PAY.getStatus())
                || Objects.equals(registrationStatus, RegistrationStatusEnum.WAIT_PAY_AUDIT.getStatus())
                || Objects.equals(registrationStatus, RegistrationStatusEnum.WAIT_AUDIT.getStatus())
                || Objects.equals(registrationStatus, RegistrationStatusEnum.WAIT_AUDIT_LIVE_PAY.getStatus())
                || Objects.equals(registrationStatus, RegistrationStatusEnum.SUCCESS_LIVE_PAY.getStatus());
    }

    /**
     * 现场批量签到的活动闸门（页面代签与到账自动签到共用，以后改判断只改这里）：
     * 活动必须存在、未删除、属于本协会，且未结束。
     * <p>
     * 两个入口对失败的反应不同，所以这里只返回原因、不抛：页面要 throw 给用户看，
     * 到账监听只记日志跳过（到账或审核已在别的域提交成功，不能因活动配置问题回滚）。
     * 「要求本人现场签到」不并进来：页面要把它当结果随 blockReason 返回、到账则直接不签，
     * 两边处置不同，故仍由各自调用 {@link #needSelfCheckIn}。
     *
     * @param shId 校验活动归属的协会 id
     * @return 不可签时的提示文案（可直接展示给用户）；null 表示可以批量签
     */
    private String resolveActivityBlockMessage(XhyActivity activity, Integer shId) {
        // 活动缺失/已软删/跨协会统一按「活动异常！」，文案与改造前一致，不区分具体是哪一种。
        // XhyActivity.deleted 自 r42726 起为 Integer，判空后按数值比较即可
        if (activity == null
                || (activity.getDeleted() != null && activity.getDeleted() == 1)
                || !Objects.equals(activity.getShId(), shId)) {
            return "活动异常！";
        }
        // 活动结束后不再写签到、积分、发证和排座：页面代签与到账补签同一时间口径
        if (activity.getActivityEndTime() != null && activity.getActivityEndTime().before(new Date())) {
            return "活动已结束，无法签到！";
        }
        return null;
    }

    /** 是否要求本人现场签到：手写/拍照打卡、定位、入场码 —— 三种都要求本人到场，不能批量代签 */
    private boolean needSelfCheckIn(XhyActivity activity) {
        boolean handSigned = activity.getHandSigned() != null
                && !ActivitySignTypeEnum.CLOSE.getKey().equals(activity.getHandSigned());
        boolean gpsSign = activity.getGps() != null && activity.getGps() != 0;
        boolean codeSign = Boolean.TRUE.equals(activity.getSignWithCode());
        return handSigned || gpsSign || codeSign;
    }

    @Override
    public void updateTicketsRemark(Long requestId, String remark, Integer shId) {
        if (shId != null && signUpRequestService.getByIdAndShId(requestId, shId) == null) {
            throw new ValidateException("报名请求不存在！");
        }
        XhySignUpRequest request = new XhySignUpRequest();
        request.setId(requestId);
        request.setNote(remark);
        signUpRequestService.updateRequest(request);
    }

    @Override
    public void addToAgenda(Long actUserId, Integer activityId, Integer shId, List<Long> agendaId) {
        activityAgendaService.addAgendaUser(actUserId, activityId, shId, agendaId);
    }

    @Override
    public XhySignUpUser getByActivityNumber(String activityNumber) {
        XhySignUpUser signUpUser = signUpUserService.getByScanCode(activityNumber);
        if (signUpUser == null || signUpUser.getRegistrationStatus() != 1) {
            throw new ValidateException("无效通行证！");
        }
        return signUpUser;
    }

    private void tryAutoAssignSeatOnCheckIn(Integer shId, Integer activityId, Long actUserId) {
        try {
            meetingSeatService.autoAssignOnCheckIn(shId, activityId, actUserId);
        } catch (Exception e) {
            logger.warn("签到自动排座失败 shId={}, activityId={}, actUserId={}", shId, activityId, actUserId, e);
        }
    }

    /**
     * 活动类型→参与主体类型映射（ActivityTypeEnum 内建映射）。
     * 修复原实现用 UserAttendSubjectTypeEnum.getByType(activityType) 的错配：
     * 线下培训（activityType=6）应映射 OFFLINE_TRAINING(16) 而非 TRAINING(6)，否则签到永远更新不到报名写入的参与记录。
     */
    private Integer resolveActivityAttendSubjectType(XhyActivity activity) {
        UserAttendSubjectTypeEnum attendType = ActivityTypeEnum.getAttendEnumByType(activity.getActivityType());
        return attendType == null ? null : attendType.getType();
    }

}
