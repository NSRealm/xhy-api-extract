package com.shy.admin.controller;

import com.shy.common.annotation.LoginInfo;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.util.ResponseUtil;
import com.shy.db.service.TrainingStudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 学员管理接口。
 */
@RestController
@RequestMapping("/admin/training/student")
@Tag(name = "学员管理")
public class AdminTrainingStudentController {

    @Resource
    private TrainingStudentService trainingStudentService;

    @GetMapping("/list")
    @Operation(summary = "学员列表")
    public Object list(@RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "10") Integer limit,
                       String keyword,
                       @LoginInfo XhyPrincipal principal) {
        // 学员数据按登录主体所属协会隔离。
        return ResponseUtil.ok(trainingStudentService.getStudentList(principal.getShId(), page, limit, keyword));
    }

    @GetMapping("/profile")
    @Operation(summary = "学员详情页头")
    public Object profile(@RequestParam Long userId,
                          @LoginInfo XhyPrincipal principal) {
        return ResponseUtil.ok(trainingStudentService.getStudentProfile(principal.getShId(), userId));
    }

    @GetMapping("/trainingRecords")
    @Operation(summary = "学员培训记录")
    public Object trainingRecords(@RequestParam Long userId,
                                  @LoginInfo XhyPrincipal principal) {
        return ResponseUtil.ok(trainingStudentService.getTrainingRecords(principal.getShId(), userId));
    }

    @GetMapping("/courseProgress")
    @Operation(summary = "学员课程进度")
    public Object courseProgress(@RequestParam Long userId,
                                 @RequestParam Long courseId,
                                 @LoginInfo XhyPrincipal principal) {
        return ResponseUtil.ok(trainingStudentService.getCourseProgress(principal.getShId(), userId, courseId));
    }

    @GetMapping("/examRecords")
    @Operation(summary = "学员考试记录")
    public Object examRecords(@RequestParam Long userId,
                              @LoginInfo XhyPrincipal principal) {
        return ResponseUtil.ok(trainingStudentService.getExamRecords(principal.getShId(), userId));
    }
}
