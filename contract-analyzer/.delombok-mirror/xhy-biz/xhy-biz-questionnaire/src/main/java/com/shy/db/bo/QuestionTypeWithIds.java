package com.shy.db.bo;

import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author lxl
 * @date 2022/4/1
 * @desc
 */
public class QuestionTypeWithIds {

    private Byte questionType;

    private String ids;

    private List<Integer> questionIds;

    public Byte getQuestionType() {
        return questionType;
    }

    public void setQuestionType(Byte questionType) {
        this.questionType = questionType;
    }

    public String getIds() {
        return ids;
    }

    public void setIds(String ids) {
        this.ids = ids;
        this.questionIds = Arrays.stream(ids.split(",")).filter(StringUtils::isNotBlank)
                .map(Integer::parseInt).collect(Collectors.toList());
    }

    public List<Integer> getQuestionIds() {
        return questionIds;
    }

    public void setQuestionIds(List<Integer> questionIds) {
        this.questionIds = questionIds;
    }
}
