package com.shy.db.spi.backup;

import com.shy.common.dto.export.DataBackUpDto;
import com.shy.common.vo.DataBackUpNumRespVo;

/**
 * 全量数据备份贡献者契约：kernel 侧 DataBackupService 编排器按域分发备份导出与数据量统计。
 * 各域实现本契约（按 backUpDto 开关自判，导出写入各自 tempKey 子目录），kernel 不反向依赖任何业务域。
 */
public interface DataBackupContributorSpi {

    /**
     * 导出本域数据到备份临时目录（按 dto 开关自判；无数据时静默跳过或由域内吞 ValidateException）
     *
     * @param dto     备份请求（含各分支导出开关与时间范围）
     * @param taskId  导出任务 id（透传域导出方法）
     * @param tempKey COS 临时目录前缀（如 shy/2026-08/624/zipTemp/1/save/）
     * @param adminId 操作管理员（会费/订单导出需要）
     */
    default void export(DataBackUpDto dto, Long taskId, String tempKey, Long adminId) {
    }

    /**
     * 统计本域待备份数据量（直接写入 sink 对应字段；不参与的字段不动）
     */
    default void count(DataBackUpDto dto, DataBackUpNumRespVo sink) {
    }
}
