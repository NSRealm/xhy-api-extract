package com.declare.entity.bo;

import com.declare.entity.po.XhyProjectDeclarationDocTemplateType;
import com.shy.common.util.SequenceUtils;
import java.util.Date;

/**
 * 项目申报模板和申报类型关联表
 *
 * @author
 * @since 2025-11-05
 */
public class XhyProjectDeclarationDocTemplateTypeBo extends XhyProjectDeclarationDocTemplateType {
    /**
     * 创建
     */
    public void create(XhyProjectDeclarationDocTemplateBo templateBo) {
        Long id = SequenceUtils.getLongSequence();
        Date now = new Date();
        this.setId(id);
        this.setCreateTime(now);
        this.setUpdateTime(now);
        this.setDeleted(Boolean.FALSE);
        fillByTemplateBo(templateBo);
    }

    /**
     * 编辑
     */
    public void update(XhyProjectDeclarationDocTemplateBo templateBo) {
        this.setUpdateTime(new Date());
        fillByTemplateBo(templateBo);
    }

    private void fillByTemplateBo(XhyProjectDeclarationDocTemplateBo templateBo) {
        this.setTemplateId(templateBo.getId());
        this.setShId(templateBo.getShId());
        this.setDeclarationId(templateBo.getDeclarationId());
    }

    public XhyProjectDeclarationDocTemplateTypeBo() {
    }

    @Override
    public String toString() {
        return "XhyProjectDeclarationDocTemplateTypeBo()";
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyProjectDeclarationDocTemplateTypeBo)) return false;
        final XhyProjectDeclarationDocTemplateTypeBo other = (XhyProjectDeclarationDocTemplateTypeBo) o;
        if (!other.canEqual((Object) this)) return false;
        if (!super.equals(o)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyProjectDeclarationDocTemplateTypeBo;
    }

    @Override
    public int hashCode() {
        final int result = super.hashCode();
        return result;
    }
}
