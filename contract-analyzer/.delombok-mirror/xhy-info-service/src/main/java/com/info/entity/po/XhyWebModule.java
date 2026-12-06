package com.info.entity.po;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.annotation.*;
import com.shy.common.itfc.HasSort;
import com.shy.common.mybatis.typeHandler.JsonTypeHandler;
import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 
 * </p>
 *
 * @author 
 * @since 2025-05-07
 */
@TableName("xhy_web_module")
public class XhyWebModule implements Serializable, HasSort<Integer> {
    private static final long serialVersionUID = 1L;
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;
    private Integer shId;
    /**
     * 网站类型：0 中文网站 1 英文网站
     */
    private Integer webType;
    /**
     * 站点id
     */
    private Integer siteId;
    /**
     * 父模块id
     */
    private Integer parentId;
    /**
     * 展示类型
     */
    private Integer showType;
    /**
     * 自定义配置
     */
    @TableField(typeHandler = JsonTypeHandler.class)
    private JSONObject settings;
    /**
     * 发布状态
     */
    @TableField("`online`")
    private Boolean online;
    /**
     * 模块序号
     */
    private Integer sortOrder;
    private Date createTime;
    private Date updateTime;
    @TableLogic
    private Boolean deleted;

    public Integer getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 网站类型：0 中文网站 1 英文网站
     */
    public Integer getWebType() {
        return this.webType;
    }

    /**
     * 站点id
     */
    public Integer getSiteId() {
        return this.siteId;
    }

    /**
     * 父模块id
     */
    public Integer getParentId() {
        return this.parentId;
    }

    /**
     * 展示类型
     */
    public Integer getShowType() {
        return this.showType;
    }

    /**
     * 自定义配置
     */
    public JSONObject getSettings() {
        return this.settings;
    }

    /**
     * 发布状态
     */
    public Boolean getOnline() {
        return this.online;
    }

    /**
     * 模块序号
     */
    public Integer getSortOrder() {
        return this.sortOrder;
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

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 网站类型：0 中文网站 1 英文网站
     */
    public void setWebType(final Integer webType) {
        this.webType = webType;
    }

    /**
     * 站点id
     */
    public void setSiteId(final Integer siteId) {
        this.siteId = siteId;
    }

    /**
     * 父模块id
     */
    public void setParentId(final Integer parentId) {
        this.parentId = parentId;
    }

    /**
     * 展示类型
     */
    public void setShowType(final Integer showType) {
        this.showType = showType;
    }

    /**
     * 自定义配置
     */
    public void setSettings(final JSONObject settings) {
        this.settings = settings;
    }

    /**
     * 发布状态
     */
    public void setOnline(final Boolean online) {
        this.online = online;
    }

    /**
     * 模块序号
     */
    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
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
}
