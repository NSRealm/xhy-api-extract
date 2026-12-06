package com.shy.db.entity;

import com.shy.common.dto.TenantShIdBody;
import com.shy.common.util.Valid;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`xhy_company_party`")
public class XhyCompanyParty implements Serializable, TenantShIdBody {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 党支部名称
     */
    @NotNull(groups = Valid.Create.class, message = "党支部名称不能为空!")
    @Column(name = "`party_name`")
    private String partyName;
    /**
     * 党支部书记
     */
    @Column(name = "`party_user_id`")
    private Long partyUserId;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    private static final long serialVersionUID = 1L;

    public XhyCompanyParty() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 党支部名称
     */
    public String getPartyName() {
        return this.partyName;
    }

    /**
     * 党支部书记
     */
    public Long getPartyUserId() {
        return this.partyUserId;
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
     * 党支部名称
     */
    public void setPartyName(final String partyName) {
        this.partyName = partyName;
    }

    /**
     * 党支部书记
     */
    public void setPartyUserId(final Long partyUserId) {
        this.partyUserId = partyUserId;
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
        if (!(o instanceof XhyCompanyParty)) return false;
        final XhyCompanyParty other = (XhyCompanyParty) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$partyUserId = this.getPartyUserId();
        final Object other$partyUserId = other.getPartyUserId();
        if (this$partyUserId == null ? other$partyUserId != null : !this$partyUserId.equals(other$partyUserId)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$partyName = this.getPartyName();
        final Object other$partyName = other.getPartyName();
        if (this$partyName == null ? other$partyName != null : !this$partyName.equals(other$partyName)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyCompanyParty;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $partyUserId = this.getPartyUserId();
        result = result * PRIME + ($partyUserId == null ? 43 : $partyUserId.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $partyName = this.getPartyName();
        result = result * PRIME + ($partyName == null ? 43 : $partyName.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyCompanyParty(id=" + this.getId() + ", shId=" + this.getShId() + ", partyName=" + this.getPartyName() + ", partyUserId=" + this.getPartyUserId() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
