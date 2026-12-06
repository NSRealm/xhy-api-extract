package com.declare.entity.bo;

import cn.hutool.core.collection.CollUtil;
import com.declare.entity.po.XhyProjectDeclarationDocTemplate;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.shy.common.util.SequenceUtils;
import io.swagger.v3.oas.annotations.media.Schema;
import javax.validation.Valid;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 项目申报导出模板关联表
 * </p>
 *
 * @author
 * @since 2024-12-19
 */
public class XhyProjectDeclarationDocTemplateBo extends XhyProjectDeclarationDocTemplate {
    /**
     * 类型和模板的关联集合
     */
    @Valid
    @Schema(description = "类型和模板的关联集合")
    private List<XhyProjectDeclarationDocTemplateTypeBo> templateTypeBoList;
    /**
     * 当前申报类型的模板 没有则取默认模板
     */
    @JsonIgnore
    private XhyProjectDeclarationDocTemplateTypeBo curDocTemplateType;

    /**
     * 创建
     */
    public void create() {
        Long templateId = SequenceUtils.getLongSequence();
        Date now = new Date();
        this.setCreateTime(now);
        this.setUpdateTime(now);
        this.setId(templateId);
    }

    /**
     * 编辑
     */
    public void update() {
        this.setUpdateTime(new Date());
    }

    /**
     * 获取当前模板地址
     */
    @JsonIgnore
    public String getDocUrl() {
        return curDocTemplateType != null ? curDocTemplateType.getDocUrl() : null;
    }

    /**
     * 获取当前导出方式 默认0-word
     */
    @JsonIgnore
    public Integer getExportType() {
        return curDocTemplateType != null ? curDocTemplateType.getExportType() : 0;
    }

    /**
     * 根据模板和申报类型 找出当前类型对应的模板信息
     */
    public XhyProjectDeclarationDocTemplateTypeBo findCurDocTemplateType(Long projectTypeId) {
        if (CollUtil.isEmpty(this.getTemplateTypeBoList())) {
            return null;
        }
        //找符合当前类型的模板
        XhyProjectDeclarationDocTemplateTypeBo defaultTemplate = null;
        for (XhyProjectDeclarationDocTemplateTypeBo bo : this.getTemplateTypeBoList()) {
            if (Objects.equals(bo.getProjectTypeId(), projectTypeId)) {
                return bo;
            }
            if (Objects.equals(bo.getProjectTypeId(), 0L)) {
                defaultTemplate = bo;
            }
        }
        //没找到返回默认模板
        return defaultTemplate;
    }

    public XhyProjectDeclarationDocTemplateBo() {
    }

    /**
     * 类型和模板的关联集合
     */
    public List<XhyProjectDeclarationDocTemplateTypeBo> getTemplateTypeBoList() {
        return this.templateTypeBoList;
    }

    /**
     * 当前申报类型的模板 没有则取默认模板
     */
    public XhyProjectDeclarationDocTemplateTypeBo getCurDocTemplateType() {
        return this.curDocTemplateType;
    }

    /**
     * 类型和模板的关联集合
     */
    public void setTemplateTypeBoList(final List<XhyProjectDeclarationDocTemplateTypeBo> templateTypeBoList) {
        this.templateTypeBoList = templateTypeBoList;
    }

    /**
     * 当前申报类型的模板 没有则取默认模板
     */
    @JsonIgnore
    public void setCurDocTemplateType(final XhyProjectDeclarationDocTemplateTypeBo curDocTemplateType) {
        this.curDocTemplateType = curDocTemplateType;
    }

    @Override
    public String toString() {
        return "XhyProjectDeclarationDocTemplateBo(templateTypeBoList=" + this.getTemplateTypeBoList() + ", curDocTemplateType=" + this.getCurDocTemplateType() + ")";
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyProjectDeclarationDocTemplateBo)) return false;
        final XhyProjectDeclarationDocTemplateBo other = (XhyProjectDeclarationDocTemplateBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$templateTypeBoList = this.getTemplateTypeBoList();
        final Object other$templateTypeBoList = other.getTemplateTypeBoList();
        if (this$templateTypeBoList == null ? other$templateTypeBoList != null : !this$templateTypeBoList.equals(other$templateTypeBoList)) return false;
        final Object this$curDocTemplateType = this.getCurDocTemplateType();
        final Object other$curDocTemplateType = other.getCurDocTemplateType();
        if (this$curDocTemplateType == null ? other$curDocTemplateType != null : !this$curDocTemplateType.equals(other$curDocTemplateType)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyProjectDeclarationDocTemplateBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $templateTypeBoList = this.getTemplateTypeBoList();
        result = result * PRIME + ($templateTypeBoList == null ? 43 : $templateTypeBoList.hashCode());
        final Object $curDocTemplateType = this.getCurDocTemplateType();
        result = result * PRIME + ($curDocTemplateType == null ? 43 : $curDocTemplateType.hashCode());
        return result;
    }
}
