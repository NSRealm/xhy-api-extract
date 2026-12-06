package com.shy.common.dto;

public class ProjectElectionOptionDto {
    private Long id;
    private String name;
    private Integer electionNum;
    private Integer sortOrder;

    public ProjectElectionOptionDto() {
    }

    public Long getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }

    public Integer getElectionNum() {
        return this.electionNum;
    }

    public Integer getSortOrder() {
        return this.sortOrder;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setName(final String name) {
        this.name = name;
    }

    public void setElectionNum(final Integer electionNum) {
        this.electionNum = electionNum;
    }

    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ProjectElectionOptionDto)) return false;
        final ProjectElectionOptionDto other = (ProjectElectionOptionDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$electionNum = this.getElectionNum();
        final Object other$electionNum = other.getElectionNum();
        if (this$electionNum == null ? other$electionNum != null : !this$electionNum.equals(other$electionNum)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$name = this.getName();
        final Object other$name = other.getName();
        if (this$name == null ? other$name != null : !this$name.equals(other$name)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ProjectElectionOptionDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $electionNum = this.getElectionNum();
        result = result * PRIME + ($electionNum == null ? 43 : $electionNum.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $name = this.getName();
        result = result * PRIME + ($name == null ? 43 : $name.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ProjectElectionOptionDto(id=" + this.getId() + ", name=" + this.getName() + ", electionNum=" + this.getElectionNum() + ", sortOrder=" + this.getSortOrder() + ")";
    }
}
