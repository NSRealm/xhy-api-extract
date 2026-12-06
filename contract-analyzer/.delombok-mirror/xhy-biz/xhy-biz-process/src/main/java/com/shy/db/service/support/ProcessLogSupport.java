package com.shy.db.service.support;

import cn.hutool.core.collection.CollUtil;
import com.shy.common.process.enums.ProcessNodeTypeEnum;
import com.shy.db.dao.XhyProcessLogMapper;
import com.shy.db.entity.XhyProcessLog;
import com.shy.db.entity.XhyProcessNode;
import com.shy.db.service.ProcessTemplateService;
import com.shy.db.util.ZPExample;
import tk.mybatis.mapper.entity.Example;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 流程日志（xhy_process_log）读写支撑：只依赖 XhyProcessLogMapper 与 ProcessTemplateService（节点定义只读查询），
 * 不依赖任何业务 Service。
 * <p>
 * 原先环内节点（ProcessNodeTransition、ProcessPipelineEngine、ProcessApplicationService 等）都经
 * ProcessService 门面转发这些薄读写；下沉后 ProcessLogService 与各调用方共用同一份实现
 * （xhy Bean 循环依赖治理 #4049 环2）。
 */
@Component
public class ProcessLogSupport {

    @Autowired
    private XhyProcessLogMapper processLogMapper;
    // 节点定义读查询（分支审核判定要用节点 id 集合）
    @Autowired
    private ProcessTemplateService processTemplateService;

    /**
     * 新增一条审核日志
     */
    public void addAuditLog(XhyProcessLog processLog) {
        processLogMapper.insertSelective(processLog);
    }

    /**
     * 批量新增审核日志
     */
    public void addAuditLogs(List<XhyProcessLog> processLogs) {
        processLogMapper.batchInsertSelectiveWithoutGeneratedKeys(processLogs);
    }

    /**
     * 查流程最后一条未回滚日志（按创建时间倒序取一条）
     */
    public XhyProcessLog getLastLog(Long processId) {
        ZPExample example = new ZPExample(XhyProcessLog.class);
        example.and()
                .andEqualTo("processId", processId)
                .andEqualTo("rolledBack", 0)
                .andEqualTo("deleted", false);
        example.orderBy("createTime").desc();
        return processLogMapper.selectByExampleLimitOne(example);
    }

    /**
     * 更新日志（刷新更新时间）
     */
    public void updateLog(XhyProcessLog lastLog) {
        lastLog.setUpdateTime(new Date());
        processLogMapper.updateByPrimaryKeySelective(lastLog);
    }

    /**
     * 按流程查日志（是否含已回滚由 SQL 决定）
     */
    public List<XhyProcessLog> findByProcessId(Integer shId, Long processId, Long userId) {
        return processLogMapper.findByProcessId(shId, processId, userId, null);
    }

    /**
     * 判断模板下某类节点是否已有审核通过记录：2=模板无该类节点，1=已审核，0=未审核
     */
    public Integer getBranchAuditLogExist(Integer shId, Long processId, Integer processTemplateId, ProcessNodeTypeEnum processNodeTypeEnum) {
        List<XhyProcessNode> nodeList = processTemplateService.findNodesByTemplateId(shId, processTemplateId, null);
        List<Long> nodeIds = nodeList.stream().filter(e -> Objects.equals(processNodeTypeEnum.getCode(), e.getType()))
                .map(XhyProcessNode::getId).collect(Collectors.toList());
        if (nodeIds.isEmpty()) {
            return 2;
        }
        ZPExample example = new ZPExample(XhyProcessLog.class);
        example.and().andEqualTo("processId", processId).andEqualTo("deleted", 0)
                .andIn("nodeId", nodeIds).andEqualTo("operateStatus", 1);

        XhyProcessLog processLog = processLogMapper.selectByExampleLimitOne(example);
        return processLog != null ? 1 : 0;
    }

    /**
     * 查某节点下指定用户的操作日志（nodeStatus 默认 0）
     */
    public List<XhyProcessLog> findNodeLogByUserIds(Integer shId, Long processId, List<Long> userIds, Long nodeId) {
        return findNodeLogByUserIds(shId, processId, userIds, nodeId, 0);
    }

    /**
     * 查某节点下指定用户的操作日志（可按节点状态过滤）
     */
    public List<XhyProcessLog> findNodeLogByUserIds(Integer shId, Long processId, List<Long> userIds, Long nodeId, Integer nodeStatus) {
        ZPExample example = new ZPExample(XhyProcessLog.class);
        Example.Criteria criteria = example.and().andEqualTo("shId", shId).andEqualTo("deleted", false)
                .andEqualTo("processId", processId)
                .andEqualTo("nodeId", nodeId);
        if (CollUtil.isNotEmpty(userIds)) {
            criteria.andIn("operateUser", userIds);
        }
        if (nodeStatus != null) {
            criteria.andEqualTo("nodeStatus", nodeStatus);
        }
        return processLogMapper.selectByExample(example);
    }
}
