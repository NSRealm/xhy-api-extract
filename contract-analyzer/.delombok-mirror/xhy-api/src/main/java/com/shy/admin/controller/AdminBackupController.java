package com.shy.admin.controller;

import com.shy.common.entity.ApiResult;
import com.shy.common.dto.export.DataBackUpDto;
import com.shy.common.vo.DataBackUpNumRespVo;
import com.shy.db.service.DataBackupService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;

/**
 * 数据备份Controller
 * @author ：ZhaoYuhao
 * @date   ：2025/4/2 14:49
 */
@RestController
@RequestMapping("/admin/backup")
@Tag(name= "数据备份api")
public class AdminBackupController {

    @Autowired
    private DataBackupService dataBackupService;

    @Operation(summary = "全量数据备份")
    @PostMapping("/allBackUp")
    public ApiResult<String> allBackUp(@RequestBody @Validated DataBackUpDto reqVo, HttpServletRequest request){
        dataBackupService.addTask(reqVo, request);
        return ApiResult.ok();
    }

    @Operation(summary = "获取待导出的数据量")
    @PostMapping("/backUpDataNum")
    public ApiResult<DataBackUpNumRespVo> allBackUp(@RequestBody @Validated DataBackUpDto reqVo){
        return ApiResult.ok(dataBackupService.countBackUpDataNum(reqVo));
    }

}
