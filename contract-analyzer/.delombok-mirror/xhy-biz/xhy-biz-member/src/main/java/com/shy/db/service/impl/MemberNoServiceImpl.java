package com.shy.db.service.impl;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.bo.MemberBo;
import com.shy.common.bo.MemberOfferBo;
import com.shy.db.entity.XhyCompany;
import com.shy.db.entity.XhyMember;
import com.shy.db.entity.XhyUser;
import com.shy.db.service.CompanyQueryService;
import com.shy.db.service.MemberNoService;
import com.shy.db.service.MemberQueryService;
import com.shy.db.service.UserService;
import com.shy.db.service.MemberUserService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MemberNoServiceImpl implements MemberNoService {

    @Autowired
    private MemberQueryService memberQueryService;
    @Autowired
    private MemberUserService MemberUserService;
    @Autowired
    private CompanyQueryService companyQueryService;

    @Override
    public String getPrimaryNo(Integer shId, String keyword, Integer memberType) {
        List<XhyMember> memberList = new ArrayList<>();
        if (StringUtils.isBlank(keyword)) {
            throw new ValidateException("请先填写{}", memberType == 1 ? "手机号" : "单位名称");
        }
        if (memberType == 1) {
            XhyUser user = MemberUserService.getOneByMobile(shId, keyword);
            if (user == null) {
                return null;
            }
            memberList = user.getMemberInfos().stream().filter(e -> e.getUserType() == 1).collect(Collectors.toList());
        } else {
            XhyCompany company = companyQueryService.getExistByCompanyName(shId, keyword);
            if (company == null) {
                return null;
            }
            Long id = memberQueryService.getPrimaryMemberIdByCompanyId(shId, company.getId());
            if (id == null) {
                return null;
            }
            XhyMember member = memberQueryService.getMemberById(id);
            if (member == null) {
                return null;
            }
            memberList.add(member);
        }
        String memberNo = null;
        if (!memberList.isEmpty()) {
            for (XhyMember member : memberList) {
                if (memberType.equals(member.getMemberType()) && member.getBranchId() == 0) {
                    memberNo = member.getMemberNo();
                    break;
                }
            }
        }
        if (StringUtils.isBlank(memberNo)) {
            throw new ValidateException("当前会员在总会没有编号");
        }
        return memberNo;
    }

}
