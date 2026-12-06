package com.shy.db.handler.strategy;

import com.shy.common.bo.ExportTaskBo;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.export.strategy.ExportTaskStrategy;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.JsonUtils;
import com.shy.db.bo.MemberSearchBo;
import com.shy.db.service.MemberService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 会员导出策略
 */
@Component
public class OfferExportStrategy extends MemberExportStrategy {

    @Override
    public String getTaskType() {
        return TaskTypeEnum.OFFER_EXPORT.getType();
    }
    
}
