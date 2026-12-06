package com.shy.wx.controller;

import com.shy.common.annotation.RequestUser;
import com.shy.common.util.ResponseUtil;
import com.shy.db.dto.ExaminationResultDto;
import com.shy.db.entity.*;
import com.shy.db.service.ContinueEducationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote : 继续教育管理
 * @since : 2020/10/26
 */
@RestController
@RequestMapping("${minaCp.name}/wx/continueEducation")
@Tag(name = "继续教育api")
public class WxContinueEducationController {

    @Autowired
    private ContinueEducationService continueEducationService;

    @GetMapping("/list")
    @Operation(summary = "获取继续教育列表", parameters = {
            @Parameter(name = "shId", description = "商会ID", required = true),
            @Parameter(name = "page", description = "页码", required = true),
            @Parameter(name = "size", description = "每页数量", required = true),
            @Parameter(name = "title", description = "标题（模糊查询）"),
            @Parameter(name = "eduYear", description = "年度")
    })
    public Object getList(@RequestParam Integer shId,
                          @RequestParam Integer page,
                          @RequestParam Integer size,
                          @RequestParam(required = false) String title,
                          @RequestParam(required = false) Integer eduYear) {
        Map<String, Object> result = continueEducationService.getList(shId, page, size, title, eduYear, true);
        return ResponseUtil.ok(result);
    }

    @GetMapping("/detail")
    @Operation(summary = "获取继续教育详情", parameters = {
            @Parameter(name = "id", description = "继续教育ID", required = true),
            @Parameter(name = "shId", description = "商会ID", required = true)
    })
    public Object getDetail(@RequestParam Long id, @RequestParam Integer shId,
                            @RequestUser(false) Long userId) {
        XhyContinueEducation detail = continueEducationService.getDetail(id, shId, userId);
        return ResponseUtil.ok(detail);
    }

    @GetMapping("/packageList")
    @Operation(summary = "套餐列表", parameters = {
            @Parameter(name = "educationId", description = "继续教育ID", required = true),
            @Parameter(name = "shId", description = "商会ID", required = true)
    })
    public Object getPackageList(@RequestParam Long educationId, @RequestParam Integer shId) {
        List<XhyTrainingPackage> list = continueEducationService.getPackageList(educationId, shId);
        return ResponseUtil.ok(list);
    }

    @GetMapping("/packageDetail")
    @Operation(summary = "套餐详情", parameters = {
            @Parameter(name = "packageId", description = "培训套餐ID", required = true),
            @Parameter(name = "shId", description = "商会ID", required = true)
    })
    public Object packageDetail(@RequestParam Long packageId, @RequestParam Integer shId) {
        XhyTrainingPackage packageDetail = continueEducationService.packageDetail(packageId, shId);
        return ResponseUtil.ok(packageDetail);
    }

    @GetMapping("courseDetail")
    @Operation(summary = "获取课程详情")
    public Object courseDetail(@RequestParam Integer shId, @RequestParam Long courseId) {
        return ResponseUtil.ok(continueEducationService.courseDetail(shId, courseId));
    }

    @GetMapping("getSignPackage")
    @Operation(summary = "获取报名的套餐")
    public Object getSignPackage(@RequestParam Integer shId, @RequestParam Long educationId, @RequestUser Long userId) {
        XhyTrainingPackage detail = continueEducationService.getSignPackage(shId, educationId, userId);
        return ResponseUtil.ok(detail);
    }

    /**
     * 参与考试
     */
    @GetMapping("partakeExamination")
    @Operation(summary="参与考试，获取考试题目")
    public Object partakeExamination(@RequestParam Integer shId, @RequestParam Long educationId, @RequestUser Long userId,
                                     @RequestParam Integer examinationType, @RequestParam(required = false) Long paperId) {
        ExaminationResultDto resultDto = continueEducationService.partakeExamination(educationId, shId, userId, examinationType, paperId);
        return ResponseUtil.ok(resultDto);
    }
}
