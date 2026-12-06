package com.shy.db.handler.strategy;

import com.shy.common.bo.ExportTaskBo;
import com.shy.common.dto.export.WorkCommissionExportDto;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.JsonUtils;
import com.shy.db.entity.XhyExportTask;
import com.shy.common.export.strategy.ExportTaskStrategy;
import com.shy.db.service.WorksCommissionService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 作品委托导出策略
 */
@Component
public class WorkCommissionExportStrategy implements ExportTaskStrategy {
    
    @Resource
    private WorksCommissionService worksCommissionService;
    
    @Override
    public String execute(ExportTaskBo task) throws Exception {
        WorkCommissionExportDto workCommissionExportDto = JsonUtils.jsonToPojo(task.getReqParams(), WorkCommissionExportDto.class);
        AssertUtils.error(workCommissionExportDto == null, "参数错误");
        return worksCommissionService.exportWorkCommissions(workCommissionExportDto, task.getId());
    }
    
    @Override
    public String getTaskType() {
        return TaskTypeEnum.WORK_COMMISSION_EXPORT.getType();
    }
}
