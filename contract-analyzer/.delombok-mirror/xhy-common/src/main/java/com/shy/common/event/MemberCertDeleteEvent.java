package com.shy.common.event;

import org.springframework.context.ApplicationEvent;
import java.util.List;

/**
 * @author lxl
 * @Description 删除证书事件
 * @createTime 2023年05月06日 14:16:00
 */
public class MemberCertDeleteEvent extends ApplicationEvent {
    private final Integer shId;
    private final List<Long> mcIds;

    public MemberCertDeleteEvent(Integer shId, List<Long> mcIds) {
        super(mcIds);
        this.shId = shId;
        this.mcIds = mcIds;
    }

    public Integer getShId() {
        return this.shId;
    }

    public List<Long> getMcIds() {
        return this.mcIds;
    }
}
