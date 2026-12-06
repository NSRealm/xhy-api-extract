package com.shy.admin.controller;

import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import com.shy.db.dto.MmsRouteDto;
import com.shy.db.dto.MmsRouteListVo;
import com.shy.db.service.ChamberMmsRouteService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/mmsRoute")
@Tag(name= "mms路由api")
public class AdminMmsRouteController {

    private final ChamberMmsRouteService mmsRouteService;

    public AdminMmsRouteController(ChamberMmsRouteService mmsRouteService) {
        this.mmsRouteService = mmsRouteService;
    }

    @GetMapping("/getMmsRouteList")
    @Operation(summary="mms路由列表")
    public Object getMmsRouteList(@RequestShId Integer shId) {
        List<MmsRouteDto> mmsRouteList = mmsRouteService.getMmsRouteList(shId);
        return ResponseUtil.ok(mmsRouteList);
    }

    @PostMapping("/updateMmsRouteList")
    @Operation(summary="更新mms路由列表")
    public Object updateMmsRouteList(@Validated @RequestBody MmsRouteListVo mmsRouteListVo,
                                     @RequestShId Integer shId) {
        // 路由归属只取登录令牌
        mmsRouteListVo.setShId(shId);
        mmsRouteService.updateMmsRouteList(shId, mmsRouteListVo.getMmsRouteList());
        return ResponseUtil.ok();
    }

}
