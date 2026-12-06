package com.shy.db.vo;

/**
 * 官网培训主页：窗口函数查询结果行（含分区信息）
 */
public class PcCourseHomeRowVo {
    private Integer sectionTagId;
    private String sectionTagName;
    private Integer sectionSortOrder;
    private Long id;
    private Integer shId;
    private String title;
    private String thumbImg;
    private String tagId;
    private Integer sortOrder;
    private Integer rowNum;
    private Integer sectionCnt;

    public PcCourseHomeRowVo() {
    }

    public Integer getSectionTagId() {
        return this.sectionTagId;
    }

    public String getSectionTagName() {
        return this.sectionTagName;
    }

    public Integer getSectionSortOrder() {
        return this.sectionSortOrder;
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public String getTitle() {
        return this.title;
    }

    public String getThumbImg() {
        return this.thumbImg;
    }

    public String getTagId() {
        return this.tagId;
    }

    public Integer getSortOrder() {
        return this.sortOrder;
    }

    public Integer getRowNum() {
        return this.rowNum;
    }

    public Integer getSectionCnt() {
        return this.sectionCnt;
    }

    public void setSectionTagId(final Integer sectionTagId) {
        this.sectionTagId = sectionTagId;
    }

    public void setSectionTagName(final String sectionTagName) {
        this.sectionTagName = sectionTagName;
    }

    public void setSectionSortOrder(final Integer sectionSortOrder) {
        this.sectionSortOrder = sectionSortOrder;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    public void setThumbImg(final String thumbImg) {
        this.thumbImg = thumbImg;
    }

    public void setTagId(final String tagId) {
        this.tagId = tagId;
    }

    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public void setRowNum(final Integer rowNum) {
        this.rowNum = rowNum;
    }

    public void setSectionCnt(final Integer sectionCnt) {
        this.sectionCnt = sectionCnt;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof PcCourseHomeRowVo)) return false;
        final PcCourseHomeRowVo other = (PcCourseHomeRowVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$sectionTagId = this.getSectionTagId();
        final Object other$sectionTagId = other.getSectionTagId();
        if (this$sectionTagId == null ? other$sectionTagId != null : !this$sectionTagId.equals(other$sectionTagId)) return false;
        final Object this$sectionSortOrder = this.getSectionSortOrder();
        final Object other$sectionSortOrder = other.getSectionSortOrder();
        if (this$sectionSortOrder == null ? other$sectionSortOrder != null : !this$sectionSortOrder.equals(other$sectionSortOrder)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$rowNum = this.getRowNum();
        final Object other$rowNum = other.getRowNum();
        if (this$rowNum == null ? other$rowNum != null : !this$rowNum.equals(other$rowNum)) return false;
        final Object this$sectionCnt = this.getSectionCnt();
        final Object other$sectionCnt = other.getSectionCnt();
        if (this$sectionCnt == null ? other$sectionCnt != null : !this$sectionCnt.equals(other$sectionCnt)) return false;
        final Object this$sectionTagName = this.getSectionTagName();
        final Object other$sectionTagName = other.getSectionTagName();
        if (this$sectionTagName == null ? other$sectionTagName != null : !this$sectionTagName.equals(other$sectionTagName)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$thumbImg = this.getThumbImg();
        final Object other$thumbImg = other.getThumbImg();
        if (this$thumbImg == null ? other$thumbImg != null : !this$thumbImg.equals(other$thumbImg)) return false;
        final Object this$tagId = this.getTagId();
        final Object other$tagId = other.getTagId();
        if (this$tagId == null ? other$tagId != null : !this$tagId.equals(other$tagId)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof PcCourseHomeRowVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $sectionTagId = this.getSectionTagId();
        result = result * PRIME + ($sectionTagId == null ? 43 : $sectionTagId.hashCode());
        final Object $sectionSortOrder = this.getSectionSortOrder();
        result = result * PRIME + ($sectionSortOrder == null ? 43 : $sectionSortOrder.hashCode());
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $rowNum = this.getRowNum();
        result = result * PRIME + ($rowNum == null ? 43 : $rowNum.hashCode());
        final Object $sectionCnt = this.getSectionCnt();
        result = result * PRIME + ($sectionCnt == null ? 43 : $sectionCnt.hashCode());
        final Object $sectionTagName = this.getSectionTagName();
        result = result * PRIME + ($sectionTagName == null ? 43 : $sectionTagName.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $thumbImg = this.getThumbImg();
        result = result * PRIME + ($thumbImg == null ? 43 : $thumbImg.hashCode());
        final Object $tagId = this.getTagId();
        result = result * PRIME + ($tagId == null ? 43 : $tagId.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "PcCourseHomeRowVo(sectionTagId=" + this.getSectionTagId() + ", sectionTagName=" + this.getSectionTagName() + ", sectionSortOrder=" + this.getSectionSortOrder() + ", id=" + this.getId() + ", shId=" + this.getShId() + ", title=" + this.getTitle() + ", thumbImg=" + this.getThumbImg() + ", tagId=" + this.getTagId() + ", sortOrder=" + this.getSortOrder() + ", rowNum=" + this.getRowNum() + ", sectionCnt=" + this.getSectionCnt() + ")";
    }
}
