package com.shy.db.vo;

import com.alibaba.excel.annotation.ExcelProperty;

public class UserPointVo {
    @ExcelProperty("姓名")
    private String username;
    @ExcelProperty("单位名称")
    private String companyName;
    @ExcelProperty("总积分")
    private Float totalPoint;

    public UserPointVo() {
    }

    public String getUsername() {
        return this.username;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public Float getTotalPoint() {
        return this.totalPoint;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setTotalPoint(final Float totalPoint) {
        this.totalPoint = totalPoint;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof UserPointVo)) return false;
        final UserPointVo other = (UserPointVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$totalPoint = this.getTotalPoint();
        final Object other$totalPoint = other.getTotalPoint();
        if (this$totalPoint == null ? other$totalPoint != null : !this$totalPoint.equals(other$totalPoint)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof UserPointVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $totalPoint = this.getTotalPoint();
        result = result * PRIME + ($totalPoint == null ? 43 : $totalPoint.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "UserPointVo(username=" + this.getUsername() + ", companyName=" + this.getCompanyName() + ", totalPoint=" + this.getTotalPoint() + ")";
    }
}
