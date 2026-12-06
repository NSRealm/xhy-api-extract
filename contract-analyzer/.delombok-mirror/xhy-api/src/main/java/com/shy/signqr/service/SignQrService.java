package com.shy.signqr.service;

import com.shy.common.dto.SignQrCreateDto;

import java.util.Map;

/**
 * 扫码签名：PC 出码/轮询，小程序提交签名图。
 */
public interface SignQrService {

    /**
     * 创建签名码。
     *
     * @param shId   协会 id
     * @param userId 创建人（管理员与会员共用 user id，手机端必须本人扫码）
     * @param dto    业务上下文
     * @return ticket、qrUrl、expireSeconds
     */
    Map<String, Object> create(Integer shId, Long userId, SignQrCreateDto dto);

    /**
     * PC 轮询签名状态。
     *
     * @param ticket 票据
     * @param shId   协会 id
     * @param userId 创建人
     * @return status、signUrl、expireSeconds
     */
    Map<String, Object> status(String ticket, Integer shId, Long userId);

    /**
     * 小程序打开签名页时标记已扫码。
     *
     * @param ticket 票据
     * @param userId 当前用户
     */
    void scan(String ticket, Long userId);

    /**
     * 小程序提交签名图。
     *
     * @param ticket  票据
     * @param signUrl 签名图 COS 地址
     * @param userId  当前用户
     */
    void submit(String ticket, String signUrl, Long userId);
}
