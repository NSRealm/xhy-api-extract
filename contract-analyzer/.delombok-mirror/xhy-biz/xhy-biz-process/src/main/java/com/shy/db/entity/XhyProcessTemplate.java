package com.shy.db.entity;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`xhy_process_template`")
public class XhyProcessTemplate implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    // 管理端入口统一从登录令牌覆盖，不再要求请求体传 shId
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 流程名称
     */
    @Column(name = "`name`")
    @NotNull(message = "name can\'t be null!")
    private String name;
    /**
     * 抄送用户组
     */
    @Column(name = "`cc_group_id`")
    private Long ccGroupId;
    /**
     * 流程进度是否用户可见
     */
    @Column(name = "`show_process`")
    private Boolean showProcess;
    /**
     * 是否在列表展示
     */
    @Column(name = "`list_show`")
    private Boolean listShow;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    private static final long serialVersionUID = 1L;

    public XhyProcessTemplate() {
    }

    public Integer getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 流程名称
     */
    public String getName() {
        return this.name;
    }

    /**
     * 抄送用户组
     */
    public Long getCcGroupId() {
        return this.ccGroupId;
    }

    /**
     * 流程进度是否用户可见
     */
    public Boolean getShowProcess() {
        return this.showProcess;
    }

    /**
     * 是否在列表展示
     */
    public Boolean getListShow() {
        return this.listShow;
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

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 流程名称
     */
    public void setName(final String name) {
        this.name = name;
    }

    /**
     * 抄送用户组
     */
    public void setCcGroupId(final Long ccGroupId) {
        this.ccGroupId = ccGroupId;
    }

    /**
     * 流程进度是否用户可见
     */
    public void setShowProcess(final Boolean showProcess) {
        this.showProcess = showProcess;
    }

    /**
     * 是否在列表展示
     */
    public void setListShow(final Boolean listShow) {
        this.listShow = listShow;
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
        if (!(o instanceof XhyProcessTemplate)) return false;
        final XhyProcessTemplate other = (XhyProcessTemplate) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$ccGroupId = this.getCcGroupId();
        final Object other$ccGroupId = other.getCcGroupId();
        if (this$ccGroupId == null ? other$ccGroupId != null : !this$ccGroupId.equals(other$ccGroupId)) return false;
        final Object this$showProcess = this.getShowProcess();
        final Object other$showProcess = other.getShowProcess();
        if (this$showProcess == null ? other$showProcess != null : !this$showProcess.equals(other$showProcess)) return false;
        final Object this$listShow = this.getListShow();
        final Object other$listShow = other.getListShow();
        if (this$listShow == null ? other$listShow != null : !this$listShow.equals(other$listShow)) return false;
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
        return other instanceof XhyProcessTemplate;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $ccGroupId = this.getCcGroupId();
        result = result * PRIME + ($ccGroupId == null ? 43 : $ccGroupId.hashCode());
        final Object $showProcess = this.getShowProcess();
        result = result * PRIME + ($showProcess == null ? 43 : $showProcess.hashCode());
        final Object $listShow = this.getListShow();
        result = result * PRIME + ($listShow == null ? 43 : $listShow.hashCode());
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
        return "XhyProcessTemplate(id=" + this.getId() + ", shId=" + this.getShId() + ", name=" + this.getName() + ", ccGroupId=" + this.getCcGroupId() + ", showProcess=" + this.getShowProcess() + ", listShow=" + this.getListShow() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
