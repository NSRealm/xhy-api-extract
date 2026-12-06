package com.declare.entity.po;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.util.Date;
import javax.validation.constraints.NotNull;

/**
 * <p>
 * 
 * </p>
 *
 * @author 
 * @since 2025-09-22
 */
@TableName("xhy_project_expert_group_user")
public class XhyProjectExpertGroupUser implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long id;
    @NotNull(message = "shId can\'t be null!")
    private Integer shId;
    @NotNull(message = "declareId can\'t be null!")
    private Long declareId;
    @NotNull(message = "groupId can\'t be null!")
    private Long groupId;
    @NotNull(message = "userId can\'t be null!")
    private Long userId;
    private Boolean isLeader;
    private Date createTime;
    private Date updateTime;
    @TableLogic
    private Boolean deleted;

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getDeclareId() {
        return this.declareId;
    }

    public Long getGroupId() {
        return this.groupId;
    }

    public Long getUserId() {
        return this.userId;
    }

    public Boolean getIsLeader() {
        return this.isLeader;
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

    public void setDeclareId(final Long declareId) {
        this.declareId = declareId;
    }

    public void setGroupId(final Long groupId) {
        this.groupId = groupId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setIsLeader(final Boolean isLeader) {
        this.isLeader = isLeader;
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
}
