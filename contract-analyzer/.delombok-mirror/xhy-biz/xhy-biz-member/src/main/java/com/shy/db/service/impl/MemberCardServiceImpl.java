package com.shy.db.service.impl;

import cn.hutool.core.comparator.VersionComparator;
import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.RegionCache;
import com.shy.common.util.WxQrCodeUtil;
import com.shy.common.vo.MemberListItem;
import com.shy.db.bo.JobNameFormatUtil;
import com.shy.db.dao.TkChamberMapper;
import com.shy.db.entity.*;
import com.shy.db.enums.MemberTypeEnum;
import com.shy.db.service.*;
import com.shy.db.vo.CompanyMemberCardInfoVo;
import com.shy.db.vo.MemberCardInfoVo;
import com.shy.db.vo.PersonalMemberCardInfoVo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class MemberCardServiceImpl implements MemberCardService {

    @Autowired
    private MemberQueryService memberQueryService;
    @Autowired
    private UserApplyQueryService userApplyQueryService;
    @Autowired
    private CompanyQueryService companyQueryService;
    @Autowired
    private MemberUserService memberUserService;
    @Autowired
    private UserService userService;
    @Autowired
    private ChamberBranchService chamberBranchService;
    @Autowired
    private TkChamberMapper chamberMapper;
    @Autowired
    private MemberOfferQueryService memberOfferQueryService;
    @Autowired
    private MemberCertService memberCertService;
    @Autowired
    private CertTemplateService certTemplateService;
    @Autowired
    private WxQrCodeUtil wxQrCodeUtil;

    @Override
    public MemberCardInfoVo getMemberCardInfo(Integer shId, Long memberId) {
        XhyMember theMember = memberQueryService.getMemberById(memberId);
        if (theMember == null || !Objects.equals(shId, theMember.getShId())) {
            throw new ValidateException("未查询到会员信息！");
        }

        MemberCardInfoVo memberCardInfo = null;
        switch (theMember.getMemberType()) {
            case 1:
                memberCardInfo = getPersonalMemberCardInfo(theMember);
                break;
            case 2:
                memberCardInfo = getCompanyMemberCardInfo(theMember);
                break;
        }

        copyAndSetMemberInfo(theMember, memberCardInfo);
        setMemberApplyInfo(shId, memberId, memberCardInfo);
        memberCardInfo.setJobName(JobNameFormatUtil.reviseJobName(memberCardInfo.getJobName(), theMember.getShowType()));
        //单位会员不再显示任职标签
        if(MemberTypeEnum.PERSONAL.getMemberType() == theMember.getMemberType()){
            List<MemberListItem> offerInfos = memberQueryService.getMemberOffers(shId, memberId);
            JobNameFormatUtil.fillOfferInfoWithBranch(offerInfos, chamberBranchService.getBranchMap(shId, true));
            memberCardInfo.setOfferInfos(offerInfos);
        }
        return memberCardInfo;
    }

    @Override
    public String genUserCardInfoQrCode(Integer shId, Long memberId, Integer cardType) {
        XhyMember member = memberQueryService.getMemberById(memberId);
        if (member == null) {
            throw new ValidateException("会员信息有误！");
        }
        return genMemberCardQrCode(shId, member.getUserId(), member.getCompanyId(), member.getMemberType());
    }

    @Override
    public String genMemberCardQrCode(Integer shId, Long userId, Long companyId, Integer cardType) {
        TkChamber chamber = chamberMapper.getSecretWithMinaVersion(shId);
        if (chamber == null || Objects.equals(chamber.getDeleted(), 1)) {
            throw new ValidateException("协会信息有误！");
        }
        return genCardQrCode(shId, chamber, userId, companyId, cardType);
    }

    @Override
    public String genUserCardInfoQrCodeByOffer(Integer shId, Long offerId) {
        TkChamber chamber = chamberMapper.getSecretWithMinaVersion(shId);
        if (chamber == null || Objects.equals(chamber.getDeleted(), 1)) {
            throw new ValidateException("协会信息有误！");
        }
        XhyMemberOffer offer = memberOfferQueryService.getById(offerId);
        if (offer == null || !Objects.equals(offer.getShId(), shId) || Boolean.TRUE.equals(offer.getDeleted())) {
            throw new ValidateException("任职信息有误！");
        }
        XhyUser user = userService.getById(offer.getUserId());
        if (user == null) {
            throw new ValidateException("用户信息有误！");
        }
        Long userId = user.getId();
        int type = 1;
        Long companyId = user.getCompanyId() != null ? user.getCompanyId() : 0L;
        if (offer.getMemberId() != null && offer.getMemberId() > 0) {
            XhyMember linkMember = memberQueryService.getMemberById(offer.getMemberId());
            if (linkMember != null && Objects.equals(linkMember.getMemberType(), MemberTypeEnum.COMPANY.getMemberType())) {
                type = 2;
                if (linkMember.getCompanyId() != null && linkMember.getCompanyId() > 0) {
                    companyId = linkMember.getCompanyId();
                }
            }
        }
        return genCardQrCode(shId, chamber, userId, companyId, type);
    }

    @Override
    public String genUserCardInfoQrCode(Integer shId, Long memberCertId) {
        ZpMemberCert memberCert = memberCertService.getMemberCertByMcId(memberCertId);
        if (memberCert == null) {
            throw new ValidateException("未找到证书！");
        }
        ZpCert cert = certTemplateService.getCertById(memberCert.getCertId());
        int cardType = cert.getType() == 1 ? 2 : 1;
        return genMemberCardQrCode(shId, memberCert.getUserId(), memberCert.getCompanyId(), cardType);
    }

    private void copyAndSetMemberInfo(XhyMember member, MemberCardInfoVo memberCardInfo) {
        if (member == null || memberCardInfo == null) {
            return;
        }
        if (member.getUserId() == null) {
            member.setUserId(memberCardInfo.getUserId());
        }
        BeanUtils.copyProperties(member, memberCardInfo);
        Date payedTo = member.getPayedTo();
        memberCardInfo.setMemberArrears(payedTo == null || payedTo.before(new Date()));
        Map<Integer, String> branchMap = chamberBranchService.getBranchMap(member.getShId(), true);
        memberCardInfo.setBranchName(branchMap.get(memberCardInfo.getBranchId()));
        memberCardInfo.setRegionCode(member.getMemberRegionCode());
        if (CommonUtil.isNotBlank(memberCardInfo.getRegionCode())) {
            memberCardInfo.setRegionCodeShow(RegionCache.getFullRegionName(memberCardInfo.getRegionCode()));
        }
    }

    private void setMemberApplyInfo(Integer shId, Long memberId, MemberCardInfoVo memberCardInfo) {
        if (memberCardInfo == null) {
            return;
        }
        XhyMemberApply memberApply = userApplyQueryService.getPassedJoinApplyByMemberId(shId, memberId);
        if (memberApply == null) {
            return;
        }

        memberCardInfo.setMemberApplyId(memberApply.getId());
        Long shareUserId = memberApply.getShareUser();
        if (shareUserId == null || shareUserId <= 0) {
            return;
        }
        memberCardInfo.setShareUser(shareUserId);
        XhyUser shareUser = userService.getById(shareUserId);
        if (shareUser != null && Objects.equals(shId, shareUser.getShId())) {
            memberCardInfo.setShareUsername(shareUser.getUsername());
        }
    }

    private MemberCardInfoVo getCompanyMemberCardInfo(XhyMember theMember) {
        if (theMember == null) {
            return null;
        }
        Long companyId = theMember.getCompanyId();
        if (companyId == null || Objects.equals(companyId, 0L)) {
            return null;
        }
        XhyCompany theCompany = companyQueryService.findById(companyId);
        if (theCompany == null) {
            return null;
        }
        CompanyMemberCardInfoVo companyMemberCardInfoVo = new CompanyMemberCardInfoVo();
        companyMemberCardInfoVo.setCompanyId(theCompany.getId());
        BeanUtils.copyProperties(theCompany, companyMemberCardInfoVo);

        List<XhyUser> userList = memberUserService.getByMemberIdAndUserType(theMember.getId(), null);
        List<CompanyMemberCardInfoVo.MemberCardInfoUser> cardInfoUserList = userList.stream()
                .map(e -> {
                    CompanyMemberCardInfoVo.MemberCardInfoUser cardInfoUser = new CompanyMemberCardInfoVo.MemberCardInfoUser();
                    BeanUtils.copyProperties(e, cardInfoUser);
                    return cardInfoUser;
                })
                .sorted(Comparator.comparingInt(CompanyMemberCardInfoVo.MemberCardInfoUser::getUserType))
                .collect(Collectors.toList());
        companyMemberCardInfoVo.setUserList(cardInfoUserList);

        List<XhyUser> users = userList.stream()
                .filter(e -> e.getUserType() != null && e.getUserType() == 1)
                .collect(Collectors.toList());
        if (CommonUtil.collectionIsNotNull(users)) {
            companyMemberCardInfoVo.setUserId(users.get(0).getId());
        }
        return companyMemberCardInfoVo;
    }

    private MemberCardInfoVo getPersonalMemberCardInfo(XhyMember theMember) {
        if (theMember == null) {
            return null;
        }
        XhyUser theUser = userService.getById(theMember.getUserId());
        if (theUser == null) {
            return null;
        }
        PersonalMemberCardInfoVo personalMemberCardInfoVo = new PersonalMemberCardInfoVo();
        BeanUtils.copyProperties(theUser, personalMemberCardInfoVo);
        personalMemberCardInfoVo.setUserId(theUser.getId());
        return personalMemberCardInfoVo;
    }

    private String genCardQrCode(Integer shId, TkChamber chamber, Long userId, Long companyId, Integer type) {
        String path;
        String scene;
        if (type == 1) {
            path = "package-mine/pages/myCard/myCard";
            scene = userId.toString();
        } else {
            path = "package-mine/pages/companyCard/companyCard";
            scene = companyId.toString();
        }
        if (VersionComparator.INSTANCE.compare(chamber.getMinaVersion(), "3.1.5") > 0) {
            return wxQrCodeUtil.getWxaCodeUnLimit(chamber.getAppid(), chamber.getSecret(), path, shId, scene, true);
        }
        path += type == 2 ? "?companyId=" + companyId : "?userId=" + userId;
        return wxQrCodeUtil.getWxaCode(chamber.getAppid(), chamber.getSecret(), path, shId, true);
    }
}
