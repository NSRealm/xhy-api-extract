package com.shy.mms.controller;

import com.shy.common.enums.ListColumnTypeEnum;
import com.shy.common.util.ResponseUtil;
import com.shy.common.vo.SearchFieldVo;
import com.shy.db.entity.XhyListColumnConfig;
import com.shy.db.service.ListColumnConfigService;
import com.shy.db.vo.ListColumnConfigVo;
import com.shy.db.vo.ListColumnSearchFieldsDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

/**
 * @author PC
 */
@RestController
@RequestMapping("/mms/listColumnConfig")
@Tag(name = "列表字段配置管理")
public class MmsListColumnConfigController {

    @Autowired
    private ListColumnConfigService listColumnConfigService;

    /**
     * 获取某个协会会员列表的列配置
     */
    @GetMapping("getListColumns")
    @Operation(summary = "获取列表的列配置")
    public Object getMemberListColumns(@RequestParam Integer shId, @RequestParam(defaultValue = "0") Long subjectId
            , @RequestParam(defaultValue = "1") Integer listType, @RequestParam(defaultValue = "0") Integer subType,
                                       @RequestParam(required = false) Integer signUpType) {
        List<XhyListColumnConfig> result = listColumnConfigService.getListColumns(shId, subType, listType, subjectId, signUpType);
        if (Objects.equals(listType, ListColumnTypeEnum.EXPERT_SCORE_MMS.getType())) {
            result.removeIf(column -> !column.isFixed() && Boolean.FALSE.equals(column.getExpertShow()));
        }
        return ResponseUtil.ok(result);
    }

    /**
     * 修改某个协会活动报名列表的列配置
     */
    @PostMapping("updateListColumns")
    @Operation(summary = "修改列表的列配置")
    public Object updateActivitySignUpListColumns(@Validated @RequestBody ListColumnConfigVo listColumnConfigVo) {
        listColumnConfigService.updateListColumnConfigs(listColumnConfigVo);
        return ResponseUtil.ok();
    }

    @PostMapping("searchAbleFields")
    @Operation(summary = "获取可搜索的字段")
    public Object searchAbleFields(@RequestBody ListColumnSearchFieldsDto fieldsDto) {
        List<SearchFieldVo> searchFieldVos = listColumnConfigService.searchAbleFields(fieldsDto);
        return ResponseUtil.ok(searchFieldVos);
    }

}
