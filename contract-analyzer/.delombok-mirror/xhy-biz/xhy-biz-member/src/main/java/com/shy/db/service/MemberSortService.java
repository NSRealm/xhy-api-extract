package com.shy.db.service;

import com.shy.db.entity.TKJob;
import com.shy.db.entity.XhyMember;

import java.util.List;
import java.util.Map;

/**
 * 会员排序与职务挂载（member 域）。
 */
public interface MemberSortService {

    void setMemberSort(XhyMember member, List<Integer> jobIds, Integer oldJob);

    /**
     * 事务内：只填充职务字段（jobId / job2 / job3 / jobName），**不计算排序号、不写库**。
     * 供"新建会员插入前"调用 —— 这些职务字段是插入必需字段，不能挪到提交后。
     */
    void fillMemberJobFields(XhyMember member, List<Integer> jobIds);

    /**
     * 会员创建**提交后**：计算并回写排序号（非核心、可重跑；失败只记日志，不影响会员创建）。
     * 排序号原在创建事务内计算，现移到提交后以缩短事务、减少事务内对 xhy_member 的写。
     */
    void initMemberSortOrderAfterCreate(XhyMember member);

    void setMemberJob(XhyMember member, List<TKJob> jobList, Map<Integer, String> branchMap);

    void sortByName(Integer shId, Integer jobId, Integer branchId);

    void reSort(Integer shId, Integer jobId, Integer branchId);

    void updateSort(Integer shId, Long memberId, Integer sortOrder);

    void updateSortByAdd(Integer shId, int sort, Integer branchId, int count);

    void dealMemberSort(List<XhyMember> addMembers, Integer shId, Integer branchId, int jobType);
}
