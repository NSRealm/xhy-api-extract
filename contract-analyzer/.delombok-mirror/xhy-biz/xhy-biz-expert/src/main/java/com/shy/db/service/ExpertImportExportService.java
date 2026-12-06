package com.shy.db.service;

import com.shy.common.bo.ExpertExportBo;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

/**
 * 专家导入导出
 */
public interface ExpertImportExportService {

    List<String> importExpert(MultipartFile file, Integer shId) throws IOException;

    /**
     * 按专家类型导入：模板字段取该类型的人员类型资料 + 全局专家属性页，所有行只归入该类型。
     *
     * @param actorTypeId 人员类型 id；0/空 = 默认专家类型
     */
    List<String> importExpert(MultipartFile file, Integer shId, Long actorTypeId) throws IOException;

    String getExcelTemplate(Integer shId);

    /**
     * 按专家类型生成导入模板；0/空 = 默认专家类型（沿用全局专家表单）
     */
    String getExcelTemplate(Integer shId, Long actorTypeId);

    /**
     * 专家库导出（提交异步导出任务）。
     *
     * @param exportBo 导出参数：沿用专家库列表的搜索条件（关键字/分类/更多搜索/专家类型），
     *                 actorTypeId 非默认类型查归属，默认类型（{@code 0}）是"没有被归到其它类型"的人，
     *                 传 null 表示不按类型筛（与改动前一致）
     */
    void exportExpert(ExpertExportBo exportBo, Long userId);

    void exportExpertWithDefinitePath(Integer shId, List<Long> expertIds, String keyword, Integer tagId, Boolean needAttachments,
                                      String saveKey, Long taskId);
}
