package com.shy.mms.controller;

import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.LoginInfo;
import com.shy.common.annotation.RequestUser;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.enums.WxCodeTypeEnum;
import com.shy.common.exception.NeedLoginException;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.ResponseUtil;
import com.shy.db.bo.ExaminationResultSignBo;
import com.shy.db.bo.SingleQuestionCommitDto;
import com.shy.db.dto.ExaminationResultDto;
import com.shy.db.entity.*;
import com.shy.db.service.*;
import com.shy.db.vo.PageRespVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author lxl
 * @Description mms端api
 * @createTime 2023年03月24日 10:40:00
 */
@RestController
@RequestMapping("/mms")
public class MmsTrainingController {

    @Autowired
    private TrainingService trainingService;
    @Autowired
    private ExaminationService examinationService;
    @Autowired
    private OnlineClassroomService onlineClassroomService;
    @Autowired
    private ActivityWxacodeService wxacodeService;

    @GetMapping("/training/myCourse")
    public Object myCourse(@RequestUser Long userId) {
        List<ZpTrainingCourse> myCourse = trainingService.getMyCourse(userId);
        return ResponseUtil.ok(myCourse);
    }

    @GetMapping("training/courseList")
    @Operation(summary = "获取课程列表")
    public Object courseList(@RequestParam(required = false) Integer shId,
                             @RequestParam(required = false) Long userId, @RequestParam Integer page,
                             @RequestParam Integer size, Integer tagId, String title,
                             @LoginInfo XhyPrincipal principal) {
        Integer principalShId = requirePrincipalShId(principal);
        Long principalUserId = requirePrincipalUserId(principal);
        Map<String, Object> courseList = trainingService.getCourseListByUser(
                principalShId, principalUserId, page, size, tagId, title);
        return ResponseUtil.ok(courseList);
    }

    @GetMapping("training/tagList")
    @Operation(summary = "获取有课程的培训分类树（一级含 childTags 二级）")
    public Object tagList(@RequestParam(required = false) Integer shId, @LoginInfo XhyPrincipal principal) {
        List<XhyClassification> tagList = trainingService.getTagListWithUsed(requirePrincipalShId(principal));
        return ResponseUtil.ok(tagList);
    }

    @GetMapping("/training/sections")
    @Operation(summary="培训章节列表")
    public Object sections(@RequestParam Long courseId, @LoginInfo XhyPrincipal principal) {
        Integer shId = requirePrincipalShId(principal);
        ZpTrainingCourse rawCourse = trainingService.getById(courseId);
        AssertUtils.error(rawCourse == null || !Objects.equals(rawCourse.getShId(), shId), "未找到当前协会的课程！");
        List<XhyTrainingSection> sections = trainingService.getSectionsByCourseId(courseId);
        return ResponseUtil.ok(sections);
    }

    @GetMapping("/training/courseDetail")
    public Object courseDetail(@RequestParam Long courseId, @RequestParam(required = false) Long userId,
                               @LoginInfo XhyPrincipal principal) {
        Integer shId = requirePrincipalShId(principal);
        Long principalUserId = requirePrincipalUserId(principal);
        ZpTrainingCourse rawCourse = trainingService.getById(courseId);
        AssertUtils.error(rawCourse == null || !Objects.equals(rawCourse.getShId(), shId), "未找到当前协会的课程！");
        ZpTrainingCourse course = trainingService.courseDetail(courseId, principalUserId, null);
        TkActivityWxacode wxCode = wxacodeService.selectByTypeAndSubjectId(
                course.getShId(), WxCodeTypeEnum.WX_CODE_COURSE.getKey(), course.getId());
        if (wxCode != null) {
            course.setSignUpCode(wxCode.getRegisterCode());
        }
        return ResponseUtil.ok(course);
    }

    @GetMapping("/onlineClassroom/list")
    public Object list(@RequestParam Integer shId, @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "0") Long courseId,
                       Integer type, @RequestParam(defaultValue = "10") Integer size, Integer categorySn, String title, @RequestUser Long userId, Long sectionId) {
        Map<String, Object> map = onlineClassroomService.getList(shId, categorySn, title, 1, courseId, userId, page, size, type, sectionId);

        return ResponseUtil.ok(map);
    }


    @GetMapping("/training/myExamination")
    public Object myExamination(@RequestUser Long userId,
                                @RequestParam(defaultValue = "1") Integer page,
                                @RequestParam(defaultValue = "10") Integer size,
                                @RequestParam(defaultValue = "pending") String tab,
                                @RequestParam(required = false) Long resultId) {
        Map<String, Object> result = examinationService.getMmsMyExaminationPage(userId, tab, resultId, page, size);
        return ResponseUtil.ok(result);
    }


    @GetMapping("training/tabs")
    public Object tabs(@RequestParam Integer shId, @RequestParam Long courseId,Long sectionId) {
        List<Integer> courseTabs = onlineClassroomService.getTrainingCourseTabs(shId, courseId, sectionId);
        return ResponseUtil.ok(courseTabs);
    }

    @GetMapping("training/tencentMeetings")
    public Object tencentMeetings(@RequestParam Integer shId, @RequestParam Long courseId,@RequestUser(false) Long userId,
                                  @RequestParam Integer page, @RequestParam Integer size,Long sectionId) {
        PageRespVo<ZpTencentMeeting> map = trainingService.getTencentMeetings(shId, courseId, sectionId, page, size, userId);
        return ResponseUtil.ok(map);
    }

    @PostMapping("addClassHours")
    public Object addClassHours(@RequestParam Long id, @RequestParam Long tuId, @RequestUser Long userId) {
        ZpOnlineClassroom detail = onlineClassroomService.getDetail(id, -1L);
        trainingService.addClassHours(tuId, userId, detail, 2);
        return ResponseUtil.ok();
    }

    @GetMapping("examination/detail")
    @Operation(summary = "考试详情")
    public Object examinationDetail(@RequestParam Long id, @RequestUser Long userId,
                                    @RequestParam(required = false) Long signUserId) {
        ZpExamination detail = examinationService.getMmsExaminationDetail(id, userId, signUserId);
        return ResponseUtil.ok(detail);
    }

    @GetMapping("examination/partakeExamination")
    @Operation(summary = "参与考试，获取考试题目", parameters = {
            @Parameter(name = "examinationId", description = "考试id", required = true),
            @Parameter(name = "examinationType", description = "考试类型 0 模拟 1 正式", required = true),
            @Parameter(name = "signUserId", description = "报名记录id"),
            @Parameter(name = "paperId", description = "模拟试卷id，仅模拟且题目来源为试卷时可传")
    })
    public Object partakeExamination(@RequestParam Long examinationId,
                                     @RequestParam(defaultValue = "0") Integer examinationType,
                                     @RequestUser Long userId,
                                     @RequestParam(required = false) Long signUserId,
                                     @RequestParam(required = false) Long paperId) {
        ExaminationResultDto resultDto = examinationService.partakeMmsExamination(
                examinationId, examinationType, userId, signUserId, paperId);
        return ResponseUtil.ok(resultDto);
    }

    @PostMapping("examination/commitQuestion")
    @Idempotent
    @Operation(summary = "提交单个题目答案")
    public Object commitQuestion(@RequestBody @Validated SingleQuestionCommitDto commitDto,
                                 @RequestUser Long userId) {
        examinationService.commitMmsQuestion(userId, commitDto);
        return ResponseUtil.ok();
    }

    @PostMapping("examination/finishExamination")
    @Idempotent
    @Operation(summary = "结束考试")
    public Object finishExamination(@RequestParam Long resultId, @RequestUser Long userId) {
        return ResponseUtil.ok(examinationService.finishMmsExamination(userId, resultId));
    }

    @PostMapping("examination/confirmResultSign")
    @Operation(summary = "确认考试成绩签名")
    public Object confirmResultSign(@RequestBody @Validated ExaminationResultSignBo bo, @RequestUser Long userId) {
        examinationService.confirmMmsResultSign(userId, bo.getResultId(), bo.getSignPic());
        return ResponseUtil.ok();
    }

    @GetMapping("examination/remainExamTimes")
    @Operation(summary = "获取剩余可考试次数")
    public Object remainExamTimes(@RequestParam Long signUserId, @RequestParam Long examinationId,
                                  @RequestUser Long userId,
                                  @RequestParam(defaultValue = "1") Integer examType) {
        int remainExamTimes = examinationService.getMmsRemainExamTimes(userId, signUserId, examinationId, examType);
        return ResponseUtil.ok(remainExamTimes);
    }

    @GetMapping("examination/now")
    public Object examinationNow() {
        return ResponseUtil.ok(new Date());
    }

    @GetMapping("examination/list")
    @Operation(summary = "考试目录列表")
    public Object examinationList(@RequestParam(defaultValue = "1") Integer page,
                                  @RequestParam(defaultValue = "10") Integer size,
                                  @RequestParam(required = false) Long categoryId,
                                  @LoginInfo XhyPrincipal principal) {
        Integer shId = requirePrincipalShId(principal);
        requirePrincipalUserId(principal);
        return ResponseUtil.ok(examinationService.getMmsExaminationList(shId, page, size, categoryId));
    }

    @GetMapping("examination/categoryList")
    @Operation(summary = "考试目录分类")
    public Object examinationCategoryList(@LoginInfo XhyPrincipal principal) {
        Integer shId = requirePrincipalShId(principal);
        requirePrincipalUserId(principal);
        return ResponseUtil.ok(Collections.singletonMap("list",
                examinationService.getMmsExaminationCategories(shId)));
    }

    @GetMapping("examination/registrationDetail")
    @Operation(summary = "考试报名详情")
    public Object examinationRegistrationDetail(@RequestParam Long id, @LoginInfo XhyPrincipal principal) {
        Integer shId = requirePrincipalShId(principal);
        requirePrincipalUserId(principal);
        return ResponseUtil.ok(examinationService.getMmsExaminationRegistrationDetail(id, shId));
    }

    private Integer requirePrincipalShId(XhyPrincipal principal) {
        AssertUtils.error(principal == null || principal.getShId() == null, "未找到当前登录协会！");
        return principal.getShId();
    }

    private Long requirePrincipalUserId(XhyPrincipal principal) {
        if (principal == null || principal.getUserId() == null || principal.getUserId() <= 0) {
            throw new NeedLoginException();
        }
        return principal.getUserId();
    }

}
