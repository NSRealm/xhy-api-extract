package com.shy.superAdmin.controller;

import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.XhyMinaPage;
import com.shy.db.entity.XhyRoute;
import com.shy.db.entity.XhyRoutePackage;
import com.shy.common.util.Valid;
import com.shy.db.service.ChamberRoutingService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/6/28
 */
@RestController
@RequestMapping("/superAdmin/routing")
@Tag(name= "动态路由api")
public class SuperChamberRoutingController {

    @Autowired
    private ChamberRoutingService chamberRoutingService;

    @GetMapping("list")
    @Operation(summary = "系统路由列表")
    public Object list(@RequestParam String name,
                        @RequestParam(defaultValue = "1") Integer routeType,
                       @RequestParam Integer page, @RequestParam Integer size,
                       Integer productId) {
        Map<String, Object> routerList = chamberRoutingService.getRouterList(name, productId, routeType, page, size);
        return ResponseUtil.ok(routerList);
    }

    @PostMapping("update")
    @Operation(summary = "编辑/删除路由")
    public Object update(XhyRoute routing) {
        chamberRoutingService.update(routing);
        return ResponseUtil.ok();
    }

    @PostMapping("create")
    @Operation(summary = "创建路由")
    public Object create(XhyRoute routing) {
        chamberRoutingService.create(routing);
        return ResponseUtil.ok();
    }

    @PostMapping("createPackage")
    @Operation(summary = "新增插件包")
    public Object createPackage(@RequestParam String pluginName,@RequestParam List<Integer> routeIds){
        chamberRoutingService.createPackage(pluginName, routeIds);
        return ResponseUtil.ok();
    }

    @PostMapping("updatePackage")
    @Operation(summary = "编辑插件包")
    public Object updatePackage(@RequestParam Integer id, @RequestParam String pluginName, @RequestParam List<Integer> routeIds) {
        chamberRoutingService.updatePackage(id, pluginName, routeIds);
        return ResponseUtil.ok();
    }

    @PostMapping("deletePackage")
    @Operation(summary = "删除插件包")
    public Object deletePackage(@RequestParam Integer id){
        chamberRoutingService.deletePackage(id);
        return ResponseUtil.ok();
    }

    @GetMapping("packageList")
    @Operation(summary = "插件包列表")
    public Object packageList(){
        List<XhyRoutePackage> packageList = chamberRoutingService.getPackageList();
        return ResponseUtil.ok(packageList);
    }

    @GetMapping("minaPages")
    public Object minaPages(String pageName){
        List<XhyMinaPage> minaPages = chamberRoutingService.getMinaPages(pageName);
        return ResponseUtil.ok(minaPages);
    }

    @PostMapping("createMinaPage")
    public Object createMinaPage(@RequestBody @Validated(Valid.Create.class) XhyMinaPage minaPage){
        chamberRoutingService.createMinaPage(minaPage);
        return ResponseUtil.ok();
    }

    @PostMapping("updateMinaPage")
    public Object updateMinaPage(@RequestBody @Validated(Valid.Update.class) XhyMinaPage minaPage){
        chamberRoutingService.updateMinaPage(minaPage);
        return ResponseUtil.ok();
    }
}
