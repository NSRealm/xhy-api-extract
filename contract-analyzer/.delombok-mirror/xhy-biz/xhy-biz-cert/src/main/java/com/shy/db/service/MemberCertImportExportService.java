package com.shy.db.service;

import com.shy.db.bo.CertSearchBo;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * 会员证书导入导出域。
 * <p>
 * 职责包括：证书实例 Excel 导出、证书图片批量导出、导入模板下载、
 * 导入预览与确认落库。不含实例日常 CRUD（见 {@link MemberCertService}）。
 */
public interface MemberCertImportExportService {

    String exportMemberCert(Integer shId, Integer certId);

    String exportCertImage(CertSearchBo searchBo, Long taskId);

    String getCertExcel(Integer certId, Integer shId);

    /**
     * 证书导入预检：按**用户选定的证书模板**解析 Excel，返回将导入/跳过的条数。
     * <p>
     * 模板由前端显式选择，不再从 Excel 的 sheet 名反查（历史上 sheet 名即证书名，
     * 用户改过 sheet 名或换模板就会失败）。
     *
     * @param file   上传的 Excel
     * @param shId   租户
     * @param certId 选定的证书模板
     * @return importDataId / 条数统计
     */
    Map<String, Object> importMemberCertPreview(MultipartFile file, Integer shId, Integer certId);

    void importExcelData(String importDataId, Integer shId);

    String getCertPdf(Integer shId, Long memberCertId);
}
