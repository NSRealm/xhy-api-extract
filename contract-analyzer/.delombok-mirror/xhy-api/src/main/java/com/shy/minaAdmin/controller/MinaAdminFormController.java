package com.shy.minaAdmin.controller;

import com.shy.common.util.ResponseUtil;
import com.shy.common.util.Valid;
import com.shy.db.entity.*;
import com.shy.db.service.FormService;
import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("minaAdmin/form")
@Tag(name= "动态表单")
public class MinaAdminFormController {

    @Autowired
    private FormService formService;

    @Operation(summary="根据主体ID和主体类型查找表单题目")
    @GetMapping("/list")
    public Object list(@RequestParam Integer shId, @RequestParam Long formId, @RequestParam(defaultValue = "false") Boolean onShow) {
        List<XhyFormField> questions = formService.getFields(shId, formId, onShow);
        return ResponseUtil.ok(questions);
    }

    @GetMapping("getJumpQuestions")
    public Object getJumpQuestions(Integer shId, @RequestParam Long fieldId) {
        List<XhyFormField> jumpFields = formService.getJumpFields(shId, fieldId);
        return ResponseUtil.ok(jumpFields);
    }

    @Operation(summary="表单分页")
    @GetMapping("/listWithPage")
    public Object listWithPage(@RequestParam Integer shId, @RequestParam Long formId) {
        List<XhyFormField> questions = formService.getFields(shId, formId, false);
        Map<Long, List<XhyFormField>> map = questions.stream().collect(Collectors.groupingBy(XhyFormField::getPageId));
        return ResponseUtil.ok(map);
    }

    @Operation(summary="根据recordId用户答案")
    @GetMapping("/{recordId}/getAnswerByRecordId")
    public Object getAnswerByRecordId(Integer shId, @RequestParam() Long formId, @PathVariable("recordId") Long recordId) {
        XhyFormAnswer answer = formService.getAnsByRecordIdLimitOne(shId, formId, recordId);
        return ResponseUtil.ok(answer);
    }


    @Operation(summary="新增或编辑题目")
    @PostMapping("/save")
    public Object upsertField(@RequestBody @Validated XhyFormField formField) {
        formService.upsertField(formField);
        return ResponseUtil.ok();
    }

    @Operation(summary="删除题目")
    @GetMapping("/delete")
    public Object delete(@RequestParam Long id) {
        formService.deleteField(id);
        return ResponseUtil.ok();
    }

    @Operation(summary="显示/隐藏")
    @PostMapping("onShow")
    public Object onShow(@RequestParam Long id, @RequestParam(defaultValue = "1") Integer onShow) {
        XhyFormField formField = new XhyFormField();
        formField.setId(id);
        formField.setOnShow(onShow);
        formService.updateField(formField);
        return ResponseUtil.ok();
    }

    @Operation(summary="必填/非必填")
    @PostMapping("isRequired")
    public Object isRequired(@RequestParam Long id, @RequestParam(defaultValue = "1") Boolean required) {
        XhyFormField formField = new XhyFormField();
        formField.setId(id);
        formField.setRequired(required);
        formService.updateField(formField);
        return ResponseUtil.ok();
    }

    @Operation(summary="修改排序号")
    @PostMapping("move")
    public Object move(@RequestParam Long id, @RequestParam Integer sortOrder) {
        formService.updateFieldSort(id, sortOrder);
        return ResponseUtil.ok();
    }

    @Operation(summary="保存答案")
    @PostMapping("saveAnswers")
    public Object saveAnswers(@RequestBody XhyFormAnswer answers) {
        formService.saveAnswers(answers, true);
        return ResponseUtil.ok();
    }


    @GetMapping("getPageList")
    @Operation(summary="获取表单页面tab配置")
    public Object getPageConfigList(@RequestParam Integer shId, @RequestParam Long formId) {
        List<XhyFormPage> pageList = formService.getPageList(shId, formId);
        return ResponseUtil.ok(pageList);
    }

    @PostMapping("addPage")
    @Operation(summary="新增一页的tab配置")
    public Object addPageConfig(@Validated(Valid.Create.class) @RequestBody XhyFormPage pageConfig) {
        formService.addPage(pageConfig);
        return ResponseUtil.ok();
    }

    @PostMapping("deletePage")
    @Operation(summary="删除一页的tab配置")
    public Object deletePageConfig(@RequestParam Long pageId) {
        formService.deletePage(pageId);
        return ResponseUtil.ok();
    }

    @PostMapping("updatePage")
    @Operation(summary="修改每页的tab配置")
    public Object updatePageConfig(@Validated(Valid.Update.class) @RequestBody XhyFormPage page) {
        formService.updatePage(page);
        return ResponseUtil.ok();
    }


}

