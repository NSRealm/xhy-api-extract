package com.shy.db.entity;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`xhy_sign_up_request`")
public class XhySignUpRequest implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    /**
     * 协会id
     */
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 报名信息表id
     */
    @Column(name = "`su_id`")
    private Long suId;
    /**
     * 报名人员id
     */
    @Column(name = "`user_id`")
    private Long userId;
    /**
     * 分享人id
     */
    @Column(name = "`share_user`")
    private Long shareUser;
    /**
     * 报名会员id -1为秘书处代报名
     */
    @Column(name = "`member_id`")
    private Long memberId;
    /**
     * 企业码id
     */
    @Column(name = "`code_id`")
    private Long codeId;
    @Column(name = "`py_id`")
    private Integer pyId;
    /**
     * 现场扫码来源：1-扫现场签到码提交，0/null-其它（线上报名、企业码、单位预报名、后台代报名）。
     * 财务确认对公到账时按它决定要不要自动签到（只有现场扫码单才签）。
     */
    @Column(name = "`is_live`")
    private Boolean isLive;
    /**
     * 报名人数
     */
    @Column(name = "`buy_num`")
    private Integer buyNum;
    /**
     * 审核状态 -2 已取消 -1审核拒绝 0待审核 1审核通过  2 已忽略
     */
    @Column(name = "`audit_status`")
    private Integer auditStatus;
    /**
     * 取消状态 0待审核 1已取消 -1拒绝取消 -2 初始化状态
     */
    @Column(name = "`cancel_status`")
    private Integer cancelStatus;
    /**
     * 是否显示，如果要报名需要支付，提交订单后，报名请求才显示
     */
    @Column(name = "`on_show`")
    private Boolean onShow;
    /**
     * 备注
     */
    @Column(name = "`note`")
    private String note;
    /**
     * 审核时间
     */
    @Column(name = "`audit_time`")
    private Date auditTime;
    /**
     * 审核人用户 id
     */
    @Column(name = "`audit_user_id`")
    private Long auditUserId;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    /**
     * 逻辑删除
     */
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Transient
    private XhySignUpCode code;
    @Transient
    private Boolean nextToPay;
    private static final long serialVersionUID = 1L;

    public XhySignUpRequest() {
    }

    public Long getId() {
        return this.id;
    }

    /**
     * 协会id
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 报名信息表id
     */
    public Long getSuId() {
        return this.suId;
    }

    /**
     * 报名人员id
     */
    public Long getUserId() {
        return this.userId;
    }

    /**
     * 分享人id
     */
    public Long getShareUser() {
        return this.shareUser;
    }

    /**
     * 报名会员id -1为秘书处代报名
     */
    public Long getMemberId() {
        return this.memberId;
    }

    /**
     * 企业码id
     */
    public Long getCodeId() {
        return this.codeId;
    }

    public Integer getPyId() {
        return this.pyId;
    }

    /**
     * 现场扫码来源：1-扫现场签到码提交，0/null-其它（线上报名、企业码、单位预报名、后台代报名）。
     * 财务确认对公到账时按它决定要不要自动签到（只有现场扫码单才签）。
     */
    public Boolean getIsLive() {
        return this.isLive;
    }

    /**
     * 报名人数
     */
    public Integer getBuyNum() {
        return this.buyNum;
    }

    /**
     * 审核状态 -2 已取消 -1审核拒绝 0待审核 1审核通过  2 已忽略
     */
    public Integer getAuditStatus() {
        return this.auditStatus;
    }

    /**
     * 取消状态 0待审核 1已取消 -1拒绝取消 -2 初始化状态
     */
    public Integer getCancelStatus() {
        return this.cancelStatus;
    }

    /**
     * 是否显示，如果要报名需要支付，提交订单后，报名请求才显示
     */
    public Boolean getOnShow() {
        return this.onShow;
    }

    /**
     * 备注
     */
    public String getNote() {
        return this.note;
    }

    /**
     * 审核时间
     */
    public Date getAuditTime() {
        return this.auditTime;
    }

    /**
     * 审核人用户 id
     */
    public Long getAuditUserId() {
        return this.auditUserId;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    /**
     * 逻辑删除
     */
    public Boolean getDeleted() {
        return this.deleted;
    }

    public XhySignUpCode getCode() {
        return this.code;
    }

    public Boolean getNextToPay() {
        return this.nextToPay;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 协会id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 报名信息表id
     */
    public void setSuId(final Long suId) {
        this.suId = suId;
    }

    /**
     * 报名人员id
     */
    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    /**
     * 分享人id
     */
    public void setShareUser(final Long shareUser) {
        this.shareUser = shareUser;
    }

    /**
     * 报名会员id -1为秘书处代报名
     */
    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    /**
     * 企业码id
     */
    public void setCodeId(final Long codeId) {
        this.codeId = codeId;
    }

    public void setPyId(final Integer pyId) {
        this.pyId = pyId;
    }

    /**
     * 现场扫码来源：1-扫现场签到码提交，0/null-其它（线上报名、企业码、单位预报名、后台代报名）。
     * 财务确认对公到账时按它决定要不要自动签到（只有现场扫码单才签）。
     */
    public void setIsLive(final Boolean isLive) {
        this.isLive = isLive;
    }

    /**
     * 报名人数
     */
    public void setBuyNum(final Integer buyNum) {
        this.buyNum = buyNum;
    }

    /**
     * 审核状态 -2 已取消 -1审核拒绝 0待审核 1审核通过  2 已忽略
     */
    public void setAuditStatus(final Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    /**
     * 取消状态 0待审核 1已取消 -1拒绝取消 -2 初始化状态
     */
    public void setCancelStatus(final Integer cancelStatus) {
        this.cancelStatus = cancelStatus;
    }

    /**
     * 是否显示，如果要报名需要支付，提交订单后，报名请求才显示
     */
    public void setOnShow(final Boolean onShow) {
        this.onShow = onShow;
    }

    /**
     * 备注
     */
    public void setNote(final String note) {
        this.note = note;
    }

    /**
     * 审核时间
     */
    public void setAuditTime(final Date auditTime) {
        this.auditTime = auditTime;
    }

    /**
     * 审核人用户 id
     */
    public void setAuditUserId(final Long auditUserId) {
        this.auditUserId = auditUserId;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 逻辑删除
     */
    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    public void setCode(final XhySignUpCode code) {
        this.code = code;
    }

    public void setNextToPay(final Boolean nextToPay) {
        this.nextToPay = nextToPay;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhySignUpRequest)) return false;
        final XhySignUpRequest other = (XhySignUpRequest) o;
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
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$shareUser = this.getShareUser();
        final Object other$shareUser = other.getShareUser();
        if (this$shareUser == null ? other$shareUser != null : !this$shareUser.equals(other$shareUser)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$codeId = this.getCodeId();
        final Object other$codeId = other.getCodeId();
        if (this$codeId == null ? other$codeId != null : !this$codeId.equals(other$codeId)) return false;
        final Object this$pyId = this.getPyId();
        final Object other$pyId = other.getPyId();
        if (this$pyId == null ? other$pyId != null : !this$pyId.equals(other$pyId)) return false;
        final Object this$isLive = this.getIsLive();
        final Object other$isLive = other.getIsLive();
        if (this$isLive == null ? other$isLive != null : !this$isLive.equals(other$isLive)) return false;
        final Object this$buyNum = this.getBuyNum();
        final Object other$buyNum = other.getBuyNum();
        if (this$buyNum == null ? other$buyNum != null : !this$buyNum.equals(other$buyNum)) return false;
        final Object this$auditStatus = this.getAuditStatus();
        final Object other$auditStatus = other.getAuditStatus();
        if (this$auditStatus == null ? other$auditStatus != null : !this$auditStatus.equals(other$auditStatus)) return false;
        final Object this$cancelStatus = this.getCancelStatus();
        final Object other$cancelStatus = other.getCancelStatus();
        if (this$cancelStatus == null ? other$cancelStatus != null : !this$cancelStatus.equals(other$cancelStatus)) return false;
        final Object this$onShow = this.getOnShow();
        final Object other$onShow = other.getOnShow();
        if (this$onShow == null ? other$onShow != null : !this$onShow.equals(other$onShow)) return false;
        final Object this$auditUserId = this.getAuditUserId();
        final Object other$auditUserId = other.getAuditUserId();
        if (this$auditUserId == null ? other$auditUserId != null : !this$auditUserId.equals(other$auditUserId)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$nextToPay = this.getNextToPay();
        final Object other$nextToPay = other.getNextToPay();
        if (this$nextToPay == null ? other$nextToPay != null : !this$nextToPay.equals(other$nextToPay)) return false;
        final Object this$note = this.getNote();
        final Object other$note = other.getNote();
        if (this$note == null ? other$note != null : !this$note.equals(other$note)) return false;
        final Object this$auditTime = this.getAuditTime();
        final Object other$auditTime = other.getAuditTime();
        if (this$auditTime == null ? other$auditTime != null : !this$auditTime.equals(other$auditTime)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$code = this.getCode();
        final Object other$code = other.getCode();
        if (this$code == null ? other$code != null : !this$code.equals(other$code)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhySignUpRequest;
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
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $shareUser = this.getShareUser();
        result = result * PRIME + ($shareUser == null ? 43 : $shareUser.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $codeId = this.getCodeId();
        result = result * PRIME + ($codeId == null ? 43 : $codeId.hashCode());
        final Object $pyId = this.getPyId();
        result = result * PRIME + ($pyId == null ? 43 : $pyId.hashCode());
        final Object $isLive = this.getIsLive();
        result = result * PRIME + ($isLive == null ? 43 : $isLive.hashCode());
        final Object $buyNum = this.getBuyNum();
        result = result * PRIME + ($buyNum == null ? 43 : $buyNum.hashCode());
        final Object $auditStatus = this.getAuditStatus();
        result = result * PRIME + ($auditStatus == null ? 43 : $auditStatus.hashCode());
        final Object $cancelStatus = this.getCancelStatus();
        result = result * PRIME + ($cancelStatus == null ? 43 : $cancelStatus.hashCode());
        final Object $onShow = this.getOnShow();
        result = result * PRIME + ($onShow == null ? 43 : $onShow.hashCode());
        final Object $auditUserId = this.getAuditUserId();
        result = result * PRIME + ($auditUserId == null ? 43 : $auditUserId.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $nextToPay = this.getNextToPay();
        result = result * PRIME + ($nextToPay == null ? 43 : $nextToPay.hashCode());
        final Object $note = this.getNote();
        result = result * PRIME + ($note == null ? 43 : $note.hashCode());
        final Object $auditTime = this.getAuditTime();
        result = result * PRIME + ($auditTime == null ? 43 : $auditTime.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $code = this.getCode();
        result = result * PRIME + ($code == null ? 43 : $code.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhySignUpRequest(id=" + this.getId() + ", shId=" + this.getShId() + ", suId=" + this.getSuId() + ", userId=" + this.getUserId() + ", shareUser=" + this.getShareUser() + ", memberId=" + this.getMemberId() + ", codeId=" + this.getCodeId() + ", pyId=" + this.getPyId() + ", isLive=" + this.getIsLive() + ", buyNum=" + this.getBuyNum() + ", auditStatus=" + this.getAuditStatus() + ", cancelStatus=" + this.getCancelStatus() + ", onShow=" + this.getOnShow() + ", note=" + this.getNote() + ", auditTime=" + this.getAuditTime() + ", auditUserId=" + this.getAuditUserId() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", code=" + this.getCode() + ", nextToPay=" + this.getNextToPay() + ")";
    }
}
