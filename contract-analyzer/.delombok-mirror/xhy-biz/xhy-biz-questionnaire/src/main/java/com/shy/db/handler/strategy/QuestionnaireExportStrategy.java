package com.shy.db.handler.strategy;

import com.shy.common.bo.ExportTaskBo;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.JsonUtils;
import com.shy.db.bo.QuestionnaireSearchBo;
import com.shy.db.entity.XhyExportTask;
import com.shy.common.export.strategy.ExportTaskStrategy;
import com.shy.db.service.QuestionnaireService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 问卷导出策略
 */
@Component
public class QuestionnaireExportStrategy implements ExportTaskStrategy {
    
    @Resource
    private QuestionnaireService questionnaireService;
    
    @Override
    public String execute(ExportTaskBo task) throws Exception {
        QuestionnaireSearchBo searchBo = JsonUtils.jsonToPojo(task.getReqParams(), QuestionnaireSearchBo.class);
        AssertUtils.error(searchBo == null, "参数错误");
        return questionnaireService.exportCommitRecordWithSearch(searchBo, task.getId());
    }
    
    @Override
    public String getTaskType() {
        return TaskTypeEnum.QUESTION_SEARCH_EXPORT.getType();
    }
    
    @Override
    public boolean supports(String taskType) {
        return TaskTypeEnum.QUESTION_SEARCH_EXPORT.getType().equals(taskType) ||
               TaskTypeEnum.COLLECT_INFO_SEARCH_EXPORT.getType().equals(taskType) ||
               TaskTypeEnum.DATA_REPORT_SEARCH_EXPORT.getType().equals(taskType);
    }
}
