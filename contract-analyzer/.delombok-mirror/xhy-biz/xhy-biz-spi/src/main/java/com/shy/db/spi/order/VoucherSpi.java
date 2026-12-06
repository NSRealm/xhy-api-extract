package com.shy.db.spi.order;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Map;

/**
 * 代金券 SPI —— 供 signup 等业务域调用。
 * 由 xhy-db 装配层注入实现（委托 VoucherService）。
 */
public interface VoucherSpi {

    /**
     * 使用代金券（核销）。
     *
     * @param voucherNumMap key=voucherId, value=使用张数
     */
    void useVouchers(Map<Long, Long> voucherNumMap);

    /**
     * 报名取消后恢复代金券次数。
     *
     * @param requestId     报名请求 id
     * @param signUserIds   报名用户 id 列表，null 表示恢复该请求下全部用户的代金券
     * @param optUserId     操作人 userId
     */
    void recoverVoucherRecord(Long requestId, @Nullable List<Long> signUserIds, @Nullable Long optUserId);

    /**
     * 根据 requestId 更新代金券记录的 notifyId（支付后关联）。
     */
    void updateNotifyIdByRequestId(Long requestId, Integer notifyId);

    /**
     * 查询报名可用的有效代金券（按报名类型过滤）。
     * 券类型转换（报名类型 -> 券类型）下沉到实现侧，避免 signup 依赖 VoucherTypeEnum。
     *
     * @param voucherIds 待校验的券 ID 列表
     * @param signUpType 报名类型（SignUpTypeEnum 的 type 值）
     * @param subjectId  关联业务 ID
     * @param shId       商会 ID
     * @return 有效券投影列表
     */
    List<SignUpVoucherBo> getUsefulVouchers(List<Long> voucherIds, Integer signUpType, Long subjectId, Integer shId);

    /**
     * 写入代金券使用记录（报名核销）。
     * 由 signup 侧汇总原始应付金额后传入，实现侧负责计算实际抵扣金额并落库。
     *
     * @param uses       券使用记录参数列表
     * @param voucherMap 券投影映射（voucherId -> 券信息，提供 type/subjectId/amount）
     * @param requestId  报名请求 ID
     * @param loginUserId 操作人用户 ID
     */
    void addVoucherRecords(List<SignUpVoucherUseBo> uses, Map<Long, SignUpVoucherBo> voucherMap,
                           Long requestId, Long loginUserId);

    /**
     * 按报名人员退回已核销、尚未挂到报名请求上的代金券。
     */
    void releaseVoucherBySignUsers(List<Long> signUpUserIds, @Nullable Long optUserId);

    /**
     * 按报名人员批量查询当前仍占用的券记录（已核销未撤销）。
     * xhy_sign_up_user 不存券 id，预报名改券、换人和待报名池回显都靠这些记录还原原券。
     */
    List<VoucherRecordInfo> queryHeldRecords(List<Long> signUpUserIds);

    /**
     * 把预报名阶段已核销的券记录挂到正式报名请求上。
     */
    void attachVoucherRecordRequest(List<Long> signUpUserIds, Long requestId);

    /**
     * 根据 requestId 查询代金券使用记录（携带券信息）。
     * 返回跨域投影 {@link VoucherRecordInfo}，供报名订单详情展示。
     *
     * @param requestId 报名请求 ID
     * @return 券使用记录列表
     */
    List<VoucherRecordInfo> queryRecordWithVoucherInfo(Long requestId);

    /**
     * 按 ID 查代金券（含抵扣金额 amount）。
     */
    SignUpVoucherBo getById(Long voucherId);

    /**
     * 按 ID 批量查代金券，预览场景用于替代逐人单查。
     */
    List<SignUpVoucherBo> getByIds(List<Long> voucherIds);
}
