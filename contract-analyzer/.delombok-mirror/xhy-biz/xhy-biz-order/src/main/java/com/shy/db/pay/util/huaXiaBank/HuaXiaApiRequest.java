package com.shy.db.pay.util.huaXiaBank;

import cn.hutool.core.date.DateUtil;
import java.util.Date;

/**
 * @author lxl
 * @Description
 * @createTime 2023年11月03日 09:33:00
 */
public class HuaXiaApiRequest {
    private String pcsDate = DateUtil.format(new Date(), "yyyyMMddHHmmss");

    public HuaXiaApiRequest() {
    }

    public String getPcsDate() {
        return this.pcsDate;
    }

    public void setPcsDate(final String pcsDate) {
        this.pcsDate = pcsDate;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof HuaXiaApiRequest)) return false;
        final HuaXiaApiRequest other = (HuaXiaApiRequest) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$pcsDate = this.getPcsDate();
        final Object other$pcsDate = other.getPcsDate();
        if (this$pcsDate == null ? other$pcsDate != null : !this$pcsDate.equals(other$pcsDate)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof HuaXiaApiRequest;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $pcsDate = this.getPcsDate();
        result = result * PRIME + ($pcsDate == null ? 43 : $pcsDate.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "HuaXiaApiRequest(pcsDate=" + this.getPcsDate() + ")";
    }
}
