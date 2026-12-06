package com.shy.db.service;

import com.shy.common.dto.ProcessTemplateCopyDto;
import com.shy.common.process.enums.ProcessNodeTypeEnum;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.XhyProcessNodeMapper;
import com.shy.db.dao.XhyProcessTemplateMapper;
import com.shy.db.entity.XhyProcessNode;
import com.shy.db.entity.XhyProcessTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import javax.annotation.Resource;
import java.util.*;

/** 独立复制节点表单的流程复制入口，仅由需要此行为的业务调用。 */
@Service
public class ProcessTemplateCopyService {
    @Resource
    private ProcessTemplateService templateService;
    @Resource
    private XhyProcessNodeMapper nodeMapper;
    @Resource
    private XhyProcessTemplateMapper templateMapper;
    @Resource
    private FormDefinitionCopyService formCopyService;
    @Resource
    private TransactionTemplate transactionTemplate;

    public Integer createTemplateCopy(ProcessTemplateCopyDto dto) {
        XhyProcessTemplate template = templateMapper.selectByPrimaryKey(dto.getTemplateId());
        AssertUtils.error(template == null || !Objects.equals(dto.getShId(), template.getShId())
                || Boolean.TRUE.equals(template.getDeleted()), "流程模板不存在");
        List<XhyProcessNode> nodes = templateService.findNodesByTemplateId(dto.getShId(), dto.getTemplateId(), null);
        Map<Long, Long> sources = new LinkedHashMap<>();
        Map<Long, Integer> uses = new HashMap<>();
        for (XhyProcessNode node : nodes) {
            Long sourceId = node.getFormId() != null ? node.getFormId() : node.getBackupFormId();
            if (sourceId != null) {
                sources.put(node.getId(), sourceId);
                if (ProcessNodeTypeEnum.supportsNodeForm(node.getType())) {
                    uses.put(node.getId(), 1);
                } else if (ProcessNodeTypeEnum.isExpertNode(node.getType())) {
                    uses.put(node.getId(), 3);
                }
            }
        }
        // 先处理 COS 文件，再进入本地事务原子保存表单定义和新流程。
        FormDefinitionCopyService.CopyBatch copies = formCopyService.createCopies(dto.getShId(), sources, uses,
                dto.getFieldIdMap(), dto.getPageIdMap());
        return transactionTemplate.execute(status -> {
            formCopyService.saveCopies(copies);
            template.setId(null);
            templateMapper.insertSelective(template);
            Map<Long, Long> nodeIds = new HashMap<>();
            nodes.forEach(node -> nodeIds.put(node.getId(), SequenceUtils.getLongSequence()));
            for (XhyProcessNode node : nodes) {
                Long copiedForm = copies.getFormIds().get(node.getId());
                boolean configured = node.getFormId() != null;
                node.setId(nodeIds.get(node.getId()));
                node.setTemplateId(template.getId());
                node.setFormId(configured ? copiedForm : null);
                node.setBackupFormId(configured ? null : copiedForm);
                node.setPassId(nodeIds.get(node.getPassId()));
                node.setRejectId(nodeIds.get(node.getRejectId()));
                // forkNodes 未参与现有流转计算，保留原配置；实际流转引用为 passId/rejectId。
            }
            if (!nodes.isEmpty()) {
                nodeMapper.batchInsertSelectiveWithoutGeneratedKeys(nodes);
            }
            return template.getId();
        });
    }
}
