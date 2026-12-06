package com.shy.mms.controller;

import com.shy.common.util.AssertUtils;
import com.shy.common.util.ResponseUtil;
import com.shy.db.dto.ProductLibSaveDto;
import com.shy.mms.service.ProductLibMmsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;

/**
 * MMS 单位端产品库：单位查看/提交/修改自己提交的产品。
 * 校验（已关联单位、会员有效期）在 ProductLibMmsService 内统一处理。
 */
@RestController
@RequestMapping("/mms/productLib")
@Tag(name = "MMS产品库api")
@Validated
public class MmsProductLibController {

    @Autowired
    private ProductLibMmsService productLibMmsService;

    @GetMapping("formConfig")
    @Operation(summary = "产品库表单配置（提交页用）")
    public Object formConfig(@RequestParam Integer shId) {
        return ResponseUtil.ok(productLibMmsService.getFormId(shId));
    }

    @GetMapping("list")
    @Operation(summary = "本单位提交的产品列表")
    public Object list(@RequestParam Integer shId, @RequestParam Long companyId,
                       @RequestParam(defaultValue = "1") @Min(1) Integer page,
                       @RequestParam(defaultValue = "10") @Min(1) @Max(100) Integer size) {
        return ResponseUtil.ok(productLibMmsService.getPage(shId, companyId, page, size));
    }


    @GetMapping("answers")
    @Operation(summary = "本单位产品字段答案（编辑页回填）")
    public Object answers(@RequestParam Integer shId, @RequestParam Long companyId, @RequestParam Long id) {
        return ResponseUtil.ok(productLibMmsService.getAnswers(shId, companyId, id));
    }

    @PostMapping("save")
    @Operation(summary = "提交/修改产品（提交后进入待审核）")
    public Object save(@RequestBody ProductLibSaveDto saveDto) {
        // 单位端从请求体取 shId/companyId，与后台新增保持同一个 DTO
        AssertUtils.error(saveDto.getShId() == null, "shId can't be null!");
        AssertUtils.error(saveDto.getCompanyId() == null, "companyId can't be null!");
        return ResponseUtil.ok(productLibMmsService.save(saveDto.getShId(), saveDto.getCompanyId(), saveDto));
    }

    @GetMapping("delete")
    @Operation(summary = "删除本单位产品")
    public Object delete(@RequestParam Integer shId, @RequestParam Long companyId, @RequestParam Long id) {
        productLibMmsService.delete(shId, companyId, id);
        return ResponseUtil.ok();
    }
}
