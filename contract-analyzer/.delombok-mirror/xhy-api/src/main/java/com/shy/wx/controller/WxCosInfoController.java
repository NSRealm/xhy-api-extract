package com.shy.wx.controller;

import com.shy.common.annotation.Idempotent;
import com.shy.common.util.ResponseUtil;
import com.shy.db.dto.CosInfoDto;
import com.shy.db.service.CosInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/${minaCp.name}/wx/CosInfo")
public class WxCosInfoController {

    @Autowired
    private CosInfoService cosInfoService;

    @PostMapping("/insertCosInfo")
    @Idempotent(uniqSufIdx = {0})
    public Object insertCosInfo(@RequestBody @Valid CosInfoDto dto) {
        cosInfoService.insertCosInfo(dto);
        return ResponseUtil.ok();
    }

    @GetMapping("/getFileName")
    public Object getFileName(@RequestParam @Valid String url) {
        String fileName = cosInfoService.getFileName(url);
        return ResponseUtil.ok(fileName);
    }
}
