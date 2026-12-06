package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.google.common.collect.Lists;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.vo.UserVo;
import com.shy.db.dao.XhyMemberMapper;
import com.shy.db.entity.*;
import com.shy.db.service.*;
import com.shy.common.util.SequenceUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

import static com.shy.common.enums.StaticFieldPool.*;

/**
 * 会员转会与批量任职调整实现。
 */
@Service
public class MemberTransferServiceImpl implements MemberTransferService {

    @Autowired
    private MemberQueryService memberQueryService;
    @Autowired
    private MemberWriteService memberWriteService;
    @Autowired
    private MemberOfferQueryService memberOfferQueryService;
    @Autowired
    private MemberOfferWriteService memberOfferWriteService;
    @Autowired
    private ChamberBranchService chamberBranchService;
    @Autowired
    private JobService jobService;
    @Autowired
    private FormService formService;
    @Autowired
    private MemberUserService memberUserService;
    @Autowired
    private MemberCommitteeService memberCommitteeService;
    @Autowired
    private TagService tagService;
    @Autowired
    private MemberSortService memberSortService;
    @Autowired
    private LoginService loginService;
    @Autowired
    private CompanyQueryService companyQueryService;
    @Autowired
    private XhyMemberMapper memberMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public HashMap<String, Object> batchTransferMember(Integer shId, Integer branchId, List<Long> memberIds,
                                                       List<Integer> jobIds, Integer transferType, List<Long> offerIds) {
        HashMap<String, Object> resultMap = new HashMap<>(4);

        if (CollUtil.isNotEmpty(offerIds)) {
            doBatchUpdateOffer(shId, branchId, offerIds, jobIds);
            resultMap.put("offerIds", offerIds);
            return resultMap;
        }

        if (CollUtil.isEmpty(memberIds)) {
            throw new ValidateException("会员信息有误！");
        }
        List<XhyMember> memberList = memberQueryService.getByIds(memberIds);
        if (memberList == null || memberList.isEmpty()) {
            throw new ValidateException("会员信息有误！");
        }
        List<XhyMember> personalMembers = memberList.stream().filter(e -> Objects.equals(e.getMemberType(), 1)).collect(Collectors.toList());
        List<XhyMember> companyMembers = memberList.stream().filter(e -> Objects.equals(e.getMemberType(), 2)).collect(Collectors.toList());
        checkPrimaryMember(shId, branchId, personalMembers);
        checkCompanyMembers(shId, branchId, companyMembers);
        if (transferType == 2) {
            doBatchChangeBranch(shId, memberList, branchId, jobIds);
            resultMap.put("memberIds", memberIds);
            return resultMap;
        }
        doBatchAddBranchJob(shId, memberList, branchId, jobIds);
        resultMap.put("memberIds", memberIds);
        return resultMap;
    }

    private void doBatchUpdateOffer(Integer shId, Integer branchId, List<Long> offerIds, List<Integer> jobIds) {
        List<XhyMemberOffer> offerList = memberOfferQueryService.getByIds(shId, offerIds);
        if (offerList == null || offerList.isEmpty()) {
            throw new ValidateException("任职信息有误！");
        }
        Map<Integer, String> branchMap = chamberBranchService.getBranchMap(shId, true);
        String branchName = branchMap.get(branchId);
        if (branchName == null) {
            throw new ValidateException("分支机构不存在！");
        }
        List<TKJob> jobList = jobService.findByIds(jobIds);
        if (jobList == null || jobList.isEmpty()) {
            throw new ValidateException("职务信息有误！");
        }
        Integer jobId = jobList.get(0).getId();
        String jobName = jobList.get(0).getJobName();
        Date now = new Date();
        offerList.forEach(e -> {
            e.setBranchId(branchId);
            e.setJobId(jobId);
            e.setUpdateTime(now);
        });
        memberOfferWriteService.batchUpdate(offerList);
        XhyGlobalFormConfig globalFormConfig = formService.getGlobalFormConfig(shId);
        List<Long> recordIds = offerList.stream().map(XhyMemberOffer::getId).collect(Collectors.toList());
        List<XhyFormAnswer> formAnswers = formService.getAnsByRecordIds(shId, globalFormConfig.getMemberPool(), recordIds);
        formAnswers.forEach(e -> {
            Map<String, List<FormAnswerItem>> answerMap = e.getAnswer();
            if (answerMap == null) {
                answerMap = new HashMap<>(4);
                e.setAnswer(answerMap);
            }
            answerMap.put(BRANCH_ID.getId().toString(), Collections.singletonList(new FormAnswerItem(branchName, branchId.toString())));
            answerMap.put(JOB_ID.getId().toString(), Collections.singletonList(new FormAnswerItem(jobName, jobId.toString())));
            e.setUpdateTime(now);
        });
        if (!formAnswers.isEmpty()) {
            formService.batchUpdateAnswer(formAnswers);
        }
    }

    private void doBatchAddBranchJob(Integer shId, List<XhyMember> memberList, Integer branchId, List<Integer> jobIds) {
        List<Long> existMemberIds = memberList.stream()
                .map(XhyMember::getId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        List<UserVo> existMemberUsers = memberUserService.getConcatUsers(shId, existMemberIds);
        Date now = new Date();
        Map<Long, List<UserVo>> memberIdUserMap = existMemberUsers.stream()
                .collect(Collectors.groupingBy(UserVo::getMemberId));

        Map<Long, Map<Integer, Long>> memberIdMapCommittee = memberCommitteeService.getCommitteesByMemberIds(existMemberIds);

        XhyGlobalFormConfig globalFormConfig = formService.getGlobalFormConfig(shId);
        List<XhyFormAnswer> memberIdMapFieldValues = formService.getAnsByRecordIds(shId, globalFormConfig.getMemberPool(), existMemberIds);
        Map<Long, XhyFormAnswer> answerMap = memberIdMapFieldValues.stream().collect(Collectors.toMap(XhyFormAnswer::getRecordId, e -> e));
        Map<Long, List<Integer>> memberIdMapTagList = tagService.getTagIdsBySubjectIds(shId, existMemberIds, 1);

        List<XhyMember> addMembers = Lists.newArrayList();
        List<XhyMemberUser> addMemberUsers = Lists.newArrayList();
        List<ZpMemberCommittee> addMemberCommittees = Lists.newArrayList();
        List<XhyFormAnswer> answers = Lists.newArrayList();
        List<XhyTagSubject> addMemberTagList = Lists.newArrayList();

        Map<Integer, String> branchMap = chamberBranchService.getBranchMap(shId, false);
        String branchName = branchMap.get(branchId);
        List<TKJob> jobList = jobService.findByIds(jobIds);

        for (XhyMember eachAddMember : memberList) {
            Long oldMemberId = eachAddMember.getId();
            List<UserVo> theMemberUsers = memberIdUserMap.getOrDefault(oldMemberId, new ArrayList<>(0));

            XhyMember addMember = new XhyMember();
            BeanUtils.copyProperties(eachAddMember, addMember);
            addMember.setId(SequenceUtils.getLongSequence());
            addMember.setBranchId(branchId);
            memberSortService.setMemberJob(addMember, jobList, branchMap);
            addMember.setCreateTime(now);
            addMember.setUpdateTime(now);

            addMembers.add(addMember);

            Long addMemberId = addMember.getId();

            for (UserVo eachMemberUser : theMemberUsers) {
                XhyMemberUser addMemberUser = new XhyMemberUser();
                BeanUtils.copyProperties(eachMemberUser, addMemberUser);
                addMemberUser.setId(SequenceUtils.getLongSequence());
                addMemberUser.setMemberId(addMemberId);
                addMemberUser.setUserId(eachMemberUser.getUserId());
                addMemberUser.setCreateTime(now);
                addMemberUser.setUpdateTime(now);
                addMemberUsers.add(addMemberUser);
            }

            Map<Integer, Long> theCommitteeMap = memberIdMapCommittee.getOrDefault(oldMemberId, null);
            if (theCommitteeMap != null) {
                for (Integer eachBranchId : theCommitteeMap.keySet()) {
                    ZpMemberCommittee addMemberCommittee = new ZpMemberCommittee();
                    addMemberCommittee.setId(SequenceUtils.getLongSequence());
                    addMemberCommittee.setShId(shId);
                    addMemberCommittee.setMemberId(addMemberId);
                    addMemberCommittee.setBranchId(eachBranchId);
                    addMemberCommittee.setCreateTime(now);
                    addMemberCommittee.setUpdateTime(now);
                    addMemberCommittee.setDeleted(false);
                    addMemberCommittees.add(addMemberCommittee);
                }
            }

            XhyFormAnswer theExtFieldValues = answerMap.get(oldMemberId);
            XhyFormAnswer addExtFieldValue = new XhyFormAnswer();
            BeanUtils.copyProperties(theExtFieldValues, addExtFieldValue);
            addExtFieldValue.setId(SequenceUtils.getLongSequence());
            addExtFieldValue.setRecordId(addMemberId);
            addExtFieldValue.getAnswers().forEach(e -> {
                if (BRANCH_ID.getFieldProperty().equals(e.getFieldProperty())) {
                    e.setAnswerItems(Collections.singletonList(new FormAnswerItem(branchName, branchId.toString())));
                }
                if (JOB_ID.getFieldProperty().equals(e.getFieldProperty())) {
                    e.setAnswerItems(jobList.stream().map(j -> new FormAnswerItem(j.getJobName(), j.getId().toString()))
                            .collect(Collectors.toList()));
                }
            });
            addExtFieldValue.setCreateTime(now);
            addExtFieldValue.setUpdateTime(now);
            addExtFieldValue.setAnswer(addExtFieldValue.assembleAnswerMap());
            answers.add(addExtFieldValue);

            List<Integer> theMemberTags = memberIdMapTagList.getOrDefault(oldMemberId, null);
            if (theMemberTags != null) {
                for (Integer tagId : theMemberTags) {
                    XhyTagSubject addMemberTag = new XhyTagSubject();
                    addMemberTag.setShId(shId);
                    addMemberTag.setSubjectId(addMemberId);
                    addMemberTag.setSubjectType(1);
                    addMemberTag.setId(SequenceUtils.getLongSequence());
                    addMemberTag.setTagId(tagId);
                    addMemberTag.setCreateTime(now);
                    addMemberTag.setUpdateTime(now);
                    addMemberTagList.add(addMemberTag);
                }
            }
        }

        memberWriteService.batchInsert(shId, addMembers);
        formService.batchInsertAnswer(answers);
        memberUserService.batchInsertMemberUser(addMemberUsers);
        memberSortService.dealMemberSort(addMembers, shId, branchId, 1);
        memberCommitteeService.batchInsert(addMemberCommittees);
        tagService.batchInsert(addMemberTagList);
        dealMemberLogin(shId, addMemberUsers);
    }

    private void doBatchChangeBranch(Integer shId, List<XhyMember> memberList, Integer branchId, List<Integer> jobIds) {
        Map<Integer, String> branchMap = chamberBranchService.getBranchMap(shId, true);
        String branchName = branchMap.get(branchId);
        List<TKJob> jobList = jobService.findByIds(jobIds);
        memberList.forEach(e -> {
            e.setBranchId(branchId);
            memberSortService.setMemberJob(e, jobList, branchMap);
        });
        memberWriteService.batchUpdateSelective(memberList);
        memberSortService.dealMemberSort(memberList, shId, branchId, 1);
        XhyGlobalFormConfig globalFormConfig = formService.getGlobalFormConfig(shId);
        List<Long> memberIds = memberList.stream().map(XhyMember::getId).collect(Collectors.toList());
        List<XhyFormAnswer> formAnswers = formService.getAnsByRecordIds(shId, globalFormConfig.getMemberPool(), memberIds);
        formAnswers.forEach(e -> {
            e.getAnswers().forEach(f -> {
                if (BRANCH_ID.getFieldProperty().equals(f.getFieldProperty())) {
                    f.setAnswerItems(Collections.singletonList(new FormAnswerItem(branchName, branchId.toString())));
                }
                if (JOB_ID.getFieldProperty().equals(f.getFieldProperty())) {
                    f.setAnswerItems(jobList.stream().map(j -> new FormAnswerItem(j.getJobName(), j.getId().toString()))
                            .collect(Collectors.toList()));
                }
            });
            e.setAnswer(e.assembleAnswerMap());
        });
        formService.batchUpsertAnswer(formAnswers, true);
    }

    private void checkPrimaryMember(Integer shId, Integer branchId, List<XhyMember> personalMembers) {
        if (personalMembers.isEmpty()) {
            return;
        }
        List<Long> personalMemberIds = personalMembers.stream()
                .map(XhyMember::getId)
                .distinct()
                .collect(Collectors.toList());
        List<XhyUser> personalMemberUsers = memberUserService.getByMemberIds(personalMemberIds, 1);
        if (personalMemberUsers.isEmpty()) {
            return;
        }
        List<Long> userIds = new ArrayList<>();
        for (XhyUser eachMemberUser : personalMemberUsers) {
            if (eachMemberUser.getId() == null) {
                continue;
            }
            if (userIds.contains(eachMemberUser.getId())) {
                throw new ValidateException("选择的个人会员中有重复的所属！请取消勾选重复的会员: " + eachMemberUser.getUsername());
            }
            userIds.add(eachMemberUser.getId());
        }

        List<XhyMember> existMembers = memberMapper.getExistPersonalMemberByUserIds(shId, userIds, branchId);
        if (existMembers.isEmpty()) {
            return;
        }

        Map<Long, XhyUser> userIdMap = personalMemberUsers
                .stream()
                .collect(Collectors.toMap(XhyUser::getId, e -> e, (a, b) -> a));

        for (XhyMember eachExistMember : existMembers) {
            XhyUser theUser = userIdMap.getOrDefault(eachExistMember.getUserId(), new XhyUser());
            throw new ValidateException(eachExistMember.getJobName() + " " + theUser.getUsername() + " 已存在！");
        }
    }

    private void checkCompanyMembers(Integer shId, Integer branchId, List<XhyMember> companyMembers) {
        if (companyMembers.isEmpty()) {
            return;
        }
        List<Long> companyIds = companyMembers.stream().map(XhyMember::getCompanyId).collect(Collectors.toList());
        List<XhyMember> existCompanyMembers = memberQueryService.getByCompanyIds(shId, branchId, companyIds);
        if (existCompanyMembers == null || existCompanyMembers.isEmpty()) {
            return;
        }

        Map<Long, XhyCompany> companyIdMapCompany = companyQueryService.getByIds(companyIds);
        for (XhyMember eachCompanyMember : existCompanyMembers) {
            XhyCompany company = companyIdMapCompany.getOrDefault(eachCompanyMember.getCompanyId(), new XhyCompany());
            throw new ValidateException(eachCompanyMember.getJobName() + " " + company.getCompanyName() + " 已存在！");
        }
    }

    private void dealMemberLogin(Integer shId, List<XhyMemberUser> memberUsers) {
        Map<Long, Long> userMemberMap = memberUsers.stream().collect(Collectors.toMap(XhyMemberUser::getUserId,
                XhyMemberUser::getMemberId, (a, b) -> a));
        Map<Long, ZpLogin> loginMap = loginService.getByUserIds(shId, new ArrayList<>(userMemberMap.keySet()));
        loginMap.forEach((key, value) -> {
            if (value.getMemberId() == 0) {
                value.setMemberId(userMemberMap.get(key));
            }
        });
        loginService.batchUpdate(new ArrayList<>(loginMap.values()));
    }
}
