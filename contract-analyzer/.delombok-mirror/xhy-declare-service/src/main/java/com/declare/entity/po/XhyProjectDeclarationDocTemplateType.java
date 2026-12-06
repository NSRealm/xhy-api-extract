package com.declare.entity.po;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.util.Date;
import com.shy.common.util.Valid;
import io.swagger.v3.oas.annotations.media.Schema;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * <p>
 * 项目申报模板和申报类型关联表
 * </p>
 *
 * @author
 * @since 2025-11-05
 */
@TableName("xhy_project_declaration_doc_template_type")
public class XhyProjectDeclarationDocTemplateType implements Serializable {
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
     * 申报类型id，0为默认类型
     */
    @NotNull(groups = Valid.Create.class, message = "申报类型id不能为空！")
    @Schema(description = "申报类型id，0为默认类型")
    private Long projectTypeId;
    /**
     * 模板文件url
     */
    @NotBlank(groups = Valid.Create.class, message = "模板文件url不能为空！")
    @Schema(description = "模板文件url")
    private String docUrl;
    /**
     * 导出文件类型 0-word 1-pdf
     */
    @Schema(description = "导出文件类型 0-word 1-pdf")
    private Integer exportType;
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
     * 申报类型id，0为默认类型
     */
    public Long getProjectTypeId() {
        return this.projectTypeId;
    }

    /**
     * 模板文件url
     */
    public String getDocUrl() {
        return this.docUrl;
    }

    /**
     * 导出文件类型 0-word 1-pdf
     */
    public Integer getExportType() {
        return this.exportType;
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
     * 申报类型id，0为默认类型
     */
    public void setProjectTypeId(final Long projectTypeId) {
        this.projectTypeId = projectTypeId;
    }

    /**
     * 模板文件url
     */
    public void setDocUrl(final String docUrl) {
        this.docUrl = docUrl;
    }

    /**
     * 导出文件类型 0-word 1-pdf
     */
    public void setExportType(final Integer exportType) {
        this.exportType = exportType;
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
