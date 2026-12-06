package com.shy.db.entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;

@Table(name = "`xhy_sign_up_material_receive`")
public class XhySignUpMaterialReceive implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 报名配置id
     */
    @Column(name = "`su_id`")
    private Long suId;
    /**
     * 物料id
     */
    @Column(name = "`material_id`")
    private Long materialId;
    /**
     * 报名记录id
     */
    @Column(name = "`sign_user_id`")
    private Long signUserId;
    /**
     * 类型 1 物料领取  2 票种验证  3 环节入场
     */
    @Column(name = "`type`")
    private Integer type;
    /**
     * 验票/入场结果 1 成功 0失败
     */
    @Column(name = "`result`")
    private Integer result;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    private static final long serialVersionUID = 1L;

    public XhySignUpMaterialReceive() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 报名配置id
     */
    public Long getSuId() {
        return this.suId;
    }

    /**
     * 物料id
     */
    public Long getMaterialId() {
        return this.materialId;
    }

    /**
     * 报名记录id
     */
    public Long getSignUserId() {
        return this.signUserId;
    }

    /**
     * 类型 1 物料领取  2 票种验证  3 环节入场
     */
    public Integer getType() {
        return this.type;
    }

    /**
     * 验票/入场结果 1 成功 0失败
     */
    public Integer getResult() {
        return this.result;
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
     * 报名配置id
     */
    public void setSuId(final Long suId) {
        this.suId = suId;
    }

    /**
     * 物料id
     */
    public void setMaterialId(final Long materialId) {
        this.materialId = materialId;
    }

    /**
     * 报名记录id
     */
    public void setSignUserId(final Long signUserId) {
        this.signUserId = signUserId;
    }

    /**
     * 类型 1 物料领取  2 票种验证  3 环节入场
     */
    public void setType(final Integer type) {
        this.type = type;
    }

    /**
     * 验票/入场结果 1 成功 0失败
     */
    public void setResult(final Integer result) {
        this.result = result;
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
        if (!(o instanceof XhySignUpMaterialReceive)) return false;
        final XhySignUpMaterialReceive other = (XhySignUpMaterialReceive) o;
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
        final Object this$materialId = this.getMaterialId();
        final Object other$materialId = other.getMaterialId();
        if (this$materialId == null ? other$materialId != null : !this$materialId.equals(other$materialId)) return false;
        final Object this$signUserId = this.getSignUserId();
        final Object other$signUserId = other.getSignUserId();
        if (this$signUserId == null ? other$signUserId != null : !this$signUserId.equals(other$signUserId)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$result = this.getResult();
        final Object other$result = other.getResult();
        if (this$result == null ? other$result != null : !this$result.equals(other$result)) return false;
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
        return other instanceof XhySignUpMaterialReceive;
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
        final Object $materialId = this.getMaterialId();
        result = result * PRIME + ($materialId == null ? 43 : $materialId.hashCode());
        final Object $signUserId = this.getSignUserId();
        result = result * PRIME + ($signUserId == null ? 43 : $signUserId.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $result = this.getResult();
        result = result * PRIME + ($result == null ? 43 : $result.hashCode());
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
        return "XhySignUpMaterialReceive(id=" + this.getId() + ", shId=" + this.getShId() + ", suId=" + this.getSuId() + ", materialId=" + this.getMaterialId() + ", signUserId=" + this.getSignUserId() + ", type=" + this.getType() + ", result=" + this.getResult() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
