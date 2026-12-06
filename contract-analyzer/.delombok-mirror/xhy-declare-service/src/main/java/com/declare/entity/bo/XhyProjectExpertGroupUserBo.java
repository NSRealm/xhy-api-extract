package com.declare.entity.bo;

import org.springframework.stereotype.Component;
import com.declare.entity.po.XhyProjectExpertGroupUser;

/**
 * @author
 * @since 2025-09-22
 */
public class XhyProjectExpertGroupUserBo extends XhyProjectExpertGroupUser {
    private String username;
    private String mobile;
    /**
     * 项目申报 该专家是否在申报单位中
     */
    private Boolean isInDeclareCompany;
    /**
     * 项目申报 该专家是否在申报人员中
     */
    private Boolean isInDeclareUser;
    /**
     * 工作组名称
     */
    private String groupName;

    public XhyProjectExpertGroupUserBo() {
    }

    public String getUsername() {
        return this.username;
    }

    public String getMobile() {
        return this.mobile;
    }

    /**
     * 项目申报 该专家是否在申报单位中
     */
    public Boolean getIsInDeclareCompany() {
        return this.isInDeclareCompany;
    }

    /**
     * 项目申报 该专家是否在申报人员中
     */
    public Boolean getIsInDeclareUser() {
        return this.isInDeclareUser;
    }

    /**
     * 工作组名称
     */
    public String getGroupName() {
        return this.groupName;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    /**
     * 项目申报 该专家是否在申报单位中
     */
    public void setIsInDeclareCompany(final Boolean isInDeclareCompany) {
        this.isInDeclareCompany = isInDeclareCompany;
    }

    /**
     * 项目申报 该专家是否在申报人员中
     */
    public void setIsInDeclareUser(final Boolean isInDeclareUser) {
        this.isInDeclareUser = isInDeclareUser;
    }

    /**
     * 工作组名称
     */
    public void setGroupName(final String groupName) {
        this.groupName = groupName;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyProjectExpertGroupUserBo)) return false;
        final XhyProjectExpertGroupUserBo other = (XhyProjectExpertGroupUserBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$isInDeclareCompany = this.getIsInDeclareCompany();
        final Object other$isInDeclareCompany = other.getIsInDeclareCompany();
        if (this$isInDeclareCompany == null ? other$isInDeclareCompany != null : !this$isInDeclareCompany.equals(other$isInDeclareCompany)) return false;
        final Object this$isInDeclareUser = this.getIsInDeclareUser();
        final Object other$isInDeclareUser = other.getIsInDeclareUser();
        if (this$isInDeclareUser == null ? other$isInDeclareUser != null : !this$isInDeclareUser.equals(other$isInDeclareUser)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$groupName = this.getGroupName();
        final Object other$groupName = other.getGroupName();
        if (this$groupName == null ? other$groupName != null : !this$groupName.equals(other$groupName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyProjectExpertGroupUserBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $isInDeclareCompany = this.getIsInDeclareCompany();
        result = result * PRIME + ($isInDeclareCompany == null ? 43 : $isInDeclareCompany.hashCode());
        final Object $isInDeclareUser = this.getIsInDeclareUser();
        result = result * PRIME + ($isInDeclareUser == null ? 43 : $isInDeclareUser.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $groupName = this.getGroupName();
        result = result * PRIME + ($groupName == null ? 43 : $groupName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyProjectExpertGroupUserBo(username=" + this.getUsername() + ", mobile=" + this.getMobile() + ", isInDeclareCompany=" + this.getIsInDeclareCompany() + ", isInDeclareUser=" + this.getIsInDeclareUser() + ", groupName=" + this.getGroupName() + ")";
    }
}
