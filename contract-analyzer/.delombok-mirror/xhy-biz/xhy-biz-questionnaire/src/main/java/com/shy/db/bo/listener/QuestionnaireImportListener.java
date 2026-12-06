package com.shy.db.bo.listener;

import cn.hutool.core.exceptions.ValidateException;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.shy.common.util.COSClientUtils;
import com.shy.common.util.CommonUtil;
import com.shy.db.dao.TkQuestionnaireOptionsMapper;
import com.shy.db.dao.TkQuestionnaireQuestionsMapper;
import com.shy.db.entity.TkQuestionnaireOptions;
import com.shy.db.entity.TkQuestionnaireQuestions;
import com.shy.db.vo.QuestionnaireImportVo;
import org.apache.commons.lang3.StringUtils;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * 问卷导入监听器
 *
 * @author liujinhua
 * @since 2.7.5
 */
public class QuestionnaireImportListener extends AnalysisEventListener<QuestionnaireImportVo> {

    private final Integer shId;

    private final Integer questionnaireId;

    private final List<QuestionnaireImportVo> list = new ArrayList<>();

    private final TkQuestionnaireQuestionsMapper questionnaireQuestionsMapper;

    private final COSClientUtils cosClientUtils;

    private final TkQuestionnaireOptionsMapper questionnaireOptionsMapper;

    private final Map<String, Integer> questionSortMap = new HashMap<>();

    public QuestionnaireImportListener(Integer shId, Integer questionnaireId, TkQuestionnaireQuestionsMapper questionnaireQuestionsMapper,
                                       TkQuestionnaireOptionsMapper questionnaireOptionsMapper, COSClientUtils cosClientUtils) {
        this.shId = shId;
        this.questionnaireId = questionnaireId;
        this.questionnaireQuestionsMapper = questionnaireQuestionsMapper;
        this.questionnaireOptionsMapper = questionnaireOptionsMapper;
        this.cosClientUtils = cosClientUtils;
    }

    @Override
    public void invoke(QuestionnaireImportVo questionnaireImportVo, AnalysisContext analysisContext) {
        if (questionnaireImportVo == null) {
            throw new ValidateException("不能导入空Excel");
        }
        String questionTitle = questionnaireImportVo.getQuestionTitle();
        String option = questionnaireImportVo.getOption();
        Integer questionType = questionnaireImportVo.getQuestionType();
        if (StringUtils.isBlank(questionTitle)) {
            throw new ValidateException("题目不能为空");
        }
        if (questionType == null) {
            throw new ValidateException("题目类型不能为空，题目名：{}", questionTitle);
        }
        if (questionType <= 0) {
            throw new ValidateException("可选项数必须大于0，题目名：{}", questionTitle);
        }
        if (StringUtils.isBlank(option)) {
            throw new ValidateException("选项不能为空，题目名：{}", questionTitle);
        }
        list.add(questionnaireImportVo);
        questionSortMap.putIfAbsent(questionnaireImportVo.getQuestionTitle(), analysisContext.readRowHolder().getRowIndex());
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext analysisContext) {
        int sort = getQuestionMaxSort(questionnaireId) + 1;

        Map<String, List<QuestionnaireImportVo>> questionMap = list.stream()
                .filter(e -> e.getQuestionTitle() != null)
                .filter(e -> e.getOption() != null)
                .collect(Collectors.groupingBy(QuestionnaireImportVo::getQuestionTitle));

        questionMap.forEach((k, v) -> {
            Set<Integer> collect = v.stream().map(QuestionnaireImportVo::getQuestionType).filter(Objects::nonNull).collect(Collectors.toSet());
            if (collect.size() > 1 && collect.contains(-2)) {
                throw new ValidateException("不同题型的题目不能重名，请仔细检查后再导入，题目名：{}", k);
            }
        });

        AtomicInteger sortOrder = new AtomicInteger(sort);
        List<TkQuestionnaireQuestions> questionsList = questionMap.entrySet().stream().map(e -> {
                    TkQuestionnaireQuestions questionnaireQuestion = new TkQuestionnaireQuestions();
                    questionnaireQuestion.setQuestionTitle(e.getKey());
                    questionnaireQuestion.setShId(shId);
                    questionnaireQuestion.setQuestionnaireId(questionnaireId);
                    Integer questionType = e.getValue().get(0).getQuestionType();
                    questionnaireQuestion.setQuestionType(questionType);
                    questionnaireQuestion.setCreateTime(new Date());
                    questionnaireQuestion.setUpdateTime(new Date());
                    questionnaireQuestion.setDeleted(0);
                    return questionnaireQuestion;
                }).sorted(Comparator.comparingInt(e -> questionSortMap.get(e.getQuestionTitle()))).peek(e -> e.setSortOrder(sortOrder.getAndIncrement()))
                .collect(Collectors.toList());
        questionnaireQuestionsMapper.batchInsertWithGeneratedKeys(questionsList);

        Map<String, Integer> questionnaireQuestionsMap = questionsList.stream()
                .collect(Collectors.toMap(TkQuestionnaireQuestions::getQuestionTitle, TkQuestionnaireQuestions::getId));
        List<TkQuestionnaireOptions> optionsList = new ArrayList<>();
        Map<Integer, Integer> maxSortMap = new HashMap<>();
        for (QuestionnaireImportVo questionnaireImportVo : list) {
            TkQuestionnaireOptions questionnaireOptions = new TkQuestionnaireOptions();
            if(CommonUtil.isNotBlank(questionnaireImportVo.getContent())){
                String url = cosClientUtils.uploadContent(questionnaireImportVo.getContent(), shId);
                questionnaireOptions.setContentUrl(url);
            }
            questionnaireOptions.setOption(questionnaireImportVo.getOption());
            questionnaireOptions.setShId(shId);
            questionnaireOptions.setCreateTime(new Date());
            questionnaireOptions.setUpdateTime(new Date());
            questionnaireOptions.setDeleted(0);
            Integer questionId = questionnaireQuestionsMap.get(questionnaireImportVo.getQuestionTitle());
            questionnaireOptions.setQuestionId(questionId);
            Integer opSort = maxSortMap.get(questionId);
            if (opSort == null) {
                Integer questionMaxSort = getQuestionMaxSort(questionId) + 1;
                maxSortMap.put(questionId, questionMaxSort);
                questionnaireOptions.setSortOrder(questionMaxSort);
            } else {
                maxSortMap.put(questionId, opSort + 1);
                questionnaireOptions.setSortOrder(opSort + 1);
            }
            optionsList.add(questionnaireOptions);
        }
        questionnaireOptionsMapper.batchInsertSelective(optionsList);
    }

    private Integer getQuestionMaxSort(Integer questionnaireId) {
        return questionnaireQuestionsMapper.getMaxSort(questionnaireId);
    }

}
