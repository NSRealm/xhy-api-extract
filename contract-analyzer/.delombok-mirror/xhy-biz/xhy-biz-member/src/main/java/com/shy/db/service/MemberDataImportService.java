package com.shy.db.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

/**
 * 会员数据导入：会员/单位批量导入、任职（报价单）导入、导入模板下载。
 * 由 xhy-api 装配层 DataImportService 按业务拆出，归位会员域。
 *
 * @author : lxl
 * @since : 2020/10/23
 */
public interface MemberDataImportService {

    Map<String, Object> fileImportPreview(MultipartFile file, Integer shId, Integer branchId, Integer startRow, Integer memberType) throws IOException, IllegalAccessException;

    Map<String, Object> fileImport(String filePath, Integer shId, Integer branchId);

    String getMemberImportExcel(Integer shId, Integer memberType);

    Map<String, Object> offerPreview(MultipartFile file, Integer shId, Integer startRow, Integer linkType) throws IOException;

    int offerImport(String filePath, Integer shId);
}
