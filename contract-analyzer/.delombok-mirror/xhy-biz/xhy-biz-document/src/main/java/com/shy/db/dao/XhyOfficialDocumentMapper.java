package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyOfficialDocument;
import com.shy.db.vo.DocumentDetailVo;
import com.shy.db.vo.DocumentListVo;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

public interface XhyOfficialDocumentMapper extends CustomerMapper<XhyOfficialDocument> {

    /**
     * 发文列表（限秘书处管理员）。
     * <p>
     * 不传 status → 只出流程侧状态 {@code in (1,2,3,4,5)}；传 status=0（草稿）时**追加 apply_user=当前用户**
     * —— 管理员也看不到别人的草稿，与详情/预览的草稿守卫同一口径。
     */
    List<DocumentListVo> selectDocumentList(@Param("shId") Integer shId,
                                            @Param("keyword") String keyword,
                                            @Param("status") Integer status,
                                            @Param("currentUserId") Long currentUserId);

    /**
     * 我的申请记录：只查本人拟稿（含草稿），走 idx_sh_apply_user。
     * 与列表分开写，避免「默认过滤草稿」的口径互相污染。
     */
    List<DocumentListVo> selectMyRecordList(@Param("shId") Integer shId,
                                            @Param("applyUser") Long applyUser,
                                            @Param("status") Integer status);

    /** 详情：草稿守卫直接写进 SQL，别人的草稿取不到行（管理员也不例外） */
    DocumentDetailVo selectDocumentDetail(@Param("shId") Integer shId,
                                          @Param("id") Long id,
                                          @Param("applyUser") Long applyUser);

    /**
     * 建议文号取数：同协会、未删、以模板前缀开头、且不是删除墓碑（不含 #del）的最近一条。
     */
    String selectLastDocNo(@Param("shId") Integer shId, @Param("prefix") String prefix);

    /** 模板被引用计数（含草稿），删模板前拦截用 */
    int countByTemplateId(@Param("shId") Integer shId, @Param("templateId") Long templateId);

    /** 「我的待办」按事由搜索：只返回匹配的 processId（引擎侧再按待办条件筛） */
    List<Long> searchProcessIdsByApplySubject(@Param("shId") Integer shId,
                                              @Param("applySubject") String applySubject);

    /**
     * 首次提交占位：status 0→1 并落定模板。
     * 返回 0 行 = 状态已被别的请求改过（并发提交/已被撤回），调用方抛「公文状态已变更」。
     */
    int updateFirstSubmit(@Param("shId") Integer shId,
                          @Param("id") Long id,
                          @Param("applyUser") Long applyUser,
                          @Param("templateId") Long templateId);

    /**
     * 驳回重提占位：只改 template_id。
     * 守卫用 process_id 而不仅 status —— 同时挡住并发撤回（撤回会把 process_id 置 0）。
     */
    int updateResubmit(@Param("shId") Integer shId,
                       @Param("id") Long id,
                       @Param("applyUser") Long applyUser,
                       @Param("processId") Long processId,
                       @Param("templateId") Long templateId);

    /**
     * 首次提交后回填 process_id：**守卫只能用 process_id=0**。
     * 极简流程（START→END）在 start() 返回前就走完审批（status 已变 2），用 status=1 会 0 行、process_id 永久为 0。
     */
    int updateProcessId(@Param("shId") Integer shId,
                        @Param("id") Long id,
                        @Param("processId") Long processId);

    /** 撤回：status 1→0 且清 process_id（守卫 status=1 + 本人） */
    int updateCancelled(@Param("shId") Integer shId,
                        @Param("id") Long id,
                        @Param("applyUser") Long applyUser);

    /** 删除草稿：连同文号改写为墓碑值（uk_sh_docno 不含 deleted，不改写则删掉的号永久占唯一键） */
    int updateDocNoTombstone(@Param("shId") Integer shId,
                             @Param("id") Long id,
                             @Param("applyUser") Long applyUser,
                             @Param("tombstoneDocNo") String tombstoneDocNo);

    /** 盖章回调定位：回调只带合同号、没有 sh_id，必须能直接命中一行 */
    XhyOfficialDocument selectByAsignContractNo(@Param("asignContractNo") String asignContractNo);

    /**
     * 盖章占位：status IN (2,5) → 4，并清空上次失败原因。
     * 必须早于任何爱签调用，否则并发会各查一遍爱签、各出一遍 PDF。
     * 不写 seal_time：它是「盖章完成时间」，不是发起时间。
     *
     * @param fromFailedOnly true=只认 status=5（续用旧合同转重发），避免并发成功回调已置 2 时又被占位重盖
     */
    int updateSealPlaceholder(@Param("shId") Integer shId, @Param("id") Long id,
                              @Param("fromFailedOnly") boolean fromFailedOnly);

    /**
     * 盖章件补取占位：status=5 且合同号匹配 → 4，保留合同号。
     * 用占位做并发闸门，避免连点/多实例重复下载盖章件、重复上传 COS。
     */
    int updateSealRetrievePlaceholder(@Param("shId") Integer shId,
                                      @Param("id") Long id,
                                      @Param("asignContractNo") String asignContractNo);

    /** 盖章件保存：回写盖章件地址与完成时间（守卫 status in (4,5)，兼容取件失败后补取） */
    int updateSealSuccess(@Param("asignContractNo") String asignContractNo,
                          @Param("sealPdfUrl") String sealPdfUrl,
                          @Param("sealTime") Date sealTime);

    /** 发起盖章成功：落合同号（回调只能靠它定位，所以必须先写；守卫 status=4） */
    int updateAsignContractNo(@Param("shId") Integer shId,
                              @Param("id") Long id,
                              @Param("asignContractNo") String asignContractNo);

    /** 盖章失败：status→5 + 中文原因（守卫 status=4/5） */
    int updateSealFailed(@Param("asignContractNo") String asignContractNo,
                         @Param("sealFailReason") String sealFailReason);

    /** 盖章失败且合同已废：status→5 + 原因，并清空合同号，停止详情页反复查询 */
    int updateSealFailedAndClearContract(@Param("asignContractNo") String asignContractNo,
                                         @Param("sealFailReason") String sealFailReason);
}
