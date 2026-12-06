package com.declare.entity.po;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.util.Date;
import com.shy.common.util.Valid;
import io.swagger.v3.oas.annotations.media.Schema;
import javax.validation.constraints.NotNull;

/**
 * <p>
 * 项目申报模板和流程节点关联表
 * </p>
 *
 * @author
 * @since 2025-11-05
 */
@TableName("xhy_project_declaration_doc_template_node")
public class XhyProjectDeclarationDocTemplateNode implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * id
     */
    private Long id;
    /**
     * 协会id
     */
    @Schema(description = "协会id")
    private Integer shId;
    /**
     * 项目申报id
     */
    @Schema(description = "项目申报id")
    private Long declarationId;
    /**
     * 模板id
     */
    @Schema(description = "模板id")
    private Long templateId;
    /**
     * 流程节点id
     */
    @NotNull(groups = Valid.Create.class, message = "流程节点id不能为空！")
    @Schema(description = "流程节点id")
    private Long nodeId;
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
     * 模板id
     */
    public Long getTemplateId() {
        return this.templateId;
    }

    /**
     * 流程节点id
     */
    public Long getNodeId() {
        return this.nodeId;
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
     * 模板id
     */
    public void setTemplateId(final Long templateId) {
        this.templateId = templateId;
    }

    /**
     * 流程节点id
     */
    public void setNodeId(final Long nodeId) {
        this.nodeId = nodeId;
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
