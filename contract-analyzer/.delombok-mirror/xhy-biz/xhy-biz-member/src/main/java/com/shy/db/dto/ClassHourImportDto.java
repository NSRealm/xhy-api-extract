package com.shy.db.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;

public class ClassHourImportDto {
    @ExcelProperty("手机号码")
    private String memberName;
    @ExcelProperty("学时事项")
    private String content;
    @ExcelProperty("时间")
    private String time;
    @ExcelProperty("学时")
    private Float classHours;
    /**
     * 学时类型（可缺省=常规培训），模板旧版没有该列
     */
    @ExcelProperty("学时类型")
    private String classHourTypeName;
    /**
     * 学时年度（可空=通用学时），模板旧版没有该列
     */
    @ExcelProperty("学时年度")
    private String classHourYear;
    @ExcelIgnore
    private Integer shId;
    @ExcelIgnore
    private Long memberId;
    @ExcelIgnore
    private Long userId;
    /**
     * 解析后的学时类型（1常规培训 2继续教育）
     */
    @ExcelIgnore
    private Integer classHourType;
    /**
     * 解析后的学时年度，空表示通用学时
     */
    @ExcelIgnore
    private Integer classHourYearValue;
    @ExcelIgnore
    private Integer rowIndex;

    public ClassHourImportDto() {
    }

    public String getMemberName() {
        return this.memberName;
    }

    public String getContent() {
        return this.content;
    }

    public String getTime() {
        return this.time;
    }

    public Float getClassHours() {
        return this.classHours;
    }

    /**
     * 学时类型（可缺省=常规培训），模板旧版没有该列
     */
    public String getClassHourTypeName() {
        return this.classHourTypeName;
    }

    /**
     * 学时年度（可空=通用学时），模板旧版没有该列
     */
    public String getClassHourYear() {
        return this.classHourYear;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public Long getUserId() {
        return this.userId;
    }

    /**
     * 解析后的学时类型（1常规培训 2继续教育）
     */
    public Integer getClassHourType() {
        return this.classHourType;
    }

    /**
     * 解析后的学时年度，空表示通用学时
     */
    public Integer getClassHourYearValue() {
        return this.classHourYearValue;
    }

    public Integer getRowIndex() {
        return this.rowIndex;
    }

    public void setMemberName(final String memberName) {
        this.memberName = memberName;
    }

    public void setContent(final String content) {
        this.content = content;
    }

    public void setTime(final String time) {
        this.time = time;
    }

    public void setClassHours(final Float classHours) {
        this.classHours = classHours;
    }

    /**
     * 学时类型（可缺省=常规培训），模板旧版没有该列
     */
    public void setClassHourTypeName(final String classHourTypeName) {
        this.classHourTypeName = classHourTypeName;
    }

    /**
     * 学时年度（可空=通用学时），模板旧版没有该列
     */
    public void setClassHourYear(final String classHourYear) {
        this.classHourYear = classHourYear;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    /**
     * 解析后的学时类型（1常规培训 2继续教育）
     */
    public void setClassHourType(final Integer classHourType) {
        this.classHourType = classHourType;
    }

    /**
     * 解析后的学时年度，空表示通用学时
     */
    public void setClassHourYearValue(final Integer classHourYearValue) {
        this.classHourYearValue = classHourYearValue;
    }

    public void setRowIndex(final Integer rowIndex) {
        this.rowIndex = rowIndex;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ClassHourImportDto)) return false;
        final ClassHourImportDto other = (ClassHourImportDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$classHours = this.getClassHours();
        final Object other$classHours = other.getClassHours();
        if (this$classHours == null ? other$classHours != null : !this$classHours.equals(other$classHours)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$classHourType = this.getClassHourType();
        final Object other$classHourType = other.getClassHourType();
        if (this$classHourType == null ? other$classHourType != null : !this$classHourType.equals(other$classHourType)) return false;
        final Object this$classHourYearValue = this.getClassHourYearValue();
        final Object other$classHourYearValue = other.getClassHourYearValue();
        if (this$classHourYearValue == null ? other$classHourYearValue != null : !this$classHourYearValue.equals(other$classHourYearValue)) return false;
        final Object this$rowIndex = this.getRowIndex();
        final Object other$rowIndex = other.getRowIndex();
        if (this$rowIndex == null ? other$rowIndex != null : !this$rowIndex.equals(other$rowIndex)) return false;
        final Object this$memberName = this.getMemberName();
        final Object other$memberName = other.getMemberName();
        if (this$memberName == null ? other$memberName != null : !this$memberName.equals(other$memberName)) return false;
        final Object this$content = this.getContent();
        final Object other$content = other.getContent();
        if (this$content == null ? other$content != null : !this$content.equals(other$content)) return false;
        final Object this$time = this.getTime();
        final Object other$time = other.getTime();
        if (this$time == null ? other$time != null : !this$time.equals(other$time)) return false;
        final Object this$classHourTypeName = this.getClassHourTypeName();
        final Object other$classHourTypeName = other.getClassHourTypeName();
        if (this$classHourTypeName == null ? other$classHourTypeName != null : !this$classHourTypeName.equals(other$classHourTypeName)) return false;
        final Object this$classHourYear = this.getClassHourYear();
        final Object other$classHourYear = other.getClassHourYear();
        if (this$classHourYear == null ? other$classHourYear != null : !this$classHourYear.equals(other$classHourYear)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ClassHourImportDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $classHours = this.getClassHours();
        result = result * PRIME + ($classHours == null ? 43 : $classHours.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $classHourType = this.getClassHourType();
        result = result * PRIME + ($classHourType == null ? 43 : $classHourType.hashCode());
        final Object $classHourYearValue = this.getClassHourYearValue();
        result = result * PRIME + ($classHourYearValue == null ? 43 : $classHourYearValue.hashCode());
        final Object $rowIndex = this.getRowIndex();
        result = result * PRIME + ($rowIndex == null ? 43 : $rowIndex.hashCode());
        final Object $memberName = this.getMemberName();
        result = result * PRIME + ($memberName == null ? 43 : $memberName.hashCode());
        final Object $content = this.getContent();
        result = result * PRIME + ($content == null ? 43 : $content.hashCode());
        final Object $time = this.getTime();
        result = result * PRIME + ($time == null ? 43 : $time.hashCode());
        final Object $classHourTypeName = this.getClassHourTypeName();
        result = result * PRIME + ($classHourTypeName == null ? 43 : $classHourTypeName.hashCode());
        final Object $classHourYear = this.getClassHourYear();
        result = result * PRIME + ($classHourYear == null ? 43 : $classHourYear.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ClassHourImportDto(memberName=" + this.getMemberName() + ", content=" + this.getContent() + ", time=" + this.getTime() + ", classHours=" + this.getClassHours() + ", classHourTypeName=" + this.getClassHourTypeName() + ", classHourYear=" + this.getClassHourYear() + ", shId=" + this.getShId() + ", memberId=" + this.getMemberId() + ", userId=" + this.getUserId() + ", classHourType=" + this.getClassHourType() + ", classHourYearValue=" + this.getClassHourYearValue() + ", rowIndex=" + this.getRowIndex() + ")";
    }
}
