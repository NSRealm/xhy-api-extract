package com.shy.db.service;

import com.shy.db.bo.TrainingExamRegisterCountBo;
import com.shy.db.entity.XhySignUpUser;
import com.shy.db.vo.ExaminationUserVo;
import com.shy.db.vo.ReceiptSendUserVO;
import com.shy.db.vo.TrainingUserVo;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 培训/考试报名用户数据组装服务 —— 原散落在 SignUpUserServiceImpl 的培训/考试数据组装方法，
 * 随 G1 上提到 training 域。
 */
public interface TrainingSignUserService {

    /** 按主体统计报名人数（培训/考试维度） */
    List<TrainingExamRegisterCountBo> getUserCountBySubjectIds(List<? extends Number> subjectIds, Integer shId, int type);

    /** 查询用户在指定主体下的报名记录（subjectId -> 报名用户） */
    Map<Long, XhySignUpUser> getRecordsByUserIdAndSubjectIds(Long userId, List<Long> subjectIds, int type);

    /** 查询培训报名用户列表 */
    List<TrainingUserVo> getTrainingUsers(Integer shId, Long suId, String keyword, Boolean certAward, Integer registrationStatus,
                                          Long courseId, BigDecimal classHoursMin, BigDecimal classHoursMax);

    /** 按课程专属筛选条件预筛报名记录 ID */
    List<Long> getTrainingUserIds(Integer shId, Long suId, Boolean certAward, Long courseId,
                                  BigDecimal classHoursMin, BigDecimal classHoursMax);

    /** 查询用户已报名的 subject id 集合 */
    Set<Long> getPartakeSubjectIds(Integer shId, int type);

    /** 查询考试报名用户列表 */
    List<ExaminationUserVo> getExaminationUsers(Integer shId, Long suId, String keyword, Long examinationId);

    /** 查询培训报名用户（通知对象） */
    List<ReceiptSendUserVO> getTrainingUsersToNotice(Integer shId, Long suId);

    /** 按费用 ID 查询已报名的用户（继续教育） */
    XhySignUpUser getExistByFeeId(Integer shId, Long feeId);
}
