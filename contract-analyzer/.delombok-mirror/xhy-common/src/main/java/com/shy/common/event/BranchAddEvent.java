package com.shy.common.event;

import com.shy.common.bo.ChamberBranchBo;
import org.springframework.context.ApplicationEvent;
import javax.persistence.Transient;

/**
 * @author lxl
 * @Description 分会触发事件（新增）
 * @createTime 2023年03月21日 14:20:00
 */
public class BranchAddEvent extends ApplicationEvent {
    private final ChamberBranchBo chamberBranchBo;

    public BranchAddEvent(ChamberBranchBo chamberBranchBo) {
        super(chamberBranchBo);
        this.chamberBranchBo = chamberBranchBo;
    }

    public ChamberBranchBo getChamberBranchBo() {
        return this.chamberBranchBo;
    }
}
