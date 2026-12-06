package com.shy.db.handler.strategy;

import com.shy.common.bo.ExportTaskBo;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.export.strategy.ExportTaskStrategy;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.JsonUtils;
import com.shy.common.vo.ExpertExtractExportDto;
import com.shy.db.service.ExpertExtractService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 专家抽签导出策略
 */
@Component
public class ExpertExtractExportStrategy implements ExportTaskStrategy {

    @Resource
    private ExpertExtractService expertExtractService;

    @Override
    public String execute(ExportTaskBo task) throws Exception {
        ExpertExtractExportDto dto = JsonUtils.jsonToPojo(task.getReqParams(), ExpertExtractExportDto.class);
        AssertUtils.error(dto == null || dto.getShId() == null || dto.getExtractId() == null || dto.getType() == null, "参数错误");

        return expertExtractService.exportResult(dto.getShId(), dto.getExtractId(), dto.getType());
    }

    @Override
    public String getTaskType() {
        return TaskTypeEnum.EXPERT_EXTRACT_EXPORT.getType();
    }
}
