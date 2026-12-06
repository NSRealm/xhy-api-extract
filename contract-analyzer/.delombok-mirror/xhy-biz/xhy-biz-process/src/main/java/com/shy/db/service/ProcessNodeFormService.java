package com.shy.db.service;

import com.shy.common.bo.FormBo;
import com.shy.common.process.ProcessNodeBo;
import com.shy.common.process.enums.ProcessNodeTypeEnum;
import com.shy.common.util.AssertUtils;
import com.shy.db.dao.XhyProcessNodeMapper;
import com.shy.db.entity.XhyForm;
import com.shy.db.entity.XhyProcessNode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Objects;

/** 普通节点表单引用的原子维护；项目归属由业务服务校验后传入。 */
@Service
public class ProcessNodeFormService {
    @Resource
    private XhyProcessNodeMapper nodeMapper;
    @Resource
    private FormService formService;
    @Resource
    private ProcessTemplateService templateService;

    @Transactional(rollbackFor = Exception.class)
    public FormBo saveNodeForm(Integer shId, Integer templateId, Long nodeId) {
        XhyProcessNode node = lockNode(shId, templateId, nodeId);
        Long formId = node.getFormId();
        // 取消仅暂存引用，重新配置必须先恢复，不能重复新建私有表单。
        if (formId == null) {
            formId = node.getBackupFormId();
            if (formId == null) {
                formId = formService.createForm(shId, 1, node.getName());
            }
        }
        XhyForm form = formService.getForm(formId);
        AssertUtils.error(form == null || Boolean.TRUE.equals(form.getDeleted())
                || !Objects.equals(shId, form.getShId()), "原表单不存在，请联系秘书处处理");
        nodeMapper.updateNodeFormReference(shId, nodeId, formId, null);
        FormBo result = new FormBo();
        result.setFormId(formId);
        result.setTitle(form.getTitle());
        result.setUseTo(form.getUseTo());
        result.setShId(shId);
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    public void delNodeForm(Integer shId, Integer templateId, Long nodeId) {
        XhyProcessNode node = lockNode(shId, templateId, nodeId);
        // 重复取消不写入空备份；显式 SQL 可真正将当前引用置 NULL。
        if (node.getFormId() != null) {
            nodeMapper.updateNodeFormReference(shId, nodeId, null, node.getFormId());
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateNodeConfiguration(ProcessNodeBo config) {
        XhyProcessNode node = lockNode(config.getShId(), config.getTemplateId(), config.getId());
        // 普通字段的整表保存不得用旧页面覆盖取消/恢复后的引用状态。
        config.setFormId(node.getFormId());
        config.setBackupFormId(node.getBackupFormId());
        templateService.updateProcessNode(config);
    }

    /** 节点配置页的 Word 操作必须仍指向当前私有表单。 */
    public void validateTemplateForm(Integer shId, Long nodeId, Long formId) {
        XhyProcessNode node = templateService.getNodeById(nodeId);
        AssertUtils.error(node == null || Boolean.TRUE.equals(node.getDeleted())
                || !Objects.equals(node.getShId(), shId) || !Objects.equals(node.getFormId(), formId)
                || !ProcessNodeTypeEnum.supportsNodeForm(node.getType()), "节点表单配置已变更，请刷新");
        XhyForm form = formService.getForm(formId);
        AssertUtils.error(form == null || Boolean.TRUE.equals(form.getDeleted())
                || !Objects.equals(form.getShId(), shId) || !Objects.equals(form.getUseTo(), 1),
                "当前表单不支持节点模板配置");
    }

    private XhyProcessNode lockNode(Integer shId, Integer templateId, Long nodeId) {
        AssertUtils.error(shId == null || templateId == null || nodeId == null, "节点参数不完整");
        XhyProcessNode node = nodeMapper.lockNodeForm(shId, nodeId);
        AssertUtils.error(node == null || !Objects.equals(templateId, node.getTemplateId()),
                "流程节点不存在或不属于当前申报");
        AssertUtils.error(!ProcessNodeTypeEnum.supportsNodeForm(node.getType()), "当前节点不支持配置普通表单");
        return node;
    }
}
