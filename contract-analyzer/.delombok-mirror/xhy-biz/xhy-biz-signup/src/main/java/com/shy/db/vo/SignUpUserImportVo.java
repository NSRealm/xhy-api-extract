package com.shy.db.vo;

import com.shy.common.bo.FormFieldBo;
import com.shy.common.dto.bizForm.UserFormDto;
import java.util.List;

public class SignUpUserImportVo {
    private UserFormDto user;
    private Long memberId;
    private List<FormFieldBo> configList;

    public SignUpUserImportVo() {
    }

    public UserFormDto getUser() {
        return this.user;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public List<FormFieldBo> getConfigList() {
        return this.configList;
    }

    public void setUser(final UserFormDto user) {
        this.user = user;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setConfigList(final List<FormFieldBo> configList) {
        this.configList = configList;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SignUpUserImportVo)) return false;
        final SignUpUserImportVo other = (SignUpUserImportVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$user = this.getUser();
        final Object other$user = other.getUser();
        if (this$user == null ? other$user != null : !this$user.equals(other$user)) return false;
        final Object this$configList = this.getConfigList();
        final Object other$configList = other.getConfigList();
        if (this$configList == null ? other$configList != null : !this$configList.equals(other$configList)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SignUpUserImportVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $user = this.getUser();
        result = result * PRIME + ($user == null ? 43 : $user.hashCode());
        final Object $configList = this.getConfigList();
        result = result * PRIME + ($configList == null ? 43 : $configList.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SignUpUserImportVo(user=" + this.getUser() + ", memberId=" + this.getMemberId() + ", configList=" + this.getConfigList() + ")";
    }
}
