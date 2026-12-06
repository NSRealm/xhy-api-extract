package com.declare.handler.strategy;

import com.declare.entity.dto.CompanyAuditExportDto;
import com.declare.service.ProjectDeclarationService;
import com.shy.common.bo.ExportTaskBo;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.export.strategy.ExportTaskStrategy;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.JsonUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 单位审核申报导出策略
 */
@Component
public class DeclareCompanyAuditExportStrategy implements ExportTaskStrategy {

    @Resource
    private ProjectDeclarationService projectDeclarationService;

    @Override
    public String execute(ExportTaskBo task) {
        CompanyAuditExportDto dto = JsonUtils.jsonToPojo(task.getReqParams(), CompanyAuditExportDto.class);
        AssertUtils.error(dto == null, "参数错误");
        return projectDeclarationService.exportCompanyAuditDeclares(
                dto.getShId(), dto.getCompanyId(), dto.getKeyword(), dto.getDeclarationId(),
                dto.getReviewStatus(), dto.getAuditedStatus(), dto.getRecordIds(), task.getId());
    }

    @Override
    public String getTaskType() {
        return TaskTypeEnum.DECLARE_COMPANY_AUDIT_EXPORT.getType();
    }
}
