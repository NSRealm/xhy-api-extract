package com.shy.db.service;

import com.shy.db.dto.DocumentPreviewDto;
import com.shy.db.dto.DocumentSaveDto;
import com.shy.db.dto.DocumentSubmitDto;
import com.shy.db.dto.DocumentTemplateSaveDto;
import com.shy.db.entity.XhyOfficialDocument;
import com.shy.db.vo.DocumentDetailVo;
import com.shy.db.vo.DocumentInitVo;
import com.shy.db.vo.DocumentTemplateVo;

import java.util.List;
import java.util.Map;

/**
 * 公文发文（一期）业务入口。
 * <p>
 * 分层：Controller 只做参数校验 + 调本接口 + 包响应；分页、可见性、状态机、流程编排都在这一层。
 * <p>
 * 方法名前缀直接决定读写库路由：读方法一律 get 开头，写方法用 save/update/remove 前缀（remove 显式标 WRITE）。
 */
public interface DocumentService {

    /** 发文列表（接口 1）：仅秘书处管理员；不传 status 只出流程侧状态，传 0 只出本人草稿 */
    Map<String, Object> getDocumentList(Integer shId, Long userId, String keyword, Integer status,
                                        Integer page, Integer size);

    /** 详情（接口 2）：管理员 ∪ 拟稿人 ∪ 当前待办处理人 */
    DocumentDetailVo getDocumentDetail(Integer shId, Long userId, Long id);

    /** 新建/编辑初始化（接口 3）：模板列表 + 默认模板 + 建议文号 + 申请入口可用性 */
    DocumentInitVo getDocumentInit(Integer shId, Long userId, Long templateId, Long applyTemplateId);

    /** 保存草稿/暂存（接口 4）：仅 status=0，或 status=1 且流程停在开始节点 */
    Long saveDocument(Integer shId, Long userId, DocumentSaveDto dto);

    /** 提交（接口 5）：首次提交与驳回重填后重提都走这里，服务端按 processId 分两支 */
    Long submitDocument(Integer shId, Long userId, DocumentSubmitDto dto);

    /** 撤回（接口 6）：仅本人 + 签发中 + 引擎判定可撤回 */
    void cancelDocument(Integer shId, Long userId, Long id);

    /** 预览（接口 7）：未保存也能预览；与出件共用同一套渲染 + 清洗 */
    String getDocumentPreview(Integer shId, Long userId, DocumentPreviewDto dto);

    /** 下载（接口 8）：返回定稿/盖章件地址与附件清单，不打包 zip */
    Map<String, Object> getDocumentDownload(Integer shId, Long userId, Long id);

    /** 删除草稿（接口 9）：文号改墓碑值，释放唯一键 */
    void removeDocument(Integer shId, Long userId, Long id);

    /** 模板列表（接口 10） */
    List<DocumentTemplateVo> getTemplateList(Integer shId);

    /** 模板保存（接口 11）：新增/编辑共用 */
    Long saveTemplate(Integer shId, Long userId, DocumentTemplateSaveDto dto);

    /** 模板删除（接口 12）：被公文引用（含草稿）时拒绝 */
    void removeTemplate(Integer shId, Long userId, Long id);

    /** 重新生成 PDF（接口 13） */
    String updateRegeneratePdf(Integer shId, Long userId, Long id, Long templateId);

    /** 我的申请记录（接口 14）：只返回本人拟稿 */
    Map<String, Object> getMyRecord(Integer shId, Long userId, Integer status, Integer page, Integer size);

    // ──────────────── 流程回调/出件侧使用（非 HTTP 入口） ────────────────

    /** 按 id 取公文（回调里没有 shId，subject_id 即公文 id） */
    XhyOfficialDocument getDocumentById(Long id);

    /** 流程通过（含管理员强制结束并通过）：模板配了章 → 盖章中(4)，否则已签发(2) */
    void updateApprovedFromProcess(Integer shId, Long id);

    /** 流程拒绝：已拒绝(3)，终态 */
    void updateRejectedFromProcess(Integer shId, Long id);

    /** 流程撤回：回草稿(0) 且清 processId */
    void updateCancelledFromProcess(Long id);
}
