package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.dto.bizForm.MemberFormDto;
import com.shy.common.event.MemberModifyEvent;
import cn.hutool.extra.spring.SpringUtil;
import com.shy.db.entity.*;
import com.shy.db.service.*;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class MemberDepartOrchestrationSupport implements MemberDepartOrchestrationHandler {

    @Autowired
    private JobService jobService;
    @Autowired
    private ChamberSessionService chamberSessionService;
    @Autowired
    private UserDepartService userDepartService;
    @Autowired
    private UserArchivesService userArchivesService;
    @Autowired
    private MemberCertService memberCertService;
    @Autowired
    private MemberQueryService memberQueryService;
    @Autowired
    private MemberOfferService memberOfferService;
    @Autowired
    private FormService formService;
    @Autowired
    private MemberGuideService memberGuideService;
    @Autowired
    private UserIndustryService userIndustryService;
    @Autowired
    private LoginWriteService loginWriteService;

    @Override
    public TKJob findJobById(Integer jobId) {
        return jobService.findById(jobId);
    }

    @Override
    public Map<Integer, TKJob> findJobsByIds(List<Integer> jobIds) {
        return jobService.findByIds(jobIds).stream()
                .collect(Collectors.toMap(TKJob::getId, e -> e, (o1, o2) -> o1));
    }

    @Override
    public void addSessionMemberOnDepart(XhyUser primary, XhyMember member, TKJob job, String note) {
        chamberSessionService.addMembers(primary, member, job, note, null);
    }

    @Override
    public void insertDepartRecord(TkUserDepart departUser) {
        userDepartService.insert(departUser);
    }

    @Override
    public void invalidateMemberCert(Integer shId, Long mcId) {
        memberCertService.batchInvalidMemberCert(shId, Collections.singletonList(mcId), true);
    }

    @Override
    public List<Long> collectMcIdsForDepart(Integer shId, List<Long> memberIds) {
        if (CollUtil.isEmpty(memberIds)) {
            return Collections.emptyList();
        }
        List<Long> mcIds = new ArrayList<>();
        List<XhyMember> members = memberQueryService.getByIds(memberIds);
        // 1) 会员证 mcId
        members.stream().map(XhyMember::getMcId).filter(Objects::nonNull).filter(id -> id > 0).forEach(mcIds::add);
        // 2) 任职证 mcId（仅在任）
        for (Long memberId : memberIds) {
            List<XhyMemberOffer> offers = memberOfferService.getByMemberId(shId, memberId);
            offers.stream().map(XhyMemberOffer::getMcId).filter(Objects::nonNull).filter(id -> id > 0).forEach(mcIds::add);
        }
        return mcIds.stream().distinct().collect(Collectors.toList());
    }

    @Override
    public List<XhyMemberOffer> formalDepartByMemberIds(Integer shId, List<Long> memberIds,
                                                         Date departTime, String note, String attachment) {
        return memberOfferService.batchDepartByMemberIds(shId, memberIds, departTime, note, attachment);
    }

    @Override
    public void deleteDefaultBoundCerts(Integer shId, List<Long> boundMcIds) {
        memberCertService.deleteDefaultBoundCerts(shId, boundMcIds);
    }

    @Override
    public void batchAddSessionOnDepart(List<TkUserDepart> departUserList, Map<Long, XhyMember> memberMap,
                                        Map<Long, XhyUser> userMap, Map<Integer, TKJob> jobMap,
                                        Map<Long, String> noteMap) {
        chamberSessionService.batchAddSession(departUserList, memberMap, userMap, jobMap, noteMap, null);
    }

    @Override
    public void batchInsertDepartRecords(List<TkUserDepart> departUserList) {
        userDepartService.batchInsert(departUserList);
    }

    @Override
    public void addArchivesOnDepart(Integer shId, Long memberId) {
        userArchivesService.addArchivesWhenDepart(shId, memberId);
    }

    @Override
    public void batchAddArchivesOnDepart(List<TkUserDepart> departUserList) {
        userArchivesService.batchAddArchivesWhenDepart(departUserList);
    }

    @Override
    public void cleanLoginForUsers(List<Long> userIds, Long memberId) {
        loginWriteService.cleanMemberIdByUserIds(userIds, memberId);
    }

    @Override
    public void publishMemberModifyBatch(List<Long> memberIds) {
        SpringUtil.publishEvent(MemberModifyEvent.builder().memberIds(memberIds).build());
    }

    @Override
    public TkUserDepart getDepartDetail(Integer shId, Integer departId) {
        return userDepartService.getDetailById(shId, departId);
    }

    @Override
    public void ensureMemberFormOnRecover(Integer shId, XhyMember member) {
        Long memberId = member.getId();
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        XhyFormAnswer memberAns = formService.getAnsByRecordIdLimitOne(shId, formConfig.getMemberPool(), memberId);
        if (memberAns != null) {
            return;
        }
        MemberFormDto memberFormDto = new MemberFormDto();
        BeanUtils.copyProperties(member, memberFormDto);
        Map<String, List<FormAnswerItem>> answerMap = memberFormDto.assembleAnswerMap();
        memberAns = new XhyFormAnswer();
        memberAns.setFormId(formConfig.getMemberPool());
        memberAns.setRecordId(memberId);
        memberAns.setAnswer(answerMap);
        memberAns.setShId(shId);
        formService.simpleSaveAnswers(memberAns);
    }

    @Override
    public void removeSessionMemberOnRecover(Integer shId, Long memberId) {
        ZpChamberSessionSetting session = chamberSessionService.getSessionByTime(shId, new Date());
        if (session != null) {
            chamberSessionService.deleteMemberByLogical(memberId, shId, session.getSessionNum());
        }
    }

    @Override
    public void markDepartRecordDeleted(TkUserDepart depart) {
        depart.setDeleted(1);
        userDepartService.update(depart);
    }

    @Override
    public void recoverMemberGuide(Integer shId, Long memberId) {
        memberGuideService.recoverByMemberId(shId, memberId);
    }

    @Override
    public void recoverUserIndustry(Integer shId, Long companyId) {
        userIndustryService.recoverByMemberId(shId, companyId);
    }
}
