package com.shy.db.handler.strategy;

import com.shy.common.bo.ExportTaskBo;
import com.shy.common.dto.export.KnowledgeRaceExportDto;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.JsonUtils;
import com.shy.db.entity.XhyExportTask;
import com.shy.common.export.strategy.ExportTaskStrategy;
import com.shy.db.service.KnowledgeRaceService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
public class KnowledgeRaceExportStrategy implements ExportTaskStrategy {

    @Resource
    private KnowledgeRaceService knowledgeRaceService;

    @Override
    public String execute(ExportTaskBo task) throws Exception {
        KnowledgeRaceExportDto knowledgeRaceExportDto = JsonUtils.jsonToPojo(task.getReqParams(), KnowledgeRaceExportDto.class);
        AssertUtils.error(knowledgeRaceExportDto == null, "参数错误");
        return knowledgeRaceService.exportRankList(knowledgeRaceExportDto);
    }

    @Override
    public String getTaskType() {
        return TaskTypeEnum.KNOWLEDGE_RACE_EXPORT.getType();
    }
}
