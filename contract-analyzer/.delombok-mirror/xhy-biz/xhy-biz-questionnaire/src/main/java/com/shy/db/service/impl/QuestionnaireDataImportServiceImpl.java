package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.read.builder.ExcelReaderBuilder;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONException;
import com.google.common.collect.Maps;
import com.shy.common.enums.CosFilePathEnum;
import com.shy.common.util.COSClientUtils;
import com.shy.common.util.ImportCacheJsonUtils;
import com.shy.common.util.RedisUtil;
import com.shy.common.util.UUIDGen;
import com.shy.db.bo.QuestionImportBo;
import com.shy.db.bo.listener.QuestionImportBoImportListener;
import com.shy.db.entity.TkQuestionnaire;
import com.shy.db.entity.TkQuestionnaireOptions;
import com.shy.db.entity.TkQuestionnaireQuestions;
import com.shy.db.service.QuestionnaireDataImportService;
import com.shy.db.service.QuestionnaireService;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 问卷题目导入：题目预览校验 + 批量落库（题目/选项/正确选项/解析 COS 存储）。
 * 由 xhy-api 装配层 DataImportServiceImpl 按业务拆出归位问卷域。
 *
 * @author : lxl
 * @since : 2020/10/23
 */
@Service
public class QuestionnaireDataImportServiceImpl implements QuestionnaireDataImportService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(QuestionnaireDataImportServiceImpl.class);
    @Autowired
    private QuestionnaireService questionnaireService;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private COSClientUtils cosClientUtils;

    @Override
    public Map<String, Object> previewQuestion(MultipartFile file, Integer shId, Integer questionnaireId) throws IOException {
        Map<String, Object> map = Maps.newHashMap();
        List<QuestionImportBo> list = new ArrayList<>();
        List<Integer> rowIsIncorrect = new ArrayList<>();
        ExcelReaderBuilder read = EasyExcel.read(file.getInputStream(), QuestionImportBo.class, new QuestionImportBoImportListener(list));
        read.ignoreEmptyRow(true);
        read.headRowNumber(2);
        read.autoTrim(true);
        read.autoCloseStream(true);
        read.sheet().doReadSync();
        Iterator<QuestionImportBo> iterator = list.iterator();
        while (iterator.hasNext()) {
            QuestionImportBo importBo = iterator.next();
            if (StringUtils.isBlank(importBo.getQuestionTile()) || StringUtils.isBlank(importBo.getQuestionType()) || StringUtils.isBlank(importBo.getCorrectOption())) {
                rowIsIncorrect.add(importBo.getRowIndex());
                iterator.remove();
            }
        }
        List<String> titles = list.stream().map(QuestionImportBo::getQuestionTile).collect(Collectors.toList());
        List<TkQuestionnaire> questionnaires = questionnaireService.getByTitle(shId, titles);
        if (CollUtil.isNotEmpty(questionnaires)) {
            Map<String, Integer> questMap = list.stream().collect(Collectors.toMap(QuestionImportBo::getQuestionTile, QuestionImportBo::getRowIndex));
            List<Integer> rowIndex = questionnaires.stream().map(e -> questMap.getOrDefault(e.getTitle(), 0)).collect(Collectors.toList());
            throw new ValidateException("第" + StringUtils.join(rowIndex, ",") + "行题目已存在！");
        }
        //保存文件路径,不能就返回null
        saveFile(file, shId);
        String fileKey = UUIDGen.getUUID();
        // 只缓存导入落库需要的字段（见 ImportCacheJsonUtils），避免整份表单元数据撑成大 key
        redisUtil.set(fileKey, ImportCacheJsonUtils.toJson(list), 600);
        map.put("allRowCount", list.size());
        map.put("rowIsIncorrect", rowIsIncorrect);
        map.put("saveFilePath", fileKey);
        return map;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> importQuestion(String filePath, Integer shId, Integer questionnaireId) {
        Object cache = redisUtil.get(filePath);
        List<QuestionImportBo> data;
        if (cache != null) {
            try {
                data = JSON.parseArray(cache.toString(), QuestionImportBo.class);
            } catch (JSONException e) {
                // 旧版缓存里可能残留 $ref 引用标记，读不回来时提示重新上传，而不是把底层解析异常抛给前端
                throw new ValidateException("导入预检数据已损坏，请重新上传文件后再导入！");
            }
        } else {
            return null;
        }
        //保存题目，拿到questionId
        List<TkQuestionnaireQuestions> questionsList = data.stream().map(e -> buildQuestion(e, shId, questionnaireId)).collect(Collectors.toList());
        questionnaireService.batchAddQuestion(questionsList);
        Map<Integer, TkQuestionnaireQuestions> questionsMap = questionsList.stream().collect(Collectors.toMap(TkQuestionnaireQuestions::getSortOrder, e -> e));
        List<TkQuestionnaireOptions> allOptions = new ArrayList<>();
        //保存选择题型选项
        for (QuestionImportBo importBo : data) {
            TkQuestionnaireQuestions questions = questionsMap.get(importBo.getRowIndex());
            //单选和多选需要生成选项信息
            if (questions.isSelectQuestion()) {
                List<TkQuestionnaireOptions> options = importBo.getOptions().stream().map(e -> {
                    TkQuestionnaireOptions option = new TkQuestionnaireOptions();
                    option.setCorrect(e.isCorrect());
                    option.setQuestionId(questions.getId());
                    option.setOption(e.getOption());
                    option.setShId(shId);
                    return option;
                }).collect(Collectors.toList());
                allOptions.addAll(options);
            }
        }
        questionnaireService.batchAddOptions(allOptions);
        //更新题目正确选项
        Map<Integer, List<TkQuestionnaireOptions>> quetionOptionMap = allOptions.stream().collect(Collectors.groupingBy(TkQuestionnaireOptions::getQuestionId));
        List<TkQuestionnaireQuestions> needUpdate = questionsList.stream().filter(e -> quetionOptionMap.containsKey(e.getId())).peek(e -> e.setCorrectOptions(quetionOptionMap.get(e.getId()).stream().filter(TkQuestionnaireOptions::getCorrect).map(o -> o.getId().toString()).collect(Collectors.joining(",")))).collect(Collectors.toList());
        questionnaireService.batchUpdateQuestion(needUpdate);
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("importCount", data.size());
        redisUtil.del(filePath);
        return resultMap;
    }

    private TkQuestionnaireQuestions buildQuestion(QuestionImportBo questionImportBo, Integer shId, Integer questionnaireId) {
        TkQuestionnaireQuestions questions = new TkQuestionnaireQuestions();
        questions.setShId(shId);
        questions.setQuestionTitle(questionImportBo.getQuestionTile());
        questions.setQuestionnaireId(questionnaireId);
        questions.setAnswerNum(questionImportBo.getAnswerNum());
        questions.setSortOrder(questionImportBo.getRowIndex());
        questions.setQuestionType(questionImportBo.getQuestionTypeValue());
        // 答案解析与页面编辑一致：内容上传 COS，库内存 .txt URL
        if (StringUtils.isNotBlank(questionImportBo.getAnalysis())) {
            questions.setAnalysis(cosClientUtils.uploadContent(questionImportBo.getAnalysis(), shId));
        } else {
            questions.setAnalysis("");
        }
        questions.setKeywords(questionImportBo.getKeywords());
        questions.setCorrectOptions(questionImportBo.getCorrectOption());
        return questions;
    }

    /**
     * 上传导入文件到 COS 留档（预览通过后由缓存键重放数据，文件仅存档）
     */
    private void saveFile(MultipartFile file, Integer shId) throws IOException {
        String filename = file.getOriginalFilename();
        String extension = FilenameUtils.getExtension(filename);
        cosClientUtils.uploadFile(file.getBytes(), shId, CosFilePathEnum.EXCEL, extension);
    }
}
