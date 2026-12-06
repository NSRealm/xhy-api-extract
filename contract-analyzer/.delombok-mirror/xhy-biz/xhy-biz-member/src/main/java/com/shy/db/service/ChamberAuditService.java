package com.shy.db.service;

import com.shy.db.entity.TkChamberBranch;
import com.shy.db.entity.ZpChamberAudit;

import java.util.Map;

public interface ChamberAuditService {

    void insertChamberAudit(ZpChamberAudit audit);

    void addChamberTag(Integer branchId, Integer shId, String chamberTagIds, String chamberTags, String branchClass);

    Map<String, Object> getChamberAuditList(Integer status, Integer shId, Integer page, Integer size);

    void audit(Long auditId, Integer status, String chamberTagIds, String chamberTags, String branchClass);

    /**
     * 审核入驻申请时按登录租户校验归属。
     */
    void audit(Long auditId, Integer status, String chamberTagIds, String chamberTags, String branchClass, Integer shId);

    Map<String, Object> getBranchList(Integer parentId, Integer sonId, Integer shId, Integer page, Integer size);

    void updateIntroductionById(TkChamberBranch chamberBranch);

    TkChamberBranch detail(Integer branchId);

    ZpChamberAudit detail(Long id);

    /**
     * 审核详情按登录租户校验归属。
     */
    ZpChamberAudit detail(Long id, Integer shId);

    Integer getNoAuditNum(Integer shId);

}
