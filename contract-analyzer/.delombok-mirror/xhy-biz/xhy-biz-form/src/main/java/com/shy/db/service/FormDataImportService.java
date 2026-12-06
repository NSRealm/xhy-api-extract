package com.shy.db.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * 表单数据导入：按表单字段模板导入填报记录。
 * 由 xhy-api 装配层 DataImportService 按业务拆出，归位表单域。
 *
 * @author : lxl
 * @since : 2020/10/23
 */
public interface FormDataImportService {

    void importForm(Integer shId, Long formId, MultipartFile file, Long pageId) throws IOException;
}
