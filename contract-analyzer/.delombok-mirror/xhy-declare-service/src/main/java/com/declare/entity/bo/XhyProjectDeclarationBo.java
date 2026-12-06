package com.declare.entity.bo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.declare.entity.po.XhyProjectDeclaration;
import com.shy.common.enums.ArticleTypeEnum;
import com.shy.common.util.ArticleContentUtil;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.SequenceUtils;
import org.apache.commons.lang3.StringUtils;
import javax.validation.Valid;
import java.util.Date;
import java.util.List;

/**
 * <p>
 * 项目申报表
 * </p>
 *
 * @author
 * @since 2024-02-01
 */
public class XhyProjectDeclarationBo extends XhyProjectDeclaration {
    private String content;
    /**
     * 列表展示用，不入库。0 为协会名称，否则为分支名称。
     */
    @TableField(exist = false)
    private String branchName;
    private Integer declareNum;
    /**
     * MMS 行内数量包含草稿，与点击后展示的全部申报记录保持一致。
     */
    private Integer allRecordNum;
    /**
     * MMS 行内申报入口按全部记录判断，包含草稿，避免误入新建表单。
     */
    private Boolean hasRecord;
    private Integer assignedCount;
    private Integer unassignedCount;
    private Integer pointRuleId;
    @Valid
    private List<XhyProjectDeclarationDocTemplateBo> docTemplates;

    public String articleContent() {
        return ArticleContentUtil.getFullContent(getContentUrl(), getShId(), getContentId(), ArticleTypeEnum.PROJECT_DECLARATION, getUpdateTime());
    }

    public String getContent() {
        if (StringUtils.isNotBlank(getContentUrl())) {
            return getContentUrl();
        }
        return ArticleContentUtil.getContentById(getShId(), getContentId(), ArticleTypeEnum.PROJECT_DECLARATION, getUpdateTime());
    }

    /**
     * 创建
     */
    public void create() {
        Long declareId = SequenceUtils.getLongSequence();
        Date now = new Date();
        this.setCreateTime(now);
        this.setUpdateTime(now);
        this.setId(declareId);
    }

    /**
     * 编辑
     */
    public void update() {
        this.setUpdateTime(new Date());
    }

    /**
     * 复制
     */
    public void copy(String title, XhyProjectDeclarationBo declaration) {
        Long declareId = SequenceUtils.getLongSequence();
        declaration.setId(declareId);
        declaration.setPublishStatus(false);
        //为了让复制出来的项目在列表最前面
        declaration.setPublishTime(new Date());
        declaration.setCreateTime(new Date());
        declaration.setUpdateTime(new Date());
        declaration.setTitle(CommonUtil.isNotBlank(title) ? title : (declaration.getTitle() + "-复制"));
    }

    public XhyProjectDeclarationBo() {
    }

    /**
     * 列表展示用，不入库。0 为协会名称，否则为分支名称。
     */
    public String getBranchName() {
        return this.branchName;
    }

    public Integer getDeclareNum() {
        return this.declareNum;
    }

    /**
     * MMS 行内数量包含草稿，与点击后展示的全部申报记录保持一致。
     */
    public Integer getAllRecordNum() {
        return this.allRecordNum;
    }

    /**
     * MMS 行内申报入口按全部记录判断，包含草稿，避免误入新建表单。
     */
    public Boolean getHasRecord() {
        return this.hasRecord;
    }

    public Integer getAssignedCount() {
        return this.assignedCount;
    }

    public Integer getUnassignedCount() {
        return this.unassignedCount;
    }

    public Integer getPointRuleId() {
        return this.pointRuleId;
    }

    public List<XhyProjectDeclarationDocTemplateBo> getDocTemplates() {
        return this.docTemplates;
    }

    public void setContent(final String content) {
        this.content = content;
    }

    /**
     * 列表展示用，不入库。0 为协会名称，否则为分支名称。
     */
    public void setBranchName(final String branchName) {
        this.branchName = branchName;
    }

    public void setDeclareNum(final Integer declareNum) {
        this.declareNum = declareNum;
    }

    /**
     * MMS 行内数量包含草稿，与点击后展示的全部申报记录保持一致。
     */
    public void setAllRecordNum(final Integer allRecordNum) {
        this.allRecordNum = allRecordNum;
    }

    /**
     * MMS 行内申报入口按全部记录判断，包含草稿，避免误入新建表单。
     */
    public void setHasRecord(final Boolean hasRecord) {
        this.hasRecord = hasRecord;
    }

    public void setAssignedCount(final Integer assignedCount) {
        this.assignedCount = assignedCount;
    }

    public void setUnassignedCount(final Integer unassignedCount) {
        this.unassignedCount = unassignedCount;
    }

    public void setPointRuleId(final Integer pointRuleId) {
        this.pointRuleId = pointRuleId;
    }

    public void setDocTemplates(final List<XhyProjectDeclarationDocTemplateBo> docTemplates) {
        this.docTemplates = docTemplates;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyProjectDeclarationBo)) return false;
        final XhyProjectDeclarationBo other = (XhyProjectDeclarationBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$declareNum = this.getDeclareNum();
        final Object other$declareNum = other.getDeclareNum();
        if (this$declareNum == null ? other$declareNum != null : !this$declareNum.equals(other$declareNum)) return false;
        final Object this$allRecordNum = this.getAllRecordNum();
        final Object other$allRecordNum = other.getAllRecordNum();
        if (this$allRecordNum == null ? other$allRecordNum != null : !this$allRecordNum.equals(other$allRecordNum)) return false;
        final Object this$hasRecord = this.getHasRecord();
        final Object other$hasRecord = other.getHasRecord();
        if (this$hasRecord == null ? other$hasRecord != null : !this$hasRecord.equals(other$hasRecord)) return false;
        final Object this$assignedCount = this.getAssignedCount();
        final Object other$assignedCount = other.getAssignedCount();
        if (this$assignedCount == null ? other$assignedCount != null : !this$assignedCount.equals(other$assignedCount)) return false;
        final Object this$unassignedCount = this.getUnassignedCount();
        final Object other$unassignedCount = other.getUnassignedCount();
        if (this$unassignedCount == null ? other$unassignedCount != null : !this$unassignedCount.equals(other$unassignedCount)) return false;
        final Object this$pointRuleId = this.getPointRuleId();
        final Object other$pointRuleId = other.getPointRuleId();
        if (this$pointRuleId == null ? other$pointRuleId != null : !this$pointRuleId.equals(other$pointRuleId)) return false;
        final Object this$content = this.getContent();
        final Object other$content = other.getContent();
        if (this$content == null ? other$content != null : !this$content.equals(other$content)) return false;
        final Object this$branchName = this.getBranchName();
        final Object other$branchName = other.getBranchName();
        if (this$branchName == null ? other$branchName != null : !this$branchName.equals(other$branchName)) return false;
        final Object this$docTemplates = this.getDocTemplates();
        final Object other$docTemplates = other.getDocTemplates();
        if (this$docTemplates == null ? other$docTemplates != null : !this$docTemplates.equals(other$docTemplates)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyProjectDeclarationBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $declareNum = this.getDeclareNum();
        result = result * PRIME + ($declareNum == null ? 43 : $declareNum.hashCode());
        final Object $allRecordNum = this.getAllRecordNum();
        result = result * PRIME + ($allRecordNum == null ? 43 : $allRecordNum.hashCode());
        final Object $hasRecord = this.getHasRecord();
        result = result * PRIME + ($hasRecord == null ? 43 : $hasRecord.hashCode());
        final Object $assignedCount = this.getAssignedCount();
        result = result * PRIME + ($assignedCount == null ? 43 : $assignedCount.hashCode());
        final Object $unassignedCount = this.getUnassignedCount();
        result = result * PRIME + ($unassignedCount == null ? 43 : $unassignedCount.hashCode());
        final Object $pointRuleId = this.getPointRuleId();
        result = result * PRIME + ($pointRuleId == null ? 43 : $pointRuleId.hashCode());
        final Object $content = this.getContent();
        result = result * PRIME + ($content == null ? 43 : $content.hashCode());
        final Object $branchName = this.getBranchName();
        result = result * PRIME + ($branchName == null ? 43 : $branchName.hashCode());
        final Object $docTemplates = this.getDocTemplates();
        result = result * PRIME + ($docTemplates == null ? 43 : $docTemplates.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyProjectDeclarationBo(content=" + this.getContent() + ", branchName=" + this.getBranchName() + ", declareNum=" + this.getDeclareNum() + ", allRecordNum=" + this.getAllRecordNum() + ", hasRecord=" + this.getHasRecord() + ", assignedCount=" + this.getAssignedCount() + ", unassignedCount=" + this.getUnassignedCount() + ", pointRuleId=" + this.getPointRuleId() + ", docTemplates=" + this.getDocTemplates() + ")";
    }
}
