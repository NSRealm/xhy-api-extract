package com.shy.db.spi.training;

import java.util.List;
import java.util.Map;

/**
 * 考试通过成绩只读 SPI。报名域发证时读取，避免 signup 依赖 training（training 已依赖 signup）。
 */
public interface ExamPassResultReadSpi {

    /**
     * 按报名记录取最近一次已交卷且通过的正式考试成绩。
     * 没有通过成绩的报名记录不出现在返回里。模拟考试不取。
     */
    Map<Long, ExamPassResultBo> getLatestPassedFormalResult(Integer shId, List<Long> signUserIds);
}
