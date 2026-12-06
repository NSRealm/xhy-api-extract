package com.shy.open.ai.admin;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.TkQuestionnaire;
import com.shy.db.entity.XhyAdmin;
import com.shy.db.entity.XhyForm;
import com.shy.db.enums.QuestionnaireTypeEnum;
import com.shy.db.service.AdminService;
import com.shy.db.service.FormService;
import com.shy.db.service.QuestionnaireService;
import com.shy.open.ai.dto.Questionnaire;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.Objects;

/**
 * @author lxl
 * @Description 表单相关开放接口
 * @createTime 2026年02月27日 09:29:00
 */
@RestController
@RequestMapping("open/ai/questionnaire")
public class AiQuestionnaireController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AiQuestionnaireController.class);
    @Autowired
    private QuestionnaireService questionnaireService;
    @Autowired
    private AdminService adminService;

    @PostMapping("addQuestionnaire")
    @Operation(summary = "添加问卷调查")
    public Object addQuestionnaire(@RequestParam String appKey, @RequestBody @Validated Questionnaire questionnaire) {
        XhyAdmin admin = adminService.getByAppKey(appKey);
        TkQuestionnaire questionnaireDb = new TkQuestionnaire();
        BeanUtils.copyProperties(questionnaire, questionnaireDb);
        questionnaireDb.setShId(admin.getShId());
        questionnaireDb.setType(QuestionnaireTypeEnum.QUESTIONNAIRE.getType());
        return ResponseUtil.ok(questionnaireService.addQuestionnaire(questionnaireDb));
    }

    @PostMapping("addInfoCollect")
    @Operation(summary = "添加信息收集")
    public Object addInfoCollect(@RequestParam String appKey, @RequestBody @Validated Questionnaire questionnaire) {
        XhyAdmin admin = adminService.getByAppKey(appKey);
        TkQuestionnaire questionnaireDb = new TkQuestionnaire();
        BeanUtils.copyProperties(questionnaire, questionnaireDb);
        questionnaireDb.setShId(admin.getShId());
        questionnaireDb.setType(QuestionnaireTypeEnum.INFO_COLLECT.getType());
        return ResponseUtil.ok(questionnaireService.addQuestionnaire(questionnaireDb));
    }

    @PostMapping("bindingForm")
    @Operation(summary = "绑定表单（formId 须为本协会在 open/ai/form/addForm 创建的表单）")
    public Object bindingForm(@RequestParam String appKey, @RequestParam Integer id, @RequestParam Long formId) {
        XhyAdmin admin = adminService.getByAppKey(appKey);
        TkQuestionnaire questionnaireDb = new TkQuestionnaire();
        questionnaireDb.setFormId(formId);
        questionnaireDb.setShId(admin.getShId());
        questionnaireDb.setId(id);
        questionnaireService.bindingForm(questionnaireDb);
        return ResponseUtil.ok();
    }
}
