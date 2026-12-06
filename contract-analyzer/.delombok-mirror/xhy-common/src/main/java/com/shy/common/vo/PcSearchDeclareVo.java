package com.shy.common.vo;

import java.util.Date;

public class PcSearchDeclareVo {
    /**
     * 申报时间
     */
    private Date applyTime;
    /**
     * 项目名称
     */
    private String projectName;
    /**
     * 申报主体
     */
    private String declarer;

    public PcSearchDeclareVo() {
    }

    /**
     * 申报时间
     */
    public Date getApplyTime() {
        return this.applyTime;
    }

    /**
     * 项目名称
     */
    public String getProjectName() {
        return this.projectName;
    }

    /**
     * 申报主体
     */
    public String getDeclarer() {
        return this.declarer;
    }

    /**
     * 申报时间
     */
    public void setApplyTime(final Date applyTime) {
        this.applyTime = applyTime;
    }

    /**
     * 项目名称
     */
    public void setProjectName(final String projectName) {
        this.projectName = projectName;
    }

    /**
     * 申报主体
     */
    public void setDeclarer(final String declarer) {
        this.declarer = declarer;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof PcSearchDeclareVo)) return false;
        final PcSearchDeclareVo other = (PcSearchDeclareVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$applyTime = this.getApplyTime();
        final Object other$applyTime = other.getApplyTime();
        if (this$applyTime == null ? other$applyTime != null : !this$applyTime.equals(other$applyTime)) return false;
        final Object this$projectName = this.getProjectName();
        final Object other$projectName = other.getProjectName();
        if (this$projectName == null ? other$projectName != null : !this$projectName.equals(other$projectName)) return false;
        final Object this$declarer = this.getDeclarer();
        final Object other$declarer = other.getDeclarer();
        if (this$declarer == null ? other$declarer != null : !this$declarer.equals(other$declarer)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof PcSearchDeclareVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $applyTime = this.getApplyTime();
        result = result * PRIME + ($applyTime == null ? 43 : $applyTime.hashCode());
        final Object $projectName = this.getProjectName();
        result = result * PRIME + ($projectName == null ? 43 : $projectName.hashCode());
        final Object $declarer = this.getDeclarer();
        result = result * PRIME + ($declarer == null ? 43 : $declarer.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "PcSearchDeclareVo(applyTime=" + this.getApplyTime() + ", projectName=" + this.getProjectName() + ", declarer=" + this.getDeclarer() + ")";
    }
}
