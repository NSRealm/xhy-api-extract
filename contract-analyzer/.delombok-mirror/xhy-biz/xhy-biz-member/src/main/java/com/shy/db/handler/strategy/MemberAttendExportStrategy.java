package com.shy.db.handler.strategy;

import com.shy.common.bo.ExportTaskBo;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.export.strategy.ExportTaskStrategy;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.JsonUtils;
import com.shy.db.bo.UserAttendExportSearchBo;
import com.shy.db.service.UserAttendService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 按会员列表筛选条件导出会员动态
 */
@Component
public class MemberAttendExportStrategy implements ExportTaskStrategy {

    @Resource
    private UserAttendService userAttendService;

    @Override
    public String execute(ExportTaskBo task) throws Exception {
        UserAttendExportSearchBo params = JsonUtils.jsonToPojo(task.getReqParams(), UserAttendExportSearchBo.class);
        AssertUtils.error(params == null, "参数错误");
        return userAttendService.exportBySearch(params, task.getUserId());
    }

    @Override
    public String getTaskType() {
        return TaskTypeEnum.MEMBER_ATTEND_EXPORT.getType();
    }
}
