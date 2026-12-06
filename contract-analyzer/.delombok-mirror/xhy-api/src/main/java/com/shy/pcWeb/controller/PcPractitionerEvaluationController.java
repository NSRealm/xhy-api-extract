package com.shy.pcWeb.controller;

import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.XhyPractitionerEvaluationRecord;
import com.shy.db.service.PractitionerEvaluationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("pcWeb/practitionerEvaluation")
@Tag(name= "从业人员评价api")
public class PcPractitionerEvaluationController {

    private final PractitionerEvaluationService practitionerEvaluationService;

    public PcPractitionerEvaluationController(PractitionerEvaluationService practitionerEvaluationService) {
        this.practitionerEvaluationService = practitionerEvaluationService;
    }

    @GetMapping("getEvaluationRecordList")
    @Operation(summary="获取从业人员评价记录列表")
    public Object getEvaluationRecordList( @RequestParam Integer shId,
                                           @RequestParam Long practitionerId,
                                           @RequestParam(defaultValue = "1") Integer page,
                                           @RequestParam(defaultValue = "10") Integer size) {
        Map<String, Object> result = practitionerEvaluationService.getEvaluationRecordList(shId, practitionerId, page, size);
        return ResponseUtil.ok(result);
    }

    @GetMapping("getEvaluationRecordDetail")
    @Operation(summary="获取评价记录的详情")
    public Object getEvaluationRecordDetail( @RequestParam Long recordId) {
        XhyPractitionerEvaluationRecord recordDetail = practitionerEvaluationService.getEvaluationRecordDetail(recordId);
        return ResponseUtil.ok(recordDetail);
    }

}
