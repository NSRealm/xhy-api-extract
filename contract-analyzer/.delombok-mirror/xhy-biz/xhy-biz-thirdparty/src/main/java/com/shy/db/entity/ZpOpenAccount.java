package com.shy.db.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.shy.common.mybatis.annotation.JavaType;
import com.shy.common.mybatis.typeHandler.ListTypeHandler;
import tk.mybatis.mapper.annotation.ColumnType;
import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Table(name = "`zp_open_account`")
public class ZpOpenAccount implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    /**
     * 第三方名称
     */
    @Column(name = "`third_name`")
    @NotBlank(message = "第三方名称不能为空")
    private String thirdName;
    /**
     * 分配给第三方的appId
     */
    @Column(name = "`app_id`")
    @JsonIgnore
    private String appId;
    /**
     * 秘钥
     */
    @Column(name = "`app_secret`")
    @JsonIgnore
    private String appSecret;
    /**
     * ip白名单
     */
    @Column(name = "`white_list`")
    @ColumnType(typeHandler = ListTypeHandler.class)
    @JavaType(String.class)
    private List<String> whiteList;
    /**
     * 授权客户id
     */
    @Column(name = "`sh_ids`")
    @ColumnType(typeHandler = ListTypeHandler.class)
    @JavaType(Integer.class)
    @NotEmpty(message = "授权客户id不能为空")
    private List<Integer> shIds;
    /**
     * 允许访问的api
     */
    @Column(name = "`api`")
    @ColumnType(typeHandler = ListTypeHandler.class)
    @JavaType(String.class)
    private List<String> api;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    /**
     * 关联协会信息列表，仅用于返回
     */
    @Transient
    private List<ChamberSimpleInfo> chambers;


    /**
     * 协会简单信息对象
     */
    public static class ChamberSimpleInfo implements java.io.Serializable {
        private Integer id;
        private String name;

        public ChamberSimpleInfo() {
        }

        public Integer getId() {
            return this.id;
        }

        public String getName() {
            return this.name;
        }

        public void setId(final Integer id) {
            this.id = id;
        }

        public void setName(final String name) {
            this.name = name;
        }

        @Override
        public boolean equals(final Object o) {
            if (o == this) return true;
            if (!(o instanceof ZpOpenAccount.ChamberSimpleInfo)) return false;
            final ZpOpenAccount.ChamberSimpleInfo other = (ZpOpenAccount.ChamberSimpleInfo) o;
            if (!other.canEqual((Object) this)) return false;
            final Object this$id = this.getId();
            final Object other$id = other.getId();
            if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
            final Object this$name = this.getName();
            final Object other$name = other.getName();
            if (this$name == null ? other$name != null : !this$name.equals(other$name)) return false;
            return true;
        }

        protected boolean canEqual(final Object other) {
            return other instanceof ZpOpenAccount.ChamberSimpleInfo;
        }

        @Override
        public int hashCode() {
            final int PRIME = 59;
            int result = 1;
            final Object $id = this.getId();
            result = result * PRIME + ($id == null ? 43 : $id.hashCode());
            final Object $name = this.getName();
            result = result * PRIME + ($name == null ? 43 : $name.hashCode());
            return result;
        }

        @Override
        public String toString() {
            return "ZpOpenAccount.ChamberSimpleInfo(id=" + this.getId() + ", name=" + this.getName() + ")";
        }
    }

    private static final long serialVersionUID = 1L;

    public ZpOpenAccount() {
    }

    public Integer getId() {
        return this.id;
    }

    /**
     * 第三方名称
     */
    public String getThirdName() {
        return this.thirdName;
    }

    /**
     * 分配给第三方的appId
     */
    public String getAppId() {
        return this.appId;
    }

    /**
     * 秘钥
     */
    public String getAppSecret() {
        return this.appSecret;
    }

    /**
     * ip白名单
     */
    public List<String> getWhiteList() {
        return this.whiteList;
    }

    /**
     * 授权客户id
     */
    public List<Integer> getShIds() {
        return this.shIds;
    }

    /**
     * 允许访问的api
     */
    public List<String> getApi() {
        return this.api;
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

    /**
     * 关联协会信息列表，仅用于返回
     */
    public List<ChamberSimpleInfo> getChambers() {
        return this.chambers;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    /**
     * 第三方名称
     */
    public void setThirdName(final String thirdName) {
        this.thirdName = thirdName;
    }

    /**
     * 分配给第三方的appId
     */
    @JsonIgnore
    public void setAppId(final String appId) {
        this.appId = appId;
    }

    /**
     * 秘钥
     */
    @JsonIgnore
    public void setAppSecret(final String appSecret) {
        this.appSecret = appSecret;
    }

    /**
     * ip白名单
     */
    public void setWhiteList(final List<String> whiteList) {
        this.whiteList = whiteList;
    }

    /**
     * 授权客户id
     */
    public void setShIds(final List<Integer> shIds) {
        this.shIds = shIds;
    }

    /**
     * 允许访问的api
     */
    public void setApi(final List<String> api) {
        this.api = api;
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

    /**
     * 关联协会信息列表，仅用于返回
     */
    public void setChambers(final List<ChamberSimpleInfo> chambers) {
        this.chambers = chambers;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ZpOpenAccount)) return false;
        final ZpOpenAccount other = (ZpOpenAccount) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$thirdName = this.getThirdName();
        final Object other$thirdName = other.getThirdName();
        if (this$thirdName == null ? other$thirdName != null : !this$thirdName.equals(other$thirdName)) return false;
        final Object this$appId = this.getAppId();
        final Object other$appId = other.getAppId();
        if (this$appId == null ? other$appId != null : !this$appId.equals(other$appId)) return false;
        final Object this$appSecret = this.getAppSecret();
        final Object other$appSecret = other.getAppSecret();
        if (this$appSecret == null ? other$appSecret != null : !this$appSecret.equals(other$appSecret)) return false;
        final Object this$whiteList = this.getWhiteList();
        final Object other$whiteList = other.getWhiteList();
        if (this$whiteList == null ? other$whiteList != null : !this$whiteList.equals(other$whiteList)) return false;
        final Object this$shIds = this.getShIds();
        final Object other$shIds = other.getShIds();
        if (this$shIds == null ? other$shIds != null : !this$shIds.equals(other$shIds)) return false;
        final Object this$api = this.getApi();
        final Object other$api = other.getApi();
        if (this$api == null ? other$api != null : !this$api.equals(other$api)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$chambers = this.getChambers();
        final Object other$chambers = other.getChambers();
        if (this$chambers == null ? other$chambers != null : !this$chambers.equals(other$chambers)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ZpOpenAccount;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $thirdName = this.getThirdName();
        result = result * PRIME + ($thirdName == null ? 43 : $thirdName.hashCode());
        final Object $appId = this.getAppId();
        result = result * PRIME + ($appId == null ? 43 : $appId.hashCode());
        final Object $appSecret = this.getAppSecret();
        result = result * PRIME + ($appSecret == null ? 43 : $appSecret.hashCode());
        final Object $whiteList = this.getWhiteList();
        result = result * PRIME + ($whiteList == null ? 43 : $whiteList.hashCode());
        final Object $shIds = this.getShIds();
        result = result * PRIME + ($shIds == null ? 43 : $shIds.hashCode());
        final Object $api = this.getApi();
        result = result * PRIME + ($api == null ? 43 : $api.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $chambers = this.getChambers();
        result = result * PRIME + ($chambers == null ? 43 : $chambers.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ZpOpenAccount(id=" + this.getId() + ", thirdName=" + this.getThirdName() + ", appId=" + this.getAppId() + ", appSecret=" + this.getAppSecret() + ", whiteList=" + this.getWhiteList() + ", shIds=" + this.getShIds() + ", api=" + this.getApi() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", chambers=" + this.getChambers() + ")";
    }
}
