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
 * 项目申报单位审核盖章汇总表提交记录
 * </p>
 *
 * @since 2026-11-25
 */
@Schema(description = "项目申报单位审核盖章汇总表提交记录")
@TableName(value = "xhy_project_declare_company_summary", autoResultMap = true)
public class XhyProjectDeclareCompanySummary implements Serializable {
    private static final long serialVersionUID = 1L;
    @NotNull(groups = Valid.Update.class, message = "主键id不能为空！")
    @Schema(description = "主键id")
    private Long id;
    @NotNull(groups = Valid.Create.class, message = "商会id不能为空！")
    @Schema(description = "协会id")
    private Integer shId;
    @NotNull(groups = Valid.Create.class, message = "项目申报id不能为空！")
    @Schema(description = "项目申报id")
    private Long declarationId;
    @NotNull(groups = Valid.Create.class, message = "流程节点id不能为空！")
    @Schema(description = "流程节点id（xhy_process_node.id，type=companyAudit）")
    private Long nodeId;
    @NotNull(groups = Valid.Create.class, message = "审核单位id不能为空！")
    @Schema(description = "审核单位id（对应申报记录的 audit_company）")
    private Long companyId;
    @Schema(description = "审核单位名称（冗余，批量下载文件名用）")
    private String companyName;
    @Schema(description = "盖章件原始文件名")
    private String fileName;
    @Schema(description = "盖章件地址（COS）")
    private String fileUrl;
    @Schema(description = "提交人id")
    private Long submitUserId;
    @Schema(description = "提交人姓名")
    private String submitUserName;
    @Schema(description = "提交时间（覆盖后取最后一次）")
    private Date submitTime;
    @Schema(description = "逻辑删除标识")
    @TableLogic
    private Boolean deleted;
    @Schema(description = "创建时间")
    private Date createTime;
    @Schema(description = "更新时间")
    private Date updateTime;

    public XhyProjectDeclareCompanySummary() {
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

    public Long getNodeId() {
        return this.nodeId;
    }

    public Long getCompanyId() {
        return this.companyId;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getFileName() {
        return this.fileName;
    }

    public String getFileUrl() {
        return this.fileUrl;
    }

    public Long getSubmitUserId() {
        return this.submitUserId;
    }

    public String getSubmitUserName() {
        return this.submitUserName;
    }

    public Date getSubmitTime() {
        return this.submitTime;
    }

    public Boolean getDeleted() {
        return this.deleted;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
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

    public void setNodeId(final Long nodeId) {
        this.nodeId = nodeId;
    }

    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setFileName(final String fileName) {
        this.fileName = fileName;
    }

    public void setFileUrl(final String fileUrl) {
        this.fileUrl = fileUrl;
    }

    public void setSubmitUserId(final Long submitUserId) {
        this.submitUserId = submitUserId;
    }

    public void setSubmitUserName(final String submitUserName) {
        this.submitUserName = submitUserName;
    }

    public void setSubmitTime(final Date submitTime) {
        this.submitTime = submitTime;
    }

    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyProjectDeclareCompanySummary)) return false;
        final XhyProjectDeclareCompanySummary other = (XhyProjectDeclareCompanySummary) o;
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
        final Object this$nodeId = this.getNodeId();
        final Object other$nodeId = other.getNodeId();
        if (this$nodeId == null ? other$nodeId != null : !this$nodeId.equals(other$nodeId)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        final Object this$submitUserId = this.getSubmitUserId();
        final Object other$submitUserId = other.getSubmitUserId();
        if (this$submitUserId == null ? other$submitUserId != null : !this$submitUserId.equals(other$submitUserId)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$fileName = this.getFileName();
        final Object other$fileName = other.getFileName();
        if (this$fileName == null ? other$fileName != null : !this$fileName.equals(other$fileName)) return false;
        final Object this$fileUrl = this.getFileUrl();
        final Object other$fileUrl = other.getFileUrl();
        if (this$fileUrl == null ? other$fileUrl != null : !this$fileUrl.equals(other$fileUrl)) return false;
        final Object this$submitUserName = this.getSubmitUserName();
        final Object other$submitUserName = other.getSubmitUserName();
        if (this$submitUserName == null ? other$submitUserName != null : !this$submitUserName.equals(other$submitUserName)) return false;
        final Object this$submitTime = this.getSubmitTime();
        final Object other$submitTime = other.getSubmitTime();
        if (this$submitTime == null ? other$submitTime != null : !this$submitTime.equals(other$submitTime)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyProjectDeclareCompanySummary;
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
        final Object $nodeId = this.getNodeId();
        result = result * PRIME + ($nodeId == null ? 43 : $nodeId.hashCode());
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        final Object $submitUserId = this.getSubmitUserId();
        result = result * PRIME + ($submitUserId == null ? 43 : $submitUserId.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $fileName = this.getFileName();
        result = result * PRIME + ($fileName == null ? 43 : $fileName.hashCode());
        final Object $fileUrl = this.getFileUrl();
        result = result * PRIME + ($fileUrl == null ? 43 : $fileUrl.hashCode());
        final Object $submitUserName = this.getSubmitUserName();
        result = result * PRIME + ($submitUserName == null ? 43 : $submitUserName.hashCode());
        final Object $submitTime = this.getSubmitTime();
        result = result * PRIME + ($submitTime == null ? 43 : $submitTime.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyProjectDeclareCompanySummary(id=" + this.getId() + ", shId=" + this.getShId() + ", declarationId=" + this.getDeclarationId() + ", nodeId=" + this.getNodeId() + ", companyId=" + this.getCompanyId() + ", companyName=" + this.getCompanyName() + ", fileName=" + this.getFileName() + ", fileUrl=" + this.getFileUrl() + ", submitUserId=" + this.getSubmitUserId() + ", submitUserName=" + this.getSubmitUserName() + ", submitTime=" + this.getSubmitTime() + ", deleted=" + this.getDeleted() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ")";
    }
}
