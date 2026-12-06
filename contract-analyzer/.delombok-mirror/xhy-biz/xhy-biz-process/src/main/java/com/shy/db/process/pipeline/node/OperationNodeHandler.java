package com.shy.db.process.pipeline.node;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.db.process.pipeline.Phase;

import com.shy.common.process.enums.ProcessNodeTypeEnum;
import com.shy.db.entity.XhyProcess;
import com.shy.db.entity.XhyProcessLog;
import com.shy.db.entity.XhyProcessNode;
import com.shy.db.process.operator.OperateUserContext;
import com.shy.db.process.operator.OperateUserResolverRegistry;
import com.shy.db.service.support.ProcessLogSupport;

import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import com.shy.db.process.pipeline.ProcessContext;

/**
 * OPERATION 节点处理器：通用审批节点。
 * <p>
 * and 会签：组内任一驳回 → rejectId；组内全员通过（operateStatus=1）→ passId。
 */
@Component
public class OperationNodeHandler implements NodeHandler {

    @Resource
    private ProcessLogSupport processLogSupport;

    /** 会签成员解析：按操作人类型分发（当前只有用户组、部门支持会签） */
    @Resource
    private OperateUserResolverRegistry operateUserResolverRegistry;

    /** 机构操作人解析（分支机构任职 / 分支机构管理员 / 理事会任职） */
    @Resource
    private OrgOperatorSupport orgOperatorSupport;

    @Override
    public ProcessNodeTypeEnum nodeType() {
        return ProcessNodeTypeEnum.OPERATION;
    }

    @Override
    public NodeResult execute(ProcessContext ctx) {
        if (ctx.getPhase() == Phase.ENTRY) {
            // 机构操作人（分支机构/理事会）：按该笔申请的发起分会或总会 + 配置的职务/管理员解析候选人，解析不到则跳过节点
            if (orgOperatorSupport.isOrgOperateType(ctx.getCurrentNode().getOperateUserType())) {
                return orgOperatorSupport.enter(ctx);
            }
            NodeHandlerHelper.useDefaultOperateUser(ctx);
            return NodeResult.waitHere();
        }

        XhyProcessNode curNode = ctx.getCurrentNode();
        // or 模式：当前审批结果即流转方向
        if ("or".equals(curNode.getAuditType())) {
            return NodeHandlerHelper.resolveAuditNext(ctx);
        }

        // and 会签：任一人驳回则结束；全员通过才流转。是否支持会签由操作人类型自己声明（当前为用户组、部门）
        if ("and".equals(curNode.getAuditType())
                && curNode.getOperateUserId() != null
                && operateUserResolverRegistry.supportsCountersign(curNode.getOperateUserType())) {
            return resolveAndSign(ctx.getProcess(), curNode);
        }

        return NodeHandlerHelper.resolveAuditNext(ctx);
    }

    private NodeResult resolveAndSign(XhyProcess process, XhyProcessNode curNode) {
        // 成员解析交给操作人类型解析器：本类不再区分用户组/部门
        List<Long> operatorUserIds = operateUserResolverRegistry.countersignUserIds(
                buildCountersignContext(process, curNode));
        if (operatorUserIds.isEmpty()) {
            // 用户组/部门各给各的提示口径，避免秘书处按「用户组」去排查部门节点
            throw new ValidateException(operateUserResolverRegistry.countersignMissMessage(curNode.getOperateUserType()));
        }

        List<XhyProcessLog> logs = processLogSupport.findNodeLogByUserIds(
                process.getShId(), process.getId(), operatorUserIds, curNode.getId());

        if (logs.stream().anyMatch(log -> Objects.equals(log.getOperateStatus(), -1))) {
            return NodeResult.to(curNode.getRejectId());
        }

        List<Long> pending = new ArrayList<>(operatorUserIds);
        logs.stream()
                .filter(log -> Objects.equals(log.getOperateStatus(), 1))
                .map(XhyProcessLog::getOperateUser)
                .forEach(pending::remove);

        if (!pending.isEmpty()) {
            return NodeResult.waitHere();
        }
        return NodeResult.to(curNode.getPassId());
    }

    /**
     * 会签成员取的是<b>节点配置</b>（operate_user_id = 组/部门 id），不是流程实例上的 operate_user：
     * 会签还没开始时实例上的值可能还没落到当前节点。
     */
    private OperateUserContext buildCountersignContext(XhyProcess process, XhyProcessNode node) {
        return OperateUserContext.builder()
                .shId(process.getShId())
                .processId(process.getId())
                .nodeId(node.getId())
                .applyUserId(process.getApplyUser())
                .operateUser(node.getOperateUserId())
                .operateUserType(node.getOperateUserType())
                .process(process)
                .node(node)
                .build();
    }
}
