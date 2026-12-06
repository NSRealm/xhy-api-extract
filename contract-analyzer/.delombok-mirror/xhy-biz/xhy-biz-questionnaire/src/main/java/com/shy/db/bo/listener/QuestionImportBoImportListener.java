package com.shy.db.bo.listener;

import cn.hutool.core.exceptions.ExceptionUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.shy.common.exception.BizException;
import com.shy.db.bo.QuestionImportBo;
import com.shy.db.bo.QuestionOptionBo;
import com.shy.db.enums.ExaminationQuestionType;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/9/17
 */
public class QuestionImportBoImportListener extends AnalysisEventListener<QuestionImportBo> {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(QuestionImportBoImportListener.class);
    private final List<QuestionImportBo> list;

    public QuestionImportBoImportListener(List<QuestionImportBo> list) {
        this.list = list;
    }

    @Override
    public void onException(Exception exception, AnalysisContext context) {
        Throwable rootCause = ExceptionUtil.getRootCause(exception);
        log.error("读取excel出错！", rootCause);
        throw new BizException("excel解析出错，错误原因：" + exception.getMessage());
    }

    @Override
    public void invoke(QuestionImportBo data, AnalysisContext context) {
        data.setRowIndex(context.readRowHolder().getRowIndex() + 1);
        ExaminationQuestionType questionType = ExaminationQuestionType.getQuestionType(data.getQuestionType());
        if (questionType == null) {
            throw new BizException("第" + data.getRowIndex() + "行，无法识别的题目类型：" + data.getQuestionType());
        }
        data.setQuestionTypeValue(questionType.getQuestionType());
        if (Arrays.asList(0, 1, 6).contains(questionType.getQuestionType())) {
            dealOptions(data);
        } else if (questionType.getQuestionType() == ExaminationQuestionType.JUDGE.getQuestionType()) {
            if (!"正确".equals(data.getCorrectOption()) && !"错误".equals(data.getCorrectOption())) {
                throw new BizException("第" + data.getRowIndex() + "行，判断题的正确答案无法识别，请输入正确或错误！");
            }
            data.setCorrectOption("正确".equals(data.getCorrectOption()) ? "1" : "0");
        } else {
            data.setCorrectOption(data.getCorrectOption());
            if (questionType.getQuestionType() == ExaminationQuestionType.FILL.getQuestionType()) {
                data.setAnswerNum(data.getCorrectOption().split("\\n").length);
                data.setQuestionTypeValue(ExaminationQuestionType.getQuestionTypeByFillNum(data.getAnswerNum()));
            }
        }
        list.add(data);
    }

    private void dealOptions(QuestionImportBo importBo) {
        if (StringUtils.isBlank(importBo.getOption())) {
            throw new BizException("第" + importBo.getRowIndex() + "行未输入选项！");
        }
        if (StringUtils.isBlank(importBo.getCorrectOption())) {
            throw new BizException("第" + importBo.getRowIndex() + "行未输入正确选项！");
        }
        List<Character> correctIdx = new ArrayList<>();
        String[] correctOptions = importBo.getCorrectOption().split("\\n");
        for (String correctOption : correctOptions) {
            if (StringUtils.isBlank(correctOption)) {
                continue;
            }
            char first = correctOption.charAt(0);
            if (first < 'A' || first > 'Z') {
                continue;
            }
            correctIdx.add(first);
        }
        String[] arr = importBo.getOption().split("\\n");
        LinkedList<String> list = new LinkedList<>();
        for (String s : arr) {
            if (StringUtils.isBlank(s)) {
                continue;
            }
            char c = s.charAt(0);
            if (c <= 'Z' && c >= 'A') {
                list.add(s);
            } else if (list.isEmpty()) {
                throw new BizException("第" + importBo.getRowIndex() + "行选项错误，单个选项请以A-Z开头！");
            } else {
                String last = list.getLast();
                list.removeLast();
                list.add(last + s);
            }
        }
        List<QuestionOptionBo> optionBos = new ArrayList<>();
        for (String options : list) {
            char c = options.charAt(0);
            QuestionOptionBo questionOptionBo = new QuestionOptionBo();
            questionOptionBo.setOption(options);
            questionOptionBo.setCorrect(correctIdx.contains(c));
            if (correctIdx.contains(c) && StringUtils.isBlank(options)) {
                throw new BizException("正确选项文字不能为空！");
            }
            optionBos.add(questionOptionBo);
        }
        long correctCount = optionBos.stream().filter(QuestionOptionBo::isCorrect).count();
        if (correctCount == 0) {
            throw new BizException("第" + importBo.getRowIndex() + "行未识别到正确选项！");
        }
        if (importBo.getQuestionTypeValue() == 1 && correctCount != 1) {
            throw new BizException("第" + importBo.getRowIndex() + "行为单选，但是存在多个正确选项！");
        }
        importBo.setOptions(optionBos);
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
    }
}
