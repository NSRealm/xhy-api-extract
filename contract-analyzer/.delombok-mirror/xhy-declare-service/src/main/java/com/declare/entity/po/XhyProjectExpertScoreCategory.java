package com.declare.entity.po;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.shy.common.itfc.HasSort;
import com.shy.common.util.Valid;
import io.swagger.v3.oas.annotations.media.Schema;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 专家评审打分类别表
 */
@Schema(description = "专家评审打分类别表")
@TableName(value = "xhy_project_expert_score_category", autoResultMap = true)
public class XhyProjectExpertScoreCategory implements Serializable, HasSort<Long> {
    private static final long serialVersionUID = 1L;
    @NotNull(groups = Valid.Update.class, message = "主键id不能为空！")
    @Schema(description = "主键id")
    private Long id;
    @NotNull(groups = Valid.Create.class, message = "商会id不能为空！")
    @Schema(description = "商会id")
    private Integer shId;
    @NotNull(groups = Valid.Create.class, message = "项目申报id不能为空！")
    @Schema(description = "项目申报id")
    private Long declarationId;
    @NotBlank(groups = Valid.Create.class, message = "类别名称不能为空！")
    @Schema(description = "类别名称")
    private String name;
    @Schema(description = "分数权重")
    private BigDecimal scoreWeight;
    @Schema(description = "是否开启空项修正")
    private Boolean emptyItemCorrect;
    @Schema(description = "空项修正公式，变量 [currentScore] 当前分值、[emptyScore] 空项分值")
    private String emptyItemCorrectFormula;
    private Integer sortOrder;
    @Schema(description = "创建时间")
    private Date createTime;
    @Schema(description = "更新时间")
    private Date updateTime;
    @Schema(description = "逻辑删除标识")
    @TableLogic
    private Boolean deleted;

    public XhyProjectExpertScoreCategory() {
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

    public String getName() {
        return this.name;
    }

    public BigDecimal getScoreWeight() {
        return this.scoreWeight;
    }

    public Boolean getEmptyItemCorrect() {
        return this.emptyItemCorrect;
    }

    public String getEmptyItemCorrectFormula() {
        return this.emptyItemCorrectFormula;
    }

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

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setDeclarationId(final Long declarationId) {
        this.declarationId = declarationId;
    }

    public void setName(final String name) {
        this.name = name;
    }

    public void setScoreWeight(final BigDecimal scoreWeight) {
        this.scoreWeight = scoreWeight;
    }

    public void setEmptyItemCorrect(final Boolean emptyItemCorrect) {
        this.emptyItemCorrect = emptyItemCorrect;
    }

    public void setEmptyItemCorrectFormula(final String emptyItemCorrectFormula) {
        this.emptyItemCorrectFormula = emptyItemCorrectFormula;
    }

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

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyProjectExpertScoreCategory)) return false;
        final XhyProjectExpertScoreCategory other = (XhyProjectExpertScoreCategory) o;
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
        final Object this$emptyItemCorrect = this.getEmptyItemCorrect();
        final Object other$emptyItemCorrect = other.getEmptyItemCorrect();
        if (this$emptyItemCorrect == null ? other$emptyItemCorrect != null : !this$emptyItemCorrect.equals(other$emptyItemCorrect)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$name = this.getName();
        final Object other$name = other.getName();
        if (this$name == null ? other$name != null : !this$name.equals(other$name)) return false;
        final Object this$scoreWeight = this.getScoreWeight();
        final Object other$scoreWeight = other.getScoreWeight();
        if (this$scoreWeight == null ? other$scoreWeight != null : !this$scoreWeight.equals(other$scoreWeight)) return false;
        final Object this$emptyItemCorrectFormula = this.getEmptyItemCorrectFormula();
        final Object other$emptyItemCorrectFormula = other.getEmptyItemCorrectFormula();
        if (this$emptyItemCorrectFormula == null ? other$emptyItemCorrectFormula != null : !this$emptyItemCorrectFormula.equals(other$emptyItemCorrectFormula)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyProjectExpertScoreCategory;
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
        final Object $emptyItemCorrect = this.getEmptyItemCorrect();
        result = result * PRIME + ($emptyItemCorrect == null ? 43 : $emptyItemCorrect.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $name = this.getName();
        result = result * PRIME + ($name == null ? 43 : $name.hashCode());
        final Object $scoreWeight = this.getScoreWeight();
        result = result * PRIME + ($scoreWeight == null ? 43 : $scoreWeight.hashCode());
        final Object $emptyItemCorrectFormula = this.getEmptyItemCorrectFormula();
        result = result * PRIME + ($emptyItemCorrectFormula == null ? 43 : $emptyItemCorrectFormula.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyProjectExpertScoreCategory(id=" + this.getId() + ", shId=" + this.getShId() + ", declarationId=" + this.getDeclarationId() + ", name=" + this.getName() + ", scoreWeight=" + this.getScoreWeight() + ", emptyItemCorrect=" + this.getEmptyItemCorrect() + ", emptyItemCorrectFormula=" + this.getEmptyItemCorrectFormula() + ", sortOrder=" + this.getSortOrder() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
