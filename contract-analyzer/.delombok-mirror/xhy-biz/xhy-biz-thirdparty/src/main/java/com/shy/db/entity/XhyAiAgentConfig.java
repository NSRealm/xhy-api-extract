package com.shy.db.entity;

import javax.persistence.Column;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;
import java.util.Date;

/**
 * AI 智能体租户配置（xhy_ai_agent_config）：每商会一条，仅维护展示三件套与上下线。
 * 模型 API Key 与系统提示词由平台统一维护（token 消耗按 ai_chat_record.sh_id 记账，不再按租户配 key）。
 */
@Table(name = "`xhy_ai_agent_config`")
public class XhyAiAgentConfig implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    /**
     * 商会ID（唯一，每商会一条配置）
     */
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 智能体名字（H5 聊天页头部展示，空=平台默认）
     */
    @Column(name = "`agent_name`")
    private String agentName;
    /**
     * 智能体头像 URL（空=平台默认）
     */
    @Column(name = "`avatar`")
    private String avatar;
    /**
     * 欢迎语（H5 欢迎页展示，空=平台默认）
     */
    @Column(name = "`welcome_message`")
    private String welcomeMessage;
    /**
     * 是否上线：true 上线（默认）/ false 下线（下线后悬浮球隐藏、对话不可用）
     */
    @Column(name = "`online`")
    private Boolean online;
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;

    public XhyAiAgentConfig() {
    }

    public Long getId() {
        return this.id;
    }

    /**
     * 商会ID（唯一，每商会一条配置）
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 智能体名字（H5 聊天页头部展示，空=平台默认）
     */
    public String getAgentName() {
        return this.agentName;
    }

    /**
     * 智能体头像 URL（空=平台默认）
     */
    public String getAvatar() {
        return this.avatar;
    }

    /**
     * 欢迎语（H5 欢迎页展示，空=平台默认）
     */
    public String getWelcomeMessage() {
        return this.welcomeMessage;
    }

    /**
     * 是否上线：true 上线（默认）/ false 下线（下线后悬浮球隐藏、对话不可用）
     */
    public Boolean getOnline() {
        return this.online;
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

    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 商会ID（唯一，每商会一条配置）
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 智能体名字（H5 聊天页头部展示，空=平台默认）
     */
    public void setAgentName(final String agentName) {
        this.agentName = agentName;
    }

    /**
     * 智能体头像 URL（空=平台默认）
     */
    public void setAvatar(final String avatar) {
        this.avatar = avatar;
    }

    /**
     * 欢迎语（H5 欢迎页展示，空=平台默认）
     */
    public void setWelcomeMessage(final String welcomeMessage) {
        this.welcomeMessage = welcomeMessage;
    }

    /**
     * 是否上线：true 上线（默认）/ false 下线（下线后悬浮球隐藏、对话不可用）
     */
    public void setOnline(final Boolean online) {
        this.online = online;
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

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyAiAgentConfig)) return false;
        final XhyAiAgentConfig other = (XhyAiAgentConfig) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$online = this.getOnline();
        final Object other$online = other.getOnline();
        if (this$online == null ? other$online != null : !this$online.equals(other$online)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$agentName = this.getAgentName();
        final Object other$agentName = other.getAgentName();
        if (this$agentName == null ? other$agentName != null : !this$agentName.equals(other$agentName)) return false;
        final Object this$avatar = this.getAvatar();
        final Object other$avatar = other.getAvatar();
        if (this$avatar == null ? other$avatar != null : !this$avatar.equals(other$avatar)) return false;
        final Object this$welcomeMessage = this.getWelcomeMessage();
        final Object other$welcomeMessage = other.getWelcomeMessage();
        if (this$welcomeMessage == null ? other$welcomeMessage != null : !this$welcomeMessage.equals(other$welcomeMessage)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyAiAgentConfig;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $online = this.getOnline();
        result = result * PRIME + ($online == null ? 43 : $online.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $agentName = this.getAgentName();
        result = result * PRIME + ($agentName == null ? 43 : $agentName.hashCode());
        final Object $avatar = this.getAvatar();
        result = result * PRIME + ($avatar == null ? 43 : $avatar.hashCode());
        final Object $welcomeMessage = this.getWelcomeMessage();
        result = result * PRIME + ($welcomeMessage == null ? 43 : $welcomeMessage.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyAiAgentConfig(id=" + this.getId() + ", shId=" + this.getShId() + ", agentName=" + this.getAgentName() + ", avatar=" + this.getAvatar() + ", welcomeMessage=" + this.getWelcomeMessage() + ", online=" + this.getOnline() + ", deleted=" + this.getDeleted() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ")";
    }
}
