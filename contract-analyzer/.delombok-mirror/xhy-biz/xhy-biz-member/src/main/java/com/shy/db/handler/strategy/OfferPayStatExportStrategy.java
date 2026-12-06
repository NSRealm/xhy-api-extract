package com.shy.db.handler.strategy;

import com.shy.common.bo.ExportTaskBo;
import com.shy.common.dto.export.OfferPayStatExportDto;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.export.strategy.ExportTaskStrategy;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.JsonUtils;
import com.shy.db.service.MemberOfferPayStatService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 任职缴费统计导出策略（task4160）。
 */
@Component
public class OfferPayStatExportStrategy implements ExportTaskStrategy {

    @Resource
    private MemberOfferPayStatService memberOfferPayStatService;

    @Override
    public String execute(ExportTaskBo task) throws Exception {
        // 任务参数在提交时落库，导出按提交时刻的机构/关键字执行
        OfferPayStatExportDto dto = JsonUtils.jsonToPojo(task.getReqParams(), OfferPayStatExportDto.class);
        AssertUtils.error(dto == null, "参数错误");
        return memberOfferPayStatService.export(dto);
    }

    @Override
    public String getTaskType() {
        return TaskTypeEnum.OFFER_PAY_STAT_EXPORT.getType();
    }
}
