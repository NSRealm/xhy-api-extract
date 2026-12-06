package com.shy.db.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ReflectUtil;
import com.shy.common.annotation.Ignore;
import com.shy.common.annotation.OpLogAnnotation;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.dto.CompanyPractitionerDto;
import com.shy.common.dto.MemberFullInfoDto;
import com.shy.common.dto.SingleFieldAnswer;
import com.shy.common.dto.UserFullDto;
import com.shy.common.dto.bizForm.CompanyFormDto;
import com.shy.common.dto.bizForm.MemberFormDto;
import com.shy.common.dto.bizForm.UserFormDto;
import com.shy.common.enums.FormFieldTypeEnum;
import com.shy.common.enums.SubjectEnum;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.JsonUtils;
import com.shy.common.util.SequenceUtils;
import com.shy.db.bo.MemberChangeInfoItem;
import com.shy.db.bo.MemberExportBo;
import com.shy.db.dao.ZpUserLogDetailMapper;
import com.shy.db.dao.ZpUserModifyLogMapper;
import com.shy.db.entity.*;
import com.shy.db.enums.MemberTypeEnum;
import com.shy.db.service.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import javax.persistence.Transient;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/11/13
 */
@Service
public class UserLogAsyncService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(UserLogAsyncService.class);
    @Resource
    private MemberService memberService;
    @Resource
    private MemberOfferService memberOfferService;
    @Resource
    private UserService userService;
    @Autowired
    private MemberUserService memberUserService;
    @Resource
    private ZpUserLogDetailMapper userLogDetailMapper;
    @Resource
    private ZpUserModifyLogMapper userModifyLogMapper;
    @Resource
    private CompanyService companyService;
    @Autowired
    private FormService formService;
    @Autowired
    private ChamberConfigService chamberConfigService;

    @Async("logTaskExecutor")
    public void editMemberInfo(Object[] args, String opName) {
        MemberFullInfoDto memberDetail = (MemberFullInfoDto) args[0];
        MemberFormDto memberInfo = memberDetail.getMember();
        CompanyFormDto company = memberDetail.getCompany();
        UserFormDto user = memberDetail.getUser();
        if (memberInfo.getMemberId() == null) {
            log.error("memberInfo.getMemberId() is null,args:{}", JsonUtils.objectToJson(memberDetail));
            return;
        }
        if (memberInfo.getFormAnswers() == null) {
            log.error("memberInfo.getFormAnswers() is null,args:{}", JsonUtils.objectToJson(memberDetail));
            return;
        }
        Long memberId = memberInfo.getMemberId();
        XhyMember member = memberService.getMemberById(memberId);
        String memberName = null;
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(memberDetail.getShId());
        XhyFormAnswer formAnswer = formService.getAnsByRecordIdLimitOne(memberDetail.getShId(), formConfig.getMemberPool(), memberId);
        // 获得信息的改动项
        List<MemberChangeInfoItem> allChangeInfoItems = compareOldAndNew(memberInfo.getFormAnswers(), formAnswer);
        if (member.getMemberType() == MemberTypeEnum.COMPANY.getMemberType() && company.getFormAnswers() != null) {
            formAnswer = formService.getAnsByRecordIdLimitOne(memberDetail.getShId(), formConfig.getCompanyPool(), member.getCompanyId());
            // 获得信息的改动项
            allChangeInfoItems.addAll(compareOldAndNew(company.getFormAnswers(), formAnswer));
            memberName = company.getCompanyName();
        }
        if (user != null) {
            XhyUser primary = userService.getById(member.getUserId());
            if (primary == null) {
                log.error("user is null,args:{}", memberDetail);
            } else {
                formAnswer = formService.getAnsByRecordIdLimitOne(memberDetail.getShId(), formConfig.getUserPool(), primary.getId());
                allChangeInfoItems.addAll(compareOldAndNew(user.getFormAnswers(), formAnswer));
            }
            if (memberName == null) {
                memberName = user.getUsername();
            }
        }
        if (!memberDetail.getContactUserList().isEmpty()) {
            dealContact(opName, member, memberDetail.getContactUserList());
        }
        // 添加到修改日志表
        if (!allChangeInfoItems.isEmpty()) {
            String content = "修改了 " + memberName + " 的信息";
            Long logId = insertOpLog(memberId, content, member.getShId(), opName, 1, 1);
            // 批量添加到日志详情表
            insertLogDetailForeach(allChangeInfoItems, member.getShId(), logId, opName);
        }
    }

    private List<MemberChangeInfoItem> compareOldAndNew(List<FormFieldBo> formAnswers, XhyFormAnswer formAnswer) {
        //前端传来的新值
        Map<Long, String> idAnsMap = formAnswers.stream().collect(Collectors.toMap(FormFieldBo::getId, FormFieldBo::getAnswer));
        //数据库存的旧值
        return formAnswer.getAnswers().stream().filter(e -> idAnsMap.containsKey(e.getId())).filter(e -> !idAnsMap.get(e.getId()).equals(e.getAnswer())).filter(e -> !FormFieldTypeEnum.FULL_INPUT.getCode().equals(e.getParamType())).map(e -> {
            MemberChangeInfoItem memberChangeInfoItem = new MemberChangeInfoItem();
            String newAns = idAnsMap.get(e.getId());
            memberChangeInfoItem.setNewValue(newAns);
            memberChangeInfoItem.setOldValue(e.getAnswer());
            memberChangeInfoItem.setName(e.getFieldName());
            return memberChangeInfoItem;
        }).collect(Collectors.toList());
    }

    private List<MemberChangeInfoItem> genChangeMap(Object newInfo, Object oldInfo, Field[] fields) throws IllegalAccessException {
        List<MemberChangeInfoItem> result = new ArrayList<>();
        for (Field field : fields) {
            if (field.isAnnotationPresent(Ignore.class) || field.isAnnotationPresent(Transient.class)) {
                continue;
            }
            field.setAccessible(true);
            Object newValue = field.get(newInfo);
            Object oldValue = field.get(oldInfo);
            if (newValue == null) {
                continue;
            }
            // 时间类型的特别处理
            if (field.getType().isAssignableFrom(Date.class)) {
                newValue = DateUtil.format((Date) newValue, "yyyy-MM-dd");
                if (null != oldValue) {
                    oldValue = DateUtil.format((Date) oldValue, "yyyy-MM-dd");
                }
            }
            if ("gender".equals(field.getName())) {
                newValue = "1".equals(newValue) ? "男" : "2".equals(newValue) ? "女" : "未知";
                oldValue = "1".equals(oldValue) ? "男" : "2".equals(oldValue) ? "女" : "未知";
            }
            // 新值为null，旧值为空串也会进来，剔除这种情况
            boolean isNull = (StringUtils.isBlank(newValue.toString()) && oldValue == null);
            String chinese = MemberExportBo.getBiMap().getKey(field.getName());
            if (!Objects.equals(newValue, oldValue) && !isNull && chinese != null) {
                MemberChangeInfoItem item = new MemberChangeInfoItem();
                item.setName(chinese);
                item.setNewValue(newValue.toString());
                item.setOldValue(oldValue == null ? "" : oldValue.toString());
                result.add(item);
            }
        }
        log.info("========changeMaps:{}", result);
        return result;
    }

    private Long insertOpLog(Long subjectId, String content, Integer shId, String opName, Integer type, Integer hasDetail) {
        ZpUserModifyLog operateLog = new ZpUserModifyLog();
        operateLog.setId(SequenceUtils.getLongSequence());
        operateLog.setShId(shId);
        operateLog.setSubjectId(subjectId);
        operateLog.setCreateUser(opName);
        operateLog.setType(type);
        operateLog.setContent(content);
        operateLog.setHasDetail(hasDetail);
        operateLog.setDeleted(0);
        userModifyLogMapper.insertSelective(operateLog);
        return operateLog.getId();
    }

    /**
     * 批量添加到日志详情表
     */
    public void insertLogDetailForeach(List<MemberChangeInfoItem> changeInfoItems, Integer shId, Long logId, String opName) {
        List<ZpUserLogDetail> logDetailList = new ArrayList<>();
        for (MemberChangeInfoItem item : changeInfoItems) {
            if (item.getName() == null) {
                continue;
            }
            ZpUserLogDetail detail = new ZpUserLogDetail();
            Long detailId = SequenceUtils.getLongSequence();
            detail.setId(detailId);
            detail.setDeleted(0);
            detail.setFieldName(item.getName());
            detail.setShId(shId);
            detail.setCreateUser(opName);
            detail.setLogId(logId);
            detail.setNewValue(item.getNewValue());
            detail.setOldValue(item.getOldValue());
            logDetailList.add(detail);
        }
        // 批量插入到日志详情表
        if (!logDetailList.isEmpty()) {
            userLogDetailMapper.insertForeach(logDetailList);
        }
    }

    @Async("logTaskExecutor")
    public void deleteContact(Object[] args, String opName) {
        Long memberId = Long.parseLong(args[0].toString());
        Long userId = Long.parseLong(args[1].toString());
        boolean needCheck = Boolean.parseBoolean(args[2].toString());
        XhyMemberUser memberUser = memberUserService.getMemberUserByUserIdAndMemberId(memberId, userId);
        if (null == memberUser) {
            log.error("删除联系人时，找不到对应的会员用户,args:{}", args);
            return;
        }
        XhyGlobalConfig globalConfig = chamberConfigService.getGlobalConfig(memberUser.getShId());
        if (!globalConfig.getContactEditable() && needCheck) {
            return;
        }
        XhyUser user = userService.getById(memberUser.getUserId());
        String content = "删除联系人：" + user.getUsername();
        insertOpLog(memberUser.getMemberId(), content, user.getShId(), opName, 1, 0);
    }

    // 添加的操作
    @Async("logTaskExecutor")
    public void addContact(Object[] args, String opName) {
        UserFormDto user = (UserFormDto) args[0];
        Boolean needCheck = (Boolean) args[1];
        XhyGlobalConfig globalConfig = chamberConfigService.getGlobalConfig(user.getShId());
        if (!globalConfig.getContactEditable() && needCheck) {
            return;
        }
        String content = "添加联系人：" + user.getUsername();
        // 联系人可能只带 memberId（如补充资料、后台按会员添加），companyId 为空时不能再按单位查，
        // 否则 tk-MyBatis 的 andEqualTo 会因 null 直接抛 MapperException
        XhyMember member = findMemberForContactLog(user);
        if (member == null) {
            log.error("添加联系人时，找不到对应的会员，companyId：{}，memberId：{}", user.getCompanyId(), user.getMemberId());
            return;
        }
        // 添加到修改日志表
        insertOpLog(member.getId(), content, user.getShId(), opName, 1, 0);
    }

    /**
     * 解析联系人对应的会员：优先单位，单位缺失时回退申请里带的 memberId。
     */
    private XhyMember findMemberForContactLog(UserFormDto user) {
        if (user.getCompanyId() != null) {
            XhyMember member = memberService.getByCompanyId(user.getCompanyId());
            if (member != null) {
                return member;
            }
        }
        return user.getMemberId() == null ? null : memberService.getMemberById(user.getMemberId());
    }

    public void updateContact(Object[] args, String opName) {
        XhyUser user = (XhyUser) args[0];
        if (user.getDeleted() != null && user.getDeleted()) {
            return;
        }
        XhyUser oldUser = userService.getById(user.getId());
        try {
            List<MemberChangeInfoItem> changeInfoItems = genChangeMap(user, oldUser, ReflectUtil.getFields(XhyUser.class));
            // 添加到修改日志表
            if (!changeInfoItems.isEmpty()) {
                changeInfoItems.forEach(e -> e.setName(e.getName().replace("代表人", "联系人")));
                String content = "修改了联系人：" + oldUser.getUsername() + " 的信息";
                Long logId = insertOpLog(user.getMemberId(), content, user.getShId(), opName, 1, 1);
                // 批量添加到日志详情表
                insertLogDetailForeach(changeInfoItems, user.getShId(), logId, opName);
            }
        } catch (Exception e) {
            log.error("=======记录联系人修改日志失败", e);
        }
    }

    private void dealContact(String opName, XhyMember member, List<UserFormDto> contactUserList) {
        Set<String> mobiles = contactUserList.stream().map(UserFormDto::getMobile).collect(Collectors.toSet());
        //如果手机号有重复，主逻辑会报错，此时无需记载日志
        if (mobiles.size() != contactUserList.size()) {
            return;
        }
        //获取已有联系人
        List<XhyUser> exists = memberUserService.getByMemberIdAndUserType(member.getId(), 3);
        Set<Long> existUserIds = exists.stream().map(XhyUser::getId).collect(Collectors.toSet());
        for (UserFormDto user : contactUserList) {
            user.setShId(member.getShId());
            user.setCompanyId(member.getCompanyId());
            if (user.getUserId() == null) {
                addContact(new Object[] {user, true}, opName);
                continue;
            }
            if (existUserIds.contains(user.getUserId())) {
                updateContact(new Object[] {user}, opName);
            }
        }
        for (XhyUser user : exists) {
            if (!mobiles.contains(user.getMobile())) {
                deleteContact(new Object[] {member.getId(), user.getId()}, opName);
            }
        }
    }

    @Async("logTaskExecutor")
    public void updatePersonInfoNew(Object[] args, String opName, String req) {
        UserFormDto user;
        Object arg = args[0];
        if (arg instanceof UserFullDto) {
            UserFullDto userFullDto = (UserFullDto) arg;
            user = userFullDto.getUser();
        } else {
            user = (UserFormDto) arg;
        }
        if (user == null || user.getFormAnswers() == null) {
            log.error("=======记录修改个人资料失败，请求：{},参数错误:{}", req, arg);
            return;
        }
        Long userId = user.getUserId();
        if (userId == null) {
            return;
        }
        XhyUser xhyUser = userService.getById(userId);
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(xhyUser.getShId());
        XhyFormAnswer formAnswer = formService.getAnsByRecordIdLimitOne(xhyUser.getShId(), formConfig.getUserPool(), userId);
        List<MemberChangeInfoItem> changeInfoItems = compareOldAndNew(user.getFormAnswers(), formAnswer);
        if (!changeInfoItems.isEmpty()) {
            String content = "修改了" + user.getUsername() + "的个人信息";
            Long logId = insertOpLog(xhyUser.getId(), content, xhyUser.getShId(), opName, 3, 1);
            insertLogDetailForeach(changeInfoItems, xhyUser.getShId(), logId, opName);
        }
    }

    @Async("logTaskExecutor")
    public void changeDelegate(Object[] args, String opName) {
        Long memberId = ((Long) args[1]);
        String mobile = ((String) args[2]);
        XhyMember member = memberService.getMemberById(memberId);
        if (member == null) {
            log.error("=======记录修改负责人失败，不存在该成员,memberId:{}", memberId);
            return;
        }
        XhyUser user = userService.getOneByMobileWithoutMemberInfo(member.getShId(), mobile);
        XhyUser oldDelegate = userService.getById(member.getUserId());
        String content = "变更了代表人，原代表人：" + oldDelegate.getUsername() + "，新代表人：" + (user == null ? "手机号" + mobile : user.getUsername());
        insertOpLog(memberId, content, member.getShId(), opName, 1, 0);
    }

    /**
     * 记录「更换任职人员」操作日志
     * 参数顺序与 AdminMemberOfferController.changeOfferUser 保持一致：
     * args[0]=shId, args[1]=offerId, args[2]=newUserId
     */
    @Async("logTaskExecutor")
    public void changeOfferUser(Object[] args, String opName) {
        Integer shId = (Integer) args[0];
        Long offerId = (Long) args[1];
        Long newUserId = (Long) args[2];
        XhyMemberOffer offer = memberOfferService.getById(offerId);
        if (offer == null) {
            log.error("=======记录更换任职人员失败，不存在该任职,offerId:{}", offerId);
            return;
        }
        XhyUser oldUser = userService.getById(offer.getUserId());
        XhyUser newUser = userService.getById(newUserId);
        String oldName = oldUser == null ? String.valueOf(offer.getUserId()) : oldUser.getUsername();
        String newName = newUser == null ? String.valueOf(newUserId) : newUser.getUsername();
        String content = "变更了任职人员，原任职：" + oldName + "，新任职：" + newName;
        insertOpLog(offerId, content, shId, opName, 1, 0);
    }

    @Async("logTaskExecutor")
    public void updateCompanyInfo(Object[] args, String opName) {
        CompanyFormDto company = null;
        if (args[0] instanceof CompanyFormDto) {
            company = (CompanyFormDto) args[0];
        } else if (args[0] instanceof CompanyPractitionerDto) {
            company = ((CompanyPractitionerDto) args[0]).getCompany();
        }
        if (company == null || company.getFormAnswers() == null) {
            log.error("=======记录修改单位资料失败，未上传表单:{}", company);
            return;
        }
        if (company.getCompanyId() == null) {
            log.error("=======记录修改单位资料失败，参数错误:{}", company);
            return;
        }
        XhyCompany xhyCompany = companyService.findById(company.getCompanyId(), false);
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(xhyCompany.getShId());
        XhyFormAnswer formAnswer = formService.getAnsByRecordIdLimitOne(xhyCompany.getShId(), formConfig.getCompanyPool(), xhyCompany.getId());
        List<MemberChangeInfoItem> changeInfoItems = compareOldAndNew(company.getFormAnswers(), formAnswer);
        if (!changeInfoItems.isEmpty()) {
            String content = "修改了" + company.getCompanyName() + "的单位信息";
            Long logId = insertOpLog(xhyCompany.getId(), content, xhyCompany.getShId(), opName, 2, 1);
            insertLogDetailForeach(changeInfoItems, xhyCompany.getShId(), logId, opName);
        }
    }

    public void updateFieldAnswer(Object[] args, XhyPrincipal principal, OpLogAnnotation.OpLogTypeEnum value) {
        SingleFieldAnswer fieldAnswer = (SingleFieldAnswer) args[0];
        XhyFormField formField = formService.getFieldById(fieldAnswer.getFieldId());
        if (formField == null) {
            log.error("=======记录修改表单失败，字段不存在:{}", fieldAnswer);
            return;
        }
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(formField.getShId());
        //校验联络人修改权限
        Long contactPageId = formService.getContactPageId(formField.getShId(), formConfig.getCompanyMemberForm());
        if (formField.getPageId().equals(contactPageId) && principal.getIsAdmin() == 0) {
            XhyGlobalConfig globalConfig = chamberConfigService.getGlobalConfig(formField.getShId());
            AssertUtils.error(!globalConfig.getContactEditable(), "不允许修改联系人信息");
        }
        //字段归属
        SubjectEnum subjectEnum = null;
        //判断是不是从业
        if (value == OpLogAnnotation.OpLogTypeEnum.UPDATE_PRACTITIONER_FIELD) {
            subjectEnum = SubjectEnum.PRACTITIONER_USER;
        }
        //判断是不是报名
        if (value == OpLogAnnotation.OpLogTypeEnum.UPDATE_SIGN_FIELD) {
            subjectEnum = SubjectEnum.SIGN_UP;
        }
        //查找引用字段的信息，判断是否是会员/专家字段
        if (subjectEnum == null) {
            formField = formService.getRootField(fieldAnswer.getFieldId());
            subjectEnum = formConfig.poolType(formField.getFormId(), false);
        }
        if (subjectEnum == null) {
            return;
        }
        XhyFormAnswer formAnswer;
        if (fieldAnswer.getAnswerId() != null) {
            formAnswer = formService.getAnswerById(fieldAnswer.getAnswerId());
        } else {
            formAnswer = formService.getAnsByRecordIdLimitOne(formField.getShId(), formField.getFormId(), fieldAnswer.getRecordId());
        }
        if (formAnswer == null) {
            return;
        }
        XhyFormField finalFormField = formField;
        FormFieldBo oldAnswer = formAnswer.getFormAnswers().stream().filter(e -> e.getAnswerMapKey().equals(finalFormField.getAnswerMapKey())).findAny().orElse(null);
        String newAnswer = fieldAnswer.getAnswers().stream().map(FormAnswerItem::getAnswer).collect(Collectors.joining(","));
        MemberChangeInfoItem changeInfoItem = new MemberChangeInfoItem();
        changeInfoItem.setNewValue(newAnswer);
        changeInfoItem.setOldValue(oldAnswer == null ? "" : oldAnswer.getAnswer());
        changeInfoItem.setName(formField.getFieldName());
        if (newAnswer.equals(changeInfoItem.getOldValue())) {
            return;
        }
        String content;
        int type;
        switch (subjectEnum) {
        case MEMBER_FIELD_FORM: 
            type = 1;
            content = "修改会员信息";
            break;
        case COMPANY_FIELD_FORM: 
            type = 2;
            content = "修改单位信息";
            break;
        case PERSON_FIELD_FORM: 
        case EXPERT_FIELD_FORM: 
            type = 3;
            content = "修改个人信息";
            break;
        case PRACTITIONER_USER: 
            type = 4;
            content = "修改从业登记信息";
            break;
        default: 
            type = 5;
            content = "修改报名信息";
            break;
        }
        Long logId = insertOpLog(fieldAnswer.getRecordId(), content, formField.getShId(), principal.getUsername(), type, 1);
        insertLogDetailForeach(Collections.singletonList(changeInfoItem), formField.getShId(), logId, principal.getUsername());
    }
}
