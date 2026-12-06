package com.shy.db.dto;

import com.shy.common.dto.TenantShIdBody;
import java.util.List;
import static com.shy.common.enums.StaticFieldPool.USERNAME;

/**
 * 通知对象列表查询参数
 */
public class ReceiptUserListQueryDto implements TenantShIdBody {
    // 由登录租户覆盖，请求体不再必填。
    private Integer shId;
    private List<Integer> jobIds;
    private Integer userType;
    private List<Integer> userTypes;
    private String keyword;
    private Boolean isMember;
    private Integer login;
    private Integer expired;
    private Integer expertTagId;
    private Integer branchId;
    private List<Integer> committees;
    private List<Long> memberIds;
    private String field;
    private Integer memberType;
    private List<Integer> tagIds;
    private Long adminId;
    private Integer orgId;
    private Integer page;
    private Integer size;
    private Integer contactTagId;
    private Boolean isOffer;

    public String getField() {
        return field == null ? USERNAME.getColumnName() : field;
    }

    public Integer getPage() {
        return page == null ? 1 : page;
    }

    public Integer getSize() {
        return size == null ? 10 : size;
    }

    public Boolean getIsMember() {
        return Boolean.TRUE.equals(isMember);
    }

    public Boolean getIsOffer() {
        return Boolean.TRUE.equals(isOffer);
    }

    public ReceiptUserListQueryDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public List<Integer> getJobIds() {
        return this.jobIds;
    }

    public Integer getUserType() {
        return this.userType;
    }

    public List<Integer> getUserTypes() {
        return this.userTypes;
    }

    public String getKeyword() {
        return this.keyword;
    }

    public Integer getLogin() {
        return this.login;
    }

    public Integer getExpired() {
        return this.expired;
    }

    public Integer getExpertTagId() {
        return this.expertTagId;
    }

    public Integer getBranchId() {
        return this.branchId;
    }

    public List<Integer> getCommittees() {
        return this.committees;
    }

    public List<Long> getMemberIds() {
        return this.memberIds;
    }

    public Integer getMemberType() {
        return this.memberType;
    }

    public List<Integer> getTagIds() {
        return this.tagIds;
    }

    public Long getAdminId() {
        return this.adminId;
    }

    public Integer getOrgId() {
        return this.orgId;
    }

    public Integer getContactTagId() {
        return this.contactTagId;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setJobIds(final List<Integer> jobIds) {
        this.jobIds = jobIds;
    }

    public void setUserType(final Integer userType) {
        this.userType = userType;
    }

    public void setUserTypes(final List<Integer> userTypes) {
        this.userTypes = userTypes;
    }

    public void setKeyword(final String keyword) {
        this.keyword = keyword;
    }

    public void setIsMember(final Boolean isMember) {
        this.isMember = isMember;
    }

    public void setLogin(final Integer login) {
        this.login = login;
    }

    public void setExpired(final Integer expired) {
        this.expired = expired;
    }

    public void setExpertTagId(final Integer expertTagId) {
        this.expertTagId = expertTagId;
    }

    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    public void setCommittees(final List<Integer> committees) {
        this.committees = committees;
    }

    public void setMemberIds(final List<Long> memberIds) {
        this.memberIds = memberIds;
    }

    public void setField(final String field) {
        this.field = field;
    }

    public void setMemberType(final Integer memberType) {
        this.memberType = memberType;
    }

    public void setTagIds(final List<Integer> tagIds) {
        this.tagIds = tagIds;
    }

    public void setAdminId(final Long adminId) {
        this.adminId = adminId;
    }

    public void setOrgId(final Integer orgId) {
        this.orgId = orgId;
    }

    public void setPage(final Integer page) {
        this.page = page;
    }

    public void setSize(final Integer size) {
        this.size = size;
    }

    public void setContactTagId(final Integer contactTagId) {
        this.contactTagId = contactTagId;
    }

    public void setIsOffer(final Boolean isOffer) {
        this.isOffer = isOffer;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ReceiptUserListQueryDto)) return false;
        final ReceiptUserListQueryDto other = (ReceiptUserListQueryDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$userType = this.getUserType();
        final Object other$userType = other.getUserType();
        if (this$userType == null ? other$userType != null : !this$userType.equals(other$userType)) return false;
        final Object this$isMember = this.getIsMember();
        final Object other$isMember = other.getIsMember();
        if (this$isMember == null ? other$isMember != null : !this$isMember.equals(other$isMember)) return false;
        final Object this$login = this.getLogin();
        final Object other$login = other.getLogin();
        if (this$login == null ? other$login != null : !this$login.equals(other$login)) return false;
        final Object this$expired = this.getExpired();
        final Object other$expired = other.getExpired();
        if (this$expired == null ? other$expired != null : !this$expired.equals(other$expired)) return false;
        final Object this$expertTagId = this.getExpertTagId();
        final Object other$expertTagId = other.getExpertTagId();
        if (this$expertTagId == null ? other$expertTagId != null : !this$expertTagId.equals(other$expertTagId)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$memberType = this.getMemberType();
        final Object other$memberType = other.getMemberType();
        if (this$memberType == null ? other$memberType != null : !this$memberType.equals(other$memberType)) return false;
        final Object this$adminId = this.getAdminId();
        final Object other$adminId = other.getAdminId();
        if (this$adminId == null ? other$adminId != null : !this$adminId.equals(other$adminId)) return false;
        final Object this$orgId = this.getOrgId();
        final Object other$orgId = other.getOrgId();
        if (this$orgId == null ? other$orgId != null : !this$orgId.equals(other$orgId)) return false;
        final Object this$page = this.getPage();
        final Object other$page = other.getPage();
        if (this$page == null ? other$page != null : !this$page.equals(other$page)) return false;
        final Object this$size = this.getSize();
        final Object other$size = other.getSize();
        if (this$size == null ? other$size != null : !this$size.equals(other$size)) return false;
        final Object this$contactTagId = this.getContactTagId();
        final Object other$contactTagId = other.getContactTagId();
        if (this$contactTagId == null ? other$contactTagId != null : !this$contactTagId.equals(other$contactTagId)) return false;
        final Object this$isOffer = this.getIsOffer();
        final Object other$isOffer = other.getIsOffer();
        if (this$isOffer == null ? other$isOffer != null : !this$isOffer.equals(other$isOffer)) return false;
        final Object this$jobIds = this.getJobIds();
        final Object other$jobIds = other.getJobIds();
        if (this$jobIds == null ? other$jobIds != null : !this$jobIds.equals(other$jobIds)) return false;
        final Object this$userTypes = this.getUserTypes();
        final Object other$userTypes = other.getUserTypes();
        if (this$userTypes == null ? other$userTypes != null : !this$userTypes.equals(other$userTypes)) return false;
        final Object this$keyword = this.getKeyword();
        final Object other$keyword = other.getKeyword();
        if (this$keyword == null ? other$keyword != null : !this$keyword.equals(other$keyword)) return false;
        final Object this$committees = this.getCommittees();
        final Object other$committees = other.getCommittees();
        if (this$committees == null ? other$committees != null : !this$committees.equals(other$committees)) return false;
        final Object this$memberIds = this.getMemberIds();
        final Object other$memberIds = other.getMemberIds();
        if (this$memberIds == null ? other$memberIds != null : !this$memberIds.equals(other$memberIds)) return false;
        final Object this$field = this.getField();
        final Object other$field = other.getField();
        if (this$field == null ? other$field != null : !this$field.equals(other$field)) return false;
        final Object this$tagIds = this.getTagIds();
        final Object other$tagIds = other.getTagIds();
        if (this$tagIds == null ? other$tagIds != null : !this$tagIds.equals(other$tagIds)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ReceiptUserListQueryDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $userType = this.getUserType();
        result = result * PRIME + ($userType == null ? 43 : $userType.hashCode());
        final Object $isMember = this.getIsMember();
        result = result * PRIME + ($isMember == null ? 43 : $isMember.hashCode());
        final Object $login = this.getLogin();
        result = result * PRIME + ($login == null ? 43 : $login.hashCode());
        final Object $expired = this.getExpired();
        result = result * PRIME + ($expired == null ? 43 : $expired.hashCode());
        final Object $expertTagId = this.getExpertTagId();
        result = result * PRIME + ($expertTagId == null ? 43 : $expertTagId.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $memberType = this.getMemberType();
        result = result * PRIME + ($memberType == null ? 43 : $memberType.hashCode());
        final Object $adminId = this.getAdminId();
        result = result * PRIME + ($adminId == null ? 43 : $adminId.hashCode());
        final Object $orgId = this.getOrgId();
        result = result * PRIME + ($orgId == null ? 43 : $orgId.hashCode());
        final Object $page = this.getPage();
        result = result * PRIME + ($page == null ? 43 : $page.hashCode());
        final Object $size = this.getSize();
        result = result * PRIME + ($size == null ? 43 : $size.hashCode());
        final Object $contactTagId = this.getContactTagId();
        result = result * PRIME + ($contactTagId == null ? 43 : $contactTagId.hashCode());
        final Object $isOffer = this.getIsOffer();
        result = result * PRIME + ($isOffer == null ? 43 : $isOffer.hashCode());
        final Object $jobIds = this.getJobIds();
        result = result * PRIME + ($jobIds == null ? 43 : $jobIds.hashCode());
        final Object $userTypes = this.getUserTypes();
        result = result * PRIME + ($userTypes == null ? 43 : $userTypes.hashCode());
        final Object $keyword = this.getKeyword();
        result = result * PRIME + ($keyword == null ? 43 : $keyword.hashCode());
        final Object $committees = this.getCommittees();
        result = result * PRIME + ($committees == null ? 43 : $committees.hashCode());
        final Object $memberIds = this.getMemberIds();
        result = result * PRIME + ($memberIds == null ? 43 : $memberIds.hashCode());
        final Object $field = this.getField();
        result = result * PRIME + ($field == null ? 43 : $field.hashCode());
        final Object $tagIds = this.getTagIds();
        result = result * PRIME + ($tagIds == null ? 43 : $tagIds.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ReceiptUserListQueryDto(shId=" + this.getShId() + ", jobIds=" + this.getJobIds() + ", userType=" + this.getUserType() + ", userTypes=" + this.getUserTypes() + ", keyword=" + this.getKeyword() + ", isMember=" + this.getIsMember() + ", login=" + this.getLogin() + ", expired=" + this.getExpired() + ", expertTagId=" + this.getExpertTagId() + ", branchId=" + this.getBranchId() + ", committees=" + this.getCommittees() + ", memberIds=" + this.getMemberIds() + ", field=" + this.getField() + ", memberType=" + this.getMemberType() + ", tagIds=" + this.getTagIds() + ", adminId=" + this.getAdminId() + ", orgId=" + this.getOrgId() + ", page=" + this.getPage() + ", size=" + this.getSize() + ", contactTagId=" + this.getContactTagId() + ", isOffer=" + this.getIsOffer() + ")";
    }
}
