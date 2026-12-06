package com.shy.db.service;

import com.shy.db.entity.XhySignUpUser;
import com.shy.db.entity.XhyUserAttend;

import java.util.Date;
import java.util.List;

/**
 * 「我的参与」写入服务（signup 域）——「我的参与」投影的唯一写入入口。
 * XhyUserAttend 主数据在 kernel，各业务动作完成点统一经本服务落库/去重/删除：
 * 解析在报名类型归属的域（活动经 ActivitySignUpReadSpi、培训/考试经 TrainingSignUpReadSpi，
 * 继续教育取报名单自身时间），写入原语全部收敛在本服务内。
 * 「我的参与」是展示型投影数据，新增/取消同步沿用吞异常记日志的语义；单位编辑同步失败随报名事务回滚。
 *
 * @author lxl
 */
public interface UserAttendWriteService {

    /**
     * 报名成功后同步「我的参与」（直接传入报名记录对象）。
     * 内部解析报名类型→参与主体类型、按用户去重后批量插入。
     */
    void syncRegistrationAttends(List<XhySignUpUser> signUpUsers);

    /**
     * 报名成功后同步「我的参与」（仅持有报名记录 id 的场景，内部先按 id 批量加载）。
     */
    void syncRegistrationAttendsByIds(List<Long> signUpUserIds);

    /**
     * 报名单位修改后仅更新同一报名配置下已存在的参与记录，草稿和待审核报名不创建动态。
     * 调用方须在报名编辑事务内调用，异常继续抛出，避免单位快照与参与归属部分成功。
     */
    void updateRegistrationCompany(List<XhySignUpUser> signUpUsers);

    /**
     * 取消报名后删除对应参与记录。
     * signType=1 活动时经 ActivitySignUpReadSpi 解析参与主体类型（与报名写入同源映射），
     * 2/3/5 培训/考试/继续教育用固定映射。
     */
    void syncRegistrationCancel(Integer shId, Integer signType, Long subjectId, List<Long> userIds);

    /** 发布内容/作品成功后新增「我发布的」参与记录（type=2） */
    void addPublishedAttend(Integer shId, Long subjectId, Integer subjectType, Long userId, Date attendTime);

    /** 主体改期后批量更新参与起止时间（活动/培训/考试/问卷改期） */
    void updateTime(Integer shId, Integer subjectType, Long subjectId, Date startTime, Date endTime);

    /** 签到后按 主体+类型+用户集合 更新参与签到时间 */
    void updateAttendTime(Integer shId, Long subjectId, Integer subjectType, List<Long> userIds, Date attendTime);
}
