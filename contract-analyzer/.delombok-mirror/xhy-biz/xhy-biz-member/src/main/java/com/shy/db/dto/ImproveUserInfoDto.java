package com.shy.db.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.shy.common.annotation.Desensitization;
import com.shy.common.enums.DesensitizationTypeEnum;

/**
 * @author : zhaoli
 * @version : 1.0
 * @apiNote :
 * @since : 2022/10/10
 */
@JsonInclude
public class ImproveUserInfoDto {
    private Long myUserId;
    /**
     * 商会id
     */
    private Integer shId;
    /**
     * 用户名称
     */
    private String username;
    /**
     * 企业名称
     */
    private String companyName;
    /**
     * 企业职务
     */
    private String companyJob;
    private Long memberId;

    public ImproveUserInfoDto() {
    }

    public Long getMyUserId() {
        return this.myUserId;
    }

    /**
     * 商会id
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 用户名称
     */
    public String getUsername() {
        return this.username;
    }

    /**
     * 企业名称
     */
    public String getCompanyName() {
        return this.companyName;
    }

    /**
     * 企业职务
     */
    public String getCompanyJob() {
        return this.companyJob;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public void setMyUserId(final Long myUserId) {
        this.myUserId = myUserId;
    }

    /**
     * 商会id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 用户名称
     */
    public void setUsername(final String username) {
        this.username = username;
    }

    /**
     * 企业名称
     */
    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    /**
     * 企业职务
     */
    public void setCompanyJob(final String companyJob) {
        this.companyJob = companyJob;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ImproveUserInfoDto)) return false;
        final ImproveUserInfoDto other = (ImproveUserInfoDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$myUserId = this.getMyUserId();
        final Object other$myUserId = other.getMyUserId();
        if (this$myUserId == null ? other$myUserId != null : !this$myUserId.equals(other$myUserId)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$companyJob = this.getCompanyJob();
        final Object other$companyJob = other.getCompanyJob();
        if (this$companyJob == null ? other$companyJob != null : !this$companyJob.equals(other$companyJob)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ImproveUserInfoDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $myUserId = this.getMyUserId();
        result = result * PRIME + ($myUserId == null ? 43 : $myUserId.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $companyJob = this.getCompanyJob();
        result = result * PRIME + ($companyJob == null ? 43 : $companyJob.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ImproveUserInfoDto(myUserId=" + this.getMyUserId() + ", shId=" + this.getShId() + ", username=" + this.getUsername() + ", companyName=" + this.getCompanyName() + ", companyJob=" + this.getCompanyJob() + ", memberId=" + this.getMemberId() + ")";
    }
}
