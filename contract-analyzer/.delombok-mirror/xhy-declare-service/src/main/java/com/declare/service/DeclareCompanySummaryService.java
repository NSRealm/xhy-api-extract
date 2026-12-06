package com.declare.service;

import com.shy.common.auth.entity.XhyPrincipal;
import com.declare.entity.vo.CompanySummaryConfigVo;
import com.declare.entity.vo.CompanySummaryDownloadVo;
import com.declare.entity.vo.CompanySummaryPageVo;
import com.declare.entity.vo.CompanySummaryTemplateVo;

import java.util.List;

/**
 * 项目申报单位审核汇总表：模版配置、看板、下载、提交
 *
 * @since 2026-11-25
 */
public interface DeclareCompanySummaryService {

    /**
     * 看板分页：单位维度按申报记录的审核单位分组，数据库分页
     *
     * @param companyIds 审核单位id集合（前端按单位名搜索后传逗号串），为空表示不按单位过滤
     * @param status     汇总表状态：null/0 全部、1 已提交、2 待提交
     */
    CompanySummaryPageVo page(Integer shId, Long declarationId, Long nodeId, List<Long> companyIds, Integer status,
                              Integer page, Integer size);

    /**
     * 取某个单位审核节点配置的汇总表模版，未配置返回 null
     */
    CompanySummaryTemplateVo getTemplate(Integer shId, Long declarationId, Long nodeId);

    /**
     * 保存（新增或替换）某个单位审核节点的汇总表模版
     *
     * @return 模版id
     */
    Long saveTemplate(Integer shId, Long declarationId, Long nodeId, String docName, String docUrl);

    /**
     * 删除某个单位审核节点的汇总表模版（解除节点关联并逻辑删除模版）
     */
    void deleteTemplate(Integer shId, Long declarationId, Long nodeId);

    /**
     * MMS 配置：该申报主题下配了汇总表模版的单位审核节点 + 本单位提交状态
     */
    List<CompanySummaryConfigVo> config(Integer shId, Long declarationId, Long companyId);

    /**
     * 按模版 + 当前数据实时生成本单位汇总表 Word
     *
     * @param reviewStatus  审核状态筛选：null/空 全部、0 待审核、1 已审核
     * @param auditedStatus 审核结论（reviewStatus=1 时生效）：1 通过、2 退回/拒绝
     */
    CompanySummaryDownloadVo downloadWord(Integer shId, Long declarationId, Long nodeId, Long companyId,
                                          Integer reviewStatus, Integer auditedStatus);

    /**
     * 提交（覆盖）本单位盖章汇总表
     */
    void submit(Integer shId, Long declarationId, Long nodeId, Long companyId, String fileName, String fileUrl,
                Long userId, String userName);

    /**
     * 提交「批量下载盖章件」导出任务：异步打包，完成后到导出列表下载
     */
    boolean submitExportTask(Integer shId, Long declarationId, Long nodeId, List<Long> companyIds, XhyPrincipal principal);

    /**
     * 导出任务执行：打包已提交的盖章件（交给 COS 异步压缩，回调更新任务结果）
     *
     * @return COS 压缩产物地址
     */
    String exportSummaryZip(Integer shId, Long declarationId, Long nodeId, List<Long> companyIds, Long taskId);

}
