package com.shy.db.handler.strategy;

import com.shy.common.bo.ExportTaskBo;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.util.JsonUtils;
import com.shy.db.bo.UserSearchBo;
import com.shy.db.entity.XhyExportTask;
import com.shy.common.export.strategy.ExportTaskStrategy;
import com.shy.db.service.UserService;
import com.shy.db.service.MemberUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
public class UserExportStrategy implements ExportTaskStrategy {
    @Autowired
    private MemberUserService MemberUserService;



    @Resource
    private UserService userService;

    @Override
    public String execute(ExportTaskBo task) throws Exception {
        UserSearchBo userSearchBo = JsonUtils.jsonToPojo(task.getReqParams(), UserSearchBo.class);
        return MemberUserService.exportPersonList(userSearchBo, task.getId());
    }

    @Override
    public String getTaskType() {
        return TaskTypeEnum.USER_EXPORT.getType();
    }
}
