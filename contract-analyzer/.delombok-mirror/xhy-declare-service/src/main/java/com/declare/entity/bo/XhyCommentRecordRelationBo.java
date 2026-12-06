package com.declare.entity.bo;

import com.declare.entity.po.XhyCommentRecordRelation;
import com.shy.common.util.SequenceUtils;

/**
 * <p>
 * 评审历史和申报记录关联表
 * </p>
 *
 * @author
 * @since 2024-02-01
 */
public class XhyCommentRecordRelationBo extends XhyCommentRecordRelation {
    /**
     * 创建
     */
    public void create() {
        Long id = SequenceUtils.getLongSequence();
        this.setId(id);
    }

    public XhyCommentRecordRelationBo() {
    }

    @Override
    public String toString() {
        return "XhyCommentRecordRelationBo()";
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyCommentRecordRelationBo)) return false;
        final XhyCommentRecordRelationBo other = (XhyCommentRecordRelationBo) o;
        if (!other.canEqual((Object) this)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyCommentRecordRelationBo;
    }

    @Override
    public int hashCode() {
        final int result = 1;
        return result;
    }
}
