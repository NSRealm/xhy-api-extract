package com.shy.db.service;

import com.shy.common.bo.ExpertCommentProcessLog;

import java.util.List;

/**
 * 流程专家评审子域：专家评审批次查询、个人评审面板及评审记录导出。
 *
 * @apiNote 流程域内部实现拆分；对外请使用 {@link ProcessService}，勿直接注入本子接口。
 */
public interface ProcessExpertService {

    /**
     * 获取当前节点之前的专家评审节点审批记录。
     *
     * @param onlyPreviousNode true 时仅返回上一个专家评审节点；false 时返回当前节点前所有专家评审节点
     */
    List<ExpertCommentProcessLog> getProcessLastExpertComments(Integer shId, Long processId, boolean onlyPreviousNode);

    String exportProcessNodeLogs(Integer shId, Long processId, Long nodeId, String title);
}
