package com.shy.admin.controller;

import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.Valid;
import com.shy.common.vo.DailyAnswerQuestionStatVo;
import com.shy.common.vo.DailyAnswerRegionRankVo;
import com.shy.db.entity.ZpExamination;
import com.shy.db.entity.ZpExaminationSetting;
import com.shy.db.service.DailyAnswerService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author lxl
 */
@RestController
@RequestMapping("/admin/dailyAnswer")
@Tag(name = "每日答题api")
public class AdminDailyAnswerController {

    @Resource
    private DailyAnswerService dailyAnswerService;

    @GetMapping("list")
    @Operation(summary="每日答题列表")
    public Object list(@RequestShId Integer shId,@RequestParam Integer page,@RequestParam Integer size) {
        Map<String, Object> map = dailyAnswerService.getList(shId, page, size);
        return ResponseUtil.ok(map);
    }

    @GetMapping("detail")
    @Operation(summary="每日答题考试详情")
    public Object detail(@RequestParam Long examinationId, @RequestShId Integer shId) {
        ZpExamination examination = dailyAnswerService.getDetail(examinationId, shId);
        return ResponseUtil.ok(examination);
    }

    /**
     *创建每日答题考试
     */
    @PostMapping("createExamination")
    @Operation(summary="创建每日答题考试")
    public Object createExamination(@RequestShId Integer shId, @Validated(Valid.Create.class) @RequestBody ZpExamination examination) {
        dailyAnswerService.createExamination(examination, shId);
        return ResponseUtil.ok();
    }

    /**
     * 删除每日答题考试
     * @param examinationId 每日答题考试id
     */
    @PostMapping("deleteExamination")
    @Operation(summary="删除每日答题考试")
    public Object deleteExamination(@RequestParam Long examinationId, @RequestShId Integer shId) {
        dailyAnswerService.deleteExamination(examinationId, shId);
        return ResponseUtil.ok();
    }

    /**
     * 编辑每日答题考试
     */
    @PostMapping("updateExamination")
    @Operation(summary="编辑每日答题考试")
    public Object updateExamination(@RequestShId Integer shId, @Validated(Valid.Update.class) @RequestBody ZpExamination examination) {
        dailyAnswerService.updateExamination(examination, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("updatePublishStatus")
    @Operation(summary="上下线")
    public Object updatePublishStatus(@RequestParam Long examinationId,@RequestParam Boolean publishStatus, @RequestShId Integer shId) {
        dailyAnswerService.updatePublishStatus(examinationId, publishStatus, shId);
        return ResponseUtil.ok();
    }

    @GetMapping("getExaminationSetting")
    @Operation(summary="获取考试分数题型设置")
    public Object getExaminationSetting(@RequestParam(required = false) Long examinationId,@RequestParam List<Integer> questionnaireIds,
                                        @RequestShId Integer shId) {
        Map<Integer, ZpExaminationSetting> map = dailyAnswerService.getExaminationSetting(examinationId, questionnaireIds, 1, shId);
        return ResponseUtil.ok(map);
    }

    @GetMapping("userRank")
    @Operation(summary="个人排行")
    public Object userRank(@RequestParam Long examinationId, @RequestShId Integer shId, @RequestParam Integer page, @RequestParam Integer size) {
        Map<String, Object> map = dailyAnswerService.getUserRank(examinationId, shId, page, size);
        return ResponseUtil.ok(map);
    }

    @GetMapping("userAnswerRecord")
    @Operation(summary="个人答题记录")
    public Object userAnswerRecord(@RequestParam Long examinationId, @RequestParam Long userId, @RequestShId Integer shId,
                                   @RequestParam Integer page, @RequestParam Integer size) {
        Map<String, Object> map = dailyAnswerService.userAnswerRecord(userId, shId, examinationId, page, size);
        return ResponseUtil.ok(map);
    }

    @GetMapping("regionRank")
    @Operation(summary="地区排行")
    public Object regionRank(@RequestParam Long examinationId, @RequestShId Integer shId,
                             @RequestParam(required = false) Date startTime,
                             @RequestParam(required = false) Date endTime) {
        List<DailyAnswerRegionRankVo> regionRank = dailyAnswerService.regionRank(shId, examinationId, startTime, endTime, true);
        return ResponseUtil.ok(regionRank);
    }

    @GetMapping("exportUserRank")
    @Operation(summary = "导出个人排行")
    public Object exportUserRank(@RequestParam Long examinationId, @RequestShId Integer shId) {
        String path = dailyAnswerService.exportUserRank(examinationId, shId);
        return ResponseUtil.ok(path);
    }

    @GetMapping("exportRegionRank")
    @Operation(summary = "导出地区排行")
    public Object exportRegionRank(@RequestParam Long examinationId, @RequestShId Integer shId,
                                   @RequestParam(required = false) Date startTime,
                                   @RequestParam(required = false) Date endTime) {
        String path = dailyAnswerService.exportRegionRank(shId, examinationId, startTime, endTime);
        return ResponseUtil.ok(path);
    }

    @GetMapping("questionStat")
    @Operation(summary = "题目准确率统计")
    public Object questionStat(@RequestParam Long examinationId, @RequestShId Integer shId,
                               @RequestParam(required = false) Date startTime,
                               @RequestParam(required = false) Date endTime) {
        List<DailyAnswerQuestionStatVo> list = dailyAnswerService.questionStat(shId, examinationId, startTime, endTime);
        return ResponseUtil.ok(list);
    }

    @GetMapping("exportQuestionStat")
    @Operation(summary = "导出题目准确率统计")
    public Object exportQuestionStat(@RequestParam Long examinationId, @RequestShId Integer shId,
                                     @RequestParam(required = false) Date startTime,
                                     @RequestParam(required = false) Date endTime) {
        String path = dailyAnswerService.exportQuestionStat(shId, examinationId, startTime, endTime);
        return ResponseUtil.ok(path);
    }

    /**
     * 获取每日答题二维码
     */
    @GetMapping("getSignUpCode")
    @Operation(summary = "获取每日答题二维码")
    public Object getSignUpCode(@RequestShId Integer shId, @RequestParam Long examinationId) {
        return ResponseUtil.ok(dailyAnswerService.getSignUpCode(shId, examinationId));
    }
}
