package com.shy.wx.controller;

import com.shy.common.annotation.Idempotent;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.TkQuestionnaire;
import com.shy.db.entity.XhyWorksCommission;
import com.shy.db.entity.ZpLogin;
import com.shy.db.entity.ZpQuestionnaireCommitRecord;
import com.shy.db.enums.QuestionnaireTypeEnum;
import com.shy.db.service.FormService;
import com.shy.db.service.LoginService;
import com.shy.db.service.QuestionnaireService;
import com.shy.db.service.WorksCommissionService;
import com.shy.common.annotation.RequestUser;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * @author lxl
 * @Description 作品投稿api
 * @createTime 2023年04月03日 18:03:00
 */
@RequestMapping("${minaCp.name}/wx/worksCommission")
@RestController
@Tag(name= "wx作品投稿api")
public class WxWorksCommissionController {

    @Autowired
    private WorksCommissionService worksCommissionService;
    @Autowired
    private LoginService loginService;
    @Autowired
    private QuestionnaireService questionnaireService;

    @GetMapping("/questionnaireDetail")
    @Operation(summary="投稿详情")
    public Object questionnaireDetail(@RequestParam Integer questionnaireId) {
        TkQuestionnaire questionnaire = worksCommissionService.questionnaireDetail(questionnaireId);
        return ResponseUtil.ok(questionnaire);
    }

    @GetMapping("/list")
    @Operation(summary = "投稿列表，传userId时为我的投稿列表")
    public Object list(@RequestParam Integer shId, @RequestParam Integer questionnaireId, Long userId,
                       @RequestParam Integer page, @RequestParam Integer size,
                        @RequestParam(defaultValue = "") String prizeResult) {
        Map<String, Object> commissionList = worksCommissionService.getCommissionList(shId, null, null,
                page, size, userId, true, questionnaireId, prizeResult);
        return ResponseUtil.ok(commissionList);
    }

    @GetMapping("detail")
    @Operation(summary = "作品详情")
    public Object detail(@RequestParam Long id, @RequestParam Integer shId) {
        XhyWorksCommission detail = worksCommissionService.getCommissionDetail(shId, id);
        return ResponseUtil.ok(detail);
    }

    @PostMapping("commit")
    @Operation(summary = "提交投稿")
    @Idempotent
    public Object commit(@RequestBody @Validated XhyWorksCommission worksCommission) {
        worksCommissionService.commit(worksCommission);
        return ResponseUtil.ok();
    }

    @GetMapping("records")
    @Operation(summary = "问卷/投稿记录")
    public Object methodName(@RequestParam String openId, @RequestParam Integer shId, @RequestParam Integer questionnaireId) {
        ZpLogin login = loginService.getByOpenId(shId, openId);
        if (login == null) {
            return ResponseUtil.unauthorized();
        }
        TkQuestionnaire questionnaire = questionnaireService.getQuestionnaireDetail(questionnaireId);
        AssertUtils.error(questionnaire == null, "未找到信息");
        if (questionnaire.getType().equals(QuestionnaireTypeEnum.SUBMISSION_WORKS.getType())) {
            List<XhyWorksCommission> commissionList = worksCommissionService.getCommissionListByUserId(login.getUserId(), questionnaireId.longValue());
            commissionList.forEach(e -> e.setFormId(questionnaire.getFormId()));
            return ResponseUtil.ok(commissionList);
        }
        List<ZpQuestionnaireCommitRecord> recordList = questionnaireService.getCommitRecordByQuestionnaireId(shId, questionnaireId, login.getUserId(), login.getWxOpenId());
        recordList.forEach(e -> e.setFormId(questionnaire.getFormId()));

        return ResponseUtil.ok(recordList);
    }

    @PostMapping("deleteRecord")
    public Object deleteRecord(@RequestParam Long recordId, @RequestUser(false) Long userId, @RequestParam Integer questionnaireId){
        worksCommissionService.deleteRecord(recordId, userId, questionnaireId);
        return ResponseUtil.ok();
    }

}
