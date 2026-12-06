package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.shy.db.dao.XhyInvoiceRetryMapper;
import com.shy.db.eleInvoice.context.EleInvoiceHandlerContext;
import com.shy.db.eleInvoice.dto.LoginAuthState;
import com.shy.db.eleInvoice.exception.EleInvoiceApiException;
import com.shy.db.eleInvoice.handler.EleInvoiceHandler;
import com.shy.db.eleInvoice.support.InvoiceFailClassifier;
import com.shy.db.eleInvoice.support.InvoiceRetryPolicy;
import com.shy.db.entity.XhyInvoiceRetry;
import com.shy.db.entity.ZpInvoiceRecord;
import com.shy.db.enums.InvoiceFailStageEnum;
import com.shy.db.enums.InvoiceRetryFailTypeEnum;
import com.shy.db.enums.InvoiceStatusEnum;
import com.shy.db.service.InvoiceRetryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 全自动开票失败重试任务实现。
 * <p>
 * 事务说明：登记/清理/排期都是"单表小批量写、不含外部调用"的短操作，**不额外包事务**——
 * 分类前要调第三方探测授权态，把外部调用包进事务正是死锁温床。
 */
@Service
public class InvoiceRetryServiceImpl implements InvoiceRetryService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(InvoiceRetryServiceImpl.class);
    /**
     * 首次失败在 1 分钟后重试（之后按 {@link InvoiceRetryPolicy#TRANSIENT_BACKOFF_MINUTES} 退避）
     */
    private static final long FIRST_RETRY_DELAY_MILLIS = 60 * 1000L;
    private static final long MILLIS_PER_MINUTE = 60 * 1000L;
    @Autowired
    private XhyInvoiceRetryMapper invoiceRetryMapper;
    @Autowired
    private EleInvoiceHandlerContext invoiceHandlerContext;

    @Override
    public void recordFailure(InvoiceFailStageEnum stage, Throwable error, Integer shId, Long invoiceRecordId, Integer notifyId, String reason) {
        if (shId == null || invoiceRecordId == null || notifyId == null) {
            return;
        }
        try {
            XhyInvoiceRetry task = buildTask(stage, null, error, shId, invoiceRecordId, notifyId, reason, new HashMap<>(2));
            if (task == null) {
                // 分类为不可重试（信息错误/配置问题）：历史任务一并清掉，避免用旧排期继续重试
                invoiceRetryMapper.deleteByInvoiceRecordId(invoiceRecordId);
                return;
            }
            invoiceRetryMapper.upsertBatch(Collections.singletonList(task));
        } catch (Exception e) {
            // 重试登记只是兜底能力：库/第三方异常不能影响开票主流程（支付回调、批量开票、确认任务）
            log.error("自动开票失败登记重试任务异常 shId={} invoiceRecordId={}", shId, invoiceRecordId, e);
        }
    }

    @Override
    public void recordFailures(InvoiceFailStageEnum defaultStage, List<ZpInvoiceRecord> records, Map<Long, InvoiceRetryFailTypeEnum> knownTypes) {
        if (CollUtil.isEmpty(records)) {
            return;
        }
        try {
            // 授权态是协会级：同一批只探一次，避免一单一次第三方调用
            Map<Integer, LoginAuthState> probeCache = new HashMap<>(4);
            List<XhyInvoiceRetry> tasks = new ArrayList<>(records.size());
            List<Long> noRetryRecordIds = new ArrayList<>();
            for (ZpInvoiceRecord record : records) {
                // 只登记终态失败：开票中/已开票/已红冲等由各自链路收敛，不在此排队
                if (record == null || record.getId() == null || !Objects.equals(InvoiceStatusEnum.FAIL.getInvoiceStatus(), record.getStatus())) {
                    continue;
                }
                // 我方固定文案（等待出票超时/配置失效）按前缀细化阶段，其余按调用方给的阶段走
                InvoiceFailStageEnum stage = InvoiceFailClassifier.resolveStage(record.getAutoInvoiceReason(), defaultStage);
                InvoiceRetryFailTypeEnum knownType = knownTypes == null ? null : knownTypes.get(record.getId());
                XhyInvoiceRetry task = buildTask(stage, knownType, null, record.getShId(), record.getId(), record.getOrderId(), record.getAutoInvoiceReason(), probeCache);
                if (task == null) {
                    noRetryRecordIds.add(record.getId());
                } else {
                    tasks.add(task);
                }
            }
            if (!noRetryRecordIds.isEmpty()) {
                invoiceRetryMapper.deleteByInvoiceRecordIds(noRetryRecordIds);
            }
            if (!tasks.isEmpty()) {
                invoiceRetryMapper.upsertBatch(tasks);
            }
        } catch (Exception e) {
            // 同 recordFailure：登记失败不能影响本轮开票结果落库与收尾（Redis 队列归还等）
            log.error("自动开票失败批量登记重试任务异常 记录数={}", records.size(), e);
        }
    }

    @Override
    public void clear(Long invoiceRecordId) {
        if (invoiceRecordId != null) {
            invoiceRetryMapper.deleteByInvoiceRecordId(invoiceRecordId);
        }
    }

    @Override
    public List<XhyInvoiceRetry> findDueTasks(Date now, int limit) {
        return invoiceRetryMapper.selectDueTasks(now, limit);
    }

    @Override
    public boolean claim(XhyInvoiceRetry task) {
        if (task == null || task.getId() == null) {
            return false;
        }
        // 到期比较与扫描用同一个应用侧时钟，避免数据库时区/时钟偏差导致抢占永远失败
        Date now = new Date();
        Date leaseUntil = new Date(now.getTime() + InvoiceRetryPolicy.CLAIM_LEASE_MINUTES * MILLIS_PER_MINUTE);
        return invoiceRetryMapper.claimTask(task.getId(), task.getRetryCount(), now, leaseUntil) > 0;
    }

    @Override
    public void watch(XhyInvoiceRetry task) {
        if (task == null || task.getId() == null) {
            return;
        }
        // 提交成功说明"提交待开"这一步过了，但确认开具可能还要 10 分钟：保留任务行等确认结果，
        // 确认成功下一轮扫描会因状态不是 -2 自动清理；确认失败则续用同一份重试次数
        XhyInvoiceRetry update = new XhyInvoiceRetry();
        update.setId(task.getId());
        update.setNextRetryTime(new Date(System.currentTimeMillis() + InvoiceRetryPolicy.CONFIRM_WATCH_MINUTES * MILLIS_PER_MINUTE));
        invoiceRetryMapper.updateByPrimaryKeySelective(update);
    }

    @Override
    public boolean rescheduleAfterFailure(XhyInvoiceRetry task, InvoiceFailStageEnum stage, String reason) {
        if (task == null || task.getId() == null) {
            return false;
        }
        // 重试提交后可能换了失败原因（如授权刚过期、信息被驳回）：重新探测 + 重新分类
        LoginAuthState authState = probeAuthState(task.getShId());
        InvoiceRetryFailTypeEnum failType = InvoiceFailClassifier.classify(stage, authState, null, null, reason);
        if (failType == null) {
            // 变成信息错误/配置问题：停止自动重试，等人工改信息后再开
            invoiceRetryMapper.deleteByInvoiceRecordId(task.getInvoiceRecordId());
            return false;
        }
        return reschedule(task, failType, reason);
    }

    @Override
    public void postponeAuth(XhyInvoiceRetry task, LoginAuthState state) {
        if (task == null || task.getId() == null) {
            return;
        }
        Date now = new Date();
        boolean unknown = state == null || LoginAuthState.UNKNOWN == state;
        int count = task.getRetryCount() == null ? 0 : task.getRetryCount();
        Date expireTime = null;
        if (unknown) {
            // 探不到授权态（第三方无探测能力/接口异常）：按轮次计，24 轮（约 24 小时）后停止，避免长期无效探测
            count++;
            if (count >= InvoiceRetryPolicy.AUTH_UNKNOWN_MAX_ROUNDS) {
                invoiceRetryMapper.deleteByInvoiceRecordId(task.getInvoiceRecordId());
                log.warn("自动开票重试：长期探不到开票账号授权态，停止自动重试 invoiceRecordId={} 轮次={}", task.getInvoiceRecordId(), count);
                return;
            }
        } else {
            // 等待期缺失（临时异常转成需授权时可能出现）按 7 天补齐，避免无限期探测
            expireTime = task.getExpireTime() != null ? task.getExpireTime() : new Date(now.getTime() + InvoiceRetryPolicy.AUTH_EXPIRE_DAYS * 24 * 60 * MILLIS_PER_MINUTE);
            if (now.after(expireTime)) {
                // 明确未授权且已等满最长等待期：停止自动重试，记录保持开票失败供人工处理
                invoiceRetryMapper.deleteByInvoiceRecordId(task.getInvoiceRecordId());
                log.warn("自动开票重试：等待授权恢复超过上限，停止自动重试 invoiceRecordId={}", task.getInvoiceRecordId());
                return;
            }
        }
        int minutes = unknown ? InvoiceRetryPolicy.AUTH_UNKNOWN_INTERVAL_MINUTES : InvoiceRetryPolicy.AUTH_PROBE_INTERVAL_MINUTES;
        XhyInvoiceRetry update = new XhyInvoiceRetry();
        update.setId(task.getId());
        update.setRetryCount(count);
        update.setNextRetryTime(new Date(now.getTime() + minutes * MILLIS_PER_MINUTE));
        if (expireTime != null && task.getExpireTime() == null) {
            update.setExpireTime(expireTime);
        }
        invoiceRetryMapper.updateByPrimaryKeySelective(update);
    }

    @Override
    public LoginAuthState probeAuthState(Integer shId) {
        if (shId == null) {
            return LoginAuthState.UNKNOWN;
        }
        try {
            EleInvoiceHandler handler = invoiceHandlerContext.getHandler(shId);
            if (handler == null) {
                return LoginAuthState.UNKNOWN;
            }
            LoginAuthState state = handler.checkLoginAuthState(shId);
            return state == null ? LoginAuthState.UNKNOWN : state;
        } catch (Exception e) {
            // 探测只是"取证"，失败不能影响登记/重试主流程：按未知处理，由慢速兜底策略控制调用频率
            log.warn("自动开票重试：查询开票账号授权态失败，按未知处理 shId={}", shId, e);
            return LoginAuthState.UNKNOWN;
        }
    }

    /**
     * 组装一条重试任务：先不探测判一次（明确不可重试的直接返回 null，省一次三方调用），
     * 只有需要重试才探测授权态取证并二次分类。
     */
    private XhyInvoiceRetry buildTask(InvoiceFailStageEnum stage, InvoiceRetryFailTypeEnum knownType, Throwable error, Integer shId, Long invoiceRecordId, Integer notifyId, String reason, Map<Integer, LoginAuthState> probeCache) {
        if (shId == null || invoiceRecordId == null || notifyId == null) {
            log.warn("自动开票失败登记重试任务缺少参数，跳过 shId={} invoiceRecordId={} notifyId={}", shId, invoiceRecordId, notifyId);
            return null;
        }
        InvoiceRetryFailTypeEnum preliminary = InvoiceFailClassifier.classify(stage, null, knownType, error, reason);
        if (preliminary == null) {
            return null;
        }
        // 第三方业务失败时把厂商 code/msg 落日志：文案关键词要调整时，靠它定位是哪类报错
        if (error instanceof EleInvoiceApiException) {
            EleInvoiceApiException apiError = (EleInvoiceApiException) error;
            log.info("自动开票失败第三方返回 shId={} invoiceRecordId={} code={} msg={} action={}", shId, invoiceRecordId, apiError.getApiCode(), apiError.getApiMsg(), apiError.getApiAction());
        }
        // 需要重试才探测授权态取证；以下三类失败已由结构化事实定性，不必再调第三方：
        // ① 平台票况已明确失败类型；② 我方等待出票超时；③ 网络超时/连接中断
        boolean needProbe = knownType == null && InvoiceFailStageEnum.TIMEOUT != stage && !EleInvoiceHandler.isUnknownResult(error);
        LoginAuthState authState = needProbe ? probeCache.computeIfAbsent(shId, this::probeAuthState) : LoginAuthState.UNKNOWN;
        InvoiceRetryFailTypeEnum failType = InvoiceFailClassifier.classify(stage, authState, knownType, error, reason);
        if (failType == null) {
            return null;
        }
        Date now = new Date();
        XhyInvoiceRetry task = new XhyInvoiceRetry();
        task.setShId(shId);
        task.setInvoiceRecordId(invoiceRecordId);
        task.setNotifyId(notifyId);
        task.setFailType(failType.getCode());
        task.setRetryCount(0);
        task.setNextRetryTime(new Date(now.getTime() + FIRST_RETRY_DELAY_MILLIS));
        if (InvoiceRetryFailTypeEnum.AUTH == failType) {
            // 需授权类不按次数硬试：给最长等待期，等探测确认恢复后再重跑
            task.setExpireTime(new Date(now.getTime() + InvoiceRetryPolicy.AUTH_EXPIRE_DAYS * 24 * 60 * MILLIS_PER_MINUTE));
        }
        task.setLastReason(StrUtil.sub(reason, 0, InvoiceRetryPolicy.REASON_MAX_LENGTH));
        log.info("自动开票失败登记重试任务 shId={} invoiceRecordId={} 类型={} 阶段={} 授权态={} 原因={}", shId, invoiceRecordId, failType.getDesc(), stage == null ? null : stage.getDesc(), authState, reason);
        return task;
    }

    /**
     * 实际重排期：需授权类按探测间隔等待；临时异常按次数退避，满 5 次即放弃。
     */
    private boolean reschedule(XhyInvoiceRetry task, InvoiceRetryFailTypeEnum failType, String reason) {
        Date now = new Date();
        int count = (task.getRetryCount() == null ? 0 : task.getRetryCount()) + 1;
        Date nextRetryTime;
        Date expireTime = null;
        if (InvoiceRetryFailTypeEnum.AUTH == failType) {
            // 授权类：次数只记录、不设上限（上限是"最长等待 7 天"），继续按探测间隔等恢复；
            // 等待期缺失时按 7 天补齐，避免无限期探测
            expireTime = task.getExpireTime() != null ? task.getExpireTime() : new Date(now.getTime() + InvoiceRetryPolicy.AUTH_EXPIRE_DAYS * 24 * 60 * MILLIS_PER_MINUTE);
            if (now.after(expireTime)) {
                invoiceRetryMapper.deleteByInvoiceRecordId(task.getInvoiceRecordId());
                return false;
            }
            nextRetryTime = new Date(now.getTime() + InvoiceRetryPolicy.AUTH_PROBE_INTERVAL_MINUTES * MILLIS_PER_MINUTE);
        } else {
            // 临时异常：本次已是第 count 次重试，达上限即停；否则按退避表排下一次
            if (count >= InvoiceRetryPolicy.MAX_TRANSIENT_RETRY) {
                invoiceRetryMapper.deleteByInvoiceRecordId(task.getInvoiceRecordId());
                log.warn("自动开票重试：临时异常已重试{}次仍失败，停止自动重试 invoiceRecordId={} 原因={}", count, task.getInvoiceRecordId(), reason);
                return false;
            }
            int minutes = InvoiceRetryPolicy.TRANSIENT_BACKOFF_MINUTES[count];
            nextRetryTime = new Date(now.getTime() + minutes * MILLIS_PER_MINUTE);
        }
        XhyInvoiceRetry update = new XhyInvoiceRetry();
        update.setId(task.getId());
        update.setFailType(failType.getCode());
        update.setRetryCount(count);
        update.setNextRetryTime(nextRetryTime);
        update.setLastReason(StrUtil.sub(reason, 0, InvoiceRetryPolicy.REASON_MAX_LENGTH));
        if (expireTime != null && task.getExpireTime() == null) {
            update.setExpireTime(expireTime);
        }
        invoiceRetryMapper.updateByPrimaryKeySelective(update);
        return true;
    }
}
