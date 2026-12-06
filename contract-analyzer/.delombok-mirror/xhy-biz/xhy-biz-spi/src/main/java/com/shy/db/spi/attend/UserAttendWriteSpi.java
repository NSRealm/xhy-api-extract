package com.shy.db.spi.attend;

import java.util.Date;

/**
 * 「我的参与」投影写入 SPI —— 非报名业务域（问卷/内容等）经此契约写「我的参与」投影，
 * 避免为落库原语依赖 xhy-biz-signup（业务语义上这些域与报名无关）。
 * 实现由 signup 域 UserAttendWriteServiceImpl 提供；报名场景的同步编排（sync*）仍走 signup 域自身接口。
 */
public interface UserAttendWriteSpi {

    /**
     * 发布内容/作品成功后新增「我发布的」参与记录（type=2）。
     */
    void addPublishedAttend(Integer shId, Long subjectId, Integer subjectType, Long userId, Date attendTime);

    /**
     * 主体改期后批量更新参与起止时间（问卷/信息收集等改期）。
     */
    void updateTime(Integer shId, Integer subjectType, Long subjectId, Date startTime, Date endTime);

    /**
     * 问卷/投票/信息收集/数据上报提交成功后同步「我的参与」（类型过滤与映射由调用方完成）。
     * mergeIfExisting 为 true（覆盖再次提交或导入覆盖等场景）时已有同一条参与记录则更新，否则新增。
     * 注意：与迁移前直调语义一致，本方法不吞异常——写失败随调用方（问卷提交）事务回滚。
     */
    void upsertParticipationAttend(Integer shId, Long userId, Integer subjectType, Long subjectId,
                                   Date startTime, Date endTime, boolean mergeIfExisting);
}
