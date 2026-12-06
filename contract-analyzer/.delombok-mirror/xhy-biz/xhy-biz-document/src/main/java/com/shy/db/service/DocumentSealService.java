package com.shy.db.service;

/**
 * 公文自动/手动盖章编排（二期）。
 * <p>
 * 两条触发入口共用一套守卫与占位逻辑：
 * ① 自动 —— 流程通过后由 {@code DocumentPdfListener} 在出件完成时调用；
 * ② 手动 —— 管理员在详情页点「发起盖章 / 重新盖章」。
 * <p>
 * 事务纪律：**本接口所有方法的爱签调用都在事务外**，落库用单独的原子写；
 * 禁止在流程回调（与流程同事务）里调用本接口。
 */
public interface DocumentSealService {

    /** 回调验签失败的专用 code：回调 Controller 据此返回 401（其余业务校验返回 400） */
    String SIGN_INVALID_CODE = "SIGN_INVALID";

    /**
     * 流程通过后的自动盖章：内部自行判「模板没配章 → 不盖且不算失败」。
     * 出件完成、盖章对使用者是异步的，所以本方法不抛异常给调用方（失败落 status=5 + 原因）。
     */
    void updateSealAfterIssued(Integer shId, Long docId);

    /**
     * 手动发起/重新盖章（接口 8）。异步立即返回：占位成功后爱签调用在后台线程继续。
     * 守卫失败抛可读文案；占位 0 行说明并发/状态已变，直接返回不报错。
     * <p>
     * 「盖章失败(5)」且库里还留着合同号时，不在这里查爱签（避免点击被外部调用拖住），
     * 改为投递 {@link #updateSealResume} 异步检查：爱签侧已完成就只补取盖章件，不重新发起
     * —— 重新发起会再消耗 1 份合同份数。
     */
    void updateSealSubmit(Integer shId, Long userId, Long docId);

    /**
     * 续用旧合同的异步检查（仅 {@code DocumentSealListener} 调用）。
     * <p>
     * 前置：status=5 且已有合同号。爱签合同已完成 → 只补取盖章件；已废 → 占位后重新发起；
     * 查询失败或仍在签署中 → 保持 status=5 并刷新原因，**绝不重复发起**（避免多扣合同份数）。
     */
    void updateSealResume(Integer shId, Long docId);

    /**
     * 盖章结果回调（接口 9）：验签后按合同号幂等落库。
     *
     * @param rawBody 回调原始字节流（验签必须用原文）
     * @return true = 处理成功（含幂等重复）
     */
    boolean updateSealFromCallback(String timestamp, String query, String rawBody, String signature);

    /**
     * 详情页懒收敛：status=4/5 且已有合同号时查一次合同详情补状态。
     * 只在详情页调用（为防刷得勤用 Redis 节流，只压频率不影响正确性）。
     */
    void updateSealLazyConverge(Integer shId, Long docId);

    /**
     * 真正的盖章执行（占位已完成）：出件 → 传文件 → 定位落款 → 发起 → 落合同号。
     * <p>
     * **仅供 {@code DocumentSealListener} 异步调用**，不要在请求线程里直接调：它是外部调用链，耗时不可控。
     * 失败一律落 status=5 + 中文原因，不向上抛。
     */
    void updateSealExecute(Integer shId, Long docId);
}
