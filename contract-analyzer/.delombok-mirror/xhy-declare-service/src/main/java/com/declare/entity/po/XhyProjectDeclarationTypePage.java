package com.declare.entity.po;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 申报类型单独表单页关联表
 * </p>
 *
 * @author
 * @since 2025-11-05
 */
@TableName("xhy_project_declaration_type_page")
public class XhyProjectDeclarationTypePage implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * id
     */
    private Long id;
    /**
     * 协会id
     */
    private Integer shId;
    /**
     * 项目申报id
     */
    private Long declarationId;
    /**
     * 申报类型id
     */
    private Long typeId;
    /**
     * 原表单页id
     */
    private Long originPageId;
    /**
     * 单独的表单页id
     */
    private Long pageId;
    /**
     * 创建时间
     */
    private Date createTime;
    /**
     * 更新时间
     */
    private Date updateTime;
    /**
     * 是否删除
     */
    @TableLogic
    private Boolean deleted;

    /**
     * id
     */
    public Long getId() {
        return this.id;
    }

    /**
     * 协会id
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 项目申报id
     */
    public Long getDeclarationId() {
        return this.declarationId;
    }

    /**
     * 申报类型id
     */
    public Long getTypeId() {
        return this.typeId;
    }

    /**
     * 原表单页id
     */
    public Long getOriginPageId() {
        return this.originPageId;
    }

    /**
     * 单独的表单页id
     */
    public Long getPageId() {
        return this.pageId;
    }

    /**
     * 创建时间
     */
    public Date getCreateTime() {
        return this.createTime;
    }

    /**
     * 更新时间
     */
    public Date getUpdateTime() {
        return this.updateTime;
    }

    /**
     * 是否删除
     */
    public Boolean getDeleted() {
        return this.deleted;
    }

    /**
     * id
     */
    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 协会id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 项目申报id
     */
    public void setDeclarationId(final Long declarationId) {
        this.declarationId = declarationId;
    }

    /**
     * 申报类型id
     */
    public void setTypeId(final Long typeId) {
        this.typeId = typeId;
    }

    /**
     * 原表单页id
     */
    public void setOriginPageId(final Long originPageId) {
        this.originPageId = originPageId;
    }

    /**
     * 单独的表单页id
     */
    public void setPageId(final Long pageId) {
        this.pageId = pageId;
    }

    /**
     * 创建时间
     */
    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    /**
     * 更新时间
     */
    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 是否删除
     */
    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }
}
