package com.shy.db.service;

import com.shy.db.entity.TKJob;

import java.util.List;
import java.util.Map;

/**
 * 职务只读查询（member 域内，委托 {@link JobService}）。
 */
public interface MemberJobQueryService {

    TKJob findById(Integer jobId);

    Map<Integer, TKJob> getByIds(List<Integer> jobIds);

    List<TKJob> findByIds(List<Integer> jobIds);

    List<Integer> getJobIdsByLessOrEqSort(Integer shId, Integer branchId, Integer sortOrder, Integer type, Integer branchType);
}
