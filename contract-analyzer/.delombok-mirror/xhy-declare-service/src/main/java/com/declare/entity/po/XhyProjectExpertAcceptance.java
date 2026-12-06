package com.declare.entity.po;

import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.util.Date;
import javax.validation.constraints.NotNull;

/**
 * <p>
 * 专家评审需知填写记录表
 * </p>
 *
 * @author 
 * @since 2025-09-11
 */
@TableName("xhy_project_expert_acceptance")
public class XhyProjectExpertAcceptance implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long id;
    @NotNull(message = "shId can\'t be null")
    private Integer shId;
    @NotNull(message = "declareId can\'t be null")
    private Long declareId;
    @NotNull(message = "userId can\'t be null")
    private Long userId;
    private Long formId;
    private Date createTime;
    private Date updateTime;

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getDeclareId() {
        return this.declareId;
    }

    public Long getUserId() {
        return this.userId;
    }

    public Long getFormId() {
        return this.formId;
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

    public void setDeclareId(final Long declareId) {
        this.declareId = declareId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }
}
