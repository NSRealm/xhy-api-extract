package com.shy.db.service;

import com.shy.common.dto.ApplyUserDto;

/**
 * 入会申请导出服务 — 处理申请记录的 Excel 导出
 *
 * @author : lxl
 * @since : 2020/8/6
 */
public interface UserApplyExportService {

    /**
     * 按条件导出申请列表（含表单字段）
     */
    String export(ApplyUserDto applyUserDto);

    /**
     * 申请记录全量导出
     */
    String export(Integer shId, String saveKey);

    /**
     * 导出任职申请记录
     */
    String exportOffers(ApplyUserDto applyUserDto);
}
