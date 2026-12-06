package com.declare.entity.po;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;

/**
 * <p>
 * 评审历史和申报记录关联表
 * </p>
 */
@TableName("xhy_comment_record_relation")
@Schema(description = "评审历史和申报记录关联表")
public class XhyCommentRecordRelation implements Serializable {
    private static final long serialVersionUID = 1L;
    @Schema(description = "主键ID")
    private Long id;
    @Schema(description = "评审历史记录id 一次评审可处理多条申报记录")
    private Long commentHistoryId;
    @Schema(description = "申报记录id")
    private Long recordId;

    public XhyCommentRecordRelation() {
    }

    public Long getId() {
        return this.id;
    }

    public Long getCommentHistoryId() {
        return this.commentHistoryId;
    }

    public Long getRecordId() {
        return this.recordId;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setCommentHistoryId(final Long commentHistoryId) {
        this.commentHistoryId = commentHistoryId;
    }

    public void setRecordId(final Long recordId) {
        this.recordId = recordId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyCommentRecordRelation)) return false;
        final XhyCommentRecordRelation other = (XhyCommentRecordRelation) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$commentHistoryId = this.getCommentHistoryId();
        final Object other$commentHistoryId = other.getCommentHistoryId();
        if (this$commentHistoryId == null ? other$commentHistoryId != null : !this$commentHistoryId.equals(other$commentHistoryId)) return false;
        final Object this$recordId = this.getRecordId();
        final Object other$recordId = other.getRecordId();
        if (this$recordId == null ? other$recordId != null : !this$recordId.equals(other$recordId)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyCommentRecordRelation;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $commentHistoryId = this.getCommentHistoryId();
        result = result * PRIME + ($commentHistoryId == null ? 43 : $commentHistoryId.hashCode());
        final Object $recordId = this.getRecordId();
        result = result * PRIME + ($recordId == null ? 43 : $recordId.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyCommentRecordRelation(id=" + this.getId() + ", commentHistoryId=" + this.getCommentHistoryId() + ", recordId=" + this.getRecordId() + ")";
    }
}
