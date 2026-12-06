package com.shy.db.bo;

/**
 * 会员证定时同步任务统计
 */
public class UpdateMemberCertStatBo {
    /**
     * 待处理（有效默认证）总数
     */
    private int pendingCount;
    /**
     * 批次数（轮次）
     */
    private int rounds;
    /**
     * 已更新（含仅补图）
     */
    private int updated;
    /**
     * 无需更新 / 跳过
     */
    private int skipped;
    /**
     * 失败
     */
    private int failed;

    public void addUpdated() {
        updated++;
    }

    public void addSkipped() {
        skipped++;
    }

    public void addFailed() {
        failed++;
    }

    public void addRound() {
        rounds++;
    }

    public UpdateMemberCertStatBo() {
    }

    /**
     * 待处理（有效默认证）总数
     */
    public int getPendingCount() {
        return this.pendingCount;
    }

    /**
     * 批次数（轮次）
     */
    public int getRounds() {
        return this.rounds;
    }

    /**
     * 已更新（含仅补图）
     */
    public int getUpdated() {
        return this.updated;
    }

    /**
     * 无需更新 / 跳过
     */
    public int getSkipped() {
        return this.skipped;
    }

    /**
     * 失败
     */
    public int getFailed() {
        return this.failed;
    }

    /**
     * 待处理（有效默认证）总数
     */
    public void setPendingCount(final int pendingCount) {
        this.pendingCount = pendingCount;
    }

    /**
     * 批次数（轮次）
     */
    public void setRounds(final int rounds) {
        this.rounds = rounds;
    }

    /**
     * 已更新（含仅补图）
     */
    public void setUpdated(final int updated) {
        this.updated = updated;
    }

    /**
     * 无需更新 / 跳过
     */
    public void setSkipped(final int skipped) {
        this.skipped = skipped;
    }

    /**
     * 失败
     */
    public void setFailed(final int failed) {
        this.failed = failed;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof UpdateMemberCertStatBo)) return false;
        final UpdateMemberCertStatBo other = (UpdateMemberCertStatBo) o;
        if (!other.canEqual((Object) this)) return false;
        if (this.getPendingCount() != other.getPendingCount()) return false;
        if (this.getRounds() != other.getRounds()) return false;
        if (this.getUpdated() != other.getUpdated()) return false;
        if (this.getSkipped() != other.getSkipped()) return false;
        if (this.getFailed() != other.getFailed()) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof UpdateMemberCertStatBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        result = result * PRIME + this.getPendingCount();
        result = result * PRIME + this.getRounds();
        result = result * PRIME + this.getUpdated();
        result = result * PRIME + this.getSkipped();
        result = result * PRIME + this.getFailed();
        return result;
    }

    @Override
    public String toString() {
        return "UpdateMemberCertStatBo(pendingCount=" + this.getPendingCount() + ", rounds=" + this.getRounds() + ", updated=" + this.getUpdated() + ", skipped=" + this.getSkipped() + ", failed=" + this.getFailed() + ")";
    }
}
