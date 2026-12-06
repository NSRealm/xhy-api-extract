package com.declare.entity.bo;

import com.declare.entity.po.XhyProjectDeclareCompanySummary;
import com.shy.common.util.SequenceUtils;
import java.util.Date;

/**
 * <p>
 * 项目申报单位审核盖章汇总表提交记录
 * </p>
 *
 * @since 2026-11-25
 */
public class XhyProjectDeclareCompanySummaryBo extends XhyProjectDeclareCompanySummary {
    /**
     * 新增时填充主键与时间，主键走雪花，避免走库自增
     */
    public void create() {
        this.setId(SequenceUtils.getLongSequence());
        Date now = new Date();
        this.setCreateTime(now);
        this.setUpdateTime(now);
        this.setDeleted(false);
        if (this.getSubmitTime() == null) {
            this.setSubmitTime(now);
        }
    }

    /**
     * 覆盖提交时只刷新更新时间
     */
    public void update() {
        this.setUpdateTime(new Date());
    }

    public XhyProjectDeclareCompanySummaryBo() {
    }

    @Override
    public String toString() {
        return "XhyProjectDeclareCompanySummaryBo()";
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyProjectDeclareCompanySummaryBo)) return false;
        final XhyProjectDeclareCompanySummaryBo other = (XhyProjectDeclareCompanySummaryBo) o;
        if (!other.canEqual((Object) this)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyProjectDeclareCompanySummaryBo;
    }

    @Override
    public int hashCode() {
        final int result = 1;
        return result;
    }
}
