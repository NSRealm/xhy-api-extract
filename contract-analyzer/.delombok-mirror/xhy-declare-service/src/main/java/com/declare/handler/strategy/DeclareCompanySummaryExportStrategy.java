package com.declare.handler.strategy;

import com.declare.entity.dto.CompanySummaryExportDto;
import com.declare.service.DeclareCompanySummaryService;
import com.shy.common.bo.ExportTaskBo;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.export.strategy.ExportTaskStrategy;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.JsonUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 单位审核汇总表批量下载策略：打包本节点已提交的盖章件
 */
@Component
public class DeclareCompanySummaryExportStrategy implements ExportTaskStrategy {

    @Resource
    private DeclareCompanySummaryService companySummaryService;

    @Override
    public String execute(ExportTaskBo task) {
        CompanySummaryExportDto dto = JsonUtils.jsonToPojo(task.getReqParams(), CompanySummaryExportDto.class);
        AssertUtils.error(dto == null, "参数错误");
        return companySummaryService.exportSummaryZip(dto.getShId(), dto.getDeclarationId(), dto.getNodeId(),
                dto.getCompanyIds(), task.getId());
    }

    @Override
    public String getTaskType() {
        return TaskTypeEnum.DECLARE_COMPANY_SUMMARY_EXPORT.getType();
    }
}
