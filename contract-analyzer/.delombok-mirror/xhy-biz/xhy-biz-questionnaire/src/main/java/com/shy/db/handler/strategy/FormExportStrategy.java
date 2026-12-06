package com.shy.db.handler.strategy;

import com.shy.common.bo.ExportTaskBo;
import com.shy.common.dto.export.ExportMetaDto;
import com.shy.common.dto.export.FormExportDto;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.JsonUtils;
import com.shy.common.export.strategy.ExportTaskStrategy;
import com.shy.db.entity.ZpQuestionnaireCommitRecord;
import com.shy.db.service.FormService;
import com.shy.db.service.QuestionnaireService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 表单导出策略
 */
@Component
public class FormExportStrategy implements ExportTaskStrategy {
    
    @Resource
    private FormService formService;

    @Resource
    private QuestionnaireService questionnaireService;

    @Override
    public String execute(ExportTaskBo task) throws Exception {
        FormExportDto formExportDto = JsonUtils.jsonToPojo(task.getReqParams(), FormExportDto.class);
        AssertUtils.error(formExportDto == null, "参数错误");
        formExportDto.setTaskId(task.getId());
        if (TaskTypeEnum.COLLECT_INFO_EXPORT.getType().equals(task.getType()) ||
                TaskTypeEnum.QUESTION_EXPORT.getType().equals(task.getType()) ||
                TaskTypeEnum.DATA_REPORT_EXPORT.getType().equals(task.getType())) {
            AssertUtils.error(formExportDto.getQuestionnaireId() == null, "questionnaireId不能为空！");
            // 构造 recordId 与提交时间的映射，避免重复提交时导出仍取表单答案的 createTime
            Map<Long, ExportMetaDto> commitDateMap = questionnaireService.getCommitRecordByIds(
                            formExportDto.getShId(), formExportDto.getRecordIds())
                    .stream().collect(Collectors.toMap(ZpQuestionnaireCommitRecord::getId, e -> {
                        ExportMetaDto dto = new ExportMetaDto();
                        dto.setSubmitTime(e.getCreateTime());
                        return dto;
                    }, (a, b) -> a));
            formExportDto.setRecordExportMetaMap(commitDateMap);
            return questionnaireService.exportCommitRecordByColumn(formExportDto);
        }
        return formService.exportExcel(formExportDto);
    }
    
    @Override
    public String getTaskType() {
        return TaskTypeEnum.PROCESS_LOG_EXPORT.getType();
    }
    
    @Override
    public boolean supports(String taskType) {
        return TaskTypeEnum.PROCESS_LOG_EXPORT.getType().equals(taskType) ||
               TaskTypeEnum.COLLECT_INFO_EXPORT.getType().equals(taskType) ||
               TaskTypeEnum.DATA_REPORT_EXPORT.getType().equals(taskType) ||
               TaskTypeEnum.EXPERT_EXPORT.getType().equals(taskType) ||
               TaskTypeEnum.QUESTION_EXPORT.getType().equals(taskType);
    }
}
