package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyTrainingStudent;
import com.shy.db.vo.TrainingStudentCourseVo;
import com.shy.db.vo.TrainingStudentExamVo;
import com.shy.db.vo.TrainingStudentLessonVo;
import com.shy.db.vo.TrainingStudentListVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 学员管理数据访问。
 */
@Mapper
public interface TrainingStudentMapper extends CustomerMapper<XhyTrainingStudent> {

    List<TrainingStudentListVo> listStudents(@Param("shId") Integer shId,
                                             @Param("keyword") String keyword);

    List<TrainingStudentCourseVo> listTrainingRecords(@Param("shId") Integer shId,
                                                       @Param("userId") Long userId);

    TrainingStudentCourseVo getCourseProgressHeader(@Param("shId") Integer shId,
                                                     @Param("userId") Long userId,
                                                     @Param("courseId") Long courseId);

    List<TrainingStudentLessonVo> listCourseLessons(@Param("shId") Integer shId,
                                                    @Param("userId") Long userId,
                                                    @Param("courseId") Long courseId);

    List<TrainingStudentExamVo> listExamRecords(@Param("shId") Integer shId,
                                                 @Param("userId") Long userId);

    /**
     * 按未删除学时流水汇总若干用户的累计学时。普通 SELECT，不加锁。
     */
    List<XhyTrainingStudent> sumClassHoursByUsers(@Param("shId") Integer shId,
                                                   @Param("userIds") List<Long> userIds);

    /**
     * 汇总若干用户最近一次课时观看时间（type=7）。普通 SELECT，不加锁。
     */
    List<XhyTrainingStudent> maxStudyTimeByUsers(@Param("shId") Integer shId,
                                                  @Param("userIds") List<Long> userIds);

    /**
     * 批量校准学员累计学时（学员行不存在时建档）。入参的 classHours 由调用方汇总后设置。
     */
    int batchUpsertClassHours(@Param("records") List<XhyTrainingStudent> records);

    /**
     * 批量覆盖学员累计学时与最近学习时间（换人重算、存量回填用），允许学习时间为空。
     */
    int batchUpsertStudentStats(@Param("records") List<XhyTrainingStudent> records);

    /**
     * 已建档时推进最近学习时间：只在更晚时覆盖，异步乱序也不会倒退；只更新未删除的学员行。
     */
    int updateLastStudyTime(@Param("shId") Integer shId, @Param("userId") Long userId,
                            @Param("studyTime") Date studyTime);

    /**
     * 是否已有学员行/成功报名/学时流水（首次建档的来源校验）。有来源返回 1，没有返回 null。
     */
    Integer existsStudentSource(@Param("shId") Integer shId, @Param("userId") Long userId);

    /**
     * 首次建档：累计学时由调用方汇总后传入；并发建档时靠唯一键兜底，只推进学习时间、不改累计。
     */
    int insertStudentOnStudy(@Param("id") Long id, @Param("shId") Integer shId, @Param("userId") Long userId,
                             @Param("classHours") BigDecimal classHours, @Param("studyTime") Date studyTime);
}
