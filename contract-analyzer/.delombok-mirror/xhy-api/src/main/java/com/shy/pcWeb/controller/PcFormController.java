package com.shy.pcWeb.controller;

import com.shy.common.annotation.RequestUser;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.TkQuestionnaire;
import com.shy.db.entity.XhyFormField;
import com.shy.db.entity.ZpQuestionnaireCommitRecord;
import com.shy.db.service.FormService;
import com.shy.db.service.QuestionnaireService;
import com.shy.pcWeb.config.anno.DomainMapping;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author lxl
 * @Description 官网问卷api
 * @createTime 2023年09月01日 12:08:00
 */
@RestController
@RequestMapping("pcWeb/questionnaire")
@Tag(name= "官网问卷api")
public class PcFormController {

    @Resource
    private QuestionnaireService questionnaireService;
    @Autowired
    private FormService formService;

    @GetMapping("/detail")
    @Operation(summary="问卷详情")
    public Object getDetail(@RequestParam Integer id, @DomainMapping Integer mappingShId) {
        TkQuestionnaire questionnaire = questionnaireService.getById(id);
        return ResponseUtil.ok(questionnaire);
    }

    @Operation(summary="根据主体ID和主体类型查找表单题目")
    @GetMapping("/list")
    public Object list(@RequestParam Integer shId, @RequestParam Long formId) {
        List<XhyFormField> questions = formService.getFields(shId, formId, true);
        List<FormFieldBo> fieldBoList = questions.stream().map(e -> {
            FormFieldBo formFieldBo = new FormFieldBo();
            BeanUtils.copyProperties(e, formFieldBo);
            return formFieldBo;
        }).collect(Collectors.toList());
        return ResponseUtil.ok(fieldBoList);
    }

    @PostMapping("/questionnaireCommit")
    @Operation(summary = "提交问卷")
    public Object commitAllAnswer(@RequestBody @Validated ZpQuestionnaireCommitRecord record, @DomainMapping Integer mappingShId, @RequestUser(false) Long userId) {
        record.setShId(mappingShId);
        questionnaireService.questionnaireCommit(record, userId, null, 0L);
        return ResponseUtil.ok();
    }

}
