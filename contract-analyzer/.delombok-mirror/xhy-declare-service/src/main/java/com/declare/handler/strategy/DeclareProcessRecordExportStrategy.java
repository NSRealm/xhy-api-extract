package com.declare.handler.strategy;

import com.declare.service.ProjectDeclarationService;
import com.shy.common.bo.ExportTaskBo;
import com.shy.common.dto.export.ExportMetaDto;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.export.strategy.ExportTaskStrategy;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.JsonUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 项目申报审批记录导出策略
 * 一个流程生成一个excel
 */
@Component
public class DeclareProcessRecordExportStrategy implements ExportTaskStrategy {

    @Resource
    private ProjectDeclarationService projectDeclarationService;

    @Override
    public String execute(ExportTaskBo task) throws Exception {
        ExportMetaDto exportMetaDto = JsonUtils.jsonToPojo(task.getReqParams(), ExportMetaDto.class);
        AssertUtils.error(exportMetaDto == null, "参数错误");
        return projectDeclarationService.exportProcessRecords(exportMetaDto, task.getId());
    }

    @Override
    public String getTaskType() {
        return TaskTypeEnum.DECLARE_PROCESS_RECORD_EXPORT.getType();
    }
}
