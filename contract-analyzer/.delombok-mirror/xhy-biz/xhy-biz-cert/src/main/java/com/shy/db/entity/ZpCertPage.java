package com.shy.db.entity;

import javax.persistence.*;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Table(name = "`zp_cert_page`")
public class ZpCertPage implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     * 证书ID
     */
    @Column(name = "`cert_id`")
    private Integer certId;

    /**
     * 商会ID
     */
    @Column(name = "`sh_id`")
    private Integer shId;

    /**
     * 排序号
     */
    @Column(name = "`sort_order`")
    private Integer sortOrder;

    @Column(name = "`base_width`")
    private Integer baseWidth;

    /**
     * 本页名称
     */
    @Column(name = "`page_name`")
    private String pageName;

    /**
     * 模板url
     */
    @Column(name = "`template_url`")
    private String templateUrl;


    @Column(name = "`create_time`")
    private Date createTime;

    @Column(name = "`update_time`")
    private Date updateTime;

    @Column(name = "`deleted`")
    private Boolean deleted;


    @Transient
    private List<ZpCertPageContent> certPageContentList = new ArrayList<>();

    private static final long serialVersionUID = 1L;

    public Integer getBaseWidth() {
        return baseWidth;
    }

    public void setBaseWidth(Integer baseWidth) {
        this.baseWidth = baseWidth;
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
     * 获取证书ID
     *
     * @return cert_id - 证书ID
     */
    public Integer getCertId() {
        return certId;
    }

    /**
     * 设置证书ID
     *
     * @param certId 证书ID
     */
    public void setCertId(Integer certId) {
        this.certId = certId;
    }

    /**
     * 获取商会ID
     *
     * @return sh_id - 商会ID
     */
    public Integer getShId() {
        return shId;
    }

    /**
     * 设置商会ID
     *
     * @param shId 商会ID
     */
    public void setShId(Integer shId) {
        this.shId = shId;
    }

    /**
     * 获取排序号
     *
     * @return sort_order - 排序号
     */
    public Integer getSortOrder() {
        return sortOrder;
    }

    /**
     * 设置排序号
     *
     * @param sortOrder 排序号
     */
    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    /**
     * 获取本页名称
     *
     * @return page_name - 本页名称
     */
    public String getPageName() {
        return pageName;
    }

    /**
     * 设置本页名称
     *
     * @param pageName 本页名称
     */
    public void setPageName(String pageName) {
        this.pageName = pageName;
    }

    /**
     * 获取模板url
     *
     * @return template_url - 模板url
     */
    public String getTemplateUrl() {
        return templateUrl;
    }

    /**
     * 设置模板url
     *
     * @param templateUrl 模板url
     */
    public void setTemplateUrl(String templateUrl) {
        this.templateUrl = templateUrl;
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

    /**
     * @return deleted
     */
    public Boolean getDeleted() {
        return deleted;
    }

    /**
     * @param deleted
     */
    public void setDeleted(Boolean deleted) {
        this.deleted = deleted;
    }

    public List<ZpCertPageContent> getCertPageContentList() {
        return certPageContentList;
    }

    public void setCertPageContentList(List<ZpCertPageContent> certPageContentList) {
        this.certPageContentList = certPageContentList;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", id=").append(id);
        sb.append(", certId=").append(certId);
        sb.append(", shId=").append(shId);
        sb.append(", sortOrder=").append(sortOrder);
        sb.append(", pageName=").append(pageName);
        sb.append(", templateUrl=").append(templateUrl);
        sb.append(", createTime=").append(createTime);
        sb.append(", updateTime=").append(updateTime);
        sb.append(", deleted=").append(deleted);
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
        ZpCertPage other = (ZpCertPage) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
                && (this.getCertId() == null ? other.getCertId() == null : this.getCertId().equals(other.getCertId()))
                && (this.getShId() == null ? other.getShId() == null : this.getShId().equals(other.getShId()))
                && (this.getSortOrder() == null ? other.getSortOrder() == null : this.getSortOrder().equals(other.getSortOrder()))
                && (this.getPageName() == null ? other.getPageName() == null : this.getPageName().equals(other.getPageName()))
                && (this.getTemplateUrl() == null ? other.getTemplateUrl() == null : this.getTemplateUrl().equals(other.getTemplateUrl()))
                && (this.getCreateTime() == null ? other.getCreateTime() == null : this.getCreateTime().equals(other.getCreateTime()))
                && (this.getUpdateTime() == null ? other.getUpdateTime() == null : this.getUpdateTime().equals(other.getUpdateTime()))
                && (this.getDeleted() == null ? other.getDeleted() == null : this.getDeleted().equals(other.getDeleted()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getCertId() == null) ? 0 : getCertId().hashCode());
        result = prime * result + ((getShId() == null) ? 0 : getShId().hashCode());
        result = prime * result + ((getSortOrder() == null) ? 0 : getSortOrder().hashCode());
        result = prime * result + ((getPageName() == null) ? 0 : getPageName().hashCode());
        result = prime * result + ((getTemplateUrl() == null) ? 0 : getTemplateUrl().hashCode());
        result = prime * result + ((getCreateTime() == null) ? 0 : getCreateTime().hashCode());
        result = prime * result + ((getUpdateTime() == null) ? 0 : getUpdateTime().hashCode());
        result = prime * result + ((getDeleted() == null) ? 0 : getDeleted().hashCode());
        return result;
    }
}