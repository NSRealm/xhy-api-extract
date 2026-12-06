package com.declare.entity.po;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.util.Date;

@TableName("xhy_expert_review_migration_checkpoint")
public class XhyExpertReviewMigrationCheckpoint implements Serializable {
    private static final long serialVersionUID = 1L;
    @TableId
    private Integer shId;
    private Long lastProcessId;
    private Date updatedAt;

    public Integer getShId() {
        return this.shId;
    }

    public Long getLastProcessId() {
        return this.lastProcessId;
    }

    public Date getUpdatedAt() {
        return this.updatedAt;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setLastProcessId(final Long lastProcessId) {
        this.lastProcessId = lastProcessId;
    }

    public void setUpdatedAt(final Date updatedAt) {
        this.updatedAt = updatedAt;
    }
}
