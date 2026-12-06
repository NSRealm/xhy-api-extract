package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.bo.FormPageBo;
import com.shy.common.process.dto.FinishExpertSignDto;
import com.shy.common.process.dto.ProcessAuditDto;
import com.shy.common.process.dto.ProcessBatchAuditDto;
import com.shy.common.process.enums.ProcessNodeTypeEnum;
import com.shy.common.util.JsonUtils;
import com.shy.db.entity.XhyProcess;
import com.shy.db.entity.XhyProcessNode;
import com.shy.db.process.pipeline.ProcessApplicationService;
import com.shy.db.process.pipeline.ProcessStatusGuard;
import com.shy.db.service.ProcessAuditService;
import com.shy.db.service.ProcessInstanceService;
import com.shy.db.service.ProcessTemplateService;
import com.shy.db.vo.ProcessAuditResultVo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;

/**
 * {@link ProcessAuditService} 默认实现。
 * <p>
 * 全部入口已切至 Pipeline 引擎。
 */
@Service
public class ProcessAuditServiceImpl implements ProcessAuditService {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Resource
    private ProcessInstanceService processInstanceService;
    @Resource
    private ProcessTemplateService processTemplateService;
    @Resource
    private ProcessApplicationService applicationService;

    // ──────────────── audit ────────────────

    @Transactional(rollbackFor = Exception.class)
    @Override
    public ProcessAuditResultVo audit(ProcessAuditDto auditDto) {
        logger.info("===============流程审批：{}", JsonUtils.objectToJson(auditDto));
        return applicationService.audit(auditDto);
    }

    // ──────────────── admin terminate ────────────────

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void adminTerminate(ProcessAuditDto dto, Long operatorUserId) {
        logger.info("===============管理员终止流程：operator={} dto={}",
                operatorUserId, JsonUtils.objectToJson(dto));
        applicationService.adminTerminate(dto, operatorUserId);
    }

    // ──────────────── batchAudit ────────────────

    @Override
    public void batchAudit(ProcessBatchAuditDto processAuditDto) {
        if (CollUtil.isEmpty(processAuditDto.getProcessIds())) {
            throw new ValidateException("批量审核缺少流程实例 id");
        }
        LinkedHashSet<Long> idSet = new LinkedHashSet<>();
        for (Long id : processAuditDto.getProcessIds()) {
            if (id == null) {
                throw new ValidateException("批量审核 processId 不能为 null");
            }
            idSet.add(id);
        }

        Integer shId = processAuditDto.getShId();
        List<XhyProcess> processList = processInstanceService.findByIds(shId, new ArrayList<>(idSet));
        if (processList.size() != idSet.size()) {
            throw new ValidateException("批量审核必须为同一流程模板且处于同一审批节点（存在无效的流程 id 或未查询到实例）");
        }
        for (XhyProcess p : processList) {
            if (!Objects.equals(p.getShId(), shId)) {
                throw new ValidateException("批量审核必须为同一流程模板且处于同一审批节点（shId与流程实例不一致）");
            }
        }

        XhyProcess first = processList.get(0);
        Long nodeId = first.getNodeId();

        for (XhyProcess p : processList) {
            // 批量入口先整体拦掉已结束的流程：循环内逐条 audit 会因其中一条失败而留下部分已提交（本方法无事务）
            ProcessStatusGuard.requireAuditing(p, "批量审核的流程中存在已结束的流程，请刷新后重试");
            if (!Objects.equals(p.getProcessTemplateId(), first.getProcessTemplateId())) {
                throw new ValidateException("批量审核必须为同一流程模板且处于同一审批节点（流程模板不一致）");
            }
            if (!Objects.equals(p.getNodeId(), nodeId)) {
                throw new ValidateException("批量审核必须为同一流程模板且处于同一审批节点（当前审批节点不一致）");
            }
            if (!Objects.equals(p.getProcessType(), first.getProcessType())) {
                throw new ValidateException("批量审核必须为同一流程模板且处于同一审批节点（流程类型不一致）");
            }
        }
        if (processAuditDto.getCurNodeId() != null && !Objects.equals(nodeId, processAuditDto.getCurNodeId())) {
            throw new ValidateException("传入的当前节点 id 与该批流程实例所在节点不一致");
        }

        XhyProcessNode node = processTemplateService.getNodeById(nodeId);
        if (node == null) {
            logger.error("未找到流程节点信息,nodeId:{}", nodeId);
            throw new ValidateException("未找到流程节点信息");
        }
        if (!ProcessNodeTypeEnum.supportsBatchAudit(node.getType())) {
            logger.error("该节点不支持批量操作,nodeType:{},nodeName:{}", node.getType(), node.getName());
            throw new ValidateException("该节点不支持批量操作（" + node.getName() + " / " + node.getType() + "）");
        }
        // 节点表单配了审核表模板时，单条审核会强制要求随本次提交套打后的审核表；而批量入参
        // （ProcessBatchAuditDto）没有审核表文件字段，逐条复用必然报「请上传审核表」。
        // 故与单条审核复用同一判定口径，在进入循环前拦下，避免用户填完表单才失败。
        if (applicationService.requiresAuditSheet(first, node)) {
            logger.warn("节点已配置审核表模板，不支持批量审核,shId:{},nodeId:{},nodeName:{}",
                    shId, nodeId, node.getName());
            throw new ValidateException("当前节点已配置审核表模板，需逐条审核，暂不支持批量操作");
        }

        List<FormPageBo> sharedPages = processAuditDto.getPageAnswers();

        for (XhyProcess process : processList) {
            ProcessAuditDto auditDto = new ProcessAuditDto();
            auditDto.setProcessId(process.getId());
            auditDto.setSubjectId(process.getSubjectId());
            auditDto.setShId(process.getShId());
            auditDto.setFormId(processAuditDto.getFormId());
            auditDto.setAuditStatus(processAuditDto.getAuditStatus());
            auditDto.setAuditRemark(processAuditDto.getAuditRemark());
            auditDto.setAuditResultType(processAuditDto.getAuditResultType());
            auditDto.setUserId(processAuditDto.getUserId());
            auditDto.setSignUrl(processAuditDto.getSignUrl());
            auditDto.setAuditCompany(processAuditDto.getAuditCompany());
            auditDto.setIsChecker(processAuditDto.getIsChecker());
            auditDto.setResultTypeId(processAuditDto.getResultTypeId());
            auditDto.setCurNodeId(processAuditDto.getCurNodeId() != null ? processAuditDto.getCurNodeId() : nodeId);
            auditDto.setRejectFieldMarks(processAuditDto.getRejectFieldMarks());
            auditDto.setNodeType(node.getType());
            auditDto.setPageAnswers(sharedPages);
            auditDto.setAnswer(processAuditDto.getAnswer());
            applicationService.audit(auditDto);
        }
    }

    // ──────────────── batchFinish ────────────────

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchFinish(ProcessBatchAuditDto processAuditDto, Long userId) {
        if (CollUtil.isEmpty(processAuditDto.getProcessIds())) {
            throw new ValidateException("批量结束缺少流程实例 id");
        }
        LinkedHashSet<Long> idSet = new LinkedHashSet<>(processAuditDto.getProcessIds());
        if (idSet.contains(null)) {
            throw new ValidateException("批量结束 processId 不能为 null");
        }
        List<XhyProcess> processes = processInstanceService.findByIds(processAuditDto.getShId(),
                new ArrayList<>(idSet));
        if (processes.size() != idSet.size()) {
            throw new ValidateException("批量结束包含无效的流程实例");
        }
        // 与 batchAudit 一致：即使调用方未传 curNodeId，也必须同模板、同类型、同节点，
        // 否则一次请求可跨模板批量终止任意节点的流程
        XhyProcess first = processes.get(0);
        Long baseNodeId = processAuditDto.getCurNodeId() == null ? first.getNodeId() : processAuditDto.getCurNodeId();
        for (XhyProcess process : processes) {
            // 已结束的流程不允许再终止：提前整批拦下，避免循环中途失败（业务回调已执行一半）
            ProcessStatusGuard.requireAuditing(process, "批量结束的流程中存在已结束的流程，请刷新后重试");
            if (!Objects.equals(process.getShId(), processAuditDto.getShId())
                    || !Objects.equals(process.getNodeId(), baseNodeId)) {
                throw new ValidateException("批量结束的流程已不在指定节点");
            }
            if (!Objects.equals(process.getProcessTemplateId(), first.getProcessTemplateId())
                    || !Objects.equals(process.getProcessType(), first.getProcessType())) {
                throw new ValidateException("批量结束必须为同一流程模板且处于同一审批节点");
            }
            ProcessAuditDto dto = ProcessAuditDto.builder()
                    .processId(process.getId())
                    .shId(processAuditDto.getShId())
                    .userId(userId)
                    .auditStatus(processAuditDto.getAuditStatus())
                    .auditRemark(processAuditDto.getAuditRemark())
                    .auditResultType(processAuditDto.getAuditResultType())
                    .build();
            applicationService.adminTerminate(dto, userId);
        }
    }


    // ──────────────── processRollback ────────────────

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void processRollback(Long userId, Long processId) {
        applicationService.rollback(userId, processId);
    }

    // ──────────────── 团队管理 ────────────────

    @Override
    public void finishExpertSign(FinishExpertSignDto dto) {
        ProcessAuditDto auditDto = ProcessAuditDto.builder()
                .shId(dto.getShId())
                .processId(dto.getProcessId())
                .userId(dto.getUserId())
                .auditStatus(dto.getAuditStatus())
                .auditRemark(dto.getAuditRemark())
                .auditResultType(dto.getAuditResultType())
                .resultTypeId(dto.getResultTypeId())
                .curNodeId(dto.getNodeId())
                .nodeType(ProcessNodeTypeEnum.EXPERT_SIGN.getCode())
                .build();
        applicationService.audit(auditDto);
    }

    @Override
    public void batchAuditCert(List<Long> processIds, Integer auditStatus,
                                String rejectReason, Long userId, Integer shId) {
        for (Long processId : processIds) {
            ProcessAuditDto auditDto = new ProcessAuditDto(processId, userId, auditStatus, rejectReason);
            // 带上当前登录协会，audit 内会校验流程实例归属，防止跨协会批量审核
            auditDto.setShId(shId);
            applicationService.audit(auditDto);
        }
    }
}
