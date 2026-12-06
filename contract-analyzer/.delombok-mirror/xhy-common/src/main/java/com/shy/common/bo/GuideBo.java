package com.shy.common.bo;

public class GuideBo {
    private Integer id;
    private Integer shId;
    private String thumbImg;
    private String title;
    private String foreword;

    public GuideBo() {
    }

    public Integer getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public String getThumbImg() {
        return this.thumbImg;
    }

    public String getTitle() {
        return this.title;
    }

    public String getForeword() {
        return this.foreword;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setThumbImg(final String thumbImg) {
        this.thumbImg = thumbImg;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    public void setForeword(final String foreword) {
        this.foreword = foreword;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof GuideBo)) return false;
        final GuideBo other = (GuideBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$thumbImg = this.getThumbImg();
        final Object other$thumbImg = other.getThumbImg();
        if (this$thumbImg == null ? other$thumbImg != null : !this$thumbImg.equals(other$thumbImg)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$foreword = this.getForeword();
        final Object other$foreword = other.getForeword();
        if (this$foreword == null ? other$foreword != null : !this$foreword.equals(other$foreword)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof GuideBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $thumbImg = this.getThumbImg();
        result = result * PRIME + ($thumbImg == null ? 43 : $thumbImg.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $foreword = this.getForeword();
        result = result * PRIME + ($foreword == null ? 43 : $foreword.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "GuideBo(id=" + this.getId() + ", shId=" + this.getShId() + ", thumbImg=" + this.getThumbImg() + ", title=" + this.getTitle() + ", foreword=" + this.getForeword() + ")";
    }
}
