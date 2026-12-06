package com.declare.event;

/**
 * 申报记录提交后生成项目编号（declare 域内部事件）。
 * <p>
 * 取号要调 xhy-api 编号引擎，不能放进提交主事务（审核意见：对齐会员编号事件监听）。
 * 不实现 {@code InvokeAsync}，避免发布时就被丢到线程池、赶在事务提交前取号。
 */
public class DeclareRecordNoGenerateEvent {
    /**
     * 商会 ID
     */
    private final Integer shId;
    /**
     * 申报记录 ID
     */
    private final Long recordId;

    public DeclareRecordNoGenerateEvent(Integer shId, Long recordId) {
        this.shId = shId;
        this.recordId = recordId;
    }

    /**
     * 商会 ID
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 申报记录 ID
     */
    public Long getRecordId() {
        return this.recordId;
    }
}
