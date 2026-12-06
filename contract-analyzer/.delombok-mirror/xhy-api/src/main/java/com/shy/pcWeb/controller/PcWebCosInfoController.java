package com.shy.pcWeb.controller;


import com.shy.common.util.ResponseUtil;
import com.shy.db.dto.CosInfoDto;
import com.shy.db.service.CosInfoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Map;

@RestController
@RequestMapping("/pcWeb/CosInfo")
@Tag(name = "COS操作相关")
public class PcWebCosInfoController {

    @Autowired
    private CosInfoService cosInfoService;

    @GetMapping("/getFileName")
    public Object getFileName(@RequestParam @Valid String url) {
        String fileName = cosInfoService.getFileName(url);
        return ResponseUtil.ok(fileName);
    }

}
