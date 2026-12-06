package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.shy.db.dao.XhyMemberUserMapper;
import com.shy.db.entity.XhyMember;
import com.shy.db.entity.XhyMemberOffer;
import com.shy.db.entity.XhyUser;
import com.shy.db.enums.UserTypeEnum;
import com.shy.db.service.MemberQueryService;
import com.shy.db.service.MemberUserQueryService;
import com.shy.db.service.UserQueryService;
import com.shy.db.service.support.MemberOfferJobNameSupport;
import com.shy.db.service.support.MemberOfferQuerySupport;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * {@link MemberUserQueryService} 实现：只依赖 XhyUserMapper/XhyMemberMapper/XhyMemberOfferMapper 级别的只读组件
 * （UserQueryService、MemberQueryService、MemberOfferQuerySupport），不注入任何写服务，
 * 因此不会成为 Bean 环的一环（xhy Bean 循环依赖治理 #4049 环1）。
 */
@Service
public class MemberUserQueryServiceImpl implements MemberUserQueryService {

    @Autowired
    private UserQueryService userQueryService;
    @Autowired
    private MemberQueryService memberQueryService;
    @Autowired
    private XhyMemberUserMapper memberUserMapper;
    @Autowired
    private MemberOfferQuerySupport memberOfferQuerySupport;
    // 任职的 jobName 是 @Transient，必须补全（原 MemberUserService.setMemberInfos 走的就是补全后的查询，#4049）
    @Autowired
    private MemberOfferJobNameSupport memberOfferJobNameSupport;

    @Override
    public XhyUser getByIdWithMemberInfo(Long userId) {
        XhyUser user = userQueryService.getById(userId);
        if (user == null) {
            return null;
        }
        setMemberInfos(user);
        return user;
    }

    @Override
    public Map<Long, XhyUser> getByIdsWithMemberInfo(List<Long> userIds) {
        Map<Long, XhyUser> users = userQueryService.getByIds(userIds);
        if (!users.isEmpty()) {
            setMemberInfos(new ArrayList<>(users.values()));
        }
        return users;
    }

    @Override
    public void setMemberInfos(XhyUser user) {
        if (user == null) {
            return;
        }
        //获取用户所有关联的会员信息
        List<XhyMember> memberList = getMemberInfoByUserId(user.getId(), null);
        memberList = new ArrayList<>(memberList.stream()
                .collect(Collectors.toMap(XhyMember::getId, e -> e, (o1, o2) -> o1))
                .values());
        user.setMemberInfos(memberList);
        List<XhyMemberOffer> offerList = memberOfferQuerySupport.getByUserId(user.getShId(), user.getId());
        // 补「分支名+职务」：jobName 是 @Transient，不补前端会显示 null
        memberOfferJobNameSupport.fillJobName(offerList);
        user.setOffers(offerList);

        if (!memberList.isEmpty()) {
            XhyMember member = memberQueryService.getNotExpiredMemberId(memberList);
            if (member != null) {
                user.setMemberId(member.getId());
                user.setJobName(member.getJobName());
                user.setUserType(member.getUserType());
            } else {
                user.setMemberId(0L);
                user.setUserType(UserTypeEnum.GUEST_OTHER.getUserType());
            }
        } else {
            user.setMemberId(0L);
            user.setUserType(UserTypeEnum.GUEST_OTHER.getUserType());
        }
    }

    @Override
    public void setMemberInfos(List<XhyUser> users) {
        if (users.isEmpty()) {
            return;
        }
        List<Long> userIds = users.stream().map(XhyUser::getId).collect(Collectors.toList());
        Map<Long, List<XhyMember>> userMemberMap = getMemberInfoByUserIds(userIds);
        List<XhyMemberOffer> memberOffers = memberOfferQuerySupport.getByUserIds(userIds);
        // 同上：批量取任职也要补 jobName
        memberOfferJobNameSupport.fillJobName(memberOffers);
        Map<Long, List<XhyMemberOffer>> offerMap = memberOffers.stream()
                .collect(Collectors.groupingBy(XhyMemberOffer::getUserId));
        users.forEach(e -> {
            List<XhyMember> members = userMemberMap.getOrDefault(e.getId(), new ArrayList<>(0));
            e.setMemberInfos(members);
            List<XhyMemberOffer> offerList = offerMap.getOrDefault(e.getId(), new ArrayList<>());
            e.setOffers(offerList);
            if (!CollUtil.isEmpty(members)) {
                XhyMember member = members.get(0);
                e.setUserType(member.getUserType());
                e.setMemberId(member.getId());
                e.setJobName(member.getJobName());
                e.setMemberType(member.getMemberType());
                e.setMemberNo(member.getMemberNo());
            } else {
                e.setMemberId(0L);
                e.setJobName(UserTypeEnum.GUEST_OTHER.getDesc());
                e.setUserType(UserTypeEnum.GUEST_OTHER.getUserType());
            }
        });
    }

    @Override
    public List<XhyMember> getMemberInfoByUserId(Long userId, Integer memberType) {
        List<XhyMember> members = memberUserMapper.getMemberInfoByUserId(userId);
        List<XhyMember> memberList = memberQueryService.getByUserId(userId);
        memberList.addAll(members);
        memberList.removeIf(e -> memberType != null && !e.getMemberType().equals(memberType));
        return memberList;
    }

    @Override
    public Map<Long, List<XhyMember>> getMemberInfoByUserIds(List<Long> userIds) {
        List<XhyMember> memberInfos = memberUserMapper.getMemberInfoByUserIds(userIds);
        List<XhyMember> memberList = memberQueryService.getByUserIds(userIds);
        memberList.forEach(e -> e.setUserType(1));
        memberInfos.addAll(memberList);
        return memberInfos.stream().collect(Collectors.groupingBy(XhyMember::getUserId));
    }
}
