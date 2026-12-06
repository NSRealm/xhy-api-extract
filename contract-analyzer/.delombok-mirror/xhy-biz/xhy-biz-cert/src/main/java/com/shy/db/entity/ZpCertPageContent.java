package com.shy.db.entity;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`zp_cert_page_content`")
public class ZpCertPageContent implements Serializable {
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
     * 页面ID
     */
    @Column(name = "`page_id`")
    private Integer pageId;

    /**
     * 划分区域
     */
    @Column(name = "`editor_area`")
    private String editorArea;

    @Column(name = "`create_time`")
    private Date createTime;

    @Column(name = "`update_time`")
    private Date updateTime;

    @Column(name = "`deleted`")
    private Boolean deleted;

    /**
     * 模板内容
     */
    @Column(name = "`editor_content`")
    private String editorContent;

    private static final long serialVersionUID = 1L;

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
     * 获取页面ID
     *
     * @return page_id - 页面ID
     */
    public Integer getPageId() {
        return pageId;
    }

    /**
     * 设置页面ID
     *
     * @param pageId 页面ID
     */
    public void setPageId(Integer pageId) {
        this.pageId = pageId;
    }

    /**
     * 获取划分区域
     *
     * @return editor_area - 划分区域
     */
    public String getEditorArea() {
        return editorArea;
    }

    /**
     * 设置划分区域
     *
     * @param editorArea 划分区域
     */
    public void setEditorArea(String editorArea) {
        this.editorArea = editorArea;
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

    /**
     * 获取模板内容
     *
     * @return editor_content - 模板内容
     */
    public String getEditorContent() {
        return editorContent;
    }

    /**
     * 设置模板内容
     *
     * @param editorContent 模板内容
     */
    public void setEditorContent(String editorContent) {
        this.editorContent = editorContent;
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
        sb.append(", pageId=").append(pageId);
        sb.append(", editorArea=").append(editorArea);
        sb.append(", createTime=").append(createTime);
        sb.append(", updateTime=").append(updateTime);
        sb.append(", deleted=").append(deleted);
        sb.append(", editorContent=").append(editorContent);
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
        ZpCertPageContent other = (ZpCertPageContent) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
                && (this.getCertId() == null ? other.getCertId() == null : this.getCertId().equals(other.getCertId()))
                && (this.getShId() == null ? other.getShId() == null : this.getShId().equals(other.getShId()))
                && (this.getPageId() == null ? other.getPageId() == null : this.getPageId().equals(other.getPageId()))
                && (this.getEditorArea() == null ? other.getEditorArea() == null : this.getEditorArea().equals(other.getEditorArea()))
                && (this.getCreateTime() == null ? other.getCreateTime() == null : this.getCreateTime().equals(other.getCreateTime()))
                && (this.getUpdateTime() == null ? other.getUpdateTime() == null : this.getUpdateTime().equals(other.getUpdateTime()))
                && (this.getDeleted() == null ? other.getDeleted() == null : this.getDeleted().equals(other.getDeleted()))
                && (this.getEditorContent() == null ? other.getEditorContent() == null : this.getEditorContent().equals(other.getEditorContent()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getCertId() == null) ? 0 : getCertId().hashCode());
        result = prime * result + ((getShId() == null) ? 0 : getShId().hashCode());
        result = prime * result + ((getPageId() == null) ? 0 : getPageId().hashCode());
        result = prime * result + ((getEditorArea() == null) ? 0 : getEditorArea().hashCode());
        result = prime * result + ((getCreateTime() == null) ? 0 : getCreateTime().hashCode());
        result = prime * result + ((getUpdateTime() == null) ? 0 : getUpdateTime().hashCode());
        result = prime * result + ((getDeleted() == null) ? 0 : getDeleted().hashCode());
        result = prime * result + ((getEditorContent() == null) ? 0 : getEditorContent().hashCode());
        return result;
    }
}