package com.shy.db.entity;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`xhy_process_group`")
public class XhyProcessGroup implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "`sh_id`")
    @NotNull(message = "shId can\'t be null!")
    private Integer shId;
    /**
     * 组名
     */
    @Column(name = "`group_name`")
    @NotNull(message = "groupName can\'t be null!")
    private String groupName;
    /**
     * 0 用户组   1 单位组
     */
    @Column(name = "`type`")
    private Integer type;
    /**
     * 专家工作组id
     */
    @Column(name = "`expert_group_id`")
    private Long expertGroupId;
    /**
     * 是否是专家组
     */
    @Column(name = "`is_expert`")
    private Boolean isExpert;
    /**
     * 临时分组
     */
    @Column(name = "`temporary`")
    private Boolean temporary;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    private static final long serialVersionUID = 1L;

    public XhyProcessGroup() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 组名
     */
    public String getGroupName() {
        return this.groupName;
    }

    /**
     * 0 用户组   1 单位组
     */
    public Integer getType() {
        return this.type;
    }

    /**
     * 专家工作组id
     */
    public Long getExpertGroupId() {
        return this.expertGroupId;
    }

    /**
     * 是否是专家组
     */
    public Boolean getIsExpert() {
        return this.isExpert;
    }

    /**
     * 临时分组
     */
    public Boolean getTemporary() {
        return this.temporary;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public Boolean getDeleted() {
        return this.deleted;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 组名
     */
    public void setGroupName(final String groupName) {
        this.groupName = groupName;
    }

    /**
     * 0 用户组   1 单位组
     */
    public void setType(final Integer type) {
        this.type = type;
    }

    /**
     * 专家工作组id
     */
    public void setExpertGroupId(final Long expertGroupId) {
        this.expertGroupId = expertGroupId;
    }

    /**
     * 是否是专家组
     */
    public void setIsExpert(final Boolean isExpert) {
        this.isExpert = isExpert;
    }

    /**
     * 临时分组
     */
    public void setTemporary(final Boolean temporary) {
        this.temporary = temporary;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyProcessGroup)) return false;
        final XhyProcessGroup other = (XhyProcessGroup) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$expertGroupId = this.getExpertGroupId();
        final Object other$expertGroupId = other.getExpertGroupId();
        if (this$expertGroupId == null ? other$expertGroupId != null : !this$expertGroupId.equals(other$expertGroupId)) return false;
        final Object this$isExpert = this.getIsExpert();
        final Object other$isExpert = other.getIsExpert();
        if (this$isExpert == null ? other$isExpert != null : !this$isExpert.equals(other$isExpert)) return false;
        final Object this$temporary = this.getTemporary();
        final Object other$temporary = other.getTemporary();
        if (this$temporary == null ? other$temporary != null : !this$temporary.equals(other$temporary)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$groupName = this.getGroupName();
        final Object other$groupName = other.getGroupName();
        if (this$groupName == null ? other$groupName != null : !this$groupName.equals(other$groupName)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyProcessGroup;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $expertGroupId = this.getExpertGroupId();
        result = result * PRIME + ($expertGroupId == null ? 43 : $expertGroupId.hashCode());
        final Object $isExpert = this.getIsExpert();
        result = result * PRIME + ($isExpert == null ? 43 : $isExpert.hashCode());
        final Object $temporary = this.getTemporary();
        result = result * PRIME + ($temporary == null ? 43 : $temporary.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $groupName = this.getGroupName();
        result = result * PRIME + ($groupName == null ? 43 : $groupName.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyProcessGroup(id=" + this.getId() + ", shId=" + this.getShId() + ", groupName=" + this.getGroupName() + ", type=" + this.getType() + ", expertGroupId=" + this.getExpertGroupId() + ", isExpert=" + this.getIsExpert() + ", temporary=" + this.getTemporary() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
