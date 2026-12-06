package com.shy.db.handler.strategy;

import com.shy.common.bo.ExportTaskBo;
import com.shy.common.dto.export.QuestionListExportDto;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.export.strategy.ExportTaskStrategy;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.JsonUtils;
import com.shy.db.service.QuestionnaireService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 题目列表导出策略
 */
@Component
public class QuestionListExportStrategy implements ExportTaskStrategy {

    @Resource
    private QuestionnaireService questionnaireService;

    @Override
    public String execute(ExportTaskBo task) throws Exception {
        QuestionListExportDto exportDto = JsonUtils.jsonToPojo(task.getReqParams(), QuestionListExportDto.class);
        AssertUtils.error(exportDto == null, "参数错误");
        return questionnaireService.exportQuestions(exportDto.getQuestionnaireId(), exportDto.getShId());
    }

    @Override
    public String getTaskType() {
        return TaskTypeEnum.QUESTION_LIST_EXPORT.getType();
    }
}
