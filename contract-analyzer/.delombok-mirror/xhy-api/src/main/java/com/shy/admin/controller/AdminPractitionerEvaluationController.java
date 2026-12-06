package com.shy.admin.controller;

import com.shy.common.util.ResponseUtil;
import com.shy.common.annotation.RequestShId;
import com.shy.db.entity.XhyPractitionerEvaluationRecord;
import com.shy.db.service.PractitionerEvaluationService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;

import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("admin/practitionerEvaluation")
@Tag(name= "从业人员评价api")
public class AdminPractitionerEvaluationController {

    private final PractitionerEvaluationService practitionerEvaluationService;

    public AdminPractitionerEvaluationController(PractitionerEvaluationService practitionerEvaluationService) {
        this.practitionerEvaluationService = practitionerEvaluationService;
    }

    @GetMapping("getEvaluationRecordList")
    @Operation(summary="获取从业人员评价记录列表")
    public Object getEvaluationRecordList( @RequestShId Integer shId,
                                           @RequestParam Long practitionerId,
                                           @RequestParam(defaultValue = "1") Integer page,
                                           @RequestParam(defaultValue = "10") Integer size) {
        Map<String, Object> result = practitionerEvaluationService.getEvaluationRecordList(shId, practitionerId, page, size);
        return ResponseUtil.ok(result);
    }

    @GetMapping("getEvaluationRecordDetail")
    @Operation(summary="获取评价记录的详情")
    public Object getEvaluationRecordDetail( @RequestParam Long recordId, @RequestShId Integer shId) {
        XhyPractitionerEvaluationRecord recordDetail = practitionerEvaluationService.getEvaluationRecordDetail(recordId, shId);
        return ResponseUtil.ok(recordDetail);
    }

    @PostMapping("removeEvaluationRecord")
    @Operation(summary="删除评价记录")
    public Object removeEvaluationRecord( @RequestParam Long recordId, @RequestShId Integer shId) {
        practitionerEvaluationService.removeEvaluationRecord(recordId, shId);
        return ResponseUtil.ok();
    }
}
