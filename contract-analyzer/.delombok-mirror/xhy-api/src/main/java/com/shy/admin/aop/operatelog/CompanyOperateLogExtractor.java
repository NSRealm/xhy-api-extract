package com.shy.admin.aop.operatelog;

import com.shy.common.enums.AdminOperateEnum;
import com.shy.db.entity.XhyCompany;
import com.shy.db.service.CompanyService;
import com.shy.common.interceptor.OperateLog.AbstractOperateLogContentExtractor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Set;

/**
 * 单位删除操作日志内容提取
 */
@Component
@Order(100)
public class CompanyOperateLogExtractor extends AbstractOperateLogContentExtractor<Long> {

    private static final Set<AdminOperateEnum> SUPPORTED = Collections.singleton(AdminOperateEnum.DELETE_COMPANY);

    @Autowired
    private CompanyService companyService;

    @Override
    public Set<AdminOperateEnum> supportedOperates() {
        return SUPPORTED;
    }

    @Override
    protected String doExtract(AdminOperateEnum operate, Long param) {
        XhyCompany company = companyService.findById(param, false);
        return company != null ? company.getCompanyName() : "";
    }
}
