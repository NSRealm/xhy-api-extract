package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.util.StrUtil;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.dto.MemberFullInfoDto;
import com.shy.common.dto.bizForm.CompanyFormDto;
import com.shy.common.dto.bizForm.MemberFormDto;
import com.shy.common.dto.bizForm.UserFormDto;
import com.shy.common.enums.Constants;
import com.shy.common.enums.SmsTemplateEnum;
import com.shy.common.enums.SubjectEnum;
import com.shy.common.process.ProcessUserBo;
import com.shy.common.process.dto.ProcessAuditDto;
import com.shy.common.process.enums.ProcessNodeTypeEnum;
import com.shy.common.process.enums.ProcessStatusEnum;
import com.shy.common.process.enums.ProcessTypeEnum;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.DateUtils;
import com.shy.db.bo.PractitionerApplyBo;
import com.shy.db.dao.XhyMemberApplyMapper;
import com.shy.db.dto.MemberApplyAuditDto;
import com.shy.db.entity.*;
import com.shy.db.enums.ApplyStatusEnum;
import com.shy.db.enums.RefundStatusEnum;
import com.shy.db.event.MemberApplyApprovedEvent;
import com.shy.db.event.MemberApplyAuditNotifyEvent;
import com.shy.db.event.MemberApplyNoProcessEvent;
import com.shy.db.event.MemberApplyPassEnrichEvent;
import com.shy.db.process.pipeline.ProcessApplicationService;
import com.shy.db.service.*;
import com.shy.db.util.MemberBranchScopeGuard;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.ProcessAuditResultVo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import static com.shy.common.enums.StaticFieldPool.*;

/**
 * 入会申请审核服务实现 — 处理申请审核流程及审核通过后的会员创建
 *
 * @author : lxl
 * @since : 2020/8/6
 */
@Service
public class UserApplyAuditServiceImpl implements UserApplyAuditService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(UserApplyAuditServiceImpl.class);
    @Resource
    private XhyMemberApplyMapper memberApplyMapper;
    @Autowired
    private MemberBranchScopeGuard branchScopeGuard;
    @Autowired
    private CompanyService companyService;
    @Autowired
    private MemberService memberService;
    @Autowired
    private MemberOfferCandidateService memberOfferCandidateService;
    @Autowired
    private JobService jobService;
    @Autowired
    private MemberApplyNotifyService memberApplyNotifyService;
    @Autowired
    private RoleService roleService;
    @Autowired
    private UserService userService;
    @Autowired
    private AdminService adminService;
    /**
     * 发布域内事件（提交后异步通知交给 MemberApplyAuditNotifyListener 处理）
     */
    @Autowired
    private ApplicationEventPublisher eventPublisher;
    @Autowired
    private FormService formService;
    @Autowired
    private PayNotifyService payNotifyService;
    @Autowired
    private ChamberBranchService chamberBranchService;
    @Resource
    private ProcessApplicationService applicationService;
    @Autowired
    private ProcessService processService;
    @Autowired
    private ProcessTemplateService processTemplateService;
    @Autowired
    private MembershipPaymentService membershipPaymentService;
    @Autowired
    private PractitionerService practitionerService;
    @Autowired
    private UserApplyConfigService userApplyConfigService;
    @Autowired
    private ChamberConfigService chamberConfigService;
    private static final String AUDIT_REMARK_ADMIN_FINISH = "管理员结束申请";
    private static final String AUDIT_REMARK_APPLY_USER_FINISH = "申请人结束申请";

    // ==================== 审核操作方法 ====================
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void refuse(Integer shId, String reason, Long applyId) {
        // 审核拒绝一定发生在某个租户的流程实例内，shId 由流程回调透传；
        // 这里必须先按 id + sh_id 查回申请，避免跨租户按 id 驳回。
        XhyMemberApply memberApply = memberApplyMapper.selectByPrimaryKeyWithTenant(applyId, shId);
        if (memberApply == null) {
            throw new ValidateException("未找到申请信息！");
        }
        // 如果当前申请有已支付未退款的缴费，则不允许拒绝，必须先处理退款
        if (memberApply.getPayId() != null && memberApply.getPayId() > 0) {
            TkPayNotify payNotify = payNotifyService.getById(memberApply.getPayId());
            if (payNotify.getPayStatus() == 1) {
                payNotify.setRefundStatus(RefundStatusEnum.WAIT_REFUND.getStatus());
                payNotify.setRefundTime(new Date());
                payNotify.setUpdateTime(new Date());
                payNotifyService.saveOrUpdate(payNotify);
            }
        }
        memberApply.updateApplyStatus(ApplyStatusEnum.COMPLETE.getStatus());
        memberApply.setAuditStatus(2);
        memberApply.setAuditTime(new Date());
        memberApply.setReason(reason);
        updateApply(memberApply);
        // 入会申请 且不是申请人自己操作 则发送通知
        // 通知改到事务提交后发送（事件由 MemberApplyAuditNotifyListener 消费）：原先直接调用会在事务内入队，
        // 事务回滚也会把"审核拒绝"的通知发出去；驳回原因随事件传递
        if (memberApply.getApplyType() == 11 && !StrUtil.equals(reason, AUDIT_REMARK_APPLY_USER_FINISH)) {
            eventPublisher.publishEvent(new MemberApplyAuditNotifyEvent(memberApply, SmsTemplateEnum.JOIN_REFUSE.getType(), reason));
        }
    }

    @Override
    public void ignore(Long applyId) {
        ignore(applyId, null);
    }

    @Override
    public void ignore(Long applyId, Integer shId) {
        XhyMemberApply memberApply = shId == null ? memberApplyMapper.selectByPrimaryKey(applyId) : memberApplyMapper.selectByPrimaryKeyWithTenant(applyId, shId);
        if (memberApply == null) {
            throw new ValidateException("未找到申请信息！");
        }
        memberApply.updateApplyStatus(ApplyStatusEnum.WAIT_CHECK.getStatus());
        memberApply.setAuditStatus(3);
        memberApply.setAuditTime(new Date());
        updateApply(memberApply);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void userGetPass(XhyMemberApply apply) {
        Integer shId = apply.getShId();
        TKJob job = jobService.findById(apply.getApplyJob());
        if (job == null) {
            throw new ValidateException("参数错误，未找到职务信息！");
        }
        apply.setAuditStatus(1);
        apply.updateApplyStatus(ApplyStatusEnum.COMPLETE.getStatus());
        apply.setAuditTime(new Date());
        // 添加会员信息
        if (apply.getApplyType() == 11) {
            approveMemberApply(apply, shId, job);
        } else {
            addMemberOffer(apply, shId, job);
        }
        updateApply(apply);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void audit(MemberApplyAuditDto applyDto, Long userId, Integer shId) {
        XhyMemberApply apply = applyDto.getMemberApply();
        AssertUtils.error(apply.getId() == null, "applyId不能为空！");
        Integer auditStatus = apply.getAuditStatus();
        // 管理端必须按当前租户取申请，防止用其他协会的 applyId 审核
        XhyMemberApply memberApply = memberApplyMapper.selectByPrimaryKeyWithTenant(apply.getId(), shId);
        AssertUtils.error(memberApply == null, "申请不存在！");
        // 审核是写操作，同样按申请的归属机构收口：分会管理员只能审本机构的申请
        branchScopeGuard.assertApplyBranch(memberApply);
        if (auditStatus == 3) {
            ignore(apply.getId());
            return;
        }
        if (memberApply.getApplyJob() == null) {
            throw new ValidateException(!Objects.equals(memberApply.getLinkId(), 0L) ? "请选择任职职务" : "请选择会员等级！");
        }
        // 入会申请审核-带流程
        if (memberApply.getProcessId() != null) {
            XhyProcess process = processService.findProcessById(memberApply.getProcessId());
            // 如果当前申请有流程，则进入流程
            doAuditProcess(userId, auditStatus == 1 ? 1 : -1, apply.getReason(), process, applyDto.getFormAnswers(), applyDto.getNodeId());
            return;
        }
        // 代申请入会或者企业入驻
        switch (auditStatus) {
        case 1: 
            if (memberApply.getApplyType() == 11) {
                userGetPass(memberApply);
            } else {
                settleUserGetPass(memberApply, memberApply.getApplyJob());
            }
            // 通知放事务提交后异步发送（事件由 MemberApplyAuditNotifyListener 消费），
            // 避免因通知失败回滚已通过的会员创建
            eventPublisher.publishEvent(new MemberApplyAuditNotifyEvent(memberApply, SmsTemplateEnum.CHAMBER_JOIN_ACCEPT.getType()));
            break;
        case 2: 
            refuse(memberApply.getShId(), apply.getReason(), apply.getId());
            break;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void autoAudit(Integer shId, Integer payId) {
        List<XhyMemberApply> userApplies = findByPayId(payId);
        if (CollUtil.isEmpty(userApplies)) {
            throw new RuntimeException("订单未找到申请记录！payId：" + payId);
        }
        // 缺流程实例的申请：不再直接抛异常（会让支付回调失败，而渠道重投又被"重复回调"拦掉 → 业务永久未执行，
        // 见 TD-018-风险）。本次跳过自动审核，收集后发布事件在提交后异步告警，交由人工补流程。
        List<Long> noProcessApplyIds = new ArrayList<>(1);
        userApplies.forEach(e -> {
            // 如果当前记录申请状态是待缴费/对公待确认，进入审核流程，如果无需审核则直接通过
            if (e.getProcessId() == null) {
                log.error("==========入会流程流转未找到流程实例id，applyId:{}", e.getId());
                noProcessApplyIds.add(e.getId());
                return;
            }
            e.updateApplyStatus(ApplyStatusEnum.WAIT_CHECK.getStatus());
            updateApply(e);
            applicationService.audit(new ProcessAuditDto(e.getProcessId(), e.getOpUser(), 1, "缴纳会费"));
        });
        if (!noProcessApplyIds.isEmpty()) {
            eventPublisher.publishEvent(new MemberApplyNoProcessEvent(shId, payId, noProcessApplyIds));
        }
    }

    @Override
    public void batchResendPayNotice(Integer shId, List<Long> applyIds, Long userId) {
        AssertUtils.error(shId == null, "商会id不能为空");
        AssertUtils.error(CollUtil.isEmpty(applyIds), "请选择要通知的申请记录");
        XhyAdmin admin = adminService.getByUserId(userId);
        boolean chamberMismatch = admin == null || admin.getShId() == null || (admin.getShId() != 0 && !Objects.equals(admin.getShId(), shId));
        AssertUtils.error(chamberMismatch, "无操作权限");
        List<Long> distinctApplyIds = applyIds.stream().distinct().collect(Collectors.toList());
        ZPExample applyExample = new ZPExample(XhyMemberApply.class);
        applyExample.and().andEqualTo("shId", shId).andEqualTo("applyType", 11).andEqualTo("deleted", 0).andIn("id", distinctApplyIds);
        List<XhyMemberApply> memberApplies = memberApplyMapper.selectByExample(applyExample);
        AssertUtils.error(memberApplies.size() != distinctApplyIds.size(), "部分申请记录不存在，请刷新后重试");
        Integer adminBranch = admin.getAdminBranch();
        if (adminBranch != null && adminBranch > 0) {
            boolean hasUnauthorizedApply = memberApplies.stream().anyMatch(apply -> !Objects.equals(apply.getBranchId(), adminBranch) && !Objects.equals(apply.getOfferBranch(), adminBranch));
            AssertUtils.error(hasUnauthorizedApply, "无操作权限");
        }
        List<Long> processIds = memberApplies.stream().map(XhyMemberApply::getProcessId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        AssertUtils.error(processIds.size() != memberApplies.size(), "仅支持会费缴纳节点待缴费状态的申请记录");
        Map<Long, XhyProcess> processMap = processService.findByIds(shId, processIds).stream().collect(Collectors.toMap(XhyProcess::getId, Function.identity()));
        AssertUtils.error(processMap.size() != processIds.size(), "部分申请流程不存在，请刷新后重试");
        boolean hasMissingNode = processMap.values().stream().anyMatch(process -> process.getNodeId() == null);
        AssertUtils.error(hasMissingNode, "仅支持会费缴纳节点待缴费状态的申请记录");
        List<Long> nodeIds = processMap.values().stream().map(XhyProcess::getNodeId).distinct().collect(Collectors.toList());
        Map<Long, XhyProcessNode> nodeMap = processTemplateService.getNodeByIds(shId, nodeIds).stream().collect(Collectors.toMap(XhyProcessNode::getId, Function.identity()));
        for (XhyMemberApply apply : memberApplies) {
            XhyProcess process = processMap.get(apply.getProcessId());
            XhyProcessNode currentNode = process == null ? null : nodeMap.get(process.getNodeId());
            boolean invalidProcess = process == null || !Objects.equals(process.getSubjectId(), apply.getId()) || !Objects.equals(process.getProcessType(), ProcessTypeEnum.MEMBER_APPLY.getType()) || !Objects.equals(process.getProcessStatus(), ProcessStatusEnum.AUDITING.getType());
            boolean invalidNode = currentNode == null || !ProcessNodeTypeEnum.MEMBER_PAY.getCode().equals(currentNode.getType());
            AssertUtils.error(invalidProcess || invalidNode, "仅支持会费缴纳节点待缴费状态的申请记录");
        }
        for (XhyMemberApply apply : memberApplies) {
            memberApplyNotifyService.sendApplyAuditToUser(apply, SmsTemplateEnum.MEMBER_APPLY_PAY.getType(), null);
        }
    }

    @Override
    public void closeApply(Long id, Integer shId) {
        XhyMemberApply memberApply = memberApplyMapper.selectByPrimaryKeyWithTenant(id, shId);
        if (memberApply == null) {
            throw new ValidateException("未找到申请信息！");
        }
        memberApply.setAuditStatus(-1);
        memberApply.setApplyStatus(ApplyStatusEnum.COMPLETE.getStatus());
        updateApply(memberApply);
    }

    @Override
    public void revokeApply(Long applyId, Long userId) {
        // 获取申请信息
        XhyMemberApply memberApply = memberApplyMapper.selectByPrimaryKey(applyId);
        if (memberApply == null) {
            throw new ValidateException("未找到申请信息！");
        }
        if (memberApply.getOpUser() == null) {
            throw new ValidateException("申请人信息不存在！");
        }
        // 校验是否为本人或管理员操作
        if (!memberApply.getOpUser().equals(userId) && !adminService.getIsAdminByUserId(userId)) {
            throw new ValidateException("无操作权限，仅申请人或管理员可操作撤回！");
        }
        // 结束流程
        ProcessAuditDto dto = new ProcessAuditDto();
        dto.setShId(memberApply.getShId());
        dto.setProcessId(memberApply.getProcessId());
        dto.setAuditStatus(-2);
        dto.setAuditRemark(memberApply.getOpUser().equals(userId) ? AUDIT_REMARK_APPLY_USER_FINISH : AUDIT_REMARK_ADMIN_FINISH);
        processService.adminTerminate(dto, userId);
    }

    // ==================== 会员创建私有方法 ====================
    private void addMemberOffer(XhyMemberApply apply, Integer shId, TKJob job) {
        memberOfferCandidateService.addFromApply(apply);
    }

    private void resetMemberShipTime(XhyMembershipPayment membershipPayment) {
        if (Constants.isForever(membershipPayment.getEndTime())) {
            membershipPayment.setEndTime(Constants.FOREVER);
            membershipPayment.setEffectiveTime(Constants.FOREVER);
            return;
        }
        if (membershipPayment.getStartTime() != null) {
            int days = DateUtils.daysOfTwo(membershipPayment.getStartTime(), new Date());
            if (days > 0) {
                membershipPayment.setStartTime(new Date());
                membershipPayment.setEndTime(DateUtils.addDay(membershipPayment.getEndTime(), days));
            }
        }
    }

    private void settleUserGetPass(XhyMemberApply apply, Integer jobId) {
        Integer shId = apply.getShId();
        TKJob job = jobService.findById(jobId);
        if (job == null) {
            throw new ValidateException("参数错误，未找到职务信息！");
        }
        apply.setAuditStatus(1);
        apply.updateApplyStatus(ApplyStatusEnum.COMPLETE.getStatus());
        apply.setAuditTime(new Date());
        approveMemberApply(apply, shId, job);
        updateApply(apply);
    }

    /**
     * 审核通过（事务1）：**只做前置校验 + 发布提交后事件**，不再建会员、也不预生成会员 id。
     * <p>
     * 会员创建与会费/有效期回填移到事务提交后执行（见 {@link #createMemberAfterApprove}）：
     * 原先这条链在同一个事务里跨 12 张表持锁到 commit（设计说明书 v2 §3）。
     * <p>
     * 幂等不靠占位：建会员与「回写 {@code xhy_member_apply.member_id}」在**同一个事务**里，
     * 失败整体回滚（member_id 仍为空 → 重试自然重来），成功即已记录（重试看到 member_id 非空直接跳过）。
     */
    private void approveMemberApply(XhyMemberApply apply, Integer shId, TKJob job) {
        // 支付前置校验留在事务1：校验不过就不该把申请置为"已通过"（原先在 addMember 内，语义不变）
        validateApplyPayable(apply);
        // 建会员 + 会费/有效期移到提交后：发布 AFTER_COMMIT 事件，由 MemberApplyApprovedListener 消费
        eventPublisher.publishEvent(new MemberApplyApprovedEvent(shId, apply.getId()));
    }

    /**
     * 审核通过前的支付校验（事务1 内执行，失败直接抛错 → 审核状态一起回滚）。
     */
    private void validateApplyPayable(XhyMemberApply apply) {
        if (apply.getPayId() == null || apply.getPayId() <= 0) {
            return;
        }
        TkPayNotify payNotify = payNotifyService.getById(apply.getPayId());
        if (payNotify == null) {
            return;
        }
        if (payNotify.getPayStatus() != 1 && payNotify.getPayType() == 3) {
            throw new ValidateException("请先去处理对公转账审核！");
        }
        if (payNotify.getRefundStatus() == 3) {
            throw new ValidateException("用户订单已退款，无法通过审核！");
        }
    }

    /**
     * 计算"已缴费至"：订单已支付时取会费缴纳记录的到期时间。
     * <p>
     * 动态模式（{@code role.memberModel == 2}）下订单生成时间与审核通过时间存在时间差，需按当前时间重置缴纳周期；
     * 重置作用于传入的缴纳记录实例，该实例随后会由 {@link #applyMembershipExpire} 一起落库。
     */
    private Date resolvePayedTo(Integer shId, TKJob job, XhyMembershipPayment membershipPayment, TkPayNotify payNotify) {
        if (membershipPayment == null || payNotify == null) {
            return null;
        }
        ZpRole role = roleService.getByRoleCode(shId, job.getRoleCode());
        if (role != null && role.getMemberModel() == 2) {
            resetMemberShipTime(membershipPayment);
        }
        return payNotify.getPayStatus() == 1 ? membershipPayment.getEndTime() : null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createMemberAfterApprove(Integer shId, Long applyId) {
        // 重新读申请：本方法在审核事务提交后执行，读到的都是最终值
        XhyMemberApply apply = memberApplyMapper.selectByPrimaryKey(applyId);
        if (apply == null) {
            log.error("建会员失败：未找到申请, shId={}, applyId={}", shId, applyId);
            return null;
        }
        // 幂等出口：member_id 已回写即表示建会员已经成功过（本方法失败时整体回滚，不会留下"半截"记录）
        if (apply.getMemberId() != null && apply.getMemberId() > 0) {
            log.info("建会员跳过：该申请已记录会员, applyId={}, memberId={}", applyId, apply.getMemberId());
            return apply.getMemberId();
        }
        TKJob job = jobService.findById(apply.getApplyJob());
        if (job == null) {
            throw new ValidateException("参数错误，未找到职务信息！");
        }
        XhyMembershipPayment membershipPayment = null;
        TkPayNotify payNotify = null;
        if (apply.getPayId() != null && apply.getPayId() > 0) {
            membershipPayment = membershipPaymentService.getOneByPayId(apply.getPayId());
            payNotify = payNotifyService.getById(apply.getPayId());
        }
        Date payedTo = resolvePayedTo(shId, job, membershipPayment, payNotify);
        MemberFullInfoDto memberDetail = getApplyAnswer(shId, apply, job, payedTo);
        Long createdId = memberService.createMember(memberDetail);
        MemberFormDto memberInfo = memberDetail.getMember();
        XhyMember member = new XhyMember();
        BeanUtils.copyProperties(memberInfo, member);
        member.setId(createdId);
        // 回写申请上的会员 id：**必须与本事务内的建会员同生共死** —— 这是整条重试链的幂等依据
        //（成功才记录；失败整体回滚后 member_id 仍为空，重试自然重来，不会建出第二个会员）
        XhyMemberApply memberIdUpdate = new XhyMemberApply();
        memberIdUpdate.setId(applyId);
        memberIdUpdate.setMemberId(createdId);
        memberIdUpdate.setUpdateTime(new Date());
        memberApplyMapper.updateByPrimaryKeySelective(memberIdUpdate);
        // 会费缴纳记录回填 + 会员有效期：与建会员同属本事务，同生共死（决定"会员是否有效"）
        applyMembershipExpire(createdId, member, job, membershipPayment, payNotify);
        // 其余（登录绑定/拟任职候选）是可重跑的边缘步骤：发布事件，由 MemberApplyPassEnrichListener
        // 在本事务提交后异步补齐。会员编号与会员证由会员创建提交后的统一链路负责（先出编号再发证）。
        eventPublisher.publishEvent(new MemberApplyPassEnrichEvent(shId, createdId, apply, memberDetail));
        return createdId;
    }

    /**
     * 回写会费缴纳记录与会员有效期（核心字段：决定会员是否有效）。
     * <p>
     * 必须与「会员已创建 + 申请已通过」同事务落库：原先放在事务提交后的富数据补齐里、失败只记日志（无兜底），
     * 会出现"会员已审核通过但有效期/会费缴纳记录没落"。代价仅两次本地写（无外部调用），远小于原先担心的锁等待。
     */
    private void applyMembershipExpire(Long memberId, XhyMember member, TKJob job, XhyMembershipPayment membershipPayment, TkPayNotify payNotify) {
        // 申请之前已支付：回填会费缴纳记录的 memberId，并按缴纳记录的有效期回写会员有效期
        if (membershipPayment != null && payNotify != null && payNotify.getPayStatus() == 1) {
            membershipPayment.setEffective(true);
            membershipPayment.setMemberId(memberId);
            membershipPaymentService.update(membershipPayment);
            memberService.updateMemberPayedToAndExpireTime(membershipPayment.getMemberId(), membershipPayment.getEndTime(), null);
            return;
        }
        // 职务本身需要缴费、但因员工折扣为 0 导致无需缴费：按职务周期续一年/一届
        if (BigDecimal.ZERO.compareTo(job.getMembershipFees()) != 0) {
            BigDecimal memberShipFee = memberService.getMembershipFeeByMemberId(member, job);
            if (memberShipFee != null && BigDecimal.ZERO.compareTo(memberShipFee) == 0) {
                Date expireTime = memberService.getJobExpireTime(new Date(), 1, job);
                memberService.updateMemberPayedToAndExpireTime(memberId, expireTime, null);
            }
        }
    }

    private MemberFullInfoDto getApplyAnswer(Integer shId, XhyMemberApply apply, TKJob job, Date payedTo) {
        Long applyFormId = getApplyFormId(apply);
        Map<Long, List<XhyFormAnswer>> ansMap = formService.getAnsByRecordId(apply.getShId(), applyFormId, apply.getId());
        if (CollUtil.isEmpty(ansMap)) {
            throw new ValidateException("未找到提交的申请信息！");
        }
        List<XhyFormPage> pageList = formService.getPageList(shId, applyFormId);
        MemberFullInfoDto memberDetail = new MemberFullInfoDto();
        memberDetail.setLinkId(apply.getLinkId());
        if (apply.getMemberType() == 1) {
            UserFormDto userDetail = userService.getUserDetailWithFormAnswer(apply.getSubjectId());
            memberDetail.setUser(userDetail);
        } else {
            CompanyFormDto company = companyService.getCompanyWithFormAnswer(apply.getSubjectId());
            UserFormDto userDetail = userService.getUserDetailWithFormAnswer(company.getAdminId());
            memberDetail.setCompany(company);
            memberDetail.setUser(userDetail);
        }
        Map<Long, XhyFormPage> pageMap = pageList.stream().collect(Collectors.toMap(XhyFormPage::getId, Function.identity()));
        List<UserFormDto> contactList = new ArrayList<>(1);
        MemberFormDto member = new MemberFormDto();
        for (Map.Entry<Long, List<XhyFormAnswer>> entry : ansMap.entrySet()) {
            XhyFormPage formPage = pageMap.get(entry.getKey());
            if (SubjectEnum.MEMBER_FIELD_FORM.getSubjectType() != formPage.getFlag() && SubjectEnum.CONTACT_FIELD_FORM.getSubjectType() != formPage.getFlag()) {
                continue;
            }
            for (XhyFormAnswer answer : entry.getValue()) {
                // id替换为引用字段的id
                answer.getAnswers().forEach(e -> e.setId(e.getRefId()));
                if (SubjectEnum.MEMBER_FIELD_FORM.getSubjectType() == formPage.getFlag()) {
                    member.setFormAnswers(answer.getAnswers());
                    member.fillPropertyValues();
                } else {
                    UserFormDto contact = new UserFormDto();
                    // 设置上联系人的拓展字段
                    contact.setFormAnswers(answer.getAnswers());
                    contact.fillPropertyValues();
                    if (StringUtils.isNotBlank(contact.getMobile()) || StringUtils.isNotBlank(contact.getUsername())) {
                        contactList.add(contact);
                    }
                }
            }
        }
        memberDetail.setShId(shId);
        member.setShId(shId);
        member.setMemberType(apply.getMemberType());
        member.setBranchId(apply.getBranchId());
        member.setApplyJob(job.getJobName());
        // 只有协会的单位会员展示形式为默认展现类型
        XhyGlobalConfig globalConfig = chamberConfigService.getGlobalConfig(shId);
        if (apply.getMemberType() != null && apply.getMemberType() == 2) {
            if (globalConfig.getShowType() != null) {
                member.setShowType(globalConfig.getShowType());
            } else {
                member.setShowType(2);
            }
        } else {
            member.setShowType(1);
        }
        member.setJoinTime(new Date());
        member.setPayedTo(payedTo);
        // 动态模式设置有效期，固定模式设置已缴费至
        ZpRole role = roleService.getByRoleCode(shId, job.getRoleCode());
        if (role.getMemberModel() == 2) {
            member.setExpireTime(DateUtils.addDay(new Date(), globalConfig.getMemberProbation()));
        }
        member.setJobId(Collections.singletonList(job.getId()));
        memberDetail.setIsSettle(apply.getApplyType() == 12);
        // 添加入会申请通过后的会员字段答案
        addSpecialFields(shId, member, job);
        // 会员编号不在此生成：已移到「会员创建事务提交后」的补齐步骤
        // （MemberWriteServiceImpl.enrichMemberAfterCreate → MemberNoGenerateService.fillMemberNoAfterCreate）。
        // 取号是可重跑的边缘步骤，不该占用审核事务的锁窗口；会员证随后在同一条提交后链路上按该编号发放。
        memberDetail.setMember(member);
        memberDetail.setContactUserList(contactList);
        if (apply.getPractitionerType() != null && apply.getPractitionerType() > 0) {
            PractitionerApplyBo applyBo = new PractitionerApplyBo();
            applyBo.setPractitionerType(apply.getPractitionerType());
            applyBo.setShId(apply.getShId());
            applyBo.setSubjectId(apply.getSubjectId());
            if (apply.getMemberType() == 1) {
                practitionerService.saveByApply(applyBo, memberDetail.getUser().getFormAnswers());
            } else {
                practitionerService.saveByApply(applyBo, memberDetail.getCompany().getFormAnswers());
            }
        }
        return memberDetail;
    }

    private void addSpecialFields(Integer shId, MemberFormDto member, TKJob job) {
        Map<String, List<FormAnswerItem>> ansMap = member.getFormAnswers().stream().filter(e -> e.getId() > 0).collect(Collectors.toMap(FormFieldBo::getAnswerMapKey, FormFieldBo::getAnswerItems));
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        List<XhyFormField> memberFields = formService.getFields(shId, formConfig.getMemberPool(), false);
        Map<Integer, String> branchMap = chamberBranchService.getBranchMap(shId, true);
        List<FormFieldBo> ans = memberFields.stream().map(e -> {
            FormFieldBo formFieldBo = new FormFieldBo();
            BeanUtils.copyProperties(e, formFieldBo);
            formFieldBo.setAnswerItems(ansMap.getOrDefault(e.getAnswerMapKey(), new ArrayList<>(0)));
            if (Objects.equals(e.getFieldProperty(), JOB_ID.getFieldProperty()) || Objects.equals(e.getFieldProperty(), APPLY_JOB.getFieldProperty())) {
                formFieldBo.setAnswerItems(Collections.singletonList(new FormAnswerItem(job.getJobName(), String.valueOf(job.getId()))));
            }
            if (Objects.equals(e.getFieldProperty(), PAYED_TO.getFieldProperty())) {
                formFieldBo.setAnswerItems(Collections.singletonList(new FormAnswerItem(DateUtils.formatDate(member.getPayedTo(), "yyyy-MM-dd"))));
            }
            if (Objects.equals(e.getFieldProperty(), EXPIRE_TIME.getFieldProperty())) {
                formFieldBo.setAnswerItems(Collections.singletonList(new FormAnswerItem(DateUtils.formatDate(member.getExpireTime(), "yyyy-MM-dd"))));
            }
            if (Objects.equals(e.getFieldProperty(), JOIN_TIME.getFieldProperty())) {
                formFieldBo.setAnswerItems(Collections.singletonList(new FormAnswerItem(DateUtils.formatDate(member.getJoinTime(), "yyyy-MM-dd"))));
            }
            if (COMMITTEES.getFieldProperty().equals(e.getFieldProperty())) {
                formFieldBo.getAnswerItems().removeIf(a -> StringUtils.isBlank(a.getBizValue()));
                formFieldBo.getAnswerItems().forEach(a -> {
                    a.setAnswer(branchMap.getOrDefault(Integer.parseInt(a.getBizValue()), ""));
                });
            }
            if (Objects.equals(e.getFieldProperty(), BRANCH_ID.getFieldProperty())) {
                formFieldBo.setAnswerItems(Collections.singletonList(new FormAnswerItem(branchMap.get(member.getBranchId()), String.valueOf(member.getBranchId()))));
            }
            return formFieldBo;
        }).collect(Collectors.toList());
        member.setFormAnswers(ans);
    }

    // ==================== 流程审核私有方法 ====================
    private void doAuditProcess(Long userId, Integer auditStatus, String auditRemark, XhyProcess process, List<FormFieldBo> auditAnswers, Long expectedNodeId) {
        XhyMemberApply userApply = memberApplyMapper.selectByPrimaryKey(process.getSubjectId());
        ProcessAuditDto processAuditDto = new ProcessAuditDto(process.getId(), userId, auditStatus, auditRemark);
        processAuditDto.setAnswer(auditAnswers);
        // 期望节点 = 打开审核页时看到的节点：另一个页面已经审核过时，当前节点已变，
        // 不声明就会把新节点当成这次审核审批掉（流程连跳），这里交给公共的节点校验拦截
        if (expectedNodeId != null) {
            processAuditDto.setCurNodeId(expectedNodeId);
        } else {
            log.warn("入会申请审核未携带期望节点，无法拦截停留页面的重复审核：applyId={}, processId={}, userId={}", process.getSubjectId(), process.getId(), userId);
        }
        ProcessAuditResultVo auditResultVo = applicationService.audit(processAuditDto);
        // 根据流程状态更新入会申请状态
        if (auditResultVo != null && auditResultVo.getNextNode() != null) {
            int applyStatus = userApply.getApplyStatus();
            ProcessUserBo processUserBo = new ProcessUserBo();
            processUserBo.setNodeType(auditResultVo.getNextNode().getType());
            userApply.setProcessUserBo(processUserBo);
            if (applyStatus != userApply.getApplyStatus()) {
                XhyMemberApply item = new XhyMemberApply();
                item.setId(userApply.getId());
                item.setApplyStatus(userApply.getApplyStatus());
                updateApply(item);
            }
        }
    }

    // ==================== 重复的轻量工具方法（避免循环依赖） ====================
    /**
     * 获取申请对应的表单ID
     */
    @Override
    public Long getApplyFormId(XhyMemberApply apply) {
        if (apply.getApplyType() == 12) {
            XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(apply.getShId());
            return formConfig.getSettleApplyForm();
        } else if (apply.getApplyType() == 13) {
            XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(apply.getShId());
            return formConfig.getOfferForm();
        } else {
            return userApplyConfigService.getMemberApplyFormId(apply.getShId(), apply.getMemberType(), apply.getPractitionerType());
        }
    }

    /**
     * 更新申请记录（与 {@link UserApplyServiceImpl#update} 逻辑一致，避免循环依赖）
     */
    private void updateApply(XhyMemberApply updateItem) {
        updateItem.setUpdateTime(new Date());
        memberApplyMapper.updateByPrimaryKeySelective(updateItem);
    }

    /**
     * 按支付ID查找申请记录（与 {@link UserApplyServiceImpl#findByPayId} 逻辑一致，避免循环依赖）
     */
    private List<XhyMemberApply> findByPayId(Integer payId) {
        ZPExample example = new ZPExample(XhyMemberApply.class);
        example.and().andEqualTo("payId", payId).andEqualTo("deleted", false);
        return memberApplyMapper.selectByExample(example);
    }

    /**
     * 设置申请主体名称
     */
    @Override
    public void setApplySubject(XhyMemberApply apply) {
        if (apply == null) {
            return;
        }
        if (apply.getSubjectId() != null) {
            if (apply.getMemberType() == 1) {
                XhyUser user = userService.getById(apply.getSubjectId());
                apply.setApplySubject(user.getUsername());
            } else {
                XhyCompany company = companyService.findById(apply.getSubjectId(), false);
                apply.setApplySubject(company.getCompanyName());
            }
        }
    }
}
