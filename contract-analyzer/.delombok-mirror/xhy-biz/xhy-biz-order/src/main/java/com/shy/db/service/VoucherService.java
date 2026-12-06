package com.shy.db.service;

import com.shy.common.entity.ApiPageInfo;
import com.shy.db.dto.VoucherGivenDto;
import com.shy.db.spi.order.VoucherRecordInfo;
import com.shy.db.entity.*;
import com.shy.db.spi.order.SignUpVoucherBo;
import com.shy.db.spi.order.SignUpVoucherUseBo;
import com.shy.db.vo.VoucherRespVo;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Map;

/**
 * 代金券服务接口
 * @author: system
 */
public interface VoucherService {

    /**
     * 根据id获取代金券
     */
    XhyVoucher getById(Long id);

    /**
     * 根据多个 id 获取代金券。
     */
    List<XhyVoucher> getByIds(List<Long> ids);

    /**
     * 根据ids获取代金券
     */
    List<XhyVoucher> getUsefulVouchers(List<Long> ids, Integer type, Long subjectId, Integer shId);


    /**
     * 发放代金券。ownerType=0 发给单位，缺省或 1 发给个人。
     */
    void givenToUser(VoucherGivenDto dto, Long optUserId);

    /**
     * 根据职务发放代金券
     */
    void givenByJob(VoucherGivenDto dto, Long optUserId);

    /**
     * 使用代金券
     */
    void useVouchers(Map<Long, Long> voucherNumMap);

    /**
     * 删除代金券
     */
    void deleteVoucher(Long voucherId, Long optUserId, Integer shId);

    /**
     * 修改代金券所有人
     */
    void changeVoucherOwner(Long voucherId, Long newOwnerId, Integer newOwnerType, Long optUserId, Integer shId);

    /**
     * 分页查询代金券列表
     */
    ApiPageInfo<VoucherRespVo> getVoucherList(Integer shId, Integer page, Integer size,
                                              Integer type, Long subjectId, Integer ownerType, Long ownerId,
                                              String keyword);

    /**
     * 查询可用代金券列表（考虑有效期和剩余数量）。
     * registerCompanyId 有值时额外返回该单位的单位券，不要求查询人属于这个单位。
     * includeOwnedCompany 为 true 且查个人时，额外返回查询人所属单位的单位券，仅供「我的代金券」展示。
     * holdSignUserId 有值时，把该预报名已经占用的券也放进结果，修改时才能看到并改选。
     */
    ApiPageInfo<XhyVoucher> getAvailableVoucherList(Integer shId, Integer page, Integer size,
                                               Integer type, Long subjectId, Integer ownerType, Long ownerId,
                                               Long registerCompanyId, Boolean includeOwnedCompany, Long holdSignUserId);

    /**
     * 增加代金券使用记录（SPI 简化入参，供 signup 域经 VoucherSpi 调用）。
     * 由调用方汇总原始应付金额（originFee），本方法负责计算实际抵扣金额并落库。
     *
     * @param uses        券使用记录参数列表
     * @param voucherMap  券投影映射（voucherId -> 券信息，提供 type/subjectId/amount）
     * @param requestId   报名请求 ID
     * @param loginUserId 操作人用户 ID
     */
    void addVoucherRecords(List<SignUpVoucherUseBo> uses, Map<Long, SignUpVoucherBo> voucherMap,
                           Long requestId, Long loginUserId);

    /**
     * 按报名人员退回已核销、尚未挂到报名请求上的代金券。
     */
    void releaseVoucherBySignUsers(List<Long> signUpUserIds, @Nullable Long optUserId);

    /**
     * 按报名人员批量查询当前仍占用的核销记录（已核销未撤销，按核销时间倒序）。
     * xhy_sign_up_user 不存券 id，预报名改券、换人和待报名池回显都靠这些记录还原原券。
     */
    List<XhyVoucherRecord> queryHeldRecordsBySignUpUserIds(List<Long> signUpUserIds);

    /**
     * 把预报名阶段已核销的券记录挂到正式报名请求上。
     */
    void attachVoucherRecordRequest(List<Long> signUpUserIds, Long requestId);

    /**
     * 根据requestId更新代金券记录的notifyId
     * @param requestId
     * @param notifyId
     */
    void updateNotifyIdByRequestId(Long requestId, Integer notifyId);

    /**
     * 报名取消后 恢复代金券次数
     * @param requestId 报名requestId
     * @param optUserId 操作人
     * @param signUpUserIds signUpUser表id
     */
    void recoverVoucherRecord(Long requestId, @Nullable List<Long> signUpUserIds, @Nullable Long optUserId);

    /**
     * 根据requestId查询代金券记录 携带优惠券信息
     * @param requestId
     * @return
     */
    List<VoucherRecordInfo> queryRecordWithVoucherInfo(Long requestId);
}
