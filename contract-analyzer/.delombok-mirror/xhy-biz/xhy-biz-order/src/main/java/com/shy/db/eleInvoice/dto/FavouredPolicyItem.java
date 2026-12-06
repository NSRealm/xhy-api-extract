package com.shy.db.eleInvoice.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * 优惠策略项
 */
public class FavouredPolicyItem {
    private String id;
    private String dictValue;

    public FavouredPolicyItem(String id, String dictValue) {
        this.id = id;
        this.dictValue = dictValue;
    }

    /**
     * 获取所有优惠政策项
     */
    public static List<FavouredPolicyItem> getNuoNuoPolicies() {
        List<FavouredPolicyItem> policies = new ArrayList<>();
        policies.add(new FavouredPolicyItem("01", "简易征收"));
        policies.add(new FavouredPolicyItem("02", "稀土产品"));
        policies.add(new FavouredPolicyItem("03", "免税"));
        policies.add(new FavouredPolicyItem("04", "不征税"));
        policies.add(new FavouredPolicyItem("05", "先征后退"));
        policies.add(new FavouredPolicyItem("06", "100%先征后退"));
        policies.add(new FavouredPolicyItem("07", "50%先征后退"));
        policies.add(new FavouredPolicyItem("08", "按3%简易征收"));
        policies.add(new FavouredPolicyItem("09", "按5%简易征收"));
        policies.add(new FavouredPolicyItem("10", "按5%简易征收减按1.5%计征"));
        policies.add(new FavouredPolicyItem("11", "即征即退30%"));
        policies.add(new FavouredPolicyItem("12", "即征即退50%"));
        policies.add(new FavouredPolicyItem("13", "即征即退70%"));
        policies.add(new FavouredPolicyItem("14", "即征即退100%"));
        policies.add(new FavouredPolicyItem("15", "超税负3%即征即退"));
        policies.add(new FavouredPolicyItem("16", "超税负8%即征即退"));
        policies.add(new FavouredPolicyItem("17", "超税负12%即征即退"));
        policies.add(new FavouredPolicyItem("18", "超税负6%即征即退"));
        return policies;
    }

    public static List<FavouredPolicyItem> getPstPolicies() {
        List<FavouredPolicyItem> policies = new ArrayList<>();
        policies.add(new FavouredPolicyItem("01", "简易征收"));
        policies.add(new FavouredPolicyItem("02", "稀土产品"));
        policies.add(new FavouredPolicyItem("03", "免税"));
        policies.add(new FavouredPolicyItem("04", "不征税"));
        policies.add(new FavouredPolicyItem("05", "先征后退"));
        policies.add(new FavouredPolicyItem("06", "先征后返"));
        policies.add(new FavouredPolicyItem("07", "其他"));
        policies.add(new FavouredPolicyItem("08", "5%即征即退"));
        policies.add(new FavouredPolicyItem("09", "简易征收"));
        policies.add(new FavouredPolicyItem("10", "按3%简易征收"));
        policies.add(new FavouredPolicyItem("11", "按5%简易征收"));
        policies.add(new FavouredPolicyItem("12", "按5%简易征收按1.5%计征"));
        policies.add(new FavouredPolicyItem("13", "100%先征后退"));
        policies.add(new FavouredPolicyItem("14", "50%先征后退"));
        policies.add(new FavouredPolicyItem("15", "即征即退50%"));
        policies.add(new FavouredPolicyItem("16", "即征即退70%"));
        policies.add(new FavouredPolicyItem("17", "即征即退100%"));
        policies.add(new FavouredPolicyItem("18", "即征即退30%"));
        policies.add(new FavouredPolicyItem("19", "超税负3%即征即退"));
        policies.add(new FavouredPolicyItem("20", "超税负8%即征即退"));
        policies.add(new FavouredPolicyItem("21", "超税负12%即征即退"));
        policies.add(new FavouredPolicyItem("22", "超税负6%即征即退"));
        policies.add(new FavouredPolicyItem("23", "稀土产品"));
        return policies;
    }

    /**
     * 第三方类型 1 票税通 2航天诺诺
     */
    public static List<FavouredPolicyItem> getPolicies(Integer thirdType) {
        return thirdType == 1 ? getPstPolicies() : getNuoNuoPolicies();
    }

    public String getId() {
        return this.id;
    }

    public String getDictValue() {
        return this.dictValue;
    }

    public void setId(final String id) {
        this.id = id;
    }

    public void setDictValue(final String dictValue) {
        this.dictValue = dictValue;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof FavouredPolicyItem)) return false;
        final FavouredPolicyItem other = (FavouredPolicyItem) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$dictValue = this.getDictValue();
        final Object other$dictValue = other.getDictValue();
        if (this$dictValue == null ? other$dictValue != null : !this$dictValue.equals(other$dictValue)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof FavouredPolicyItem;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $dictValue = this.getDictValue();
        result = result * PRIME + ($dictValue == null ? 43 : $dictValue.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "FavouredPolicyItem(id=" + this.getId() + ", dictValue=" + this.getDictValue() + ")";
    }
}
