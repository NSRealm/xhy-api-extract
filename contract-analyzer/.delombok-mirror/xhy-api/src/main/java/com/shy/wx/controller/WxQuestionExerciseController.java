package com.shy.wx.controller;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.RequestUser;
import com.shy.common.mybatis.annotation.ApiDeprecated;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.TkQuestionnaireQuestions;
import com.shy.db.entity.XhyExercise;
import com.shy.db.entity.XhyExerciseWrongQuestion;
import com.shy.db.entity.XhyQuestionExercise;
import com.shy.db.entity.ZpExamination;
import com.shy.db.service.ExaminationService;
import com.shy.db.service.ExerciseService;
import com.shy.db.service.QuestionnaireService;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author zhaoli
 */
@RestController
@RequestMapping("${minaCp.name}/wx/questionExercise")
@Tag(name = "刷题api")
public class WxQuestionExerciseController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(WxQuestionExerciseController.class);
    @Resource
    private ExerciseService exerciseService;
    @Resource
    private ExaminationService examinationService;
    @Resource
    private QuestionnaireService questionnaireService;

    @GetMapping("/recordInfo")
    @Operation(summary = "刷题记录详情")
    public Object recordInfo(@RequestUser Long userId, @RequestParam Long exerciseId, @RequestParam(required = false) Long paperId) {
        return ResponseUtil.ok(exerciseService.recordInfo(userId, exerciseId, paperId));
    }

    @GetMapping("/exerciseQuestions")
    @Operation(summary = "刷题题目", parameters = {@Parameter(name = "questionIds", description = "题目id，最多10个")})
    public Object exerciseQuestions(@RequestParam Integer shId, @RequestParam Long recordId, @RequestParam List<Integer> questionIds) {
        return ResponseUtil.ok(exerciseService.exerciseQuestions(shId, recordId, questionIds));
    }

    @PostMapping("/saveQuestion")
    @Operation(summary = "提交答案")
    @Idempotent
    public Object saveQuestion(@RequestBody @Validated XhyQuestionExercise exercise) {
        exerciseService.saveQuestion(exercise);
        return ResponseUtil.ok();
    }

    @PostMapping("endExercise")
    @Operation(summary = "结束刷题")
    public Object endExercise(@RequestParam Long recordId) {
        exerciseService.endExercise(recordId);
        return ResponseUtil.ok();
    }

    @GetMapping("/info")
    @Operation(summary = "查询刷题信息")
    @ApiDeprecated(version = "4.6")
    public Object info(@RequestParam Integer shId, @RequestParam Long examinationId, @RequestUser Long myUserId) {
        //1, 获取刷题配置
        ZpExamination examination = examinationService.getById(examinationId);
        if (examination == null || examination.getExerciseId() == -1) {
            throw new ValidateException("当前考试不支持刷题练习");
        }
        return ResponseUtil.ok(exerciseService.info(shId, examination.getExerciseId(), myUserId));
    }

    @GetMapping("/questions")
    @Operation(summary = "考试刷题题目")
    @ApiDeprecated(version = "4.6")
    public Object questions(@RequestParam Integer shId, @RequestParam Long examinationId, @RequestUser Long myUserId, @RequestParam List<Integer> questionIds) {
        //1, 获取刷题配置
        ZpExamination examination = examinationService.getById(examinationId);
        if (examination == null || examination.getExerciseId() == -1) {
            throw new ValidateException("当前考试不支持刷题练习");
        }
        return ResponseUtil.ok(exerciseService.findQuestions(shId, examination.getExerciseId(), myUserId, questionIds));
    }

    @PostMapping("/saveExercise")
    @Operation(summary = "提交练习答案")
    @ApiDeprecated(version = "4.6")
    @Idempotent
    public Object saveExercise(@RequestBody XhyQuestionExercise exercise) {
        //1, 获取刷题配置
        ZpExamination examination = examinationService.getById(exercise.getExaminationId());
        if (examination == null || examination.getExerciseId() == -1) {
            throw new ValidateException("当前考试不支持刷题练习");
        }
        exercise.setExerciseId(examination.getExerciseId());
        exerciseService.saveExerciseQuestion(exercise);
        return ResponseUtil.ok();
    }

    @GetMapping("/wrongQuestions")
    @Operation(summary = "错题集列表")
    public Object wrongQuestions(@RequestUser Long userId, @RequestParam Long examinationId, @RequestParam Integer shId) {
        List<XhyExerciseWrongQuestion> wrongList = exerciseService.getWrongQuestions(userId, examinationId);
        if (wrongList.isEmpty()) {
            return ResponseUtil.ok(Collections.emptyList());
        }
        // 批量查询题目详情
        List<Integer> questionIds = wrongList.stream().map(XhyExerciseWrongQuestion::getQuestionId).distinct().collect(Collectors.toList());
        List<TkQuestionnaireQuestions> questions = questionnaireService.getQuestionList(shId, questionIds, true);
        Map<Integer, TkQuestionnaireQuestions> questionMap = (questions == null || questions.isEmpty()) ? Collections.emptyMap() : questions.stream().collect(Collectors.toMap(TkQuestionnaireQuestions::getId, q -> q, (a, b) -> a));
        // 按刷题题库顺序 + 题目 sort_order 排列，与刷题页题目顺序一致
        Map<Integer, Integer> questionnaireOrder = getQuestionnaireOrder(examinationId);
        wrongList.sort(Comparator.comparingInt((XhyExerciseWrongQuestion w) -> questionnaireIndex(questionMap.get(w.getQuestionId()), questionnaireOrder)).thenComparingInt(w -> questionSort(questionMap.get(w.getQuestionId()))).thenComparingInt(w -> w.getQuestionId() == null ? Integer.MAX_VALUE : w.getQuestionId()));
        List<Map<String, Object>> result = new ArrayList<>(wrongList.size());
        for (XhyExerciseWrongQuestion wrong : wrongList) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", wrong.getId());
            item.put("questionId", wrong.getQuestionId());
            TkQuestionnaireQuestions question = questionMap.get(wrong.getQuestionId());
            if (question != null) {
                item.put("questionTitle", question.getQuestionTitle());
                item.put("questionType", question.getQuestionType());
                item.put("options", question.getList());
                item.put("analysis", question.getAnalysis());
                item.put("correctOptions", question.getCorrectOptions());
                item.put("questionContent", question.getQuestionContent());
                item.put("thumbImg", question.getThumbImg());
            }
            result.add(item);
        }
        return ResponseUtil.ok(result);
    }

    @PostMapping("/deleteWrongQuestion")
    @Operation(summary = "删除单条错题")
    public Object deleteWrongQuestion(@RequestUser Long userId, @RequestParam Long wrongQuestionId) {
        AssertUtils.error(wrongQuestionId == null, "错题ID不能为空！");
        exerciseService.deleteWrongQuestion(wrongQuestionId, userId);
        return ResponseUtil.ok();
    }

    /**
     * 刷题配置中题库的先后顺序，用于错题集排序
     */
    private Map<Integer, Integer> getQuestionnaireOrder(Long examinationId) {
        ZpExamination examination = examinationService.getById(examinationId);
        if (examination == null || examination.getExerciseId() == null || examination.getExerciseId() <= 0) {
            return Collections.emptyMap();
        }
        XhyExercise exercise = exerciseService.getExercise(examination.getExerciseId());
        if (exercise == null || exercise.getQuestionnaireIds() == null || exercise.getQuestionnaireIds().isEmpty()) {
            return Collections.emptyMap();
        }
        String[] ids = exercise.getQuestionnaireIds().split(",");
        Map<Integer, Integer> order = new HashMap<>(ids.length);
        for (int i = 0; i < ids.length; i++) {
            String id = ids[i].trim();
            if (id.isEmpty()) {
                continue;
            }
            order.put(Integer.parseInt(id), i);
        }
        return order;
    }

    private int questionnaireIndex(TkQuestionnaireQuestions question, Map<Integer, Integer> questionnaireOrder) {
        if (question == null || question.getQuestionnaireId() == null) {
            return Integer.MAX_VALUE;
        }
        return questionnaireOrder.getOrDefault(question.getQuestionnaireId(), Integer.MAX_VALUE);
    }

    private int questionSort(TkQuestionnaireQuestions question) {
        if (question == null || question.getSortOrder() == null) {
            return Integer.MAX_VALUE;
        }
        return question.getSortOrder();
    }
}
