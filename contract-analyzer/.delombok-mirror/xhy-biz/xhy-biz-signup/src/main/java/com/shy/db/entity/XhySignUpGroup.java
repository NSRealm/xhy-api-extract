package com.shy.db.entity;

import com.shy.common.dto.TenantShIdBody;
import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`xhy_sign_up_group`")
public class XhySignUpGroup implements Serializable, TenantShIdBody {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "`sh_id`")
    @NotNull(message = "shId不能为空！")
    private Integer shId;
    /**
     * 报名事项id
     */
    @Column(name = "`su_id`")
    @NotNull(message = "suId不能为空！")
    private Long suId;
    /**
     * 分组名
     */
    @Column(name = "`group_name`")
    @NotBlank(message = "组别名称不能为空！")
    private String groupName;
    /**
     * 组性别 0未知 1男 2女
     */
    @Column(name = "`gender`")
    @NotNull(message = "组别性别不能为空！")
    private String gender;
    /**
     * 组别最小年龄 兼容小程序4.6后可删除
     */
    @Column(name = "`age_min`")
    private Byte ageMin;
    /**
     * 组别最大年龄 兼容小程序4.6后可删除
     */
    @Column(name = "`age_max`")
    private Byte ageMax;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    /**
     * 起始出生日期
     */
    @Column(name = "`start_birthday`")
    private Date startBirthday;
    /**
     * 结束出生日期
     */
    @Column(name = "`end_birthday`")
    private Date endBirthday;
    private static final long serialVersionUID = 1L;

    public XhySignUpGroup() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 报名事项id
     */
    public Long getSuId() {
        return this.suId;
    }

    /**
     * 分组名
     */
    public String getGroupName() {
        return this.groupName;
    }

    /**
     * 组性别 0未知 1男 2女
     */
    public String getGender() {
        return this.gender;
    }

    /**
     * 组别最小年龄 兼容小程序4.6后可删除
     */
    public Byte getAgeMin() {
        return this.ageMin;
    }

    /**
     * 组别最大年龄 兼容小程序4.6后可删除
     */
    public Byte getAgeMax() {
        return this.ageMax;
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
     * 起始出生日期
     */
    public Date getStartBirthday() {
        return this.startBirthday;
    }

    /**
     * 结束出生日期
     */
    public Date getEndBirthday() {
        return this.endBirthday;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 报名事项id
     */
    public void setSuId(final Long suId) {
        this.suId = suId;
    }

    /**
     * 分组名
     */
    public void setGroupName(final String groupName) {
        this.groupName = groupName;
    }

    /**
     * 组性别 0未知 1男 2女
     */
    public void setGender(final String gender) {
        this.gender = gender;
    }

    /**
     * 组别最小年龄 兼容小程序4.6后可删除
     */
    public void setAgeMin(final Byte ageMin) {
        this.ageMin = ageMin;
    }

    /**
     * 组别最大年龄 兼容小程序4.6后可删除
     */
    public void setAgeMax(final Byte ageMax) {
        this.ageMax = ageMax;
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
     * 起始出生日期
     */
    public void setStartBirthday(final Date startBirthday) {
        this.startBirthday = startBirthday;
    }

    /**
     * 结束出生日期
     */
    public void setEndBirthday(final Date endBirthday) {
        this.endBirthday = endBirthday;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhySignUpGroup)) return false;
        final XhySignUpGroup other = (XhySignUpGroup) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$suId = this.getSuId();
        final Object other$suId = other.getSuId();
        if (this$suId == null ? other$suId != null : !this$suId.equals(other$suId)) return false;
        final Object this$ageMin = this.getAgeMin();
        final Object other$ageMin = other.getAgeMin();
        if (this$ageMin == null ? other$ageMin != null : !this$ageMin.equals(other$ageMin)) return false;
        final Object this$ageMax = this.getAgeMax();
        final Object other$ageMax = other.getAgeMax();
        if (this$ageMax == null ? other$ageMax != null : !this$ageMax.equals(other$ageMax)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$groupName = this.getGroupName();
        final Object other$groupName = other.getGroupName();
        if (this$groupName == null ? other$groupName != null : !this$groupName.equals(other$groupName)) return false;
        final Object this$gender = this.getGender();
        final Object other$gender = other.getGender();
        if (this$gender == null ? other$gender != null : !this$gender.equals(other$gender)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$startBirthday = this.getStartBirthday();
        final Object other$startBirthday = other.getStartBirthday();
        if (this$startBirthday == null ? other$startBirthday != null : !this$startBirthday.equals(other$startBirthday)) return false;
        final Object this$endBirthday = this.getEndBirthday();
        final Object other$endBirthday = other.getEndBirthday();
        if (this$endBirthday == null ? other$endBirthday != null : !this$endBirthday.equals(other$endBirthday)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhySignUpGroup;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $suId = this.getSuId();
        result = result * PRIME + ($suId == null ? 43 : $suId.hashCode());
        final Object $ageMin = this.getAgeMin();
        result = result * PRIME + ($ageMin == null ? 43 : $ageMin.hashCode());
        final Object $ageMax = this.getAgeMax();
        result = result * PRIME + ($ageMax == null ? 43 : $ageMax.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $groupName = this.getGroupName();
        result = result * PRIME + ($groupName == null ? 43 : $groupName.hashCode());
        final Object $gender = this.getGender();
        result = result * PRIME + ($gender == null ? 43 : $gender.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $startBirthday = this.getStartBirthday();
        result = result * PRIME + ($startBirthday == null ? 43 : $startBirthday.hashCode());
        final Object $endBirthday = this.getEndBirthday();
        result = result * PRIME + ($endBirthday == null ? 43 : $endBirthday.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhySignUpGroup(id=" + this.getId() + ", shId=" + this.getShId() + ", suId=" + this.getSuId() + ", groupName=" + this.getGroupName() + ", gender=" + this.getGender() + ", ageMin=" + this.getAgeMin() + ", ageMax=" + this.getAgeMax() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", startBirthday=" + this.getStartBirthday() + ", endBirthday=" + this.getEndBirthday() + ")";
    }
}
