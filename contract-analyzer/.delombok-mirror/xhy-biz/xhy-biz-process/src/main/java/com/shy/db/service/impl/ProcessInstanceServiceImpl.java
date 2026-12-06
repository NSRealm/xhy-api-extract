package com.shy.db.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.dto.AssignExpertDto;
import com.shy.common.dto.ProcessDetail;
import com.shy.common.process.ProcessBo;
import com.shy.common.process.ProcessNodeAuditBo;
import com.shy.common.process.ProcessNodeBo;
import com.shy.common.process.enums.ProcessNodeTypeEnum;
import com.shy.common.process.enums.ProcessStatusEnum;
import com.shy.common.process.enums.ProcessUserTypeEnum;
import com.shy.common.util.SequenceUtils;
import com.shy.common.vo.DeclareDataVo;
import com.shy.common.vo.ProcessRecordVo;
import com.shy.db.dao.XhyProcessLogMapper;
import com.shy.db.dao.XhyProcessMapper;
import com.shy.db.entity.XhyProcess;
import com.shy.db.entity.XhyProcessLog;
import com.shy.db.entity.XhyProcessNode;
import com.shy.db.service.support.ProcessDetailSupport;
import com.shy.db.service.ProcessInstanceService;
import com.shy.db.service.support.ProcessInstanceSupport;
import com.shy.db.service.ProcessTemplateService;
import com.shy.db.util.ZPExample;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * {@link ProcessInstanceService} 默认实现。
 */
@Service
public class ProcessInstanceServiceImpl implements ProcessInstanceService {

    @Resource
    private XhyProcessMapper processMapper;
    // 流程主体薄读写已下沉到 ProcessInstanceSupport（只依赖 mapper）：本类与环内调用方共用一份实现（#4049 环2）
    @Resource
    private ProcessInstanceSupport processInstanceSupport;
    @Resource
    private XhyProcessLogMapper processLogMapper;
    @Resource
    private ProcessTemplateService processTemplateService;
    @Resource
    private ProcessDetailSupport processDetailSupport;

    @Override
    public void addProcess(XhyProcess process) {
        processInstanceSupport.addProcess(process);
    }

    @Override
    public XhyProcess findProcessById(Long processId) {
        return processInstanceSupport.findProcessById(processId);
    }

    @Override
    public void modifyProcess(XhyProcess process) {
        processInstanceSupport.modifyProcess(process);
    }

    @Override
    public List<XhyProcess> findByIds(Integer shId, List<Long> processIds) {
        return processInstanceSupport.findByIds(shId, processIds);
    }

    @Override
    public List<Long> findProcessIdsBySubjectIds(Integer shId, Integer processType, List<Long> subjectIds) {
        if (shId == null || processType == null || subjectIds == null || subjectIds.isEmpty()) {
            return Collections.emptyList();
        }
        ZPExample example = new ZPExample(XhyProcess.class);
        example.and().andEqualTo("shId", shId)
                .andEqualTo("processType", processType)
                .andEqualTo("deleted", false)
                .andIn("subjectId", subjectIds);
        return processMapper.selectByExample(example).stream().map(XhyProcess::getId).collect(Collectors.toList());
    }

    @Override
    public void delete(Long processId) {
        processMapper.logicDeleteById(processId);
    }

    @Override
    public void modifyProcessStatus(Long processId, int status) {
        XhyProcess process = processMapper.selectByPrimaryKey(processId);
        process.setId(processId);
        process.setProcessStatus(status);

        if (status == ProcessStatusEnum.CANCEL.getType()) {
            XhyProcessNode startNode = processTemplateService.getStartNode(process.getShId(), process.getProcessTemplateId());
            XhyProcessNode firstNode = processTemplateService.getFirstNode(process.getShId(), process.getProcessTemplateId());
            process.setNodeId(startNode.getId());
            process.setOperateUserType(ProcessUserTypeEnum.APPLY_USER.getType());
            if (Objects.equals(firstNode.getType(), ProcessNodeTypeEnum.COMPANY_AUDIT.getCode())) {
                process.setOperateUser(firstNode.getOperateUserId());
            } else {
                process.setOperateUser(process.getApplyUser());
            }
        }
        processMapper.updateByPrimaryKeySelective(process);
    }

    @Override
    public List<Long> getProcessIdByNodeId(int shId, Long nodeId) {
        ZPExample example = new ZPExample(XhyProcess.class);
        example.and().andEqualTo("shId", shId).andEqualTo("nodeId", nodeId).andEqualTo("deleted", false);
        List<XhyProcess> processList = processMapper.selectByExample(example);
        return processList.stream().map(XhyProcess::getId).collect(Collectors.toList());
    }

    @Override
    public List<Long> getProcessIdsByNodeId(Integer shId, Long nodeId, Long parentSubjectId) {
        ZPExample example = new ZPExample(XhyProcess.class);
        example.and().andEqualTo("shId", shId).andEqualTo("parentSubjectId", parentSubjectId)
                .andEqualTo("nodeId", nodeId).andEqualTo("deleted", false);
        List<XhyProcess> processList = processMapper.selectByExample(example);
        return processList.stream().map(XhyProcess::getId).collect(Collectors.toList());
    }

    @Override
    public ProcessBo getProcessWithCurNode(Long processId) {
        XhyProcess process = findProcessById(processId);
        if (process == null) {
            return null;
        }
        ProcessBo processBo = new ProcessBo();
        BeanUtil.copyProperties(process, processBo);
        if (process.getNodeId() != null) {
            XhyProcessNode node = processTemplateService.getNodeById(process.getNodeId());
            if (node != null) {
                ProcessNodeBo nodeBo = new ProcessNodeBo();
                BeanUtil.copyProperties(node, nodeBo);
                processBo.setCurrentNode(nodeBo);
            }
        }
        return processBo;
    }

    @Override
    public List<ProcessRecordVo> getCompanyProcessRecords(Integer shId, Long companyId, List<Long> allDecList) {
        List<ProcessRecordVo> companyProcessRecords = processMapper.getCompanyProcessRecords(shId, companyId, allDecList);
        if (companyProcessRecords.isEmpty()) {
            return new ArrayList<>(0);
        }
        List<Long> processIds = companyProcessRecords.stream().map(ProcessRecordVo::getProcessId).distinct().collect(Collectors.toList());
        List<XhyProcessLog> nodeLogs = processLogMapper.findNodeLogs(shId, processIds);
        Map<Long, List<XhyProcessLog>> logMap = nodeLogs.stream().collect(Collectors.groupingBy(XhyProcessLog::getProcessId));
        companyProcessRecords.forEach(e -> {
            List<XhyProcessLog> logList = logMap.getOrDefault(e.getProcessId(), new ArrayList<>());
            logList.stream().max(Comparator.comparing(XhyProcessLog::getCreateTime)).ifPresent(l -> {
                        e.setCanRollback(Objects.equals(l.getId(), e.getProcessLogId()));
                    });
        });

        return companyProcessRecords;
    }

    @Override
    public List<Long> getAuditSubjectIdByNodeType(Integer shId, Integer processTemplateId, String nodeType, Long userId) {
        return processMapper.getAuditSubjectIdByNodeType(shId, processTemplateId, nodeType, userId);
    }

    @Override
    public DeclareDataVo fillDeclareData(DeclareDataVo dataVo) {
        return processMapper.fillDeclareData(dataVo);
    }

    @Override
    public BigDecimal getFeeAmount(Long nodeId) {
        return processInstanceSupport.getFeeAmount(nodeId);
    }

    @Override
    public ProcessDetail processDetail(Long processId, Long userId) {
        XhyProcess process = processMapper.selectByPrimaryKey(processId);
        // 详情组装走支撑类（原经 ProcessApplicationService 会与其互注成环，#4049 环2）
        return processDetailSupport.processDetail(process, userId);
    }

    @Override
    public void updateProcessOperateUser(AssignExpertDto dto) {
        ZPExample example = new ZPExample(XhyProcess.class);
        example.and().andIn("id", dto.getProcessIds()).andEqualTo("nodeId", dto.getNodeId());

        XhyProcess process = new XhyProcess();
        process.setOperateUser(dto.getGroupId());
        process.setOperateUserType(ProcessUserTypeEnum.GROUP_ID.getType());
        processMapper.updateByExampleSelective(process, example);
    }

    @Override
    public List<ProcessNodeAuditBo> getProcessNodes(Long processId) {
        XhyProcess process = findProcessById(processId);
        List<XhyProcessNode> processNodes = processTemplateService.findNodesByTemplateId(process.getShId(), process.getProcessTemplateId(), true);
        Map<Long, XhyProcessNode> processNodeMap = processNodes.stream().collect(Collectors.toMap(XhyProcessNode::getId, e -> e, (a, b) -> a));
        List<ProcessNodeAuditBo> nodeBos = processNodes.stream().map(e -> {
            ProcessNodeAuditBo auditBo = new ProcessNodeAuditBo();
            auditBo.setId(e.getId());
            auditBo.setName(e.getName());
            auditBo.setSortOrder(e.getSortOrder());
            return auditBo;
        }).collect(Collectors.toList());

        List<XhyProcessLog> processLogs = processLogMapper.getDistinctNodes(processId);
        Map<Long, XhyProcessLog> processLogMap = processLogs.stream().collect(Collectors.toMap(XhyProcessLog::getNodeId, e -> e, (a, b) -> a));

        XhyProcessNode curNode = processNodeMap.get(process.getNodeId());
        if (curNode == null) {
            throw new ValidateException("未找到当前流程节点，请联系秘书处！");
        }
        if (curNode.getType().equals(ProcessNodeTypeEnum.END.getCode())) {
            if (process.getProcessStatus() == ProcessStatusEnum.APPROVE.getType()) {
                nodeBos.forEach(e -> e.setAuditStatus(1));
            } else {
                XhyProcessLog rejectLog = processLogs.stream().filter(e -> e.getOperateStatus() < 0).findFirst().get();
                XhyProcessNode rejectNode = processNodeMap.get(rejectLog.getNodeId());
                nodeBos.forEach(e -> {
                    if (e.getSortOrder() < rejectNode.getSortOrder()) {
                        e.setAuditStatus(1);
                    } else {
                        e.setAuditStatus(-1);
                    }
                });
            }
        } else {
            nodeBos.forEach(e -> {
                if (e.getSortOrder() < curNode.getSortOrder()) {
                    e.setAuditStatus(1);
                } else if (Objects.equals(e.getSortOrder(), curNode.getSortOrder())) {
                    e.setAuditStatus(2);
                } else {
                    e.setAuditStatus(0);
                }
            });
        }

        nodeBos.forEach(e -> e.setAuditTime(processLogMap.getOrDefault(e.getId(), new XhyProcessLog()).getCreateTime()));

        return nodeBos;
    }

    @Override
    public void deleteByParentSubjectId(Integer shId, Long declareId) {
        ZPExample example = new ZPExample(XhyProcess.class);
        example.and().andEqualTo("shId", shId).andEqualTo("parentSubjectId", declareId);
        XhyProcess record = new XhyProcess();
        record.setDeleted(true);
        processMapper.updateByExampleSelective(record, example);
    }
}
