package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.shy.common.event.MemberCertBatchBindEvent;
import com.shy.common.event.MemberCertCreateEvent;
import com.shy.common.event.MemberCertDeleteEvent;
import com.shy.common.event.MemberCertLogicDeleteEvent;
import com.shy.common.event.MemberCertMcRelinkEvent;
import com.shy.db.dao.XhyMemberMapper;
import com.shy.db.dao.XhyMemberOfferMapper;
import com.shy.db.dao.ZpExpertInfoMapper;
import com.shy.db.entity.XhyMember;
import com.shy.db.entity.XhyMemberOffer;
import com.shy.db.entity.ZpExpertInfo;
import com.shy.db.entity.ZpMemberCert;
import com.shy.db.enums.MemberTypeEnum;
import com.shy.db.service.MemberMcIdSyncService;
import com.shy.db.service.MemberOfferQueryService;
import com.shy.db.service.MemberOfferWriteService;
import com.shy.db.service.MemberQueryService;
import com.shy.db.service.MemberUserService;
import com.shy.db.service.MemberWriteService;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class MemberMcIdSyncServiceImpl implements MemberMcIdSyncService {

    @Autowired
    private XhyMemberMapper memberMapper;
    @Autowired
    private XhyMemberOfferMapper memberOfferMapper;
    @Autowired
    private ZpExpertInfoMapper expertInfoMapper;
    @Autowired
    private MemberQueryService memberQueryService;
    @Autowired
    private MemberWriteService memberWriteService;
    @Autowired
    private MemberUserService memberUserService;
    @Autowired
    private MemberOfferQueryService memberOfferQueryService;
    @Autowired
    private MemberOfferWriteService memberOfferWriteService;
    @Autowired
    private ApplicationContext applicationContext;

    @Override
    public void clearMcIdOnCertDelete(MemberCertDeleteEvent event) {
        if (event == null || CollUtil.isEmpty(event.getMcIds())) {
            return;
        }
        Date now = new Date();
        // 会员证：清零 mcId
        ZPExample memberExample = new ZPExample(XhyMember.class);
        memberExample.or().andIn("mcId", event.getMcIds()).andEqualTo("shId", event.getShId());
        XhyMember member = new XhyMember();
        member.setMcId(0L);
        member.setUpdateTime(now);
        memberMapper.updateByExampleSelective(member, memberExample);

        // 任职证：清零 mcId，避免历史任职引用已删证书
        ZPExample offerExample = new ZPExample(XhyMemberOffer.class);
        offerExample.or().andIn("mcId", event.getMcIds()).andEqualTo("shId", event.getShId());
        XhyMemberOffer offerPatch = new XhyMemberOffer();
        offerPatch.setMcId(0L);
        offerPatch.setUpdateTime(now);
        memberOfferMapper.updateByExampleSelective(offerPatch, offerExample);

        // 专家证：清零 mcId
        ZPExample expertExample = new ZPExample(ZpExpertInfo.class);
        expertExample.or().andIn("mcId", event.getMcIds()).andEqualTo("shId", event.getShId());
        ZpExpertInfo expertPatch = new ZpExpertInfo();
        expertPatch.setMcId(0L);
        expertPatch.setUpdateTime(now);
        expertInfoMapper.updateByExampleSelective(expertPatch, expertExample);
    }

    @Override
    public void onMemberCertMcRelink(MemberCertMcRelinkEvent event) {
        if (CollUtil.isEmpty(event.getLinks())) {
            return;
        }
        MemberTypeEnum memberTypeEnum = resolveMemberType(event.getMemberType());
        List<ZpMemberCert> mcs = event.getLinks().stream().map(link -> {
            ZpMemberCert mc = new ZpMemberCert();
            mc.setId(link.getMcId());
            mc.setUserId(link.getUserId());
            mc.setCompanyId(link.getCompanyId());
            return mc;
        }).collect(Collectors.toList());
        updateMcId(event.getShId(), mcs, memberTypeEnum);
    }

    @Override
    public void onMemberCertBatchBind(MemberCertBatchBindEvent event) {
        if (CollUtil.isEmpty(event.getBinds())) {
            return;
        }
        List<XhyMember> memberList = event.getBinds().stream().map(b -> {
            XhyMember member = new XhyMember();
            member.setId(b.getMemberId());
            member.setMcId(b.getMcId());
            return member;
        }).collect(Collectors.toList());
        memberWriteService.batchUpdateSelective(memberList);
    }

    @Override
    public void bindDefaultMemberMcId(MemberCertCreateEvent event) {
        if (!event.isBindDefaultMemberCert()) {
            return;
        }
        Long memberId = event.getMemberId();
        if (memberId == null || memberId == 0) {
            return;
        }
        XhyMember member = memberQueryService.getMemberById(memberId);
        if (member == null) {
            return;
        }
        Long newMcId = event.getMemberCertId();
        if (member.getMcId() != null && member.getMcId() > 0 && !member.getMcId().equals(newMcId)) {
            applicationContext.publishEvent(new MemberCertLogicDeleteEvent(event.getShId(), member.getMcId()));
        }
        member.setMcId(newMcId);
        memberWriteService.updateById(member);
    }

    @Override
    public void updateMcId(Integer shId, List<ZpMemberCert> mcs, MemberTypeEnum memberTypeEnum) {
        if (memberTypeEnum == MemberTypeEnum.OFFER) {
            memberOfferWriteService.cleanMcId(shId);
        } else {
            cleanMemberMcId(shId);
        }
        if (memberTypeEnum.equals(MemberTypeEnum.PERSONAL)) {
            List<Long> userIds = mcs.stream().map(ZpMemberCert::getUserId).filter(Objects::nonNull).filter(e -> e > 0)
                    .collect(Collectors.toList());
            if (userIds.isEmpty()) {
                return;
            }
            Map<Long, List<XhyMember>> memberMap = memberUserService.getMemberInfoByUserIds(userIds);

            Map<Long, XhyMember> userMemberMap = memberMap.values().stream().flatMap(Collection::stream)
                    .filter(e -> e.getMemberType().equals(memberTypeEnum.getMemberType()))
                    .collect(Collectors.toMap(XhyMember::getUserId, e -> e, (a, b) -> a));
            if (userMemberMap.isEmpty()) {
                return;
            }
            mcs.forEach(e -> {
                XhyMember member = userMemberMap.get(e.getUserId());
                if (member != null) {
                    member.setMcId(e.getId());
                }
            });
            memberMapper.batchUpdateSelective(new ArrayList<>(userMemberMap.values()));
        } else if (memberTypeEnum.equals(MemberTypeEnum.COMPANY)) {
            Map<Long, Long> companyIdMcIdMap = mcs.stream().filter(e -> e.getCompanyId() != null && e.getCompanyId() > 0)
                    .collect(Collectors.toMap(ZpMemberCert::getCompanyId, ZpMemberCert::getId, (a, b) -> a));

            List<XhyMember> members = memberQueryService.getByCompanyIds(shId, 0, new ArrayList<>(companyIdMcIdMap.keySet()));
            members.forEach(e -> e.setMcId(companyIdMcIdMap.get(e.getCompanyId())));
            if (!members.isEmpty()) {
                memberMapper.batchUpdateSelective(members);
            }
        } else {
            List<Long> userIds = mcs.stream().map(ZpMemberCert::getUserId).filter(Objects::nonNull).filter(e -> e > 0)
                    .collect(Collectors.toList());
            if (userIds.isEmpty()) {
                return;
            }
            List<XhyMemberOffer> offerList = memberOfferQueryService.getByUserIds(userIds);
            if (offerList.isEmpty()) {
                return;
            }
            Map<Long, List<XhyMemberOffer>> offerMap = offerList.stream().collect(Collectors.groupingBy(XhyMemberOffer::getUserId));
            mcs.forEach(e -> {
                List<XhyMemberOffer> members = offerMap.get(e.getUserId());
                if (members != null) {
                    members.forEach(o -> o.setMcId(e.getId()));
                }
            });
            memberOfferWriteService.batchUpdate(offerList);
        }
    }

    private void cleanMemberMcId(Integer shId) {
        ZPExample example = new ZPExample(XhyMember.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        XhyMember member = new XhyMember();
        member.setMcId(0L);
        member.setUpdateTime(new Date());
        memberMapper.updateByExampleSelective(member, example);
    }

    private MemberTypeEnum resolveMemberType(int memberType) {
        for (MemberTypeEnum value : MemberTypeEnum.values()) {
            if (value.getMemberType() == memberType) {
                return value;
            }
        }
        throw new IllegalArgumentException("unknown memberType: " + memberType);
    }
}
