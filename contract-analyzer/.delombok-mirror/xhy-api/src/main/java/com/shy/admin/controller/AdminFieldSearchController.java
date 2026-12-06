package com.shy.admin.controller;

import com.shy.common.annotation.RequestShId;
import com.shy.common.bo.FieldSearchConditionBo;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.XhyFieldSearchCondition;
import com.shy.db.service.FieldSearchService;
import com.shy.common.vo.SearchFieldVo;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author lxl
 * @Description
 * @createTime 2023年09月25日 11:40:00
 */
@RestController
@RequestMapping("admin/fieldSearch")
@Tag(name= "字段检索api")
public class AdminFieldSearchController {

    @Autowired
    private FieldSearchService fieldSearchService;

    @GetMapping("/conditions")
    @Operation(summary = "获取已配置的搜索条件")
    public Object conditions(@RequestShId Integer shId, @RequestParam Long subjectId, @RequestParam Integer subjectType) {
        List<FieldSearchConditionBo> conditions = fieldSearchService.getConditions(shId, subjectId, subjectType);
        return ResponseUtil.ok(conditions);
    }

    @PostMapping("/save")
    @Operation(summary = "保存搜索条件")
    public Object save(@RequestBody List<XhyFieldSearchCondition> conditions, @RequestParam Long subjectId,
                       @RequestParam Integer subjectType, @RequestShId Integer shId) {
        // 条件列表是数组，RequestBodyAdvice 不会逐项填充租户，必须在入口统一覆盖
        if (conditions == null) {
            return ResponseUtil.badArgumentValue();
        }
        conditions.forEach(condition -> condition.setShId(shId));
        fieldSearchService.saveConditions(conditions, subjectId, subjectType, shId);
        return ResponseUtil.ok();
    }

    @GetMapping("/searchFields")
    @Operation(summary = "当前可选择的搜索字段")
    public Object searchFields(@RequestShId Integer shId, @RequestParam Long subjectId, @RequestParam Integer subjectType) {
        List<SearchFieldVo> searchFields = fieldSearchService.getSearchField(shId, subjectId, subjectType);
        return ResponseUtil.ok(searchFields);
    }

}
