package com.shy.db.entity;

import javax.persistence.Column;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;
import java.util.Date;

/**
 * 公文-协会爱签授权（1 协会 1 行，靠 uk_sh 保证）。
 * <p>
 * 本地只存「爱签没有、但我们必须知道」的 3 列：企业账号、企业名与经办人。
 * 认证状态 / 认证时间 / 授权到期仍实时查爱签，不落库（爱签侧数据会变，存了就必然过期）；
 * 企业名是唯一例外——identityInfo 按名称精确匹配，协会改名或当初名称填得不标准就反查不到，故存一份兜底。
 * <p>
 * 为什么单独建表而不塞 {@code xhy_global_config}：那张表 67 列语义混杂且有 chamber 侧整行更新路径，
 * 自建小表还能省掉 document 域对 chamber 域的依赖。
 */
@Table(name = "`xhy_official_document_asign_auth`")
public class XhyOfficialDocumentAsignAuth implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 爱签企业账号ID：查认证信息/建章/盖章都要用；授权回调写入
     */
    @Column(name = "`asign_company_id`")
    private String asignCompanyId;
    /**
     * 爱签企业名称：授权时填写的名字 / 爱签 identityInfo 回写的名字。
     * <p>
     * 为什么要落库：identityInfo 是**按名称精确匹配**，协会一旦改名、或当初名称填得不标准，按 chamber.name
     * 反查就永远为空，asignCompanyName 也就永远显示不出来。存住第一次确认过的名字，后续不再依赖名称反查。
     */
    @Column(name = "`asign_company_name`")
    private String asignCompanyName;
    /**
     * 爱签经办人账号ID：盖章签署人 personId；**只能从授权回调获得**（identityInfo 不返回）
     */
    @Column(name = "`asign_person_id`")
    private String asignPersonId;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    private static final long serialVersionUID = 1L;

    public XhyOfficialDocumentAsignAuth() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 爱签企业账号ID：查认证信息/建章/盖章都要用；授权回调写入
     */
    public String getAsignCompanyId() {
        return this.asignCompanyId;
    }

    /**
     * 爱签企业名称：授权时填写的名字 / 爱签 identityInfo 回写的名字。
     * <p>
     * 为什么要落库：identityInfo 是**按名称精确匹配**，协会一旦改名、或当初名称填得不标准，按 chamber.name
     * 反查就永远为空，asignCompanyName 也就永远显示不出来。存住第一次确认过的名字，后续不再依赖名称反查。
     */
    public String getAsignCompanyName() {
        return this.asignCompanyName;
    }

    /**
     * 爱签经办人账号ID：盖章签署人 personId；**只能从授权回调获得**（identityInfo 不返回）
     */
    public String getAsignPersonId() {
        return this.asignPersonId;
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
     * 爱签企业账号ID：查认证信息/建章/盖章都要用；授权回调写入
     */
    public void setAsignCompanyId(final String asignCompanyId) {
        this.asignCompanyId = asignCompanyId;
    }

    /**
     * 爱签企业名称：授权时填写的名字 / 爱签 identityInfo 回写的名字。
     * <p>
     * 为什么要落库：identityInfo 是**按名称精确匹配**，协会一旦改名、或当初名称填得不标准，按 chamber.name
     * 反查就永远为空，asignCompanyName 也就永远显示不出来。存住第一次确认过的名字，后续不再依赖名称反查。
     */
    public void setAsignCompanyName(final String asignCompanyName) {
        this.asignCompanyName = asignCompanyName;
    }

    /**
     * 爱签经办人账号ID：盖章签署人 personId；**只能从授权回调获得**（identityInfo 不返回）
     */
    public void setAsignPersonId(final String asignPersonId) {
        this.asignPersonId = asignPersonId;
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
        if (!(o instanceof XhyOfficialDocumentAsignAuth)) return false;
        final XhyOfficialDocumentAsignAuth other = (XhyOfficialDocumentAsignAuth) o;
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
        final Object this$asignCompanyId = this.getAsignCompanyId();
        final Object other$asignCompanyId = other.getAsignCompanyId();
        if (this$asignCompanyId == null ? other$asignCompanyId != null : !this$asignCompanyId.equals(other$asignCompanyId)) return false;
        final Object this$asignCompanyName = this.getAsignCompanyName();
        final Object other$asignCompanyName = other.getAsignCompanyName();
        if (this$asignCompanyName == null ? other$asignCompanyName != null : !this$asignCompanyName.equals(other$asignCompanyName)) return false;
        final Object this$asignPersonId = this.getAsignPersonId();
        final Object other$asignPersonId = other.getAsignPersonId();
        if (this$asignPersonId == null ? other$asignPersonId != null : !this$asignPersonId.equals(other$asignPersonId)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyOfficialDocumentAsignAuth;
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
        final Object $asignCompanyId = this.getAsignCompanyId();
        result = result * PRIME + ($asignCompanyId == null ? 43 : $asignCompanyId.hashCode());
        final Object $asignCompanyName = this.getAsignCompanyName();
        result = result * PRIME + ($asignCompanyName == null ? 43 : $asignCompanyName.hashCode());
        final Object $asignPersonId = this.getAsignPersonId();
        result = result * PRIME + ($asignPersonId == null ? 43 : $asignPersonId.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyOfficialDocumentAsignAuth(id=" + this.getId() + ", shId=" + this.getShId() + ", asignCompanyId=" + this.getAsignCompanyId() + ", asignCompanyName=" + this.getAsignCompanyName() + ", asignPersonId=" + this.getAsignPersonId() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
