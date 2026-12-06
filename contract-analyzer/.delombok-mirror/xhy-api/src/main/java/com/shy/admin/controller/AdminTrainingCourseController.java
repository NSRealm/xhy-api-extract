package com.shy.admin.controller;

import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.LoginInfo;
import com.shy.common.annotation.RequestShId;
import com.shy.common.annotation.RequestUser;
import com.shy.common.annotation.DesensitizationData;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.enums.WxCodeTypeEnum;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.JsonUtils;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.Valid;
import com.shy.db.dto.TrainingSignUserSearchDto;
import com.shy.db.entity.*;
import com.shy.db.enums.SignUpTypeEnum;
import com.shy.db.service.ActivityWxacodeService;
import com.shy.db.service.ExportTaskService;
import com.shy.db.service.SignUpUserService;
import com.shy.db.service.TrainingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/8/27
 */
@RestController
@RequestMapping("/admin/training")
@Tag(name = "培训课程管理")
public class AdminTrainingCourseController {

    @Autowired
    private TrainingService trainingService;
    @Autowired
    private SignUpUserService signUpUserService;
    @Autowired
    private ActivityWxacodeService wxCodeService;
    @Autowired
    private ExportTaskService exportTaskService;

    @GetMapping("courseList")
    @Tag(name = "培训课程列表")
    public Object courseList(Integer publishStatus, @RequestParam(defaultValue = "1") Integer page,
                             @RequestParam(defaultValue = "10") Integer size, String title, Integer tagId,
                             @LoginInfo XhyPrincipal principal) {
        // 协会与操作人统一取登录主体：不再接收前端传的 shId，避免带别人的 shId 查别家课程
        Map<String, Object> courseList = trainingService.getCourseList(principal.getShId(), publishStatus, title, page, size, tagId, principal.getUserId());
        return ResponseUtil.ok(courseList);
    }

    @GetMapping("courseDetail")
    @Operation(summary="培训课程详情")
    public Object courseDetail(@RequestShId Integer shId, @RequestParam Long courseId) {
        ZpTrainingCourse course = trainingService.getCourseById(courseId, shId, true);
        AssertUtils.error(course == null, "未找到课程！");
        return ResponseUtil.ok(course);
    }

    @GetMapping("sections")
    @Operation(summary="培训章节列表")
    public Object sections(@RequestParam Long courseId, @LoginInfo XhyPrincipal principal) {
        // 协会取登录主体：课程不属于该协会时按「未找到课程」拒绝，不再只按 courseId 返回章节
        List<XhyTrainingSection> sections = trainingService.getSectionsByCourseId(principal.getShId(), courseId);
        return ResponseUtil.ok(sections);
    }

    @PostMapping("addSection")
    @Operation(summary="添加章节")
    public Object addSection(@RequestBody XhyTrainingSection section, @LoginInfo XhyPrincipal principal) {
        // 协会取登录主体，课程归属由 Service 校验，不接收请求体里的 shId
        trainingService.addSection(principal.getShId(), section);
        return ResponseUtil.ok();
    }

    @PostMapping("updateSection")
    @Operation(summary="编辑章节")
    public Object updateSection(@RequestBody XhyTrainingSection section, @LoginInfo XhyPrincipal principal) {
        // 协会取登录主体，Service 内按库校验章节原归属
        trainingService.updateSection(principal.getShId(), section);
        return ResponseUtil.ok();
    }

    @PostMapping("deleteSection")
    @Operation(summary="删除章节")
    public Object deleteSection(@RequestParam Long sectionId, @LoginInfo XhyPrincipal principal) {
        // 协会取登录主体：章节归属由 Service 按库校验，避免按 id 删到别的协会的章节
        trainingService.deleteSection(principal.getShId(), sectionId);
        return ResponseUtil.ok();
    }

    @PostMapping("trainingUsers")
    @Operation(summary="报名人员列表")
    @DesensitizationData
    public Object trainingUsers(@Validated @RequestBody TrainingSignUserSearchDto dto) {
        return ResponseUtil.ok(trainingService.getTrainingUsers(dto));
    }

    @PostMapping("onlineClassroom/create")
    @Operation(summary = "创建培训内容")
    public Object create(@RequestBody @Validated(Valid.Create.class) ZpOnlineClassroom onlineClassroom,
                         @LoginInfo XhyPrincipal principal) {
        // 协会取登录主体：请求体 shId 不采信，避免课时写进别的协会（写入内容课程时也用它校验归属）
        onlineClassroom.setShId(principal.getShId());
        trainingService.createOnlineClassroom(onlineClassroom);
        return ResponseUtil.ok();
    }

    @PostMapping("onlineClassroom/update")
    @Operation(summary = "修改培训内容")
    public Object update(@RequestBody @Validated(Valid.Update.class) ZpOnlineClassroom onlineClassroom,
                         @LoginInfo XhyPrincipal principal) {
        // 登录协会下传：服务层按库里课时归属校验并解析内容课程，请求体里的 shId 不会被写入
        trainingService.updateOnlineClassroom(onlineClassroom, principal.getShId());
        return ResponseUtil.ok();
    }

    @GetMapping("onlineClassroom/detail")
    @Operation(summary = "培训内容详情")
    public Object detail(@RequestShId Integer shId, @RequestParam Long id) {
        ZpOnlineClassroom detail = trainingService.getOnlineClassroomDetail(id, -1L, null, shId);
        return ResponseUtil.ok(detail);
    }

    @PostMapping("createExamination")
    @Idempotent
    @Operation(summary="创建考试")
    public Object createExamination(@RequestShId Integer shId, @RequestBody @Validated(Valid.Create.class) ZpExamination examination) {
        trainingService.createExamination(examination, shId);
        return ResponseUtil.ok(examination.getId());
    }

    @PostMapping("updateExamination")
    @Idempotent
    @Operation(summary="更新考试")
    public Object updateExamination(@RequestShId Integer shId, @RequestBody @Validated(Valid.Update.class) ZpExamination examination) {
        trainingService.updateExamination(examination, shId);
        return ResponseUtil.ok();
    }

    @GetMapping("examinationResultList")
    @Operation(summary="考试结果列表",parameters = {
    })
    public Object examinationResultList(@RequestParam Long courseId, Boolean pass, @RequestParam(defaultValue = "1") Integer examType,
                                        @RequestParam Integer page, @RequestParam Integer size, String keyword,
                                        String sortField, String sortType, Long userId,
                                        @RequestParam(required = false) Integer correctStatus,
                                        @LoginInfo XhyPrincipal principal) {
        // 成绩报名事项的协会归属由服务层与登录主体共同校验，不能使用请求参数推断租户。
        Map<String, Object> resultList = trainingService.getExaminationResultList(
                principal.getShId(), courseId, pass, examType, page, size, keyword, sortField, sortType, userId, correctStatus);
        return ResponseUtil.ok(resultList);
    }

    @PostMapping("exportUsers")
    @Operation(summary="报名人员导出")
    public Object exportUsers(@Validated @RequestBody TrainingSignUserSearchDto dto, HttpServletRequest request) {
        String exportTitle = StringUtils.defaultIfBlank(dto.getExportTitle(), TaskTypeEnum.TRAINING_SIGN_EXPORT.getTypeName());
        exportTaskService.addTask(dto.getShId(), JsonUtils.objectToJson(dto), exportTitle,
                TaskTypeEnum.TRAINING_SIGN_EXPORT, request);
        return ResponseUtil.ok();
    }

    @PostMapping("course/create")
    @Operation(summary="创建培训课程")
    public Object createCourse(@Validated(Valid.Create.class) @RequestBody ZpTrainingCourse course,
                               @LoginInfo XhyPrincipal principal) {
        // 协会与创建人统一取登录主体：请求体 shId 不采信，避免把课程建到别的协会
        course.setShId(principal.getShId());
        trainingService.createCourse(course, principal.getUserId());
        return ResponseUtil.ok(course.getId());
    }

    @PostMapping("course/update")
    @Operation(summary="编辑培训课程", description = "publishStatus 支持：0下线 1上线 2私密")
    public Object updateCourse(@Validated(Valid.Update.class) @RequestBody ZpTrainingCourse course,
                               @LoginInfo XhyPrincipal principal) {
        // 协会取登录主体：Service 按库校验课程归属，不接收请求体里的 shId
        course.setShId(principal.getShId());
        trainingService.updateCourse(course);
        return ResponseUtil.ok();
    }

    @PostMapping("course/online")
    @Operation(summary="培训课程上下线")
    public Object onlineCourse(@Validated(Valid.Update.class) @RequestBody ZpTrainingCourse course,
                               @LoginInfo XhyPrincipal principal) {
        // 协会取登录主体：Service 按库校验课程归属，不接收请求体里的 shId
        course.setShId(principal.getShId());
        trainingService.online(course);
        return ResponseUtil.ok();
    }

    @PostMapping("course/delete")
    @Operation(summary="删除培训课程")
    public Object deleteCourse(@RequestParam Long id, @LoginInfo XhyPrincipal principal) {
        // 删除只需要 id：用参数接收（与 deleteSection、course/move 一致），不再走请求体；
        // 协会取登录主体，Service 按库校验课程归属
        trainingService.delete(principal.getShId(), id);
        return ResponseUtil.ok();
    }

    @PostMapping("course/move")
    @Operation(summary="培训课程调整排序号")
    public Object moveCourse(@RequestShId Integer shId, @RequestParam Long id, @RequestParam Integer sortOrder) {
        trainingService.moveCourse(id, sortOrder, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("course/copy")
    @Operation(summary="复制培训课程")
    public Object copyCourse(@RequestShId Integer shId, @RequestParam Long id, @RequestUser Long userId) {
        return ResponseUtil.ok(trainingService.copyCourse(id, userId, shId));
    }

    @PostMapping("course/reference")
    @Operation(summary = "课程内容引用", description = "引用同协会课程内容；只能一级引用，引用后章节/课时共用")
    public Object referenceCourse(@RequestParam Long courseId, @RequestParam Long sourceCourseId,
                                  @LoginInfo XhyPrincipal principal) {
        // 协会取登录主体：课程与源课程都必须属于该协会，不接收请求体里的 shId
        trainingService.referenceCourse(principal.getShId(), courseId, sourceCourseId);
        return ResponseUtil.ok();
    }

    @PostMapping("course/unreference")
    @Operation(summary = "取消课程内容引用", description = "课程已有报名学员时不允许取消")
    public Object unreferenceCourse(@RequestParam Long courseId, @LoginInfo XhyPrincipal principal) {
        trainingService.unreferenceCourse(principal.getShId(), courseId);
        return ResponseUtil.ok();
    }

    /**
     * 批量发证
     *
     * @param shId     商会id
     * @param courseId 课程id
     * @return 发证结果
     */
    @PostMapping("batchCreateCert")
    @Operation(summary="批量发证")
    @Idempotent
    public Object batchCreateCert(@RequestShId Integer shId, @RequestParam Long courseId,@RequestParam(required = false) List<Long> signUserIds) {
        ZpTrainingCourse course = trainingService.getCourseById(courseId, shId, false);
        AssertUtils.error(course == null, "未找到课程！");
        Long examinationId = course.getExaminationId();
        Map<String, Object> map = signUpUserService.batchCreateCert(shId, courseId, signUserIds, SignUpTypeEnum.TRAINING.getType(), examinationId);
        return ResponseUtil.ok(map);
    }

    /**
     * 获取二维码
     * @param shId
     * @param courseId
     * @return
     */
    @GetMapping("/getSignUpCode")
    @Operation(summary = "获取报名二维码")
    public Object getSignUpCode(@RequestShId Integer shId, @RequestParam Long courseId) {
        ZpTrainingCourse course = trainingService.getCourseById(courseId, shId, false);
        AssertUtils.error(course == null, "未找到课程！");
        TkActivityWxacode code = wxCodeService.genCode(shId, WxCodeTypeEnum.WX_CODE_COURSE.getKey(), courseId);
        return ResponseUtil.ok(code.getRegisterCode());
    }

    @Operation(summary = "更换报名人员")
    @PostMapping("/changeSignUser")
    public Object changeSignUser(@RequestShId Integer shId, @RequestBody XhySignUpUser signUpUser) {
        trainingService.changeSignUser(signUpUser, shId);
        return ResponseUtil.ok();
    }

}
