package com.shy.db.entity;

import com.fasterxml.jackson.annotation.JsonView;
import com.shy.common.itfc.ListView;
import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`zp_exhibition_company_show`")
public class ZpExhibitionCompanyShow implements Serializable {
    @JsonView({ListView.class})
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @JsonView({ListView.class})
    @Column(name = "`sh_id`")
    private Integer shId;
    @JsonView({ListView.class})
    @Column(name = "`exhibition_id`")
    private Long exhibitionId;
    @JsonView({ListView.class})
    @Column(name = "`company_show_id`")
    private Integer companyShowId;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    /**
     * 运行时在 xhy-db 层从 ZpCompanyShow（xhy-db-content）装配名称与缩略图。
     */
    @Transient
    private String companyName;
    @Transient
    private String thumbImg;
    private static final long serialVersionUID = 1L;

    public ZpExhibitionCompanyShow() {
    }

    public Integer getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getExhibitionId() {
        return this.exhibitionId;
    }

    public Integer getCompanyShowId() {
        return this.companyShowId;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    /**
     * 运行时在 xhy-db 层从 ZpCompanyShow（xhy-db-content）装配名称与缩略图。
     */
    public String getCompanyName() {
        return this.companyName;
    }

    public String getThumbImg() {
        return this.thumbImg;
    }

    @JsonView({ListView.class})
    public void setId(final Integer id) {
        this.id = id;
    }

    @JsonView({ListView.class})
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    @JsonView({ListView.class})
    public void setExhibitionId(final Long exhibitionId) {
        this.exhibitionId = exhibitionId;
    }

    @JsonView({ListView.class})
    public void setCompanyShowId(final Integer companyShowId) {
        this.companyShowId = companyShowId;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 运行时在 xhy-db 层从 ZpCompanyShow（xhy-db-content）装配名称与缩略图。
     */
    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setThumbImg(final String thumbImg) {
        this.thumbImg = thumbImg;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ZpExhibitionCompanyShow)) return false;
        final ZpExhibitionCompanyShow other = (ZpExhibitionCompanyShow) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$exhibitionId = this.getExhibitionId();
        final Object other$exhibitionId = other.getExhibitionId();
        if (this$exhibitionId == null ? other$exhibitionId != null : !this$exhibitionId.equals(other$exhibitionId)) return false;
        final Object this$companyShowId = this.getCompanyShowId();
        final Object other$companyShowId = other.getCompanyShowId();
        if (this$companyShowId == null ? other$companyShowId != null : !this$companyShowId.equals(other$companyShowId)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$thumbImg = this.getThumbImg();
        final Object other$thumbImg = other.getThumbImg();
        if (this$thumbImg == null ? other$thumbImg != null : !this$thumbImg.equals(other$thumbImg)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ZpExhibitionCompanyShow;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $exhibitionId = this.getExhibitionId();
        result = result * PRIME + ($exhibitionId == null ? 43 : $exhibitionId.hashCode());
        final Object $companyShowId = this.getCompanyShowId();
        result = result * PRIME + ($companyShowId == null ? 43 : $companyShowId.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $thumbImg = this.getThumbImg();
        result = result * PRIME + ($thumbImg == null ? 43 : $thumbImg.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ZpExhibitionCompanyShow(id=" + this.getId() + ", shId=" + this.getShId() + ", exhibitionId=" + this.getExhibitionId() + ", companyShowId=" + this.getCompanyShowId() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", companyName=" + this.getCompanyName() + ", thumbImg=" + this.getThumbImg() + ")";
    }
}
