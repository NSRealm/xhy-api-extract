package com.shy.admin.controller;

import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.XhySubjectService;
import com.shy.db.service.XhySubjectServiceService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/subjectService")
@Tag(name= "主体绑定的服务窗口")
public class AdminSubjectServiceController {

    private final XhySubjectServiceService subjectServiceService;

    public AdminSubjectServiceController(XhySubjectServiceService subjectServiceService) {
        this.subjectServiceService = subjectServiceService;
    }

    @GetMapping("/getServiceIdByType")
    @Operation(summary="根据协会id和主体类型查询绑定的服务窗口id")
    public Object getServiceIdByType( @RequestShId Integer shId,
                                      @RequestParam(defaultValue = "1") Integer type) {
        XhySubjectService subjectService = subjectServiceService.getSubjectServiceByType(shId, type);
        return ResponseUtil.ok(subjectService == null ? null : subjectService.getServiceId());
    }

    @PostMapping("/updateSubjectService")
    @Operation(summary="添加或更新某个协会的某个主体绑定的服务窗口")
    public Object addOrUpdateSubjectService( @RequestShId Integer shId,
                                             @RequestParam(defaultValue = "1") Integer type,
                                             @RequestParam Integer serviceId) {
        subjectServiceService.addOrUpdateSubjectService(shId, type, serviceId);
        return ResponseUtil.ok();
    }
}
