package com.shy.mms.controller;

import com.shy.common.util.ResponseUtil;
import com.shy.db.service.ClassificationService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("mms/tag")
@Tag(name= "分类标签api-mms")
public class MmsTagController {

    private final ClassificationService classificationService;

    public MmsTagController(ClassificationService classificationService) {
        this.classificationService = classificationService;
    }

    @GetMapping("/list")
    @Operation(summary="根据type获取分类列表")
    public Object getList( @RequestParam Integer shId,
                           @RequestParam Integer type,
                           @RequestParam(defaultValue = "1") Integer page,
                           @RequestParam(defaultValue = "0") Integer limit) {
        Map<String, Object> map = classificationService.getListWithTotal(shId, type, page, limit);
        return ResponseUtil.ok(map);
    }

}
