package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.shy.common.process.ProcessUserBo;
import com.shy.common.process.enums.ProcessNodeTypeEnum;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.XhyProcessCcMapper;
import com.shy.db.dao.XhyProcessLogMapper;
import com.shy.db.entity.*;
import com.shy.db.process.operator.OperateUserContext;
import com.shy.db.process.operator.OperateUserResolved;
import com.shy.db.process.operator.OperateUserResolverRegistry;
import com.shy.db.service.*;
import com.shy.db.service.support.ProcessInstanceSupport;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * {@link ProcessOperateUserService} 默认实现。
 */
@Service
public class ProcessOperateUserServiceImpl implements ProcessOperateUserService {

    // 流程主体两条薄读改走支撑类（只依赖 mapper），断开与 ProcessInstanceService 的环内依赖（#4049 环2）
    @Resource
    private ProcessInstanceSupport processInstanceSupport;
    @Resource
    private ProcessTemplateService processTemplateService;
    @Resource
    private XhyProcessLogMapper processLogMapper;
    @Resource
    private XhyProcessCcMapper processCcMapper;

    /** 当前审批人解析：按操作人类型分发，本类不判断类型 */
    @Resource
    private OperateUserResolverRegistry operateUserResolverRegistry;

    @Override
    public ProcessUserBo getCurOperateUserInfo(Integer shId, Long processId) {
        XhyProcess process = processInstanceSupport.findProcessById(processId);
        if (process == null) {
            return null;
        }

        XhyProcessNode curNode = processTemplateService.getNodeById(process.getNodeId());

        List<XhyProcessLog> logs = processLogMapper.findNodeLogs(shId, Collections.singletonList(processId));
        ProcessUserBo userBo = process.buildUserBo();

        List<XhyProcessLog> logList = logs.stream()
                .sorted(Comparator.comparing(XhyProcessLog::getCreateTime).reversed()).collect(Collectors.toList());
        userBo.setLogOperateUserIds(logList.stream().filter(e -> Objects.equals(e.getNodeId(), process.getNodeId()))
                .map(XhyProcessLog::getOperateUser).distinct().collect(Collectors.toList()));
        if (!logList.isEmpty()) {
            XhyProcessLog lastLog = logList.get(0);
            userBo.setAuditResultType(lastLog.getAuditResultType());
            userBo.setCanRevoke(Objects.equals(lastLog.getOperateUser(), process.getApplyUser())
                    && Objects.equals(lastLog.getNodeType(), ProcessNodeTypeEnum.START.getCode()));
        }

        long commitCount = logs.stream().filter(e -> Objects.equals(ProcessNodeTypeEnum.START.getCode(), e.getNodeType()))
                .count();
        userBo.setReSubmit(commitCount >= 2);

        if (curNode.getPassId() != null && curNode.getPassId() > 0) {
            XhyProcessNode passNode = processTemplateService.getNodeById(curNode.getPassId());
            userBo.setPassNode(processTemplateService.transNode(passNode));
        }
        if (curNode.getRejectId() != null && curNode.getRejectId() > 0) {
            XhyProcessNode rejectNode = processTemplateService.getNodeById(curNode.getRejectId());
            userBo.setRejectNode(processTemplateService.transNode(rejectNode));
        }
        userBo.setNodeType(curNode.getType());
        userBo.setNodeName(curNode.getName());
        // 回传节点时间窗，申请端据此展示填报时间并禁用窗口外的提交入口
        userBo.setStartTime(curNode.getStartTime());
        userBo.setEndTime(curNode.getEndTime());

        userBo.setCanAudit((curNode.getStartTime() == null || curNode.getStartTime().before(new Date()))
                && (curNode.getEndTime() == null || curNode.getEndTime().after(new Date())));

        if (process.getOperateUser() != null && process.getProcessStatus() != 1) {
            userBo.setFormId(curNode.getFormId());
            // 展示名与候选人一次解析：单条与批量共用同一套类型规则，避免两版写法互相写岔
            OperateUserResolved resolved = operateUserResolverRegistry.resolve(buildOperateUserContext(process, curNode));
            if (CollUtil.isNotEmpty(resolved.getUserIds())) {
                userBo.setUserIds(resolved.getUserIds());
            }
            if (CommonUtil.isNotBlank(resolved.getDisplayName())) {
                userBo.setName(resolved.getDisplayName());
            }
            // 已处理人只保留仍在当前候选人内的人（成员被移出用户组/部门后不再显示）
            if (CollUtil.isNotEmpty(userBo.getLogOperateUserIds()) && CollUtil.isNotEmpty(userBo.getUserIds())) {
                userBo.getLogOperateUserIds().removeIf(e -> !userBo.getUserIds().contains(e));
            }
        }
        return userBo;
    }

    @Override
    public Map<Long, ProcessUserBo> getCurOperateUserInfo(Integer shId, List<Long> processIds) {
        if (CollUtil.isEmpty(processIds)) {
            return new HashMap<>(0);
        }

        List<XhyProcess> processList = processInstanceSupport.findByIds(shId, processIds);
        if (CollUtil.isEmpty(processList)) {
            return new HashMap<>(0);
        }
        Map<Long, ProcessUserBo> operateUserInfoMap = new HashMap<>();

        List<Integer> templateIds = processList.stream().map(XhyProcess::getProcessTemplateId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        List<XhyProcessNode> nodeList = processTemplateService.findNodesByTemplateIdsAndNodeType(shId, templateIds, null);
        Map<Long, XhyProcessNode> curNodeMap = nodeList.stream().collect(Collectors.toMap(XhyProcessNode::getId, e -> e, (a, b) -> a));

        List<XhyProcessLog> logs = processLogMapper.findNodeLogs(shId, processIds);
        Map<Long, List<XhyProcessLog>> logMap = logs.stream().collect(Collectors.groupingBy(XhyProcessLog::getProcessId));

        // 按类型批量解析「候选人 + 展示名」：容器型（用户组/部门/单位/机构管理员）由解析器内部一次预取，
        // 循环里只读结果 —— 既不逐行查库，也不再像改造前那样把租户全部用户组一次性拉出来
        List<OperateUserContext> operateUserContexts = new ArrayList<>();
        for (XhyProcess process : processList) {
            if (process.getOperateUser() == null || process.getProcessStatus() == 1) {
                continue;
            }
            operateUserContexts.add(buildOperateUserContext(process, curNodeMap.get(process.getNodeId())));
        }
        Map<Long, OperateUserResolved> resolvedMap = operateUserResolverRegistry.resolveBatch(operateUserContexts);

        for (XhyProcess process : processList) {
            ProcessUserBo userBo = process.buildUserBo();
            XhyProcessNode curNode = curNodeMap.get(process.getNodeId());
            if (logMap.containsKey(process.getId())) {
                List<XhyProcessLog> logList = logMap.get(process.getId()).stream()
                        .sorted(Comparator.comparing(XhyProcessLog::getCreateTime).reversed()).collect(Collectors.toList());
                XhyProcessLog lastLog = logList.get(0);
                userBo.setLogOperateUserIds(logList.stream().filter(e -> Objects.equals(e.getNodeId(), process.getNodeId()))
                        .map(XhyProcessLog::getOperateUser).distinct().collect(Collectors.toList()));
                userBo.setAuditResultType(lastLog.getAuditResultType());
                long commitCount = logList.stream().filter(e -> Objects.equals(ProcessNodeTypeEnum.START.getCode(), e.getNodeType()))
                        .count();
                userBo.setReSubmit(commitCount >= 2);
                //判断当前用户是否可撤回
                userBo.setCanRevoke(Objects.equals(lastLog.getOperateUser(), process.getApplyUser())
                        && Objects.equals(lastLog.getNodeType(), ProcessNodeTypeEnum.START.getCode()));
            }

            if (curNode != null) {
                if (curNode.getPassId() != null && curNode.getPassId() > 0 && curNodeMap.containsKey(curNode.getPassId())) {
                    userBo.setPassNode(processTemplateService.transNode(curNodeMap.get(curNode.getPassId())));
                }
                if (curNode.getRejectId() != null && curNode.getRejectId() > 0 && curNodeMap.containsKey(curNode.getRejectId())) {
                    userBo.setRejectNode(processTemplateService.transNode(curNodeMap.get(curNode.getRejectId())));
                }
                userBo.setNodeType(curNode.getType());
                userBo.setNodeName(curNode.getName());
                // 批量与单条同口径：当前节点的时间窗一并回传
                userBo.setStartTime(curNode.getStartTime());
                userBo.setEndTime(curNode.getEndTime());
                userBo.setFormId(curNode.getFormId());
                userBo.setCanAudit((curNode.getStartTime() == null || curNode.getStartTime().before(new Date()))
                        && (curNode.getEndTime() == null || curNode.getEndTime().after(new Date())));
                userBo.setFeeAmount(curNode.getFeeAmount());
            }

            if (process.getOperateUser() != null && process.getProcessStatus() != 1) {
                // 本轮批量解析的结果：候选人、展示名、组内成员明细都从同一份结果取，保证单条与批量同口径
                OperateUserResolved resolved = resolvedMap.get(process.getId());
                if (resolved != null) {
                    if (CollUtil.isNotEmpty(resolved.getUserIds())) {
                        userBo.setUserIds(resolved.getUserIds());
                    }
                    if (CommonUtil.isNotBlank(resolved.getDisplayName())) {
                        userBo.setName(resolved.getDisplayName());
                    }
                    if (CollUtil.isNotEmpty(resolved.getGroupUsers())) {
                        userBo.setGroupUsers(resolved.getGroupUsers());
                    }
                    // 已处理人只保留仍在当前候选人内的人（成员被移出用户组/部门后不再显示）
                    if (CollUtil.isNotEmpty(userBo.getLogOperateUserIds()) && CollUtil.isNotEmpty(userBo.getUserIds())) {
                        userBo.getLogOperateUserIds().removeIf(e -> !userBo.getUserIds().contains(e));
                    }
                }
            }

            operateUserInfoMap.put(process.getId(), userBo);
        }
        return operateUserInfoMap;
    }

    @Override
    public void copySend(XhyProcess process, List<Long> ccUserIds) {
        List<XhyProcessCc> processCcs = ccUserIds.stream().map(e -> {
            XhyProcessCc processCc = new XhyProcessCc();
            processCc.setId(SequenceUtils.getLongSequence());
            processCc.setProcessId(process.getId());
            processCc.setSendUser(e);
            processCc.setShId(process.getShId());
            return processCc;
        }).collect(Collectors.toList());
        processCcMapper.batchInsertSelectiveWithoutGeneratedKeys(processCcs);
    }

    /**
     * 构造操作人解析上下文：展示路径手上有流程实例与当前节点，直接带上；
     * 节点为空（历史数据找不到节点）时只带 nodeId，由解析器按需处理。
     */
    private OperateUserContext buildOperateUserContext(XhyProcess process, XhyProcessNode node) {
        return OperateUserContext.builder()
                .shId(process.getShId())
                .processId(process.getId())
                .nodeId(node == null ? process.getNodeId() : node.getId())
                .applyUserId(process.getApplyUser())
                .operateUser(process.getOperateUser())
                .operateUserType(process.getOperateUserType())
                .process(process)
                .node(node)
                .build();
    }
}
