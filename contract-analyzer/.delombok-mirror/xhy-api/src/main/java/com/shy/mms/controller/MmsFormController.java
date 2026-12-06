package com.shy.mms.controller;

import com.shy.db.service.MemberCompanyService;

import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.OpLogAnnotation;
import com.shy.common.annotation.RequestUser;
import com.shy.common.bo.FormPageBo;
import com.shy.common.bo.PageFieldBo;
import com.shy.common.dto.FormAnswerReorderDto;
import com.shy.common.dto.FormSignComposeDto;
import com.shy.common.dto.SingleFieldAnswer;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.XhyFormAnswer;
import com.shy.db.entity.XhyFormField;
import com.shy.db.entity.XhyFormPage;
import com.shy.db.service.CompanyService;
import com.shy.db.service.FormService;
import com.shy.db.service.FormSignService;
import com.shy.db.service.UserService;
import com.shy.db.service.MemberUserService;
import com.shy.db.service.QuestionnaireService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.shy.common.annotation.OpLogAnnotation.OpLogTypeEnum.UPDATE_MEMBER_FIELD;

/**
 * @author lxl
 * @Description mms端api
 * @createTime 2023年03月24日 10:40:00
 */
@RestController
@RequestMapping("/mms/form")
public class MmsFormController {

    @Autowired
    private FormService formService;
    @Autowired
    private FormSignService formSignService;
    @Autowired
    private MemberUserService MemberUserService;
    @Autowired
    private QuestionnaireService questionnaireService;

    @Resource
    private UserService userService;
    @Resource
    private CompanyService companyService;
    @Autowired
    private MemberCompanyService MemberCompanyService;


    @Operation(summary="读取模板签署的承诺书模板")
    @GetMapping("/signTemplate")
    public Object signTemplate(@RequestParam Integer shId, @RequestParam Long fieldId) {
        return ResponseUtil.ok(formSignService.getSignTemplate(shId, fieldId));
    }

    @Operation(summary="合成模板签署的承诺书 PDF")
    @PostMapping("/signCompose")
    public Object signCompose(@RequestParam Integer shId, @RequestBody @Validated FormSignComposeDto dto,
                              @RequestUser Long userId) {
        return ResponseUtil.ok(formSignService.composeSign(dto, shId, userId));
    }

    @Operation(summary="根据主体ID和主体类型查找表单题目")
    @GetMapping("/list")
    public Object list(@RequestParam Integer shId, @RequestParam Long formId, @RequestParam(defaultValue = "true") Boolean onShow, Boolean hiddenSign) {
        List<XhyFormField> questions = formService.getFields(shId, formId, onShow, hiddenSign);
        return ResponseUtil.ok(questions);
    }

    @Operation(summary="表单带答案")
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

    @GetMapping("getJumpQuestions")
    public Object getJumpQuestions(Integer shId, @RequestParam Long fieldId) {
        List<XhyFormField> jumpFields = formService.getJumpFields(shId, fieldId);
        return ResponseUtil.ok(jumpFields);
    }

    @Operation(summary="表单分页")
    @GetMapping("/listWithPage")
    public Object listWithPage(@RequestParam Integer shId, @RequestParam Long formId) {
        List<XhyFormField> questions = formService.getFields(shId, formId, true);
        Map<Long, List<XhyFormField>> map = questions.stream().collect(Collectors.groupingBy(XhyFormField::getPageId));
        return ResponseUtil.ok(map);
    }

    @GetMapping("getPageList")
    @Operation(summary="获取表单页面tab配置")
    public Object getPageConfigList(@RequestParam Integer shId, @RequestParam Long formId) {
        List<XhyFormPage> configList = formService.getPageList(shId, formId);
        return ResponseUtil.ok(configList);
    }

    @Operation(summary="根据主体ID和主体类型查找某个用户答案")
    @GetMapping("/answerList")
    public Object answerList(Integer shId, @RequestParam Long formId, @RequestParam Long recordId) {
        Map<Long, List<XhyFormAnswer>> answers = formService.getAnsByRecordId(shId, formId, recordId);
        return ResponseUtil.ok(answers);
    }

    @Operation(summary = "根据id删除用户答案")
    @PostMapping("/{id}/deleteAnswer")
    @Idempotent
    public Object deleteAnswer(@PathVariable("id") Long recordId, @RequestUser Long formId) {
        formService.deleteAnswer(recordId, formId);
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


    @Operation(summary="删除单份表单答案")
    @PostMapping("deleteAnswerById")
    public Object deleteAnswerById(@RequestParam Long answerId) {
        formService.deleteAnswerById(answerId);
        return ResponseUtil.ok();
    }

    @Operation(summary="保存单份答案")
    @PostMapping("savePageAnswers")
    @Idempotent
    public Object savePageAnswers(@RequestBody @Validated PageFieldBo answers) {
        questionnaireService.checkRecordModifiable(answers.getShId(), answers.getFormId(), answers.getRecordId());
        Long ansId = formService.savePageAnswers(answers);
        return ResponseUtil.ok(ansId);
    }

    @Operation(summary="重排多份表单答案顺序")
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
    @Operation(summary="修改单个表单字段答案")
    @Idempotent
    @OpLogAnnotation(UPDATE_MEMBER_FIELD)
    public Object updateSingleFieldAns(@RequestBody @Validated SingleFieldAnswer fieldAnswer) {
        formService.updateSingleFieldAns(fieldAnswer, true, true);
        return ResponseUtil.ok();
    }

    @Operation(summary="根据recordId用户答案")
    @GetMapping("/{recordId}/getAnswerByRecordId")
    public Object getAnswerByRecordId(Integer shId, @RequestParam Long formId, @PathVariable("recordId") Long recordId) {
        Map<Long, List<XhyFormAnswer>> map = formService.getAnsByRecordId(shId, formId, recordId);
        return ResponseUtil.ok(map);
    }

    @Operation(summary="保存答案")
    @PostMapping("/saveAnswers")
    @Idempotent
    public Object saveAnswers(@RequestBody XhyFormAnswer answers) {
        questionnaireService.checkRecordModifiable(answers.getShId(), answers.getFormId(), answers.getRecordId());
        formService.saveAnswers(answers, false);
        return ResponseUtil.ok();
    }

    @Operation(summary = "带出登录人的用户信息")
    @GetMapping("/bringFieldAnswers")
    public Object bringFieldAnswers(Integer shId, @RequestUser Long userId, @RequestParam String mobile,
                                    @RequestParam Long formId, Long companyId, Long memberId) {
        Map<Long, Object> fieldAnswers = MemberUserService.bringFieldAnswers(shId, userId, formId, mobile, companyId, memberId);
        return ResponseUtil.ok(fieldAnswers);
    }

    @Operation(summary="根据单位名称获取单位的表单信息")
    @GetMapping("/bringCompanyFieldAnswers")
    public Object bringCompanyFieldAnswers(Integer shId, @RequestUser Long userId, @RequestParam String companyName,
                                           @RequestParam Long formId, Long companyId, Long memberId) {
        Map<Long, Object> fieldAnswers = MemberCompanyService.bringFieldAnswers(shId, userId, companyName, formId, companyId, memberId);
        return ResponseUtil.ok(fieldAnswers);
    }

}
