package com.shy.common.dto;

/**
 * @author lxl
 * @Description
 * @createTime 2026年06月23日 09:04:00
 */
public class ProcessGroupUserDto {
    private Long userId;
    private Long groupId;
    private Boolean isChecker;
    private Boolean isLeader;
    private String username;
    private String companyName;
    private String mobile;
    private String groupName;
    private Boolean temporary;

    public ProcessGroupUserDto() {
    }

    public Long getUserId() {
        return this.userId;
    }

    public Long getGroupId() {
        return this.groupId;
    }

    public Boolean getIsChecker() {
        return this.isChecker;
    }

    public Boolean getIsLeader() {
        return this.isLeader;
    }

    public String getUsername() {
        return this.username;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getMobile() {
        return this.mobile;
    }

    public String getGroupName() {
        return this.groupName;
    }

    public Boolean getTemporary() {
        return this.temporary;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setGroupId(final Long groupId) {
        this.groupId = groupId;
    }

    public void setIsChecker(final Boolean isChecker) {
        this.isChecker = isChecker;
    }

    public void setIsLeader(final Boolean isLeader) {
        this.isLeader = isLeader;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setGroupName(final String groupName) {
        this.groupName = groupName;
    }

    public void setTemporary(final Boolean temporary) {
        this.temporary = temporary;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ProcessGroupUserDto)) return false;
        final ProcessGroupUserDto other = (ProcessGroupUserDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$groupId = this.getGroupId();
        final Object other$groupId = other.getGroupId();
        if (this$groupId == null ? other$groupId != null : !this$groupId.equals(other$groupId)) return false;
        final Object this$isChecker = this.getIsChecker();
        final Object other$isChecker = other.getIsChecker();
        if (this$isChecker == null ? other$isChecker != null : !this$isChecker.equals(other$isChecker)) return false;
        final Object this$isLeader = this.getIsLeader();
        final Object other$isLeader = other.getIsLeader();
        if (this$isLeader == null ? other$isLeader != null : !this$isLeader.equals(other$isLeader)) return false;
        final Object this$temporary = this.getTemporary();
        final Object other$temporary = other.getTemporary();
        if (this$temporary == null ? other$temporary != null : !this$temporary.equals(other$temporary)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$groupName = this.getGroupName();
        final Object other$groupName = other.getGroupName();
        if (this$groupName == null ? other$groupName != null : !this$groupName.equals(other$groupName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ProcessGroupUserDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $groupId = this.getGroupId();
        result = result * PRIME + ($groupId == null ? 43 : $groupId.hashCode());
        final Object $isChecker = this.getIsChecker();
        result = result * PRIME + ($isChecker == null ? 43 : $isChecker.hashCode());
        final Object $isLeader = this.getIsLeader();
        result = result * PRIME + ($isLeader == null ? 43 : $isLeader.hashCode());
        final Object $temporary = this.getTemporary();
        result = result * PRIME + ($temporary == null ? 43 : $temporary.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $groupName = this.getGroupName();
        result = result * PRIME + ($groupName == null ? 43 : $groupName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ProcessGroupUserDto(userId=" + this.getUserId() + ", groupId=" + this.getGroupId() + ", isChecker=" + this.getIsChecker() + ", isLeader=" + this.getIsLeader() + ", username=" + this.getUsername() + ", companyName=" + this.getCompanyName() + ", mobile=" + this.getMobile() + ", groupName=" + this.getGroupName() + ", temporary=" + this.getTemporary() + ")";
    }
}
