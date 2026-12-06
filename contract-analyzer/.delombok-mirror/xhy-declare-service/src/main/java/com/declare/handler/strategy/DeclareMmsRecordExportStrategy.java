package com.declare.handler.strategy;

import com.declare.entity.dto.MmsDeclareRecordExportDto;
import com.declare.entity.dto.MmsDeclareRecordSearchDto;
import com.declare.entity.dto.RecordSearchDto;
import com.declare.service.ProjectDeclarationService;
import com.shy.common.bo.ExportTaskBo;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.export.strategy.ExportTaskStrategy;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.JsonUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/** MMS 申报记录异步导出策略，沿用申报服务已有的表单与附件导出实现。 */
@Component
public class DeclareMmsRecordExportStrategy implements ExportTaskStrategy {

    @Resource
    private ProjectDeclarationService projectDeclarationService;

    @Override
    public String execute(ExportTaskBo task) {
        MmsDeclareRecordExportDto dto = JsonUtils.jsonToPojo(task.getReqParams(), MmsDeclareRecordExportDto.class);
        AssertUtils.error(dto == null || dto.getDeclarationId() == null, "缺少项目申报");
        MmsDeclareRecordSearchDto search = new MmsDeclareRecordSearchDto();
        search.setDeclarationId(dto.getDeclarationId());
        search.setKeyword(dto.getKeyword());
        search.setProjectTypeId(dto.getProjectTypeId());
        search.setRecordCategory(dto.getRecordCategory());
        search.setStartTime(dto.getStartTime());
        search.setEndTime(dto.getEndTime());
        search.setYear(dto.getYear());
        // 只查询有序 ID，详情和表单数据由后续导出链路按批次加载，避免导出任务先占满 JVM 内存。
        List<Long> recordIds = projectDeclarationService.getMmsUserCommitRecordIds(task.getShId(), task.getUserId(), search);
        AssertUtils.error(recordIds == null || recordIds.isEmpty(), "没有可导出记录");
        RecordSearchDto searchDto = new RecordSearchDto();
        searchDto.setShId(task.getShId());
        searchDto.setDeclarationId(dto.getDeclarationId());
        searchDto.setRecordIds(recordIds);
        searchDto.setKeyword(dto.getKeyword());
        searchDto.setProjectTypeId(dto.getProjectTypeId());
        searchDto.setStartTime(search.getStartTime());
        searchDto.setEndTime(search.getEndTime());
        return Boolean.TRUE.equals(dto.getNeedAttachments())
                // 带附件模式必须同时包含 XLSX 和全部可导出附件，不能只生成附件压缩包。
                ? projectDeclarationService.exportMmsRecordPackage(searchDto, task.getId())
                : projectDeclarationService.exportRecordFormAnswer(searchDto);
    }

    @Override
    public String getTaskType() {
        return TaskTypeEnum.DECLARE_MMS_RECORD_EXPORT.getType();
    }
}
