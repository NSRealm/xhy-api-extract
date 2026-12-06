package com.shy.admin.controller;

import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import com.shy.common.vo.AbstractSubject;
import com.shy.common.vo.DataSourceOptionVo;
import com.shy.db.service.DataSourceService;
import io.swagger.v3.oas.annotations.Operation;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/admin/dataSource")
public class AdminDataSourceController {

    private final DataSourceService dataSourceService;

    public AdminDataSourceController(DataSourceService dataSourceService) {
        this.dataSourceService = dataSourceService;
    }

    @GetMapping("/getDataSourceOptions")
    @Operation(summary="获取数据源类型选项")
    public Object getDataSourceOptions() {
        List<DataSourceOptionVo> list = dataSourceService.getDataSourceOptions();
        return ResponseUtil.ok(list);
    }

    @GetMapping("/getDataList")
    @Operation(summary="获取数据列表")
    public Object getDataListByDataSourceType( @RequestShId Integer shId,
                                               @RequestParam Integer dataSourceType,
                                               @RequestParam String keyword) {
        List<AbstractSubject> list = dataSourceService.getDataListByDataSourceType(shId, dataSourceType, keyword);
        return ResponseUtil.ok(list);
    }

    @GetMapping("/getDataById")
    @Operation(summary = "根据id获取数据名称")
    public Object getDataById(@RequestShId Integer shId, @RequestParam Integer dataSourceType, @RequestParam Long subjectId) {
        String title = dataSourceService.getDataById(shId, dataSourceType, subjectId);
        return ResponseUtil.ok(title);
    }

}
