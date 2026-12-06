package com.shy.db.service.impl;

import com.shy.db.bo.TrainingExamRegisterCountBo;
import com.shy.db.dao.TrainingSignUpMapper;
import com.shy.db.entity.XhySignUpUser;
import com.shy.db.service.TrainingSignUserService;
import com.shy.db.service.support.CourseContentResolver;
import com.shy.db.vo.ExaminationUserVo;
import com.shy.db.vo.ReceiptSendUserVO;
import com.shy.db.vo.TrainingUserVo;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 培训/考试报名用户数据组装实现 —— 委托 TrainingSignUpMapper。
 */
@Service
public class TrainingSignUserServiceImpl implements TrainingSignUserService {

    @Resource
    private TrainingSignUpMapper trainingSignUpMapper;
    @Resource
    private CourseContentResolver courseContentResolver;

    @Override
    public List<TrainingExamRegisterCountBo> getUserCountBySubjectIds(List<? extends Number> subjectIds, Integer shId, int type) {
        return trainingSignUpMapper.getUserCountBySubjectIds(shId, subjectIds, type);
    }

    @Override
    public Map<Long, XhySignUpUser> getRecordsByUserIdAndSubjectIds(Long userId, List<Long> subjectIds, int type) {
        List<XhySignUpUser> signUpUsers = trainingSignUpMapper.getRecordsByUserIdAndSubjectIds(userId, subjectIds, type);
        return signUpUsers.stream().collect(Collectors.toMap(XhySignUpUser::getSubjectId, e -> e, (a, b) ->
                a.getRegistrationTime().after(b.getRegistrationTime()) ? a : b));
    }

    @Override
    public List<TrainingUserVo> getTrainingUsers(Integer shId, Long suId, String keyword, Boolean certAward, Integer registrationStatus,
                                                 Long courseId, BigDecimal classHoursMin, BigDecimal classHoursMax) {
        return trainingSignUpMapper.getTrainingUsers(shId, suId, keyword, certAward, registrationStatus,
                courseId, classHoursMin, classHoursMax);
    }

    @Override
    public List<Long> getTrainingUserIds(Integer shId, Long suId, Boolean certAward, Long courseId,
                                         BigDecimal classHoursMin, BigDecimal classHoursMax) {
        List<TrainingUserVo> signUsers = trainingSignUpMapper.getSignUpUsersBySuId(shId, suId, certAward);
        if (signUsers == null || signUsers.isEmpty()) {
            return Collections.emptyList();
        }
        boolean filterByHours = classHoursMin != null || classHoursMax != null;
        if (!filterByHours) {
            return signUsers.stream().map(TrainingUserVo::getId).collect(Collectors.toList());
        }
        // 引用课程的课时挂在内容源课程上：先解析内容课程再取课时 id，否则引用课程取到空集、筛选结果全空
        Long contentCourseId = courseId == null ? null : courseContentResolver.resolve(shId, courseId);
        List<Long> classroomIds = contentCourseId == null ? Collections.emptyList()
                : trainingSignUpMapper.getClassroomIdsByCourseId(shId, contentCourseId);
        Map<Long, BigDecimal> hoursMap = Collections.emptyMap();
        if (courseId != null && classroomIds != null && !classroomIds.isEmpty()) {
            List<Long> userIds = signUsers.stream()
                    .map(TrainingUserVo::getUserId)
                    .filter(Objects::nonNull)
                    .distinct()
                    .collect(Collectors.toList());
            if (!userIds.isEmpty()) {
                // courseId 传「报名课程 id」：学时流水按报名课程归属，不能传内容课程 id
                hoursMap = trainingSignUpMapper.getPartakeHoursByClassroomIds(
                        shId, courseId, classroomIds, userIds).stream()
                        .filter(item -> item.getUserId() != null)
                        .collect(Collectors.toMap(TrainingUserVo::getUserId,
                                item -> new BigDecimal(item.getClassHours().toString()),
                                (left, right) -> left));
            }
        }
        Map<Long, BigDecimal> partakeHours = hoursMap;
        return signUsers.stream()
                .filter(signUser -> matchClassHours(partakeHours.getOrDefault(signUser.getUserId(), BigDecimal.ZERO),
                        classHoursMin, classHoursMax))
                .map(TrainingUserVo::getId)
                .collect(Collectors.toList());
    }

    private boolean matchClassHours(BigDecimal hours, BigDecimal classHoursMin, BigDecimal classHoursMax) {
        if (classHoursMin != null && hours.compareTo(classHoursMin) < 0) {
            return false;
        }
        return classHoursMax == null || hours.compareTo(classHoursMax) <= 0;
    }

    @Override
    public Set<Long> getPartakeSubjectIds(Integer shId, int type) {
        return trainingSignUpMapper.getPartakeSubjectIds(shId, type);
    }

    @Override
    public List<ExaminationUserVo> getExaminationUsers(Integer shId, Long suId, String keyword, Long examinationId) {
        return trainingSignUpMapper.getExaminationUsers(shId, suId, keyword, examinationId);
    }

    @Override
    public List<ReceiptSendUserVO> getTrainingUsersToNotice(Integer shId, Long suId) {
        return trainingSignUpMapper.getTrainingUsersToNotice(shId, suId);
    }

    @Override
    public XhySignUpUser getExistByFeeId(Integer shId, Long feeId) {
        return trainingSignUpMapper.getExistByFeeId(shId, feeId);
    }
}
