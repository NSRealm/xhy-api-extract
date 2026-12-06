package com.shy.db.service.support;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.process.enums.ProcessNodeTypeEnum;
import com.shy.common.process.enums.ProcessStatusEnum;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.XhyProcessMapper;
import com.shy.db.entity.XhyProcess;
import com.shy.db.entity.XhyProcessNode;
import com.shy.db.service.ProcessTemplateService;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 流程主体（xhy_process）读写支撑：只依赖 XhyProcessMapper 与 ProcessTemplateService（节点定义只读查询），
 * 不依赖任何业务 Service。
 * <p>
 * 原先环内节点（ProcessApplicationService、ProcessOperateUserService、ProcessPipelineEngine 等）
 * 都经 ProcessService 门面转发这些薄读写，既多一跳又把门面卷进环；下沉到本类后
 * ProcessInstanceService 与各调用方共用同一份实现（xhy Bean 循环依赖治理 #4049 环2）。
 */
@Component
public class ProcessInstanceSupport {

    @Autowired
    private XhyProcessMapper processMapper;
    // 节点定义读查询（取会员缴费节点的金额）
    @Autowired
    private ProcessTemplateService processTemplateService;

    /**
     * 新增流程：补主键、审核中状态、软删标记与时间后插入（与 ProcessInstanceService.addProcess 口径一致）
     */
    public void addProcess(XhyProcess process) {
        process.setId(SequenceUtils.getLongSequence());
        process.setProcessStatus(ProcessStatusEnum.AUDITING.getType());
        process.setDeleted(false);
        process.setCreateTime(new Date());
        process.setUpdateTime(new Date());
        processMapper.insertSelective(process);
    }

    /**
     * 按 id 查流程
     */
    public XhyProcess findProcessById(Long processId) {
        return processMapper.selectByPrimaryKey(processId);
    }

    /**
     * 按主键选择性更新流程
     */
    public void modifyProcess(XhyProcess process) {
        processMapper.updateByPrimaryKeySelective(process);
    }

    /**
     * 审批流转落库（带并发保护）。
     *
     * <p>只有流程仍停在发起本次操作时的节点、且仍处于「审核中」，才允许写入；
     * 影响行数为 0 说明流程已被他人推进/结束，调用方须抛业务异常，让整笔事务回滚（含本次审批日志）。
     *
     * @param process        流程实体（已带本次要落库的 nodeId / operateUser / processStatus 等）
     * @param expectedNodeId 发起本次操作时读到的节点 id；为 null 时退化为按主键更新（仅系统新建流程使用）
     * @return true=落库成功；false=已被他人处理
     */
    public boolean transitProcess(XhyProcess process, Long expectedNodeId) {
        if (expectedNodeId == null) {
            // start() 的首次落库没有并发对手（流程 id 刚生成），直接按主键更新
            processMapper.updateByPrimaryKeySelective(process);
            return true;
        }
        // 只更新本次操作真正会变的列，条件列放在 example 里，避免把旧值再写回去
        XhyProcess update = new XhyProcess();
        update.setNodeId(process.getNodeId());
        update.setProcessStatus(process.getProcessStatus());
        update.setOperateUser(process.getOperateUser());
        update.setOperateUserType(process.getOperateUserType());
        update.setRejectRemark(process.getRejectRemark());
        update.setUpdateTime(process.getUpdateTime() == null ? new Date() : process.getUpdateTime());

        ZPExample example = new ZPExample(XhyProcess.class);
        example.and().andEqualTo("id", process.getId())
                .andEqualTo("shId", process.getShId())
                .andEqualTo("nodeId", expectedNodeId)
                .andEqualTo("processStatus", ProcessStatusEnum.AUDITING.getType())
                .andEqualTo("deleted", false);
        return processMapper.updateByExampleSelective(update, example) > 0;
    }

    /**
     * 按 id 集合查流程（限定协会与未删除）
     */
    public List<XhyProcess> findByIds(Integer shId, List<Long> processIds) {
        ZPExample example = new ZPExample(XhyProcess.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", false)
                .andIn("id", processIds);
        return processMapper.selectByExample(example);
    }

    /**
     * 取节点应缴金额：非会员缴费节点返回 0，节点不存在直接抛业务异常
     */
    public BigDecimal getFeeAmount(Long nodeId) {
        XhyProcessNode node = processTemplateService.getNodeById(nodeId);
        if (node == null) {
            throw new ValidateException("节点不存在，请检查提交信息！");
        }
        if (!ProcessNodeTypeEnum.MEMBER_PAY.getCode().equals(node.getType())) {
            return BigDecimal.ZERO;
        }
        return node.getFeeAmount() == null ? BigDecimal.ZERO : node.getFeeAmount();
    }
}
