package com.shy.db.service;

import com.shy.common.vo.DailyAnswerQuestionStatVo;
import com.shy.common.vo.DailyAnswerRegionRankVo;
import com.shy.common.vo.DailyAnswerUserDataVo;
import com.shy.db.entity.ZpExamination;
import com.shy.db.entity.ZpExaminationSetting;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author lxl
 * @Description 每日答题api
 * @createTime 2024年07月16日 15:05:00
 */
public interface DailyAnswerService {

    void createExamination(ZpExamination examination);

    /**
     * 管理端创建每日答题：租户取登录上下文，不信任请求体。
     */
    void createExamination(ZpExamination examination, Integer shId);

    void deleteExamination(Long examinationId);

    /**
     * 管理端删除每日答题：先按 id + shId 校验考试归属。
     */
    void deleteExamination(Long examinationId, Integer shId);

    void updateExamination(ZpExamination examination);

    /**
     * 管理端编辑每日答题：先按 id + shId 校验考试归属。
     */
    void updateExamination(ZpExamination examination, Integer shId);

    Map<String,Object> getList(Integer shId, Integer page, Integer size);

    ZpExamination getDetail(Long examinationId);

    /**
     * 管理端查看每日答题：按 id + shId 校验考试归属。
     */
    ZpExamination getDetail(Long examinationId, Integer shId);

    void updatePublishStatus(Long examinationId, Boolean publishStatus);

    /**
     * 管理端上下线每日答题：按 id + shId 校验考试归属。
     */
    void updatePublishStatus(Long examinationId, Boolean publishStatus, Integer shId);

    Map<Integer, ZpExaminationSetting> getExaminationSetting(Long examinationId, List<Integer> questionnaireIds, Integer examinationType);

    /**
     * 管理端读取分数题型设置：examinationId 非空时按 id + shId 校验考试归属。
     */
    Map<Integer, ZpExaminationSetting> getExaminationSetting(Long examinationId, List<Integer> questionnaireIds,
                                                              Integer examinationType, Integer shId);

    Map<String, Object> getUserRank(Long examinationId, Integer shId, Integer page, Integer size);

    Map<String, Object> userAnswerRecord(Long userId, Integer shId, Long examinationId, Integer page, Integer size);

    /**
     * 区域排行
     *
     * @param shId          shId
     * @param examinationId examinationId
     * @param startTime     统计开始日期，与 endTime 都为空则查全部；仅 endTime 为空则累计至截止日
     * @param endTime       统计的截止日期
     * @param periodStat    是否附带区间新增人数等扩展统计
     * @return 区域排行
     */
    List<DailyAnswerRegionRankVo> regionRank(Integer shId, Long examinationId, Date startTime, Date endTime, boolean periodStat);

    /**
     * 导出个人排行
     *
     * @param examinationId examinationId
     * @param shId          shId
     * @return 导出文件 COS 地址
     */
    String exportUserRank(Long examinationId, Integer shId);

    /**
     * 导出地区排行
     *
     * @param shId          shId
     * @param examinationId examinationId
     * @param startTime     统计开始日期
     * @param endTime       统计截止日期
     * @return 导出文件 COS 地址
     */
    String exportRegionRank(Integer shId, Long examinationId, Date startTime, Date endTime);

    /**
     * 题目准确率统计
     */
    List<DailyAnswerQuestionStatVo> questionStat(Integer shId, Long examinationId, Date startTime, Date endTime);

    /**
     * 导出题目准确率统计
     */
    String exportQuestionStat(Integer shId, Long examinationId, Date startTime, Date endTime);

    DailyAnswerUserDataVo userDetail(Integer shId, Long examinationId, Long userId);

    /**
     * 获取每日答题二维码，不存在则生成
     */
    String getSignUpCode(Integer shId, Long examinationId);

}
