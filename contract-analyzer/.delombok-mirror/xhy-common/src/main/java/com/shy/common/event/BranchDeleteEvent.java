package com.shy.common.event;

import org.springframework.context.ApplicationEvent;

/**
 * @author lxl
 * @Description 分会触发事件（删除）
 * @createTime 2023年03月21日 14:20:00
 */
public class BranchDeleteEvent extends ApplicationEvent {

    private Integer shId;

    private Integer branchId;

    public BranchDeleteEvent(Integer shId, Integer branchId) {
        super(branchId);
        this.shId = shId;
        this.branchId = branchId;
    }

    public Integer getShId() {
        return shId;
    }

    public void setShId(Integer shId) {
        this.shId = shId;
    }

    public Integer getBranchId() {
        return branchId;
    }

    public void setBranchId(Integer branchId) {
        this.branchId = branchId;
    }
}
