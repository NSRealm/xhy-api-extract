package com.shy.db.service;

/**
 * 公文出件：把正文 + 模板渲染成 PDF 并上传 COS，回写 {@code pdf_url}。
 * <p>
 * 幂等：{@code pdf_url} 非空直接返回（正式件一经生成不被覆盖，二期 R17/R10 依赖这一点）。
 * <p>
 * 事务纪律：渲染与 COS 上传都是外部耗时动作，**本接口不持有事务**（调用方也不要在事务里调）。
 */
public interface DocumentPdfService {

    /** 幂等出件：已有 pdf_url 直接返回，否则渲染+上传+回写。出件失败抛可读文案 */
    String getOrCreatePdf(Integer shId, Long docId);
}
