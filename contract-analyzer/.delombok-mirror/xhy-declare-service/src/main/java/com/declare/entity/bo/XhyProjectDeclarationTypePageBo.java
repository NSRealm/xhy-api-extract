package com.declare.entity.bo;

import com.shy.common.util.SequenceUtils;
import com.declare.entity.po.XhyProjectDeclarationTypePage;
import java.util.Date;

/**
 * 申报类型单独表单页关联表
 *
 * @author
 * @since 2025-11-05
 */
public class XhyProjectDeclarationTypePageBo extends XhyProjectDeclarationTypePage {
    /**
     * 类型名称
     */
    private String typeName;

    /**
     * 创建
     */
    public void create() {
        Long id = SequenceUtils.getLongSequence();
        Date now = new Date();
        this.setId(id);
        this.setCreateTime(now);
        this.setUpdateTime(now);
    }

    /**
     * 编辑
     */
    public void update() {
        this.setUpdateTime(new Date());
    }

    public XhyProjectDeclarationTypePageBo() {
    }

    /**
     * 类型名称
     */
    public String getTypeName() {
        return this.typeName;
    }

    /**
     * 类型名称
     */
    public void setTypeName(final String typeName) {
        this.typeName = typeName;
    }

    @Override
    public String toString() {
        return "XhyProjectDeclarationTypePageBo(typeName=" + this.getTypeName() + ")";
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyProjectDeclarationTypePageBo)) return false;
        final XhyProjectDeclarationTypePageBo other = (XhyProjectDeclarationTypePageBo) o;
        if (!other.canEqual((Object) this)) return false;
        if (!super.equals(o)) return false;
        final Object this$typeName = this.getTypeName();
        final Object other$typeName = other.getTypeName();
        if (this$typeName == null ? other$typeName != null : !this$typeName.equals(other$typeName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyProjectDeclarationTypePageBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = super.hashCode();
        final Object $typeName = this.getTypeName();
        result = result * PRIME + ($typeName == null ? 43 : $typeName.hashCode());
        return result;
    }
}
