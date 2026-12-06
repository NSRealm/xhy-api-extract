package com.shy.minaAdmin.controller;

import com.shy.common.util.ResponseUtil;
import com.shy.db.dto.ChamberSetting;
import com.shy.db.service.ChamberConfigService;
import com.shy.db.service.ChamberService;
import com.shy.db.vo.ChamberInfo;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;

import io.swagger.v3.oas.annotations.Operation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/7
 */
@RestController
@RequestMapping("minaAdmin/chamber")
@Tag(name= "商会api")
public class MinaChamberController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private ChamberService chamberService;
    @Autowired
    private ChamberConfigService chamberConfigService;

    @GetMapping("detail/{id}")
    @Operation(summary="商会详情")
    public Object getDetail(@PathVariable Integer id) {
        ChamberInfo chamber = chamberService.getDetail(id);
        return ResponseUtil.ok(chamber);
    }

    @GetMapping("chamberSetting")
    public Object applyDesc(@RequestParam Integer shId) {
        ChamberSetting chamberSetting = chamberConfigService.getChamberSettingAssemble(shId);
        return ResponseUtil.ok(chamberSetting);
    }
}
