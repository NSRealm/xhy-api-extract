package com.declare.handler.strategy;

import com.declare.service.ProjectDeclarationService;
import com.shy.common.bo.ExportTaskBo;
import com.shy.common.dto.export.DeclareApplyExportDto;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.export.strategy.ExportTaskStrategy;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.JsonUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 专家评审申报表导出
 */
@Component
public class DeclareExpertReviewApplyExportStrategy implements ExportTaskStrategy {

    @Resource
    private ProjectDeclarationService projectDeclarationService;

    @Override
    public String execute(ExportTaskBo task) {
        DeclareApplyExportDto dto = JsonUtils.jsonToPojo(task.getReqParams(), DeclareApplyExportDto.class);
        AssertUtils.error(dto == null, "参数错误");
        dto.setTaskId(task.getId());
        return projectDeclarationService.batchGetApplyDoc(dto);
    }

    @Override
    public String getTaskType() {
        return TaskTypeEnum.DECLARE_EXPERT_REVIEW_APPLY_EXPORT.getType();
    }
}
