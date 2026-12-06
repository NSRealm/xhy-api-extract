package com.shy.db.handler.strategy;

import com.shy.common.bo.ExportTaskBo;
import com.shy.common.dto.export.BatchExamResultExportDto;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.JsonUtils;
import com.shy.db.entity.XhyExportTask;
import com.shy.common.export.strategy.ExportTaskStrategy;
import com.shy.db.service.ExaminationService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
public class BatchExamResultExportStrategy implements ExportTaskStrategy {

    @Resource
    private ExaminationService examinationService;

    @Override
    public String execute(ExportTaskBo task) throws Exception {
        BatchExamResultExportDto exportDto = JsonUtils.jsonToPojo(task.getReqParams(), BatchExamResultExportDto.class);
        AssertUtils.error(exportDto == null, "参数错误");
        return examinationService.batchExportResultDetail(exportDto, task.getId());
    }

    @Override
    public String getTaskType() {
        return TaskTypeEnum.BATCH_EXAM_RESULT_EXPORT.getType();
    }
}
