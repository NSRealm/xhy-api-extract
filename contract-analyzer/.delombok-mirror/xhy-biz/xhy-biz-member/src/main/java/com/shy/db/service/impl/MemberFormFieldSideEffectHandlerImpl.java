package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.util.PhoneUtil;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.dto.SingleFieldAnswer;
import com.shy.common.enums.SubjectEnum;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.FormAnswerUtils;
import com.shy.db.entity.XhyCompany;
import com.shy.db.entity.XhyFormField;
import com.shy.db.entity.XhyGlobalFormConfig;
import com.shy.db.entity.XhyMember;
import com.shy.db.service.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import static com.shy.common.enums.StaticFieldPool.*;

@Service
public class MemberFormFieldSideEffectHandlerImpl implements MemberFormFieldSideEffectHandler {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(MemberFormFieldSideEffectHandlerImpl.class);
    @Autowired
    private MemberQueryService memberQueryService;
    @Autowired
    private MemberOfferWriteService memberOfferWriteService;
    @Autowired
    private MemberSortService memberSortService;
    @Autowired
    private UserIndustryService userIndustryService;
    @Autowired
    private CompanyWriteService companyWriteService;
    @Autowired
    private MemberCommitteeService memberCommitteeService;
    // 会员行写/编号占用校验走 mapper-only 写支撑（#4049 断环：不再注入 MemberWriteService）
    @Autowired
    private MemberRowWriteSupport memberRowWriteSupport;
    @Autowired
    private UserService userService;
    @Autowired
    private FormService formService;
    @Autowired
    private CompanyQueryService companyQueryService;
    @Autowired
    private CompanyService companyService;
    @Autowired
    private OfferNoGenerateService offerNoGenerateService;

    @Override
    public void onBeforeUpdateSingleField(SingleFieldAnswer fieldAnswer, XhyFormField formField, boolean isUserEdit) {
        List<FormAnswerItem> answers = fieldAnswer.getAnswers();
        if (formField.getFieldProperty().equals(JOB_ID.getFieldProperty())) {
            List<Integer> jobIds = answers.stream().map(e -> Integer.parseInt(e.getBizValue())).collect(Collectors.toList());
            XhyMember member = memberQueryService.getMemberById(fieldAnswer.getRecordId());
            if (member == null || member.getDeleted()) {
                memberOfferWriteService.updateJob(fieldAnswer.getRecordId(), jobIds.get(0));
            } else {
                List<Integer> oldJobIds = Stream.of(member.getJob2(), member.getJob3(), member.getJobId()).filter(e -> e != null && e > 0).sorted(Integer::compareTo).collect(Collectors.toList());
                if (!CollUtil.isEqualList(jobIds, oldJobIds)) {
                    memberSortService.setMemberSort(member, jobIds, member.getJobId());
                }
            }
        } else if (formField.getFieldProperty().equals(INDUSTRY_IDS.getFieldProperty())) {
            List<Integer> industryIds = answers.stream().map(e -> Integer.parseInt(e.getBizValue())).collect(Collectors.toList());
            userIndustryService.updateOrInsertUserIndustry(formField.getShId(), industryIds, fieldAnswer.getRecordId());
        } else if (formField.getFieldProperty().equals(WORK_PLACE.getFieldProperty())) {
            String workPlace = CollUtil.isNotEmpty(answers) ? answers.get(0).getAnswer() : "";
            companyWriteService.updateWorkPlace(fieldAnswer.getRecordId(), workPlace);
        } else if (formField.getFieldProperty().equals(COMMITTEES.getFieldProperty())) {
            XhyMember committeeMember = memberQueryService.getMemberById(fieldAnswer.getRecordId());
            if (committeeMember == null || Boolean.TRUE.equals(committeeMember.getDeleted())) {
                log.warn("committees 副作用跳过：recordId 不是未删除会员, shId={}, recordId={}", formField.getShId(), fieldAnswer.getRecordId());
            } else {
                List<Integer> committees = answers.stream().map(e -> Integer.parseInt(e.getBizValue())).collect(Collectors.toList());
                updateOrInsertMemberCommittees(formField.getShId(), fieldAnswer.getRecordId(), committees);
            }
        } else if (formField.getFieldProperty().equals(MEMBER_NO.getFieldProperty())) {
            String memberNo = FormAnswerUtils.getAnswer(fieldAnswer.getAnswers());
            XhyMember member = memberQueryService.getMemberById(fieldAnswer.getRecordId());
            if (member == null || Boolean.TRUE.equals(member.getDeleted())) {
                // recordId 不是会员 → 是任职（任职编号与会员编号共用同一个字段池字段，任职的 recordId 是 offerId）
                // 行内改任职编号时同样要同步任职表列：编号是证书编号的来源，只改答案会出现"页面没值、证书还有旧编号"
                // 清空编号（answers 为空）时把列一并置空，否则旧编号永远清理不掉
                offerNoGenerateService.judgeOfferNo(formField.getShId(), memberNo, fieldAnswer.getRecordId());
                memberOfferWriteService.updateMemberNo(formField.getShId(), fieldAnswer.getRecordId(), memberNo);
                return;
            }
            memberRowWriteSupport.judgeMemberNoWithMemberId(formField.getShId(), memberNo, fieldAnswer.getRecordId(), member.getBranchId());
            // 行内修改会员编号时同步表列，避免"列表看得见、按编号搜不到"
            XhyMember update = new XhyMember();
            update.setId(fieldAnswer.getRecordId());
            update.setMemberNo(memberNo);
            memberRowWriteSupport.updateById(update);
        } else if (formField.getFieldProperty().equals(MOBILE.getFieldProperty())) {
            String mobile = answers.get(0).getAnswer();
            AssertUtils.error(!PhoneUtil.isPhone(mobile), "手机号码格式错误，仅支持大陆及港澳台！");
            userService.checkMobileWithId(formField.getShId(), mobile, fieldAnswer.getRecordId());
        } else if (formField.getFieldProperty().equals(COMPANY_NAME.getFieldProperty())) {
            XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(formField.getShId());
            SubjectEnum subjectEnum = formConfig.poolType(formField.getFormId(), true);
            String companyName = answers.isEmpty() ? "" : answers.get(0).getAnswer();
            if (subjectEnum == SubjectEnum.PERSON_FIELD_FORM) {
                userService.bindingCompany(formField.getShId(), fieldAnswer.getRecordId(), companyName, !isUserEdit);
            } else {
                AssertUtils.error(StringUtils.isBlank(companyName), "单位名称不能为空！");
                XhyCompany exist = companyQueryService.getExistByCompanyName(formField.getShId(), companyName);
                if (exist != null && !exist.getId().equals(fieldAnswer.getRecordId())) {
                    throw new ValidateException("单位名称已存在！");
                }
                XhyCompany company = new XhyCompany();
                company.setId(fieldAnswer.getRecordId());
                company.setCompanyName(companyName);
                companyService.update(company);
            }
        }
    }

    private void updateOrInsertMemberCommittees(Integer shId, Long memberId, List<Integer> committees) {
        // bug 8166：改差量同步 —— 未变化的关注行不动（保留首次关注时间），只对真实新增/移除写关注日志
        // bug 8295：会员资料保存按会员等级上限校验「新增」；入会创建走 MemberWriteOrchestrationSupport，不受此限
        memberCommitteeService.updateMemberCommitteesWithLimit(shId, memberId, committees);
    }
}
