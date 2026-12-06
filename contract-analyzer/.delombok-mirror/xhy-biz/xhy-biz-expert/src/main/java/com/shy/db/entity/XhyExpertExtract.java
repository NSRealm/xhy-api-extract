package com.shy.db.entity;

import com.shy.common.util.Valid;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`xhy_expert_extract`")
public class XhyExpertExtract implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @NotNull(groups = Valid.Create.class, message = "shId不能为空")
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 抽签事项
     */
    @NotNull(groups = Valid.Create.class, message = "抽签事项不能为空")
    @Column(name = "`title`")
    private String title;
    /**
     * 抽取数量
     */
    @NotNull(groups = Valid.Create.class, message = "抽取数量不能为空")
    @Column(name = "`select_num`")
    private Integer selectNum;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    /**
     * 同意数量
     */
    @Transient
    private Integer passNum = 0;
    private static final long serialVersionUID = 1L;

    public XhyExpertExtract() {
    }

    public Integer getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 抽签事项
     */
    public String getTitle() {
        return this.title;
    }

    /**
     * 抽取数量
     */
    public Integer getSelectNum() {
        return this.selectNum;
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
     * 同意数量
     */
    public Integer getPassNum() {
        return this.passNum;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 抽签事项
     */
    public void setTitle(final String title) {
        this.title = title;
    }

    /**
     * 抽取数量
     */
    public void setSelectNum(final Integer selectNum) {
        this.selectNum = selectNum;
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
     * 同意数量
     */
    public void setPassNum(final Integer passNum) {
        this.passNum = passNum;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyExpertExtract)) return false;
        final XhyExpertExtract other = (XhyExpertExtract) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$selectNum = this.getSelectNum();
        final Object other$selectNum = other.getSelectNum();
        if (this$selectNum == null ? other$selectNum != null : !this$selectNum.equals(other$selectNum)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$passNum = this.getPassNum();
        final Object other$passNum = other.getPassNum();
        if (this$passNum == null ? other$passNum != null : !this$passNum.equals(other$passNum)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyExpertExtract;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $selectNum = this.getSelectNum();
        result = result * PRIME + ($selectNum == null ? 43 : $selectNum.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $passNum = this.getPassNum();
        result = result * PRIME + ($passNum == null ? 43 : $passNum.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyExpertExtract(id=" + this.getId() + ", shId=" + this.getShId() + ", title=" + this.getTitle() + ", selectNum=" + this.getSelectNum() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", passNum=" + this.getPassNum() + ")";
    }
}
