package com.shy.db.listener;

import com.shy.common.dto.MemberFullInfoDto;
import com.shy.common.process.enums.ProcessNodeTypeEnum;
import com.shy.db.entity.XhyMemberApply;
import com.shy.db.entity.XhyProcess;
import com.shy.db.entity.ZpLogin;
import com.shy.db.event.MemberApplyPassEnrichEvent;
import com.shy.db.service.LoginService;
import com.shy.db.service.MemberOfferCandidateService;
import com.shy.db.service.ProcessService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * 入会审核通过后边缘富数据补齐的异步副作用监听器（登录绑定、拟任职候选）。
 * <p>
 * 为什么单独成监听 bean，而不是留在 {@code UserApplyAuditServiceImpl} 里"自己发自己听"：
 * ① 监听方法不在服务接口上，一旦容器改用 JDK 动态代理（{@code spring.aop.proxy-target-class=false}），
 * {@code ApplicationListenerMethodAdapter} 反射调用会因"代理不是 impl 类实例"直接抛 {@code IllegalArgumentException}，
 * {@code @Async} 也会失效；
 * ② 「事务内的业务写」与「提交后要补什么」同处一个类，事务边界审查和单测都容易漏；
 * ③ 与 member 域既有范式一致（见 {@code MemberApplyAuditNotifyListener}）。
 * <p>
 * 边界：会费到期时间决定会员是否有效，已在核心事务内落库（{@code applyMembershipExpire}）；
 * 会员编号与会员证由「会员创建提交后」的统一链路负责（{@code MemberEnrichAfterCreateListener}，
 * 先出编号再发证）；{@code applyJob} 在 {@code getApplyAnswer} 组装会员时已随插入落库，此处不重复回写。
 * <p>
 * 事件刻意**不实现** {@code InvokeAsync}：那样会被 {@code EventConfig} 在「发布时」就丢线程池（即提交前）。
 */
@Component
public class MemberApplyPassEnrichListener {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Resource
    private LoginService loginService;
    @Resource
    private ProcessService processService;
    @Resource
    private MemberOfferCandidateService memberOfferCandidateService;

    /**
     * 事务提交后异步补齐入会审核通过后的边缘富数据。
     * <p>
     * 在异步线程执行：不阻塞请求线程，且没有"已提交事务遗留连接仍绑定"的写库隐患（每次写都走正常提交）。
     * 补齐逻辑内部已 catch 并记日志，本方法不抛异常。
     */
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void handleMemberApplyPassEnrich(MemberApplyPassEnrichEvent event) {
        enrichMemberApplyPass(event.getShId(), event.getMemberId(), event.getApply(), event.getMemberDetail());
    }

    /**
     * 边缘富数据补齐（登录绑定、拟任职候选）。各步骤以 memberId 幂等，失败只记日志，不影响
     * "会员已创建 + 申请已通过"的核心状态，交由对账/重试补齐。
     */
    private void enrichMemberApplyPass(Integer shId, Long memberId, XhyMemberApply apply,
                                       MemberFullInfoDto memberDetail) {
        try {
            // 如果申请人和登录人一致，绑定会员信息
            if (apply.getOpUser() != null && apply.getOpUser().equals(apply.getSubjectId())) {
                ZpLogin login = loginService.getByUserId(apply.getOpUser());
                if (login != null) {
                    login.setMemberId(memberId);
                    login.setUserId(memberDetail.getUser().getUserId());
                    loginService.updateById(login);
                }
            }

            // 拟任职审核通过：默认进入候选；职务开启「无需选举」时直接转正
            if (apply.getOfferBranch() != null) {
                XhyProcess process = processService.findProcessById(apply.getProcessId());
                Integer auditLogExist = processService.getBranchAuditLogExist(shId, apply.getProcessId(),
                        process.getProcessTemplateId(), ProcessNodeTypeEnum.OFFER_AUDIT);
                if (auditLogExist >= 1) {
                    if (apply.getLinkId() == null || apply.getLinkId() <= 0) {
                        apply.setLinkId(memberId);
                    }
                    if (Objects.equals(apply.getMemberType(), 2) && memberDetail.getUser() != null) {
                        apply.setSubjectId(memberDetail.getUser().getUserId());
                    }
                    memberOfferCandidateService.addFromApply(apply);
                }
            }
        } catch (Exception e) {
            logger.error("入会审核通过后富数据补齐失败 shId={} memberId={}", shId, memberId, e);
        }
    }
}
