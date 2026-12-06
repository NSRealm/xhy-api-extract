package com.declare.entity.po;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.shy.common.util.Valid;
import io.swagger.v3.oas.annotations.media.Schema;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 项目申报导出模板关联表
 * </p>
 *
 * @author
 * @since 2024-12-19
 */
@Schema(description = "项目申报导出模板关联表")
@TableName(value = "xhy_project_declaration_doc_template", autoResultMap = true)
public class XhyProjectDeclarationDocTemplate implements Serializable {
    private static final long serialVersionUID = 1L;
    @NotNull(groups = Valid.Update.class, message = "主键id不能为空！")
    @Schema(description = "主键id")
    private Long id;
    @Schema(description = "商会id")
    private Integer shId;
    @NotNull(groups = Valid.Create.class, message = "项目申报id不能为空！")
    @Schema(description = "项目申报id")
    private Long declarationId;
    @NotNull(groups = Valid.Create.class, message = "模板类型id不能为空！")
    @Schema(description = "模板类型: 1-申报表 2-专家评审模板")
    private Integer type;
    @NotNull(groups = Valid.Create.class, message = "模板文件名称不能为空！")
    @Schema(description = "模板文件名称")
    private String docName;
    @Schema(description = "创建时间")
    private Date createTime;
    @Schema(description = "更新时间")
    private Date updateTime;
    @Schema(description = "逻辑删除标识")
    @TableLogic
    private Boolean deleted;

    public XhyProjectDeclarationDocTemplate() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getDeclarationId() {
        return this.declarationId;
    }

    public Integer getType() {
        return this.type;
    }

    public String getDocName() {
        return this.docName;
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

    public void setDeclarationId(final Long declarationId) {
        this.declarationId = declarationId;
    }

    public void setType(final Integer type) {
        this.type = type;
    }

    public void setDocName(final String docName) {
        this.docName = docName;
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

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyProjectDeclarationDocTemplate)) return false;
        final XhyProjectDeclarationDocTemplate other = (XhyProjectDeclarationDocTemplate) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$declarationId = this.getDeclarationId();
        final Object other$declarationId = other.getDeclarationId();
        if (this$declarationId == null ? other$declarationId != null : !this$declarationId.equals(other$declarationId)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$docName = this.getDocName();
        final Object other$docName = other.getDocName();
        if (this$docName == null ? other$docName != null : !this$docName.equals(other$docName)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyProjectDeclarationDocTemplate;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $declarationId = this.getDeclarationId();
        result = result * PRIME + ($declarationId == null ? 43 : $declarationId.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $docName = this.getDocName();
        result = result * PRIME + ($docName == null ? 43 : $docName.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyProjectDeclarationDocTemplate(id=" + this.getId() + ", shId=" + this.getShId() + ", declarationId=" + this.getDeclarationId() + ", type=" + this.getType() + ", docName=" + this.getDocName() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
