package com.shy.db.service.impl;

import com.shy.db.dao.XhyContinueEducationMapper;
import com.shy.db.dao.ZpExaminationMapper;
import com.shy.db.dao.ZpTrainingCourseMapper;
import com.shy.db.entity.XhyContinueEducation;
import com.shy.db.entity.ZpExamination;
import com.shy.db.entity.ZpTrainingCourse;
import com.shy.db.enums.SignUpTypeEnum;
import com.shy.db.spi.training.TrainingSignUpBo;
import com.shy.db.spi.training.TrainingSignUpReadSpi;
import com.shy.db.util.ZPExample;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * TrainingSignUpReadSpi 实现（training 域）。
 * 只做 mapper 直读、不注入任何 xhy-db 装配层 Service——避免与报名写入服务构成反向依赖环。
 */
@Component
public class TrainingSignUpReadSpiImpl implements TrainingSignUpReadSpi {

    @Resource
    private ZpTrainingCourseMapper trainingCourseMapper;
    @Resource
    private ZpExaminationMapper examinationMapper;
    @Resource
    private XhyContinueEducationMapper continueEducationMapper;

    @Override
    public TrainingSignUpBo getSubjectTimeRange(Integer signUpType, Long subjectId) {
        if (signUpType == null || subjectId == null) {
            return null;
        }
        if (Objects.equals(signUpType, SignUpTypeEnum.TRAINING.getType())) {
            // 培训：参与起止时间取课程发布时间～课程结束时间
            ZpTrainingCourse course = trainingCourseMapper.selectByPrimaryKey(subjectId);
            if (course == null) {
                return null;
            }
            TrainingSignUpBo bo = new TrainingSignUpBo();
            bo.setStartTime(course.getPublishTime());
            bo.setEndTime(course.getEndTime());
            bo.setExaminationId(course.getExaminationId());
            return bo;
        }
        if (Objects.equals(signUpType, SignUpTypeEnum.EXAM.getType())) {
            // 考试：参与起止时间取考试开始～结束时间
            ZpExamination examination = examinationMapper.selectByPrimaryKey(subjectId);
            if (examination == null) {
                return null;
            }
            TrainingSignUpBo bo = new TrainingSignUpBo();
            bo.setStartTime(examination.getStartTime());
            bo.setEndTime(examination.getEndTime());
            return bo;
        }
        if (Objects.equals(signUpType, SignUpTypeEnum.CONTINUE_EDUCATION.getType())) {
            // 继续教育：时间由报名单自身提供，这里只校验主体仍存在且未被删除（与原集中监听的 deleted=false 过滤语义一致）
            ZPExample example = new ZPExample(XhyContinueEducation.class);
            example.and().andEqualTo("id", subjectId).andEqualTo("deleted", false);
            XhyContinueEducation continueEducation = continueEducationMapper.selectByExampleLimitOne(example);
            return continueEducation == null ? null : new TrainingSignUpBo();
        }
        return null;
    }
}
