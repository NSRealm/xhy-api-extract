package com.shy.db.handler.strategy;

import com.shy.common.bo.ExportTaskBo;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.JsonUtils;
import com.shy.db.bo.MemberSearchBo;
import com.shy.db.entity.XhyExportTask;
import com.shy.common.export.strategy.ExportTaskStrategy;
import com.shy.db.service.MemberService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 会员导出策略
 */
@Component
public class MemberExportStrategy implements ExportTaskStrategy {
    
    @Resource
    private MemberService memberService;
    
    @Override
    public String execute(ExportTaskBo task) throws Exception {
        MemberSearchBo memberSearchBo = JsonUtils.jsonToPojo(task.getReqParams(), MemberSearchBo.class);
        AssertUtils.error(memberSearchBo == null, "参数错误");
        return memberService.exportMemberInfo(memberSearchBo, memberSearchBo.getExportType(), task);
    }
    
    @Override
    public String getTaskType() {
        return TaskTypeEnum.MEMBER_EXPORT.getType();
    }
    
}
