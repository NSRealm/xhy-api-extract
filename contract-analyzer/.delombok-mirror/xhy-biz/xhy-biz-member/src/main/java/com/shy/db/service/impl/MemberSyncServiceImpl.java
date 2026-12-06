package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.dto.SingleFieldAnswer;
import com.shy.common.enums.SubjectEnum;
import com.shy.common.event.MemberModifyEvent;
import com.shy.common.util.RegionCache;
import com.shy.common.util.TencentGeoUtil;
import com.shy.common.vo.MemberListItem;
import com.shy.common.vo.UserVo;
import com.shy.db.entity.*;
import com.shy.db.service.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

import static com.shy.common.enums.StaticFieldPool.MEMBER_REGION_CODE;

@Service
public class MemberSyncServiceImpl implements MemberSyncService {

    @Autowired
    private MemberWriteService memberWriteService;
    @Autowired
    private MemberQueryService memberQueryService;
    @Autowired
    private MemberUserService memberUserService;
    @Autowired
    private CompanyService companyService;
    @Autowired
    private FormService formService;
    @Autowired
    private MemberFormService memberFormService;

    @Override
    public void onMemberModify(MemberModifyEvent event) {
        if (event.getMemberId() != null) {
            XhyMember member = new XhyMember();
            member.setId(event.getMemberId());
            member.setHasSync(false);
            memberWriteService.updateById(member);
        } else if (CollUtil.isNotEmpty(event.getMemberIds())) {
            List<XhyMember> members = event.getMemberIds().stream().map(id -> {
                XhyMember member = new XhyMember();
                member.setId(id);
                member.setHasSync(false);
                return member;
            }).collect(Collectors.toList());
            memberWriteService.batchUpdateSelective(members);
        } else if (CollUtil.isNotEmpty(event.getCompanyIds())) {
            Map<Long, List<XhyMember>> memberMap = memberQueryService.getByCompanyIds(event.getShId(), event.getCompanyIds());
            markHasSyncNotSynced(memberMap);
        } else if (CollUtil.isNotEmpty(event.getUserIds())) {
            Map<Long, List<XhyMember>> memberMap = memberUserService.getMemberInfoByUserIds(event.getUserIds());
            markHasSyncNotSynced(memberMap);
        } else if (event.getAnswer() != null) {
            SingleFieldAnswer answer = event.getAnswer();
            XhyFormField rootField = formService.getRootField(answer.getFieldId());
            XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(rootField.getShId());
            SubjectEnum subjectEnum = formConfig.poolType(rootField.getFormId(), false);
            if (subjectEnum == null || subjectEnum == SubjectEnum.EXPERT_FIELD_FORM) {
                return;
            }
            if (subjectEnum == SubjectEnum.MEMBER_FIELD_FORM) {
                XhyMember member = new XhyMember();
                member.setId(answer.getRecordId());
                member.setHasSync(false);
                memberWriteService.updateById(member);
            }
            if (subjectEnum == SubjectEnum.PERSON_FIELD_FORM) {
                List<XhyMember> memberList = memberUserService.getMemberInfoByUserId(answer.getRecordId(), null);
                markHasSyncNotSynced(memberList);
            }
            if (subjectEnum == SubjectEnum.COMPANY_FIELD_FORM) {
                List<XhyMember> memberList = memberQueryService.getByCompanyId(rootField.getShId(), answer.getRecordId());
                markHasSyncNotSynced(memberList);
            }
        }
    }

    private void markHasSyncNotSynced(List<XhyMember> memberList) {
        if (CollUtil.isEmpty(memberList)) {
            return;
        }
        List<XhyMember> members = memberList.stream().map(e -> {
            XhyMember member = new XhyMember();
            member.setId(e.getId());
            member.setHasSync(false);
            return member;
        }).collect(Collectors.toList());
        memberWriteService.batchUpdateSelective(members);
    }

    private void markHasSyncNotSynced(Map<Long, List<XhyMember>> memberMap) {
        List<XhyMember> memberList = memberMap.values().stream().flatMap(Collection::stream).map(e -> {
            XhyMember member = new XhyMember();
            member.setId(e.getId());
            member.setHasSync(false);
            return member;
        }).collect(Collectors.toList());
        memberWriteService.batchUpdateSelective(memberList);
    }

    @Override
    @Async("heavyTaskExecutor")
    public void batchGenerateMemberRegion(Integer shId, List<XhyMember> members) {
        List<Long> companyIds = members.stream().map(XhyMember::getCompanyId).collect(Collectors.toList());
        Map<Long, XhyCompany> companyMap = companyService.getByIds(companyIds);
        List<XhyMember> memberList = new ArrayList<>();
        for (XhyMember member : members) {
            XhyCompany company = companyMap.get(member.getCompanyId());
            if (company == null || StringUtils.isBlank(company.getWorkPlace())) {
                continue;
            }
            String[] geoInfo = TencentGeoUtil.getGeoCodeByAddress(company.getWorkPlace());
            if (StringUtils.isNotBlank(geoInfo[2])) {
                XhyMember update = new XhyMember();
                update.setId(member.getId());
                update.setMemberRegionCode(geoInfo[2]);
                memberList.add(update);
            }
        }
        if (memberList.isEmpty()) {
            return;
        }
        memberWriteService.batchUpdateSelective(memberList);
        Map<Long, String> map = memberList.stream().collect(Collectors.toMap(XhyMember::getId, XhyMember::getMemberRegionCode));
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        List<XhyFormAnswer> formAnswers = formService.getAnsByRecordIds(shId, formConfig.getMemberPool(), new ArrayList<>(map.keySet()));
        formAnswers.forEach(e -> {
            String regionCode = map.get(e.getRecordId());
            if (regionCode != null) {
                List<FormAnswerItem> answerItems = Collections.singletonList(new FormAnswerItem(RegionCache.getFullRegionName(regionCode), regionCode));
                e.getAnswer().put(MEMBER_REGION_CODE.getId().toString(), answerItems);
            }
        });
        formService.batchUpdateAnswer(formAnswers);
    }

    @Override
    public void batchGenerateMemberRegion(Integer shId) {
        List<XhyMember> members = memberQueryService.listCompanyMembers(shId);
        if (CollUtil.isEmpty(members)) {
            return;
        }
        batchGenerateMemberRegion(shId, members);
    }

    @Override
    public List<MemberListItem> findNeedSyncEs(Integer shId, Integer memberType) {
        List<XhyMember> members = memberQueryService.listNeedEsSync(shId, memberType, 100);
        if (CollUtil.isEmpty(members)) {
            return Collections.emptyList();
        }
        List<Long> memberIds = members.stream().map(XhyMember::getId).collect(Collectors.toList());
        List<UserVo> userList = memberUserService.getConcatUsers(shId, memberIds);
        Map<Long, List<UserVo>> memberUserMap = userList.stream().collect(Collectors.groupingBy(UserVo::getMemberId));

        List<MemberListItem> itemList = members.stream().map(e -> {
            List<UserVo> users = memberUserMap.getOrDefault(e.getId(), new ArrayList<>(0));
            MemberListItem item = new MemberListItem();
            item.setMemberId(e.getId());
            item.setCompanyId(e.getCompanyId());
            item.setDeleted(e.getDeleted());
            item.setUserId(e.getUserId());
            List<Long> contactIds = users.stream().map(UserVo::getUserId).collect(Collectors.toList());
            item.setContactIds(contactIds);
            return item;
        }).collect(Collectors.toList());
        memberFormService.fillMemberListFieldAnswers(shId, itemList, memberType, false);
        return itemList;
    }

    @Override
    public void markEsSynced(Integer shId, List<Long> memberIds) {
        memberWriteService.markEsSynced(shId, memberIds);
    }
}
