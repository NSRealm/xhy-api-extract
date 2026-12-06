package com.declare.entity.bo;

import com.declare.entity.po.XhyCommentHistory;
import com.shy.common.util.SequenceUtils;
import lombok.Builder;
import java.util.Date;
import java.util.List;

/**
 * <p>
 * 评审历史记录表
 * </p>
 *
 * @author
 * @since 2024-02-01
 */
public class XhyCommentHistoryBo extends XhyCommentHistory {
    /**
     * 关联的申报记录id
     */
    private List<Long> recordIds;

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

    public XhyCommentHistoryBo() {
    }

    /**
     * 关联的申报记录id
     */
    public List<Long> getRecordIds() {
        return this.recordIds;
    }

    /**
     * 关联的申报记录id
     */
    public void setRecordIds(final List<Long> recordIds) {
        this.recordIds = recordIds;
    }

    @Override
    public String toString() {
        return "XhyCommentHistoryBo(recordIds=" + this.getRecordIds() + ")";
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyCommentHistoryBo)) return false;
        final XhyCommentHistoryBo other = (XhyCommentHistoryBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$recordIds = this.getRecordIds();
        final Object other$recordIds = other.getRecordIds();
        if (this$recordIds == null ? other$recordIds != null : !this$recordIds.equals(other$recordIds)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyCommentHistoryBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $recordIds = this.getRecordIds();
        result = result * PRIME + ($recordIds == null ? 43 : $recordIds.hashCode());
        return result;
    }
}
