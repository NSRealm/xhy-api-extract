package com.shy.db.service;

import com.shy.common.event.TrainingStudentChangedEvent;
import com.shy.db.vo.TrainingStudentCourseVo;
import com.shy.db.vo.TrainingStudentExamVo;
import com.shy.db.vo.TrainingStudentProfileVo;

import java.util.List;
import java.util.Map;

/**
 * 学员管理服务。
 */
public interface TrainingStudentService {

    /**
     * 分页查询学员。
     */
    Map<String, Object> getStudentList(Integer shId, Integer page, Integer limit, String keyword);

    /**
     * 学员详情页头。手机号按列表掩码配置处理。
     */
    TrainingStudentProfileVo getStudentProfile(Integer shId, Long userId);

    /**
     * 查询学员当前有效培训记录。
     */
    List<TrainingStudentCourseVo> getTrainingRecords(Integer shId, Long userId);

    /**
     * 查询课程学习进度。
     */
    Map<String, Object> getCourseProgress(Integer shId, Long userId, Long courseId);

    /**
     * 查询学员当前有效考试记录。
     */
    List<TrainingStudentExamVo> getExamRecords(Integer shId, Long userId);

    /**
     * 消费跨域变更事件并维护学员冗余数据。
     */
    void updateStudentByEvent(TrainingStudentChangedEvent event);
}
