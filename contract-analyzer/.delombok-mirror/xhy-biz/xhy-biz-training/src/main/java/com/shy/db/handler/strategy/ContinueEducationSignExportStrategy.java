package com.shy.db.handler.strategy;

import com.shy.common.bo.ExportTaskBo;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.export.strategy.ExportTaskStrategy;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.JsonUtils;
import com.shy.db.dto.ContinueEducationSignUserSearchDto;
import com.shy.db.service.ContinueEducationService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
public class ContinueEducationSignExportStrategy implements ExportTaskStrategy {

    @Resource
    private ContinueEducationService continueEducationService;

    @Override
    public String execute(ExportTaskBo task) throws Exception {
        ContinueEducationSignUserSearchDto dto = JsonUtils.jsonToPojo(task.getReqParams(), ContinueEducationSignUserSearchDto.class);
        AssertUtils.error(dto == null, "参数错误");
        return continueEducationService.exportSignUserList(dto, task.getId());
    }

    @Override
    public String getTaskType() {
        return TaskTypeEnum.CONTINUE_EDUCATION_SIGN_EXPORT.getType();
    }
}
