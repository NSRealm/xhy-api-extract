package com.shy.db.service;

import com.shy.common.dto.FormSignComposeDto;

/**
 * 模板签署：读取承诺书模板、合成带签名的 PDF。
 */
public interface FormSignService {

    /**
     * 读取并过滤字段配置的模板 HTML。
     *
     * @param shId    协会 id
     * @param fieldId 模板签署字段 id
     * @return 白名单过滤后的模板 HTML
     */
    String getSignTemplate(Integer shId, Long fieldId);

    /**
     * 把签名图写入模板签名区并合成 PDF，上传 COS 后返回文件地址。
     *
     * @param dto    合成入参
     * @param shId   协会 id
     * @param userId 当前登录用户 id，用于校验签名图归属
     * @return 合成后的 PDF 地址
     */
    String composeSign(FormSignComposeDto dto, Integer shId, Long userId);
}
