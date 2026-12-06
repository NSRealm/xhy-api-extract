package com.shy.db.vo;

import java.util.Date;

/**
 * 超管 AI 智能体列表 VO（xhy_ai_agent_config 联表商会名）
 */
public class AiAgentListVo {
    /**
     * 商会ID
     */
    private Integer shId;
    /**
     * 商会名称
     */
    private String chamberName;
    /**
     * 智能体名字（未配置为空）
     */
    private String agentName;
    /**
     * 智能体头像（未配置为空）
     */
    private String avatar;
    /**
     * 是否上线
     */
    private Boolean online;
    /**
     * 配置创建时间
     */
    private Date createTime;
    /**
     * 配置更新时间
     */
    private Date updateTime;

    public AiAgentListVo() {
    }

    /**
     * 商会ID
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 商会名称
     */
    public String getChamberName() {
        return this.chamberName;
    }

    /**
     * 智能体名字（未配置为空）
     */
    public String getAgentName() {
        return this.agentName;
    }

    /**
     * 智能体头像（未配置为空）
     */
    public String getAvatar() {
        return this.avatar;
    }

    /**
     * 是否上线
     */
    public Boolean getOnline() {
        return this.online;
    }

    /**
     * 配置创建时间
     */
    public Date getCreateTime() {
        return this.createTime;
    }

    /**
     * 配置更新时间
     */
    public Date getUpdateTime() {
        return this.updateTime;
    }

    /**
     * 商会ID
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 商会名称
     */
    public void setChamberName(final String chamberName) {
        this.chamberName = chamberName;
    }

    /**
     * 智能体名字（未配置为空）
     */
    public void setAgentName(final String agentName) {
        this.agentName = agentName;
    }

    /**
     * 智能体头像（未配置为空）
     */
    public void setAvatar(final String avatar) {
        this.avatar = avatar;
    }

    /**
     * 是否上线
     */
    public void setOnline(final Boolean online) {
        this.online = online;
    }

    /**
     * 配置创建时间
     */
    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    /**
     * 配置更新时间
     */
    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof AiAgentListVo)) return false;
        final AiAgentListVo other = (AiAgentListVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$online = this.getOnline();
        final Object other$online = other.getOnline();
        if (this$online == null ? other$online != null : !this$online.equals(other$online)) return false;
        final Object this$chamberName = this.getChamberName();
        final Object other$chamberName = other.getChamberName();
        if (this$chamberName == null ? other$chamberName != null : !this$chamberName.equals(other$chamberName)) return false;
        final Object this$agentName = this.getAgentName();
        final Object other$agentName = other.getAgentName();
        if (this$agentName == null ? other$agentName != null : !this$agentName.equals(other$agentName)) return false;
        final Object this$avatar = this.getAvatar();
        final Object other$avatar = other.getAvatar();
        if (this$avatar == null ? other$avatar != null : !this$avatar.equals(other$avatar)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof AiAgentListVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $online = this.getOnline();
        result = result * PRIME + ($online == null ? 43 : $online.hashCode());
        final Object $chamberName = this.getChamberName();
        result = result * PRIME + ($chamberName == null ? 43 : $chamberName.hashCode());
        final Object $agentName = this.getAgentName();
        result = result * PRIME + ($agentName == null ? 43 : $agentName.hashCode());
        final Object $avatar = this.getAvatar();
        result = result * PRIME + ($avatar == null ? 43 : $avatar.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "AiAgentListVo(shId=" + this.getShId() + ", chamberName=" + this.getChamberName() + ", agentName=" + this.getAgentName() + ", avatar=" + this.getAvatar() + ", online=" + this.getOnline() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ")";
    }
}
