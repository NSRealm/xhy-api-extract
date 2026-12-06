package com.declare.entity.bo;

import com.declare.entity.po.XhyProjectDeclarationDocTemplateNode;
import com.shy.common.util.SequenceUtils;
import java.util.Date;

/**
 * 项目申报模板和流程节点关联表
 *
 * @author
 * @since 2025-11-05
 */
public class XhyProjectDeclarationDocTemplateNodeBo extends XhyProjectDeclarationDocTemplateNode {
    /**
     * 创建
     */
    public void create() {
        Long id = SequenceUtils.getLongSequence();
        Date now = new Date();
        this.setId(id);
        this.setCreateTime(now);
        this.setUpdateTime(now);
        this.setDeleted(Boolean.FALSE);
    }

    /**
     * 编辑
     */
    public void update() {
        this.setUpdateTime(new Date());
    }

    public XhyProjectDeclarationDocTemplateNodeBo() {
    }

    @Override
    public String toString() {
        return "XhyProjectDeclarationDocTemplateNodeBo()";
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyProjectDeclarationDocTemplateNodeBo)) return false;
        final XhyProjectDeclarationDocTemplateNodeBo other = (XhyProjectDeclarationDocTemplateNodeBo) o;
        if (!other.canEqual((Object) this)) return false;
        if (!super.equals(o)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyProjectDeclarationDocTemplateNodeBo;
    }

    @Override
    public int hashCode() {
        final int result = super.hashCode();
        return result;
    }
}
