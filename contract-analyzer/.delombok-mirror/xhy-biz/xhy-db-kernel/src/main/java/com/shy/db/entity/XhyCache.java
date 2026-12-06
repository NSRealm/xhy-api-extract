package com.shy.db.entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;
import javax.validation.constraints.NotBlank;

@Table(name = "`xhy_cache`")
public class XhyCache implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    /**
     * 登录租户，服务端按令牌覆盖
     */
    @Column(name = "`sh_id`")
    private Integer shId;
    @NotBlank(message = "cacheKey不能为空!")
    @Column(name = "`cache_key`")
    private String cacheKey;
    @Column(name = "`cache_key_md5`")
    private String cacheKeyMd5;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    @NotBlank(message = "cacheValue不能为空!")
    @Column(name = "`cache_value`")
    private String cacheValue;
    private static final long serialVersionUID = 1L;

    public XhyCache() {
    }

    public Integer getId() {
        return this.id;
    }

    /**
     * 登录租户，服务端按令牌覆盖
     */
    public Integer getShId() {
        return this.shId;
    }

    public String getCacheKey() {
        return this.cacheKey;
    }

    public String getCacheKeyMd5() {
        return this.cacheKeyMd5;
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

    public String getCacheValue() {
        return this.cacheValue;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    /**
     * 登录租户，服务端按令牌覆盖
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setCacheKey(final String cacheKey) {
        this.cacheKey = cacheKey;
    }

    public void setCacheKeyMd5(final String cacheKeyMd5) {
        this.cacheKeyMd5 = cacheKeyMd5;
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

    public void setCacheValue(final String cacheValue) {
        this.cacheValue = cacheValue;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyCache)) return false;
        final XhyCache other = (XhyCache) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$cacheKey = this.getCacheKey();
        final Object other$cacheKey = other.getCacheKey();
        if (this$cacheKey == null ? other$cacheKey != null : !this$cacheKey.equals(other$cacheKey)) return false;
        final Object this$cacheKeyMd5 = this.getCacheKeyMd5();
        final Object other$cacheKeyMd5 = other.getCacheKeyMd5();
        if (this$cacheKeyMd5 == null ? other$cacheKeyMd5 != null : !this$cacheKeyMd5.equals(other$cacheKeyMd5)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$cacheValue = this.getCacheValue();
        final Object other$cacheValue = other.getCacheValue();
        if (this$cacheValue == null ? other$cacheValue != null : !this$cacheValue.equals(other$cacheValue)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyCache;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $cacheKey = this.getCacheKey();
        result = result * PRIME + ($cacheKey == null ? 43 : $cacheKey.hashCode());
        final Object $cacheKeyMd5 = this.getCacheKeyMd5();
        result = result * PRIME + ($cacheKeyMd5 == null ? 43 : $cacheKeyMd5.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $cacheValue = this.getCacheValue();
        result = result * PRIME + ($cacheValue == null ? 43 : $cacheValue.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyCache(id=" + this.getId() + ", shId=" + this.getShId() + ", cacheKey=" + this.getCacheKey() + ", cacheKeyMd5=" + this.getCacheKeyMd5() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", cacheValue=" + this.getCacheValue() + ")";
    }
}
