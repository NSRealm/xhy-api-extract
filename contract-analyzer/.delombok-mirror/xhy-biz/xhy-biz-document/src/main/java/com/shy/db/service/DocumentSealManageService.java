package com.shy.db.service;

import com.shy.db.vo.AsignSealListVo;
import org.springframework.web.multipart.MultipartFile;

/**
 * 印章管理（二期）：上传 / 列表 / 删除。
 * <p>
 * 印章**不落本地库**：名称、状态、图片、可用印人全部实时查爱签（图片地址还带鉴权、7 天失效）。
 * 本地只有模板表上的 {@code asign_seal_id}（"哪个模板用哪枚"）。
 */
public interface DocumentSealManageService {

    /** 印章列表（接口 5）：实时查爱签 + 本地模板引用计数 */
    AsignSealListVo getSealList(Integer shId, Long userId);

    /**
     * 上传印章（接口 6）：校验图片 → 传文件 → 建章 → 给经办人用印权（失败补偿删章）。
     *
     * @return 爱签印章ID
     */
    String saveSealUpload(Integer shId, Long userId, String sealName, MultipartFile file);

    /** 删除印章（接口 7）：被模板引用时拒绝 */
    void removeSeal(Integer shId, Long userId, String asignSealId);
}
