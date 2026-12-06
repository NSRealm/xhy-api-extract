package com.declare.entity.bo;

import com.declare.entity.po.XhyProjectExpertScoreCategory;
import com.shy.common.util.SequenceUtils;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 专家评审打分类别业务对象
 */
public class XhyProjectExpertScoreCategoryBo extends XhyProjectExpertScoreCategory {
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
     * 更新
     */
    public void update() {
        this.setUpdateTime(new Date());
    }

    public Integer safeSortOrder() {
        return getSortOrder() == null ? 1 : getSortOrder();
    }

    public XhyProjectExpertScoreCategoryBo() {
    }

    @Override
    public String toString() {
        return "XhyProjectExpertScoreCategoryBo()";
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyProjectExpertScoreCategoryBo)) return false;
        final XhyProjectExpertScoreCategoryBo other = (XhyProjectExpertScoreCategoryBo) o;
        if (!other.canEqual((Object) this)) return false;
        if (!super.equals(o)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyProjectExpertScoreCategoryBo;
    }

    @Override
    public int hashCode() {
        final int result = super.hashCode();
        return result;
    }
}
