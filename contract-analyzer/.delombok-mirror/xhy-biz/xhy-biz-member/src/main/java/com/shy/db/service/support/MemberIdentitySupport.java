package com.shy.db.service.support;

import com.shy.common.dto.UserIdentityDto;
import com.shy.db.entity.XhyMember;
import com.shy.db.entity.XhyUser;
import com.shy.db.service.MemberUserService;
import com.shy.db.service.UserService;
import com.shy.db.service.MemberUserService;
import com.shy.db.vo.UserManageVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 会员身份列表组装（总会/分会职务等）。
 */
@Component
public class MemberIdentitySupport {

    @Autowired
    private UserService userService;
    @Autowired
    private MemberUserService MemberUserService;

    @Autowired
    private MemberUserService memberUserService;

    public List<UserIdentityDto> resolveIdentities(XhyMember member, XhyUser user) {
        List<UserManageVo> userManageVoList = new ArrayList<>();
        UserManageVo userManageVo = new UserManageVo();
        userManageVo.setCompanyId(member.getCompanyId());
        userManageVo.setMemberId(member.getId());
        userManageVo.setBranchId(member.getBranchId());
        userManageVo.setUserId(user.getId());
        userManageVo.setCompanyName(user.getCompanyName());
        userManageVoList.add(userManageVo);
        if (member.getCompanyId() != null && member.getCompanyId() > 0) {
            MemberUserService.buildCompanyIdentity(userManageVoList, member.getShId());
        } else {
            memberUserService.buildPersonalIdentity(userManageVoList, member.getShId(), false);
        }
        List<UserIdentityDto> respList = new ArrayList<>();
        for (UserManageVo vo : userManageVoList) {
            respList.addAll(vo.getIdentityList());
        }
        return respList;
    }
}
