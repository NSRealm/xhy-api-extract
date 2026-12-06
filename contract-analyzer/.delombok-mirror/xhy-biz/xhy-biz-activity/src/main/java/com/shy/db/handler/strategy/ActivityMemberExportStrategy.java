package com.shy.db.handler.strategy;

import com.shy.common.bo.ExportTaskBo;
import com.shy.common.dto.export.ActivityMemberExportDto;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.JsonUtils;
import com.shy.db.entity.XhyExportTask;
import com.shy.common.export.strategy.ExportTaskStrategy;
import com.shy.db.service.SignUpUserService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 作品委托导出策略
 */
@Component
public class ActivityMemberExportStrategy implements ExportTaskStrategy {
    
    @Resource
    private SignUpUserService signUpUserService;
    
    @Override
    public String execute(ExportTaskBo task) throws Exception {
        ActivityMemberExportDto activityMemberExportDto = JsonUtils.jsonToPojo(task.getReqParams(), ActivityMemberExportDto.class);
        AssertUtils.error(activityMemberExportDto == null, "参数错误");
        return signUpUserService.exportSignUpMember(activityMemberExportDto);
    }
    
    @Override
    public String getTaskType() {
        return TaskTypeEnum.ACTIVITY_MEMBER_EXPORT.getType();
    }
}
