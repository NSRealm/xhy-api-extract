package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.client.DeclareClient;
import com.shy.common.dto.AssignExpertDto;
import com.shy.common.dto.ExpertGroupDto;
import com.shy.common.process.ProcessNodeAuditBo;
import com.shy.common.process.enums.ProcessNodeTypeEnum;
import com.shy.common.process.enums.ProcessTypeEnum;
import com.shy.common.process.enums.ProcessStatusEnum;
import com.shy.common.process.enums.ProcessUserTypeEnum;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.SequenceUtils;
import com.shy.common.dto.ProcessNodeUserBo;
import com.shy.common.vo.ProcessNodeVo;
import com.shy.common.vo.UserVo;
import com.shy.db.dao.XhyProcessLogMapper;
import com.shy.db.dao.XhyProcessMapper;
import com.shy.db.dao.XhyProcessNodeUserMapper;
import com.shy.db.entity.XhyProcess;
import com.shy.db.entity.XhyProcessLog;
import com.shy.db.entity.XhyProcessNode;
import com.shy.db.entity.XhyProcessNodeUser;
import com.shy.db.service.ProcessInstanceService;
import com.shy.db.service.ProcessNodeUserService;
import com.shy.db.service.ProcessTemplateService;
import com.shy.db.util.ZPExample;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * {@link ProcessNodeUserService} 默认实现。
 */
@Service
public class ProcessNodeUserServiceImpl implements ProcessNodeUserService {

    @Resource
    private XhyProcessNodeUserMapper processNodeUserMapper;
    @Resource
    private XhyProcessMapper processMapper;
    @Resource
    private XhyProcessLogMapper processLogMapper;
    @Resource
    private ProcessTemplateService processTemplateService;
    @Resource
    private ProcessInstanceService processInstanceService;
    @Autowired
    private DeclareClient declareClient;

    @Override
    public XhyProcessNodeUser getProcessNodeUser(Integer shId, Long processId, Long nodeId) {
        ZPExample example = new ZPExample(XhyProcessNodeUser.class);
        example.and().andEqualTo("shId", shId).andEqualTo("processId", processId)
                .andEqualTo("nodeId", nodeId).andEqualTo("deleted", false);
        return processNodeUserMapper.selectByExampleLimitOne(example);
    }

    @Override
    public Map<String, Object> getProcessNodeUsers(Integer shId, Long processId, Long nodeId) {
        Map<String, Object> result = new HashMap<>();
        XhyProcessNode processNode = processTemplateService.getNodeById(nodeId);
        ProcessNodeVo processNodeVo = processMapper.getProcessNodeInfo(shId, processId, nodeId);
        List<UserVo> users = Collections.emptyList();
        if (processNodeVo != null && ProcessNodeTypeEnum.isExpertNode(processNode.getType())) {
            users = processMapper.getProcessNodeUsers(shId, processId, nodeId);
            ExpertGroupDto groupDto = declareClient.getExpertGroupByProcessId(shId, processId);
            if (groupDto != null) {
                processNodeVo.setGroupName(groupDto.getGroupName());
            }
        }
        if (CollUtil.isEmpty(users) && processNode.getOperateUserId() != null && processNode.getOperateUserId() > 0
                && isGroupLikeOperator(processNode.getOperateUserType())) {
            users = processMapper.getProcessGroupUsers(shId, processId, nodeId, processNode.getOperateUserType());
        }
        if (processNodeVo == null && processNode.getFormId() != null && processNode.getFormId() > 0) {
            processNodeVo = processTemplateService.getNodeInfo(shId, nodeId);
        }
        result.put("users", users);
        result.put("nodeInfo", processNodeVo);
        List<UserVo> scoreList = users.stream().filter(e -> !e.getIsChecker() && e.getAuditStatus() != null && e.getAuditStatus() != -1).collect(Collectors.toList());
        List<Double> scores = scoreList.stream().map(UserVo::getScore).filter(Objects::nonNull).collect(Collectors.toList());
        if (CollUtil.isNotEmpty(scores)) {
            result.put("avgScore", scores.stream().reduce(Double::sum).orElse(0D) / scores.size());
        }
        return result;
    }

    /**
     * 哪些操作人类型能走 getProcessGroupUsers 那条 SQL。
     * <p>该 SQL 只对 group/user/dept 三种类型拼了 JOIN，where 里却固定引用 u 别名；
     * 分支机构任职（operate_user_id=职务 id）传进去会因别名不存在而报错，必须先拦掉。
     */
    private boolean isGroupLikeOperator(String operateUserType) {
        return ProcessUserTypeEnum.GROUP_ID.getType().equals(operateUserType)
                || ProcessUserTypeEnum.USER_ID.getType().equals(operateUserType)
                || ProcessUserTypeEnum.DEPT.getType().equals(operateUserType);
    }

    @Override
    public Long getCurNodeFormId(Integer shId, Long processId) {
        XhyProcess process = processMapper.selectByPrimaryKey(processId);
        AssertUtils.error(process == null || !Objects.equals(process.getShId(), shId), "流程不存在");
        // 申报普通节点以当前引用为准，避免人员记录中的旧 formId 恢复已取消的表单。
        XhyProcessNode currentNode = processTemplateService.getNodeById(process.getNodeId());
        AssertUtils.error(currentNode == null, "当前流程节点不存在");
        if (Objects.equals(process.getShId(), shId)
                && Objects.equals(process.getProcessType(), ProcessTypeEnum.PROJECT_APPLY.getType())
                && ProcessNodeTypeEnum.supportsNodeForm(currentNode.getType())) {
            return currentNode.getFormId();
        }
        ZPExample example = new ZPExample(XhyProcessNodeUser.class);
        example.and().andEqualTo("shId", shId).andEqualTo("processId", processId)
                .andEqualTo("nodeId", process.getNodeId()).andEqualTo("deleted", false);
        XhyProcessNodeUser nodeUser = processNodeUserMapper.selectByExampleLimitOne(example);
        Long formId = nodeUser != null ? nodeUser.getFormId() : null;
        if (formId == null) {
            XhyProcessNode processNode = processTemplateService.getNodeById(process.getNodeId());
            formId = processNode.getFormId();
        }
        return formId;
    }

}
