package com.shy.common.bo;

import java.util.List;

/**
 * 报名场景联动用户 BO —— 报名数据变化时，随 {@code SignUpSceneEvent} 携带给各场景域，
 * 承载报名流程中的 transient 字段（议程/标签选择），避免场景域反查报名用户读不到这些数据。
 */
public class SignUpSceneUserBo {
    /**
     * 报名用户 ID
     */
    private Long signUserId;
    /**
     * 报名用户对应的 userId（考试场景删考试记录用）
     */
    private Long userId;
    /**
     * 报名配置 ID（xhy_sign_up_info.id，活动域加议程时查 signUpInfo 用）
     */
    private Long suId;
    /**
     * 商会 ID
     */
    private Integer shId;
    /**
     * 报名时选择的议程 ID 列表（activity 场景）
     */
    private List<Long> agendaIds;
    /**
     * 报名时选择的标签 ID 列表（activity 场景）
     */
    private List<Long> tagIds;

    public SignUpSceneUserBo() {
    }

    /**
     * 报名用户 ID
     */
    public Long getSignUserId() {
        return this.signUserId;
    }

    /**
     * 报名用户对应的 userId（考试场景删考试记录用）
     */
    public Long getUserId() {
        return this.userId;
    }

    /**
     * 报名配置 ID（xhy_sign_up_info.id，活动域加议程时查 signUpInfo 用）
     */
    public Long getSuId() {
        return this.suId;
    }

    /**
     * 商会 ID
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 报名时选择的议程 ID 列表（activity 场景）
     */
    public List<Long> getAgendaIds() {
        return this.agendaIds;
    }

    /**
     * 报名时选择的标签 ID 列表（activity 场景）
     */
    public List<Long> getTagIds() {
        return this.tagIds;
    }

    /**
     * 报名用户 ID
     */
    public void setSignUserId(final Long signUserId) {
        this.signUserId = signUserId;
    }

    /**
     * 报名用户对应的 userId（考试场景删考试记录用）
     */
    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    /**
     * 报名配置 ID（xhy_sign_up_info.id，活动域加议程时查 signUpInfo 用）
     */
    public void setSuId(final Long suId) {
        this.suId = suId;
    }

    /**
     * 商会 ID
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 报名时选择的议程 ID 列表（activity 场景）
     */
    public void setAgendaIds(final List<Long> agendaIds) {
        this.agendaIds = agendaIds;
    }

    /**
     * 报名时选择的标签 ID 列表（activity 场景）
     */
    public void setTagIds(final List<Long> tagIds) {
        this.tagIds = tagIds;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SignUpSceneUserBo)) return false;
        final SignUpSceneUserBo other = (SignUpSceneUserBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$signUserId = this.getSignUserId();
        final Object other$signUserId = other.getSignUserId();
        if (this$signUserId == null ? other$signUserId != null : !this$signUserId.equals(other$signUserId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$suId = this.getSuId();
        final Object other$suId = other.getSuId();
        if (this$suId == null ? other$suId != null : !this$suId.equals(other$suId)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$agendaIds = this.getAgendaIds();
        final Object other$agendaIds = other.getAgendaIds();
        if (this$agendaIds == null ? other$agendaIds != null : !this$agendaIds.equals(other$agendaIds)) return false;
        final Object this$tagIds = this.getTagIds();
        final Object other$tagIds = other.getTagIds();
        if (this$tagIds == null ? other$tagIds != null : !this$tagIds.equals(other$tagIds)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SignUpSceneUserBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $signUserId = this.getSignUserId();
        result = result * PRIME + ($signUserId == null ? 43 : $signUserId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $suId = this.getSuId();
        result = result * PRIME + ($suId == null ? 43 : $suId.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $agendaIds = this.getAgendaIds();
        result = result * PRIME + ($agendaIds == null ? 43 : $agendaIds.hashCode());
        final Object $tagIds = this.getTagIds();
        result = result * PRIME + ($tagIds == null ? 43 : $tagIds.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SignUpSceneUserBo(signUserId=" + this.getSignUserId() + ", userId=" + this.getUserId() + ", suId=" + this.getSuId() + ", shId=" + this.getShId() + ", agendaIds=" + this.getAgendaIds() + ", tagIds=" + this.getTagIds() + ")";
    }
}
