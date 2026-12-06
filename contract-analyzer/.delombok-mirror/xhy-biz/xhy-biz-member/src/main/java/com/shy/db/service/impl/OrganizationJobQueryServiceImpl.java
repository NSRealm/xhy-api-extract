package com.shy.db.service.impl;

import com.shy.db.dao.TkOrganizationJobMapper;
import com.shy.db.entity.TkOrganizationJob;
import com.shy.db.service.OrganizationJobQueryService;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * {@link OrganizationJobQueryService} 实现：只依赖 TkOrganizationJobMapper，
 * 不注入任何 Service，因此不会成为 Bean 环上的一环（xhy Bean 循环依赖治理 #4049 环1）。
 */
@Service
public class OrganizationJobQueryServiceImpl implements OrganizationJobQueryService {

    @Autowired
    private TkOrganizationJobMapper organizationJobMapper;

    @Override
    public List<Integer> getOrgJobs(Integer shId, Integer orgId) {
        ZPExample example = new ZPExample(TkOrganizationJob.class);
        example.or().andEqualTo("orgId", orgId).andEqualTo("shId", shId).andEqualTo("deleted", 0);
        return organizationJobMapper.selectByExample(example).stream().map(TkOrganizationJob::getJobId)
                .collect(Collectors.toList());
    }
}
