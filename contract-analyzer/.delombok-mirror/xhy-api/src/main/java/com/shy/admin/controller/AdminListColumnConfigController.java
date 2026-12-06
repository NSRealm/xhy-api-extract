package com.shy.admin.controller;

import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.XhyListColumnConfig;
import com.shy.db.service.ListColumnConfigService;
import com.shy.db.vo.ListColumnConfigVo;
import com.shy.db.vo.ListColumnSearchFieldsDto;
import com.shy.common.vo.SearchFieldVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author PC
 */
@RestController
@RequestMapping("/admin/listColumnConfig")
@Tag(name = "列表字段配置管理")
public class AdminListColumnConfigController {

    @Autowired
    private ListColumnConfigService listColumnConfigService;

    /**
     * 获取某个协会会员列表的列配置
     */
    @GetMapping("getListColumns")
    @Operation(summary = "获取列表的列配置")
    public Object getMemberListColumns(@RequestShId Integer shId, @RequestParam(defaultValue = "0") Long subjectId
            , @RequestParam(defaultValue = "1") Integer listType, @RequestParam(defaultValue = "0") Integer subType,
                                       @RequestParam(required = false) Integer signUpType) {
        List<XhyListColumnConfig> result = listColumnConfigService.getListColumns(shId, subType, listType, subjectId, signUpType);
        return ResponseUtil.ok(result);
    }

    /**
     * 修改某个协会活动报名列表的列配置
     */
    @PostMapping("updateListColumns")
    @Operation(summary = "修改列表的列配置")
    public Object updateActivitySignUpListColumns(@Validated @RequestBody ListColumnConfigVo listColumnConfigVo,
                                                   @RequestShId Integer shId) {
        // 租户以登录令牌为准，请求体 shId 仅保留字段兼容，不参与校验
        listColumnConfigVo.setShId(shId);
        listColumnConfigService.updateListColumnConfigs(listColumnConfigVo);
        return ResponseUtil.ok();
    }

    @PostMapping("searchAbleFields")
    @Operation(summary = "获取可搜索的字段")
    public Object searchAbleFields(@RequestBody ListColumnSearchFieldsDto fieldsDto, @RequestShId Integer shId) {
        fieldsDto.setShId(shId);
        List<SearchFieldVo> searchFieldVos = listColumnConfigService.searchAbleFields(fieldsDto);
        return ResponseUtil.ok(searchFieldVos);
    }

}
