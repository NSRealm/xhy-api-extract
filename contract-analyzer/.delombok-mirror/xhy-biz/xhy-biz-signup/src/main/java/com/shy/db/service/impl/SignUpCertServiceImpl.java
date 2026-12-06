package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.enums.Constants;
import com.shy.common.enums.StaticFieldPool;
import com.shy.common.event.MemberCertCreateEvent;
import com.shy.common.event.MemberCertDeleteEvent;
import com.shy.common.mybatis.annotation.DataSource;
import com.shy.common.mybatis.enums.DataSourceType;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.FormAnswerUtils;
import com.shy.common.util.FunctionUtils;
import com.shy.common.util.RedisUtil;
import com.shy.db.bo.BatchCreateCertBo;
import com.shy.db.dao.XhySignUpUserMapper;
import com.shy.db.dto.CertWithFields;
import com.shy.db.dto.SignUserFeeNameDto;
import com.shy.db.entity.*;
import com.shy.db.enums.SignUpTypeEnum;
import com.shy.db.service.*;
import com.shy.db.service.support.SignUpRequestQuerySupport;
import com.shy.db.spi.activity.ActivitySignUpBo;
import com.shy.db.spi.activity.ActivitySignUpReadSpi;
import com.shy.db.spi.training.ExamPassResultBo;
import com.shy.db.spi.training.ExamPassResultReadSpi;
import com.shy.db.spi.order.ShipAddressCmd;
import com.shy.db.spi.order.ShipAddressSpi;
import com.shy.db.spi.order.SignUpPaySpi;
import com.shy.db.util.ZPExample;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 报名证书子服务实现（自 SignUpUserServiceImpl 拆出）。
 */
@Service
public class SignUpCertServiceImpl implements SignUpCertService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(SignUpCertServiceImpl.class);
    @Autowired
    private XhySignUpUserMapper signUpUserMapper;
    @Autowired
    private SignUpInfoService signUpInfoService;
    @Autowired
    private FormService formService;
    @Autowired
    private MemberCertService memberCertService;
    @Autowired
    private CertTemplateService certTemplateService;
    @Autowired
    private ShipAddressSpi shipAddressSpi;
    @Autowired
    private SignUpPaySpi signUpPaySpi;
    // 报名申请（带企业码）查询改走支撑类（只依赖 mapper）：原注入 SignUpRequestService 会与其互注成环（#4049 环2）
    @Autowired
    private SignUpRequestQuerySupport signUpRequestQuerySupport;
    @Autowired
    private SignUpUserBasicService signUpUserBasicService;
    @Autowired
    private SignUpFeeService signUpFeeService;
    @Autowired
    private ActivitySignUpReadSpi activitySignUpReadSpi;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private ExamPassResultReadSpi examPassResultReadSpi;
    @Autowired
    private UserService userService;
    @Autowired
    private CompanyService companyService;
    private static final String EXAM_FINISH_TIME_FIELD = "examFinishTime";
    private static final String EXAM_SCORE_FIELD = "examScore";

    @EventListener(MemberCertCreateEvent.class)
    public void updateCertAward(MemberCertCreateEvent event) {
        Long signUserId = event.getSignUserId();
        if (signUserId == null) {
            return;
        }
        XhySignUpUser signUpUser = new XhySignUpUser();
        signUpUser.setId(signUserId);
        signUpUser.setMcId(event.getMemberCertId());
        signUpUser.setUpdateTime(new Date());
        signUpUserMapper.updateByPrimaryKeySelective(signUpUser);
    }

    @EventListener(MemberCertDeleteEvent.class)
    public void clearMcId(MemberCertDeleteEvent event) {
        ZPExample example = new ZPExample(XhySignUpUser.class);
        example.or().andIn("mcId", event.getMcIds()).andEqualTo("shId", event.getShId());
        XhySignUpUser signUpUser = new XhySignUpUser();
        signUpUser.setMcId(0L);
        signUpUser.setUpdateTime(new Date());
        signUpUserMapper.updateByExampleSelective(signUpUser, example);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void applyCert(ShipAddressCmd shipAddress, Long userId) {
        XhySignUpUser signUpUser = getSignUserByMcId(shipAddress.getMcId(), userId);
        // mcId 必须属于当前用户的有效报名记录，禁止代他人申领并回写收货地址
        if (signUpUser == null || !Objects.equals(signUpUser.getUserId(), userId)) {
            throw new ValidateException("未找到报名记录！");
        }
        XhySignUpRequest signUpRequest = signUpRequestQuerySupport.getRequestWithCode(signUpUser.getRequestId());
        if (signUpRequest.getPyId() <= 0) {
            throw new ValidateException("申领失败，未找到支付记录！");
        }
        shipAddressSpi.addOrUpdate(shipAddress, userId, signUpUser.getShId());
        // addOrUpdate 经 cmd.setId 回填地址 id，回写收货地址 id 到支付单
        signUpPaySpi.updateAddressId(signUpRequest.getPyId(), shipAddress.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> batchCreateCert(Integer shId, Long subjectId, List<Long> signUserIds, Integer signType, Long examinationId) {
        Map<String, Object> result = new HashMap<>(4);
        List<ZpMemberCert> memberCerts;
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndType(subjectId, signType);
        if (signUpInfo == null) {
            return result;
        }
        Integer certId = signUpInfo.getCertId();
        Integer certAwardCondition = signUpInfo.getCertAwardCondition();
        boolean needPass;
        boolean needSign;
        boolean useCertAwardCondition = certAwardCondition != null && (Objects.equals(signType, SignUpTypeEnum.ACTIVITY.getType()) || Objects.equals(signType, SignUpTypeEnum.TRAINING.getType()));
        if (useCertAwardCondition) {
            // 全部报名人员批量发证沿用配置：0/1 发报名成功人员，2 只发考试通过人员，3 只发已签到人员。
            needPass = certAwardCondition == 2;
            needSign = certAwardCondition == 3;
        } else {
            // 独立考试、继续教育及迁移前的活动/培训继续按原规则筛选。
            needPass = signType == SignUpTypeEnum.EXAM.getType() || (examinationId != null && examinationId > 0);
            needSign = signType == SignUpTypeEnum.ACTIVITY.getType() && Boolean.TRUE.equals(signUpInfo.getNeedSignCredit());
        }
        // 查询
        List<BatchCreateCertBo> noMcSignUser = signUpUserMapper.getNoMcSignUser(shId, signUpInfo.getId(), needPass, needSign, signUserIds);
        //提交的表单信息
        List<XhyFormAnswer> answers = formService.getAnsByFormId(shId, signUpInfo.getFormId());
        Map<Long, Map<String, List<FormAnswerItem>>> extFieldValueMap = answers.stream().filter(e -> e.getRecordId() != null).collect(Collectors.toMap(XhyFormAnswer::getRecordId, e -> e.getAnswers() == null ? Collections.emptyMap() : e.getAnswers().stream().filter(f -> f != null && StringUtils.isNotBlank(f.getAnswerMapKey()) && CollUtil.isNotEmpty(f.getAnswerItems())).collect(Collectors.toMap(FormFieldBo::getAnswerMapKey, FormFieldBo::getAnswerItems, (a, b) -> a)), (a, b) -> a));
        noMcSignUser.forEach(e -> {
            e.setExtFieldValueMap(extFieldValueMap.get(e.getSubjectId()));
            fillSignUpSnapshotFields(e);
        });
        fillPackageFieldAnswersForCert(certId, noMcSignUser);
        if (needFillExamResult(signType)) {
            fillExamResultFieldsForCert(shId, certId, noMcSignUser);
        }
        memberCerts = memberCertService.batchCreateCert(shId, certId, noMcSignUser);
        memberCertService.batchGenMcQrCode(shId, memberCerts);
        // 结果参数
        // 更新报名用户的证书id
        List<XhySignUpUser> list = noMcSignUser.stream().filter(e -> e.getMcId() != null).map(e -> {
            XhySignUpUser user = new XhySignUpUser();
            user.setId(e.getSubjectId());
            user.setMcId(e.getMcId());
            return user;
        }).collect(Collectors.toList());
        signUpUserBasicService.batchUpdate(list);
        // 仅返回本次成功生成（写入 zp_member_cert）的数量；正式颁发 award_status=1 依赖异步出图，不在此统计。
        result.put("totalNum", memberCerts.size());
        return result;
    }

    @Override
    public void addToCertAward(XhySignUpInfo signUpInfo, XhySignUpUser signUpUser) {
        if (signUpInfo == null || signUpUser == null || (signUpUser.getMcId() != null && signUpUser.getMcId() > 0)) {
            return;
        }
        if (signUpInfo.getCertId() == null || signUpInfo.getCertId() == 0) {
            return;
        }
        if (signUpInfo.getType() != SignUpTypeEnum.ACTIVITY.getType() && signUpInfo.getType() != SignUpTypeEnum.TRAINING.getType()) {
            return;
        }
        if (!Objects.equals(signUpUser.getRegistrationStatus(), 1)) {
            return;
        }
        Integer certAwardCondition = signUpInfo.getCertAwardCondition();
        if (certAwardCondition == null) {
            if (signUpInfo.getType() != SignUpTypeEnum.ACTIVITY.getType()) {
                return;
            }
            certAwardCondition = Boolean.TRUE.equals(signUpInfo.getNeedSignCredit()) ? 3 : 1;
        }
        if (certAwardCondition == 0 || certAwardCondition == 2) {
            return;
        }
        // 签退(2)保留已签到事实，覆盖先签到/签退后现场缴费确认的场景。
        if (certAwardCondition == 3 && !Objects.equals(signUpUser.getCheckStatus(), 1) && !Objects.equals(signUpUser.getCheckStatus(), 2)) {
            return;
        }
        if (signUpInfo.getType() == SignUpTypeEnum.ACTIVITY.getType()) {
            ActivitySignUpBo activity = activitySignUpReadSpi.getSignUpInfo(signUpInfo.getShId(), signUpInfo.getSubjectId());
            //考级和棋类赛事在这里不发证，通过第三方回调发证
            if (activity == null || activity.getActivityType() == 2 || activity.getActivityType() == 5) {
                return;
            }
        }
        enqueueCertAward(signUpUser.getId());
    }

    @Override
    public void enqueueCertAward(Long signUpUserId) {
        if (signUpUserId == null) {
            return;
        }
        Runnable action = () -> redisUtil.sSet(Constants.SIGN_CERT_AWARD, signUpUserId);
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    action.run();
                }
            });
        } else {
            action.run();
        }
    }

    @Override
    public List<XhySignUpUser> filterAwardEligibleUsers(XhySignUpInfo signUpInfo, List<XhySignUpUser> signUpUsers) {
        if (signUpInfo == null || CollUtil.isEmpty(signUpUsers)) {
            return Collections.emptyList();
        }
        boolean blockedActivity = false;
        if (Objects.equals(signUpInfo.getType(), SignUpTypeEnum.ACTIVITY.getType())) {
            ActivitySignUpBo activity = activitySignUpReadSpi.getSignUpInfo(signUpInfo.getShId(), signUpInfo.getSubjectId());
            // 考级和棋类赛事通过第三方回调发证，自动发证任务不能重复处理。
            blockedActivity = activity == null || activity.getActivityType() == 2 || activity.getActivityType() == 5;
        }
        boolean finalBlockedActivity = blockedActivity;
        return signUpUsers.stream().filter(signUpUser -> isAwardEligible(signUpInfo, signUpUser, finalBlockedActivity)).collect(Collectors.toList());
    }

    @Override
    @DataSource(DataSourceType.WRITE)
    public List<XhySignUpUser> loadSignUpUsersForCertAward(List<Long> signUserIds) {
        if (CollUtil.isEmpty(signUserIds)) {
            return Collections.emptyList();
        }
        return signUpUserBasicService.getByIds(signUserIds);
    }

    @Override
    @DataSource(DataSourceType.WRITE)
    public Map<Long, XhySignUpInfo> loadSignUpInfosForCertAward(List<Long> suIds) {
        if (CollUtil.isEmpty(suIds)) {
            return Collections.emptyMap();
        }
        return signUpInfoService.getByIds(suIds);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<ZpMemberCert> createCertAndBindSignUsers(Integer shId, Integer certId, List<BatchCreateCertBo> certBoList) {
        if (CollUtil.isEmpty(certBoList)) {
            return Collections.emptyList();
        }
        List<ZpMemberCert> memberCerts = memberCertService.batchCreateCert(shId, certId, certBoList);
        List<XhySignUpUser> bindList = certBoList.stream().filter(e -> e.getSignUserId() != null && e.getMcId() != null).map(e -> {
            XhySignUpUser signUpUser = new XhySignUpUser();
            signUpUser.setId(e.getSignUserId());
            signUpUser.setMcId(e.getMcId());
            return signUpUser;
        }).collect(Collectors.toList());
        if (!bindList.isEmpty()) {
            signUpUserBasicService.batchUpdate(bindList);
        }
        return memberCerts;
    }

    @Override
    @DataSource(DataSourceType.WRITE)
    public List<BatchCreateCertBo> buildAutoAwardCertBos(XhySignUpInfo signUpInfo, List<XhySignUpUser> signUpUsers, Set<Long> failedSignUserIds) {
        if (signUpInfo == null || CollUtil.isEmpty(signUpUsers)) {
            return Collections.emptyList();
        }
        List<Long> recordIds = signUpUsers.stream().map(XhySignUpUser::getId).collect(Collectors.toList());
        List<Long> userIds = signUpUsers.stream().map(XhySignUpUser::getUserId).collect(Collectors.toList());
        List<XhyFormAnswer> signAnswers = formService.getAnsByRecordIds(signUpInfo.getShId(), signUpInfo.getFormId(), recordIds);
        Map<Long, XhyFormAnswer> signAnsMap = CollUtil.isEmpty(signAnswers) ? Collections.emptyMap() : signAnswers.stream().collect(Collectors.toMap(XhyFormAnswer::getRecordId, e -> e, FunctionUtils.mapMerge()));
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(signUpInfo.getShId());
        List<XhyFormAnswer> userAnswers = formConfig == null ? Collections.emptyList() : formService.getAnsByRecordIds(signUpInfo.getShId(), formConfig.getUserPool(), userIds);
        Map<Long, XhyFormAnswer> userAnswerMap = CollUtil.isEmpty(userAnswers) ? Collections.emptyMap() : userAnswers.stream().collect(Collectors.toMap(XhyFormAnswer::getRecordId, e -> e, FunctionUtils.mapMerge()));
        List<BatchCreateCertBo> certBoList = new ArrayList<>(signUpUsers.size());
        for (XhySignUpUser e : signUpUsers) {
            try {
                XhyUser user = e.getUserId() == null ? null : userService.getById(e.getUserId());
                if (user == null) {
                    log.error("===自动发证读取用户缺失，待重试,suId:{},signUserId:{},userId:{}", signUpInfo.getId(), e.getId(), e.getUserId());
                    if (failedSignUserIds != null) {
                        failedSignUserIds.add(e.getId());
                    }
                    continue;
                }
                XhyFormAnswer signAns = signAnsMap.get(e.getId());
                if (signAns == null) {
                    log.error("===自动发证读取报名表单缺失，待重试,suId:{},signUserId:{}", signUpInfo.getId(), e.getId());
                    if (failedSignUserIds != null) {
                        failedSignUserIds.add(e.getId());
                    }
                    continue;
                }
                XhyCompany company = user.getCompanyId() == null ? null : companyService.findById(user.getCompanyId(), false);
                BatchCreateCertBo createCertBo = new BatchCreateCertBo();
                createCertBo.setSignUserId(e.getId());
                createCertBo.setUserId(e.getUserId());
                createCertBo.setCompanyId(company == null ? null : company.getId());
                createCertBo.setSubjectId(signUpInfo.getId());
                BatchCreateCertBo.UserLite userLite = new BatchCreateCertBo.UserLite();
                userLite.setId(user.getId());
                userLite.setShId(user.getShId());
                userLite.setCompanyId(user.getCompanyId());
                userLite.setUsername(e.getUsername());
                userLite.setMobile(e.getMobile());
                userLite.setCompanyName(e.getCompanyName());
                createCertBo.setUser(userLite);
                if (company != null) {
                    BatchCreateCertBo.CompanyLite companyLite = new BatchCreateCertBo.CompanyLite();
                    companyLite.setId(company.getId());
                    companyLite.setCompanyName(e.getCompanyName());
                    companyLite.setWorkPlace(company.getWorkPlace());
                    createCertBo.setCompany(companyLite);
                }
                List<FormFieldBo> answers = new ArrayList<>();
                if (CollUtil.isNotEmpty(signAns.getAnswers())) {
                    signAns.getAnswers().stream().filter(f -> f != null && StringUtils.isNotBlank(f.getAnswerMapKey()) && CollUtil.isNotEmpty(f.getAnswerItems())).forEach(answers::add);
                }
                XhyFormAnswer userAns = userAnswerMap.get(e.getUserId());
                if (userAns != null && CollUtil.isNotEmpty(userAns.getAnswers())) {
                    userAns.getAnswers().stream().filter(f -> f != null && StringUtils.isNotBlank(f.getAnswerMapKey()) && CollUtil.isNotEmpty(f.getAnswerItems())).forEach(answers::add);
                }
                Map<String, List<FormAnswerItem>> ansMap = answers.stream().collect(Collectors.toMap(FormFieldBo::getAnswerMapKey, FormFieldBo::getAnswerItems, (a, b) -> a));
                createCertBo.setExtFieldValueMap(ansMap);
                certBoList.add(createCertBo);
            } catch (Exception ex) {
                log.error("===自动发证组装单条报名人数据异常,suId:{},signUserId:{}", signUpInfo.getId(), e.getId(), ex);
                if (failedSignUserIds != null) {
                    failedSignUserIds.add(e.getId());
                }
            }
        }
        if (!certBoList.isEmpty()) {
            fillSignUpSnapshotFieldsForCert(certBoList);
            fillPackageFieldAnswersForCert(signUpInfo.getCertId(), certBoList);
            if (Objects.equals(signUpInfo.getType(), SignUpTypeEnum.EXAM.getType()) || Objects.equals(signUpInfo.getType(), SignUpTypeEnum.TRAINING.getType())) {
                fillExamResultFieldsForCert(signUpInfo.getShId(), signUpInfo.getCertId(), certBoList);
            }
        }
        return certBoList;
    }

    private boolean isAwardEligible(XhySignUpInfo signUpInfo, XhySignUpUser signUpUser, boolean blockedActivity) {
        if (Boolean.TRUE.equals(signUpInfo.getDeleted()) || signUpInfo.getCertId() == null || signUpInfo.getCertId() == 0 || signUpUser == null || signUpUser.getId() == null || (signUpUser.getDeleted() != null && signUpUser.getDeleted() != 0) || signUpInfo.getShId() == null || !Objects.equals(signUpInfo.getShId(), signUpUser.getShId()) || !Objects.equals(signUpUser.getRegistrationStatus(), 1) || (signUpUser.getMcId() != null && signUpUser.getMcId() > 0)) {
            return false;
        }
        boolean activity = Objects.equals(signUpInfo.getType(), SignUpTypeEnum.ACTIVITY.getType());
        boolean training = Objects.equals(signUpInfo.getType(), SignUpTypeEnum.TRAINING.getType());
        if ((!activity && !training) || (activity && blockedActivity)) {
            return false;
        }
        Integer certAwardCondition = signUpInfo.getCertAwardCondition();
        if (certAwardCondition == null) {
            // 活动沿用旧签到开关；培训 NULL 只可能是迁移前数据，保持原“考试通过后发证”。
            certAwardCondition = activity ? (Boolean.TRUE.equals(signUpInfo.getNeedSignCredit()) ? 3 : 1) : 2;
        }
        if (certAwardCondition == 0) {
            return false;
        }
        if (certAwardCondition == 1) {
            return true;
        }
        if (certAwardCondition == 2) {
            return Objects.equals(signUpUser.getPassed(), 1);
        }
        // 签退保留已签到事实，不能因发证任务稍晚执行而丢失资格。
        return certAwardCondition == 3 && (Objects.equals(signUpUser.getCheckStatus(), 1) || Objects.equals(signUpUser.getCheckStatus(), 2));
    }

    @Override
    public void fillPackageFieldAnswersForCert(Integer certId, List<BatchCreateCertBo> certBoList) {
        if (certId == null || certId == 0 || CollUtil.isEmpty(certBoList)) {
            return;
        }
        CertWithFields permitList = certTemplateService.getPermitList(certId, false);
        List<Long> signUserIds = certBoList.stream().map(e -> e.getSignUserId() != null ? e.getSignUserId() : e.getSubjectId()).filter(Objects::nonNull).collect(Collectors.toList());
        if (CollUtil.isEmpty(signUserIds)) {
            return;
        }
        Map<Long, SignUserFeeNameDto> feeDtoMap = signUpFeeService.getSignUserFeeDtoBySignUserIds(signUserIds);
        certBoList.forEach(e -> {
            Long signUserId = e.getSignUserId() != null ? e.getSignUserId() : e.getSubjectId();
            appendPackageFieldAnswers(e, feeDtoMap.get(signUserId), permitList.getFields());
        });
    }

    @Override
    public void fillSignUpSnapshotFieldsForCert(List<BatchCreateCertBo> certBoList) {
        if (CollUtil.isEmpty(certBoList)) {
            return;
        }
        certBoList.forEach(this::fillSignUpSnapshotFields);
    }

    @Override
    public CertWithFields permitListWithSignInfo(Integer certId, Long signUserId, Integer shId) {
        XhySignUpUser signUpUser = signUpUserMapper.selectByPrimaryKeyWithTenant(signUserId, shId);
        AssertUtils.error(signUpUser == null, "未找到报名人信息！");
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoByIdAndShId(signUpUser.getSuId(), shId);
        AssertUtils.error(signUpInfo == null, "未找到报名信息！");
        XhyFormAnswer signAnswer = formService.getAnsByRecordIdLimitOne(signUpUser.getShId(), signUpInfo.getFormId(), signUserId);
        List<FormFieldBo> fieldAns = new ArrayList<>();
        if (signAnswer != null && signAnswer.getAnswers() != null) {
            fieldAns.addAll(signAnswer.getAnswers().stream().filter(e -> CollUtil.isNotEmpty(e.getAnswerItems())).collect(Collectors.toList()));
        }
        // 证书模板也按当前租户读取，避免用其他协会的 certId 读取模板字段
        CertWithFields dto = certTemplateService.getPermitList(certId, shId, false);
        Map<String, List<FormAnswerItem>> map = fieldAns.stream().collect(Collectors.toMap(FormFieldBo::uniqueKey, FormFieldBo::getAnswerItems, (a, b) -> a));
        dto.getFields().forEach(e -> {
            e.setAnswerItems(map.get(e.uniqueKey()));
            e.setDefaultValue(FormAnswerUtils.getAnswer(map.get(e.uniqueKey())));
        });
        if (needFillExamResult(signUpInfo.getType())) {
            fillExamPermitAnswers(dto, signUpUser.getShId(), signUserId);
        }
        return dto;
    }

    @Override
    public void fillExamResultFieldsForCert(Integer shId, Integer certId, List<BatchCreateCertBo> certBoList) {
        if (certId == null || certId == 0 || CollUtil.isEmpty(certBoList)) {
            return;
        }
        CertWithFields permitList = certTemplateService.getPermitList(certId, false);
        List<FormFieldBo> certFields = permitList.getFields();
        if (!hasExamCertField(certFields)) {
            return;
        }
        List<Long> signUserIds = certBoList.stream().map(e -> e.getSignUserId() != null ? e.getSignUserId() : e.getSubjectId()).filter(Objects::nonNull).collect(Collectors.toList());
        Map<Long, ExamPassResultBo> resultMap = examPassResultReadSpi.getLatestPassedFormalResult(shId, signUserIds);
        certBoList.forEach(e -> {
            Long signUserId = e.getSignUserId() != null ? e.getSignUserId() : e.getSubjectId();
            appendExamFieldAnswers(e, resultMap.get(signUserId), certFields);
        });
    }

    private void fillExamPermitAnswers(CertWithFields dto, Integer shId, Long signUserId) {
        if (dto.getFields() == null || !hasExamCertField(dto.getFields())) {
            return;
        }
        Map<Long, ExamPassResultBo> resultMap = examPassResultReadSpi.getLatestPassedFormalResult(shId, Collections.singletonList(signUserId));
        ExamPassResultBo result = resultMap.get(signUserId);
        if (result == null) {
            return;
        }
        String finishDate = formatFinishDate(result.getFinishTime());
        String score = formatExamScore(result.getScore());
        for (FormFieldBo field : dto.getFields()) {
            if (EXAM_FINISH_TIME_FIELD.equals(field.getFieldProperty()) && StringUtils.isNotBlank(finishDate)) {
                field.setAnswerItems(Collections.singletonList(new FormAnswerItem(finishDate)));
                field.setDefaultValue(finishDate);
            } else if (EXAM_SCORE_FIELD.equals(field.getFieldProperty()) && StringUtils.isNotBlank(score)) {
                field.setAnswerItems(Collections.singletonList(new FormAnswerItem(score)));
                field.setDefaultValue(score);
            }
        }
    }

    private void appendExamFieldAnswers(BatchCreateCertBo createCertBo, ExamPassResultBo result, List<FormFieldBo> certFields) {
        if (result == null) {
            return;
        }
        Map<String, List<FormAnswerItem>> extFieldValueMap = createCertBo.getExtFieldValueMap();
        if (extFieldValueMap == null) {
            extFieldValueMap = new HashMap<>();
            createCertBo.setExtFieldValueMap(extFieldValueMap);
        }
        putByFieldPropertyIfNotBlank(extFieldValueMap, certFields, EXAM_FINISH_TIME_FIELD, formatFinishDate(result.getFinishTime()));
        putByFieldPropertyIfNotBlank(extFieldValueMap, certFields, EXAM_SCORE_FIELD, formatExamScore(result.getScore()));
    }

    /**
     * 独立考试、培训课程考试发证都回填。活动等其它报名即使模板勾了这两个字段也不写。
     */
    private boolean needFillExamResult(Integer signType) {
        return Objects.equals(signType, SignUpTypeEnum.EXAM.getType()) || Objects.equals(signType, SignUpTypeEnum.TRAINING.getType());
    }

    private boolean hasExamCertField(List<FormFieldBo> certFields) {
        if (CollUtil.isEmpty(certFields)) {
            return false;
        }
        return certFields.stream().anyMatch(field -> EXAM_FINISH_TIME_FIELD.equals(field.getFieldProperty()) || EXAM_SCORE_FIELD.equals(field.getFieldProperty()));
    }

    private String formatFinishDate(Date finishTime) {
        if (finishTime == null) {
            return null;
        }
        return DateUtil.format(finishTime, DatePattern.NORM_DATE_PATTERN);
    }

    private String formatExamScore(Double score) {
        if (score == null) {
            return null;
        }
        return BigDecimal.valueOf(score).stripTrailingZeros().toPlainString();
    }

    private XhySignUpUser getSignUserByMcId(Long mcId, Long userId) {
        ZPExample example = new ZPExample(XhySignUpUser.class);
        example.or().andEqualTo("userId", userId).andEqualTo("mcId", mcId).andEqualTo("deleted", 0).andEqualTo("registrationStatus", 1);
        return signUpUserMapper.selectByExampleLimitOne(example);
    }

    private void appendPackageFieldAnswers(BatchCreateCertBo createCertBo, SignUserFeeNameDto feeDto, List<FormFieldBo> certFields) {
        if (feeDto == null) {
            return;
        }
        Map<String, List<FormAnswerItem>> extFieldValueMap = createCertBo.getExtFieldValueMap();
        if (extFieldValueMap == null) {
            extFieldValueMap = new HashMap<>();
            createCertBo.setExtFieldValueMap(extFieldValueMap);
        }
        putByFieldPropertyIfNotBlank(extFieldValueMap, certFields, "feeNames", feeDto.getFeeNames());
        putByFieldPropertyIfNotNull(extFieldValueMap, certFields, "packageClassHours", feeDto.getPackageClassHours());
        putByFieldPropertyIfNotNull(extFieldValueMap, certFields, "packageStudyCredit", feeDto.getPackageStudyCredit());
        putByFieldPropertyIfNotBlank(extFieldValueMap, certFields, "packageCourses", formatPackageCourses(feeDto.getPackageCourses()));
    }

    /**
     * 批量发证的证件号、证件照、性别、职称必须来自报名表/报名快照，不能回退个人资料。
     */
    private void fillSignUpSnapshotFields(BatchCreateCertBo createCertBo) {
        BatchCreateCertBo.UserLite user = createCertBo.getUser();
        user.setIdCard(getSignUpFieldAnswer(createCertBo, StaticFieldPool.ID_CARD));
        user.setIdPhoto(getSignUpFieldAnswer(createCertBo, StaticFieldPool.ID_PHOTO));
        user.setGender(getSignUpFieldAnswer(createCertBo, StaticFieldPool.GENDER));
        user.setPositionalTitles(getSignUpFieldAnswer(createCertBo, StaticFieldPool.POSITIONAL_TITLES));
        createCertBo.setUser(user);
    }

    private String getSignUpFieldAnswer(BatchCreateCertBo createCertBo, StaticFieldPool field) {
        Map<String, List<FormAnswerItem>> answerMap = createCertBo.getExtFieldValueMap();
        if (answerMap == null) {
            return null;
        }
        List<FormAnswerItem> answerItems = answerMap.get(field.getId().toString());
        if (CollUtil.isEmpty(answerItems)) {
            return null;
        }
        FormAnswerItem answerItem = answerItems.get(0);
        return StringUtils.isNotBlank(answerItem.getAnswer()) ? answerItem.getAnswer() : answerItem.getBizValue();
    }

    /**
     * 将逗号分隔的课程名格式化为编号换行列表，用于证书显示
     */
    private String formatPackageCourses(String courses) {
        if (StringUtils.isBlank(courses)) {
            return "";
        }
        String[] arr = courses.split(",");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < arr.length; i++) {
            if (i > 0) {
                sb.append("\n");
            }
            sb.append(i + 1).append(". ").append(arr[i].trim());
        }
        return sb.toString();
    }

    private void putByFieldPropertyIfNotBlank(Map<String, List<FormAnswerItem>> answerMap, List<FormFieldBo> certFields, String fieldProperty, String value) {
        if (StringUtils.isBlank(value) || CollUtil.isEmpty(certFields)) {
            return;
        }
        List<String> keys = certFields.stream().filter(f -> fieldProperty.equals(f.getFieldProperty())).map(FormFieldBo::getAnswerMapKey).filter(StringUtils::isNotBlank).collect(Collectors.toList());
        if (keys.isEmpty()) {
            return;
        }
        keys.forEach(k -> answerMap.put(k, Collections.singletonList(new FormAnswerItem(value))));
    }

    private void putByFieldPropertyIfNotNull(Map<String, List<FormAnswerItem>> answerMap, List<FormFieldBo> certFields, String fieldProperty, BigDecimal value) {
        if (value == null || CollUtil.isEmpty(certFields)) {
            return;
        }
        String answer = value.stripTrailingZeros().toPlainString();
        List<String> keys = certFields.stream().filter(f -> fieldProperty.equals(f.getFieldProperty())).map(FormFieldBo::getAnswerMapKey).filter(StringUtils::isNotBlank).collect(Collectors.toList());
        if (keys.isEmpty()) {
            return;
        }
        keys.forEach(k -> answerMap.put(k, Collections.singletonList(new FormAnswerItem(answer))));
    }
}
