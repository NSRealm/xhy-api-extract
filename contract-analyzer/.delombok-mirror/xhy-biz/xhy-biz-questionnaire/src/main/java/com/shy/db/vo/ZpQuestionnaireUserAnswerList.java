package com.shy.db.vo;

import java.util.List;

public class ZpQuestionnaireUserAnswerList {

    private Integer id;

    private Long userId;

    private String questionTitle;

    private String parentTitle;

    private Integer questionType;

    List<ZpQuestionnaireUserOptions> list;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getQuestionTitle() {
        return questionTitle;
    }

    public void setQuestionTitle(String questionTitle) {
        this.questionTitle = questionTitle;
    }

    public String getParentTitle() {
        return parentTitle;
    }

    public void setParentTitle(String parentTitle) {
        this.parentTitle = parentTitle;
    }

    public Integer getQuestionType() {
        return questionType;
    }

    public void setQuestionType(Integer questionType) {
        this.questionType = questionType;
    }


    public List<ZpQuestionnaireUserOptions> getList() {
        return list;
    }

    public void setList(List<ZpQuestionnaireUserOptions> list) {
        this.list = list;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }


}