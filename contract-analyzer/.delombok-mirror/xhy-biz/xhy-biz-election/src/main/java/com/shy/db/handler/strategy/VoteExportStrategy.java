package com.shy.db.handler.strategy;

import com.shy.common.bo.ExportTaskBo;
import com.shy.common.dto.export.VoteExportDto;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.JsonUtils;
import com.shy.db.entity.XhyExportTask;
import com.shy.common.export.strategy.ExportTaskStrategy;
import com.shy.db.service.VoteService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
public class VoteExportStrategy implements ExportTaskStrategy {

    @Resource
    private VoteService voteService;

    @Override
    public String execute(ExportTaskBo task) throws Exception {
        VoteExportDto voteExportDto = JsonUtils.jsonToPojo(task.getReqParams(), VoteExportDto.class);
        AssertUtils.error(voteExportDto == null, "参数错误");
        return voteService.export(voteExportDto);
    }

    @Override
    public String getTaskType() {
        return TaskTypeEnum.VOTE_EXPORT.getType();
    }
}
