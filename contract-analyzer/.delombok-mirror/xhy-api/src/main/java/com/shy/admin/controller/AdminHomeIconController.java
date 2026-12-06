package com.shy.admin.controller;


import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.Valid;
import com.shy.db.dto.HomeIconDto;
import com.shy.db.entity.XhyHomeIcon;
import com.shy.db.entity.ZpMinaBox;
import com.shy.db.entity.ZpMinaBoxCategory;
import com.shy.db.service.ActivityService;
import com.shy.db.service.HomeIconService;
import com.shy.db.service.MinaBoxService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;


/**
 * @author XQKJ_006
 */
@RestController
@RequestMapping("/admin/homeIcon")
@Tag(name = "首页工具栏管理")
public class AdminHomeIconController {

    @Resource
    private HomeIconService homeIconService;
    @Autowired
    private ActivityService activityService;
    @Autowired
    private MinaBoxService minaBoxService;

    /**
     * 工具栏列表
     *
     * @param shId     商协会id
     * @param location icon位置  1首页 2我的页面 3活动工具栏 4 名片工具栏 5 首页自定义模块 6 官网后台 7 专家门户
     *                 8 活动模板工具栏，其余值为对应盒子的id
     * @return
     */
    @GetMapping("/list")
    @Operation(summary = "工具栏列表")
    public Object getList(@RequestShId Integer shId, @RequestParam(defaultValue = "1") Integer location,
                           @RequestParam(required = false) Long subjectId) {
        List<XhyHomeIcon> list = homeIconService.getList(shId, location, subjectId);
        return ResponseUtil.ok(list);
    }

    /**
     * 收纳盒列表
     * location  1首页  2我的页面
     *
     * @return
     */
    @GetMapping("storageList")
    @Operation(summary = "收纳盒列表")
    public Object storageList(@RequestShId Integer shId, Integer location,
                               @RequestParam(required = false) Long subjectId) {
        List<XhyHomeIcon> storageList = homeIconService.getStorageList(shId, location, subjectId);
        return ResponseUtil.ok(storageList);
    }

    @GetMapping("activityList")
    @Operation(summary = "活动标题列表，无分页")
    public Object activityList(@RequestShId Integer shId) {
        return ResponseUtil.ok(activityService.getTitles(shId));
    }

    @PostMapping("/create")
    @Operation(summary = "创建工具栏")
    public Object create(@RequestBody HomeIconDto homeIcon) {
        homeIconService.create(homeIcon);
        return ResponseUtil.ok();
    }

    @PostMapping("/update")
    @Operation(summary = "更新工具栏")
    public Object update(@RequestBody HomeIconDto homeIcon) {
        if (homeIcon.getId() == null) {
            return ResponseUtil.badArgument();
        }
        homeIconService.update(homeIcon, homeIcon.getShId());
        return ResponseUtil.ok();
    }

    @GetMapping("getBindingCategorySn")
    @Operation(summary = "获取收纳盒绑定的栏目")
    public Object getBindingCategorySn(@RequestParam Integer boxId, @RequestShId Integer shId){
        Integer bindingCategory = homeIconService.getBindingCategory(boxId, shId);
        return ResponseUtil.ok(bindingCategory);
    }

    @PostMapping("bindingCategorySn")
    @Operation(summary = "收纳盒绑定栏目")
    public Object bindingCategorySn(@RequestParam Integer boxId,@RequestParam Integer categorySn,@RequestShId Integer shId){
        homeIconService.bindingCategorySn(boxId, categorySn, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("delete")
    @Operation(summary = "删除工具栏")
    public Object delete(@RequestParam Integer id, @RequestShId Integer shId) {
        homeIconService.delete(id, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("move")
    @Operation(summary = "工具栏上下移")
    public Object move(@RequestParam Integer id, @RequestParam(defaultValue = "1") Integer sortOrder, @RequestShId Integer shId) {
        homeIconService.move(id, sortOrder, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("reset")
    @Operation(summary = "重置图标")
    public Object reset(@RequestParam String typeName, @RequestParam Integer id, @RequestShId Integer shId) {
        String img = homeIconService.resetImg(typeName, id, shId);
        return ResponseUtil.ok(img);
    }

    @PostMapping("box/create")
    @Operation(summary = "创建收纳盒")
    public Object createMinaBox(@RequestBody @Validated ZpMinaBox box) {
        minaBoxService.createBox(box);
        return ResponseUtil.ok();
    }

    @PostMapping("boxCategory/create")
    @Operation(summary = "创建收纳盒分类")
    public Object createMinaBox(@RequestBody @Validated(Valid.Create.class) ZpMinaBoxCategory category) {
        minaBoxService.createBoxCategory(category);
        return ResponseUtil.ok();
    }

    @PostMapping("boxCategory/update")
    @Operation(summary = "更新收纳盒分类")
    public Object updateMinaBox(@RequestBody @Validated(Valid.Update.class) ZpMinaBoxCategory category) {
        minaBoxService.updateBoxCategory(category, category.getShId());
        return ResponseUtil.ok();
    }

    @GetMapping("boxCategory/list")
    @Operation(summary = "收纳盒分类列表")
    public Object boxList(@RequestShId Integer shId) {
        List<ZpMinaBoxCategory> list = minaBoxService.getCategoryList(shId);
        return ResponseUtil.ok(list);
    }

    @PostMapping("box/update")
    @Operation(summary = "更新收纳盒")
    public Object update(@RequestBody @Validated(Valid.Update.class) ZpMinaBox box) {
        minaBoxService.updateBox(box, box.getShId());
        return ResponseUtil.ok();
    }

    @GetMapping("box/list")
    @Operation(summary = "收纳盒列表")
    public Object boxList(@RequestShId Integer shId, @RequestParam Integer iconId, Integer categoryId) {
        List<ZpMinaBox> list = minaBoxService.getList(shId, iconId, null, categoryId);
        return ResponseUtil.ok(list);
    }

    @PostMapping("box/delete")
    @Operation(summary = "删除收纳盒")
    public Object deleteBox(@RequestParam Integer boxId, @RequestShId Integer shId) {
        minaBoxService.delete(boxId, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("box/move")
    @Operation(summary = "收纳盒上下移")
    public Object moveBox(@RequestParam Integer boxId, @RequestParam Integer upDown, @RequestShId Integer shId) {
        minaBoxService.move(boxId, upDown, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("box/online")
    @Operation(summary = "收纳盒上下线")
    public Object moveBox(@RequestParam Integer boxId, @RequestParam Boolean online, @RequestShId Integer shId) {
        ZpMinaBox box = new ZpMinaBox();
        box.setId(boxId);
        box.setShId(shId);
        box.setOnline(online);
        minaBoxService.updateBox(box, shId);
        return ResponseUtil.ok();
    }

}
