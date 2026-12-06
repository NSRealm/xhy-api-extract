package com.shy.db.member.spi;

import com.shy.db.dao.XhyMemberMapper;
import com.shy.db.entity.XhyMember;
import com.shy.db.entity.XhyUser;
import com.shy.db.service.ExpertService;
import com.shy.db.service.UserQueryService;
import com.shy.db.service.MemberQueryService;
import com.shy.db.service.MemberUserService;
import com.shy.db.spi.point.PointScoreMemberSpi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PointScoreMemberSpiImpl implements PointScoreMemberSpi {

    @Autowired
    private MemberQueryService memberQueryService;
    @Autowired
    private MemberUserService memberUserService;
    @Autowired
    private UserQueryService userQueryService;
    @Autowired
    private XhyMemberMapper memberMapper;
    @Autowired
    private ExpertService expertService;

    @Override
    public Integer getMemberJobId(Long memberId) {
        XhyMember member = memberQueryService.getMemberById(memberId);
        return member == null ? null : member.getJobId();
    }

    @Override
    public Long resolveCompanyEmployeeMemberId(Integer shId, Long userId) {
        XhyMember member = memberMapper.getByCompanyUser(shId, userId);
        return member == null ? null : member.getId();
    }

    @Override
    public Long resolveMemberIdForAutoPoint(Integer shId, Long userId, Long memberId) {
        if (memberId == null || memberId != 0) {
            return memberId;
        }
        List<XhyMember> memberList = memberUserService.getMemberInfoByUserId(userId, null);
        XhyMember member = memberList.isEmpty() ? null : memberList.get(0);
        if (member == null) {
            XhyUser user = userQueryService.getById(userId);
            if (user != null && user.getCompanyId() != null && user.getCompanyId() > 0) {
                member = memberQueryService.getByCompanyId(user.getCompanyId());
            }
        }
        return member == null ? memberId : member.getId();
    }

    @Override
    public boolean isValidExpert(Integer shId, Long userId) {
        return expertService.getByUserIdAndShId(userId, shId) != null;
    }
}
