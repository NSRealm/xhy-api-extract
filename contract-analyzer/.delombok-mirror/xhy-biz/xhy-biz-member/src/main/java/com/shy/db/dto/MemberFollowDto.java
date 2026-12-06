package com.shy.db.dto;

import com.shy.common.dto.export.ExportDto;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Date;

/**
 * 跟进记录dto
 */
@Schema(description = "跟进记录dto")
public class MemberFollowDto extends ExportDto {
    /**
     * 协会id
     */
    @Schema(description = "协会id")
    private Integer shId;
    /**
     * 跟进记录类型(MemberFollowTypeEnum) 0:个人 1:单位
     */
    @Schema(description = "跟进记录类型 0:个人 1:单位")
    private Integer type;
    /**
     * 单位id
     */
    @Schema(description = "单位id")
    private Long companyId;
    /**
     * 用户id
     */
    @Schema(description = "用户id")
    private Long userId;
    /**
     * 跟进记录表单类型id
     */
    @Schema(description = "跟进记录表单类型id")
    private Long typeId;
    /**
     * 管理员userId
     */
    @Schema(description = "管理员userId")
    private Long adminId;
    /**
     * 模糊查询参数
     */
    @Schema(description = "模糊查询关键词")
    private String keyword;
    /**
     * 模糊查询类型：1：单位名称 2：姓名 3：备注
     */
    @Schema(description = "模糊查询类型：1：单位名称 2：姓名 3：备注")
    private Integer searchType = 1;
    /**
     * 是否为会员
     */
    @Schema(description = "是否为会员")
    private Boolean isMember;
    /**
     * 起止时间
     */
    @Schema(description = "开始时间")
    private Date startTime;
    @Schema(description = "结束时间")
    private Date endTime;
    /**
     * 分页参数
     */
    @Schema(description = "页码", defaultValue = "1")
    private Integer page = 1;
    @Schema(description = "分页大小", defaultValue = "10")
    private Integer size = 10;

    public MemberFollowDto() {
    }

    /**
     * 协会id
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 跟进记录类型(MemberFollowTypeEnum) 0:个人 1:单位
     */
    public Integer getType() {
        return this.type;
    }

    /**
     * 单位id
     */
    public Long getCompanyId() {
        return this.companyId;
    }

    /**
     * 用户id
     */
    public Long getUserId() {
        return this.userId;
    }

    /**
     * 跟进记录表单类型id
     */
    public Long getTypeId() {
        return this.typeId;
    }

    /**
     * 管理员userId
     */
    public Long getAdminId() {
        return this.adminId;
    }

    /**
     * 模糊查询参数
     */
    public String getKeyword() {
        return this.keyword;
    }

    /**
     * 模糊查询类型：1：单位名称 2：姓名 3：备注
     */
    public Integer getSearchType() {
        return this.searchType;
    }

    /**
     * 是否为会员
     */
    public Boolean getIsMember() {
        return this.isMember;
    }

    /**
     * 起止时间
     */
    public Date getStartTime() {
        return this.startTime;
    }

    public Date getEndTime() {
        return this.endTime;
    }

    /**
     * 分页参数
     */
    public Integer getPage() {
        return this.page;
    }

    public Integer getSize() {
        return this.size;
    }

    /**
     * 协会id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 跟进记录类型(MemberFollowTypeEnum) 0:个人 1:单位
     */
    public void setType(final Integer type) {
        this.type = type;
    }

    /**
     * 单位id
     */
    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    /**
     * 用户id
     */
    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    /**
     * 跟进记录表单类型id
     */
    public void setTypeId(final Long typeId) {
        this.typeId = typeId;
    }

    /**
     * 管理员userId
     */
    public void setAdminId(final Long adminId) {
        this.adminId = adminId;
    }

    /**
     * 模糊查询参数
     */
    public void setKeyword(final String keyword) {
        this.keyword = keyword;
    }

    /**
     * 模糊查询类型：1：单位名称 2：姓名 3：备注
     */
    public void setSearchType(final Integer searchType) {
        this.searchType = searchType;
    }

    /**
     * 是否为会员
     */
    public void setIsMember(final Boolean isMember) {
        this.isMember = isMember;
    }

    /**
     * 起止时间
     */
    public void setStartTime(final Date startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(final Date endTime) {
        this.endTime = endTime;
    }

    /**
     * 分页参数
     */
    public void setPage(final Integer page) {
        this.page = page;
    }

    public void setSize(final Integer size) {
        this.size = size;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberFollowDto)) return false;
        final MemberFollowDto other = (MemberFollowDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$typeId = this.getTypeId();
        final Object other$typeId = other.getTypeId();
        if (this$typeId == null ? other$typeId != null : !this$typeId.equals(other$typeId)) return false;
        final Object this$adminId = this.getAdminId();
        final Object other$adminId = other.getAdminId();
        if (this$adminId == null ? other$adminId != null : !this$adminId.equals(other$adminId)) return false;
        final Object this$searchType = this.getSearchType();
        final Object other$searchType = other.getSearchType();
        if (this$searchType == null ? other$searchType != null : !this$searchType.equals(other$searchType)) return false;
        final Object this$isMember = this.getIsMember();
        final Object other$isMember = other.getIsMember();
        if (this$isMember == null ? other$isMember != null : !this$isMember.equals(other$isMember)) return false;
        final Object this$page = this.getPage();
        final Object other$page = other.getPage();
        if (this$page == null ? other$page != null : !this$page.equals(other$page)) return false;
        final Object this$size = this.getSize();
        final Object other$size = other.getSize();
        if (this$size == null ? other$size != null : !this$size.equals(other$size)) return false;
        final Object this$keyword = this.getKeyword();
        final Object other$keyword = other.getKeyword();
        if (this$keyword == null ? other$keyword != null : !this$keyword.equals(other$keyword)) return false;
        final Object this$startTime = this.getStartTime();
        final Object other$startTime = other.getStartTime();
        if (this$startTime == null ? other$startTime != null : !this$startTime.equals(other$startTime)) return false;
        final Object this$endTime = this.getEndTime();
        final Object other$endTime = other.getEndTime();
        if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberFollowDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $typeId = this.getTypeId();
        result = result * PRIME + ($typeId == null ? 43 : $typeId.hashCode());
        final Object $adminId = this.getAdminId();
        result = result * PRIME + ($adminId == null ? 43 : $adminId.hashCode());
        final Object $searchType = this.getSearchType();
        result = result * PRIME + ($searchType == null ? 43 : $searchType.hashCode());
        final Object $isMember = this.getIsMember();
        result = result * PRIME + ($isMember == null ? 43 : $isMember.hashCode());
        final Object $page = this.getPage();
        result = result * PRIME + ($page == null ? 43 : $page.hashCode());
        final Object $size = this.getSize();
        result = result * PRIME + ($size == null ? 43 : $size.hashCode());
        final Object $keyword = this.getKeyword();
        result = result * PRIME + ($keyword == null ? 43 : $keyword.hashCode());
        final Object $startTime = this.getStartTime();
        result = result * PRIME + ($startTime == null ? 43 : $startTime.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberFollowDto(shId=" + this.getShId() + ", type=" + this.getType() + ", companyId=" + this.getCompanyId() + ", userId=" + this.getUserId() + ", typeId=" + this.getTypeId() + ", adminId=" + this.getAdminId() + ", keyword=" + this.getKeyword() + ", searchType=" + this.getSearchType() + ", isMember=" + this.getIsMember() + ", startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ", page=" + this.getPage() + ", size=" + this.getSize() + ")";
    }
}
