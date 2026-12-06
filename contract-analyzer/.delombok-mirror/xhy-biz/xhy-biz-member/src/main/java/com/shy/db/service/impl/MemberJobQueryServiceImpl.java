package com.shy.db.service.impl;

import com.shy.db.entity.TKJob;
import com.shy.db.service.JobService;
import com.shy.db.service.MemberJobQueryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
public class MemberJobQueryServiceImpl implements MemberJobQueryService {

    @Autowired
    private JobService jobService;

    @Override
    public TKJob findById(Integer jobId) {
        return jobService.findById(jobId);
    }

    @Override
    public Map<Integer, TKJob> getByIds(List<Integer> jobIds) {
        if (jobIds == null || jobIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return jobService.getByIds(jobIds);
    }

    @Override
    public List<TKJob> findByIds(List<Integer> jobIds) {
        if (jobIds == null || jobIds.isEmpty()) {
            return Collections.emptyList();
        }
        return jobService.findByIds(jobIds);
    }

    @Override
    public List<Integer> getJobIdsByLessOrEqSort(Integer shId, Integer branchId, Integer sortOrder, Integer type, Integer branchType) {
        return jobService.getJobIdsByLessOrEqSort(shId, branchId, sortOrder, type, branchType);
    }
}
