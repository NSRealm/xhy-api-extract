package com.declare.controller;

import com.declare.service.ProjectDeclarationService;
import com.shy.common.util.ResponseUtil;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("pcWeb/declaration")
@Tag(name= "项目申报官网端api")
public class PcProjectDeclarationController {

    @Autowired
    private ProjectDeclarationService projectDeclarationService;

    @GetMapping("searchDeclare")
    @Operation(summary = "项目申报查询 type: 申报主体类型  1 单位 2 个人")
    public Object searchDeclare(@RequestParam Integer shId, @RequestParam String projectName, @RequestParam Integer type,
                                @RequestParam(defaultValue = "1") Integer page,
                                @RequestParam(defaultValue = "10") Integer size) {
        return ResponseUtil.ok(projectDeclarationService.searchDeclare(shId, projectName, type, page, size));
    }

}
