package com.shy.wx.controller;

import com.shy.common.enums.Constants;
import com.shy.common.util.RedisUtil;
import com.shy.common.util.ResponseUtil;
import com.shy.common.vo.AbstractSubject;
import com.shy.db.service.DataSourceService;
import io.swagger.v3.oas.annotations.Operation;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/${minaCp.name}/wx/dataSource")
public class WxDataSourceController {

    @Autowired
    private DataSourceService dataSourceService;
    @Autowired
    private RedisUtil redisUtil;

    @GetMapping("/getDataList")
    @Operation(summary="获取数据列表")
    public Object getDataListByDataSourceType( @RequestParam Integer shId,
                                               @RequestParam Integer dataSourceType,
                                               @RequestParam String keyword) {
        List<AbstractSubject> list = dataSourceService.getDataListByDataSourceType(shId, dataSourceType, keyword);
        return ResponseUtil.ok(list);
    }

    @GetMapping("/getDataById")
    @Operation(summary = "根据id获取数据名称")
    public Object getDataById(@RequestParam Integer shId, @RequestParam Integer dataSourceType, @RequestParam Long subjectId) {
        String title = dataSourceService.getDataById(shId, dataSourceType, subjectId);
        return ResponseUtil.ok(title);
    }

    @GetMapping("/cdnDomain")
    @Operation(summary="获取可用的cdn域名")
    public Object cdnDomain() {
        return ResponseUtil.ok(redisUtil.get(Constants.CDN_DOMAIN));
    }

}
