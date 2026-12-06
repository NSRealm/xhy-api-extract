package com.shy.pcWeb.controller;

import com.shy.common.util.ResponseUtil;
import com.shy.common.vo.AbstractSubject;
import com.shy.db.service.DataSourceService;
import com.shy.pcWeb.config.anno.DomainMapping;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/pcWeb/dataSource")
public class PcDataSourceController {

    private final DataSourceService dataSourceService;

    public PcDataSourceController(DataSourceService dataSourceService) {
        this.dataSourceService = dataSourceService;
    }

    @GetMapping("/getDataList")
    @Operation(summary="获取数据列表")
    public Object getDataListByDataSourceType( @DomainMapping Integer shId,
                                               @RequestParam Integer dataSourceType,
                                               @RequestParam String keyword, Long dataSourceId) {
        List<AbstractSubject> list = dataSourceService.getDataListByDataSourceType(shId, dataSourceType, keyword);
        return ResponseUtil.ok(list);
    }

    @GetMapping("/getDataById")
    @Operation(summary = "根据id获取数据名称")
    public Object getDataById(@RequestParam Integer shId, @RequestParam Integer dataSourceType, @RequestParam Long subjectId) {
        String title = dataSourceService.getDataById(shId, dataSourceType, subjectId);
        return ResponseUtil.ok(title);
    }

}
