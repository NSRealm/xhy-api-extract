package com.shy.admin.controller;

import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import com.shy.db.service.DynamicFieldShowService;
import com.shy.db.vo.DynamicFieldColumnConfigVo;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import javax.annotation.Resource;

@RestController
@RequestMapping("/admin/dynamicFieldShow")
@Tag(name = "用户字段显示api")
public class AdminDynamicFieldShowController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AdminDynamicFieldShowController.class);
    @Resource
    private DynamicFieldShowService dynamicFieldShowService;

    @PostMapping("/selectedFields")
    @Operation(summary = "获取已选字段（带 fieldName 等元数据），location 1 名片 2 名录")
    public Object selectedFields(@RequestShId Integer shId, @RequestParam Long formId, @RequestParam(defaultValue = "1") Integer location) {
        return ResponseUtil.ok(dynamicFieldShowService.getSelectedFields(shId, formId, location));
    }

    @PostMapping("/virtualCandidates")
    @Operation(summary = "名录等场景：虚拟字段候选项（非表单字段），与表单字段在「+」弹窗合并；主体由后端 VirtualFieldCandidateProvider 扩展（如证书 subjectType=16）")
    public Object virtualCandidates(@RequestShId Integer shId, @RequestParam Long formId, @Parameter(description = "SubjectEnum.subjectType，有 Provider 的主体才返回数据，例如证书=16") @RequestParam Integer subjectType) {
        return ResponseUtil.ok(dynamicFieldShowService.getVirtualCandidates(shId, formId, subjectType));
    }

    @PostMapping("/addField")
    @Operation(summary = "添加字段  type : 1 个人 2单位 location 1 名片 2 名录")
    public Object addField(@RequestShId Integer shId, @RequestParam Long fieldId, @RequestParam Long formId, @RequestParam Integer location) {
        dynamicFieldShowService.addField(shId, fieldId, formId, location);
        return ResponseUtil.ok();
    }

    @PostMapping("/removeField")
    @Operation(summary = "删除字段  type :  1 个人 2单位 location 1 名片 2 名录")
    public Object removeField(@RequestShId Integer shId, @RequestParam Integer id) {
        dynamicFieldShowService.removeField(shId, id);
        return ResponseUtil.ok();
    }

    @PostMapping("/markCover")
    @Operation(summary = "标记字段脱敏")
    public Object markCover(@RequestShId Integer shId, @RequestParam Integer id) {
        dynamicFieldShowService.markCover(id, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("/markExpired")
    @Operation(summary = "标记日期字段是否在名录列表显示已过期")
    public Object markExpired(@RequestShId Integer shId, @RequestParam Integer id) {
        dynamicFieldShowService.markExpired(id, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("/sort")
    @Operation(summary = "移动排序")
    public Object sort(@RequestShId Integer shId, @RequestParam Integer id, @RequestParam Integer sort) {
        dynamicFieldShowService.sort(id, sort, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("/updateColumnConfig")
    @Operation(summary = "批量更新名录已选字段列宽与排序")
    public Object updateColumnConfig(@RequestBody @Validated DynamicFieldColumnConfigVo configVo) {
        dynamicFieldShowService.updateColumnConfig(configVo);
        return ResponseUtil.ok();
    }
}
