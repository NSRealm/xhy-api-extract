package com.declare.handler.strategy;

import com.declare.entity.dto.ExpertStatExportDto;
import com.declare.service.ExpertGroupService;
import com.shy.common.bo.ExportTaskBo;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.export.strategy.ExportTaskStrategy;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.JsonUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 专家评审工作汇总导出
 */
@Component
public class DeclareExpertStatExportStrategy implements ExportTaskStrategy {

    @Resource
    private ExpertGroupService expertGroupService;

    @Override
    public String execute(ExportTaskBo task) throws Exception {
        ExpertStatExportDto expertStatExportDto = JsonUtils.jsonToPojo(task.getReqParams(), ExpertStatExportDto.class);
        AssertUtils.error(expertStatExportDto == null, "参数错误");
        return expertGroupService.expertStatExport(expertStatExportDto, task.getId());
    }

    @Override
    public String getTaskType() {
        return TaskTypeEnum.DECLARE_EXPERT_STAT_EXPORT.getType();
    }
}
