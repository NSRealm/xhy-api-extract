package com.shy.admin.controller;

import com.shy.common.annotation.DesensitizationData;
import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.LoginInfo;
import com.shy.common.annotation.RequestShId;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.util.JsonUtils;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.Valid;
import com.shy.db.dto.ContinueEducationSignUserSearchDto;
import com.shy.db.entity.XhyContinueEducation;
import com.shy.db.entity.XhyTrainingPackage;
import com.shy.db.entity.ZpExamination;
import com.shy.db.entity.ZpTrainingCourse;
import com.shy.db.enums.SignUpTypeEnum;
import com.shy.db.service.ContinueEducationService;
import com.shy.db.service.ExportTaskService;
import com.shy.db.service.SignUpUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote : 继续教育管理
 * @since : 2020/10/26
 */
@RestController
@RequestMapping("/admin/continueEducation")
@Tag(name = "继续教育api")
public class AdminContinueEducationController {

    @Autowired
    private ContinueEducationService continueEducationService;
    @Autowired
    private SignUpUserService signUpUserService;
    @Autowired
    private ExportTaskService exportTaskService;

    @GetMapping("/list")
    @Operation(summary = "获取继续教育列表", parameters = {
            @Parameter(name = "shId", description = "商会ID", required = true),
            @Parameter(name = "page", description = "页码", required = true),
            @Parameter(name = "size", description = "每页数量", required = true),
            @Parameter(name = "title", description = "标题（模糊查询）"),
            @Parameter(name = "eduYear", description = "年度")
    })
    public Object getList(@RequestShId Integer shId,
                          @RequestParam Integer page,
                          @RequestParam Integer size,
                          @RequestParam(required = false) String title,
                          @RequestParam(required = false) Integer eduYear) {
        Map<String, Object> result = continueEducationService.getList(shId, page, size, title, eduYear, false);
        return ResponseUtil.ok(result);
    }

    @GetMapping("/detail")
    @Operation(summary = "获取继续教育详情", parameters = {
            @Parameter(name = "id", description = "继续教育ID", required = true),
            @Parameter(name = "shId", description = "商会ID", required = true)
    })
    public Object getDetail(@RequestParam Long id, @RequestShId Integer shId) {
        XhyContinueEducation detail = continueEducationService.getDetail(id, shId, null);
        return ResponseUtil.ok(detail);
    }

    @PostMapping("/add")
    @Operation(summary = "新增继续教育")
    public Object add(@RequestShId Integer shId, @Validated(Valid.Create.class) @RequestBody XhyContinueEducation continueEducation) {
        continueEducation.setShId(shId);
        Long id = continueEducationService.add(continueEducation);
        return ResponseUtil.ok(id);
    }

    @PostMapping("/update")
    @Operation(summary = "更新继续教育")
    public Object update(@RequestShId Integer shId, @Validated(Valid.Update.class) @RequestBody XhyContinueEducation continueEducation) {
        // 先按当前租户校验继续教育归属，避免按 id 修改其它协会的数据。
        continueEducationService.getDetail(continueEducation.getId(), shId, null);
        continueEducation.setShId(shId);
        continueEducationService.update(continueEducation);
        return ResponseUtil.ok();
    }

    @PostMapping("/delete")
    @Operation(summary = "删除继续教育", parameters = {
            @Parameter(name = "id", description = "继续教育ID", required = true)
    })
    public Object delete(@RequestShId Integer shId, @RequestParam Long id) {
        continueEducationService.delete(shId, id);
        return ResponseUtil.ok();
    }

    @PostMapping("/online")
    @Operation(summary = "上下线继续教育", parameters = {
            @Parameter(name = "id", description = "继续教育ID", required = true),
            @Parameter(name = "publishStatus", description = "发布状态 true-上线 false-下线", required = true)
    })
    public Object online(@RequestShId Integer shId, @RequestParam Long id, @RequestParam Boolean publishStatus) {
        continueEducationService.getDetail(id, shId, null);
        continueEducationService.online(id, publishStatus);
        return ResponseUtil.ok();
    }

    @GetMapping("/packageList")
    @Operation(summary = "套餐列表", parameters = {
            @Parameter(name = "educationId", description = "继续教育ID", required = true),
            @Parameter(name = "shId", description = "商会ID", required = true)
    })
    public Object getPackageList(@RequestParam Long educationId, @RequestShId Integer shId) {
        List<XhyTrainingPackage> list = continueEducationService.getPackageList(educationId, shId);
        return ResponseUtil.ok(list);
    }

    @GetMapping("/packageDetail")
    @Operation(summary = "套餐详情", parameters = {
            @Parameter(name = "packageId", description = "培训套餐ID", required = true),
            @Parameter(name = "shId", description = "商会ID", required = true)
    })
    public Object packageDetail(@RequestParam Long packageId, @RequestShId Integer shId) {
        XhyTrainingPackage packageDetail = continueEducationService.packageDetail(packageId, shId);
        return ResponseUtil.ok(packageDetail);
    }

    @PostMapping("/package/add")
    @Operation(summary = "新增套餐")
    public Object addPackage(@RequestShId Integer shId, @RequestBody XhyTrainingPackage packageEntity) {
        packageEntity.setShId(shId);
        Long id = continueEducationService.addPackage(packageEntity);
        return ResponseUtil.ok(id);
    }

    @PostMapping("/package/update")
    @Operation(summary = "更新套餐")
    public Object updatePackage(@RequestShId Integer shId, @RequestBody XhyTrainingPackage packageEntity) {
        // 先按当前租户校验套餐归属，避免按 id 修改其它协会的套餐。
        continueEducationService.packageDetail(packageEntity.getId(), shId);
        packageEntity.setShId(shId);
        continueEducationService.updatePackage(packageEntity);
        return ResponseUtil.ok();
    }

    @PostMapping("/package/delete")
    @Operation(summary = "删除套餐", parameters = {
            @Parameter(name = "packageId", description = "套餐ID", required = true)
    })
    public Object deletePackage(@RequestShId Integer shId, @RequestParam Long packageId) {
        continueEducationService.packageDetail(packageId, shId);
        continueEducationService.deletePackage(packageId);
        return ResponseUtil.ok();
    }

    @PostMapping("/createCourse")
    @Operation(summary="创建培训课程")
    public Object createCourse(@Validated(Valid.Create.class) @RequestBody ZpTrainingCourse course,
                               @LoginInfo XhyPrincipal principal) {
        // 协会与创建人统一取登录主体：请求体 shId 不采信，避免把继续教育课程建到别的协会
        course.setShId(principal.getShId());
        continueEducationService.createCourse(course, principal.getUserId());
        return ResponseUtil.ok(course.getId());
    }

    @PostMapping("/updateCourse")
    @Operation(summary="编辑培训课程")
    public Object updateCourse(@Validated(Valid.Update.class) @RequestBody ZpTrainingCourse course,
                               @LoginInfo XhyPrincipal principal) {
        // 协会取登录主体：Service 按库校验课程归属，不接收请求体里的 shId
        course.setShId(principal.getShId());
        continueEducationService.updateCourse(course);
        return ResponseUtil.ok();
    }

    @PostMapping("createExamination")
    @Idempotent
    @Operation(summary="创建考试")
    public Object createExamination(@RequestBody @Validated(Valid.Create.class) ZpExamination examination) {
        continueEducationService.createExamination(examination);
        return ResponseUtil.ok(examination.getId());
    }

    @PostMapping("updateExamination")
    @Idempotent
    @Operation(summary="更新考试")
    public Object updateExamination(@RequestBody @Validated(Valid.Update.class) ZpExamination examination) {
        continueEducationService.updateExamination(examination);
        return ResponseUtil.ok();
    }

    @GetMapping("courseList")
    @Tag(name = "培训课程列表")
    public Object courseList(@RequestParam String title,@RequestParam Integer page, @RequestParam Integer size,
                             @LoginInfo XhyPrincipal principal) {
        // 协会取登录主体：不再接收前端传的 shId
        return ResponseUtil.ok(continueEducationService.getCourseList(principal.getShId(), title, page, size));
    }

    @GetMapping("examList")
    @Tag(name = "考试列表")
    public Object examList(@RequestParam String title, @LoginInfo XhyPrincipal principal) {
        // 协会取登录主体：不再接收前端传的 shId
        return ResponseUtil.ok(continueEducationService.getExamList(principal.getShId(), title));
    }

    @PostMapping("signUserList")
    @Tag(name = "报名列表")
    @DesensitizationData
    public Object signUserList(@Validated @RequestBody ContinueEducationSignUserSearchDto dto) {
        return ResponseUtil.ok(continueEducationService.signUserList(dto));
    }

    @PostMapping("exportSignUserList")
    @Operation(summary = "导出继续教育报名列表")
    public Object exportSignUserList(@Validated @RequestBody ContinueEducationSignUserSearchDto dto,
                                     HttpServletRequest request) {
        exportTaskService.addTask(dto.getShId(), JsonUtils.objectToJson(dto), dto.getExportTitle(),
                TaskTypeEnum.CONTINUE_EDUCATION_SIGN_EXPORT, request);
        return ResponseUtil.ok();
    }

    @GetMapping("getExamResultList")
    @Tag(name = "考试结果列表")
    public Object examList(@LoginInfo XhyPrincipal principal, @RequestParam Long educationId, @RequestParam(defaultValue = "1") Integer page, String keyword,
                           Boolean pass,@RequestParam(defaultValue = "10") Integer size,@RequestParam Integer examType,
                           String sortField, String sortType,
                           @RequestParam(required = false) Integer correctStatus) {
        return ResponseUtil.ok(continueEducationService.getExamResultList(principal.getShId(), educationId, pass, examType, keyword, page, size, sortField, sortType, correctStatus));
    }

    /**
     * 批量发证
     *
     * @param shId        商会id
     * @param educationId 继续教育id
     * @param signUserIds 报名id（可选，不传则对全部报名人发证）
     * @return 发证结果
     */
    @PostMapping("batchCreateCert")
    @Operation(summary = "批量发证")
    @Idempotent
    public Object batchCreateCert(@RequestShId Integer shId, @RequestParam Long educationId,
                                  @RequestParam(required = false) List<Long> signUserIds) {
        Map<String, Object> map = signUpUserService.batchCreateCert(shId, educationId, signUserIds, SignUpTypeEnum.CONTINUE_EDUCATION.getType(), null);
        return ResponseUtil.ok(map);
    }

}
