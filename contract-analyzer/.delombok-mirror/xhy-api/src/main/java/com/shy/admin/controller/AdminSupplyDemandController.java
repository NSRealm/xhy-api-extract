package com.shy.admin.controller;

import cn.hutool.core.exceptions.ValidateException;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Maps;
import com.shy.common.annotation.AdminOperateLog;
import com.shy.common.annotation.OperateLogParam;
import com.shy.common.annotation.RequestShId;
import com.shy.common.enums.AdminOperateEnum;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.Valid;
import com.shy.db.entity.ZpSupplyDemand;
import com.shy.db.service.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/7/13
 */
@RestController
@RequestMapping("/admin/supplyDemand")
@Tag(name= "供求api")
public class AdminSupplyDemandController {

    @Autowired
    private SupplyDemandService supplyDemandService;
    @Autowired
    private MemberUserService MemberUserService;

    @GetMapping("/list")
    @Operation(summary="供求列表",parameters = {
            @Parameter(name = "userName", description = "搜索条件，用户名称，支持模糊"),
            @Parameter(name = "title", description = "搜索条件，供求title，支持模糊"),
    })
    public Object list(@RequestShId Integer shId, String keyWord, @RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "10") Integer size, Integer audit, Integer online, Integer type, Boolean expireStatus, Integer tagId) {

        List<ZpSupplyDemand> demands = supplyDemandService.findByShId(shId, keyWord, audit, online, type, expireStatus, tagId, page, size);
        //设置过期状态
        demands.forEach(e -> {
            if (e.getExpireTime() != null && e.getExpireTime().getTime() < System.currentTimeMillis()) {
                e.setIsExpire(true);
            }
        });

        int supplyCount = supplyDemandService.countByShIdAndType(shId, 1);
        int demandCount = supplyDemandService.countByShIdAndType(shId, 0);

        MemberUserService.disposeJobName(shId, demands);
        HashMap<Object, Object> vo = Maps.newHashMap();
        vo.put("total", PageInfo.of(demands).getTotal());
        vo.put("list", demands);
        vo.put("supplyCount", supplyCount);
        vo.put("demandCount", demandCount);

        return ResponseUtil.ok(vo);
    }

    @PostMapping("updateViewDisplay")
    @Operation(summary = "修改浏览显示")
    public Object updateViewDisplay(@RequestParam Long id, @RequestParam Integer viewDisplay, @RequestShId Integer shId) {
        if (viewDisplay < 0) {
            throw new ValidateException("浏览显示数不能小于0");
        }
        supplyDemandService.updateViewDisplay(id, viewDisplay, shId);
        return ResponseUtil.ok();
    }

    @GetMapping("detail/{id}")
    @Operation(summary="供求详情")
    public Object detail(@PathVariable("id") Long id, @RequestShId Integer shId) {
        ZpSupplyDemand supplyDemand = supplyDemandService.findById(id, shId);
        return ResponseUtil.ok(supplyDemand);
    }

    @PostMapping("update")
    @Operation(summary="编辑供求")
    public Object update(@Validated(Valid.Update.class) ZpSupplyDemand demand, @RequestShId Integer shId) {
        demand.setShId(shId);
        supplyDemandService.update(demand, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("create")
    @Operation(summary="创建供求")
    public Object create(@Validated(Valid.Create.class) ZpSupplyDemand dto, @RequestShId Integer shId) {
        dto.setShId(shId);
        supplyDemandService.insert(dto);
        return ResponseUtil.ok();
    }

    @PostMapping("online")
    @Operation(summary="上下线")
    public Object online(@RequestParam Long id, Boolean online, @RequestShId Integer shId) {
        supplyDemandService.online(id, online, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("onTop")
    @Operation(summary="置顶")
    public Object onTop(@RequestParam Long id, @RequestParam Boolean onTop, @RequestShId Integer shId) {
        supplyDemandService.onTop(id, onTop, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("audit")
    @Operation(summary="审核",parameters = {
            @Parameter(name = "id", description = "供求id"),
            @Parameter(name = "audit", description = "审核，通过true,拒绝false")
    })
    @AdminOperateLog(AdminOperateEnum.AUDIT_SUPPLY_DEMAND)
    public Object audit(@OperateLogParam Long id, Boolean audit, @RequestShId Integer shId) {
        supplyDemandService.audit(id, audit, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("delete")
    @Operation(summary="删除")
    public Object delete(@RequestParam Long id, @RequestShId Integer shId) {
        supplyDemandService.delete(id, shId);
        return ResponseUtil.ok();
    }


}
