package com.shy.db.vo;

import java.io.Serializable;

/**
 * 数据版本出参（open/ai/stat/dataVersion）。
 * <p>
 * 用途：**agent 侧客户端缓存**的轻量校验 —— agent 拉过一次 `memberData`/`feeData` 后，
 * 把 `dataVersion` 与本地缓存一起记住；下次分析前先调本接口比对，一致即用缓存、无需重新分页拉取；
 * 不一致（客户改了会员资料/字段答案/缴费记录）才重拉。
 */
public class DataVersionVo implements Serializable {
    /**
     * 数据类型：member 会员数据 / fee 会费数据
     */
    private String type;
    /**
     * 版本串（内容变化即变化；对同一维度组合是确定值）
     */
    private String dataVersion;
    /**
     * 该维度下的总行数（便于 agent 判断缓存是否完整）
     */
    private Integer total = 0;
    private static final long serialVersionUID = 1L;

    public DataVersionVo() {
    }

    /**
     * 数据类型：member 会员数据 / fee 会费数据
     */
    public String getType() {
        return this.type;
    }

    /**
     * 版本串（内容变化即变化；对同一维度组合是确定值）
     */
    public String getDataVersion() {
        return this.dataVersion;
    }

    /**
     * 该维度下的总行数（便于 agent 判断缓存是否完整）
     */
    public Integer getTotal() {
        return this.total;
    }

    /**
     * 数据类型：member 会员数据 / fee 会费数据
     */
    public void setType(final String type) {
        this.type = type;
    }

    /**
     * 版本串（内容变化即变化；对同一维度组合是确定值）
     */
    public void setDataVersion(final String dataVersion) {
        this.dataVersion = dataVersion;
    }

    /**
     * 该维度下的总行数（便于 agent 判断缓存是否完整）
     */
    public void setTotal(final Integer total) {
        this.total = total;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof DataVersionVo)) return false;
        final DataVersionVo other = (DataVersionVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$total = this.getTotal();
        final Object other$total = other.getTotal();
        if (this$total == null ? other$total != null : !this$total.equals(other$total)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$dataVersion = this.getDataVersion();
        final Object other$dataVersion = other.getDataVersion();
        if (this$dataVersion == null ? other$dataVersion != null : !this$dataVersion.equals(other$dataVersion)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof DataVersionVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $total = this.getTotal();
        result = result * PRIME + ($total == null ? 43 : $total.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $dataVersion = this.getDataVersion();
        result = result * PRIME + ($dataVersion == null ? 43 : $dataVersion.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "DataVersionVo(type=" + this.getType() + ", dataVersion=" + this.getDataVersion() + ", total=" + this.getTotal() + ")";
    }
}
