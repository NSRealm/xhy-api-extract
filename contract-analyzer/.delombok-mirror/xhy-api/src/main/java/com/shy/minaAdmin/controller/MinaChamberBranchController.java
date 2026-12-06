package com.shy.minaAdmin.controller;

import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.TkChamberBranch;
import com.shy.db.service.ChamberBranchService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/7
 */
@RestController
@RequestMapping("minaAdmin/chamberBranch")
@Tag(name= "分会api")
public class MinaChamberBranchController {

    @Autowired
    private ChamberBranchService chamberBranchService;

    @GetMapping("list")
    @Operation(summary="获取分会列表")
    public Object list(@RequestParam Integer shId, Integer branchType) {
        Map<String, Object> map = chamberBranchService.getList(shId, branchType, null, null);
        return ResponseUtil.ok(map);
    }

    @GetMapping("detail")
    @Operation(summary="分支机构详情")
    public Object detail(@RequestParam Integer branchId) {
        TkChamberBranch branch = chamberBranchService.getById(branchId);
        return ResponseUtil.ok(branch);
    }
}
