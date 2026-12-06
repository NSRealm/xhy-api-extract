package com.shy.common.bo;

import com.alibaba.excel.annotation.ExcelProperty;

/**
 * @desc 活动现场表决结果导出
 */
public class ActivityVoteResultExportBo {
    @ExcelProperty("总体排序")
    private Integer sort;
    @ExcelProperty("小组排序")
    private Integer groupSort;
    @ExcelProperty("申报项目名称")
    private String title;
    @ExcelProperty("同意")
    private Integer agreeNum;
    @ExcelProperty("不同意")
    private Integer disagreeNum;
    @ExcelProperty("弃权")
    private Integer abstentionNum;

    public ActivityVoteResultExportBo() {
    }

    public Integer getSort() {
        return this.sort;
    }

    public Integer getGroupSort() {
        return this.groupSort;
    }

    public String getTitle() {
        return this.title;
    }

    public Integer getAgreeNum() {
        return this.agreeNum;
    }

    public Integer getDisagreeNum() {
        return this.disagreeNum;
    }

    public Integer getAbstentionNum() {
        return this.abstentionNum;
    }

    public void setSort(final Integer sort) {
        this.sort = sort;
    }

    public void setGroupSort(final Integer groupSort) {
        this.groupSort = groupSort;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    public void setAgreeNum(final Integer agreeNum) {
        this.agreeNum = agreeNum;
    }

    public void setDisagreeNum(final Integer disagreeNum) {
        this.disagreeNum = disagreeNum;
    }

    public void setAbstentionNum(final Integer abstentionNum) {
        this.abstentionNum = abstentionNum;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ActivityVoteResultExportBo)) return false;
        final ActivityVoteResultExportBo other = (ActivityVoteResultExportBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$sort = this.getSort();
        final Object other$sort = other.getSort();
        if (this$sort == null ? other$sort != null : !this$sort.equals(other$sort)) return false;
        final Object this$groupSort = this.getGroupSort();
        final Object other$groupSort = other.getGroupSort();
        if (this$groupSort == null ? other$groupSort != null : !this$groupSort.equals(other$groupSort)) return false;
        final Object this$agreeNum = this.getAgreeNum();
        final Object other$agreeNum = other.getAgreeNum();
        if (this$agreeNum == null ? other$agreeNum != null : !this$agreeNum.equals(other$agreeNum)) return false;
        final Object this$disagreeNum = this.getDisagreeNum();
        final Object other$disagreeNum = other.getDisagreeNum();
        if (this$disagreeNum == null ? other$disagreeNum != null : !this$disagreeNum.equals(other$disagreeNum)) return false;
        final Object this$abstentionNum = this.getAbstentionNum();
        final Object other$abstentionNum = other.getAbstentionNum();
        if (this$abstentionNum == null ? other$abstentionNum != null : !this$abstentionNum.equals(other$abstentionNum)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ActivityVoteResultExportBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $sort = this.getSort();
        result = result * PRIME + ($sort == null ? 43 : $sort.hashCode());
        final Object $groupSort = this.getGroupSort();
        result = result * PRIME + ($groupSort == null ? 43 : $groupSort.hashCode());
        final Object $agreeNum = this.getAgreeNum();
        result = result * PRIME + ($agreeNum == null ? 43 : $agreeNum.hashCode());
        final Object $disagreeNum = this.getDisagreeNum();
        result = result * PRIME + ($disagreeNum == null ? 43 : $disagreeNum.hashCode());
        final Object $abstentionNum = this.getAbstentionNum();
        result = result * PRIME + ($abstentionNum == null ? 43 : $abstentionNum.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ActivityVoteResultExportBo(sort=" + this.getSort() + ", groupSort=" + this.getGroupSort() + ", title=" + this.getTitle() + ", agreeNum=" + this.getAgreeNum() + ", disagreeNum=" + this.getDisagreeNum() + ", abstentionNum=" + this.getAbstentionNum() + ")";
    }
}
