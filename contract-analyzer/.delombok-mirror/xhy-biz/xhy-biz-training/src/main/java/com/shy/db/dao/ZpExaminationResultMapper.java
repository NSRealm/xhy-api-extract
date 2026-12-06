package com.shy.db.dao;

import com.shy.common.vo.DailyAnswerRegionRankVo;
import com.shy.common.vo.DailyAnswerUserRankVo;
import com.shy.db.bo.TrainingExamRegisterCountBo;
import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpExaminationResult;
import com.shy.db.vo.ExaminationResultVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * @author jwb
 */
@Mapper
public interface ZpExaminationResultMapper extends CustomerMapper<ZpExaminationResult> {

    List<TrainingExamRegisterCountBo> getPartakeNumGroupByExamIds(@Param("shId") Integer shId, @Param("examIds") List<Long> examIds);

    List<TrainingExamRegisterCountBo> getPassNumGroupByExamIds(@Param("shId") Integer shId, @Param("examIds") List<Long> examIds);

    ZpExaminationResult getBestResultByExaminationIdAndUserId(Integer shId, Long examinationId, Long userId);

    Integer getUserExaminationRank(Integer shId, Long examinationId, Long userId, String openId);

    List<ZpExaminationResult> getExaminationResultsWithRank(@Param("shId") Integer shId, @Param("examinationId") Long examinationId, @Param("keyword") String keyword,
                                                    @Param("rankRule") Integer rankRule);

    ZpExaminationResult getScore(@Param("shId") Integer shId, @Param("examIds") List<Long> examIds, @Param("userId") Long userId);

    List<ZpExaminationResult> getResultsBySuId(@Param("shId") Integer shId, @Param("suId") Long suId,
                                               @Param("examType") Integer examType, @Param("pass") Boolean pass,
                                               @Param("keyword") String keyword);

    List<DailyAnswerUserRankVo> getUserRank(@Param("shId") Integer shId, @Param("examinationId") Long examinationId);

    List<DailyAnswerRegionRankVo> regionRank(@Param("shId") Integer shId, @Param("examinationId") Long examinationId,
                                             @Param("rankRegion") Integer rankRegion, @Param("rankRegionEnd") int rankRegionEnd,
                                             @Param("isProvince") boolean isProvince,
                                             @Param("startTime") Date startTime, @Param("endTime") Date endTime);

    List<DailyAnswerUserRankVo> getUserLastAnswerTime(@Param("examinationId") Long examinationId, @Param("userIds") List<Long> userIds);

    List<DailyAnswerRegionRankVo> getIncreaseUser(@Param("shId") Integer shId, @Param("examinationId") Long examinationId, @Param("startTime") Date startTime,
                                                  @Param("endTime") Date endTime, @Param("isProvince") boolean isProvince,
                                                  @Param("rankRegion") Integer rankRegion, @Param("rankRegionEnd") int rankRegionEnd);

    List<ExaminationResultVo> getExamResultList(@Param("shId") Integer shId, @Param("suId") Long suId,
                                                @Param("pass") Boolean pass, @Param("keyword") String keyword,
                                                @Param("examType") Integer examType,
                                                @Param("sortField") String sortField,
                                                @Param("sortType") String sortType,
                                                @Param("userId") Long userId,
                                                @Param("correctStatus") Integer correctStatus);

    boolean existsSignConfirmResult(@Param("shId") Integer shId, @Param("suId") Long suId,
                                    @Param("userId") Long userId);

    int confirmResultSign(@Param("shId") Integer shId, @Param("userId") Long userId,
                          @Param("resultId") Long resultId, @Param("signPic") String signPic);

    String getResultSignForUpdate(@Param("shId") Integer shId, @Param("userId") Long userId,
                                  @Param("resultId") Long resultId);

    /**
     * 当前考试/类型下的待批改份数（不随通过/关键字/批改状态筛选变化）。
     */
    int countNeedCorrect(@Param("shId") Integer shId, @Param("suId") Long suId,
                         @Param("examType") Integer examType, @Param("userId") Long userId);

    /**
     * MMS 我的考试按业务状态分页，SQL 侧完成未考/已考去重（人+考试一行）。配合 PageHelper 使用。
     */
    List<ExaminationResultVo> getMmsMyExaminationPage(@Param("userId") Long userId,
                                                       @Param("shId") Integer shId,
                                                       @Param("tab") String tab,
                                                       @Param("resultId") Long resultId);

    /**
     * 正式考试已交卷且通过的成绩，按报名记录批量取。调用方再按 id 取最近一次。
     */
    List<ZpExaminationResult> getPassedFormalBySignUserIds(@Param("shId") Integer shId,
                                                           @Param("signUserIds") List<Long> signUserIds);
}
