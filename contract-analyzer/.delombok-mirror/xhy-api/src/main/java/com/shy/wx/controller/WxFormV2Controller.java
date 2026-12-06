package com.shy.wx.controller;

import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.OpLogAnnotation;
import com.shy.common.annotation.RequestUser;
import com.shy.common.bo.FormBo;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.FormPageBo;
import com.shy.common.bo.PageFieldBo;
import com.shy.common.dto.FormAnswerReorderDto;
import com.shy.common.dto.FormSignComposeDto;
import com.shy.common.dto.SingleFieldAnswer;
import com.shy.common.mybatis.annotation.ApiDeprecated;
import com.shy.common.util.GaoDeLocationUtil;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.XhyFormAnswer;
import com.shy.db.entity.XhyFormField;
import com.shy.db.entity.XhyFormPage;
import com.shy.db.service.FormService;
import com.shy.db.service.FormSignService;
import com.shy.db.service.MemberCompanyService;
import com.shy.db.service.MemberUserService;
import com.shy.db.service.QuestionnaireService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import static com.shy.common.annotation.OpLogAnnotation.OpLogTypeEnum.UPDATE_MEMBER_FIELD;

@RestController
@RequestMapping("${minaCp.name}/wx/form_new")
@Tag(name = "动态表单小程序接口")
public class WxFormV2Controller {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(WxFormV2Controller.class);
    @Autowired
    private FormService formService;
    @Autowired
    private FormSignService formSignService;
    @Autowired
    private MemberUserService MemberUserService;
    @Autowired
    private MemberCompanyService memberCompanyService;
    @Autowired
    private QuestionnaireService questionnaireService;

    @GetMapping("pageList")
    @Operation(summary = "获取表单页配置")
    public Object pageList(@RequestParam Integer shId, @RequestParam Long formId) {
        List<XhyFormPage> pageList = formService.getPageList(shId, formId);
        return ResponseUtil.ok(pageList);
    }

    @Operation(summary = "读取模板签署的承诺书模板")
    @GetMapping("/signTemplate")
    public Object signTemplate(@RequestParam Integer shId, @RequestParam Long fieldId) {
        return ResponseUtil.ok(formSignService.getSignTemplate(shId, fieldId));
    }

    @Operation(summary = "合成模板签署的承诺书 PDF")
    @PostMapping("/signCompose")
    public Object signCompose(@RequestParam Integer shId, @RequestBody @Validated FormSignComposeDto dto, @RequestUser(false) Long userId) {
        return ResponseUtil.ok(formSignService.composeSign(dto, shId, userId));
    }

    @Operation(summary = "表单带答案")
    @GetMapping("/listWithAnswer")
    @ApiDeprecated(version = "3.2.3")
    public Object listWithAnswer(@RequestParam Integer shId, @RequestParam Long formId, Long recordId) {
        Map<Long, List<List<FormFieldBo>>> fieldMap = formService.getFieldsWithAnswer(shId, formId, recordId, true);
        return ResponseUtil.ok(fieldMap);
    }

    @Operation(summary = "表单页带答案")
    @GetMapping("/pageWithAnswer")
    public Object pageWithAnswer(@RequestParam Integer shId, @RequestParam Long formId, Long recordId) {
        List<FormPageBo> pagesWithAnswer = formService.getPagesWithAnswer(shId, formId, recordId, true);
        return ResponseUtil.ok(pagesWithAnswer);
    }

    @Operation(summary = "获取子表单答案")
    @GetMapping("/subFormAnswers")
    public Object getSubFormAnswers(@RequestParam Integer shId, @RequestParam List<Long> formIds, Long recordId) {
        List<FormPageBo> pages = formService.getSubFormAnswers(shId, formIds, recordId, true);
        return ResponseUtil.ok(pages);
    }

    @Operation(summary = "删除单份表单答案")
    @PostMapping("deleteAnswerById")
    public Object deleteAnswerById(@RequestParam Long answerId) {
        formService.deleteAnswerById(answerId);
        return ResponseUtil.ok();
    }

    @Operation(summary = "保存单份答案")
    @PostMapping("savePageAnswers")
    @Idempotent
    public Object savePageAnswers(@RequestBody @Validated PageFieldBo answers) {
        questionnaireService.checkRecordModifiable(answers.getShId(), answers.getFormId(), answers.getRecordId());
        Long ansId = formService.savePageAnswers(answers);
        return ResponseUtil.ok(ansId);
    }

    @Operation(summary = "重排多份表单答案顺序")
    @PostMapping("reorderAnswers")
    public Object reorderAnswers(@RequestBody @Validated FormAnswerReorderDto dto) {
        questionnaireService.checkRecordModifiable(dto.getShId(), dto.getFormId(), dto.getRecordId());
        formService.reorderPageAnswers(dto);
        return ResponseUtil.ok();
    }

    @Operation(summary = "预览统计字段计算结果（不落库）")
    @PostMapping("previewStatFields")
    public Object previewStatFields(@RequestBody @Validated PageFieldBo preview) {
        return ResponseUtil.ok(formService.previewStatFields(preview));
    }

    @PostMapping("updateSingleFieldAns")
    @Operation(summary = "修改单个表单字段答案")
    @Idempotent
    @OpLogAnnotation(UPDATE_MEMBER_FIELD)
    public Object updateSingleFieldAns(@RequestBody @Validated SingleFieldAnswer fieldAnswer) {
        formService.updateSingleFieldAns(fieldAnswer, true, true);
        return ResponseUtil.ok();
    }

    @Operation(summary = "通过answerId保存单个字段答案")
    @PostMapping("upsertSingleFieldAnswerByAnsId")
    @ApiDeprecated(version = "4.5")
    @Idempotent
    public Object upsertSingleFieldAnswerByAnsId(@RequestBody SingleFieldAnswer answers) {
        formService.upsertSingleFieldAnswerByAnsId(answers);
        return ResponseUtil.ok();
    }

    @Operation(summary = "根据答案导出word")
    @PostMapping("/exportWordByAnswer")
    @Idempotent(ttlSeconds = 600)
    public Object exportWordByAnswer(@RequestParam Integer shId, @RequestParam Long formId, @RequestBody List<FormPageBo> formPages) {
        return ResponseUtil.ok(formService.exportFormDoc(shId, formId, formPages));
    }

    @Operation(summary = "导出单次提交答案word")
    @GetMapping("/exportWord")
    public Object exportWord(@RequestParam Integer shId, @RequestParam Long formId, @RequestParam Long recordId) {
        return ResponseUtil.ok(formService.exportFormDoc(shId, formId, recordId));
    }

    @Operation(summary = "表单分页")
    @GetMapping("/listWithPage")
    @ApiDeprecated(version = "3.1.1")
    public Object listWithPage(@RequestParam Integer shId, @RequestParam Long formId) {
        List<FormFieldBo> fields = trans(shId, formId);
        Map<Long, List<FormFieldBo>> map = fields.stream().collect(Collectors.groupingBy(FormFieldBo::getPageId));
        return ResponseUtil.ok(map);
    }

    private List<FormFieldBo> trans(Integer shId, Long formId) {
        List<XhyFormField> questions = formService.getFields(shId, formId, true);
        return questions.stream().map(e -> {
            FormFieldBo formFieldBo = new FormFieldBo();
            BeanUtils.copyProperties(e, formFieldBo);
            return formFieldBo;
        }).collect(Collectors.toList());
    }

    @Operation(summary = "根据手机号带出用户信息")
    @GetMapping("/bringFieldAnswers")
    public Object bringFieldAnswers(@RequestParam Integer shId, @RequestParam String mobile, @RequestParam Long formId, @RequestParam(required = false) String signUpMode, @RequestParam(required = false) Boolean declareBring, @RequestUser(false) Long userId) {
        // 申报代入与秘书处同一口径：登录人本人不校验单位，代他人仍要求同一单位
        if (Boolean.TRUE.equals(declareBring)) {
            if (userId == null || userId <= 0) {
                return ResponseUtil.ok(Collections.emptyMap());
            }
            return ResponseUtil.ok(MemberUserService.bringFieldAnswers(shId, userId, formId, mobile, null, null));
        }
        Map<Long, Object> fieldAnswers = MemberUserService.bringFieldAnswersByMobile(shId, userId, formId, mobile, signUpMode);
        return ResponseUtil.ok(fieldAnswers);
    }

    @Operation(summary = "申报单位页按单位名称带出单位资料")
    @GetMapping("/bringCompanyFieldAnswers")
    public Object bringCompanyFieldAnswers(@RequestParam Integer shId, @RequestParam String companyName, @RequestParam Long formId, @RequestUser(false) Long userId) {
        if (userId == null || userId <= 0) {
            return ResponseUtil.ok(Collections.emptyMap());
        }
        Map<Long, Object> fieldAnswers = memberCompanyService.bringFieldAnswers(shId, userId, companyName, formId, null, null);
        return ResponseUtil.ok(fieldAnswers);
    }

    @Operation(summary = "根据recordId获取用户答案")
    @GetMapping("/{recordId}/getAnswerByRecordId")
    public Object getAnswerByRecordId(@RequestParam Integer shId, @RequestParam Long formId, @PathVariable Long recordId) {
        Map<Long, List<XhyFormAnswer>> listMap = formService.getAnsByRecordId(shId, formId, recordId);
        return ResponseUtil.ok(listMap);
    }

    @Operation(summary = "保存答案")
    @PostMapping("savePageAnswer")
    @Idempotent
    public Object saveAnswers(@RequestBody List<FormPageBo> pageAnswers, @RequestParam Long formId, @RequestParam Long recordId, @RequestUser Long userId) {
        formService.saveAnswer(new FormBo(pageAnswers, formId, recordId, userId));
        return ResponseUtil.ok();
    }

    @Operation(summary = "保存答案")
    @PostMapping("saveAnswers")
    @Idempotent
    public Object saveAnswers(@RequestBody XhyFormAnswer answers) {
        questionnaireService.checkRecordModifiable(answers.getShId(), answers.getFormId(), answers.getRecordId());
        // cover/改记录仍走本接口；用时放在请求体 timeUsed，由问卷域回写提交记录
        questionnaireService.updateCommitTimeUsed(answers.getShId(), answers.getFormId(), answers.getRecordId(), answers.getTimeUsed());
        formService.saveAnswers(answers, false);
        return ResponseUtil.ok();
    }

    @GetMapping("getFieldInfo")
    @Operation(summary = "获取单个字段详情")
    public Object getFieldInfo(@RequestParam Long fieldId) {
        return ResponseUtil.ok(formService.getFieldById(fieldId));
    }

    @GetMapping("getLocationInfo")
    @Operation(summary = "根据经纬度获取地址信息")
    public Object getLocationInfo(@RequestParam String lng, @RequestParam String lat) {
        return ResponseUtil.ok(GaoDeLocationUtil.getAddressInfoByLocation(lng + "," + lat));
    }
}
