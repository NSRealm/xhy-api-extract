package com.shy.db.service;

import java.util.List;

/**
 * 组织岗位只读查询（member 域内，tk_organization_job）。
 * <p>
 * 原先 OrganizationService 与各调用方各自注入 TkOrganizationJobMapper 复制同一套条件
 * （orgId + shId + deleted=0），条件调整时会漂移；集中到本接口后共用一份实现
 * （xhy Bean 循环依赖治理 #4049 环1）。
 */
public interface OrganizationJobQueryService {

    /**
     * 查组织下未删除的岗位 id 列表
     */
    List<Integer> getOrgJobs(Integer shId, Integer orgId);
}
