package com.shy.wx.controller;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.RequestUser;
import com.shy.common.mybatis.annotation.ApiDeprecated;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.XhyQuestionExercise;
import com.shy.db.entity.ZpExamination;
import com.shy.db.service.ExaminationService;
import com.shy.db.service.ExerciseService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import java.util.List;

/**
 * @author zhaoli
 */
@RestController
@RequestMapping("${minaCp.name}/wx/exercise")
@Tag(name = "练习api")
@ApiDeprecated(version = "4.6")
public class WxExerciseController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(WxExerciseController.class);
    @Resource
    private ExerciseService exerciseService;

    @GetMapping("/info")
    @Operation(summary = "查询练习信息")
    public Object info(@RequestParam Integer shId, @RequestParam Long exerciseId, @RequestUser Long myUserId) {
        return ResponseUtil.ok(exerciseService.info(shId, exerciseId, myUserId));
    }

    @GetMapping("/questions")
    @Operation(summary = "查询练习题目")
    @Idempotent
    public Object questions(@RequestParam Integer shId, @RequestParam Long exerciseId, @RequestUser Long myUserId, @RequestParam List<Integer> questionIds) {
        return ResponseUtil.ok(exerciseService.findQuestions(shId, exerciseId, myUserId, questionIds));
    }

    @PostMapping("/saveExercise")
    @Operation(summary = "提交练习答案")
    @Idempotent
    public Object saveExercise(@RequestBody XhyQuestionExercise exercise) {
        exerciseService.saveExerciseQuestion(exercise);
        return ResponseUtil.ok();
    }
}
