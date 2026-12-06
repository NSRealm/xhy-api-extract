package com.shy.pcWeb.controller;

import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.XhyListColumnConfig;
import com.shy.db.service.ListColumnConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author PC
 */
@RestController
@RequestMapping("/pcWeb/listColumnConfig")
@Tag(name = "列表字段配置管理")
public class PcListColumnConfigController {

    @Autowired
    private ListColumnConfigService listColumnConfigService;

    /**
     * 获取官网会员列表的列配置
     */
    @GetMapping("getListColumns")
    @Operation(summary = "获取列表的列配置")
    public Object getMemberListColumns(@RequestParam Integer shId, @RequestParam(defaultValue = "0") Long subjectId
            , @RequestParam Integer listType, @RequestParam(defaultValue = "0") Integer subType,
                                       @RequestParam(required = false) Integer signUpType) {
        List<XhyListColumnConfig> result = listColumnConfigService.getListColumns(shId, subType, listType, subjectId, signUpType);
        return ResponseUtil.ok(result);
    }

}
