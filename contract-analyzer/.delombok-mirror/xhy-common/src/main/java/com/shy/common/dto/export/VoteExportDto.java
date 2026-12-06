package com.shy.common.dto.export;

import com.shy.common.dto.TenantShIdBody;
import javax.validation.constraints.NotNull;

public class VoteExportDto extends ExportDto implements TenantShIdBody {
    private Integer shId;
    @NotNull(message = "voteId不能为空")
    private Long voteId;
    private Integer page = 1;
    private Integer size = 10;
    private Integer voteStatus;
    private String memberName;
    private boolean needPage = true;

    public VoteExportDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getVoteId() {
        return this.voteId;
    }

    public Integer getPage() {
        return this.page;
    }

    public Integer getSize() {
        return this.size;
    }

    public Integer getVoteStatus() {
        return this.voteStatus;
    }

    public String getMemberName() {
        return this.memberName;
    }

    public boolean isNeedPage() {
        return this.needPage;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setVoteId(final Long voteId) {
        this.voteId = voteId;
    }

    public void setPage(final Integer page) {
        this.page = page;
    }

    public void setSize(final Integer size) {
        this.size = size;
    }

    public void setVoteStatus(final Integer voteStatus) {
        this.voteStatus = voteStatus;
    }

    public void setMemberName(final String memberName) {
        this.memberName = memberName;
    }

    public void setNeedPage(final boolean needPage) {
        this.needPage = needPage;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof VoteExportDto)) return false;
        final VoteExportDto other = (VoteExportDto) o;
        if (!other.canEqual((Object) this)) return false;
        if (this.isNeedPage() != other.isNeedPage()) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$voteId = this.getVoteId();
        final Object other$voteId = other.getVoteId();
        if (this$voteId == null ? other$voteId != null : !this$voteId.equals(other$voteId)) return false;
        final Object this$page = this.getPage();
        final Object other$page = other.getPage();
        if (this$page == null ? other$page != null : !this$page.equals(other$page)) return false;
        final Object this$size = this.getSize();
        final Object other$size = other.getSize();
        if (this$size == null ? other$size != null : !this$size.equals(other$size)) return false;
        final Object this$voteStatus = this.getVoteStatus();
        final Object other$voteStatus = other.getVoteStatus();
        if (this$voteStatus == null ? other$voteStatus != null : !this$voteStatus.equals(other$voteStatus)) return false;
        final Object this$memberName = this.getMemberName();
        final Object other$memberName = other.getMemberName();
        if (this$memberName == null ? other$memberName != null : !this$memberName.equals(other$memberName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof VoteExportDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        result = result * PRIME + (this.isNeedPage() ? 79 : 97);
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $voteId = this.getVoteId();
        result = result * PRIME + ($voteId == null ? 43 : $voteId.hashCode());
        final Object $page = this.getPage();
        result = result * PRIME + ($page == null ? 43 : $page.hashCode());
        final Object $size = this.getSize();
        result = result * PRIME + ($size == null ? 43 : $size.hashCode());
        final Object $voteStatus = this.getVoteStatus();
        result = result * PRIME + ($voteStatus == null ? 43 : $voteStatus.hashCode());
        final Object $memberName = this.getMemberName();
        result = result * PRIME + ($memberName == null ? 43 : $memberName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "VoteExportDto(shId=" + this.getShId() + ", voteId=" + this.getVoteId() + ", page=" + this.getPage() + ", size=" + this.getSize() + ", voteStatus=" + this.getVoteStatus() + ", memberName=" + this.getMemberName() + ", needPage=" + this.isNeedPage() + ")";
    }
}
