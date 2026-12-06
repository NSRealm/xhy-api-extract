package com.shy.db.service.impl;

import cn.hutool.core.util.StrUtil;
import com.shy.db.dao.XhyContinueEducationMapper;
import com.shy.db.dao.ZpExaminationMapper;
import com.shy.db.dao.ZpTrainingCourseMapper;
import com.shy.db.entity.XhyContinueEducation;
import com.shy.db.entity.ZpExamination;
import com.shy.db.entity.ZpTrainingCourse;
import com.shy.db.spi.attend.UserAttendTitleSpi;
import com.shy.db.util.ZPExample;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 培训/考试/继续教育标题 Provider（training 域）——「我的参与」读侧（kernel）按 code 自动分派，无需反向依赖培训域 Service。
 */
@Component
public class TrainingAttendTitleProvider implements UserAttendTitleSpi {

    @Resource
    private ZpTrainingCourseMapper trainingCourseMapper;
    @Resource
    private ZpExaminationMapper examinationMapper;
    @Resource
    private XhyContinueEducationMapper continueEducationMapper;

    @Override
    public Map<Long, String> getTitleMapByIds(String code, List<Long> subjectIds, Integer shId) {
        if (subjectIds == null || subjectIds.isEmpty()) {
            return Collections.emptyMap();
        }
        switch (code) {
            case "training": {
                ZPExample example = new ZPExample(ZpTrainingCourse.class);
                // 与迁移前装配层查询语义一致：id in + deleted=0 + sort_order 排序
                example.or().andIn("id", subjectIds).andEqualTo("deleted", 0);
                example.setOrderByClause("sort_order");
                return trainingCourseMapper.selectByExample(example).stream()
                        .collect(Collectors.toMap(ZpTrainingCourse::getId, ZpTrainingCourse::getTitle));
            }
            case "exam": {
                ZPExample example = new ZPExample(ZpExamination.class);
                example.or().andIn("id", subjectIds).andEqualTo("deleted", 0);
                return examinationMapper.selectByExample(example).stream()
                        .collect(Collectors.toMap(ZpExamination::getId, ZpExamination::getTitle));
            }
            case "continueEducation": {
                ZPExample example = new ZPExample(XhyContinueEducation.class);
                example.and().andIn("id", subjectIds).andEqualTo("deleted", false);
                return continueEducationMapper.selectByExample(example).stream()
                        .collect(Collectors.toMap(XhyContinueEducation::getId, XhyContinueEducation::getTitle));
            }
            default:
                return null;
        }
    }

    @Override
    public List<Long> getSubjectIdsByTitle(String code, Integer shId, String titleKeyword) {
        if (shId == null || StrUtil.isBlank(titleKeyword)) {
            return Collections.emptyList();
        }
        String like = "%" + titleKeyword + "%";
        switch (code) {
            case "training": {
                ZPExample example = new ZPExample(ZpTrainingCourse.class);
                example.and().andEqualTo("shId", shId).andEqualTo("deleted", 0).andLike("title", like);
                return trainingCourseMapper.selectByExample(example).stream()
                        .map(ZpTrainingCourse::getId)
                        .collect(Collectors.toList());
            }
            case "exam": {
                ZPExample example = new ZPExample(ZpExamination.class);
                example.and().andEqualTo("shId", shId).andEqualTo("deleted", 0).andLike("title", like);
                return examinationMapper.selectByExample(example).stream()
                        .map(ZpExamination::getId)
                        .collect(Collectors.toList());
            }
            case "continueEducation": {
                ZPExample example = new ZPExample(XhyContinueEducation.class);
                example.and().andEqualTo("shId", shId).andEqualTo("deleted", false).andLike("title", like);
                return continueEducationMapper.selectByExample(example).stream()
                        .map(XhyContinueEducation::getId)
                        .collect(Collectors.toList());
            }
            default:
                return Collections.emptyList();
        }
    }

    @Override
    public List<String> getSupportedCodes() {
        return Arrays.asList("training", "exam", "continueEducation");
    }
}
