package com.shy.common.event;

import com.shy.common.bo.ChamberBo;
import org.springframework.context.ApplicationEvent;

/**
 * @author lxl
 * @Description 分会触发事件（新增）
 * @createTime 2023年03月21日 14:20:00
 */
public class ChamberUpdateEvent extends ApplicationEvent {
    private final Integer shId;

    public ChamberUpdateEvent(Integer shId) {
        super(shId);
        this.shId = shId;
    }

    public Integer getShId() {
        return this.shId;
    }
}
