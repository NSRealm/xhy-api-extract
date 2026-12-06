package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.extra.pinyin.PinyinUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.read.builder.ExcelReaderBuilder;
import com.shy.common.annotation.OpLogAnnotation;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.dto.SingleFieldAnswer;
import com.shy.common.enums.FormFieldTypeEnum;
import com.shy.common.util.AssertUtils;
import com.shy.db.bo.SignUpAdminRemarkImportHeader;
import com.shy.db.bo.listener.SignUpAdminRemarkImportListener;
import com.shy.db.dao.XhySignUpUserMapper;
import com.shy.db.dao.XhySignUserFeeMapper;
import com.shy.db.dto.ActivityPrintDto;
import com.shy.db.dto.SignUserFeeDto;
import com.shy.db.entity.*;
import com.shy.db.service.*;
import com.shy.db.util.ZPExample;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;
import static com.shy.common.annotation.OpLogAnnotation.OpLogTypeEnum.UPDATE_SIGN_FIELD;
import static com.shy.common.enums.StaticFieldPool.COMPANY_JOB;
import static com.shy.common.enums.StaticFieldPool.COMPANY_NAME;
import static com.shy.common.enums.StaticFieldPool.GENDER;
import static com.shy.common.enums.StaticFieldPool.ID_CARD;
import static com.shy.common.enums.StaticFieldPool.MOBILE;
import static com.shy.common.enums.StaticFieldPool.USERNAME;

/**
 * 报名表单子服务实现（自 SignUpUserServiceImpl 拆出）。
 */
@Service
public class SignUpFormServiceImpl implements SignUpFormService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(SignUpFormServiceImpl.class);
    @Autowired
    private XhySignUpUserMapper signUpUserMapper;
    @Autowired
    private SignUpInfoService signUpInfoService;
    @Autowired
    private SignUpUserBasicService signUpUserBasicService;
    @Autowired
    private FormService formService;
    @Autowired
    private XhySignUserFeeMapper signUserFeeMapper;
    // 报名单位归属写入改走 mapper-only 写支撑（#4049 断环：不再注入 UserAttendWriteService，消掉同层横向依赖）
    @Autowired
    private UserAttendRegistrationWriteSupport userAttendRegistrationWriteSupport;

    @Override
    public ActivityPrintDto getActivityPrintInfo(List<Long> sIds, Boolean needMobile, List<Long> fieldIds) {
        log.info("==================打印的signUserIds：{}", sIds);
        ZPExample example = new ZPExample(XhySignUpUser.class);
        example.or().andIn("id", sIds).andEqualTo("deleted", 0);
        List<XhySignUpUser> signUpUserList = signUpUserMapper.selectByExample(example);
        if (signUpUserList == null || signUpUserList.isEmpty()) {
            return null;
        }
        Long suId = signUpUserList.get(0).getSuId();
        Integer shId = signUpUserList.get(0).getShId();
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(suId);
        AssertUtils.error(signUpInfo == null, "报名信息不存在！");
        // 人员姓名/手机/单位/性别只取报名表单，不用用户表兜底
        fillPersonalInfoFromSignForm(shId, signUpInfo.getFormId(), signUpUserList);
        Set<Long> memberUserIdSet = signUpUserList.stream().filter(e -> e.getMemberId() != null && e.getMemberId() > 0).map(XhySignUpUser::getId).collect(Collectors.toSet());
        List<SignUserFeeDto> userFees = signUserFeeMapper.getFeeListBySignUserIds(shId, sIds);
        Map<String, List<SignUserFeeDto>> feeMap = userFees.stream().collect(Collectors.groupingBy(SignUserFeeDto::getFeeName));
        ActivityPrintDto activityPrintDto = new ActivityPrintDto();
        //获取报名人员信息
        List<ActivityPrintDto.UserInfo> userInfoList = new ArrayList<>();
        List<String> genderList = new ArrayList<>();
        Set<String> note = new HashSet<>();
        List<String> notes = new ArrayList<>();
        for (XhySignUpUser signUpUser : signUpUserList) {
            ActivityPrintDto.UserInfo userInfo = ActivityPrintDto.getUserInfoInstance();
            userInfo.setCompanyName(signUpUser.getCompanyName());
            userInfo.setUsername(signUpUser.getUsername());
            if (Boolean.TRUE.equals(needMobile)) {
                userInfo.setMobile(signUpUser.getMobile());
            }
            userInfoList.add(userInfo);
            genderList.add(normalizeGenderCode(signUpUser.getGender()));
            String adminNote = signUpUser.getAdminNote();
            if (StringUtils.isNotBlank(adminNote)) {
                note.add(adminNote);
                String notePrefix = StringUtils.isNotBlank(signUpUser.getUsername()) ? signUpUser.getUsername() : "";
                notes.add(StringUtils.isNotBlank(notePrefix) ? notePrefix + ":" + adminNote : adminNote);
            }
        }
        //获取性别信息
        String genderInfo = getGender(genderList);
        //获取费用信息
        List<ActivityPrintDto.FeeInfo> feeInfoList = new ArrayList<>();
        getFeeInfo(memberUserIdSet, feeMap, feeInfoList);
        //获取备注
        StringJoiner noteJoiner = new StringJoiner(",");
        note.forEach(noteJoiner::add);
        //处理需要携带的字段信息
        activityPrintDto.setAnswerMap(getPrintFieldAnswer(fieldIds, signUpUserList));
        activityPrintDto.setGender(genderInfo);
        activityPrintDto.setUserInfoList(userInfoList);
        activityPrintDto.setFeeInfoList(feeInfoList);
        activityPrintDto.setNote(noteJoiner.toString());
        activityPrintDto.setNotes(notes);
        activityPrintDto.setActivityName(signUpInfo.getTitle());
        BigDecimal totalFee = feeInfoList.stream().map(ActivityPrintDto.FeeInfo::getTotalFee).reduce(BigDecimal::add).orElse(BigDecimal.ZERO);
        activityPrintDto.setSumFee(totalFee);
        return activityPrintDto;
    }

    /**
     * 从报名表单答案回填人员展示字段；表单没有则为空，不用用户表兜底。
     */
    @Override
    public void fillPersonalInfoFromSignForm(Integer shId, Long formId, List<XhySignUpUser> users) {
        if (CollUtil.isEmpty(users)) {
            return;
        }
        // 先清空行上可能来自用户表 join 的值，避免误用
        for (XhySignUpUser user : users) {
            user.setUsername("");
            user.setMobile("");
            user.setCompanyName("");
            user.setCompanyJob("");
            user.setIdCard("");
            user.setGender("");
        }
        if (shId == null || formId == null) {
            return;
        }
        // 列表等场景可能已挂 fieldAnswers，避免重复查库
        boolean needLoadAnswers = users.stream().anyMatch(u -> u.getFieldAnswers() == null);
        if (needLoadAnswers) {
            formService.setListColumnFormAnswers(shId, formId, users, false);
        }
        List<XhyFormField> fields = formService.getFields(shId, formId, false);
        if (CollUtil.isEmpty(fields)) {
            return;
        }
        Map<String, Long> propFieldIdMap = fields.stream().filter(f -> StringUtils.isNotBlank(f.getFieldProperty())).collect(Collectors.toMap(XhyFormField::getFieldProperty, XhyFormField::getId, (a, b) -> a));
        for (XhySignUpUser user : users) {
            Map<Long, List<FormAnswerItem>> fieldAnswers = user.getFieldAnswers();
            if (fieldAnswers == null) {
                fieldAnswers = Collections.emptyMap();
            }
            user.setUsername(joinFormAnswer(fieldAnswers, propFieldIdMap.get(USERNAME.getFieldProperty())));
            user.setMobile(joinFormAnswer(fieldAnswers, propFieldIdMap.get(MOBILE.getFieldProperty())));
            user.setCompanyName(joinFormAnswer(fieldAnswers, propFieldIdMap.get(COMPANY_NAME.getFieldProperty())));
            user.setCompanyJob(joinFormAnswer(fieldAnswers, propFieldIdMap.get(COMPANY_JOB.getFieldProperty())));
            user.setIdCard(joinFormAnswer(fieldAnswers, propFieldIdMap.get(ID_CARD.getFieldProperty())));
            user.setGender(joinFormAnswer(fieldAnswers, propFieldIdMap.get(GENDER.getFieldProperty())));
        }
    }

    @Override
    public void fillPersonalInfoFromSignFormForList(Integer shId, Long formId, List<XhySignUpUser> users) {
        fillPersonalInfoFromSignForm(shId, formId, users);
        if (CollUtil.isEmpty(users)) {
            return;
        }
        for (XhySignUpUser user : users) {
            user.setFieldAnswers(null);
        }
    }

    private static String joinFormAnswer(Map<Long, List<FormAnswerItem>> fieldAnswers, Long fieldId) {
        if (fieldId == null || fieldAnswers == null) {
            return "";
        }
        List<FormAnswerItem> items = fieldAnswers.get(fieldId);
        if (CollUtil.isEmpty(items)) {
            return "";
        }
        return items.stream().map(FormAnswerItem::getAnswer).filter(StringUtils::isNotBlank).collect(Collectors.joining(","));
    }

    /**
     * 报名表单性别答案归一为 1/2/0，供打印性别汇总使用。
     */
    private static String normalizeGenderCode(String raw) {
        if (StringUtils.isBlank(raw)) {
            return "0";
        }
        if ("1".equals(raw) || "男".equals(raw)) {
            return "1";
        }
        if ("2".equals(raw) || "女".equals(raw)) {
            return "2";
        }
        return "0";
    }

    /**
     * 处理打印携带的字段信息
     */
    private Map<Long, String> getPrintFieldAnswer(List<Long> fieldIds, List<XhySignUpUser> signUpUserList) {
        Map<Long, String> answerMap = new HashMap<>();
        if (CollUtil.isEmpty(fieldIds) || CollUtil.isEmpty(signUpUserList)) {
            return answerMap;
        }
        //获取所有字段信息
        List<XhyFormField> fields = new ArrayList<>(formService.getFieldByIds(fieldIds).values());
        if (fields.isEmpty()) {
            return answerMap;
        }
        //报名人员id为表单的记录id
        List<Long> signUpUserIds = signUpUserList.stream().map(XhySignUpUser::getId).collect(Collectors.toList());
        //只涉及报名表单 直接获取答案
        List<XhyFormAnswer> answerList = formService.getAnsByRecordIds(fields.get(0).getShId(), fields.get(0).getFormId(), signUpUserIds);
        //<报名人员id，字段答案Map>
        Map<Long, Map<String, List<FormAnswerItem>>> recrodAnsMap = answerList.stream().collect(Collectors.toMap(XhyFormAnswer::getRecordId, XhyFormAnswer::getAnswer, (a, b) -> a));
        //根据字段类型处理输出数据
        for (XhyFormField field : fields) {
            StringBuilder fieldAnswer = new StringBuilder();
            //选项需要统计选项数量 多个填空为特殊类型直接拼接
            if (FormFieldTypeEnum.hasOption(field.getParamType()) && !FormFieldTypeEnum.INPUT_MORE.getCode().equals(field.getParamType())) {
                Map<String, Integer> optionCountMap = new HashMap<>();
                for (XhySignUpUser signUpUser : signUpUserList) {
                    countOptionAns(signUpUser, field, optionCountMap, recrodAnsMap);
                }
                int index = 0;
                for (Map.Entry<String, Integer> entry : optionCountMap.entrySet()) {
                    fieldAnswer.append(entry.getValue()).append(entry.getKey());
                    if (index < optionCountMap.size() - 1) {
                        fieldAnswer.append("+");
                    }
                    index++;
                }
            } else {
                //其它类型进行拼接
                int index = 0;
                for (XhySignUpUser signUpUser : signUpUserList) {
                    //获取每个报名人员对应的答案
                    String userAnswer = dealSignUpUserAns(signUpUser, field, recrodAnsMap);
                    //每个人员的答案合并形成字段的答案
                    fieldAnswer.append(userAnswer);
                    if (index < signUpUserList.size() - 1) {
                        fieldAnswer.append("\n");
                    }
                    index++;
                }
            }
            answerMap.put(field.getId(), fieldAnswer.toString());
        }
        return answerMap;
    }

    /**
     * 统计选项数量
     */
    private void countOptionAns(XhySignUpUser signUpUser, XhyFormField field, Map<String, Integer> optionCountMap, Map<Long, Map<String, List<FormAnswerItem>>> recrodAnsMap) {
        //获取答案
        Map<String, List<FormAnswerItem>> ansMap = recrodAnsMap.get(signUpUser.getId());
        if (ansMap == null || ansMap.isEmpty()) {
            return;
        }
        //获取所有答案项
        List<FormAnswerItem> answerItems = ansMap.getOrDefault(String.valueOf(field.getRefId() > 0 ? field.getRefId() : field.getId()), new ArrayList<>());
        for (FormAnswerItem answerItem : answerItems) {
            Integer count = optionCountMap.getOrDefault(answerItem.getAnswer(), 0);
            optionCountMap.put(answerItem.getAnswer(), count + 1);
        }
    }

    /**
     * 处理报名人员的答案 组合成字符串
     */
    private String dealSignUpUserAns(XhySignUpUser signUpUser, XhyFormField field, Map<Long, Map<String, List<FormAnswerItem>>> recrodAnsMap) {
        StringBuilder userAnswer = new StringBuilder();
        //获取答案
        Map<String, List<FormAnswerItem>> ansMap = recrodAnsMap.get(signUpUser.getId());
        if (ansMap == null || ansMap.isEmpty()) {
            return userAnswer.toString();
        }
        //获取所有答案项
        List<FormAnswerItem> answerItems = ansMap.getOrDefault(field.getAnswerMapKey(), new ArrayList<>());
        //处理用户姓名
        userAnswer.append(signUpUser.getUsername()).append(":");
        //文本直接进行拼接 多个填空类型特殊处理
        if (FormFieldTypeEnum.INPUT_MORE.getCode().equals(field.getParamType())) {
            userAnswer.append(answerItems.stream().map(FormAnswerItem::getOtherOption).collect(Collectors.joining(",")));
        } else {
            userAnswer.append(answerItems.stream().map(FormAnswerItem::getAnswer).collect(Collectors.joining(",")));
        }
        return userAnswer.toString();
    }

    /**
     * 获取报名表单可打印字段
     */
    @Override
    public List<XhyFormField> getPrintFields(Long suId) {
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(suId);
        AssertUtils.error(signUpInfo == null, "报名信息不存在！");
        List<XhyFormField> fields = formService.getFields(signUpInfo.getShId(), signUpInfo.getFormId(), true);
        return fields.stream().filter(e -> FormFieldTypeEnum.canPrint(e.getParamType())).collect(Collectors.toList());
    }

    @Override
    public void importAdminRemark(Integer shId, Long suId, MultipartFile file) throws IOException {
        ExcelReaderBuilder read = EasyExcel.read(file.getInputStream(), SignUpAdminRemarkImportHeader.class, new SignUpAdminRemarkImportListener(shId, suId, signUpUserBasicService));
        read.headRowNumber(2);
        read.autoTrim(true);
        read.autoCloseStream(true);
        read.sheet().doReadSync();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @OpLogAnnotation(UPDATE_SIGN_FIELD)
    public void updateSingleFieldAns(SingleFieldAnswer fieldAnswer, boolean userEdit) {
        XhySignUpUser signUpUser = signUpUserBasicService.getById(fieldAnswer.getRecordId());
        AssertUtils.error(signUpUser == null || Objects.equals(signUpUser.getDeleted(), 1), "未找到报名信息");
        XhyFormField field = formService.getFieldById(fieldAnswer.getFieldId());
        AssertUtils.error(field == null, "未找到字段信息");
        XhySignUpInfo info = signUpInfoService.getSignUpInfoById(signUpUser.getSuId());
        AssertUtils.error(info == null || !Objects.equals(info.getShId(), signUpUser.getShId()) || !Objects.equals(field.getShId(), signUpUser.getShId()), "字段不属于当前协会！");
        if (userEdit && !Boolean.TRUE.equals(field.getEditable())) {
            throw new ValidateException("该字段无法修改！");
        }
        // 必须绑定当前报名表单（含其挂载的子表单），防止携带同协会其他表单的 editable 字段或伪造 answerId 跨表越权写库。
        boolean belongsToForm = info.getFormId() != null && Objects.equals(field.getFormId(), info.getFormId());
        if (!belongsToForm && info.getFormId() != null) {
            List<XhyFormField> formFields = formService.getFields(info.getShId(), info.getFormId(), false);
            belongsToForm = formFields.stream().anyMatch(f -> Objects.equals(f.getId(), field.getId()) || (Objects.equals(FormFieldTypeEnum.SUB_FORM.getCode(), f.getParamType()) && Objects.equals(f.getRefForm(), field.getFormId())));
        }
        AssertUtils.error(!belongsToForm, "字段不属于当前报名表单！");
        if (fieldAnswer.getAnswerId() != null) {
            Map<Long, List<XhyFormAnswer>> ansMap = formService.getAnsByRecordId(info.getShId(), field.getFormId(), signUpUser.getId());
            boolean ownedAnswer = ansMap.values().stream().flatMap(Collection::stream).anyMatch(answer -> Objects.equals(answer.getId(), fieldAnswer.getAnswerId()));
            AssertUtils.error(!ownedAnswer, "未找到当前报名人的表单答案！");
        }
        //修改报名表单
        formService.upsertSingleFieldAnswer(field, fieldAnswer);
        // 报名资料快照同步（bug 8014）：答案已改，重算该行的 姓名/手机/单位/首字母；
        // 否则列表（读快照列）与详情（读表单答案）会出现不一致
        refreshRegistrationProfiles(info, Collections.singletonList(signUpUser));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void refreshRegistrationProfiles(XhySignUpInfo info, List<XhySignUpUser> signUpUsers) {
        if (signUpUsers.isEmpty()) {
            return;
        }
        List<Long> signUserIds = signUpUsers.stream().map(XhySignUpUser::getId).collect(Collectors.toList());
        ZPExample example = new ZPExample(XhySignUpUser.class);
        example.and().andEqualTo("shId", info.getShId()).andEqualTo("suId", info.getId()).andEqualTo("deleted", 0).andIn("id", signUserIds);
        List<XhySignUpUser> users = signUpUserMapper.selectByExample(example);
        Map<Long, String> oldNames = new HashMap<>();
        users.forEach(user -> oldNames.put(user.getId(), StringUtils.trimToEmpty(user.getCompanyName())));
        Map<Long, List<XhyFormAnswer>> answersByRecord = formService.getAnsByRecordIds(info.getShId(), info.getFormId(), signUserIds).stream().collect(Collectors.groupingBy(XhyFormAnswer::getRecordId));
        for (XhySignUpUser user : users) {
            Map<String, String> values = answersByRecord.getOrDefault(user.getId(), Collections.emptyList()).stream().filter(answer -> answer.getAnswers() != null).flatMap(answer -> answer.getAnswers().stream()).filter(field -> StringUtils.isNotBlank(field.getFieldProperty()) && field.answerItemWithRecordId() != null).collect(Collectors.toMap(FormFieldBo::getFieldProperty, field -> StringUtils.defaultString(field.getAnswer()), (first, last) -> first));
            // 缺少答案沿用本条报名快照，显式空答案才清空，避免修改无关字段擦掉已有资料。
            user.setUsername(values.getOrDefault(USERNAME.getFieldProperty(), user.getUsername()));
            user.setMobile(values.getOrDefault(MOBILE.getFieldProperty(), user.getMobile()));
            user.setCompanyName(values.getOrDefault(COMPANY_NAME.getFieldProperty(), user.getCompanyName()));
            user.setCompanyJob(values.getOrDefault(COMPANY_JOB.getFieldProperty(), user.getCompanyJob()));
        }
        users.forEach(user -> user.setCompanyName(StringUtils.trimToEmpty(user.getCompanyName())));
        List<XhySignUpUser> changedCompanies = users.stream().filter(user -> !Objects.equals(oldNames.get(user.getId()), StringUtils.trimToEmpty(user.getCompanyName()))).collect(Collectors.toList());
        // 修改其它答案不重算单位会籍，防止后续会员状态变化改写本场归属。
        signUpUserBasicService.fillRegistrationProfileSnapshot(info, changedCompanies);
        List<XhySignUpUser> updates = users.stream().map(user -> {
            XhySignUpUser update = new XhySignUpUser();
            update.setId(user.getId());
            update.setUsername(user.getUsername());
            update.setMobile(user.getMobile());
            update.setCompanyName(user.getCompanyName());
            update.setCompanyJob(user.getCompanyJob());
            update.setFirstLetter(StringUtils.isBlank(user.getUsername()) ? "" : PinyinUtil.getFirstLetter(user.getUsername(), ""));
            update.setCompanyId(user.getCompanyId());
            update.setCompanyMemberId(user.getCompanyMemberId());
            update.setUpdateTime(new Date());
            return update;
        }).collect(Collectors.toList());
        signUpUserBasicService.batchUpdate(updates);
        Map<Long, XhySignUpUser> snapshotMap = updates.stream().collect(Collectors.toMap(XhySignUpUser::getId, user -> user));
        signUpUsers.forEach(user -> {
            XhySignUpUser snapshot = snapshotMap.get(user.getId());
            if (snapshot != null) {
                user.setUsername(snapshot.getUsername());
                user.setMobile(snapshot.getMobile());
                user.setCompanyName(snapshot.getCompanyName());
                user.setCompanyJob(snapshot.getCompanyJob());
                user.setFirstLetter(snapshot.getFirstLetter());
                user.setCompanyId(snapshot.getCompanyId());
                user.setCompanyMemberId(snapshot.getCompanyMemberId());
            }
        });
        if (!changedCompanies.isEmpty()) {
            userAttendRegistrationWriteSupport.updateRegistrationCompany(changedCompanies);
        }
    }

    private static String getGender(List<String> genderList) {
        long manCount = genderList.stream().filter("1"::equals).count();
        long womanCount = genderList.stream().filter("2"::equals).count();
        long unKnownCount = genderList.stream().filter("0"::equals).count();
        String gender1 = manCount == 0 ? "" : (manCount + "男");
        String gender2 = womanCount == 0 ? "" : (womanCount + "女");
        String gender3 = unKnownCount == 0 ? "" : (unKnownCount + "未知");
        StringJoiner sj = new StringJoiner("+");
        if (!"".equals(gender1)) {
            sj.add(gender1);
        }
        if (!"".equals(gender2)) {
            sj.add(gender2);
        }
        if (!"".equals(gender3)) {
            sj.add(gender3);
        }
        return sj.toString();
    }

    private void getFeeInfo(Set<Long> memberUserIdSet, Map<String, List<SignUserFeeDto>> feeMap, List<ActivityPrintDto.FeeInfo> feeInfoList) {
        for (Map.Entry<String, List<SignUserFeeDto>> entry : feeMap.entrySet()) {
            String feeName = entry.getKey();
            BigDecimal fee = BigDecimal.ZERO;
            List<SignUserFeeDto> value = entry.getValue();
            if (value == null || value.isEmpty()) {
                continue;
            }
            //分离会员费用及非会员费用
            BigDecimal memberFee = value.get(0).getMemberFee();
            BigDecimal noMemberFee = value.get(0).getNoMemberFee();
            Map<BigDecimal, Integer> changeFeeMap = new HashMap<>();
            for (SignUserFeeDto feeDto : value) {
                Long signUserId = feeDto.getSignUserId();
                BigDecimal changeFee = feeDto.getChangeFee();
                Integer buyNum = feeDto.getBuyNum();
                buyNum = buyNum == null ? 1 : buyNum;
                if (changeFee != null) {
                    fee = fee.add(changeFee.multiply(new BigDecimal(buyNum)));
                    changeFeeMap.put(changeFee, changeFeeMap.getOrDefault(changeFee, 0) + buyNum);
                } else {
                    if (memberUserIdSet.contains(signUserId)) {
                        fee = fee.add(memberFee.multiply(new BigDecimal(buyNum)));
                        changeFeeMap.put(memberFee, changeFeeMap.getOrDefault(memberFee, 0) + buyNum);
                    } else {
                        fee = fee.add(noMemberFee.multiply(new BigDecimal(buyNum)));
                        changeFeeMap.put(noMemberFee, changeFeeMap.getOrDefault(noMemberFee, 0) + buyNum);
                    }
                }
            }
            //拼接费用描述 共有三种费用信息 会员价 非会员价 手动修改的价格
            ActivityPrintDto.FeeInfo feeInfo = ActivityPrintDto.getFeeInfoInstance();
            feeInfo.setFeeName(feeName);
            if (changeFeeMap.isEmpty()) {
                feeInfo.setFeeDesc("0元");
            } else {
                StringJoiner changeFeeJoiner = new StringJoiner("+");
                for (Map.Entry<BigDecimal, Integer> feeEntry : changeFeeMap.entrySet()) {
                    changeFeeJoiner.add(feeEntry.getKey() + "×" + feeEntry.getValue());
                }
                feeInfo.setFeeDesc(changeFeeJoiner + "=" + fee + "元");
            }
            feeInfo.setTotalFee(fee);
            feeInfoList.add(feeInfo);
        }
    }
}
