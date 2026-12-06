package com.shy.db.bo;

import com.alibaba.excel.annotation.ExcelProperty;
import java.util.Date;

/**
 * @author zhaoli
 * @desc
 */
public class VoteExportBo {
    @ExcelProperty("表决时间")
    private Date voteTime;
    @ExcelProperty("表决事项")
    private String voteTitle;
    @ExcelProperty("应表决人数")
    private Integer totalCount;
    @ExcelProperty("实际表决人数")
    private Integer realCount;
    @ExcelProperty("未表决人数")
    private Integer notCount;
    @ExcelProperty("通过票数")
    private Integer passCount;
    @ExcelProperty("反对票数")
    private Integer rejectCount;
    @ExcelProperty("弃权票数")
    private Integer dropCount;
    @ExcelProperty("表决参与率")
    private String actRate;
    @ExcelProperty("表决通过率")
    private String passRate;
    @ExcelProperty("最终表决结果")
    private String result;

    public VoteExportBo() {
    }

    public Date getVoteTime() {
        return this.voteTime;
    }

    public String getVoteTitle() {
        return this.voteTitle;
    }

    public Integer getTotalCount() {
        return this.totalCount;
    }

    public Integer getRealCount() {
        return this.realCount;
    }

    public Integer getNotCount() {
        return this.notCount;
    }

    public Integer getPassCount() {
        return this.passCount;
    }

    public Integer getRejectCount() {
        return this.rejectCount;
    }

    public Integer getDropCount() {
        return this.dropCount;
    }

    public String getActRate() {
        return this.actRate;
    }

    public String getPassRate() {
        return this.passRate;
    }

    public String getResult() {
        return this.result;
    }

    public void setVoteTime(final Date voteTime) {
        this.voteTime = voteTime;
    }

    public void setVoteTitle(final String voteTitle) {
        this.voteTitle = voteTitle;
    }

    public void setTotalCount(final Integer totalCount) {
        this.totalCount = totalCount;
    }

    public void setRealCount(final Integer realCount) {
        this.realCount = realCount;
    }

    public void setNotCount(final Integer notCount) {
        this.notCount = notCount;
    }

    public void setPassCount(final Integer passCount) {
        this.passCount = passCount;
    }

    public void setRejectCount(final Integer rejectCount) {
        this.rejectCount = rejectCount;
    }

    public void setDropCount(final Integer dropCount) {
        this.dropCount = dropCount;
    }

    public void setActRate(final String actRate) {
        this.actRate = actRate;
    }

    public void setPassRate(final String passRate) {
        this.passRate = passRate;
    }

    public void setResult(final String result) {
        this.result = result;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof VoteExportBo)) return false;
        final VoteExportBo other = (VoteExportBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$totalCount = this.getTotalCount();
        final Object other$totalCount = other.getTotalCount();
        if (this$totalCount == null ? other$totalCount != null : !this$totalCount.equals(other$totalCount)) return false;
        final Object this$realCount = this.getRealCount();
        final Object other$realCount = other.getRealCount();
        if (this$realCount == null ? other$realCount != null : !this$realCount.equals(other$realCount)) return false;
        final Object this$notCount = this.getNotCount();
        final Object other$notCount = other.getNotCount();
        if (this$notCount == null ? other$notCount != null : !this$notCount.equals(other$notCount)) return false;
        final Object this$passCount = this.getPassCount();
        final Object other$passCount = other.getPassCount();
        if (this$passCount == null ? other$passCount != null : !this$passCount.equals(other$passCount)) return false;
        final Object this$rejectCount = this.getRejectCount();
        final Object other$rejectCount = other.getRejectCount();
        if (this$rejectCount == null ? other$rejectCount != null : !this$rejectCount.equals(other$rejectCount)) return false;
        final Object this$dropCount = this.getDropCount();
        final Object other$dropCount = other.getDropCount();
        if (this$dropCount == null ? other$dropCount != null : !this$dropCount.equals(other$dropCount)) return false;
        final Object this$voteTime = this.getVoteTime();
        final Object other$voteTime = other.getVoteTime();
        if (this$voteTime == null ? other$voteTime != null : !this$voteTime.equals(other$voteTime)) return false;
        final Object this$voteTitle = this.getVoteTitle();
        final Object other$voteTitle = other.getVoteTitle();
        if (this$voteTitle == null ? other$voteTitle != null : !this$voteTitle.equals(other$voteTitle)) return false;
        final Object this$actRate = this.getActRate();
        final Object other$actRate = other.getActRate();
        if (this$actRate == null ? other$actRate != null : !this$actRate.equals(other$actRate)) return false;
        final Object this$passRate = this.getPassRate();
        final Object other$passRate = other.getPassRate();
        if (this$passRate == null ? other$passRate != null : !this$passRate.equals(other$passRate)) return false;
        final Object this$result = this.getResult();
        final Object other$result = other.getResult();
        if (this$result == null ? other$result != null : !this$result.equals(other$result)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof VoteExportBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $totalCount = this.getTotalCount();
        result = result * PRIME + ($totalCount == null ? 43 : $totalCount.hashCode());
        final Object $realCount = this.getRealCount();
        result = result * PRIME + ($realCount == null ? 43 : $realCount.hashCode());
        final Object $notCount = this.getNotCount();
        result = result * PRIME + ($notCount == null ? 43 : $notCount.hashCode());
        final Object $passCount = this.getPassCount();
        result = result * PRIME + ($passCount == null ? 43 : $passCount.hashCode());
        final Object $rejectCount = this.getRejectCount();
        result = result * PRIME + ($rejectCount == null ? 43 : $rejectCount.hashCode());
        final Object $dropCount = this.getDropCount();
        result = result * PRIME + ($dropCount == null ? 43 : $dropCount.hashCode());
        final Object $voteTime = this.getVoteTime();
        result = result * PRIME + ($voteTime == null ? 43 : $voteTime.hashCode());
        final Object $voteTitle = this.getVoteTitle();
        result = result * PRIME + ($voteTitle == null ? 43 : $voteTitle.hashCode());
        final Object $actRate = this.getActRate();
        result = result * PRIME + ($actRate == null ? 43 : $actRate.hashCode());
        final Object $passRate = this.getPassRate();
        result = result * PRIME + ($passRate == null ? 43 : $passRate.hashCode());
        final Object $result = this.getResult();
        result = result * PRIME + ($result == null ? 43 : $result.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "VoteExportBo(voteTime=" + this.getVoteTime() + ", voteTitle=" + this.getVoteTitle() + ", totalCount=" + this.getTotalCount() + ", realCount=" + this.getRealCount() + ", notCount=" + this.getNotCount() + ", passCount=" + this.getPassCount() + ", rejectCount=" + this.getRejectCount() + ", dropCount=" + this.getDropCount() + ", actRate=" + this.getActRate() + ", passRate=" + this.getPassRate() + ", result=" + this.getResult() + ")";
    }
}
