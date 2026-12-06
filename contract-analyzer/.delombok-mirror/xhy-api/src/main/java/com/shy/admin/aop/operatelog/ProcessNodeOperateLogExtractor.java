package com.shy.admin.aop.operatelog;

import com.shy.common.enums.AdminOperateEnum;
import com.shy.common.process.ProcessNodeBo;
import com.shy.db.entity.XhyProcessTemplate;
import com.shy.db.service.ProcessTemplateService;
import com.shy.common.interceptor.OperateLog.AbstractOperateLogContentExtractor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Set;

/**
 * 流程节点相关操作日志内容提取
 */
@Component
@Order(100)
public class ProcessNodeOperateLogExtractor extends AbstractOperateLogContentExtractor<ProcessNodeBo> {

    private static final Set<AdminOperateEnum> SUPPORTED = Collections.singleton(AdminOperateEnum.EDIT_PROCESS_NODE);

    @Autowired
    private ProcessTemplateService processTemplateService;

    @Override
    public Set<AdminOperateEnum> supportedOperates() {
        return SUPPORTED;
    }

    @Override
    protected String doExtract(AdminOperateEnum operate, ProcessNodeBo param) {
        XhyProcessTemplate template = processTemplateService.getById(param.getTemplateId());
        return (template != null ? template.getName() : "") + " - " + param.getName();
    }
}
