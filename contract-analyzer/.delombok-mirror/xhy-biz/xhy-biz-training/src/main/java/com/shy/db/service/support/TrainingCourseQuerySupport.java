package com.shy.db.service.support;

import cn.hutool.core.collection.CollUtil;
import com.shy.db.dao.ZpExaminationResultMapper;
import com.shy.db.dao.ZpTrainingCourseMapper;
import com.shy.db.entity.XhySignUpInfo;
import com.shy.db.entity.XhySignUpUser;
import com.shy.db.entity.XhyUser;
import com.shy.db.entity.ZpExaminationResult;
import com.shy.db.entity.ZpTrainingCourse;
import com.shy.db.enums.SignUpTypeEnum;
import com.shy.db.service.OnlineClassroomService;
import com.shy.db.service.SignUpInfoService;
import com.shy.db.service.SignUpUserService;
import com.shy.db.service.UserService;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 培训课程 / 考试报名记录查询支撑（training 域）。
 * <p>
 * 由 {@code TrainingServiceImpl#getCourseById}、{@code #getSignUpRecord}（含其私有方法
 * {@code listValidSignUpByExamination}、{@code pickSignUpRecord}）原样下沉而来，逻辑逐行一致。
 * 目的：断开 {@code ExaminationServiceImpl ⇄ TrainingServiceImpl} 的循环依赖——考试侧需要"查课程/查报名记录"，
 * 原先直接注入 TrainingService；下沉后考试侧只依赖本支撑类（xhy Bean 循环依赖治理 #4049 环6）。
 * <p>
 * 与原实现的两处差异（均为解环所必需，语义等价）：
 * <ol>
 *   <li>{@code pickSignUpRecord} 原先回调 {@code examinationService.getResultsBySignUserIds}，
 *       这里改为直查 {@link ZpExaminationResultMapper}（原方法＝空集合早返回 + signUserId IN (…) AND deleted=0，
 *       条件逐字照搬），否则回调 ExaminationService 会让环以更长形式重现；</li>
 *   <li>其余查询（课程、创建人、总学时、报名信息、报名用户）与原实现使用同一批依赖，未改条件。</li>
 * </ol>
 * 约束：本类只允许注入 Mapper、公共工具与**本模块既有依赖**，不得注入 ExaminationService / TrainingService。
 */
@Component
public class TrainingCourseQuerySupport {

    @Autowired
    private ZpTrainingCourseMapper courseMapper;
    @Autowired
    private ZpExaminationResultMapper examinationResultMapper;
    @Autowired
    private UserService userService;
    @Autowired
    private OnlineClassroomService onlineClassroomService;
    @Autowired
    private SignUpInfoService signUpInfoService;
    @Autowired
    private SignUpUserService signUpUserService;
    @Autowired
    private CourseContentResolver courseContentResolver;

    /**
     * 按 id 取课程（与原 TrainingServiceImpl#getCourseById 等价：可选填充创建人、始终统计总学时）
     */
    public ZpTrainingCourse getCourseById(Long courseId, Boolean withCreateUser) {
        return getCourseById(courseId, null, withCreateUser);
    }

    /**
     * 按租户查课程；shId 非空时必须命中课程归属，否则返回 null。
     */
    public ZpTrainingCourse getCourseById(Long courseId, Integer shId, Boolean withCreateUser) {
        ZpTrainingCourse trainingCourse = shId == null
                ? courseMapper.selectByPrimaryKey(courseId)
                : courseMapper.selectByPrimaryKeyWithTenant(courseId, shId);
        if (trainingCourse == null) {
            return null;
        }

        if (withCreateUser && trainingCourse.getCreateUserId() != null) {
            XhyUser user = userService.getById(trainingCourse.getCreateUserId());
            if (user != null) {
                trainingCourse.setCreateUsername(user.getUsername());
            }
        }

        // 总学时按课程所属协会统计（SQL 必须带 sh_id）；课程不存在时不必再查，也避免 shId 空指针
        if (trainingCourse != null) {
            trainingCourse.setTotalHours(onlineClassroomService.getTotalHoursByCourseId(trainingCourse.getShId(), courseId));
            // 内容引用信息：详情页展示「内容引用自 X」，编辑内容前按被引用数提示
            courseContentResolver.fillContentReferenceInfo(trainingCourse);
        }

        return trainingCourse;
    }

    /**
     * 查考试对应用户的有效报名记录（与原 TrainingServiceImpl#getSignUpRecord 等价）
     */
    public XhySignUpUser getSignUpRecord(Long examinationId, Long userId, Long preferredSignUserId) {
        List<XhySignUpUser> validRecords = listValidSignUpByExamination(examinationId, userId);
        if (validRecords.isEmpty()) {
            return null;
        }
        if (preferredSignUserId != null) {
            for (XhySignUpUser record : validRecords) {
                if (preferredSignUserId.equals(record.getId())) {
                    return record;
                }
            }
        }
        return pickSignUpRecord(examinationId, validRecords);
    }

    private List<XhySignUpUser> listValidSignUpByExamination(Long examinationId, Long userId) {
        ZPExample example = new ZPExample(ZpTrainingCourse.class);
        example.or().andEqualTo("examinationId", examinationId).andEqualTo("deleted", 0);
        List<ZpTrainingCourse> courses = courseMapper.selectByExample(example);
        if (CollUtil.isEmpty(courses)) {
            return Collections.emptyList();
        }
        List<Long> courseIds = courses.stream().map(ZpTrainingCourse::getId).collect(Collectors.toList());
        List<XhySignUpInfo> signUpInfos = signUpInfoService.getListBySubjectIds(courseIds, SignUpTypeEnum.TRAINING.getType());
        if (CollUtil.isEmpty(signUpInfos)) {
            return Collections.emptyList();
        }
        List<Long> suIds = signUpInfos.stream().map(XhySignUpInfo::getId).collect(Collectors.toList());
        List<XhySignUpUser> records = signUpUserService.findByUserIdAndSuIds(courses.get(0).getShId(), userId, suIds);
        return records.stream()
                .filter(e -> e.getDeleted() == null || e.getDeleted() == 0)
                .filter(e -> e.getRegistrationStatus() != null && e.getRegistrationStatus() >= 1)
                .collect(Collectors.toList());
    }

    private XhySignUpUser pickSignUpRecord(Long examinationId, List<XhySignUpUser> validRecords) {
        if (validRecords.size() == 1) {
            return validRecords.get(0);
        }
        List<Long> signUserIds = validRecords.stream().map(XhySignUpUser::getId).collect(Collectors.toList());
        // 原实现调用 examinationService.getResultsBySignUserIds(signUserIds)，此处按同一条件直查 mapper
        // （signUserId IN (…) AND deleted = 0；空集合时原方法直接返回空列表，这里保持一致）
        List<ZpExaminationResult> results;
        if (signUserIds.isEmpty()) {
            results = Collections.emptyList();
        } else {
            ZPExample resultExample = new ZPExample(ZpExaminationResult.class);
            resultExample.or().andIn("signUserId", signUserIds).andEqualTo("deleted", 0);
            results = examinationResultMapper.selectByExample(resultExample);
        }
        Set<Long> signUserIdsWithResult = results.stream()
                .filter(r -> Objects.equals(r.getExaminationId(), examinationId))
                .map(ZpExaminationResult::getSignUserId)
                .collect(Collectors.toSet());
        List<XhySignUpUser> candidates = signUserIdsWithResult.isEmpty() ? validRecords
                : validRecords.stream().filter(e -> signUserIdsWithResult.contains(e.getId())).collect(Collectors.toList());
        return candidates.stream()
                .max(Comparator.comparing(XhySignUpUser::getCreateTime, Comparator.nullsLast(Date::compareTo)))
                .orElse(validRecords.get(0));
    }
}
