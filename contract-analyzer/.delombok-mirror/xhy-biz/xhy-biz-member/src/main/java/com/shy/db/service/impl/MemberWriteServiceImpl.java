package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.annotation.OpLogAnnotation;
import com.shy.common.dto.MemberFullInfoDto;
import com.shy.common.dto.bizForm.CompanyFormDto;
import com.shy.common.dto.bizForm.MemberFormDto;
import com.shy.common.dto.bizForm.UserFormDto;
import com.shy.common.enums.OpEnum;
import com.shy.common.exception.BizException;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.XhyMemberMapper;
import com.shy.db.entity.TKJob;
import com.shy.db.entity.TkUserDepart;
import com.shy.db.entity.XhyCompany;
import com.shy.db.entity.XhyGlobalConfig;
import com.shy.db.entity.XhyMember;
import com.shy.db.entity.XhyUser;
import com.shy.db.enums.MemberTypeEnum;
import com.shy.db.enums.UserTypeEnum;
import com.shy.db.event.MemberEnrichAfterCreateEvent;
import com.shy.db.service.ChamberConfigService;
import com.shy.db.service.MemberCompanyQueryService;
import com.shy.db.service.MemberDepartOrchestrationHandler;
import com.shy.db.service.MemberFormService;
import com.shy.db.service.MemberQueryService;
import com.shy.db.service.MemberSortService;
import com.shy.db.service.MemberUserService;
import com.shy.db.service.MemberWriteOrchestrationHandler;
import com.shy.db.service.MemberWriteService;
import com.shy.db.util.MemberOperationUserSupport;
import com.shy.db.util.ZPExample;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import static com.shy.common.annotation.OpLogAnnotation.OpLogTypeEnum.ADD_CONTACT;
import static com.shy.common.annotation.OpLogAnnotation.OpLogTypeEnum.DELETE_CONTACT;

@Service
public class MemberWriteServiceImpl implements MemberWriteService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(MemberWriteServiceImpl.class);
    @Autowired
    private XhyMemberMapper memberMapper;
    /**
     * 发布域内事件（提交后异步补齐交给 MemberEnrichAfterCreateListener 处理）
     */
    @Autowired
    private ApplicationEventPublisher eventPublisher;
    @Autowired
    private MemberQueryService memberQueryService;
    @Autowired
    private MemberSortService memberSortService;
    @Autowired
    private MemberFormService memberFormService;
    @Autowired
    private MemberCompanyQueryService companyQueryService;
    @Autowired
    private ChamberConfigService chamberConfigService;
    @Autowired
    private MemberUserService memberUserService;
    @Autowired
    private MemberWriteOrchestrationHandler orchestrationHandler;
    @Autowired
    private MemberDepartOrchestrationHandler departOrchestrationHandler;
    // 会员行级写/校验原语下沉到 mapper-only 支撑（#4049 断环：依赖方改注入该支撑，不再绕本服务）
    @Autowired
    private MemberRowWriteSupport memberRowWriteSupport;
    @Autowired
    private MemberOperationUserSupport memberOperationUserSupport;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateMemberInfo(MemberFullInfoDto memberFullInfoDto, String opName) {
        UserFormDto userDto = memberFullInfoDto.getUser();
        CompanyFormDto company = memberFullInfoDto.getCompany();
        MemberFormDto memberInfo = memberFullInfoDto.getMember();
        Integer shId = memberFullInfoDto.getShId();
        XhyMember exist = validUpdate(shId, userDto, company, memberInfo);
        XhyUser primary = orchestrationHandler.getUserById(exist.getUserId());
        userDto.setShId(shId);
        userDto.setUserId(primary.getId());
        if (StringUtils.isNotBlank(userDto.getMobile())) {
            orchestrationHandler.checkMobileWithId(shId, userDto.getMobile(), userDto.getUserId());
        }
        if (exist.getMemberType() == 2) {
            company.setShId(shId);
            company.setCompanyId(exist.getCompanyId());
            orchestrationHandler.upsertCompanyInfo(company, OpEnum.COMPANY_ADMIN.getCode());
        }
        orchestrationHandler.updatePersonInfo(userDto, opName, false, true);
        if (opName.equals(OpEnum.SYSTEM_ADMIN.getCode())) {
            AssertUtils.error(CollUtil.isEmpty(memberInfo.getJobId()), "请选择会员等级！");
            List<Integer> jobIds = memberInfo.getJobId().stream().filter(e -> e != null && e > 0).sorted(Integer::compareTo).collect(Collectors.toList());
            List<Integer> oldJobIds = Stream.of(exist.getJob2(), exist.getJob3(), exist.getJobId()).filter(e -> e != null && e > 0).sorted(Integer::compareTo).collect(Collectors.toList());
            if (memberInfo.getJoinTime() == null || memberInfo.getExpireTime() == null) {
                memberMapper.clearTime(memberInfo.getMemberId(), memberInfo.getJoinTime(), memberInfo.getExpireTime());
            }
            judgeMemberNoWithMemberId(shId, memberInfo.getMemberNo(), memberInfo.getMemberId(), memberInfo.getBranchId());
            XhyMember member = new XhyMember();
            BeanUtils.copyProperties(memberInfo, member);
            member.setId(memberInfo.getMemberId());
            member.setCustomFee(memberFullInfoDto.getFee());
            member.setShId(shId);
            // 等级或会员类型变化都要重算：类型变化时原等级可能已不适用，需要重新校验
            if (!CollUtil.isEqualList(jobIds, oldJobIds) || !Objects.equals(memberInfo.getMemberType(), exist.getMemberType())) {
                memberSortService.setMemberSort(member, jobIds, exist.getJobId());
            } else {
                memberMapper.updateByPrimaryKeySelective(member);
            }
            if (memberInfo.getJoinTime() == null || memberInfo.getExpireTime() == null) {
                memberMapper.clearTime(memberInfo.getMemberId(), memberInfo.getJoinTime(), memberInfo.getExpireTime());
            }
            // 会员资料编辑：按会员等级上限校验新增（bug 8295）；入会创建/异步补齐仍走不带校验的重载
            orchestrationHandler.updateOrInsertMemberCommitteesWithLimit(shId, member.getId(), memberInfo.getCommittees());
            orchestrationHandler.publishMemberAddOrUpdate(member.getId(), userDto.getUserId(), shId, false, exist.getJobName(), memberInfo.getJoinTime());
        }
        memberFormService.saveFromAnswer(shId, memberInfo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createMember(MemberFullInfoDto memberFullInfoDto) {
        // 原先按 shId 串行化的 Redis 锁（member:create:lock）已去掉：
        // ① 会员编号唯一性改由提交后的数据库原子取号保证（不再依赖「锁住整个建会员过程」）；
        // ② 事务已收窄为「校验 + 插入会员 + 表单答案」，编号/证书/排序等重活都在提交后执行；
        // ③ 该锁只包 createMember、并未覆盖原先更早发生的取号，且 tryLock(3s) 失败会让并发创建直接
        //    报「正在处理会员创建，请稍后重试」，稳定性上得不偿失。
        return doCreateMember(memberFullInfoDto, memberFullInfoDto.getShId());
    }

    /**
     * 会员创建实际逻辑（处于 {@link #createMember} 的事务内）
     */
    private Long doCreateMember(MemberFullInfoDto memberFullInfoDto, Integer shId) {
        UserFormDto user = memberFullInfoDto.getUser();
        CompanyFormDto company = memberFullInfoDto.getCompany();
        MemberFormDto memberFormDto = memberFullInfoDto.getMember();
        XhyGlobalConfig globalConfig = chamberConfigService.getGlobalConfig(shId);
        List<Integer> jobIds = memberFormDto.getJobId();
        if (jobIds == null || jobIds.isEmpty()) {
            throw new BizException("请选择会员等级！");
        }
        Integer branchId = memberFormDto.getBranchId();
        if (branchId == null) {
            throw new BizException("请选择会员所属--总会/分支机构！");
        }
        if (MemberTypeEnum.isPersonal(memberFormDto.getMemberType())) {
            if (StringUtils.isBlank(user.getMobile())) {
                throw new ValidateException("请填写手机号！");
            }
            Long existMemberId = memberMapper.getExistPersonalMember(shId, user.getMobile(), globalConfig.getIndependentBranch() ? branchId : null);
            if (existMemberId != null) {
                throw new ValidateException("该手机号{}已有会员等级！", user.getMobile());
            }
        } else {
            if (StringUtils.isBlank(company.getCompanyName())) {
                throw new ValidateException("请填写会员单位名称！");
            }
            XhyCompany exist = companyQueryService.getExistCompanyByBranchId(shId, company.getCompanyName(), globalConfig.getIndependentBranch() ? branchId : null);
            if (exist != null) {
                throw new ValidateException("该单位{}已是会员！", company.getCompanyName());
            }
        }
        Long memberId = SequenceUtils.getLongSequence();
        checkContactMobile(memberFullInfoDto.getContactUserList());
        user.setShId(shId);
        user.getFormAnswers().forEach(e -> {
            if (e.getRefId() > 0) {
                e.setId(e.getRefId());
            }
        });
        orchestrationHandler.updatePersonInfo(user, OpEnum.SYSTEM_ADMIN.getCode(), false, true);
        orchestrationHandler.bindingMemberByUserId(user.getUserId(), memberId);
        List<UserFormDto> contactUserList = memberFullInfoDto.getContactUserList();
        if (contactUserList != null && !contactUserList.isEmpty()) {
            contactUserList.removeIf(e -> Objects.equals(user.getMobile(), e.getMobile()));
            memberFullInfoDto.setContactUserList(contactUserList);
        }
        Date now = new Date();
        Long companyId = 0L;
        if (memberFormDto.getMemberType().equals(MemberTypeEnum.COMPANY.getMemberType())) {
            company.setShId(shId);
            company.setAdminId(user.getUserId());
            company.getFormAnswers().forEach(e -> {
                if (e.getRefId() > 0) {
                    e.setId(e.getRefId());
                }
            });
            orchestrationHandler.upsertCompanyInfo(company, OpEnum.SYSTEM_ADMIN.getCode());
            companyId = company.getCompanyId();
        }
        XhyMember member = new XhyMember();
        BeanUtils.copyProperties(memberFormDto, member);
        member.setId(memberId);
        member.setUserId(user.getUserId());
        memberFormDto.setMemberId(memberId);
        memberFormDto.setUserId(user.getUserId());
        member.setCompanyId(companyId);
        if (member.getJoinTime() == null) {
            member.setJoinTime(now);
        }
        member.setCreateTime(now);
        member.setUpdateTime(now);
        member.setShId(shId);
        if (memberFullInfoDto.getAdminId() != null) {
            XhyUser adminUser = orchestrationHandler.getUserById(memberFullInfoDto.getAdminId());
            if (Objects.equals(adminUser.getShId(), member.getShId())) {
                member.setAdminId(memberFullInfoDto.getAdminId());
            }
        }
        member.setIsSettle(memberFullInfoDto.getIsSettle());
        // 职务字段（jobId/job2/job3/jobName）是插入必需字段，留在事务内填充；
        // 排序号（sort_order）是非核心可重跑字段，改到提交后计算回写（见 enrichMemberAfterCreate）
        memberSortService.fillMemberJobFields(member, jobIds);
        judgeMemberNoWithMemberId(shId, member.getMemberNo(), member.getId(), member.getBranchId());
        memberFormDto.setMemberNo(member.getMemberNo());
        memberMapper.insertSelective(member);
        // 表单答案是会员核心数据，必须与会员插入同事务原子（否则会员建了但表单答案缺失=数据丢失）
        memberFormService.saveFromAnswer(shId, memberFormDto);
        // 富数据（会员编号/会员证/排序号/标签/委员会/联系人/发布事件/清缓存）改为发布事件：
        // 由 MemberEnrichAfterCreateListener 的 @Async + AFTER_COMMIT 监听方法在提交后**按序**补齐
        //（先编号后发证），避免巨型事务长时间持锁。
        // 操作人必须在这里（请求线程）取好放进事件：监听器是异步线程，拿不到请求上下文。
        eventPublisher.publishEvent(new MemberEnrichAfterCreateEvent(shId, memberId, member, memberFormDto, memberFullInfoDto, user, company, memberOperationUserSupport.currentCommitteeOpUser()));
        return memberId;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteMember(Integer shId, Long memberId) {
        XhyMember member = memberQueryService.getByIdAndShId(memberId, shId);
        if (member == null) {
            throw new ValidateException("会员信息有误！");
        }
        List<XhyUser> users = memberUserService.getByMemberIdAndUserType(memberId, null);
        XhyUser primary = users.stream().filter(e -> e.getUserType() == 1).findAny().orElse(null);
        if (primary == null) {
            throw new ValidateException("删除失败，未找到负责人信息！");
        }
        memberMapper.logicDeleteById(memberId);
        memberMapper.updateSortByDelete(shId, member.getBranchId(), member.getSortOrder());
        memberUserService.deleteByMemberId(shId, memberId);
        users.forEach(e -> orchestrationHandler.cleanMemberIdByUserId(e.getId(), memberId));
        orchestrationHandler.publishMemberDelete(memberId, primary.getId(), primary.getShId());
        orchestrationHandler.publishMemberModify(memberId);
        orchestrationHandler.clearMemberCountCache(shId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changeDelegate(Integer shId, Long memberId, String mobile) {
        XhyMember member = memberMapper.selectByPrimaryKey(memberId);
        XhyUser oldPrimary = orchestrationHandler.getUserById(member.getUserId());
        if (oldPrimary != null && StringUtils.isBlank(oldPrimary.getMobile()) && StringUtils.isBlank(oldPrimary.getUsername())) {
            orchestrationHandler.logicDeleteUser(oldPrimary.getId());
        }
        XhyUser exist = orchestrationHandler.getUserByMobile(shId, mobile);
        if (exist == null) {
            exist = orchestrationHandler.createUserByAuthMobile(shId, mobile);
        }
        member.setUserId(exist.getId());
        memberMapper.updateByPrimaryKeySelective(member);
        orchestrationHandler.cleanMemberIdByUserId(member.getUserId(), memberId);
        orchestrationHandler.bindingMemberByUserId(exist.getId(), memberId);
        if (member.getCompanyId() > 0) {
            orchestrationHandler.updateCompanyAdminId(member.getCompanyId(), exist.getId());
        } else {
            List<XhyMember> memberList = memberUserService.getMemberInfoByUserId(exist.getId(), null);
            memberList.stream().filter(e -> !e.getId().equals(memberId)).filter(e -> e.getBranchId().equals(member.getBranchId())).filter(e -> e.getMemberType() == 1).findAny().ifPresent(e -> {
                throw new ValidateException("该手机号已是个人会员，会员等级：{}", e.getJobName());
            });
        }
        orchestrationHandler.publishMemberModify(memberId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @OpLogAnnotation(DELETE_CONTACT)
    public void deleteContact(Integer shId, Long memberId, Long userId, boolean needCheck) {
        // 租户条件下推 SQL，避免按 memberId 误删其他协会会员的联络人
        XhyMember member = memberMapper.selectByPrimaryKeyWithTenant(memberId, shId);
        if (member == null) {
            throw new ValidateException("会员不存在！");
        }
        if (needCheck) {
            checkContactEditable(member.getShId());
        }
        memberUserService.deleteByMemberIdAndUserId(Collections.singletonList(userId), memberId);
        orchestrationHandler.cleanMemberId(userId);
        orchestrationHandler.publishMemberModify(memberId);
    }

    @Override
    public void updateShowType(Integer shId, Long memberId, Integer showType) {
        // 租户条件下推 SQL：防止按 memberId 改到其他协会的会员展示类型
        ZPExample example = new ZPExample(XhyMember.class);
        example.and().andEqualTo("id", memberId).andEqualTo("shId", shId);
        XhyMember member = new XhyMember();
        member.setShowType(showType);
        member.setUpdateTime(new Date());
        memberMapper.updateByExampleSelective(member, example);
    }

    @Override
    public void updateNote(Integer shId, Long memberId, String note) {
        // 租户条件下推 SQL：避免按 memberId 直接改到其他协会的会员备注
        ZPExample example = new ZPExample(XhyMember.class);
        example.and().andEqualTo("id", memberId).andEqualTo("shId", shId);
        XhyMember member = new XhyMember();
        member.setNote(note);
        member.setUpdateTime(new Date());
        memberMapper.updateByExampleSelective(member, example);
    }

    @Override
    public void deleteByIds(List<Long> deleteMemberIds) {
        if (deleteMemberIds == null || deleteMemberIds.isEmpty()) {
            return;
        }
        ZPExample example = new ZPExample(XhyMember.class);
        example.and().andIn("id", deleteMemberIds);
        XhyMember member = new XhyMember();
        member.setDeleted(true);
        member.setUpdateTime(new Date());
        memberMapper.updateByExampleSelective(member, example);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @OpLogAnnotation(ADD_CONTACT)
    public Long addContact(UserFormDto contact, boolean needCheck) {
        if (needCheck) {
            checkContactEditable(contact.getShId());
        }
        if (contact.getMemberId() == null) {
            XhyMember member = memberQueryService.getByCompanyId(contact.getCompanyId());
            AssertUtils.error(member == null, "未找到单位会员信息！");
            contact.setMemberId(member.getId());
        }
        AssertUtils.error(contact.getMemberId() == null, "会员id不能为空！");
        AssertUtils.error(CollUtil.isEmpty(contact.getFormAnswers()), "表单信息不能为空！");
        contact.fillPropertyValues();
        List<XhyUser> userList = memberUserService.getByMemberIdAndUserType(contact.getMemberId(), null);
        userList.stream().filter(e -> needCheck && contact.getMobile().equals(e.getMobile())).findAny().ifPresent(e -> {
            throw new ValidateException("该手机号已是代表人或联络人！");
        });
        userList.stream().filter(e -> e.getUserType() == 3 && contact.getMobile().equals(e.getMobile())).findAny().ifPresent(e -> {
            throw new ValidateException("该手机号已是联络人！");
        });
        contact.getFormAnswers().forEach(f -> f.setId(f.getRefId()));
        XhyCompany company = companyQueryService.findById(contact.getCompanyId());
        if (company != null) {
            contact.setCompanyName(company.getCompanyName());
        }
        contact.setAuthStatus(true);
        orchestrationHandler.ensureContactCompanyNameFormField(contact);
        String opCode = needCheck ? OpEnum.COMPANY_ADMIN.getCode() : OpEnum.SYSTEM_ADMIN.getCode();
        orchestrationHandler.updatePersonInfo(contact, opCode, true, true);
        memberUserService.add(contact);
        orchestrationHandler.bindingMemberByUserId(contact.getUserId(), contact.getMemberId());
        orchestrationHandler.publishMemberModify(contact.getMemberId());
        return contact.getUserId();
    }

    @Override
    public void clearMemberCountCache(Integer shId) {
        orchestrationHandler.clearMemberCountCache(shId);
    }

    @Override
    public void judgeMemberNoWithMemberId(Integer shId, String memberNo, Long memberId, Integer branchId) {
        // 校验实现下沉到 MemberRowWriteSupport（与占用查重同一实现，避免两边各写一份）
        memberRowWriteSupport.judgeMemberNoWithMemberId(shId, memberNo, memberId, branchId);
    }

    @Override
    public boolean existsMemberNo(Integer shId, Integer branchId, String memberNo, Long memberId) {
        return memberRowWriteSupport.existsMemberNo(shId, branchId, memberNo, memberId);
    }

    private void checkContactMobile(List<UserFormDto> contactUserList) {
        if (contactUserList == null || contactUserList.isEmpty()) {
            return;
        }
        List<String> mobiles = contactUserList.stream().map(UserFormDto::getMobile).distinct().collect(Collectors.toList());
        if (mobiles.size() != contactUserList.size()) {
            throw new ValidateException("联系人手机号重复！");
        }
    }

    private XhyMember validUpdate(Integer shId, UserFormDto user, CompanyFormDto company, MemberFormDto memberInfo) {
        if (memberInfo.getMemberId() == null) {
            throw new ValidateException("会员id不能为空！");
        }
        // 编辑会员必须按 id + 登录租户校验归属，禁止用别家 memberId 改写本租户数据
        XhyMember oldMember = memberMapper.selectByPrimaryKeyWithTenant(memberInfo.getMemberId(), shId);
        AssertUtils.error(oldMember == null, "未找到会员信息");
        if (memberInfo.getMemberType() != null && !oldMember.getMemberType().equals(memberInfo.getMemberType())) {
            throw new ValidateException("会员类型无法修改！");
        }
        if (oldMember.getMemberType() == MemberTypeEnum.PERSONAL.getMemberType()) {
            if (StringUtils.isBlank(user.getMobile())) {
                throw new ValidateException("请填写负责人手机号！");
            }
        }
        if (oldMember.getMemberType() == MemberTypeEnum.COMPANY.getMemberType()) {
            if (company == null || StringUtils.isBlank(company.getCompanyName())) {
                throw new ValidateException("单位信息不完整！");
            }
            XhyCompany oldCompany = companyQueryService.findById(oldMember.getCompanyId());
            if (!oldCompany.getCompanyName().equals(company.getCompanyName())) {
                XhyCompany exist = companyQueryService.getExistByCompanyNameWithId(shId, company.getCompanyName(), oldCompany.getId());
                if (exist != null) {
                    throw new ValidateException("单位名称已存在，如果需要更换会员的单位信息，请删除此条信息后重新添加！");
                }
            }
        }
        return oldMember;
    }

    private void checkContactEditable(Integer shId) {
        XhyGlobalConfig globalConfig = chamberConfigService.getGlobalConfig(shId);
        AssertUtils.error(!globalConfig.getContactEditable(), "不允许修改联系人信息");
    }

    @Override
    public void batchInsert(Integer shId, List<XhyMember> addMembers) {
        if (addMembers == null || addMembers.isEmpty()) {
            return;
        }
        Date now = new Date();
        addMembers.forEach(e -> {
            e.setCreateTime(now);
            e.setUpdateTime(now);
        });
        memberMapper.batchInsertSelectiveWithoutGeneratedKeys(addMembers);
        clearMemberCountCache(shId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void userDepartAndBranch(TkUserDepart departUser) {
        Integer shId = departUser.getShId();
        Long memberId = departUser.getMemberId();
        XhyMember member = memberQueryService.getMemberById(memberId);
        List<XhyUser> users = memberUserService.getByMemberIdAndUserType(memberId, null);
        XhyUser primary = users.stream().filter(e -> e.getUserType() == 1).findAny().orElse(null);
        if (primary == null) {
            throw new ValidateException("退会失败，未找到负责人信息！");
        }
        TKJob oldJob = departOrchestrationHandler.findJobById(member.getJobId());
        String note = resolveDepartNote(departUser);
        // 先收集证书 mcId（必须在任职离任、会员逻辑删除之前，避免被状态过滤）
        List<Long> boundMcIds = departOrchestrationHandler.collectMcIdsForDepart(shId, Collections.singletonList(memberId));
        // 任职正式离任（写 departReason/departAttachment/expireTime）
        Date departTime = departUser.getDepartTime() == null ? new Date() : departUser.getDepartTime();
        departOrchestrationHandler.formalDepartByMemberIds(shId, Collections.singletonList(memberId), departTime, note, departUser.getAttachment());
        departOrchestrationHandler.addSessionMemberOnDepart(primary, member, oldJob, note);
        memberMapper.logicDeleteById(memberId);
        memberMapper.updateSortByDelete(shId, member.getBranchId(), member.getSortOrder());
        departUser.setJoinTime(member.getJoinTime());
        if (departUser.getDepartTime() == null) {
            departUser.setDepartTime(new Date());
        }
        departUser.setUserIds(users.stream().map(e -> e.getId().toString()).collect(Collectors.joining(",")));
        departOrchestrationHandler.insertDepartRecord(departUser);
        departOrchestrationHandler.addArchivesOnDepart(shId, memberId);
        memberUserService.deleteByMemberId(shId, memberId);
        users.forEach(e -> orchestrationHandler.cleanMemberIdByUserId(e.getId(), memberId));
        orchestrationHandler.publishMemberDelete(memberId, primary.getId(), primary.getShId());
        orchestrationHandler.publishMemberModify(memberId);
        clearMemberCountCache(shId);
        // 退会仅删除绑定的会员证、任职证，保留专家证和其它自定义模板
        departOrchestrationHandler.deleteDefaultBoundCerts(shId, boundMcIds);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchDepart(List<TkUserDepart> departUserList) {
        if (CollUtil.isEmpty(departUserList)) {
            return;
        }
        List<Integer> shIds = departUserList.stream().map(TkUserDepart::getShId).distinct().collect(Collectors.toList());
        List<Long> memberIds = departUserList.stream().map(TkUserDepart::getMemberId).distinct().collect(Collectors.toList());
        List<XhyMember> memberList = memberMapper.getByMemberIds(memberIds);
        List<Long> queryMemberIds = memberList.stream().map(XhyMember::getId).collect(Collectors.toList());
        List<Long> missMemberIds = memberIds.stream().filter(e -> !queryMemberIds.contains(e)).collect(Collectors.toList());
        if (!missMemberIds.isEmpty()) {
            throw new ValidateException("退会失败，未找到负责人信息！memberIds:{}", missMemberIds);
        }
        Map<Long, XhyMember> memberMap = memberList.stream().collect(Collectors.toMap(XhyMember::getId, e -> e, (o1, o2) -> o1));
        List<XhyUser> userList = memberUserService.getByMemberIds(memberIds, null);
        List<Long> primaryMemberIds = userList.stream().filter(e -> UserTypeEnum.CHARGE_PERSON.getUserType().equals(e.getUserType())).map(XhyUser::getMemberId).collect(Collectors.toList());
        missMemberIds = memberIds.stream().filter(e -> !primaryMemberIds.contains(e)).collect(Collectors.toList());
        if (!missMemberIds.isEmpty()) {
            throw new ValidateException("退会失败，未找到负责人信息！memberIds:{}", missMemberIds);
        }
        Map<Long, XhyUser> userMap = userList.stream().filter(e -> UserTypeEnum.CHARGE_PERSON.getUserType().equals(e.getUserType())).collect(Collectors.toMap(XhyUser::getMemberId, e -> e, (o1, o2) -> o1));
        Map<Long, List<XhyUser>> userMemberMap = userList.stream().collect(Collectors.groupingBy(XhyUser::getMemberId));
        List<Integer> jobIds = memberList.stream().map(XhyMember::getJobId).collect(Collectors.toList());
        Map<Integer, TKJob> jobMap = departOrchestrationHandler.findJobsByIds(jobIds);
        List<Long> companyIds = memberList.stream().filter(e -> MemberTypeEnum.COMPANY.getMemberType() == e.getMemberType()).map(XhyMember::getCompanyId).collect(Collectors.toList());
        Map<Long, XhyCompany> companyMap = companyQueryService.getByIds(companyIds);
        missMemberIds = memberList.stream().filter(e -> MemberTypeEnum.COMPANY.getMemberType() == e.getMemberType() && !companyMap.containsKey(e.getCompanyId())).map(XhyMember::getId).collect(Collectors.toList());
        if (!missMemberIds.isEmpty()) {
            throw new ValidateException("退会失败，未找到单位信息！memberIds:{}", missMemberIds);
        }
        Map<Long, String> noteMap = new HashMap<>();
        for (TkUserDepart departUser : departUserList) {
            noteMap.put(departUser.getMemberId(), resolveDepartNote(departUser));
        }
        // 先按 shId 收集 boundMcIds（任职/会员状态变更前）
        Map<Integer, List<Long>> shIdToMemberIds = departUserList.stream().collect(Collectors.groupingBy(TkUserDepart::getShId, Collectors.mapping(TkUserDepart::getMemberId, Collectors.toList())));
        Map<Integer, List<Long>> shIdToBoundMcIds = new HashMap<>();
        for (Map.Entry<Integer, List<Long>> entry : shIdToMemberIds.entrySet()) {
            List<Long> mcIds = departOrchestrationHandler.collectMcIdsForDepart(entry.getKey(), entry.getValue());
            if (CollUtil.isNotEmpty(mcIds)) {
                shIdToBoundMcIds.put(entry.getKey(), mcIds);
            }
        }
        // 任职正式离任：按 departUser 字段逐条批量离任
        Map<Long, TkUserDepart> departByMember = departUserList.stream().collect(Collectors.toMap(TkUserDepart::getMemberId, e -> e, (a, b) -> a));
        Date now = new Date();
        for (Map.Entry<Long, TkUserDepart> entry : departByMember.entrySet()) {
            TkUserDepart d = entry.getValue();
            departOrchestrationHandler.formalDepartByMemberIds(d.getShId(), Collections.singletonList(entry.getKey()), d.getDepartTime() == null ? now : d.getDepartTime(), noteMap.get(entry.getKey()), d.getAttachment());
        }
        departOrchestrationHandler.batchAddSessionOnDepart(departUserList, memberMap, userMap, jobMap, noteMap);
        memberMapper.batchDeleteByLogical(memberIds);
        for (TkUserDepart departUser : departUserList) {
            Long memberId = departUser.getMemberId();
            XhyMember member = memberMap.get(memberId);
            memberMapper.updateSortByDelete(member.getShId(), member.getBranchId(), member.getSortOrder());
            departUser.setJoinTime(member.getJoinTime());
            if (departUser.getDepartTime() == null) {
                departUser.setDepartTime(new Date());
            }
            departUser.setUserIds(userMemberMap.get(memberId).stream().map(e -> e.getId().toString()).collect(Collectors.joining(",")));
        }
        departOrchestrationHandler.batchInsertDepartRecords(departUserList);
        departOrchestrationHandler.batchAddArchivesOnDepart(departUserList);
        memberUserService.batchDeleteUserMember(memberIds);
        for (Map.Entry<Long, List<XhyUser>> entry : userMemberMap.entrySet()) {
            List<Long> userIds = entry.getValue().stream().map(XhyUser::getId).collect(Collectors.toList());
            departOrchestrationHandler.cleanLoginForUsers(userIds, entry.getKey());
        }
        for (TkUserDepart departUser : departUserList) {
            Long memberId = departUser.getMemberId();
            XhyUser primary = userMap.get(memberId);
            orchestrationHandler.publishMemberDelete(memberId, primary.getId(), primary.getShId());
        }
        departOrchestrationHandler.publishMemberModifyBatch(memberIds);
        for (Integer shId : shIds) {
            clearMemberCountCache(shId);
        }
        // 批量退会同样仅删除绑定的会员证、任职证（多 shId 时按 shId 分组分别处理）
        for (Map.Entry<Integer, List<Long>> entry : shIdToBoundMcIds.entrySet()) {
            departOrchestrationHandler.deleteDefaultBoundCerts(entry.getKey(), entry.getValue());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recoverMember(Integer departId, Integer shId) {
        TkUserDepart userDepart = departOrchestrationHandler.getDepartDetail(shId, departId);
        if (userDepart == null || !userDepart.getShId().equals(shId)) {
            throw new ValidateException("非法请求！");
        }
        Long memberId = userDepart.getMemberId();
        XhyMember member = memberQueryService.getMemberById(memberId);
        if (member == null) {
            throw new ValidateException("数据恢复失败，未找到退会时的会员记录！");
        }
        checkMemberSubjectExist(member, userDepart);
        departOrchestrationHandler.ensureMemberFormOnRecover(shId, member);
        departOrchestrationHandler.removeSessionMemberOnRecover(shId, memberId);
        member.setUpdateTime(new Date());
        member.setDeleted(false);
        member.setHasSync(false);
        //早期退会的数据member上没有记录userId，这里需要补充
        if (member.getUserId() == null || member.getUserId() == 0) {
            member.setUserId(StringUtils.isBlank(userDepart.getUserIds()) ? null : Long.parseLong(userDepart.getUserIds().split(",")[0]));
        }
        memberMapper.updateByPrimaryKeySelective(member);
        departOrchestrationHandler.markDepartRecordDeleted(userDepart);
        departOrchestrationHandler.recoverMemberGuide(shId, memberId);
        memberUserService.recoverMemberUser(userDepart.getMemberId(), userDepart.getUserIds());
        departOrchestrationHandler.recoverUserIndustry(shId, member.getCompanyId());
        clearMemberCountCache(shId);
    }

    @Override
    public void batchUpdateSelective(List<XhyMember> list) {
        memberRowWriteSupport.batchUpdateSelective(list);
    }

    @Override
    public void updateById(XhyMember member) {
        memberRowWriteSupport.updateById(member);
    }

    @Override
    public void allocateAdmin(Integer shId, List<Long> memberIds, Long adminId) {
        if (CollUtil.isEmpty(memberIds)) {
            return;
        }
        ZPExample example = new ZPExample(XhyMember.class);
        example.or().andIn("id", memberIds).andEqualTo("shId", shId);
        XhyMember member = new XhyMember();
        member.setAdminId(adminId);
        member.setUpdateTime(new Date());
        memberMapper.updateByExampleSelective(member, example);
    }

    @Override
    public void markEsSynced(Integer shId, List<Long> memberIds) {
        if (shId == null || CollUtil.isEmpty(memberIds)) {
            return;
        }
        ZPExample example = new ZPExample(XhyMember.class);
        example.or().andEqualTo("shId", shId).andIn("id", memberIds);
        XhyMember member = new XhyMember();
        member.setHasSync(true);
        memberMapper.updateByExampleSelective(member, example);
    }

    @Override
    public void updatePrincipal(Integer shId, Long userId, Long memberId) {
        memberRowWriteSupport.updatePrincipal(shId, userId, memberId);
    }

    private String resolveDepartNote(TkUserDepart departUser) {
        String note = departUser.getNote();
        if (StringUtils.isBlank(note)) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy年MM月dd日");
            note = sdf.format(new Date()) + "退会";
        }
        return note;
    }

    private void checkMemberSubjectExist(XhyMember member, TkUserDepart userDepart) {
        if (member.getMemberType() == MemberTypeEnum.PERSONAL.getMemberType()) {
            long userId = Long.parseLong(userDepart.getUserIds().split(",")[0]);
            Long existMemberId = memberMapper.getExistPersonalMemberByUserId(member.getShId(), userId, member.getBranchId());
            if (existMemberId != null) {
                XhyUser user = orchestrationHandler.getUserById(userId);
                throw new ValidateException("该手机号{}已是会员！", user.getMobile());
            }
        } else {
            ZPExample example = new ZPExample(XhyMember.class);
            example.or().andEqualTo("shId", member.getShId()).andEqualTo("branchId", member.getBranchId()).andEqualTo("companyId", member.getCompanyId()).andNotEqualTo("id", member.getId()).andEqualTo("deleted", false);
            if (memberMapper.selectByExampleLimitOne(example) != null) {
                throw new ValidateException("该单位已是会员！");
            }
        }
    }
}
