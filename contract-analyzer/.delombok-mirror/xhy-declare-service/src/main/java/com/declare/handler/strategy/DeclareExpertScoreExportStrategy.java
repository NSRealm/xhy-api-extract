package com.declare.handler.strategy;

import com.declare.entity.dto.ExpertScoreExportDto;
import com.declare.service.ExpertGroupService;
import com.shy.common.bo.ExportTaskBo;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.export.strategy.ExportTaskStrategy;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.JsonUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 专家评分列表导出
 */
@Component
public class DeclareExpertScoreExportStrategy implements ExportTaskStrategy {

    @Resource
    private ExpertGroupService expertGroupService;

    @Override
    public String execute(ExportTaskBo task) {
        ExpertScoreExportDto exportDto = JsonUtils.jsonToPojo(task.getReqParams(), ExpertScoreExportDto.class);
        AssertUtils.error(exportDto == null, "参数错误");
        return expertGroupService.expertScoreExport(exportDto, task.getId());
    }

    @Override
    public String getTaskType() {
        return TaskTypeEnum.DECLARE_EXPERT_SCORE_EXPORT.getType();
    }
}
