package com.shy.db.spi.training;

import java.util.Date;

/**
 * 报名记录最近一次正式考试通过成绩。供证书发证回填，避免报名域依赖培训域。
 */
public class ExamPassResultBo {

    private Long signUserId;

    /** 得分 */
    private Double score;

    /** 交卷时刻（开考时间 + 用时）。用时缺失时为空，调用方不要拿开考时间顶上 */
    private Date finishTime;

    public Long getSignUserId() {
        return signUserId;
    }

    public void setSignUserId(Long signUserId) {
        this.signUserId = signUserId;
    }

    public Double getScore() {
        return score;
    }

    public void setScore(Double score) {
        this.score = score;
    }

    public Date getFinishTime() {
        return finishTime;
    }

    public void setFinishTime(Date finishTime) {
        this.finishTime = finishTime;
    }
}
