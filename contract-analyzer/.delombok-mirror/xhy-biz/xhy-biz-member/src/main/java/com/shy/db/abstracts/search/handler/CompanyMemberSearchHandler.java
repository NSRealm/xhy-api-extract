package com.shy.db.abstracts.search.handler;

import com.shy.db.service.MemberCompanyService;

import com.shy.common.enums.SubjectSearchEnum;
import com.shy.common.vo.AbstractSubject;
import com.shy.db.entity.XhyCompany;
import com.shy.db.service.CompanyService;
import com.shy.db.spi.handler.SubjectSearchHandler;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class CompanyMemberSearchHandler implements SubjectSearchHandler {

    private final CompanyService companyService;

    private final MemberCompanyService MemberCompanyService;

    public CompanyMemberSearchHandler(CompanyService companyService, MemberCompanyService MemberCompanyService) {
        this.companyService = companyService;
        this.MemberCompanyService = MemberCompanyService;
    }

    @Override
    public Map<Long, AbstractSubject> getSubjectMap(Integer shId, List<Long> subjectIds) {
        return new HashMap<>(0);
    }

    @Override
    public List<AbstractSubject> getSubjectList(Integer shId, String keyword) {
        List<XhyCompany> companyList = MemberCompanyService.getCompanyMembers(shId, keyword, null);

        return companyList.stream().map(e -> {
            AbstractSubject subject = new AbstractSubject();
            subject.setSubjectId(e.getId());
            subject.setMemberId(e.getMemberId());
            subject.setSubjectName(e.getCompanyName());
            return subject;
        }).collect(Collectors.toList());
    }

    @Override
    public String getDataById(Integer shId, Long dataSourceId) {
        XhyCompany company = companyService.findById(dataSourceId, false);
        return company == null ? null : company.getCompanyName();
    }

    @Override
    public SubjectSearchEnum searchSubject() {
        return SubjectSearchEnum.COMPANY_MEMBER;
    }
}
