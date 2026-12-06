package com.shy.db.member.spi;

import com.shy.db.dao.XhyMemberMapper;
import com.shy.db.entity.XhyMember;
import com.shy.db.spi.member.MemberAdminResetSpi;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class MemberAdminResetSpiImpl implements MemberAdminResetSpi {

    @Autowired
    private XhyMemberMapper memberMapper;

    @Override
    public void resetAdminId(Integer shId, Long userId) {
        ZPExample example = new ZPExample(XhyMember.class);
        example.and().andEqualTo("shId", shId).andEqualTo("adminId", userId)
                .andEqualTo("deleted", 0);
        XhyMember member = new XhyMember();
        member.setAdminId(0L);
        member.setUpdateTime(new Date());
        memberMapper.updateByExampleSelective(member, example);
    }
}
