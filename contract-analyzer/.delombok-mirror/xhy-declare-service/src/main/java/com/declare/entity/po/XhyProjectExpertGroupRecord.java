package com.declare.entity.po;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonIgnore;

/**
 * <p>
 * 
 * </p>
 *
 * @author 
 * @since 2025-09-23
 */
@TableName("xhy_project_expert_group_record")
public class XhyProjectExpertGroupRecord implements Serializable {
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
     * 专家id
     */
    @JsonIgnore
    private Long groupId;
    /**
     * 创建时间
     */
    private Date createTime;
    /**
     * 修改时间
     */
    private Date updateTime;
    /**
     * 逻辑删除
     */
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
     * 专家id
     */
    public Long getGroupId() {
        return this.groupId;
    }

    /**
     * 创建时间
     */
    public Date getCreateTime() {
        return this.createTime;
    }

    /**
     * 修改时间
     */
    public Date getUpdateTime() {
        return this.updateTime;
    }

    /**
     * 逻辑删除
     */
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
     * 专家id
     */
    @JsonIgnore
    public void setGroupId(final Long groupId) {
        this.groupId = groupId;
    }

    /**
     * 创建时间
     */
    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    /**
     * 修改时间
     */
    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 逻辑删除
     */
    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }
}
