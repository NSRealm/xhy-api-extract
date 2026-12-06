package com.shy.common.prop;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

/**
 * 会员编号相关配置（Nacos 热更新）
 * <p>
 * Nacos key 示例：{@code member.no.collisionRetryMax=200}
 */
@Component
@RefreshScope
@ConfigurationProperties(prefix = "member.no")
public class MemberNoProperties {
    private static final int DEFAULT_COLLISION_RETRY_MAX = 200;
    /**
     * 会员编号撞号时最多尝试次数（含首次），默认 200，支持热更新
     */
    private int collisionRetryMax = DEFAULT_COLLISION_RETRY_MAX;

    /**
     * 有效重试上限；误配为 &lt;=0 时回退默认值
     */
    public int getEffectiveCollisionRetryMax() {
        return collisionRetryMax <= 0 ? DEFAULT_COLLISION_RETRY_MAX : collisionRetryMax;
    }

    public MemberNoProperties() {
    }

    /**
     * 会员编号撞号时最多尝试次数（含首次），默认 200，支持热更新
     */
    public int getCollisionRetryMax() {
        return this.collisionRetryMax;
    }

    /**
     * 会员编号撞号时最多尝试次数（含首次），默认 200，支持热更新
     */
    public void setCollisionRetryMax(final int collisionRetryMax) {
        this.collisionRetryMax = collisionRetryMax;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberNoProperties)) return false;
        final MemberNoProperties other = (MemberNoProperties) o;
        if (!other.canEqual((Object) this)) return false;
        if (this.getCollisionRetryMax() != other.getCollisionRetryMax()) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberNoProperties;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        result = result * PRIME + this.getCollisionRetryMax();
        return result;
    }

    @Override
    public String toString() {
        return "MemberNoProperties(collisionRetryMax=" + this.getCollisionRetryMax() + ")";
    }
}
