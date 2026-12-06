package com.shy.common.event;

import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.bo.ChamberBo;
import org.springframework.context.ApplicationEvent;

/**
 * @author lxl
 * @Description 分会触发事件（新增）
 * @createTime 2023年03月21日 14:20:00
 */
public class ChamberInitEvent extends ApplicationEvent {
    private final ChamberBo chamberBo;
    private final XhyPrincipal principal;

    public ChamberInitEvent(ChamberBo chamberBo, XhyPrincipal principal) {
        super(chamberBo);
        this.chamberBo = chamberBo;
        this.principal = principal;
    }

    public ChamberBo getChamberBo() {
        return this.chamberBo;
    }

    public XhyPrincipal getPrincipal() {
        return this.principal;
    }
}
