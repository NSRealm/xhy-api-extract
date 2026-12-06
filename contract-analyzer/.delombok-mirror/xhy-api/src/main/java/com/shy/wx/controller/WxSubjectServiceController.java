package com.shy.wx.controller;

import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.XhySubjectService;
import com.shy.db.service.XhySubjectServiceService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("${minaCp.name}/wx/subjectService")
@Tag(name= "主体绑定的服务窗口")
public class WxSubjectServiceController {

    private final XhySubjectServiceService subjectServiceService;

    public WxSubjectServiceController(XhySubjectServiceService subjectServiceService) {
        this.subjectServiceService = subjectServiceService;
    }

    @GetMapping("/getSubjectServiceByType")
    @Operation(summary="根据商会id和主体类型查询绑定的服务窗口id")
    public Object getSubjectServiceByType( @RequestParam Integer shId,
                                           @RequestParam(defaultValue = "1") Integer type) {
        XhySubjectService subjectService = subjectServiceService.getSubjectServiceByType(shId, type);
        return ResponseUtil.ok(subjectService);
    }
}
