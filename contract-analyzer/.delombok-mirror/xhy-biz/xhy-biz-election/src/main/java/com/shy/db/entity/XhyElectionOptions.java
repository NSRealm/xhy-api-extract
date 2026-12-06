package com.shy.db.entity;

import com.shy.common.dto.TenantShIdBody;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`xhy_election_options`")
public class XhyElectionOptions implements Serializable, TenantShIdBody {
    private static final long serialVersionUID = 1L;
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 评选ID
     */
    @Column(name = "`election_id`")
    private Long electionId;
    /**
     * 评选分类
     */
    @NotNull(message = "评选分类不能为空")
    @Column(name = "`name`")
    private String name;
    /**
     * 评选数量
     */
    @NotNull(message = "评选数量不能为空")
    @Column(name = "`election_num`")
    private Integer electionNum;
    /**
     * 排序号
     */
    @Column(name = "`sort_order`")
    private Integer sortOrder;
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;

    public XhyElectionOptions() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 评选ID
     */
    public Long getElectionId() {
        return this.electionId;
    }

    /**
     * 评选分类
     */
    public String getName() {
        return this.name;
    }

    /**
     * 评选数量
     */
    public Integer getElectionNum() {
        return this.electionNum;
    }

    /**
     * 排序号
     */
    public Integer getSortOrder() {
        return this.sortOrder;
    }

    public Boolean getDeleted() {
        return this.deleted;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 评选ID
     */
    public void setElectionId(final Long electionId) {
        this.electionId = electionId;
    }

    /**
     * 评选分类
     */
    public void setName(final String name) {
        this.name = name;
    }

    /**
     * 评选数量
     */
    public void setElectionNum(final Integer electionNum) {
        this.electionNum = electionNum;
    }

    /**
     * 排序号
     */
    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyElectionOptions)) return false;
        final XhyElectionOptions other = (XhyElectionOptions) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$electionId = this.getElectionId();
        final Object other$electionId = other.getElectionId();
        if (this$electionId == null ? other$electionId != null : !this$electionId.equals(other$electionId)) return false;
        final Object this$electionNum = this.getElectionNum();
        final Object other$electionNum = other.getElectionNum();
        if (this$electionNum == null ? other$electionNum != null : !this$electionNum.equals(other$electionNum)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$name = this.getName();
        final Object other$name = other.getName();
        if (this$name == null ? other$name != null : !this$name.equals(other$name)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyElectionOptions;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $electionId = this.getElectionId();
        result = result * PRIME + ($electionId == null ? 43 : $electionId.hashCode());
        final Object $electionNum = this.getElectionNum();
        result = result * PRIME + ($electionNum == null ? 43 : $electionNum.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $name = this.getName();
        result = result * PRIME + ($name == null ? 43 : $name.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyElectionOptions(id=" + this.getId() + ", shId=" + this.getShId() + ", electionId=" + this.getElectionId() + ", name=" + this.getName() + ", electionNum=" + this.getElectionNum() + ", sortOrder=" + this.getSortOrder() + ", deleted=" + this.getDeleted() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ")";
    }
}
