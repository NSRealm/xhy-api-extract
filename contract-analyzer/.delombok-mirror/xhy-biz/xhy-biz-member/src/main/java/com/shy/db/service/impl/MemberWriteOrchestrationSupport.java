package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.extra.spring.SpringUtil;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.dto.bizForm.CompanyFormDto;
import com.shy.common.dto.bizForm.UserFormDto;
import com.shy.db.entity.XhyFormField;
import com.shy.db.entity.XhyGlobalFormConfig;
import com.shy.common.enums.Constants;
import com.shy.common.event.MemberAddOrUpdateEvent;
import com.shy.common.event.MemberDeleteEvent;
import com.shy.common.util.RedisUtil;
import com.shy.common.util.SequenceUtils;
import com.shy.common.event.MemberModifyEvent;
import com.shy.db.entity.XhyCompany;
import com.shy.db.entity.XhyMemberUser;
import com.shy.db.entity.XhyUser;
import com.shy.db.service.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;
import com.shy.db.service.MemberUserService;

import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.shy.common.enums.StaticFieldPool.COMPANY_NAME;

@Service
public class MemberWriteOrchestrationSupport implements MemberWriteOrchestrationHandler {

    @Autowired
    private CompanyService companyService;
    @Autowired
    private MemberUserService MemberUserService;

    @Autowired
    private UserService userService;
    @Autowired
    private LoginWriteService loginWriteService;
    @Autowired
    private MemberCommitteeService memberCommitteeService;
    @Autowired
    private TagService tagService;
    @Autowired
    private MemberUserService memberUserService;
    @Autowired
    private ApplicationContext applicationContext;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private FormService formService;

    @Override
    public void upsertCompanyInfo(CompanyFormDto company, String opCode) {
        companyService.upsertCompanyInfo(company, opCode);
    }

    @Override
    public void updatePersonInfo(UserFormDto user, String opName, boolean syncForm, boolean fromAdmin) {
        userService.updatePersonInfo(user, opName, syncForm, fromAdmin);
    }

    @Override
    public void checkMobileWithId(Integer shId, String mobile, Long userId) {
        userService.checkMobileWithId(shId, mobile, userId);
    }

    @Override
    public XhyUser getUserById(Long userId) {
        return userService.getById(userId);
    }

    @Override
    public void bindingMemberByUserId(Long userId, Long memberId) {
        loginWriteService.bindingMemberByUserId(userId, memberId);
    }

    @Override
    public void updateOrInsertMemberCommittees(Integer shId, Long memberId, List<Integer> committees) {
        updateOrInsertMemberCommittees(shId, memberId, committees, null);
    }

    @Override
    public void updateOrInsertMemberCommittees(Integer shId, Long memberId, List<Integer> committees, String opUser) {
        // bug 8166：改差量同步 —— 未变化的关注行不动（保留首次关注时间），只对真实新增/移除写关注日志；
        // 会员创建后的异步补齐拿不到请求上下文，操作人由事件从发布线程带过来。
        memberCommitteeService.updateMemberCommittees(shId, memberId, committees, opUser);
    }

    @Override
    public void updateOrInsertMemberCommitteesWithLimit(Integer shId, Long memberId, List<Integer> committees) {
        // bug 8295：会员资料编辑入口按等级上限校验「新增」；0 表示不允许关注，存量只减不拦。
        memberCommitteeService.updateMemberCommitteesWithLimit(shId, memberId, committees);
    }

    @Override
    public void processMemberTags(Integer shId, Long memberId, List<Integer> tagIds) {
        tagService.processSubjectTag(shId, memberId, 1, tagIds);
    }

    @Override
    public void addContactUsers(Integer shId, Long memberId, List<UserFormDto> contactUser, CompanyFormDto company) {
        if (CollUtil.isEmpty(contactUser)) {
            return;
        }

        contactUser.forEach(e -> e.getFormAnswers().forEach(f -> f.setId(f.getRefId())));

        List<String> mobiles = contactUser.stream().map(UserFormDto::getMobile).filter(StringUtils::isNotBlank)
                .distinct().collect(Collectors.toList());
        if (mobiles.size() != contactUser.size()) {
            throw new ValidateException("提交的联络人中存有不合法或者重复的手机号！");
        }

        Map<String, XhyUser> existMobileMap;
        try {
            existMobileMap = userService.getByMobiles(shId, mobiles);
        } catch (Exception e) {
            throw new ValidateException("保存失败，联系人手机号在系统中存有重复！");
        }

        List<UserFormDto> existUser = contactUser.stream()
                .filter(e -> existMobileMap.containsKey(e.getMobile())).collect(Collectors.toList());
        List<UserFormDto> newUser = contactUser.stream()
                .filter(e -> !existMobileMap.containsKey(e.getMobile()))
                .peek(e -> e.setUserId(null)).collect(Collectors.toList());

        setContactCompanyName(existUser, company);
        setContactCompanyName(newUser, company);

        if (!existUser.isEmpty()) {
            existUser.forEach(e -> e.setUserId(existMobileMap.get(e.getMobile()).getId()));
            userService.batchUpdate(shId, existUser);
        }
        if (!newUser.isEmpty()) {
            userService.batchInsert(shId, newUser);
        }
        existUser.addAll(newUser);

        Date date = new Date();
        List<XhyMemberUser> memberUsers = contactUser.stream().map(e -> {
            XhyMemberUser memberUser = new XhyMemberUser();
            memberUser.setUserType(3);
            memberUser.setShId(shId);
            memberUser.setUserId(e.getUserId());
            memberUser.setMemberId(memberId);
            memberUser.setTagId(e.getContactTagId());
            memberUser.setId(SequenceUtils.getLongSequence());
            memberUser.setCreateTime(date);
            memberUser.setUpdateTime(date);
            return memberUser;
        }).collect(Collectors.toList());

        memberUserService.batchInsertMemberUser(memberUsers);
        memberUsers.forEach(e -> loginWriteService.bindingMemberByUserId(e.getUserId(), e.getMemberId()));
    }

    @Override
    public void publishMemberAddOrUpdate(Long memberId, Long userId, Integer shId, boolean isNew,
                                         String oldJobName, Date joinTime) {
        applicationContext.publishEvent(new MemberAddOrUpdateEvent(memberId, userId, shId, isNew, oldJobName, joinTime));
    }

    @Override
    public void clearMemberCountCache(Integer shId) {
        redisUtil.del(Constants.MEMBER_COUNT + shId);
    }

    @Override
    public void cleanMemberIdByUserId(Long userId, Long memberId) {
        loginWriteService.cleanMemberIdByUserId(userId, memberId);
    }

    @Override
    public void cleanMemberId(Long userId) {
        loginWriteService.cleanMemberId(userId);
    }

    @Override
    public void publishMemberDelete(Long memberId, Long primaryUserId, Integer shId) {
        applicationContext.publishEvent(new MemberDeleteEvent(memberId, primaryUserId, shId));
    }

    @Override
    public void publishMemberModify(Long memberId) {
        SpringUtil.publishEvent(MemberModifyEvent.builder().memberId(memberId).build());
    }

    @Override
    public void logicDeleteUser(Long userId) {
        userService.logicDeleteById(userId);
    }

    @Override
    public XhyUser getUserByMobile(Integer shId, String mobile) {
        return MemberUserService.getOneByMobile(shId, mobile);
    }

    @Override
    public XhyUser createUserByAuthMobile(Integer shId, String mobile) {
        return userService.createUserByAuthMobile(shId, mobile);
    }

    @Override
    public void updateCompanyAdminId(Long companyId, Long adminUserId) {
        XhyCompany company = new XhyCompany();
        company.setId(companyId);
        company.setAdminId(adminUserId);
        companyService.simpleUpdate(company);
    }

    @Override
    public void ensureContactCompanyNameFormField(UserFormDto contact) {
        FormFieldBo fieldBo = contact.getFormAnswers().stream()
                .filter(e -> COMPANY_NAME.getFieldProperty().equals(e.getFieldProperty()))
                .findAny().orElse(null);
        if (fieldBo == null) {
            XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(contact.getShId());
            XhyFormField field = formService.getFieldByProperty(contact.getShId(), formConfig.getUserPool(),
                    COMPANY_NAME.getFieldProperty());
            if (field != null) {
                fieldBo = field.trans2Bo();
                fieldBo.setAnswerItems(Collections.singletonList(new FormAnswerItem(contact.getCompanyName())));
                contact.getFormAnswers().add(fieldBo);
            }
        } else {
            fieldBo.setAnswerItems(Collections.singletonList(new FormAnswerItem(contact.getCompanyName())));
        }
    }

    private void setContactCompanyName(List<UserFormDto> users, CompanyFormDto companyFormDto) {
        users.forEach(e -> {
            if (StringUtils.isBlank(e.getCompanyName())) {
                e.setCompanyName(companyFormDto.getCompanyName());
            }
            if (e.getCompanyId() == null || e.getCompanyId() == 0) {
                e.setCompanyId(companyFormDto.getCompanyId());
            }
            if (StringUtils.isBlank(e.getGender())) {
                e.setGender(null);
            }
        });
    }
}
