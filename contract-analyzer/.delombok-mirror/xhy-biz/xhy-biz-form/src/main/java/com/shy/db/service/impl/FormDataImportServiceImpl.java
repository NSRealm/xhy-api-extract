package com.shy.db.service.impl;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.read.builder.ExcelReaderBuilder;
import com.shy.db.bo.listener.FormImportListener;
import com.shy.db.dto.FormImportDto;
import com.shy.db.entity.XhyFormField;
import com.shy.db.service.FormDataImportService;
import com.shy.db.service.FormService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 表单数据导入：按表单字段模板校验并导入填报记录。
 * 由 xhy-api 装配层 DataImportServiceImpl 按业务拆出归位表单域。
 *
 * @author : lxl
 * @since : 2020/10/23
 */
@Service
public class FormDataImportServiceImpl implements FormDataImportService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(FormDataImportServiceImpl.class);
    @Autowired
    private FormService formService;

    @Override
    public void importForm(Integer shId, Long formId, MultipartFile file, Long pageId) throws IOException {
        List<XhyFormField> fields = formService.getFields(shId, formId, false);
        Set<String> existNames = fields.stream().map(XhyFormField::getFieldName).collect(Collectors.toSet());
        ExcelReaderBuilder read = EasyExcel.read(file.getInputStream(), FormImportDto.class, new FormImportListener(formService, existNames, shId, formId, pageId));
        read.headRowNumber(1);
        read.autoTrim(true);
        read.autoCloseStream(true);
        read.sheet().doReadSync();
    }
}
