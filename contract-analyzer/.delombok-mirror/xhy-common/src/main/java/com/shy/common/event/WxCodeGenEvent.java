package com.shy.common.event;

import org.springframework.context.ApplicationEvent;

/**
 * 业务小程序码生成事件：活动/考试等保存流程在本地写完成后发布，由 signup 域的监听器在**事务提交后**异步生成。
 *
 * <p>为什么要提交后：生成码内部是"微信接口 + COS 上传"两次外部调用，放在保存事务里会把事务拖住
 * （2026-09-24 线上 DAS「事务未提交」现场：活动保存事务里调微信生成码，接口慢导致事务长时间不提交、
 * 期间还持着行锁）。范式与 signup 域既有的 {@code SignUpQrCodeEvent} / {@code ActivityUserScanCodeEvent} 一致，
 * 详见 docs/design/2026-09-28-回执消息发送事务边界治理.md §13。</p>
 */
public class WxCodeGenEvent extends ApplicationEvent {
    private final Integer shId;
    /**
     * WxCodeTypeEnum 的 key（活动码 0、课程、考试等）
     */
    private final Integer wxCodeType;
    /**
     * 业务主体 id（活动 id / 考试 id …）
     */
    private final Long subjectId;

    public WxCodeGenEvent(Integer shId, Integer wxCodeType, Long subjectId) {
        super(subjectId);
        this.shId = shId;
        this.wxCodeType = wxCodeType;
        this.subjectId = subjectId;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * WxCodeTypeEnum 的 key（活动码 0、课程、考试等）
     */
    public Integer getWxCodeType() {
        return this.wxCodeType;
    }

    /**
     * 业务主体 id（活动 id / 考试 id …）
     */
    public Long getSubjectId() {
        return this.subjectId;
    }
}
