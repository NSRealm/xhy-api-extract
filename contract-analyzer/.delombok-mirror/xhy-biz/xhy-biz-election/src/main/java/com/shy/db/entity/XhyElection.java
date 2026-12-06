package com.shy.db.entity;

import com.shy.common.dto.TenantShIdBody;
import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`xhy_election`")
public class XhyElection implements Serializable, TenantShIdBody {
    private static final long serialVersionUID = 1L;
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 选举主题
     */
    @Column(name = "`title`")
    private String title;
    /**
     * 开始时间
     */
    @Column(name = "`start_time`")
    private Date startTime;
    /**
     * 结束时间
     */
    @Column(name = "`end_time`")
    private Date endTime;
    /**
     * 是否开启手签
     */
    @Column(name = "`hand_signed`")
    private Boolean handSigned;
    /**
     * 选举二维码
     */
    @Column(name = "`qr_code`")
    private String qrCode;
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    /**
     * 是否限制人员参与
     */
    @Column(name = "`is_limit_user`")
    private Boolean isLimitUser;
    @Column(name = "`source_biz_type`")
    private String sourceBizType;
    @Column(name = "`source_biz_id`")
    private Long sourceBizId;

    public XhyElection() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 选举主题
     */
    public String getTitle() {
        return this.title;
    }

    /**
     * 开始时间
     */
    public Date getStartTime() {
        return this.startTime;
    }

    /**
     * 结束时间
     */
    public Date getEndTime() {
        return this.endTime;
    }

    /**
     * 是否开启手签
     */
    public Boolean getHandSigned() {
        return this.handSigned;
    }

    /**
     * 选举二维码
     */
    public String getQrCode() {
        return this.qrCode;
    }

    public Boolean getDeleted() {
        return this.deleted;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    /**
     * 是否限制人员参与
     */
    public Boolean getIsLimitUser() {
        return this.isLimitUser;
    }

    public String getSourceBizType() {
        return this.sourceBizType;
    }

    public Long getSourceBizId() {
        return this.sourceBizId;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 选举主题
     */
    public void setTitle(final String title) {
        this.title = title;
    }

    /**
     * 开始时间
     */
    public void setStartTime(final Date startTime) {
        this.startTime = startTime;
    }

    /**
     * 结束时间
     */
    public void setEndTime(final Date endTime) {
        this.endTime = endTime;
    }

    /**
     * 是否开启手签
     */
    public void setHandSigned(final Boolean handSigned) {
        this.handSigned = handSigned;
    }

    /**
     * 选举二维码
     */
    public void setQrCode(final String qrCode) {
        this.qrCode = qrCode;
    }

    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 是否限制人员参与
     */
    public void setIsLimitUser(final Boolean isLimitUser) {
        this.isLimitUser = isLimitUser;
    }

    public void setSourceBizType(final String sourceBizType) {
        this.sourceBizType = sourceBizType;
    }

    public void setSourceBizId(final Long sourceBizId) {
        this.sourceBizId = sourceBizId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyElection)) return false;
        final XhyElection other = (XhyElection) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$handSigned = this.getHandSigned();
        final Object other$handSigned = other.getHandSigned();
        if (this$handSigned == null ? other$handSigned != null : !this$handSigned.equals(other$handSigned)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$isLimitUser = this.getIsLimitUser();
        final Object other$isLimitUser = other.getIsLimitUser();
        if (this$isLimitUser == null ? other$isLimitUser != null : !this$isLimitUser.equals(other$isLimitUser)) return false;
        final Object this$sourceBizId = this.getSourceBizId();
        final Object other$sourceBizId = other.getSourceBizId();
        if (this$sourceBizId == null ? other$sourceBizId != null : !this$sourceBizId.equals(other$sourceBizId)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$startTime = this.getStartTime();
        final Object other$startTime = other.getStartTime();
        if (this$startTime == null ? other$startTime != null : !this$startTime.equals(other$startTime)) return false;
        final Object this$endTime = this.getEndTime();
        final Object other$endTime = other.getEndTime();
        if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
        final Object this$qrCode = this.getQrCode();
        final Object other$qrCode = other.getQrCode();
        if (this$qrCode == null ? other$qrCode != null : !this$qrCode.equals(other$qrCode)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$sourceBizType = this.getSourceBizType();
        final Object other$sourceBizType = other.getSourceBizType();
        if (this$sourceBizType == null ? other$sourceBizType != null : !this$sourceBizType.equals(other$sourceBizType)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyElection;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $handSigned = this.getHandSigned();
        result = result * PRIME + ($handSigned == null ? 43 : $handSigned.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $isLimitUser = this.getIsLimitUser();
        result = result * PRIME + ($isLimitUser == null ? 43 : $isLimitUser.hashCode());
        final Object $sourceBizId = this.getSourceBizId();
        result = result * PRIME + ($sourceBizId == null ? 43 : $sourceBizId.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $startTime = this.getStartTime();
        result = result * PRIME + ($startTime == null ? 43 : $startTime.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        final Object $qrCode = this.getQrCode();
        result = result * PRIME + ($qrCode == null ? 43 : $qrCode.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $sourceBizType = this.getSourceBizType();
        result = result * PRIME + ($sourceBizType == null ? 43 : $sourceBizType.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyElection(id=" + this.getId() + ", shId=" + this.getShId() + ", title=" + this.getTitle() + ", startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ", handSigned=" + this.getHandSigned() + ", qrCode=" + this.getQrCode() + ", deleted=" + this.getDeleted() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", isLimitUser=" + this.getIsLimitUser() + ", sourceBizType=" + this.getSourceBizType() + ", sourceBizId=" + this.getSourceBizId() + ")";
    }
}
