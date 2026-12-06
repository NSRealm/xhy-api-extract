package com.shy.db.process.operator.resolver;

import com.shy.common.process.enums.ProcessUserTypeEnum;
import com.shy.db.entity.XhyProcessNode;
import com.shy.db.process.operator.OperateUserContext;
import com.shy.db.process.operator.OperateUserResolver;
import com.shy.db.process.pipeline.node.OrgOperatorSupport;
import com.shy.db.service.ProcessTemplateService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;

/**
 * 分支机构任职（{@code branchOffer}）：operate_user 存发起分会 id，职务 id 在节点的 operate_user_id 上，
 * 候选人是「该分会 + 该职务」的在任任职人。
 *
 * <p>取人 / 取名规则直接复用 {@link OrgOperatorSupport}（节点进入、权限判定、展示三处同一套），
 * 这里只负责把上下文里的值递过去，不重复实现解析。
 */
@Component
public class BranchOfferResolver implements OperateUserResolver {

    @Resource
    private OrgOperatorSupport orgOperatorSupport;

    @Resource
    private ProcessTemplateService processTemplateService;

    @Override
    public String type() {
        return ProcessUserTypeEnum.BRANCH_OFFER.getType();
    }

    @Override
    public List<Long> resolveUserIds(OperateUserContext ctx) {
        Long jobId = resolveJobId(ctx);
        List<Long> userIds = orgOperatorSupport.resolveUserIds(
                ctx.getShId(), ctx.getOperateUserType(), ctx.getOperateUser(), jobId);
        return userIds == null ? Collections.emptyList() : userIds;
    }

    @Override
    public String displayName(OperateUserContext ctx) {
        String displayName = orgOperatorSupport.displayName(
                ctx.getShId(), ctx.getOperateUserType(), ctx.getOperateUser(), resolveNode(ctx));
        return displayName == null ? "" : displayName;
    }

    /** 职务 id：只有节点上存了这个值（operate_user_id） */
    private Long resolveJobId(OperateUserContext ctx) {
        XhyProcessNode node = resolveNode(ctx);
        return node == null ? null : node.getOperateUserId();
    }

    /**
     * 节点：展示/权限路径直接拿到；节点通知路径只有 nodeId，按 id 补查一次（拿职务 id 与职务名）。
     */
    private XhyProcessNode resolveNode(OperateUserContext ctx) {
        if (ctx.getNode() != null) {
            return ctx.getNode();
        }
        if (ctx.getNodeId() == null) {
            return null;
        }
        return processTemplateService.getNodeById(ctx.getNodeId());
    }
}
