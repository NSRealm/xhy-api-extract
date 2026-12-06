package com.shy.db.handler.strategy;

import com.shy.common.bo.ExportTaskBo;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.export.strategy.ExportTaskStrategy;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.JsonUtils;
import com.shy.db.dto.TrainingSignUserSearchDto;
import com.shy.db.service.TrainingService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 在线课程报名异步导出策略。
 */
@Component
public class TrainingSignExportStrategy implements ExportTaskStrategy {

    @Resource
    private TrainingService trainingService;

    @Override
    public String execute(ExportTaskBo task) throws Exception {
        TrainingSignUserSearchDto dto = JsonUtils.jsonToPojo(task.getReqParams(), TrainingSignUserSearchDto.class);
        AssertUtils.error(dto == null, "参数错误");
        return trainingService.exportUsers(dto, task.getId());
    }

    @Override
    public String getTaskType() {
        return TaskTypeEnum.TRAINING_SIGN_EXPORT.getType();
    }
}
