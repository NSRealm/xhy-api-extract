package com.shy.db.spi.training;

import java.util.Date;

/**
 * 培训/考试报名只读 BO——报名模块需要从培训/考试主体读取的最小字段子集。
 * 用于解除 signup → training 的编译期循环依赖。
 */
public class TrainingSignUpBo {

    /** 主体开始时间（培训=课程发布时间；考试=考试开始时间） */
    private Date startTime;

    /** 主体结束时间（培训=课程结束时间；考试=考试结束时间） */
    private Date endTime;

    /** 关联考试 ID（仅培训课程赋值） */
    private Long examinationId;

    public Date getStartTime() {
        return startTime;
    }

    public void setStartTime(Date startTime) {
        this.startTime = startTime;
    }

    public Date getEndTime() {
        return endTime;
    }

    public void setEndTime(Date endTime) {
        this.endTime = endTime;
    }

    public Long getExaminationId() {
        return examinationId;
    }

    public void setExaminationId(Long examinationId) {
        this.examinationId = examinationId;
    }
}
