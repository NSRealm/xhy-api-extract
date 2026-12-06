package com.shy.db.member.spi;

import com.shy.common.bo.CompanyBo;
import com.shy.db.dao.XhyCompanyMapper;
import com.shy.db.entity.XhyCompany;
import com.shy.db.spi.company.CompanyReadSpi;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tk.mybatis.mapper.entity.Example;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class CompanyReadSpiImpl implements CompanyReadSpi {

    @Autowired
    private XhyCompanyMapper xhyCompanyMapper;

    @Override
    public Map<Long, CompanyBo> getByIds(List<Long> companyIds) {
        if (companyIds == null || companyIds.isEmpty()) {
            return Collections.emptyMap();
        }
        Example example = new Example(XhyCompany.class);
        example.createCriteria().andIn("id", companyIds).andEqualTo("deleted", false);
        List<XhyCompany> companies = xhyCompanyMapper.selectByExample(example);
        if (companies == null || companies.isEmpty()) {
            return Collections.emptyMap();
        }
        return companies.stream()
                .filter(Objects::nonNull)
                .map(this::toBo)
                .collect(Collectors.toMap(CompanyBo::getId, e -> e, (a, b) -> a, LinkedHashMap::new));
    }

    private CompanyBo toBo(XhyCompany company) {
        CompanyBo bo = new CompanyBo();
        BeanUtils.copyProperties(company, bo);
        return bo;
    }
}
