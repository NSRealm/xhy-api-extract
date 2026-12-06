package com.declare.entity.po;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.shy.common.util.Valid;
import io.swagger.v3.oas.annotations.media.Schema;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

/**
 * 项目申报评审角色权限表
 */
@Schema(description = "项目申报评审角色权限表")
@TableName(value = "xhy_project_declare_audit_role", autoResultMap = true)
public class XhyProjectDeclareAuditRole implements Serializable {
    private static final long serialVersionUID = 1L;
    @NotNull(groups = Valid.Update.class, message = "主键id不能为空！")
    @Schema(description = "主键id")
    private Long id;
    @NotNull(groups = {Valid.Create.class, Valid.Update.class}, message = "商会id不能为空！")
    @Schema(description = "商会id")
    private Integer shId;
    @NotNull(groups = {Valid.Create.class, Valid.Update.class}, message = "项目申报id不能为空！")
    @Schema(description = "项目申报id")
    private Long declarationId;
    @NotNull(groups = {Valid.Create.class, Valid.Update.class}, message = "角色不能为空！")
    @Schema(description = "角色权限：0-主评 1-辅评 2-校验")
    private Integer role;
    @Schema(description = "评审意见权限")
    private Boolean remark;
    @Schema(description = "评审结果权限")
    private Boolean result;
    @Schema(description = "评审打分权限")
    private Boolean score;
    @Schema(description = "查看上轮专家评审权限")
    private Boolean reviewHistory;
    @Schema(description = "查看组员评分权限")
    private Boolean reviewGroup;
    @Schema(description = "创建时间")
    private Date createTime;
    @Schema(description = "更新时间")
    private Date updateTime;
    @Schema(description = "逻辑删除标识")
    @TableLogic
    private Boolean deleted;

    public XhyProjectDeclareAuditRole() {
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

    public Integer getRole() {
        return this.role;
    }

    public Boolean getRemark() {
        return this.remark;
    }

    public Boolean getResult() {
        return this.result;
    }

    public Boolean getScore() {
        return this.score;
    }

    public Boolean getReviewHistory() {
        return this.reviewHistory;
    }

    public Boolean getReviewGroup() {
        return this.reviewGroup;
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

    public void setRole(final Integer role) {
        this.role = role;
    }

    public void setRemark(final Boolean remark) {
        this.remark = remark;
    }

    public void setResult(final Boolean result) {
        this.result = result;
    }

    public void setScore(final Boolean score) {
        this.score = score;
    }

    public void setReviewHistory(final Boolean reviewHistory) {
        this.reviewHistory = reviewHistory;
    }

    public void setReviewGroup(final Boolean reviewGroup) {
        this.reviewGroup = reviewGroup;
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
        if (!(o instanceof XhyProjectDeclareAuditRole)) return false;
        final XhyProjectDeclareAuditRole other = (XhyProjectDeclareAuditRole) o;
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
        final Object this$role = this.getRole();
        final Object other$role = other.getRole();
        if (this$role == null ? other$role != null : !this$role.equals(other$role)) return false;
        final Object this$remark = this.getRemark();
        final Object other$remark = other.getRemark();
        if (this$remark == null ? other$remark != null : !this$remark.equals(other$remark)) return false;
        final Object this$result = this.getResult();
        final Object other$result = other.getResult();
        if (this$result == null ? other$result != null : !this$result.equals(other$result)) return false;
        final Object this$score = this.getScore();
        final Object other$score = other.getScore();
        if (this$score == null ? other$score != null : !this$score.equals(other$score)) return false;
        final Object this$reviewHistory = this.getReviewHistory();
        final Object other$reviewHistory = other.getReviewHistory();
        if (this$reviewHistory == null ? other$reviewHistory != null : !this$reviewHistory.equals(other$reviewHistory)) return false;
        final Object this$reviewGroup = this.getReviewGroup();
        final Object other$reviewGroup = other.getReviewGroup();
        if (this$reviewGroup == null ? other$reviewGroup != null : !this$reviewGroup.equals(other$reviewGroup)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyProjectDeclareAuditRole;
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
        final Object $role = this.getRole();
        result = result * PRIME + ($role == null ? 43 : $role.hashCode());
        final Object $remark = this.getRemark();
        result = result * PRIME + ($remark == null ? 43 : $remark.hashCode());
        final Object $result = this.getResult();
        result = result * PRIME + ($result == null ? 43 : $result.hashCode());
        final Object $score = this.getScore();
        result = result * PRIME + ($score == null ? 43 : $score.hashCode());
        final Object $reviewHistory = this.getReviewHistory();
        result = result * PRIME + ($reviewHistory == null ? 43 : $reviewHistory.hashCode());
        final Object $reviewGroup = this.getReviewGroup();
        result = result * PRIME + ($reviewGroup == null ? 43 : $reviewGroup.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyProjectDeclareAuditRole(id=" + this.getId() + ", shId=" + this.getShId() + ", declarationId=" + this.getDeclarationId() + ", role=" + this.getRole() + ", remark=" + this.getRemark() + ", result=" + this.getResult() + ", score=" + this.getScore() + ", reviewHistory=" + this.getReviewHistory() + ", reviewGroup=" + this.getReviewGroup() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
