package com.shy.db.handler.strategy;

import com.shy.common.bo.ExportTaskBo;
import com.shy.common.dto.export.ActivityCompanyStatExportDto;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.JsonUtils;
import com.shy.common.export.strategy.ExportTaskStrategy;
import com.shy.db.service.SignUpUserService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 参会者列表「单位视图」导出策略：按当前筛选（关键字 + 会员等级）导出单位维度汇总。
 */
@Component
public class ActivityCompanyStatExportStrategy implements ExportTaskStrategy {

    @Resource
    private SignUpUserService signUpUserService;

    @Override
    public String execute(ExportTaskBo task) throws Exception {
        ActivityCompanyStatExportDto exportDto = JsonUtils.jsonToPojo(task.getReqParams(), ActivityCompanyStatExportDto.class);
        AssertUtils.error(exportDto == null, "参数错误");
        return signUpUserService.exportCompanySignStat(exportDto);
    }

    @Override
    public String getTaskType() {
        return TaskTypeEnum.ACTIVITY_COMPANY_STAT_EXPORT.getType();
    }
}
