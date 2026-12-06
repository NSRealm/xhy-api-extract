package com.shy.open.thirdPlatform.dto;

/**
 * @author lxl
 * @Description 报名人全部信息
 * @createTime 2023年01月10日 17:21:00
 */
public class UserInfo {
    private BaseInfo baseInfo;
    private RegisterInfo registerInfo;
    private String thirdId;

    public UserInfo() {
    }

    public BaseInfo getBaseInfo() {
        return this.baseInfo;
    }

    public RegisterInfo getRegisterInfo() {
        return this.registerInfo;
    }

    public String getThirdId() {
        return this.thirdId;
    }

    public void setBaseInfo(final BaseInfo baseInfo) {
        this.baseInfo = baseInfo;
    }

    public void setRegisterInfo(final RegisterInfo registerInfo) {
        this.registerInfo = registerInfo;
    }

    public void setThirdId(final String thirdId) {
        this.thirdId = thirdId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof UserInfo)) return false;
        final UserInfo other = (UserInfo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$baseInfo = this.getBaseInfo();
        final Object other$baseInfo = other.getBaseInfo();
        if (this$baseInfo == null ? other$baseInfo != null : !this$baseInfo.equals(other$baseInfo)) return false;
        final Object this$registerInfo = this.getRegisterInfo();
        final Object other$registerInfo = other.getRegisterInfo();
        if (this$registerInfo == null ? other$registerInfo != null : !this$registerInfo.equals(other$registerInfo)) return false;
        final Object this$thirdId = this.getThirdId();
        final Object other$thirdId = other.getThirdId();
        if (this$thirdId == null ? other$thirdId != null : !this$thirdId.equals(other$thirdId)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof UserInfo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $baseInfo = this.getBaseInfo();
        result = result * PRIME + ($baseInfo == null ? 43 : $baseInfo.hashCode());
        final Object $registerInfo = this.getRegisterInfo();
        result = result * PRIME + ($registerInfo == null ? 43 : $registerInfo.hashCode());
        final Object $thirdId = this.getThirdId();
        result = result * PRIME + ($thirdId == null ? 43 : $thirdId.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "UserInfo(baseInfo=" + this.getBaseInfo() + ", registerInfo=" + this.getRegisterInfo() + ", thirdId=" + this.getThirdId() + ")";
    }
}
