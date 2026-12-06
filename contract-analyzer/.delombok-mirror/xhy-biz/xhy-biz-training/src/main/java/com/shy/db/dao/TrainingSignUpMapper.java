package com.shy.db.dao;

import com.shy.db.bo.TrainingExamRegisterCountBo;
import com.shy.db.entity.XhySignUpUser;
import com.shy.db.vo.ExaminationUserVo;
import com.shy.db.vo.ReceiptSendUserVO;
import com.shy.db.vo.TrainingUserVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

/**
 * 培训/考试报名用户查询 Mapper —— 原散落在 signup 域 XhySignUpUserMapper 的培训/考试数据组装 SQL，
 * 随 G1 上提到 training 域。
 */
@Mapper
public interface TrainingSignUpMapper {

    List<TrainingExamRegisterCountBo> getUserCountBySubjectIds(@Param("shId") Integer shId,
                                                               @Param("subjectIds") List<? extends Number> subjectIds,
                                                               @Param("type") int type);

    List<XhySignUpUser> getRecordsByUserIdAndSubjectIds(@Param("userId") Long userId, @Param("subjectIds") List<Long> subjectIds, @Param("type") int type);

    List<TrainingUserVo> getTrainingUsers(@Param("shId") Integer shId, @Param("suId") Long suId, @Param("keyword") String keyword, @Param("certAward") Boolean certAward, @Param("registrationStatus") Integer registrationStatus,
                                          @Param("courseId") Long courseId, @Param("classHoursMin") BigDecimal classHoursMin, @Param("classHoursMax") BigDecimal classHoursMax);

    /** 查询课程未删除课堂/视频 id，供学时预筛使用 */
    List<Long> getClassroomIdsByCourseId(@Param("shId") Integer shId, @Param("courseId") Long courseId);

    /** 本场报名记录 id 与 userId，供证书/学时预筛 */
    List<TrainingUserVo> getSignUpUsersBySuId(@Param("shId") Integer shId, @Param("suId") Long suId,
                                              @Param("certAward") Boolean certAward);

    /** 仅汇总指定学员在指定报名课程/课堂上的已获学时（courseId 为学员报名课程 id） */
    List<TrainingUserVo> getPartakeHoursByClassroomIds(@Param("shId") Integer shId,
                                                       @Param("courseId") Long courseId,
                                                       @Param("classroomIds") List<Long> classroomIds,
                                                       @Param("userIds") List<Long> userIds);

    Set<Long> getPartakeSubjectIds(@Param("shId") Integer shId, @Param("type") int type);

    /** 考试报名名单（按协会 + 报名配置收窄） */
    List<ExaminationUserVo> getExaminationUsers(@Param("shId") Integer shId, @Param("suId") Long suId, @Param("keyword") String keyword, @Param("examinationId") Long examinationId);

    List<ReceiptSendUserVO> getTrainingUsersToNotice(@Param("shId") Integer shId, @Param("suId") Long suId);

    XhySignUpUser getExistByFeeId(@Param("shId") Integer shId, @Param("feeId") Long feeId);
}
