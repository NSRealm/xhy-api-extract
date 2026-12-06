package com.shy.db.process.pipeline;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.process.enums.ProcessStatusEnum;
import com.shy.db.entity.XhyProcess;

import java.util.Objects;

/**
 * 流程状态守卫：审批 / 终止 / 取消 / 回退 / 批量操作前的统一状态判定。
 *
 * <p>抽成独立小类而不是在各处写 {@code processStatus == 0}：
 * <ul>
 *   <li>只有「审核中」的流程允许被继续操作，通过/驳回/取消都是终态；</li>
 *   <li>状态为空（历史脏数据）按终态处理：既不拆箱 NPE，也不误放行；</li>
 *   <li>规则无 Spring / 无 Mapper 依赖，可直接单测。</li>
 * </ul>
 */
public final class ProcessStatusGuard {

    private ProcessStatusGuard() {
    }

    /** 是否仍处于「审核中」——只有这种状态允许审批/终止/取消/回退 */
    public static boolean isAuditing(XhyProcess process) {
        return process != null
                && Objects.equals(process.getProcessStatus(), ProcessStatusEnum.AUDITING.getType());
    }

    /** 断言仍处于「审核中」，否则抛业务异常（具体提示由调用方按场景给） */
    public static void requireAuditing(XhyProcess process, String message) {
        if (!isAuditing(process)) {
            throw new ValidateException(message);
        }
    }
}
