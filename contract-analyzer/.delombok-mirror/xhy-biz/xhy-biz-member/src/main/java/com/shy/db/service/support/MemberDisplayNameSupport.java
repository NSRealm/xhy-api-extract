package com.shy.db.service.support;

import com.shy.db.entity.XhyCompany;
import com.shy.db.entity.XhyMember;
import com.shy.db.entity.XhyUser;
import com.shy.db.enums.MemberTypeEnum;
import com.shy.db.service.UserQueryService;
import com.shy.db.service.CompanyQueryService;
import com.shy.db.service.MemberQueryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 会员展示名解析（个人用户名 / 单位名称）。
 */
@Component
public class MemberDisplayNameSupport {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(MemberDisplayNameSupport.class);
    @Autowired
    private UserQueryService userQueryService;
    @Autowired
    private CompanyQueryService companyQueryService;
    @Autowired
    private MemberQueryService memberQueryService;

    public String resolveDisplayName(Long memberId) {
        XhyMember member = memberQueryService.getMemberById(memberId);
        if (member == null) {
            log.error("============getMemberSubject：{}", memberId);
            return "";
        }
        return resolveDisplayName(member);
    }

    public String resolveDisplayName(XhyMember member) {
        if (member == null) {
            return "";
        }
        if (member.getMemberType() == MemberTypeEnum.PERSONAL.getMemberType()) {
            XhyUser user = userQueryService.getById(member.getUserId());
            return user != null ? user.getUsername() : "";
        }
        XhyCompany company = companyQueryService.findById(member.getCompanyId());
        return company != null ? company.getCompanyName() : "";
    }
}
