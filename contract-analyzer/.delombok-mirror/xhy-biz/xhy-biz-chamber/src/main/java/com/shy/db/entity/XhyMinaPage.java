package com.shy.db.entity;

import com.shy.common.util.Valid;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`xhy_mina_page`")
public class XhyMinaPage implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @NotNull(groups = Valid.Update.class,message = "id can't be null!")
    private Integer id;

    /**
     * 页面名称
     */
    @Column(name = "`page_name`")
    @NotBlank(groups = Valid.Create.class,message = "pageName can't be null!")
    private String pageName;

    /**
     * 页面路径
     */
    @Column(name = "`page_path`")
    @NotBlank(groups = Valid.Create.class,message = "pagePath can't be null!")
    private String pagePath;

    @Column(name = "`has_param`")
    @NotNull(groups = Valid.Create.class,message = "hasParam can't be null!")
    private Boolean hasParam;

    /**
     * 可用级别 0标准版 1高级版 2旗舰版 99插件
     */
    @Column(name = "`page_level`")
    @NotNull(groups = Valid.Create.class,message = "pageLevel can't be null!")
    private Byte pageLevel;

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
     * 获取页面名称
     *
     * @return page_name - 页面名称
     */
    public String getPageName() {
        return pageName;
    }

    /**
     * 设置页面名称
     *
     * @param pageName 页面名称
     */
    public void setPageName(String pageName) {
        this.pageName = pageName;
    }

    /**
     * 获取页面路径
     *
     * @return page_path - 页面路径
     */
    public String getPagePath() {
        return pagePath;
    }

    /**
     * 设置页面路径
     *
     * @param pagePath 页面路径
     */
    public void setPagePath(String pagePath) {
        this.pagePath = pagePath;
    }

    /**
     * @return has_param
     */
    public Boolean getHasParam() {
        return hasParam;
    }

    /**
     * @param hasParam
     */
    public void setHasParam(Boolean hasParam) {
        this.hasParam = hasParam;
    }

    /**
     * 获取可用级别 0标准版 1高级版 2旗舰版 99插件
     *
     * @return page_level - 可用级别 0标准版 1高级版 2旗舰版 99插件
     */
    public Byte getPageLevel() {
        return pageLevel;
    }

    /**
     * 设置可用级别 0标准版 1高级版 2旗舰版 99插件
     *
     * @param pageLevel 可用级别 0标准版 1高级版 2旗舰版 99插件
     */
    public void setPageLevel(Byte pageLevel) {
        this.pageLevel = pageLevel;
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
        sb.append(", pageName=").append(pageName);
        sb.append(", pagePath=").append(pagePath);
        sb.append(", hasParam=").append(hasParam);
        sb.append(", pageLevel=").append(pageLevel);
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
        XhyMinaPage other = (XhyMinaPage) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
            && (this.getPageName() == null ? other.getPageName() == null : this.getPageName().equals(other.getPageName()))
            && (this.getPagePath() == null ? other.getPagePath() == null : this.getPagePath().equals(other.getPagePath()))
            && (this.getHasParam() == null ? other.getHasParam() == null : this.getHasParam().equals(other.getHasParam()))
            && (this.getPageLevel() == null ? other.getPageLevel() == null : this.getPageLevel().equals(other.getPageLevel()))
            && (this.getCreateTime() == null ? other.getCreateTime() == null : this.getCreateTime().equals(other.getCreateTime()))
            && (this.getUpdateTime() == null ? other.getUpdateTime() == null : this.getUpdateTime().equals(other.getUpdateTime()))
            && (this.getDeleted() == null ? other.getDeleted() == null : this.getDeleted().equals(other.getDeleted()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getPageName() == null) ? 0 : getPageName().hashCode());
        result = prime * result + ((getPagePath() == null) ? 0 : getPagePath().hashCode());
        result = prime * result + ((getHasParam() == null) ? 0 : getHasParam().hashCode());
        result = prime * result + ((getPageLevel() == null) ? 0 : getPageLevel().hashCode());
        result = prime * result + ((getCreateTime() == null) ? 0 : getCreateTime().hashCode());
        result = prime * result + ((getUpdateTime() == null) ? 0 : getUpdateTime().hashCode());
        result = prime * result + ((getDeleted() == null) ? 0 : getDeleted().hashCode());
        return result;
    }
}