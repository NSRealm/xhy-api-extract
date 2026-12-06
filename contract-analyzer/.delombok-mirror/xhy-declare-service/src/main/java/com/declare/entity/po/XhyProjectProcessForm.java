package com.declare.entity.po;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.util.Date;
import javax.validation.constraints.NotNull;

/**
 * <p>
 * 流程节点对应不同项目类型的专家评审表单配置
 * </p>
 *
 * @author
 * @since 2025-09-22
 */
@TableName("xhy_project_process_form")
public class XhyProjectProcessForm implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long id;
    @NotNull(message = "shId can\'t be null!")
    private Integer shId;
    /**
     * 项目主题id
     */
    @NotNull(message = "declareId can\'t be null!")
    private Long declareId;
    /**
     * 流程节点id
     */
    @NotNull(message = "processNode can\'t be null!")
    private Long processNode;
    /**
     * 项目类型id
     */
    @NotNull(message = "projectType can\'t be null!")
    private Long projectType;
    /**
     * 表单id
     */
    private Long formId;
    private Boolean enable;
    private Date createTime;
    private Date updateTime;
    @TableLogic
    private Boolean deleted;

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 项目主题id
     */
    public Long getDeclareId() {
        return this.declareId;
    }

    /**
     * 流程节点id
     */
    public Long getProcessNode() {
        return this.processNode;
    }

    /**
     * 项目类型id
     */
    public Long getProjectType() {
        return this.projectType;
    }

    /**
     * 表单id
     */
    public Long getFormId() {
        return this.formId;
    }

    public Boolean getEnable() {
        return this.enable;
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

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 项目主题id
     */
    public void setDeclareId(final Long declareId) {
        this.declareId = declareId;
    }

    /**
     * 流程节点id
     */
    public void setProcessNode(final Long processNode) {
        this.processNode = processNode;
    }

    /**
     * 项目类型id
     */
    public void setProjectType(final Long projectType) {
        this.projectType = projectType;
    }

    /**
     * 表单id
     */
    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    public void setEnable(final Boolean enable) {
        this.enable = enable;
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
