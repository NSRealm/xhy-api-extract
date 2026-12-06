package com.shy.db.member.spi;

import com.shy.db.service.MemberCompanyService;
import com.shy.db.spi.company.CompanyAdminReadSpi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
public class CompanyAdminReadSpiImpl implements CompanyAdminReadSpi {

    @Autowired
    private MemberCompanyService memberCompanyService;

    @Override
    public List<Long> getAdminIds(Integer shId, Long companyId) {
        if (shId == null || companyId == null) {
            return Collections.emptyList();
        }
        return memberCompanyService.getAdminIds(shId, companyId);
    }
}
