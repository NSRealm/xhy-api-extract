package com.shy.db.entity;

import javax.persistence.*;
import java.io.Serializable;

@Table(name = "`zp_static_cert_permit`")
public class ZpStaticCertPermit implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "`permit_name`")
    private String permitName;

    @Column(name = "`field_name`")
    private String fieldName;

    @Column(name = "`type`")
    private Integer type;

    @Column(name = "`sort_order`")
    private Integer sortOrder;

    @Column(name = "`cert_type`")
    private Integer certType;

    @Column(name = "`must`")
    private Boolean must;

    /**
     * 是否对外公开显示
     */
    @Column(name = "`public_show`")
    private Boolean publicShow;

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

    /**
     * @return id
     */
    public Integer getId() {
        return id;
    }

    /**
     * @param id
     */
    public void setId(Integer id) {
        this.id = id;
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

    public String getFieldName() {
        return fieldName;
    }

    public void setFieldName(String fieldName) {
        this.fieldName = fieldName;
    }

    /**
     * @return type
     */
    public Integer getType() {
        return type;
    }

    /**
     * @param type
     */
    public void setType(Integer type) {
        this.type = type;
    }

    /**
     * @return sort_order
     */
    public Integer getSortOrder() {
        return sortOrder;
    }

    /**
     * @param sortOrder
     */
    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    /**
     * @return cert_type
     */
    public Integer getCertType() {
        return certType;
    }

    /**
     * @param certType
     */
    public void setCertType(Integer certType) {
        this.certType = certType;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", id=").append(id);
        sb.append(", permitName=").append(permitName);
        sb.append(", type=").append(type);
        sb.append(", sortOrder=").append(sortOrder);
        sb.append(", certType=").append(certType);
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
        ZpStaticCertPermit other = (ZpStaticCertPermit) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
                && (this.getPermitName() == null ? other.getPermitName() == null : this.getPermitName().equals(other.getPermitName()))
                && (this.getType() == null ? other.getType() == null : this.getType().equals(other.getType()))
                && (this.getSortOrder() == null ? other.getSortOrder() == null : this.getSortOrder().equals(other.getSortOrder()))
                && (this.getCertType() == null ? other.getCertType() == null : this.getCertType().equals(other.getCertType()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getPermitName() == null) ? 0 : getPermitName().hashCode());
        result = prime * result + ((getType() == null) ? 0 : getType().hashCode());
        result = prime * result + ((getSortOrder() == null) ? 0 : getSortOrder().hashCode());
        result = prime * result + ((getCertType() == null) ? 0 : getCertType().hashCode());
        return result;
    }
}