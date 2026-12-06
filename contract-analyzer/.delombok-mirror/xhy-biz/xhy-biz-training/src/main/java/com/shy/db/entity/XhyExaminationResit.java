package com.shy.db.entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;

@Table(name = "`xhy_examination_resit`")
public class XhyExaminationResit implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 报名记录id
     */
    @Column(name = "`sign_user_id`")
    private Long signUserId;
    /**
     * 支付订单id
     */
    @Column(name = "`pay_id`")
    private Integer payId;
    /**
     * 购买补考次数
     */
    @Column(name = "`resit_times`")
    private Integer resitTimes;
    /**
     * 购买是否生效，用于支付回调后修改状态
     */
    @Column(name = "`effective`")
    private Boolean effective;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    private static final long serialVersionUID = 1L;

    public XhyExaminationResit() {
    }

    public Integer getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 报名记录id
     */
    public Long getSignUserId() {
        return this.signUserId;
    }

    /**
     * 支付订单id
     */
    public Integer getPayId() {
        return this.payId;
    }

    /**
     * 购买补考次数
     */
    public Integer getResitTimes() {
        return this.resitTimes;
    }

    /**
     * 购买是否生效，用于支付回调后修改状态
     */
    public Boolean getEffective() {
        return this.effective;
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
     * 报名记录id
     */
    public void setSignUserId(final Long signUserId) {
        this.signUserId = signUserId;
    }

    /**
     * 支付订单id
     */
    public void setPayId(final Integer payId) {
        this.payId = payId;
    }

    /**
     * 购买补考次数
     */
    public void setResitTimes(final Integer resitTimes) {
        this.resitTimes = resitTimes;
    }

    /**
     * 购买是否生效，用于支付回调后修改状态
     */
    public void setEffective(final Boolean effective) {
        this.effective = effective;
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
        if (!(o instanceof XhyExaminationResit)) return false;
        final XhyExaminationResit other = (XhyExaminationResit) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$signUserId = this.getSignUserId();
        final Object other$signUserId = other.getSignUserId();
        if (this$signUserId == null ? other$signUserId != null : !this$signUserId.equals(other$signUserId)) return false;
        final Object this$payId = this.getPayId();
        final Object other$payId = other.getPayId();
        if (this$payId == null ? other$payId != null : !this$payId.equals(other$payId)) return false;
        final Object this$resitTimes = this.getResitTimes();
        final Object other$resitTimes = other.getResitTimes();
        if (this$resitTimes == null ? other$resitTimes != null : !this$resitTimes.equals(other$resitTimes)) return false;
        final Object this$effective = this.getEffective();
        final Object other$effective = other.getEffective();
        if (this$effective == null ? other$effective != null : !this$effective.equals(other$effective)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyExaminationResit;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $signUserId = this.getSignUserId();
        result = result * PRIME + ($signUserId == null ? 43 : $signUserId.hashCode());
        final Object $payId = this.getPayId();
        result = result * PRIME + ($payId == null ? 43 : $payId.hashCode());
        final Object $resitTimes = this.getResitTimes();
        result = result * PRIME + ($resitTimes == null ? 43 : $resitTimes.hashCode());
        final Object $effective = this.getEffective();
        result = result * PRIME + ($effective == null ? 43 : $effective.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyExaminationResit(id=" + this.getId() + ", shId=" + this.getShId() + ", signUserId=" + this.getSignUserId() + ", payId=" + this.getPayId() + ", resitTimes=" + this.getResitTimes() + ", effective=" + this.getEffective() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
