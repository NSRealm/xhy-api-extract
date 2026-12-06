package com.shy.db.dto;

import cn.hutool.core.collection.CollUtil;
import com.shy.db.entity.XhyVoucher;
import java.io.Serializable;
import java.util.Map;

/**
 * 代金券map dto
 * @author ：ZhaoYuhao
 * @date   ：2025/6/3 17:02
 */
public class VoucherMapDto implements Serializable {
    /**
     * Map<代金券id, 代金券对象>
     */
    private Map<Long, XhyVoucher> voucherMap;
    /**
     * Map<代金券id, 需要使用的代金券数量>
     */
    Map<Long, Long> voucherNumMap;

    public boolean isEmpty() {
        return CollUtil.isEmpty(voucherMap) || CollUtil.isEmpty(voucherNumMap);
    }

    /**
     * Map<代金券id, 代金券对象>
     */
    public Map<Long, XhyVoucher> getVoucherMap() {
        return this.voucherMap;
    }

    /**
     * Map<代金券id, 需要使用的代金券数量>
     */
    public Map<Long, Long> getVoucherNumMap() {
        return this.voucherNumMap;
    }

    /**
     * Map<代金券id, 代金券对象>
     */
    public void setVoucherMap(final Map<Long, XhyVoucher> voucherMap) {
        this.voucherMap = voucherMap;
    }

    /**
     * Map<代金券id, 需要使用的代金券数量>
     */
    public void setVoucherNumMap(final Map<Long, Long> voucherNumMap) {
        this.voucherNumMap = voucherNumMap;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof VoucherMapDto)) return false;
        final VoucherMapDto other = (VoucherMapDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$voucherMap = this.getVoucherMap();
        final Object other$voucherMap = other.getVoucherMap();
        if (this$voucherMap == null ? other$voucherMap != null : !this$voucherMap.equals(other$voucherMap)) return false;
        final Object this$voucherNumMap = this.getVoucherNumMap();
        final Object other$voucherNumMap = other.getVoucherNumMap();
        if (this$voucherNumMap == null ? other$voucherNumMap != null : !this$voucherNumMap.equals(other$voucherNumMap)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof VoucherMapDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $voucherMap = this.getVoucherMap();
        result = result * PRIME + ($voucherMap == null ? 43 : $voucherMap.hashCode());
        final Object $voucherNumMap = this.getVoucherNumMap();
        result = result * PRIME + ($voucherNumMap == null ? 43 : $voucherNumMap.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "VoucherMapDto(voucherMap=" + this.getVoucherMap() + ", voucherNumMap=" + this.getVoucherNumMap() + ")";
    }

    public VoucherMapDto(final Map<Long, XhyVoucher> voucherMap, final Map<Long, Long> voucherNumMap) {
        this.voucherMap = voucherMap;
        this.voucherNumMap = voucherNumMap;
    }

    public VoucherMapDto() {
    }
}
