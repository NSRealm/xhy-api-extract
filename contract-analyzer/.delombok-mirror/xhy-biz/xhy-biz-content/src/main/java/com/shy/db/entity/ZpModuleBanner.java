package com.shy.db.entity;

import com.shy.common.dto.TenantShIdBody;
import com.shy.common.itfc.HasSort;
import com.shy.common.util.Valid;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`zp_module_banner`")
public class ZpModuleBanner implements Serializable, HasSort<Integer>, TenantShIdBody {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @NotNull(message = "id can't be null!", groups = Valid.Update.class)
    private Integer id;

    @Column(name = "`sh_id`")
    private Integer shId;

    /**
     * 模块类型 1党建中心
     */
    @Column(name = "`module_type`")
    @NotNull(message = "moduleType can't be null!")
    private Short moduleType;

    /**
     * banner图
     */
    @Column(name = "`banner`")
    @NotNull(message = "banner can't be null!")
    private String banner;

    /**
     * 轮播标题
     */
    @Column(name = "`title`")
    private String title;

    /**
     * 跳转链接，json
     */
    @Column(name = "`link`")
    private String link;

    /**
     * 上下线
     */
    @Column(name = "`online`")
    private Boolean online;

    /**
     * 排序号
     */
    @Column(name = "`sort_order`")
    private Integer sortOrder;

    @Column(name = "`create_time`")
    private Date createTime;

    @Column(name = "`update_time`")
    private Date updateTime;

    @Column(name = "`deleted`")
    private Boolean deleted;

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
     * 获取模块类型 1党建中心
     *
     * @return module_type - 模块类型 1党建中心
     */
    public Short getModuleType() {
        return moduleType;
    }

    /**
     * 设置模块类型 1党建中心
     *
     * @param moduleType 模块类型 1党建中心
     */
    public void setModuleType(Short moduleType) {
        this.moduleType = moduleType;
    }

    /**
     * 获取banner图
     *
     * @return banner - banner图
     */
    public String getBanner() {
        return banner;
    }

    /**
     * 设置banner图
     *
     * @param banner banner图
     */
    public void setBanner(String banner) {
        this.banner = banner;
    }

    /**
     * 获取轮播标题
     *
     * @return title - 轮播标题
     */
    public String getTitle() {
        return title;
    }

    /**
     * 设置轮播标题
     *
     * @param title 轮播标题
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * 获取跳转链接，json
     *
     * @return link - 跳转链接，json
     */
    public String getLink() {
        return link;
    }

    /**
     * 设置跳转链接，json
     *
     * @param link 跳转链接，json
     */
    public void setLink(String link) {
        this.link = link;
    }

    /**
     * 获取上下线
     *
     * @return online - 上下线
     */
    public Boolean getOnline() {
        return online;
    }

    /**
     * 设置上下线
     *
     * @param online 上下线
     */
    public void setOnline(Boolean online) {
        this.online = online;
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

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", id=").append(id);
        sb.append(", shId=").append(shId);
        sb.append(", moduleType=").append(moduleType);
        sb.append(", banner=").append(banner);
        sb.append(", title=").append(title);
        sb.append(", link=").append(link);
        sb.append(", online=").append(online);
        sb.append(", sortOrder=").append(sortOrder);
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
        ZpModuleBanner other = (ZpModuleBanner) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
                && (this.getShId() == null ? other.getShId() == null : this.getShId().equals(other.getShId()))
                && (this.getModuleType() == null ? other.getModuleType() == null : this.getModuleType().equals(other.getModuleType()))
                && (this.getBanner() == null ? other.getBanner() == null : this.getBanner().equals(other.getBanner()))
                && (this.getTitle() == null ? other.getTitle() == null : this.getTitle().equals(other.getTitle()))
                && (this.getLink() == null ? other.getLink() == null : this.getLink().equals(other.getLink()))
                && (this.getOnline() == null ? other.getOnline() == null : this.getOnline().equals(other.getOnline()))
                && (this.getSortOrder() == null ? other.getSortOrder() == null : this.getSortOrder().equals(other.getSortOrder()))
                && (this.getCreateTime() == null ? other.getCreateTime() == null : this.getCreateTime().equals(other.getCreateTime()))
                && (this.getUpdateTime() == null ? other.getUpdateTime() == null : this.getUpdateTime().equals(other.getUpdateTime()))
                && (this.getDeleted() == null ? other.getDeleted() == null : this.getDeleted().equals(other.getDeleted()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getShId() == null) ? 0 : getShId().hashCode());
        result = prime * result + ((getModuleType() == null) ? 0 : getModuleType().hashCode());
        result = prime * result + ((getBanner() == null) ? 0 : getBanner().hashCode());
        result = prime * result + ((getTitle() == null) ? 0 : getTitle().hashCode());
        result = prime * result + ((getLink() == null) ? 0 : getLink().hashCode());
        result = prime * result + ((getOnline() == null) ? 0 : getOnline().hashCode());
        result = prime * result + ((getSortOrder() == null) ? 0 : getSortOrder().hashCode());
        result = prime * result + ((getCreateTime() == null) ? 0 : getCreateTime().hashCode());
        result = prime * result + ((getUpdateTime() == null) ? 0 : getUpdateTime().hashCode());
        result = prime * result + ((getDeleted() == null) ? 0 : getDeleted().hashCode());
        return result;
    }
}