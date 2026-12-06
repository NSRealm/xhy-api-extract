package com.shy.db.service.impl.spi;

import com.shy.db.entity.XhyMember;
import com.shy.db.service.MemberService;
import com.shy.db.spi.member.MemberFeeReadSpi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

@Service
public class MemberFeeReadSpiImpl implements MemberFeeReadSpi {

    @Autowired
    private MemberService memberService;

    @Override
    public BigDecimal getMembershipFeeByMemberId(Long memberId) {
        if (memberId == null) {
            return null;
        }
        List<XhyMember> list = memberService.getByIds(Collections.singletonList(memberId));
        if (list == null || list.isEmpty()) {
            return null;
        }
        return memberService.getMembershipFeeByMemberId(list.get(0));
    }

    @Override
    public List<Long> getOweFeeCompanyIds(Integer shId, List<Long> companyIds) {
        return memberService.getOweFeeMembersByCompanyIds(shId, companyIds);
    }

    @Override
    public List<Long> getOweFeeUserIds(Integer shId, List<Long> userIds) {
        return memberService.getOweFeeMembersByUserIds(shId, userIds);
    }

    @Override
    public boolean isOweFee(Integer shId, Long userId, Long companyId) {
        return memberService.checkOweFee(shId, userId, companyId);
    }
}
