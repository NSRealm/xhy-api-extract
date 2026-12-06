package com.shy.db.service.impl;

import com.shy.common.bo.BizFormRecordIdComposite;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.FormPageBo;
import com.shy.common.dto.MemberFormInfo;
import com.shy.common.dto.UserIdentityDto;
import com.shy.common.enums.SubjectEnum;
import com.shy.common.util.AssertUtils;
import com.shy.common.vo.MemberListItem;
import com.shy.db.bo.JobNameFormatUtil;
import com.shy.db.entity.XhyGlobalConfig;
import com.shy.db.entity.XhyGlobalFormConfig;
import com.shy.db.entity.XhyMember;
import com.shy.db.entity.XhyMemberOffer;
import com.shy.db.entity.XhyUser;
import com.shy.db.service.UserQueryService;
import com.shy.db.service.ChamberConfigService;
import com.shy.db.service.FormService;
import com.shy.db.service.MemberBranchQueryService;
import com.shy.db.service.MemberFormInfoComposeHandler;
import com.shy.db.service.MemberFormInfoService;
import com.shy.db.service.MemberFormService;
import com.shy.db.service.MemberOfferQueryService;
import com.shy.db.service.MemberQueryService;
import com.shy.db.service.PractitionerQueryService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Service
public class MemberFormInfoServiceImpl implements MemberFormInfoService {

    @Autowired
    private MemberQueryService memberQueryService;
    @Autowired
    private UserQueryService userQueryService;
    @Autowired
    private MemberFormService memberFormService;
    @Autowired
    private ChamberConfigService chamberConfigService;
    @Autowired
    private PractitionerQueryService practitionerQueryService;
    @Autowired
    private MemberOfferQueryService memberOfferQueryService;
    @Autowired
    private FormService formService;
    @Autowired
    private MemberBranchQueryService memberBranchQueryService;

    @Override
    public MemberFormInfo buildMemberFormInfo(Integer shId, Long memberId, MemberFormInfoComposeHandler composeHandler) {
        XhyMember member = memberQueryService.getMemberById(memberId);
        AssertUtils.error(member == null, "会员不存在");
        XhyUser user = userQueryService.getById(member.getUserId());
        AssertUtils.error(user == null, "未找到代表人/个人信息");

        MemberFormInfo memberFormInfo = new MemberFormInfo();
        BeanUtils.copyProperties(member, memberFormInfo);
        memberFormInfo.setMemberId(memberId);
        memberFormInfo.setUserId(user.getId());
        memberFormInfo.setFee(member.getCustomFee());
        memberFormInfo.setIsLunarCalendar(user.getIsLunarCalendar());

        if (member.getMemberType() == 2) {
            memberFormInfo.setPractitionerList(
                    practitionerQueryService.getPractitionerInfoBySubjectId(shId, member.getCompanyId(), 2));
        } else {
            memberFormInfo.setOfferInfos(buildOfferInfos(shId, memberId));
            memberFormInfo.setPractitionerList(
                    practitionerQueryService.getPractitionerInfoBySubjectId(shId, user.getId(), 1));
        }

        if (composeHandler != null) {
            memberFormInfo.setIndentityList(composeHandler.resolveIdentities(member, user));
        }

        if (memberFormInfo.getMcId() == null || memberFormInfo.getMcId() == 0) {
            XhyGlobalConfig globalConfig = chamberConfigService.getGlobalConfig(shId);
            memberFormInfo.setCertId(member.getMemberType() == 1
                    ? globalConfig.getDefaultPersonalCert()
                    : globalConfig.getDefaultCompanyCert());
        }

        memberFormService.attachMemberBizFormPages(shId, memberId, member, user, memberFormInfo);
        return memberFormInfo;
    }

    @Override
    public MemberFormInfo buildOfferFormInfo(Integer shId, Long offerId) {
        XhyMemberOffer offer = memberOfferQueryService.getById(offerId);
        AssertUtils.error(offer == null, "任职不存在");
        XhyUser user = userQueryService.getById(offer.getUserId());
        AssertUtils.error(user == null, "未找到个人信息");

        MemberFormInfo memberFormInfo = new MemberFormInfo();
        BeanUtils.copyProperties(offer, memberFormInfo);
        memberFormInfo.setOfferId(offerId);
        memberFormInfo.setUserId(user.getId());
        memberFormInfo.setIsLunarCalendar(user.getIsLunarCalendar());

        if (memberFormInfo.getMcId() == null || memberFormInfo.getMcId() == 0) {
            XhyGlobalConfig globalConfig = chamberConfigService.getGlobalConfig(shId);
            memberFormInfo.setCertId(globalConfig.getDefaultOfferCert());
        }
        XhyMember linkMember = memberQueryService.getMemberById(offer.getMemberId());
        memberFormInfo.setOfferSource(offerSourceOfMember(linkMember));
        if (linkMember != null) {
            if (linkMember.getMemberType() != null) {
                memberFormInfo.setMemberType(linkMember.getMemberType());
            }
            UserIdentityDto identityDto = new UserIdentityDto();
            identityDto.setSubjectId(linkMember.getId());
            identityDto.setIdentityType(1);
            identityDto.setIdentity(JobNameFormatUtil.reviseJobName(linkMember.getJobName(), linkMember.getShowType()));
            identityDto.setBranchId(linkMember.getBranchId());
            memberFormInfo.setIndentityList(Collections.singletonList(identityDto));
        }

        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        BizFormRecordIdComposite composite = BizFormRecordIdComposite.builder()
                .shId(shId)
                .userId(user.getId())
                .memberId(offerId)
                .recordId(offerId)
                .formId(formConfig.getOfferForm())
                .build();
        memberFormInfo.setFormPages(formService.getBizFormAnswers(composite));
        return memberFormInfo;
    }

    /** 任职列表，展示名与个人列表身份列一致：分支名+职务 */
    private List<MemberListItem> buildOfferInfos(Integer shId, Long memberId) {
        List<MemberListItem> offerInfos = memberQueryService.getMemberOffers(shId, memberId);
        JobNameFormatUtil.fillOfferInfoWithBranch(offerInfos, memberBranchQueryService.getBranchMap(shId, true));
        return offerInfos;
    }

    private static String offerSourceOfMember(XhyMember member) {
        if (member == null || member.getMemberType() == null) {
            return "非会员";
        }
        if (Objects.equals(member.getMemberType(), 1)) {
            return "个人会员";
        }
        return "单位会员";
    }

    @Override
    public int checkNeedImprove(MemberFormInfo memberFormInfo) {
        if (memberFormInfo == null || memberFormInfo.getFormPages() == null) {
            return 0;
        }
        int result = 0;
        for (FormPageBo pageFieldBo : memberFormInfo.getFormPages()) {
            if (pageFieldBo.getFlag() == null
                    || Objects.equals(pageFieldBo.getFlag(), SubjectEnum.CONTACT_FIELD_FORM.getSubjectType())) {
                continue;
            }
            FormFieldBo improveField = pageFieldBo.getPageFieldAnswers().stream()
                    .flatMap(e -> e.getFields().stream())
                    .filter(e -> e.getOnShow() == 1 && e.getRequired() && StringUtils.isBlank(e.getAnswer()))
                    .findAny().orElse(null);
            if (improveField == null) {
                continue;
            }
            if (pageFieldBo.getFlag() == SubjectEnum.MEMBER_FIELD_FORM.getSubjectType()) {
                result = result | 1;
            }
            if (pageFieldBo.getFlag() == SubjectEnum.PERSON_FIELD_FORM.getSubjectType()) {
                result = result | 2;
            }
            if (pageFieldBo.getFlag() == SubjectEnum.COMPANY_FIELD_FORM.getSubjectType()) {
                result = result | 4;
            }
        }
        return result;
    }
}
