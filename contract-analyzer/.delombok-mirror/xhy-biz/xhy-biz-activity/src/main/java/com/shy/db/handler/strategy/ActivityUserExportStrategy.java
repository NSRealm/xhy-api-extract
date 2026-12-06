package com.shy.db.handler.strategy;

import com.shy.common.bo.ExportTaskBo;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.JsonUtils;
import com.shy.db.bo.SignUpSearchBo;
import com.shy.db.dto.SignUpSearchDto;
import com.shy.db.entity.XhyExportTask;
import com.shy.common.export.strategy.ExportTaskStrategy;
import com.shy.db.service.ActivityUserService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
public class ActivityUserExportStrategy implements ExportTaskStrategy {

    @Resource
    private ActivityUserService activityUserService;

    @Override
    public String execute(ExportTaskBo task) throws Exception {
        SignUpSearchDto signUpSearchDto = JsonUtils.jsonToPojo(task.getReqParams(), SignUpSearchDto.class);
        AssertUtils.error(signUpSearchDto == null, "参数错误");
        SignUpSearchBo searchBo = new SignUpSearchBo();
        BeanUtils.copyProperties(signUpSearchDto, searchBo);
        return activityUserService.activityUserListForExport(searchBo, task.getId(), true);
    }

    @Override
    public String getTaskType() {
        return TaskTypeEnum.ACTIVITY_USER_EXPORT.getType();
    }
}
