package com.shy.common.enums;

/**
 * @author zhaoli
 * @Description 任务状态
 */
public enum ExportTaskStatusEnum {

    WAIT_DEAL(0, "待处理"),
    DEALING(1, "文件打包中"),
    SUCCESS(2, "处理成功"),
    SCHEDULE_DEALING(3, "定时任务处理中"),
    FAIL(-1, "处理成失败");

    private int status;

    private String typeName;

    ExportTaskStatusEnum(int status, String typeName) {
        this.status = status;
        this.typeName = typeName;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getTypeName() {
        return typeName;
    }

    public void setTypeName(String typeName) {
        this.typeName = typeName;
    }
}
