package com.shy.minaAdmin.controller;

import com.shy.common.annotation.LoginInfo;
import com.shy.common.annotation.NeedSecCheck;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.XhyPractitioner;
import com.shy.db.entity.ZpChamberResourceDemand;
import com.shy.db.entity.ZpChamberResourceSupply;
import com.shy.db.service.ChamberResourceService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/4/6
 */
@RestController
@RequestMapping("minaAdmin/chamberResource")
@Tag(name= "资源互助api")
public class MinaChamberResourceController {

    @Autowired
    private ChamberResourceService chamberResourceService;

    @GetMapping("list")
    @Operation(summary = "求助列表")
    public Object list(@RequestParam Integer shId, @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        List<ZpChamberResourceDemand> list = chamberResourceService.getList(shId, page, size);
        return ResponseUtil.ok(list);
    }

    @GetMapping("detail")
    @Operation(summary = "求助详情")
    public Object detail(@RequestParam Integer demandId, @RequestParam Integer shId) {
        ZpChamberResourceDemand demandDetail = chamberResourceService.getDemandDetail(demandId, shId);
        return ResponseUtil.ok(demandDetail);
    }

    @PostMapping("createDemand")
    @Operation(summary = "创建求助")
    @NeedSecCheck
    public Object createDemand(@Validated ZpChamberResourceDemand demand) {
        chamberResourceService.createDemand(demand);
        return ResponseUtil.ok();
    }

    @PostMapping("updateDemand")
    @Operation(summary = "编辑求助")
    @NeedSecCheck
    public Object updateDemand(@Validated ZpChamberResourceDemand demand) {
        chamberResourceService.updateDemand(demand);
        return ResponseUtil.ok();
    }

    @PostMapping("supplyHelp")
    @Operation(summary = "我来帮助")
    public Object supplyHelp(@RequestParam Integer demandId, @RequestParam Integer shId, @LoginInfo XhyPrincipal principal) {
        chamberResourceService.supplyHelp(demandId, shId, principal);
        return ResponseUtil.ok();
    }

    @GetMapping("supplyList")
    @Operation(summary = "帮助列表")
    public Object supplyList(@RequestParam Integer demandId, @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        List<ZpChamberResourceSupply> supplyList = chamberResourceService.getSupplyList(demandId, page, size);
        return ResponseUtil.ok(supplyList);
    }

    @PostMapping("closeDemand")
    @Operation(summary = "关闭求助")
    public Object closeDemand(@RequestParam Integer id, @RequestParam Integer shId) {
        chamberResourceService.closeDemand(id, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("acceptHelp")
    @Operation(summary = "接受帮助")
    public Object acceptHelp(@RequestParam Integer supplyId, @RequestParam Integer demandId, @RequestParam Boolean accept) {
        chamberResourceService.acceptHelp(supplyId, demandId, accept);
        return ResponseUtil.ok();
    }

}
