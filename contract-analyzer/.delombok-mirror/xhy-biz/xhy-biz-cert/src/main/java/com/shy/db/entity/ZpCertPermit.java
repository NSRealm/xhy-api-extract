package com.shy.db.entity;

import com.shy.common.util.Valid;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Table(name = "`zp_cert_permit`")
public class ZpCertPermit implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @NotNull(groups = Valid.Update.class, message = "id can't be null!")
    private Long id;

    @Column(name = "`sh_id`")
    @NotNull(groups = Valid.Create.class, message = "shId can't be null!")
    private Integer shId;

    @Column(name = "`cert_id`")
    @NotNull(groups = Valid.Create.class, message = "certId can't be null!")
    private Integer certId;

    @Column(name = "`permit_name`")
    @NotBlank(message = "certName can't be blank!")
    private String permitName;

    @Column(name = "`field_name`")
    private String fieldName;

    @Column(name = "`default_value`")
    private String defaultValue;

    @Column(name = "`sort_order`")
    private Integer sortOrder;

    @Column(name = "`hidden`")
    private Boolean hidden;

    @Column(name = "`must`")
    private Boolean must;

    /**
     * 是否对外公开显示
     */
    @Column(name = "`public_show`")
    private Boolean publicShow;

    /**
     * 1选择 2填空 3图片上传 4日期选择 5数字填空
     */
    @Column(name = "type")
    @NotNull(groups = Valid.Create.class, message = "type can't be null!")
    private Integer type;

    @Column(name = "`create_time`")
    private Date createTime;

    @Column(name = "`update_time`")
    private Date updateTime;

    @Column(name = "deleted")
    private Boolean deleted;

    @Transient
    private List<ZpCertPermitLevel> levels;

    private static final long serialVersionUID = 1L;

    public Boolean getMust() {
        return must;
    }

    public void setMust(Boolean must) {
        this.must = must;
    }

    public Boolean getPublicShow() {
        return publicShow;
    }

    public void setPublicShow(Boolean publicShow) {
        this.publicShow = publicShow;
    }

    public String getFieldName() {
        return fieldName;
    }

    public void setFieldName(String fieldName) {
        this.fieldName = fieldName;
    }

    public String getDefaultValue() {
        return defaultValue;
    }

    public void setDefaultValue(String defaultValue) {
        this.defaultValue = defaultValue;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public Boolean getHidden() {
        return hidden;
    }

    public void setHidden(Boolean hidden) {
        this.hidden = hidden;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public Boolean getDeleted() {
        return deleted;
    }

    public void setDeleted(Boolean deleted) {
        this.deleted = deleted;
    }

    public List<ZpCertPermitLevel> getLevels() {
        return levels;
    }

    public void setLevels(List<ZpCertPermitLevel> levels) {
        this.levels = levels;
    }

    /**
     * @return id
     */
    public Long getId() {
        return id;
    }

    /**
     * @param id
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * @return sh_id
     */
    public Integer getShId() {
        return shId;
    }

    /**
     * @param shId
     */
    public void setShId(Integer shId) {
        this.shId = shId;
    }

    /**
     * @return cert_id
     */
    public Integer getCertId() {
        return certId;
    }

    /**
     * @param certId
     */
    public void setCertId(Integer certId) {
        this.certId = certId;
    }

    /**
     * @return permit_name
     */
    public String getPermitName() {
        return permitName;
    }

    /**
     * @param permitName
     */
    public void setPermitName(String permitName) {
        this.permitName = permitName;
    }

    /**
     * @return create_time
     */
    public Date getCreateTime() {
        return createTime;
    }

    /**
     * @param createTime
     */
    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    /**
     * @return update_time
     */
    public Date getUpdateTime() {
        return updateTime;
    }

    /**
     * @param updateTime
     */
    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", id=").append(id);
        sb.append(", shId=").append(shId);
        sb.append(", certId=").append(certId);
        sb.append(", permitName=").append(permitName);
        sb.append(", createTime=").append(createTime);
        sb.append(", updateTime=").append(updateTime);
        sb.append(", serialVersionUID=").append(serialVersionUID);
        sb.append("]");
        return sb.toString();
    }

    @Override
    public boolean equals(Object that) {
        if (this == that) {
            return true;
        }
        if (that == null) {
            return false;
        }
        if (getClass() != that.getClass()) {
            return false;
        }
        ZpCertPermit other = (ZpCertPermit) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
                && (this.getShId() == null ? other.getShId() == null : this.getShId().equals(other.getShId()))
                && (this.getCertId() == null ? other.getCertId() == null : this.getCertId().equals(other.getCertId()))
                && (this.getPermitName() == null ? other.getPermitName() == null : this.getPermitName().equals(other.getPermitName()))
                && (this.getCreateTime() == null ? other.getCreateTime() == null : this.getCreateTime().equals(other.getCreateTime()))
                && (this.getUpdateTime() == null ? other.getUpdateTime() == null : this.getUpdateTime().equals(other.getUpdateTime()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getShId() == null) ? 0 : getShId().hashCode());
        result = prime * result + ((getCertId() == null) ? 0 : getCertId().hashCode());
        result = prime * result + ((getPermitName() == null) ? 0 : getPermitName().hashCode());
        result = prime * result + ((getCreateTime() == null) ? 0 : getCreateTime().hashCode());
        result = prime * result + ((getUpdateTime() == null) ? 0 : getUpdateTime().hashCode());
        return result;
    }
}