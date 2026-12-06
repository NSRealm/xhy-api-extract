package com.shy.db.abstracts.search.handler;

import com.github.pagehelper.PageHelper;
import com.shy.common.enums.SubjectSearchEnum;
import com.shy.common.vo.AbstractSubject;
import com.shy.db.entity.XhyCompany;
import com.shy.db.service.CompanyService;
import com.shy.db.spi.handler.SubjectSearchHandler;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class CompanySearchHandler implements SubjectSearchHandler {

    private final CompanyService companyService;

    public CompanySearchHandler(CompanyService companyService) {
        this.companyService = companyService;
    }

    @Override
    public Map<Long, AbstractSubject> getSubjectMap(Integer shId, List<Long> subjectIds) {
        return new HashMap<>(0);
    }

    @Override
    public List<AbstractSubject> getSubjectList(Integer shId, String keyword) {
        PageHelper.startPage(1, 10);
        List<XhyCompany> companyList = companyService.getCompanyListDataSource(shId, keyword);
        if (companyList == null || companyList.isEmpty()) {
            return new ArrayList<>();
        }

        return companyList.stream().map(e -> {
            AbstractSubject subject = new AbstractSubject();
            subject.setSubjectId(e.getId());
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
        return SubjectSearchEnum.COMPANY_SEARCH;
    }
}
