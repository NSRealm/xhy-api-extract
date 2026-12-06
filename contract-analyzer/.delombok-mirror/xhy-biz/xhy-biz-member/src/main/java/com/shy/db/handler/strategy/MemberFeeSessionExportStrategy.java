package com.shy.db.handler.strategy;

import com.shy.common.bo.ExportTaskBo;
import com.shy.common.dto.export.MemberFeeExportDto;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.export.strategy.ExportTaskStrategy;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.JsonUtils;
import com.shy.db.service.StatMemberFeeService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 会费缴纳统计（按届）导出策略
 */
@Component
public class MemberFeeSessionExportStrategy implements ExportTaskStrategy {

    @Resource
    private StatMemberFeeService statMemberFeeService;

    @Override
    public String execute(ExportTaskBo task) throws Exception {
        // 任务参数在提交时落库，保证导出用的是提交时刻的筛选条件
        MemberFeeExportDto dto = JsonUtils.jsonToPojo(task.getReqParams(), MemberFeeExportDto.class);
        AssertUtils.error(dto == null, "参数错误");
        return statMemberFeeService.exportPayListByDuration(dto);
    }

    @Override
    public String getTaskType() {
        return TaskTypeEnum.MEMBER_FEE_SESSION_EXPORT.getType();
    }
}
