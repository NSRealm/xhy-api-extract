package com.shy.db.vo;

public class UserAttendTypeCountVo {
    private Integer subjectType;
    private String typeName;
    private Long count;

    public UserAttendTypeCountVo() {
    }

    public Integer getSubjectType() {
        return this.subjectType;
    }

    public String getTypeName() {
        return this.typeName;
    }

    public Long getCount() {
        return this.count;
    }

    public void setSubjectType(final Integer subjectType) {
        this.subjectType = subjectType;
    }

    public void setTypeName(final String typeName) {
        this.typeName = typeName;
    }

    public void setCount(final Long count) {
        this.count = count;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof UserAttendTypeCountVo)) return false;
        final UserAttendTypeCountVo other = (UserAttendTypeCountVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$subjectType = this.getSubjectType();
        final Object other$subjectType = other.getSubjectType();
        if (this$subjectType == null ? other$subjectType != null : !this$subjectType.equals(other$subjectType)) return false;
        final Object this$count = this.getCount();
        final Object other$count = other.getCount();
        if (this$count == null ? other$count != null : !this$count.equals(other$count)) return false;
        final Object this$typeName = this.getTypeName();
        final Object other$typeName = other.getTypeName();
        if (this$typeName == null ? other$typeName != null : !this$typeName.equals(other$typeName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof UserAttendTypeCountVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $subjectType = this.getSubjectType();
        result = result * PRIME + ($subjectType == null ? 43 : $subjectType.hashCode());
        final Object $count = this.getCount();
        result = result * PRIME + ($count == null ? 43 : $count.hashCode());
        final Object $typeName = this.getTypeName();
        result = result * PRIME + ($typeName == null ? 43 : $typeName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "UserAttendTypeCountVo(subjectType=" + this.getSubjectType() + ", typeName=" + this.getTypeName() + ", count=" + this.getCount() + ")";
    }
}
