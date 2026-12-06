package com.shy.db.event;

/**
 * 公文「发起/重新盖章」事件（document 域内部事件）—— 普通发起时盖章占位（status → 4）已由
 * {@code DocumentSealServiceImpl#updateSealSubmit} 在请求线程写好，该请求要立即返回；
 * 「盖章失败且已有合同号」的续用检查（{@link #resume}）也走同一事件，由异步线程查爱签合同状态，
 * 真正的爱签调用链由 {@code DocumentSealListener} 的 {@code @Async + AFTER_COMMIT} 监听方法换线程执行。
 * <p>
 * 为什么用事件而不是直接注入执行器：执行器必须回调 {@code DocumentSealService#updateSealExecute}，
 * 而盖章服务又要调执行器，直连就是「盖章服务 ↔ 执行器」Bean 循环依赖；
 * Spring Boot 2.7 默认禁止循环引用，启动即 {@code BeanCurrentlyInCreationException}。
 * <p>
 * 刻意**不实现** {@code InvokeAsync}：那样会被 {@code EventConfig} 在「发布时」就丢线程池（即占位尚未提交）。
 */
public class DocumentSealRequestedEvent {
    /**
     * 商会 ID
     */
    private final Integer shId;
    /**
     * 公文 ID
     */
    private final Long docId;
    /**
     * 是否「续用旧合同」检查
     * @description status=5 且库里已有合同号时，要先查爱签合同状态（可能在签署中/已完成），
     * 不能直接重新发起（会多消耗一份合同份数）；该查询是外部调用，放到异步线程执行
     */
    private final boolean resume;

    public DocumentSealRequestedEvent(Integer shId, Long docId) {
        this(shId, docId, false);
    }

    public DocumentSealRequestedEvent(Integer shId, Long docId, boolean resume) {
        this.shId = shId;
        this.docId = docId;
        this.resume = resume;
    }

    /**
     * 商会 ID
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 公文 ID
     */
    public Long getDocId() {
        return this.docId;
    }

    /**
     * 是否「续用旧合同」检查
     * @description status=5 且库里已有合同号时，要先查爱签合同状态（可能在签署中/已完成），
     * 不能直接重新发起（会多消耗一份合同份数）；该查询是外部调用，放到异步线程执行
     */
    public boolean isResume() {
        return this.resume;
    }
}
