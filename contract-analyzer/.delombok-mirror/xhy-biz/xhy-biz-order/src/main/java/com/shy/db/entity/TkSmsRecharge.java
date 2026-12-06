package com.shy.db.entity;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`zp_sms_recharge`")
public class TkSmsRecharge implements Serializable {
    /**
     * 主键
     */
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    /**
     * 商会id
     */
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 金额
     */
    @Column(name = "`money`")
    private Integer money;
    /**
     * 短信条数
     */
    @Column(name = "`number`")
    private Integer number;
    /**
     * 是否软删除1表示删除
     */
    @Column(name = "`deleted`")
    private Integer deleted;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`create_user`")
    private String createUser;
    /**
     * 操作人
     */
    @Column(name = "`update_user`")
    private String updateUser;
    /**
     * 操作人联系方式
     */
    @Column(name = "`updater_contact`")
    private String updaterContact;
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    public Integer getId() {
        return this.id;
    }

    /**
     * 商会id
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 金额
     */
    public Integer getMoney() {
        return this.money;
    }

    /**
     * 短信条数
     */
    public Integer getNumber() {
        return this.number;
    }

    /**
     * 是否软删除1表示删除
     */
    public Integer getDeleted() {
        return this.deleted;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public String getCreateUser() {
        return this.createUser;
    }

    /**
     * 操作人
     */
    public String getUpdateUser() {
        return this.updateUser;
    }

    /**
     * 操作人联系方式
     */
    public String getUpdaterContact() {
        return this.updaterContact;
    }

    /**
     * 主键
     */
    public void setId(final Integer id) {
        this.id = id;
    }

    /**
     * 商会id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 金额
     */
    public void setMoney(final Integer money) {
        this.money = money;
    }

    /**
     * 短信条数
     */
    public void setNumber(final Integer number) {
        this.number = number;
    }

    /**
     * 是否软删除1表示删除
     */
    public void setDeleted(final Integer deleted) {
        this.deleted = deleted;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setCreateUser(final String createUser) {
        this.createUser = createUser;
    }

    /**
     * 操作人
     */
    public void setUpdateUser(final String updateUser) {
        this.updateUser = updateUser;
    }

    /**
     * 操作人联系方式
     */
    public void setUpdaterContact(final String updaterContact) {
        this.updaterContact = updaterContact;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof TkSmsRecharge)) return false;
        final TkSmsRecharge other = (TkSmsRecharge) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$money = this.getMoney();
        final Object other$money = other.getMoney();
        if (this$money == null ? other$money != null : !this$money.equals(other$money)) return false;
        final Object this$number = this.getNumber();
        final Object other$number = other.getNumber();
        if (this$number == null ? other$number != null : !this$number.equals(other$number)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$createUser = this.getCreateUser();
        final Object other$createUser = other.getCreateUser();
        if (this$createUser == null ? other$createUser != null : !this$createUser.equals(other$createUser)) return false;
        final Object this$updateUser = this.getUpdateUser();
        final Object other$updateUser = other.getUpdateUser();
        if (this$updateUser == null ? other$updateUser != null : !this$updateUser.equals(other$updateUser)) return false;
        final Object this$updaterContact = this.getUpdaterContact();
        final Object other$updaterContact = other.getUpdaterContact();
        if (this$updaterContact == null ? other$updaterContact != null : !this$updaterContact.equals(other$updaterContact)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof TkSmsRecharge;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $money = this.getMoney();
        result = result * PRIME + ($money == null ? 43 : $money.hashCode());
        final Object $number = this.getNumber();
        result = result * PRIME + ($number == null ? 43 : $number.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $createUser = this.getCreateUser();
        result = result * PRIME + ($createUser == null ? 43 : $createUser.hashCode());
        final Object $updateUser = this.getUpdateUser();
        result = result * PRIME + ($updateUser == null ? 43 : $updateUser.hashCode());
        final Object $updaterContact = this.getUpdaterContact();
        result = result * PRIME + ($updaterContact == null ? 43 : $updaterContact.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "TkSmsRecharge(id=" + this.getId() + ", shId=" + this.getShId() + ", money=" + this.getMoney() + ", number=" + this.getNumber() + ", deleted=" + this.getDeleted() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", createUser=" + this.getCreateUser() + ", updateUser=" + this.getUpdateUser() + ", updaterContact=" + this.getUpdaterContact() + ")";
    }

    public TkSmsRecharge() {
    }
}
