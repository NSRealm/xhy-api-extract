package com.shy.db.service;

import com.shy.common.process.ProcessUserBo;
import com.shy.db.entity.XhyProcess;

import java.util.List;
import java.util.Map;

/**
 * 流程当前操作人子域：解析实例当前节点可操作用户，以及抄送。
 *
 * @apiNote 流程域内部实现拆分；对外请使用 {@link ProcessService}，勿直接注入本子接口。
 */
public interface ProcessOperateUserService {

    ProcessUserBo getCurOperateUserInfo(Integer shId, Long processId);

    Map<Long, ProcessUserBo> getCurOperateUserInfo(Integer shId, List<Long> processIds);

    void copySend(XhyProcess process, List<Long> ccUserIds);
}
