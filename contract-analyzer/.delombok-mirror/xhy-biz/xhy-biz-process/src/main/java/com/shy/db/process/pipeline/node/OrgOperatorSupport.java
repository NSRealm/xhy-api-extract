package com.shy.db.process.pipeline.node;

import cn.hutool.core.collection.CollUtil;
import com.shy.common.bo.ChamberBranchBo;
import com.shy.common.process.enums.ProcessTypeEnum;
import com.shy.common.process.enums.ProcessUserTypeEnum;
import com.shy.db.dao.xhyOaApplyMapper;
import com.shy.db.entity.XhyAdmin;
import com.shy.db.entity.XhyProcess;
import com.shy.db.entity.XhyProcessNode;
import com.shy.db.entity.xhyOaApply;
import com.shy.db.process.pipeline.ProcessContext;
import com.shy.db.service.AdminService;
import com.shy.db.spi.member.ChamberBranchReadSpi;
import com.shy.db.spi.offer.MemberOfferReadSpi;

import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 分支机构 / 理事会操作人支撑：把「机构 - 任职 / 管理员」配置解析成具体审批人。
 *
 * <p>为什么要独立成类：节点进入（取人）、审批权限（能不能审）、当前审批人展示（显示谁）三处
 * 用的是同一套解析规则，散着写必然写岔。本类只做只读解析，不写业务数据。
 *
 * <p>依赖只用 Mapper / SPI / AdminService，不注入 OaApplyService ——
 * 后者会经 ProcessApplicationService 反向依赖流程展示服务，形成 Bean 环。
 *
 * <p>解析口径统一用<b>流程实例上的值</b>（operate_user=分会、operate_user_type=取值方式）：
 * 实例上的这两个值是节点进入时定下的，比节点的配置更能代表"这一笔现在该谁审"；
 * 职务 id 只有节点上有（operate_user_id）。
 *
 * <p>两类机构的差别只在一处：分支机构跟发起分会走（operate_user=分会 id），
 * 理事会固定在总会（operate_user=0），见 {@link #resolveOperateBranchId}。
 */
@Component
public class OrgOperatorSupport {

    /** 总会档的 branch_id：任职记录里 0 表示「总会/理事会」这一档，不是某个分会的 id */
    private static final long GENERAL_BRANCH_ID = 0L;

    /** 理事会节点展示名固定前缀：没有分会名可拼，又必须和「XX专委会-主任」区分开 */
    private static final String COUNCIL_DISPLAY_PREFIX = "理事会";

    @Resource
    private xhyOaApplyMapper oaApplyMapper;
    @Resource
    private MemberOfferReadSpi memberOfferReadSpi;
    @Resource
    private ChamberBranchReadSpi chamberBranchReadSpi;
    @Resource
    private AdminService adminService;

    /** 是否属于「分支机构」操作人（任职 / 管理员） */
    public boolean isBranchOperateType(String operateUserType) {
        return ProcessUserTypeEnum.BRANCH_OFFER.getType().equals(operateUserType)
                || ProcessUserTypeEnum.BRANCH_ADMIN.getType().equals(operateUserType);
    }

    /** 是否「理事会任职」操作人 */
    public boolean isCouncilOffer(String operateUserType) {
        return ProcessUserTypeEnum.COUNCIL_OFFER.getType().equals(operateUserType);
    }

    /** 是否「机构」类操作人（分支机构任职/管理员 + 理事会任职），需要本类在节点进入时解析候选人 */
    public boolean isOrgOperateType(String operateUserType) {
        return isBranchOperateType(operateUserType) || isCouncilOffer(operateUserType);
    }

    /**
     * 取该流程的发起分会（只有 OA 申请记录带分会）。
     *
     * @return 分会 id；取不到返回 null（由调用方按「取不到」处理）
     */
    public Long resolveApplyBranchId(XhyProcess process) {
        if (process == null || process.getSubjectId() == null
                || !Objects.equals(process.getProcessType(), ProcessTypeEnum.OA_APPLY.getType())) {
            return null;
        }
        xhyOaApply apply = oaApplyMapper.selectByPrimaryKey(process.getSubjectId());
        if (apply == null || apply.getBranchId() == null || apply.getBranchId() <= 0) {
            return null;
        }
        return apply.getBranchId().longValue();
    }

    /**
     * 取该节点运行期要落到流程实例上的机构 id。
     *
     * <p>分支机构跟发起分会走（取不到即跳过）；理事会不与分会绑定，恒定总会(0)，
     * 这样专委会发起的 OA 走到理事会节点时，取的是总会级职务的在任人。
     *
     * @return 机构 id；分支机构取不到发起分会时返回 null（由调用方按「取不到」处理）
     */
    private Long resolveOperateBranchId(XhyProcess process, String operateUserType) {
        if (isCouncilOffer(operateUserType)) {
            return GENERAL_BRANCH_ID;
        }
        return resolveApplyBranchId(process);
    }

    /**
     * 节点进入：解析候选人，命中则把「机构容器」落到流程实例，未命中则跳过节点。
     *
     * <p>落到流程实例的是<b>机构 id</b>而不是具体人：这样同一节点下任一人审批都算通过，
     * 且后续人员变动不影响在途流程。
     */
    public NodeResult enter(ProcessContext ctx) {
        XhyProcess process = ctx.getProcess();
        XhyProcessNode node = ctx.getCurrentNode();
        String operateUserType = node.getOperateUserType();
        Long branchId = resolveOperateBranchId(process, operateUserType);
        if (branchId == null) {
            return NodeResult.skip("未取到发起的分支机构信息，系统自动通过");
        }
        if (CollUtil.isEmpty(resolveUserIds(process.getShId(), operateUserType, branchId, node.getOperateUserId()))) {
            return NodeResult.skip(missOperatorMessage(operateUserType));
        }
        process.setOperateUser(branchId);
        process.setOperateUserType(operateUserType);
        return NodeResult.waitHere();
    }

    /**
     * 当前节点候选人 userId 列表。
     *
     * <p>用流程实例上的 operate_user / operate_user_type 解析：这样对「分支机构审核」这类
     * 由 Handler 在运行期写入类型的节点也适用，不必依赖节点上是否配了操作人。
     */
    public List<Long> resolveUserIds(XhyProcess process, XhyProcessNode node) {
        if (process == null || node == null) {
            return Collections.emptyList();
        }
        return resolveUserIds(process.getShId(), process.getOperateUserType(),
                process.getOperateUser(), node.getOperateUserId());
    }

    /**
     * 按显式取值解析候选人：节点通知路径只带流程实例的散字段、没有流程对象，用这个重载。
     *
     * @param shId            租户 id
     * @param operateUserType 操作人类型（branchOffer / councilOffer / branchAdmin）
     * @param branchId        机构 id（流程实例的 operate_user；理事会固定总会 0）
     * @param jobId           职务 id（节点的 operate_user_id，仅任职类操作人用）
     */
    public List<Long> resolveUserIds(Integer shId, String operateUserType, Long branchId, Long jobId) {
        if (shId == null || branchId == null || branchId < GENERAL_BRANCH_ID || !isOrgOperateType(operateUserType)) {
            return Collections.emptyList();
        }
        boolean isOffer = ProcessUserTypeEnum.BRANCH_OFFER.getType().equals(operateUserType) || isCouncilOffer(operateUserType);
        if (!isOffer && branchId <= GENERAL_BRANCH_ID) {
            // 管理员挂在具体分会上，总会(0)没有对应管理员
            return Collections.emptyList();
        }
        if (isOffer) {
            // 任职：按「机构 + 配置的职务」取在任人（节点的 operate_user_id 就是职务 id）；
            // 节点没配职务时视为无人，避免退化成「该机构全部任职人」
            if (jobId == null || jobId <= 0) {
                return Collections.emptyList();
            }
            return memberOfferReadSpi.getOfferUserIdsByBranchAndJob(shId, branchId.intValue(), jobId);
        }
        // 管理员：复用机构管理员查询，与「分支机构审核」节点口径一致
        List<XhyAdmin> admins = adminService.findAdminByBranch(shId, Collections.singletonList(branchId.intValue()));
        if (CollUtil.isEmpty(admins)) {
            return Collections.emptyList();
        }
        return admins.stream()
                .map(XhyAdmin::getUserId)
                .filter(id -> id != null && id > 0)
                .distinct()
                .collect(Collectors.toList());
    }

    /** 审批权限：当前登录人是否在本节点候选人内 */
    public boolean canAudit(XhyProcess process, Long userId, XhyProcessNode node) {
        if (userId == null || userId <= 0) {
            return false;
        }
        return resolveUserIds(process, node).contains(userId);
    }

    /**
     * 当前审批人展示名：分支机构是「分会名-职务名/管理员」，理事会是「理事会-职务名」。
     * 只显示职务名会出现一排「主任」，看不出是哪个分会。
     */
    public String displayName(XhyProcess process, XhyProcessNode node) {
        if (process == null) {
            return "";
        }
        return displayName(process.getShId(), process.getOperateUserType(), process.getOperateUser(), node);
    }

    /**
     * 按显式取值生成展示名：节点通知/批量展示路径没有流程对象时用。
     *
     * <p>节点为空时返回空串——此时读不到配置的职务名，显示「XX分会-」反而是噪声。
     */
    public String displayName(Integer shId, String operateUserType, Long branchId, XhyProcessNode node) {
        if (node == null) {
            return "";
        }
        String prefix;
        if (isCouncilOffer(operateUserType)) {
            // 理事会不挂在具体分会上，没有分会名可拼，用固定前缀与「XX专委会-主任」区分
            prefix = COUNCIL_DISPLAY_PREFIX + "-";
        } else {
            String branchName = resolveBranchName(shId, branchId);
            prefix = branchName == null ? "" : branchName + "-";
        }
        if (ProcessUserTypeEnum.BRANCH_OFFER.getType().equals(operateUserType) || isCouncilOffer(operateUserType)) {
            return prefix + (node.getOperateUserName() == null ? "" : node.getOperateUserName());
        }
        return prefix + ProcessUserTypeEnum.BRANCH_ADMIN.getDesc();
    }

    private String resolveBranchName(Integer shId, Long branchId) {
        if (shId == null || branchId == null || branchId <= 0) {
            return null;
        }
        ChamberBranchBo branch = chamberBranchReadSpi.getById(branchId.intValue());
        return branch == null ? null : branch.getBranchName();
    }

    private String missOperatorMessage(String operateUserType) {
        if (isCouncilOffer(operateUserType)) {
            return "未找到理事会任职人员，系统自动通过";
        }
        return ProcessUserTypeEnum.BRANCH_OFFER.getType().equals(operateUserType)
                ? "未找到该机构任职人员，系统自动通过"
                : "该机构未配置管理员，系统自动通过";
    }
}
