package com.shy.db.service;

import com.shy.common.dto.AssignExpertDto;
import com.shy.common.process.ProcessNodeAuditBo;
import com.shy.common.dto.ProcessNodeUserBo;
import com.shy.db.entity.XhyProcessNodeUser;

import java.util.List;
import java.util.Map;

/**
 * 流程节点审批人子域：节点与用户/用户组的关联、进度展示及节点表单。
 *
 * @apiNote 流程域内部实现拆分；对外请使用 {@link ProcessService}，勿直接注入本子接口。
 */
public interface ProcessNodeUserService {

    XhyProcessNodeUser getProcessNodeUser(Integer shId, Long processId, Long nodeId);

    Map<String, Object> getProcessNodeUsers(Integer shId, Long processId, Long nodeId);

    Long getCurNodeFormId(Integer shId, Long processId);

}
