package com.shy.db.entity;

import com.shy.common.util.Valid;
import com.shy.common.dto.TenantShIdBody;
import java.io.Serializable;
import java.util.Date;
import javax.persistence.Column;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Table(name = "`xhy_continue_education`")
public class XhyContinueEducation implements Serializable, TenantShIdBody {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @NotNull(groups = Valid.Update.class, message = "id can\'t be null!")
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 标题
     */
    @Column(name = "`title`")
    @NotBlank(groups = {Valid.Create.class, Valid.Update.class}, message = "title can\'t be null!")
    private String title;
    /**
     * 配图
     */
    @Column(name = "`thumb_img`")
    private String thumbImg;
    /**
     * 简介
     */
    @Column(name = "`description`")
    private String description;
    /**
     * 年度
     */
    @Column(name = "`edu_year`")
    private Integer eduYear;
    /**
     * 发布状态
     */
    @Column(name = "`publish_status`")
    private Boolean publishStatus;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    private static final long serialVersionUID = 1L;
    @NotNull(groups = {Valid.Create.class, Valid.Update.class}, message = "signUpInfo can\'t be null!")
    private XhySignUpInfo signUpInfo;
    /**
     * 当前用户在该继续教育下有效报名记录数（非表字段，详情接口按登录用户填充）
     */
    @Transient
    private Integer registerCount;

    public XhyContinueEducation() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 标题
     */
    public String getTitle() {
        return this.title;
    }

    /**
     * 配图
     */
    public String getThumbImg() {
        return this.thumbImg;
    }

    /**
     * 简介
     */
    public String getDescription() {
        return this.description;
    }

    /**
     * 年度
     */
    public Integer getEduYear() {
        return this.eduYear;
    }

    /**
     * 发布状态
     */
    public Boolean getPublishStatus() {
        return this.publishStatus;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public Boolean getDeleted() {
        return this.deleted;
    }

    public XhySignUpInfo getSignUpInfo() {
        return this.signUpInfo;
    }

    /**
     * 当前用户在该继续教育下有效报名记录数（非表字段，详情接口按登录用户填充）
     */
    public Integer getRegisterCount() {
        return this.registerCount;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 标题
     */
    public void setTitle(final String title) {
        this.title = title;
    }

    /**
     * 配图
     */
    public void setThumbImg(final String thumbImg) {
        this.thumbImg = thumbImg;
    }

    /**
     * 简介
     */
    public void setDescription(final String description) {
        this.description = description;
    }

    /**
     * 年度
     */
    public void setEduYear(final Integer eduYear) {
        this.eduYear = eduYear;
    }

    /**
     * 发布状态
     */
    public void setPublishStatus(final Boolean publishStatus) {
        this.publishStatus = publishStatus;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    public void setSignUpInfo(final XhySignUpInfo signUpInfo) {
        this.signUpInfo = signUpInfo;
    }

    /**
     * 当前用户在该继续教育下有效报名记录数（非表字段，详情接口按登录用户填充）
     */
    public void setRegisterCount(final Integer registerCount) {
        this.registerCount = registerCount;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyContinueEducation)) return false;
        final XhyContinueEducation other = (XhyContinueEducation) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$eduYear = this.getEduYear();
        final Object other$eduYear = other.getEduYear();
        if (this$eduYear == null ? other$eduYear != null : !this$eduYear.equals(other$eduYear)) return false;
        final Object this$publishStatus = this.getPublishStatus();
        final Object other$publishStatus = other.getPublishStatus();
        if (this$publishStatus == null ? other$publishStatus != null : !this$publishStatus.equals(other$publishStatus)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$registerCount = this.getRegisterCount();
        final Object other$registerCount = other.getRegisterCount();
        if (this$registerCount == null ? other$registerCount != null : !this$registerCount.equals(other$registerCount)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$thumbImg = this.getThumbImg();
        final Object other$thumbImg = other.getThumbImg();
        if (this$thumbImg == null ? other$thumbImg != null : !this$thumbImg.equals(other$thumbImg)) return false;
        final Object this$description = this.getDescription();
        final Object other$description = other.getDescription();
        if (this$description == null ? other$description != null : !this$description.equals(other$description)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$signUpInfo = this.getSignUpInfo();
        final Object other$signUpInfo = other.getSignUpInfo();
        if (this$signUpInfo == null ? other$signUpInfo != null : !this$signUpInfo.equals(other$signUpInfo)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyContinueEducation;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $eduYear = this.getEduYear();
        result = result * PRIME + ($eduYear == null ? 43 : $eduYear.hashCode());
        final Object $publishStatus = this.getPublishStatus();
        result = result * PRIME + ($publishStatus == null ? 43 : $publishStatus.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $registerCount = this.getRegisterCount();
        result = result * PRIME + ($registerCount == null ? 43 : $registerCount.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $thumbImg = this.getThumbImg();
        result = result * PRIME + ($thumbImg == null ? 43 : $thumbImg.hashCode());
        final Object $description = this.getDescription();
        result = result * PRIME + ($description == null ? 43 : $description.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $signUpInfo = this.getSignUpInfo();
        result = result * PRIME + ($signUpInfo == null ? 43 : $signUpInfo.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyContinueEducation(id=" + this.getId() + ", shId=" + this.getShId() + ", title=" + this.getTitle() + ", thumbImg=" + this.getThumbImg() + ", description=" + this.getDescription() + ", eduYear=" + this.getEduYear() + ", publishStatus=" + this.getPublishStatus() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", signUpInfo=" + this.getSignUpInfo() + ", registerCount=" + this.getRegisterCount() + ")";
    }
}
