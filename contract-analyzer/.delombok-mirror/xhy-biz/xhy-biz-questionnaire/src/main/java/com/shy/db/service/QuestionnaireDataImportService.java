package com.shy.db.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

/**
 * 问卷题目导入：题目预览校验 + 落库。
 * 由 xhy-api 装配层 DataImportService 按业务拆出，归位问卷域。
 *
 * @author : lxl
 * @since : 2020/10/23
 */
public interface QuestionnaireDataImportService {

    Map<String, Object> previewQuestion(MultipartFile file, Integer shId, Integer questionnaireId) throws IOException;

    Map<String, Object> importQuestion(String filePath, Integer shId, Integer questionnaireId);
}
