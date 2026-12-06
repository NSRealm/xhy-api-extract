package com.declare.handler.strategy;

import com.declare.entity.dto.RecordSearchDto;
import com.declare.service.ProjectDeclarationService;
import com.shy.common.bo.ExportTaskBo;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.export.strategy.ExportTaskStrategy;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.JsonUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 专家评审记录导出策略
 */
@Component
public class DeclareExpertCommentStrategy implements ExportTaskStrategy {

    @Resource
    private ProjectDeclarationService projectDeclarationService;

    @Override
    public String execute(ExportTaskBo task) {
        RecordSearchDto recordSearchDto = JsonUtils.jsonToPojo(task.getReqParams(), RecordSearchDto.class);
        AssertUtils.error(recordSearchDto == null, "参数错误");
        return projectDeclarationService.expertCommentExportDefault(recordSearchDto, task.getId());
    }

    @Override
    public String getTaskType() {
        return TaskTypeEnum.DECLARE_EXPERT_COMMENT.getType();
    }
}
