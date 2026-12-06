package com.shy.admin.controller;

import com.alibaba.fastjson.JSONArray;
import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.LoginInfo;
import com.shy.common.annotation.RequestShId;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.annotation.OpLogAnnotation;
import com.shy.common.bo.FormPageBo;
import com.shy.common.bo.PageFieldBo;
import com.shy.common.dto.FormAnswerReorderDto;
import com.shy.common.dto.FormFieldAuditDto;
import com.shy.common.dto.FormFieldLayoutParamsListDto;
import com.shy.common.dto.FormSignComposeDto;
import com.shy.common.dto.SingleFieldAnswer;
import com.shy.common.dto.export.FormExportDto;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.util.JsonUtils;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.Valid;
import com.shy.db.bo.FormStatSearchBo;
import com.shy.db.entity.*;
import com.shy.db.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.shy.common.annotation.OpLogAnnotation.OpLogTypeEnum.UPDATE_MEMBER_FIELD;

@RestController
@RequestMapping("admin/form")
@Tag(name= "动态表单")
public class AdminFormController {

    @Autowired
    private SignUpInfoService signUpInfoService;
    @Autowired
    private SignUpUserService signUpUserService;
    @Autowired
    private FormService formService;
    @Resource
    private ProcessNodeFormService nodeFormService;
    @Resource
    private ExportTaskService exportTaskService;
    @Resource
    private FieldAuditService fieldAuditService;
    @Resource
    private FormSignService formSignService;

    @Operation(summary = "读取模板签署的承诺书模板")
    @GetMapping("/signTemplate")
    public Object signTemplate(@RequestShId Integer shId, @RequestParam Long fieldId) {
        return ResponseUtil.ok(formSignService.getSignTemplate(shId, fieldId));
    }

    @Operation(summary = "合成模板签署的承诺书 PDF")
    @PostMapping("/signCompose")
    public Object signCompose(@RequestBody @Validated FormSignComposeDto dto, @LoginInfo XhyPrincipal principal) {
        // 协会 id 取登录态，避免客户端传错租户
        return ResponseUtil.ok(formSignService.composeSign(dto, principal.getShId(), principal.getUserId()));
    }

    @GetMapping("getJumpQuestions")
    @Operation(summary = "获取可跳转字段")
    public Object getJumpQuestions(@RequestShId Integer shId, @RequestParam Long fieldId) {
        List<XhyFormField> jumpFields = formService.getJumpFields(shId, fieldId);
        return ResponseUtil.ok(jumpFields);
    }

    @GetMapping("getAutoCalcFields")
    @Operation(summary = "获取自动计算字段")
    public Object getAutoCalcFields(@RequestShId Integer shId, @RequestParam Long formId) {
        List<XhyFormField> autoCalcFields = formService.getAutoCalcFields(shId, formId);
        return ResponseUtil.ok(autoCalcFields);
    }

    @Operation(summary = "表单页带答案")
    @GetMapping("/pageWithAnswer")
    public Object pageWithAnswer(@RequestShId Integer shId, @RequestParam Long formId, Long recordId) {
        List<FormPageBo> pages = formService.getPagesWithAnswer(shId, formId, recordId, false);
        return ResponseUtil.ok(pages);
    }

    @Operation(summary = "获取子表单答案")
    @GetMapping("/subFormAnswers")
    public Object getSubFormAnswers(@RequestShId Integer shId, @RequestParam List<Long> formIds, Long recordId) {
        List<FormPageBo> pages = formService.getSubFormAnswers(shId, formIds, recordId, false);
        return ResponseUtil.ok(pages);
    }

    @Operation(summary="导出答案")
    @GetMapping("/export")
    public Object export(@RequestShId Integer shId, @Validated FormExportDto formExportDto, HttpServletRequest request) {
        // 导出任务只按登录态落租户，忽略请求体里的 shId
        formExportDto.setShId(shId);
        exportTaskService.addTask(formExportDto.getShId(), JsonUtils.objectToJson(formExportDto), formExportDto.getExportTitle(),
                TaskTypeEnum.getByType(formExportDto.getTaskType()), request);
        return ResponseUtil.ok();
    }

    @Operation(summary="活动报告报名列表")
    @GetMapping("/answerReport")
    public Object answerReport(@RequestShId Integer shId, @RequestParam Long subjectId, @RequestParam Integer subjectType) {
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndShId(shId, subjectId);
        if (signUpInfo == null) {
            return ResponseUtil.fail(456, "未找到报名配置！");
        }
        Map<Long, Long> userMemberMap = signUpUserService.getRegisteredUserByIsMember(shId, signUpInfo.getId(),
                null, null, null, null, null);
        List<JSONArray> report = formService.answerReport(shId, signUpInfo.getFormId(), new ArrayList<>(userMemberMap.keySet()));
        return ResponseUtil.ok(report);
    }

    @Operation(summary="活动报名统计")
    @GetMapping("/answerStat")
    public Object answerStat(@RequestShId Integer shId, @RequestParam Long formId) {
        return ResponseUtil.ok(formService.answerStat(shId, formId));
    }

    @Operation(summary="新增或编辑题目")
    @PostMapping("/save")
    @Idempotent
    public Object upsertField(@RequestShId Integer shId, @RequestBody @Validated XhyFormField formField) {
        // 编辑按字段归属校验；新增按目标表单校验，避免往其它协会的表单塞字段
        if (formField.getId() != null) {
            formService.assertFieldTenant(formField.getId(), shId);
        } else {
            formService.assertFormTenant(formField.getFormId(), shId);
        }
        formField.setShId(shId);
        formService.upsertField(formField);
        return ResponseUtil.ok();
    }

    @Operation(summary="上传导出word模版")
    @PostMapping("/uploadDocTemplate")
    public Object uploadDocTemplate(@RequestShId Integer shId, @RequestParam Long formId, @RequestParam String docTemplate,
                                    @RequestParam(required = false) Long nodeId) {
        formService.assertFormTenant(formId, shId);
        if (nodeId != null) {
            nodeFormService.validateTemplateForm(shId, nodeId, formId);
        }
        formService.uploadDocTemplate(formId, docTemplate);
        return ResponseUtil.ok();
    }

    @Operation(summary="获取word模版")
    @GetMapping("/getDocTemplate")
    public Object getDocTemplate(@RequestShId Integer shId, @RequestParam Long formId, @RequestParam(required = false) Long nodeId) {
        formService.assertFormTenant(formId, shId);
        if (nodeId != null) {
            nodeFormService.validateTemplateForm(shId, nodeId, formId);
        }
        String docTemplate = formService.getDocTemplate(formId);
        return ResponseUtil.ok(docTemplate);
    }

    @Operation(summary = "导出单次提交答案word")
    @GetMapping("/exportWord")
    public Object exportWord(@RequestShId Integer shId, @RequestParam Long formId, @RequestParam Long recordId) {
        return ResponseUtil.ok(formService.exportFormDoc(shId, formId, recordId));
    }


    @Operation(summary="添加申请字段")
    @PostMapping("/addApplyField")
    public Object addApplyField(@RequestShId Integer shId, @RequestBody @Validated XhyApplyField applyField) {
        // 申请字段必须挂在当前协会的表单下
        formService.assertFormTenant(applyField.getFormId(), shId);
        applyField.setShId(shId);
        formService.addApplyField(applyField);
        return ResponseUtil.ok();
    }

    @Operation(summary="修改申请字段名")
    @PostMapping("/updateApplyFieldName")
    public Object updateApplyFieldName(@RequestShId Integer shId, @RequestParam Long id, @RequestParam String fieldName) {
        formService.assertApplyFieldTenant(id, shId);
        formService.updateApplyFieldName(id, fieldName);
        return ResponseUtil.ok();
    }

    @Operation(summary="修改申请字段必填")
    @PostMapping("/updateApplyFieldRequired")
    public Object updateApplyFieldRequired(@RequestShId Integer shId, @RequestParam Long id, @RequestParam Boolean required) {
        formService.assertApplyFieldTenant(id, shId);
        formService.updateApplyFieldRequired(id, required);
        return ResponseUtil.ok();
    }

    @Operation(summary="删除申请字段")
    @PostMapping("/deleteApplyField")
    public Object deleteApplyField(@RequestShId Integer shId, @RequestParam Long id) {
        formService.assertApplyFieldTenant(id, shId);
        formService.deleteApplyField(id);
        return ResponseUtil.ok();
    }

    @Operation(summary="删除题目")
    @GetMapping("/delete")
    public Object delete(@RequestShId Integer shId, @RequestParam Long id) {
        formService.assertFieldTenant(id, shId);
        formService.deleteField(id);
        return ResponseUtil.ok();
    }

    @Operation(summary="根据字段名删除题目")
    @PostMapping("/deleteByFieldName")
    public Object deleteByFieldName(@RequestShId Integer shId, @RequestParam Long formId, @RequestParam Long pageId, @RequestParam String fieldName) {
        formService.assertFormTenant(formId, shId);
        formService.assertPageTenant(pageId, shId);
        formService.deleteFieldByFieldName(formId, pageId, fieldName);
        return ResponseUtil.ok();
    }

    @Operation(summary="显示/隐藏")
    @PostMapping("onShow")
    public Object onShow(@RequestShId Integer shId, @RequestParam Long id, @RequestParam(defaultValue = "1") Integer onShow) {
        formService.assertFieldTenant(id, shId);
        formService.updateOnshow(id, onShow);
        return ResponseUtil.ok();
    }

    @Operation(summary="是否可编辑")
    @PostMapping("editable")
    public Object editable(@RequestShId Integer shId, @RequestParam Long id, @RequestParam(defaultValue = "1") Boolean editable) {
        formService.assertFieldTenant(id, shId);
        formService.updateEditable(id,editable);
        return ResponseUtil.ok();
    }

    @Operation(summary="修改是否需要审核")
    @PostMapping("modifyAudit")
    public Object modifyAudit(@RequestShId Integer shId, @RequestParam Long id, @RequestParam(defaultValue = "1") Boolean modifyAudit) {
        formService.assertFieldTenant(id, shId);
        formService.updateModifyAudit(id,modifyAudit);
        return ResponseUtil.ok();
    }

    @Operation(summary="修改专家是否可见")
    @PostMapping("modifyExpertShow")
    public Object modifyExpertShow(@RequestShId Integer shId, @RequestParam Long id, @RequestParam(defaultValue = "1") Boolean expertShow) {
        formService.assertFieldTenant(id, shId);
        formService.modifyExpertShow(id,expertShow);
        return ResponseUtil.ok();
    }


    @Operation(summary="必填/非必填")
    @PostMapping("isRequired")
    public Object isRequired(@RequestShId Integer shId, @RequestParam Long id, @RequestParam(defaultValue = "1") Boolean required) {
        formService.assertFieldTenant(id, shId);
        XhyFormField formField = new XhyFormField();
        formField.setShId(shId);
        formField.setId(id);
        formField.setRequired(required);
        formService.updateField(formField);
        return ResponseUtil.ok();
    }

    @Operation(summary="是否可导出（申报等场景）")
    @PostMapping("canExport")
    public Object canExport(@RequestShId Integer shId, @RequestParam Long id, @RequestParam(defaultValue = "true") Boolean canExport) {
        formService.assertFieldTenant(id, shId);
        XhyFormField formField = new XhyFormField();
        formField.setShId(shId);
        formField.setId(id);
        formField.setCanExport(canExport);
        formService.updateField(formField);
        return ResponseUtil.ok();
    }

    @Operation(summary="校验唯一")
    @PostMapping("setCheckUnique")
    public Object setCheckUnique(@RequestShId Integer shId, @RequestParam Long id, @RequestParam(defaultValue = "0") Boolean checkUnique) {
        formService.assertFieldTenant(id, shId);
        XhyFormField formField = new XhyFormField();
        formField.setShId(shId);
        formField.setId(id);
        formField.setCheckUnique(checkUnique);
        formService.updateField(formField);
        return ResponseUtil.ok();
    }

    @Operation(summary="修改排序号")
    @PostMapping("move")
    public Object move(@RequestShId Integer shId, @RequestParam Long id, @RequestParam Integer sortOrder) {
        formService.assertFieldTenant(id, shId);
        formService.updateFieldSort(id, sortOrder);
        return ResponseUtil.ok();
    }

    @Operation(summary = "按 paramsList 批量更新多页字段排序与宽度（字段 id 为字符串；单事务）")
    @PostMapping("/batchUpdateFieldLayoutByParamsList")
    public Object batchUpdateFieldLayoutByParamsList(@RequestShId Integer shId, @RequestBody @Validated FormFieldLayoutParamsListDto dto) {
        // 批量行可能来自不同表单，逐行按登录租户校验，避免混入其它协会的表单
        dto.getParamsList().forEach(row -> formService.assertFormTenant(row.getFormId(), shId));
        formService.batchUpdateFieldLayoutByParamsList(dto.getParamsList());
        return ResponseUtil.ok();
    }

    @Operation(summary="保存答案")
    @PostMapping("saveAnswers")
    public Object saveAnswers(@RequestShId Integer shId, @RequestBody XhyFormAnswer answers) {
        formService.assertFormTenant(answers.getFormId(), shId);
        answers.setShId(shId);
        formService.saveAnswers(answers, true);
        return ResponseUtil.ok();
    }

    @Operation(summary="删除单份表单答案")
    @PostMapping("deleteAnswerById")
    public Object deleteAnswerById(@RequestShId Integer shId, @RequestParam Long answerId) {
        formService.assertAnswerTenant(answerId, shId);
        formService.deleteAnswerById(answerId);
        return ResponseUtil.ok();
    }

    @Operation(summary="保存单份答案")
    @PostMapping("savePageAnswers")
    public Object savePageAnswers(@RequestShId Integer shId, @RequestBody @Validated PageFieldBo answers) {
        formService.assertFormTenant(answers.getFormId(), shId);
        answers.setShId(shId);
        Long ansId = formService.savePageAnswers(answers);
        return ResponseUtil.ok(ansId);
    }

    @Operation(summary="重排多份表单答案顺序")
    @PostMapping("reorderAnswers")
    public Object reorderAnswers(@RequestShId Integer shId, @RequestBody @Validated FormAnswerReorderDto dto) {
        formService.assertFormTenant(dto.getFormId(), shId);
        dto.setShId(shId);
        formService.reorderPageAnswers(dto);
        return ResponseUtil.ok();
    }

    @Operation(summary = "预览统计字段计算结果（不落库）")
    @PostMapping("previewStatFields")
    public Object previewStatFields(@RequestShId Integer shId, @RequestBody @Validated PageFieldBo preview) {
        formService.assertFormTenant(preview.getFormId(), shId);
        preview.setShId(shId);
        return ResponseUtil.ok(formService.previewStatFields(preview));
    }

    @PostMapping("updateSingleFieldAns")
    @Operation(summary="修改单个表单字段答案")
    @Idempotent
    @OpLogAnnotation(UPDATE_MEMBER_FIELD)
    public Object updateSingleFieldAns(@RequestBody @Validated SingleFieldAnswer fieldAnswer, @RequestShId Integer shId) {
        formService.assertFieldTenant(fieldAnswer.getFieldId(), shId);
        // 4 参重载会把登录租户传进答案更新，避免按客户端 answerId 改写其他协会答案
        formService.updateSingleFieldAns(fieldAnswer, false, true, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("updateSingleFieldAnsWithoutBiz")
    @Operation(summary="修改单个表单字段答案（只更新当前表单字段，不处理任何业务逻辑）")
    @Idempotent
    public Object updateSingleFieldAnsWithoutBiz(@RequestShId Integer shId, @RequestBody @Validated SingleFieldAnswer fieldAnswer) {
        formService.assertFieldTenant(fieldAnswer.getFieldId(), shId);
        formService.updateSingleFieldAnsWithoutBiz(fieldAnswer);
        return ResponseUtil.ok();
    }

    @GetMapping("getPageList")
    @Operation(summary="获取表单页面tab配置")
    public Object getPageConfigList(@RequestShId Integer shId, @RequestParam Long formId) {
        List<XhyFormPage> pageList = formService.getPageList(shId, formId);
        return ResponseUtil.ok(pageList);
    }

    @GetMapping("getDefaultPagesDeleted")
    @Operation(summary="获取表单默认页面tab配置")
    public Object getDefaultPagesDeleted(@RequestShId Integer shId, @RequestParam Long formId) {
        List<XhyFormPage> pageList = formService.getDefaultPagesDeleted(shId, formId);
        return ResponseUtil.ok(pageList);
    }

    @PostMapping("openDefaultPages")
    @Operation(summary="开启表单默认页面tab配置")
    public Object openDefaultPages(@RequestShId Integer shId, @RequestParam Long pageId) {
        formService.assertPageTenant(pageId, shId);
        formService.openDefaultPages(pageId);
        return ResponseUtil.ok();
    }

    @PostMapping("addPage")
    @Operation(summary="新增一页的tab配置")
    public Object addPageConfig(@RequestShId Integer shId, @Validated(Valid.Create.class) @RequestBody XhyFormPage pageConfig) {
        formService.assertFormTenant(pageConfig.getFormId(), shId);
        pageConfig.setShId(shId);
        formService.addPage(pageConfig);
        return ResponseUtil.ok();
    }

    @PostMapping("deletePage")
    @Operation(summary="删除一页的tab配置")
    public Object deletePageConfig(@RequestShId Integer shId, @RequestParam Long pageId) {
        formService.assertPageTenant(pageId, shId);
        formService.deletePage(pageId);
        return ResponseUtil.ok();
    }

    @PostMapping("updatePage")
    @Operation(summary="修改每页的tab配置")
    public Object updatePageConfig(@RequestShId Integer shId, @Validated(Valid.Update.class) @RequestBody XhyFormPage page) {
        formService.assertPageTenant(page.getId(), shId);
        // 页面只能挂到本协会的表单下；仅改页面自身属性时可不传 formId
        if (page.getFormId() != null) {
            formService.assertFormTenant(page.getFormId(), shId);
        }
        page.setShId(shId);
        formService.updatePage(page);
        return ResponseUtil.ok();
    }

    @PostMapping("movePage")
    @Operation(summary="修改tab排序")
    public Object movePage(@RequestParam Long pageId, @RequestParam Long formId, @RequestShId Integer shId, @RequestParam Integer sortOrder) {
        // 页面和表单都必须属于当前登录协会，避免改到其他租户的 tab 顺序
        formService.assertFormTenant(formId, shId);
        formService.assertPageTenant(pageId, shId);
        formService.movePage(shId, formId, pageId, sortOrder);
        return ResponseUtil.ok();
    }

    @GetMapping("staticFields")
    @Operation(summary = "表单可添加的默认字段列表")
    public Object staticFields(@RequestShId Integer shId, @RequestParam Long formId) {
        List<XhyFormField> staticFields = formService.getStaticFields(shId, formId);
        return ResponseUtil.ok(staticFields);
    }

    @GetMapping("chosenAbleFields")
    @Operation(summary = "获取表单页可添加的字段")
    public Object chosenAbleFields(@RequestShId Integer shId, @RequestParam Long formId, @RequestParam Long pageId) {
        List<XhyFormField> chosenAbleFields = formService.getChosenAbleFields(shId, formId, pageId);
        return ResponseUtil.ok(chosenAbleFields);
    }

    @GetMapping("chosenAbleApplyFields")
    @Operation(summary = "获取申请表单页可添加的字段")
    public Object chosenAbleApplyFields(@RequestShId Integer shId, @RequestParam Long formId, @RequestParam Long pageId) {
        List<XhyFormField> chosenAbleFields = formService.getChosenAbleApplyFields(shId, formId, pageId);
        return ResponseUtil.ok(chosenAbleFields);
    }

    @GetMapping("chosenAbleMemberFields")
    @Operation(summary = "获取当前表单可添加的会员通用字段")
    public Object chosenAbleMemberFields(@RequestShId Integer shId, @RequestParam Long formId) {
        List<XhyFormField> chosenAbleMemberFields = formService.chosenAbleMemberFields(shId, formId);
        return ResponseUtil.ok(chosenAbleMemberFields);
    }

    @GetMapping("chosenAbleUserFields")
    @Operation(summary = "获取当前表单可添加的人员字段")
    public Object chosenAbleUserFields(@RequestShId Integer shId, @RequestParam Long formId, @RequestParam(required = false) Long pageId) {
        List<XhyFormField> chosenAbleUserFields = formService.getChosenAbleUserFields(shId, formId, pageId);
        return ResponseUtil.ok(chosenAbleUserFields);
    }

    @GetMapping("chosenAbleExpertFields")
    @Operation(summary = "获取当前表单可添加的人员字段")
    public Object chosenAbleExpertFields(@RequestShId Integer shId, @RequestParam Long formId) {
        List<XhyFormField> chosenAbleExpertFields = formService.chosenAbleExpertFields(shId, formId);
        return ResponseUtil.ok(chosenAbleExpertFields);
    }

    @GetMapping("chosenAbleCompanyFields")
    @Operation(summary = "获取当前表单可添加的单位字段")
    public Object chosenAbleCompanyFields(@RequestShId Integer shId, @RequestParam Long formId) {
        List<XhyFormField> chosenAbleUserFields = formService.chosenAbleCompanyFields(shId, formId);
        return ResponseUtil.ok(chosenAbleUserFields);
    }

    @PostMapping("syncApplyInfoFields")
    @Operation(summary = "同步入会申请的个人信息或单位信息字段到目标页")
    @Idempotent
    public Object syncApplyInfoFields(@RequestShId Integer shId, @RequestParam Long sourceFormId,
                                      @RequestParam Integer sourcePageFlag, @RequestParam Long targetFormId,
                                      @RequestParam(required = false) Long targetPageId) {
        int added = formService.syncApplyInfoFields(shId, sourceFormId, sourcePageFlag, targetFormId, targetPageId);
        return ResponseUtil.ok(added);
    }

    @GetMapping("formStatList")
    @Operation(summary = "查询统计报表")
    public Object formStatList(@RequestShId Integer shId, Long formId) {
        List<XhyFormStat> list = formService.formStatList(shId, formId);
        return ResponseUtil.ok(list);
    }

    @PostMapping("saveFormStat")
    @Operation(summary = "保存统计报表")
    public Object saveFormStat(@RequestShId Integer shId, @RequestBody XhyFormStat formStat) {
        formService.assertFormTenant(formStat.getFormId(), shId);
        if (formStat.getId() != null) {
            formService.assertFormStatTenant(formStat.getId(), shId);
        }
        formStat.setShId(shId);
        formService.saveFormStat(formStat);
        return ResponseUtil.ok();
    }

    @PostMapping("removeFormStat")
    @Operation(summary = "删除统计报表")
    public Object saveFormStat(@RequestShId Integer shId, @RequestParam Integer id) {
        formService.assertFormStatTenant(id, shId);
        formService.removeFormStat(id);
        return ResponseUtil.ok();
    }

    @PostMapping("getFormStat")
    @Operation(summary = "查询统计报表")
    public Object getFormStat(@RequestShId Integer shId, @RequestBody FormStatSearchBo searchBo) {
        // 统计查询的租户条件只取登录态，忽略请求体里的 shId
        searchBo.setShId(shId);
        return ResponseUtil.ok(formService.getFormStat(searchBo));
    }

    @Operation(summary = "获取字段审批列表")
    @GetMapping("/getFormFieldAuditList")
    public Object getFormFieldAuditList(@RequestShId Integer shId, FormFieldAuditDto formFieldAuditDto) {
        // 审批列表同样只按登录协会过滤
        formFieldAuditDto.setShId(shId);
        return ResponseUtil.ok(fieldAuditService.getFormFieldAuditList(formFieldAuditDto));
    }
}

