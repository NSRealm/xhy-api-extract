package com.shy.server;

import com.shy.db.entity.TkQuestionnaire;
import com.shy.db.service.QuestionnaireService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping("/server/questionnaire")
public class QuestionnaireServer {

    @Resource
    private QuestionnaireService questionnaireService;

    @GetMapping("/getQuestionnaireDetail")
    public TkQuestionnaire getQuestionnaireDetail(@RequestParam Integer questionnaireId){
        return questionnaireService.getQuestionnaireDetail(questionnaireId);
    }
}
