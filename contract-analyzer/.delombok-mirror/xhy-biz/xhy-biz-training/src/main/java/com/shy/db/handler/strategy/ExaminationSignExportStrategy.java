package com.shy.db.handler.strategy;

import com.shy.common.bo.ExportTaskBo;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.export.strategy.ExportTaskStrategy;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.JsonUtils;
import com.shy.db.dto.ExaminationSignUserSearchDto;
import com.shy.db.service.ExaminationService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 在线考试报名异步导出策略。
 */
@Component
public class ExaminationSignExportStrategy implements ExportTaskStrategy {

    @Resource
    private ExaminationService examinationService;

    @Override
    public String execute(ExportTaskBo task) throws Exception {
        ExaminationSignUserSearchDto dto = JsonUtils.jsonToPojo(task.getReqParams(), ExaminationSignUserSearchDto.class);
        AssertUtils.error(dto == null, "参数错误");
        return examinationService.exportUsers(dto, task.getId());
    }

    @Override
    public String getTaskType() {
        return TaskTypeEnum.EXAMINATION_SIGN_EXPORT.getType();
    }
}
