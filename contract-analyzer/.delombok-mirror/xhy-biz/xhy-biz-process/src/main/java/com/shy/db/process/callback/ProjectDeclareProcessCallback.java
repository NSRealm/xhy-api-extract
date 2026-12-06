package com.shy.db.process.callback;

import cn.hutool.core.collection.CollUtil;
import com.shy.common.client.DeclareClient;
import com.shy.common.process.dto.ProcessAuditDto;
import com.shy.common.process.enums.ProcessNodeTypeEnum;
import com.shy.common.process.enums.ProcessTypeEnum;
import com.shy.common.vo.DeclareRecordVo;
import com.shy.db.entity.XhyProcessNode;
import com.shy.db.service.ProcessTemplateService;
import com.shy.db.spi.process.ProcessCallbackSpi;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;

/**
 * 项目申报流程回调（补充 getBizInfo 效果：审批前置 auditCompany）。
 * <p>
 * 注意：审批通过/驳回的副作用已由 {@code BusinessCallbackListener} 直连 Feign 处理，
 * 本类只覆写 {@link #prepareAuditDto}。
 *
 * @author lxl
 * @since 2026-06-16
 */
@Component
public class ProjectDeclareProcessCallback implements ProcessCallbackSpi {

    @Resource
    private DeclareClient declareClient;
    @Resource
    private ProcessTemplateService processTemplateService;

    @Override
    public int processType() {
        return ProcessTypeEnum.PROJECT_APPLY.getType();
    }

    /**
     * 审批前填充 auditCompany：查询申报记录中的审核单位，避免 COMPANY_AUDIT 节点被误跳过。
     * <p>
     * 等价旧 {@code ProjectDeclareProcess.getBizInfo()}。
     */
    @Override
    public void prepareAuditDto(ProcessAuditDto auditDto, Long subjectId, Integer templateId) {
        if (templateId == null) {
            return;
        }
        List<XhyProcessNode> nodes = processTemplateService.findNodesByTemplateId(
                auditDto.getShId(), templateId, null,
                Collections.singletonList(ProcessNodeTypeEnum.COMPANY_AUDIT.getCode()));
        if (CollUtil.isNotEmpty(nodes)) {
            DeclareRecordVo record = declareClient.getRecordById(subjectId);
            if (record != null) {
                auditDto.setAuditCompany(record.getAuditCompany());
            }
        }
    }

    @Override
    public void onApproved(Integer shId, Long subjectId, String remark) {
        declareClient.modifyRecordStatus(subjectId, 2, remark);
    }

    @Override
    public void onRejected(Integer shId, Long subjectId, String remark) {
        declareClient.modifyRecordStatus(subjectId, -3, remark);
    }

}
