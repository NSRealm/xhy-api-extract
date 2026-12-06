package com.declare.entity.po;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 申报记录-表决事项关联表
 * </p>
 *
 * @author
 * @since 2026-07-27
 */
@TableName("xhy_declare_vote_record_ref")
public class XhyDeclareVoteRecordRef implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long id;
    /**
     * 商会id
     */
    private Integer shId;
    /**
     * 申报记录id
     */
    private Long recordId;
    /**
     * 表决事项id (zp_vote.id)
     */
    private Long voteId;
    /**
     * 表决分组id (xhy_vote_group.id)
     */
    private Long groupId;
    /**
     * 发起投票时的评审结果快照
     */
    private Long resultTypeIdSnapshot;
    private String resultTypeNameSnapshot;
    /**
     * 是否发生过评审结果修改
     */
    private Boolean resultModified;
    private Date createTime;
    @TableLogic
    private Boolean deleted;

    public Long getId() {
        return this.id;
    }

    /**
     * 商会id
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 申报记录id
     */
    public Long getRecordId() {
        return this.recordId;
    }

    /**
     * 表决事项id (zp_vote.id)
     */
    public Long getVoteId() {
        return this.voteId;
    }

    /**
     * 表决分组id (xhy_vote_group.id)
     */
    public Long getGroupId() {
        return this.groupId;
    }

    /**
     * 发起投票时的评审结果快照
     */
    public Long getResultTypeIdSnapshot() {
        return this.resultTypeIdSnapshot;
    }

    public String getResultTypeNameSnapshot() {
        return this.resultTypeNameSnapshot;
    }

    /**
     * 是否发生过评审结果修改
     */
    public Boolean getResultModified() {
        return this.resultModified;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Boolean getDeleted() {
        return this.deleted;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 商会id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 申报记录id
     */
    public void setRecordId(final Long recordId) {
        this.recordId = recordId;
    }

    /**
     * 表决事项id (zp_vote.id)
     */
    public void setVoteId(final Long voteId) {
        this.voteId = voteId;
    }

    /**
     * 表决分组id (xhy_vote_group.id)
     */
    public void setGroupId(final Long groupId) {
        this.groupId = groupId;
    }

    /**
     * 发起投票时的评审结果快照
     */
    public void setResultTypeIdSnapshot(final Long resultTypeIdSnapshot) {
        this.resultTypeIdSnapshot = resultTypeIdSnapshot;
    }

    public void setResultTypeNameSnapshot(final String resultTypeNameSnapshot) {
        this.resultTypeNameSnapshot = resultTypeNameSnapshot;
    }

    /**
     * 是否发生过评审结果修改
     */
    public void setResultModified(final Boolean resultModified) {
        this.resultModified = resultModified;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }
}
