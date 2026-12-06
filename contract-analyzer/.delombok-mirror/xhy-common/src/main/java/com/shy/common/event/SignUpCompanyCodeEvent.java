package com.shy.common.event;

import org.springframework.context.ApplicationEvent;
import java.util.List;

/**
 * 企业码生成事件 —— signup 域发布，监听器（SignUpAsyncListener）在事务提交后生成企业码小程序码。
 */
public class SignUpCompanyCodeEvent extends ApplicationEvent {
    /**
     * 商会 ID
     */
    private final Integer shId;
    /**
     * 报名配置 ID
     */
    private final Long suId;
    /**
     * 码 ID 列表
     */
    private final List<Long> codeIds;
    /**
     * 是否分销码
     */
    private final boolean disCode;

    public SignUpCompanyCodeEvent(Integer shId, Long suId, List<Long> codeIds, boolean disCode) {
        super(codeIds);
        this.shId = shId;
        this.suId = suId;
        this.codeIds = codeIds;
        this.disCode = disCode;
    }

    /**
     * 商会 ID
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 报名配置 ID
     */
    public Long getSuId() {
        return this.suId;
    }

    /**
     * 码 ID 列表
     */
    public List<Long> getCodeIds() {
        return this.codeIds;
    }

    /**
     * 是否分销码
     */
    public boolean isDisCode() {
        return this.disCode;
    }
}
