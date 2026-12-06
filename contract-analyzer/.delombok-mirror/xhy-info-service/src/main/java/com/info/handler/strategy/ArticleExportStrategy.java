package com.info.handler.strategy;

import com.info.service.ArticleService;
import com.shy.common.bo.ExportTaskBo;
import com.shy.common.dto.export.ArticleExportDto;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.export.strategy.ExportTaskStrategy;
import com.shy.common.util.JsonUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author lxl
 * @Description
 * @createTime 2025年10月20日 17:43:00
 */
@Component
public class ArticleExportStrategy implements ExportTaskStrategy {

    @Autowired
    private ArticleService articleService;

    @Override
    public String execute(ExportTaskBo task) {
        ArticleExportDto exportDto = JsonUtils.jsonToPojo(task.getReqParams(), ArticleExportDto.class);
        return articleService.exportArticles(exportDto, task.getId(), null);
    }

    @Override
    public String getTaskType() {
        return TaskTypeEnum.ARTICLE_EXPORT.getType();
    }

}
