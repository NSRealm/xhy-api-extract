package com.shy.db.handler.strategy;

import com.shy.common.bo.ExportTaskBo;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.export.strategy.ExportTaskStrategy;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.JsonUtils;
import com.shy.db.dto.ClassHourExportDto;
import com.shy.db.service.MemberClassHourService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 学时汇总异步导出。筛选条件在提交任务时落库，执行时不再读当前页面。
 */
@Component
public class ClassHourExportStrategy implements ExportTaskStrategy {

    @Resource
    private MemberClassHourService memberClassHourService;

    @Override
    public String execute(ExportTaskBo task) throws Exception {
        ClassHourExportDto dto = JsonUtils.jsonToPojo(task.getReqParams(), ClassHourExportDto.class);
        AssertUtils.error(dto == null || dto.getShId() == null, "参数错误");
        return memberClassHourService.excelExport(dto.getShId(), dto.getYear(), dto.getUsername());
    }

    @Override
    public String getTaskType() {
        return TaskTypeEnum.CLASS_HOUR_EXPORT.getType();
    }
}
