package com.shy.db.entity;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;

@Table(name = "`xhy_org_session`")
public class XhyOrgSession implements Serializable {

    /**
     * 增加届数时的校验组
     */
    public interface AddSessionGroup {
    }


    /**
     * 修改届数时的校验组
     */
    public interface UpdateSessionGroup {
    }

    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @NotNull(message = "届数id不能为空", groups = UpdateSessionGroup.class)
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 分支机构id，总会为0
     */
    @Column(name = "`branch_id`")
    @NotNull(message = "branchId不能为空", groups = AddSessionGroup.class)
    private Integer branchId;
    @Column(name = "`session_num`")
    private Integer sessionNum;
    @Column(name = "`start_time`")
    @NotNull(message = "届的开始时间不能为空", groups = {AddSessionGroup.class, UpdateSessionGroup.class})
    private Date startTime;
    @Column(name = "`end_time`")
    @NotNull(message = "届的结束时间不能为空", groups = {AddSessionGroup.class, UpdateSessionGroup.class})
    private Date endTime;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    /**
     * 是否当前届（服务端按 current_session_id 回填，供前端展示/换届下拉判断）
     */
    @Transient
    private Boolean current;
    private static final long serialVersionUID = 1L;

    public String getStatus() {
        return endTime.after(new Date()) ? "正常" : "到期";
    }

    public XhyOrgSession() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 分支机构id，总会为0
     */
    public Integer getBranchId() {
        return this.branchId;
    }

    public Integer getSessionNum() {
        return this.sessionNum;
    }

    public Date getStartTime() {
        return this.startTime;
    }

    public Date getEndTime() {
        return this.endTime;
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

    /**
     * 是否当前届（服务端按 current_session_id 回填，供前端展示/换届下拉判断）
     */
    public Boolean getCurrent() {
        return this.current;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 分支机构id，总会为0
     */
    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    public void setSessionNum(final Integer sessionNum) {
        this.sessionNum = sessionNum;
    }

    public void setStartTime(final Date startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(final Date endTime) {
        this.endTime = endTime;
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

    /**
     * 是否当前届（服务端按 current_session_id 回填，供前端展示/换届下拉判断）
     */
    public void setCurrent(final Boolean current) {
        this.current = current;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyOrgSession)) return false;
        final XhyOrgSession other = (XhyOrgSession) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$sessionNum = this.getSessionNum();
        final Object other$sessionNum = other.getSessionNum();
        if (this$sessionNum == null ? other$sessionNum != null : !this$sessionNum.equals(other$sessionNum)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$current = this.getCurrent();
        final Object other$current = other.getCurrent();
        if (this$current == null ? other$current != null : !this$current.equals(other$current)) return false;
        final Object this$startTime = this.getStartTime();
        final Object other$startTime = other.getStartTime();
        if (this$startTime == null ? other$startTime != null : !this$startTime.equals(other$startTime)) return false;
        final Object this$endTime = this.getEndTime();
        final Object other$endTime = other.getEndTime();
        if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyOrgSession;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $sessionNum = this.getSessionNum();
        result = result * PRIME + ($sessionNum == null ? 43 : $sessionNum.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $current = this.getCurrent();
        result = result * PRIME + ($current == null ? 43 : $current.hashCode());
        final Object $startTime = this.getStartTime();
        result = result * PRIME + ($startTime == null ? 43 : $startTime.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyOrgSession(id=" + this.getId() + ", shId=" + this.getShId() + ", branchId=" + this.getBranchId() + ", sessionNum=" + this.getSessionNum() + ", startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", current=" + this.getCurrent() + ")";
    }
}
