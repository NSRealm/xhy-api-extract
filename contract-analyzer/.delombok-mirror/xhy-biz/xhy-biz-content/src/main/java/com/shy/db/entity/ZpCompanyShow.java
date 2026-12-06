package com.shy.db.entity;

import com.fasterxml.jackson.annotation.JsonView;
import com.shy.common.dto.TenantShIdBody;
import com.shy.common.itfc.HasSort;
import com.shy.common.itfc.ListView;
import com.shy.common.util.Valid;
import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Table(name = "`zp_company_show`")
public class ZpCompanyShow implements Serializable, HasSort<Integer>, TenantShIdBody {
    @JsonView({ListView.class})
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @NotNull(groups = Valid.Update.class, message = "id can\'t be null!")
    private Integer id;
    @Column(name = "`sh_id`")
    private Integer shId;
    @Column(name = "`company_id`")
    private Long companyId;
    @Column(name = "`sort_order`")
    private Integer sortOrder;
    @JsonView({ListView.class})
    @Column(name = "`company_name`")
    @NotBlank(message = "companyName can\'t be null!")
    private String companyName;
    @Column(name = "`company_address`")
    @NotBlank(message = "companyAddress can\'t be null!")
    private String companyAddress;
    @Column(name = "`mobile`")
    private String mobile;
    @Column(name = "title")
    private String title;
    @Column(name = "`job_name`")
    private String jobName;
    @Column(name = "`app_id`")
    private String appId;
    @Column(name = "`type`")
    private Integer type;
    @Column(name = "`service_type_id`")
    private Integer serviceTypeId;
    @JsonView({ListView.class})
    @Column(name = "`thumb_img`")
    @NotBlank(message = "thumbImg can\'t be null!")
    private String thumbImg;
    @Column(name = "`longitude`")
    private String longitude;
    @Column(name = "`latitude`")
    private String latitude;
    @Column(name = "`audit_status`")
    private Byte auditStatus;
    @Column(name = "`publish_status`")
    private Boolean publishStatus;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Column(name = "`company_brief`")
    private String companyBrief;
    /**
     * 分类id 对应xhy_classification
     */
    @Column(name = "`classification_id`")
    private String classificationId;
    @Transient
    private Integer likes;
    @Transient
    private Integer views;
    /**
     * 该公司的会员身份的jobNameList
     */
    @Transient
    private List<String> jobNameList;
    private static final long serialVersionUID = 1L;

    public ZpCompanyShow() {
    }

    public Integer getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getCompanyId() {
        return this.companyId;
    }

    public Integer getSortOrder() {
        return this.sortOrder;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getCompanyAddress() {
        return this.companyAddress;
    }

    public String getMobile() {
        return this.mobile;
    }

    public String getTitle() {
        return this.title;
    }

    public String getJobName() {
        return this.jobName;
    }

    public String getAppId() {
        return this.appId;
    }

    public Integer getType() {
        return this.type;
    }

    public Integer getServiceTypeId() {
        return this.serviceTypeId;
    }

    public String getThumbImg() {
        return this.thumbImg;
    }

    public String getLongitude() {
        return this.longitude;
    }

    public String getLatitude() {
        return this.latitude;
    }

    public Byte getAuditStatus() {
        return this.auditStatus;
    }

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

    public String getCompanyBrief() {
        return this.companyBrief;
    }

    /**
     * 分类id 对应xhy_classification
     */
    public String getClassificationId() {
        return this.classificationId;
    }

    public Integer getLikes() {
        return this.likes;
    }

    public Integer getViews() {
        return this.views;
    }

    /**
     * 该公司的会员身份的jobNameList
     */
    public List<String> getJobNameList() {
        return this.jobNameList;
    }

    @JsonView({ListView.class})
    public void setId(final Integer id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    @JsonView({ListView.class})
    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setCompanyAddress(final String companyAddress) {
        this.companyAddress = companyAddress;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setAppId(final String appId) {
        this.appId = appId;
    }

    public void setType(final Integer type) {
        this.type = type;
    }

    public void setServiceTypeId(final Integer serviceTypeId) {
        this.serviceTypeId = serviceTypeId;
    }

    @JsonView({ListView.class})
    public void setThumbImg(final String thumbImg) {
        this.thumbImg = thumbImg;
    }

    public void setLongitude(final String longitude) {
        this.longitude = longitude;
    }

    public void setLatitude(final String latitude) {
        this.latitude = latitude;
    }

    public void setAuditStatus(final Byte auditStatus) {
        this.auditStatus = auditStatus;
    }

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

    public void setCompanyBrief(final String companyBrief) {
        this.companyBrief = companyBrief;
    }

    /**
     * 分类id 对应xhy_classification
     */
    public void setClassificationId(final String classificationId) {
        this.classificationId = classificationId;
    }

    public void setLikes(final Integer likes) {
        this.likes = likes;
    }

    public void setViews(final Integer views) {
        this.views = views;
    }

    /**
     * 该公司的会员身份的jobNameList
     */
    public void setJobNameList(final List<String> jobNameList) {
        this.jobNameList = jobNameList;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ZpCompanyShow)) return false;
        final ZpCompanyShow other = (ZpCompanyShow) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$serviceTypeId = this.getServiceTypeId();
        final Object other$serviceTypeId = other.getServiceTypeId();
        if (this$serviceTypeId == null ? other$serviceTypeId != null : !this$serviceTypeId.equals(other$serviceTypeId)) return false;
        final Object this$auditStatus = this.getAuditStatus();
        final Object other$auditStatus = other.getAuditStatus();
        if (this$auditStatus == null ? other$auditStatus != null : !this$auditStatus.equals(other$auditStatus)) return false;
        final Object this$publishStatus = this.getPublishStatus();
        final Object other$publishStatus = other.getPublishStatus();
        if (this$publishStatus == null ? other$publishStatus != null : !this$publishStatus.equals(other$publishStatus)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$likes = this.getLikes();
        final Object other$likes = other.getLikes();
        if (this$likes == null ? other$likes != null : !this$likes.equals(other$likes)) return false;
        final Object this$views = this.getViews();
        final Object other$views = other.getViews();
        if (this$views == null ? other$views != null : !this$views.equals(other$views)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$companyAddress = this.getCompanyAddress();
        final Object other$companyAddress = other.getCompanyAddress();
        if (this$companyAddress == null ? other$companyAddress != null : !this$companyAddress.equals(other$companyAddress)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$appId = this.getAppId();
        final Object other$appId = other.getAppId();
        if (this$appId == null ? other$appId != null : !this$appId.equals(other$appId)) return false;
        final Object this$thumbImg = this.getThumbImg();
        final Object other$thumbImg = other.getThumbImg();
        if (this$thumbImg == null ? other$thumbImg != null : !this$thumbImg.equals(other$thumbImg)) return false;
        final Object this$longitude = this.getLongitude();
        final Object other$longitude = other.getLongitude();
        if (this$longitude == null ? other$longitude != null : !this$longitude.equals(other$longitude)) return false;
        final Object this$latitude = this.getLatitude();
        final Object other$latitude = other.getLatitude();
        if (this$latitude == null ? other$latitude != null : !this$latitude.equals(other$latitude)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$companyBrief = this.getCompanyBrief();
        final Object other$companyBrief = other.getCompanyBrief();
        if (this$companyBrief == null ? other$companyBrief != null : !this$companyBrief.equals(other$companyBrief)) return false;
        final Object this$classificationId = this.getClassificationId();
        final Object other$classificationId = other.getClassificationId();
        if (this$classificationId == null ? other$classificationId != null : !this$classificationId.equals(other$classificationId)) return false;
        final Object this$jobNameList = this.getJobNameList();
        final Object other$jobNameList = other.getJobNameList();
        if (this$jobNameList == null ? other$jobNameList != null : !this$jobNameList.equals(other$jobNameList)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ZpCompanyShow;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $serviceTypeId = this.getServiceTypeId();
        result = result * PRIME + ($serviceTypeId == null ? 43 : $serviceTypeId.hashCode());
        final Object $auditStatus = this.getAuditStatus();
        result = result * PRIME + ($auditStatus == null ? 43 : $auditStatus.hashCode());
        final Object $publishStatus = this.getPublishStatus();
        result = result * PRIME + ($publishStatus == null ? 43 : $publishStatus.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $likes = this.getLikes();
        result = result * PRIME + ($likes == null ? 43 : $likes.hashCode());
        final Object $views = this.getViews();
        result = result * PRIME + ($views == null ? 43 : $views.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $companyAddress = this.getCompanyAddress();
        result = result * PRIME + ($companyAddress == null ? 43 : $companyAddress.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $appId = this.getAppId();
        result = result * PRIME + ($appId == null ? 43 : $appId.hashCode());
        final Object $thumbImg = this.getThumbImg();
        result = result * PRIME + ($thumbImg == null ? 43 : $thumbImg.hashCode());
        final Object $longitude = this.getLongitude();
        result = result * PRIME + ($longitude == null ? 43 : $longitude.hashCode());
        final Object $latitude = this.getLatitude();
        result = result * PRIME + ($latitude == null ? 43 : $latitude.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $companyBrief = this.getCompanyBrief();
        result = result * PRIME + ($companyBrief == null ? 43 : $companyBrief.hashCode());
        final Object $classificationId = this.getClassificationId();
        result = result * PRIME + ($classificationId == null ? 43 : $classificationId.hashCode());
        final Object $jobNameList = this.getJobNameList();
        result = result * PRIME + ($jobNameList == null ? 43 : $jobNameList.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ZpCompanyShow(id=" + this.getId() + ", shId=" + this.getShId() + ", companyId=" + this.getCompanyId() + ", sortOrder=" + this.getSortOrder() + ", companyName=" + this.getCompanyName() + ", companyAddress=" + this.getCompanyAddress() + ", mobile=" + this.getMobile() + ", title=" + this.getTitle() + ", jobName=" + this.getJobName() + ", appId=" + this.getAppId() + ", type=" + this.getType() + ", serviceTypeId=" + this.getServiceTypeId() + ", thumbImg=" + this.getThumbImg() + ", longitude=" + this.getLongitude() + ", latitude=" + this.getLatitude() + ", auditStatus=" + this.getAuditStatus() + ", publishStatus=" + this.getPublishStatus() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", companyBrief=" + this.getCompanyBrief() + ", classificationId=" + this.getClassificationId() + ", likes=" + this.getLikes() + ", views=" + this.getViews() + ", jobNameList=" + this.getJobNameList() + ")";
    }
}
