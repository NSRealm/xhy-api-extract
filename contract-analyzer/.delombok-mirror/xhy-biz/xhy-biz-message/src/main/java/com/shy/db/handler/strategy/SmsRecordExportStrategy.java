package com.shy.db.handler.strategy;

import com.shy.common.bo.ExportTaskBo;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.export.strategy.ExportTaskStrategy;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.JsonUtils;
import com.shy.common.vo.SmsRecordReqVo;
import com.shy.db.service.SmsService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Date;

/**
 * 短信发送记录导出策略
 */
@Component
public class SmsRecordExportStrategy implements ExportTaskStrategy {

    @Resource
    private SmsService smsService;

    @Override
    public String execute(ExportTaskBo task) throws Exception {
        SmsRecordReqVo reqVo = JsonUtils.jsonToPojo(task.getReqParams(), SmsRecordReqVo.class);
        AssertUtils.error(reqVo == null, "参数错误");

        Integer shId = reqVo.getShId();
        Integer type = reqVo.getType();
        String mobile = reqVo.getMobile();
        Integer result = reqVo.getResult();
        Date startTime = reqVo.getStartTime();
        Date endTime = reqVo.getEndTime();

        return smsService.exportRecords(shId, type, mobile, result, startTime, endTime);
    }

    @Override
    public String getTaskType() {
        return TaskTypeEnum.SMS_RECORD_EXPORT.getType();
    }
}

