package com.shy.db.spi.training;

/**
 * 培训/考试报名只读 SPI —— 报名模块通过此接口读取培训/考试主体的时间区间，
 * 避免直接依赖 xhy-biz-training。
 */
public interface TrainingSignUpReadSpi {

    /**
     * 按报名类型 + 主体 ID 查询培训/考试主体的时间区间。
     * 支持 培训(2)/考试(3)/继续教育(5)：
     * 2/3 返回主体起止时间；5 仅校验主体仍存在（时间为报名单自身提供，返回空 BO），其余类型或主体不存在返回 null。
     *
     * @param signUpType SignUpTypeEnum.getType()：2 培训 / 3 考试 / 5 继续教育
     * @param subjectId  主体 ID（课程 ID / 考试 ID / 继续教育 ID）
     */
    TrainingSignUpBo getSubjectTimeRange(Integer signUpType, Long subjectId);
}
