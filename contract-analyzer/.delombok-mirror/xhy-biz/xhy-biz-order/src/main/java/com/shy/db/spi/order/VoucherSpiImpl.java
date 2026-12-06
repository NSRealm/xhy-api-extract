package com.shy.db.spi.order;

import com.shy.db.entity.XhyVoucher;
import com.shy.db.entity.XhyVoucherRecord;
import com.shy.db.enums.SignUpTypeEnum;
import com.shy.db.enums.VoucherTypeEnum;
import com.shy.db.service.VoucherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * VoucherSpi 适配器 —— 委托 VoucherService。
 * 放在 xhy-db 装配层，xhy-biz-signup 不应感知此实现。
 */
@Component
public class VoucherSpiImpl implements VoucherSpi {

    @Autowired
    private VoucherService voucherService;

    @Override
    public void useVouchers(Map<Long, Long> voucherNumMap) {
        voucherService.useVouchers(voucherNumMap);
    }

    @Override
    public void recoverVoucherRecord(Long requestId, @Nullable List<Long> signUserIds, @Nullable Long optUserId) {
        voucherService.recoverVoucherRecord(requestId, signUserIds, optUserId);
    }

    @Override
    public void updateNotifyIdByRequestId(Long requestId, Integer notifyId) {
        voucherService.updateNotifyIdByRequestId(requestId, notifyId);
    }

    @Override
    public List<SignUpVoucherBo> getUsefulVouchers(List<Long> voucherIds, Integer signUpType, Long subjectId, Integer shId) {
        // 报名类型 -> 券类型下沉到实现侧，signup 不感知 VoucherTypeEnum
        Integer type = VoucherTypeEnum.getBySignUpTypeEnum(SignUpTypeEnum.getByType(signUpType)).getKey();
        return voucherService.getUsefulVouchers(voucherIds, type, subjectId, shId)
                .stream().map(this::toBo).collect(Collectors.toList());
    }

    @Override
    public void addVoucherRecords(List<SignUpVoucherUseBo> uses, Map<Long, SignUpVoucherBo> voucherMap,
                                  Long requestId, Long loginUserId) {
        voucherService.addVoucherRecords(uses, voucherMap, requestId, loginUserId);
    }

    @Override
    public void releaseVoucherBySignUsers(List<Long> signUpUserIds, @Nullable Long optUserId) {
        voucherService.releaseVoucherBySignUsers(signUpUserIds, optUserId);
    }

    @Override
    public List<VoucherRecordInfo> queryHeldRecords(List<Long> signUpUserIds) {
        // 报名域只认跨域投影，实体到投影的转换收在适配层
        return voucherService.queryHeldRecordsBySignUpUserIds(signUpUserIds).stream()
                .map(this::toRecordInfo).collect(Collectors.toList());
    }

    @Override
    public void attachVoucherRecordRequest(List<Long> signUpUserIds, Long requestId) {
        voucherService.attachVoucherRecordRequest(signUpUserIds, requestId);
    }

    /**
     * XhyVoucher 实体 -> 跨域投影 BO（仅保留报名校验/核销所需字段）
     */
    private SignUpVoucherBo toBo(XhyVoucher voucher) {
        SignUpVoucherBo bo = new SignUpVoucherBo();
        bo.setId(voucher.getId());
        bo.setType(voucher.getType());
        bo.setSubjectId(voucher.getSubjectId());
        bo.setOwnerType(voucher.getOwnerType());
        bo.setOwnerId(voucher.getOwnerId());
        bo.setAmount(voucher.getAmount());
        bo.setQuantity(voucher.getQuantity());
        bo.setUsedQuantity(voucher.getUsedQuantity());
        return bo;
    }

    @Override
    public List<VoucherRecordInfo> queryRecordWithVoucherInfo(Long requestId) {
        return voucherService.queryRecordWithVoucherInfo(requestId);
    }

    /**
     * XhyVoucherRecord 实体 -> 跨域投影（仅保留报名域还原已选券所需字段）
     */
    private VoucherRecordInfo toRecordInfo(XhyVoucherRecord record) {
        VoucherRecordInfo info = new VoucherRecordInfo();
        info.setId(record.getId());
        info.setVoucherId(record.getVoucherId());
        info.setSignUpUserId(record.getSignUpUserId());
        info.setDeductionAmount(record.getDeductionAmount());
        info.setBeneficiaryUserId(record.getBeneficiaryUserId());
        info.setUseQuantity(record.getUseQuantity());
        info.setUseStatus(record.getUseStatus());
        info.setUseTime(record.getUseTime());
        return info;
    }

    @Override
    public SignUpVoucherBo getById(Long voucherId) {
        XhyVoucher voucher = voucherService.getById(voucherId);
        return voucher == null ? null : toBo(voucher);
    }

    @Override
    public List<SignUpVoucherBo> getByIds(List<Long> voucherIds) {
        // 统一把订单域实体转换为报名域投影，批量入口因此无需逐券跨域读取。
        return voucherService.getByIds(voucherIds).stream().map(this::toBo).collect(Collectors.toList());
    }
}
