package com.shy.db.dto;

import java.util.List;

/**
 * 通知对象列表-会员筛选结果
 */
public class ReceiptNoticeMemberFilterDto {
    private List<Long> memberIds;
    private List<Integer> jobIds;
    private String keyword;
    private boolean onlyMemberUser;

    public ReceiptNoticeMemberFilterDto() {
    }

    public List<Long> getMemberIds() {
        return this.memberIds;
    }

    public List<Integer> getJobIds() {
        return this.jobIds;
    }

    public String getKeyword() {
        return this.keyword;
    }

    public boolean isOnlyMemberUser() {
        return this.onlyMemberUser;
    }

    public void setMemberIds(final List<Long> memberIds) {
        this.memberIds = memberIds;
    }

    public void setJobIds(final List<Integer> jobIds) {
        this.jobIds = jobIds;
    }

    public void setKeyword(final String keyword) {
        this.keyword = keyword;
    }

    public void setOnlyMemberUser(final boolean onlyMemberUser) {
        this.onlyMemberUser = onlyMemberUser;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ReceiptNoticeMemberFilterDto)) return false;
        final ReceiptNoticeMemberFilterDto other = (ReceiptNoticeMemberFilterDto) o;
        if (!other.canEqual((Object) this)) return false;
        if (this.isOnlyMemberUser() != other.isOnlyMemberUser()) return false;
        final Object this$memberIds = this.getMemberIds();
        final Object other$memberIds = other.getMemberIds();
        if (this$memberIds == null ? other$memberIds != null : !this$memberIds.equals(other$memberIds)) return false;
        final Object this$jobIds = this.getJobIds();
        final Object other$jobIds = other.getJobIds();
        if (this$jobIds == null ? other$jobIds != null : !this$jobIds.equals(other$jobIds)) return false;
        final Object this$keyword = this.getKeyword();
        final Object other$keyword = other.getKeyword();
        if (this$keyword == null ? other$keyword != null : !this$keyword.equals(other$keyword)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ReceiptNoticeMemberFilterDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        result = result * PRIME + (this.isOnlyMemberUser() ? 79 : 97);
        final Object $memberIds = this.getMemberIds();
        result = result * PRIME + ($memberIds == null ? 43 : $memberIds.hashCode());
        final Object $jobIds = this.getJobIds();
        result = result * PRIME + ($jobIds == null ? 43 : $jobIds.hashCode());
        final Object $keyword = this.getKeyword();
        result = result * PRIME + ($keyword == null ? 43 : $keyword.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ReceiptNoticeMemberFilterDto(memberIds=" + this.getMemberIds() + ", jobIds=" + this.getJobIds() + ", keyword=" + this.getKeyword() + ", onlyMemberUser=" + this.isOnlyMemberUser() + ")";
    }
}
