package com.shy.db.process.expert;

import com.shy.common.client.DeclareClient;
import com.shy.common.dto.*;
import com.shy.common.process.enums.ProcessNodeTypeEnum;
import com.shy.common.process.enums.ProcessUserTypeEnum;
import com.shy.common.process.event.ProcessNodeLeftEvent;
import com.shy.common.vo.ExpertReviewRoundVo;
import com.shy.db.entity.XhyProcess;
import com.shy.db.entity.XhyProcessNode;
import com.shy.db.entity.XhyProcessNodeUser;
import com.shy.db.process.pipeline.ProcessContext;
import com.shy.db.service.ProcessNodeUserService;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;

/**
 * 专家评审与 declare round/submission 的桥接（process 侧不再写 process_log）。
 */
@Component
public class ExpertReviewProcessBridge {

    @Resource
    private DeclareClient declareClient;

    public static boolean isExpertReviewNode(String nodeType) {
        return ProcessNodeTypeEnum.isExpertNode(nodeType);
    }

    /**
     * 开启评审轮次
     * 初始化专家节点的操作人。等价旧 dealSpecialNode 进入专家节点时
     * 防止提前分配，未写入操作人
     */
    public void openRoundOnNodeEntered(ProcessContext processContext) {
        ExpertReviewOpenRoundRequest request = getExpertReviewOpenRoundRequest(processContext);
        //开启评审轮次
        ExpertReviewOpenRoundResult roundResult = declareClient.openExpertReviewRound(request);
        //变更流程操作人信息，如果已分配评审小组记录groupId，否则置为0
        XhyProcess process = processContext.getProcess();
        process.setOperateUser(roundResult.getGroupId() == null ? 0 : roundResult.getGroupId());
        process.setOperateUserType(ProcessUserTypeEnum.GROUP_ID.getType());

    }

    private ExpertReviewOpenRoundRequest getExpertReviewOpenRoundRequest(ProcessContext processContext) {
        XhyProcessNode currentNode = processContext.getCurrentNode();
        ExpertReviewOpenRoundRequest request = new ExpertReviewOpenRoundRequest();
        request.setShId(processContext.getShId());
        request.setRecordId(processContext.getSubjectId());
        request.setDecId(processContext.getParentSubjectId());
        request.setProcessId(processContext.getProcessId());
        request.setNodeId(currentNode.getId());
        request.setNodeType(currentNode.getType());
        request.setFormId(currentNode.getFormId());
        return request;
    }

    public void closeRoundOnNodeLeave(ProcessNodeLeftEvent event) {
        ExpertReviewCloseRoundRequest request = new ExpertReviewCloseRoundRequest();
        request.setShId(event.getShId());
        request.setProcessId(event.getProcessId());
        request.setNodeId(event.getNodeId());
        request.setClosedBy(event.getUserId());
        request.setCloseRemark(event.getAuditRemark());
        request.setResultTypeId(event.getResultTypeId());
        declareClient.closeExpertReviewRound(request);
    }

}
