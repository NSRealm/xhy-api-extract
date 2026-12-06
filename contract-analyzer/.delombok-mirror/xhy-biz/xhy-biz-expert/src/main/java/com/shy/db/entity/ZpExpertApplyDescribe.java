package com.shy.db.entity;

import com.shy.common.dto.TenantShIdBody;
import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;

@Table(name = "`zp_expert_apply_describe`")
public class ZpExpertApplyDescribe implements Serializable, TenantShIdBody {
    /**
     * 主键
     */
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    /**
     * 商会id
     */
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 是否软删除1表示删除
     */
    @Column(name = "`deleted`")
    private Integer deleted;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`create_user`")
    private String createUser;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`update_user`")
    private String updateUser;
    /**
     * 背景图片
     */
    @Column(name = "`apply_img`")
    private String applyImg;
    /**
     * 专家申请前的序言
     */
    @Column(name = "`introduction`")
    private String introduction;
    /**
     * 申请人类型：
     * 2 ：普通用户
     * 3 ：会员
     */
    @Column(name = "`apply_user_type`")
    private Integer applyUserType;
    /**
     * 是否关闭专家申请
     */
    @Column(name = "`apply_close`")
    private Boolean applyClose;
    /**
     * 仅允许单位会员经办人推荐专家；旧客户端省略时不覆盖已有配置。
     */
    @Column(name = "`only_company_member`")
    private Boolean onlyCompanyMember;
    /**
     * 当前登录人是否具备本协会单位会员操作关系，不持久化。
     */
    @Transient
    private Boolean companyMember;
    private static final long serialVersionUID = 1L;

    public ZpExpertApplyDescribe() {
    }

    /**
     * 主键
     */
    public Integer getId() {
        return this.id;
    }

    /**
     * 商会id
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 是否软删除1表示删除
     */
    public Integer getDeleted() {
        return this.deleted;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public String getCreateUser() {
        return this.createUser;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public String getUpdateUser() {
        return this.updateUser;
    }

    /**
     * 背景图片
     */
    public String getApplyImg() {
        return this.applyImg;
    }

    /**
     * 专家申请前的序言
     */
    public String getIntroduction() {
        return this.introduction;
    }

    /**
     * 申请人类型：
     * 2 ：普通用户
     * 3 ：会员
     */
    public Integer getApplyUserType() {
        return this.applyUserType;
    }

    /**
     * 是否关闭专家申请
     */
    public Boolean getApplyClose() {
        return this.applyClose;
    }

    /**
     * 仅允许单位会员经办人推荐专家；旧客户端省略时不覆盖已有配置。
     */
    public Boolean getOnlyCompanyMember() {
        return this.onlyCompanyMember;
    }

    /**
     * 当前登录人是否具备本协会单位会员操作关系，不持久化。
     */
    public Boolean getCompanyMember() {
        return this.companyMember;
    }

    /**
     * 主键
     */
    public void setId(final Integer id) {
        this.id = id;
    }

    /**
     * 商会id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 是否软删除1表示删除
     */
    public void setDeleted(final Integer deleted) {
        this.deleted = deleted;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setCreateUser(final String createUser) {
        this.createUser = createUser;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setUpdateUser(final String updateUser) {
        this.updateUser = updateUser;
    }

    /**
     * 背景图片
     */
    public void setApplyImg(final String applyImg) {
        this.applyImg = applyImg;
    }

    /**
     * 专家申请前的序言
     */
    public void setIntroduction(final String introduction) {
        this.introduction = introduction;
    }

    /**
     * 申请人类型：
     * 2 ：普通用户
     * 3 ：会员
     */
    public void setApplyUserType(final Integer applyUserType) {
        this.applyUserType = applyUserType;
    }

    /**
     * 是否关闭专家申请
     */
    public void setApplyClose(final Boolean applyClose) {
        this.applyClose = applyClose;
    }

    /**
     * 仅允许单位会员经办人推荐专家；旧客户端省略时不覆盖已有配置。
     */
    public void setOnlyCompanyMember(final Boolean onlyCompanyMember) {
        this.onlyCompanyMember = onlyCompanyMember;
    }

    /**
     * 当前登录人是否具备本协会单位会员操作关系，不持久化。
     */
    public void setCompanyMember(final Boolean companyMember) {
        this.companyMember = companyMember;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ZpExpertApplyDescribe)) return false;
        final ZpExpertApplyDescribe other = (ZpExpertApplyDescribe) o;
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
        final Object this$applyUserType = this.getApplyUserType();
        final Object other$applyUserType = other.getApplyUserType();
        if (this$applyUserType == null ? other$applyUserType != null : !this$applyUserType.equals(other$applyUserType)) return false;
        final Object this$applyClose = this.getApplyClose();
        final Object other$applyClose = other.getApplyClose();
        if (this$applyClose == null ? other$applyClose != null : !this$applyClose.equals(other$applyClose)) return false;
        final Object this$onlyCompanyMember = this.getOnlyCompanyMember();
        final Object other$onlyCompanyMember = other.getOnlyCompanyMember();
        if (this$onlyCompanyMember == null ? other$onlyCompanyMember != null : !this$onlyCompanyMember.equals(other$onlyCompanyMember)) return false;
        final Object this$companyMember = this.getCompanyMember();
        final Object other$companyMember = other.getCompanyMember();
        if (this$companyMember == null ? other$companyMember != null : !this$companyMember.equals(other$companyMember)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$createUser = this.getCreateUser();
        final Object other$createUser = other.getCreateUser();
        if (this$createUser == null ? other$createUser != null : !this$createUser.equals(other$createUser)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$updateUser = this.getUpdateUser();
        final Object other$updateUser = other.getUpdateUser();
        if (this$updateUser == null ? other$updateUser != null : !this$updateUser.equals(other$updateUser)) return false;
        final Object this$applyImg = this.getApplyImg();
        final Object other$applyImg = other.getApplyImg();
        if (this$applyImg == null ? other$applyImg != null : !this$applyImg.equals(other$applyImg)) return false;
        final Object this$introduction = this.getIntroduction();
        final Object other$introduction = other.getIntroduction();
        if (this$introduction == null ? other$introduction != null : !this$introduction.equals(other$introduction)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ZpExpertApplyDescribe;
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
        final Object $applyUserType = this.getApplyUserType();
        result = result * PRIME + ($applyUserType == null ? 43 : $applyUserType.hashCode());
        final Object $applyClose = this.getApplyClose();
        result = result * PRIME + ($applyClose == null ? 43 : $applyClose.hashCode());
        final Object $onlyCompanyMember = this.getOnlyCompanyMember();
        result = result * PRIME + ($onlyCompanyMember == null ? 43 : $onlyCompanyMember.hashCode());
        final Object $companyMember = this.getCompanyMember();
        result = result * PRIME + ($companyMember == null ? 43 : $companyMember.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $createUser = this.getCreateUser();
        result = result * PRIME + ($createUser == null ? 43 : $createUser.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $updateUser = this.getUpdateUser();
        result = result * PRIME + ($updateUser == null ? 43 : $updateUser.hashCode());
        final Object $applyImg = this.getApplyImg();
        result = result * PRIME + ($applyImg == null ? 43 : $applyImg.hashCode());
        final Object $introduction = this.getIntroduction();
        result = result * PRIME + ($introduction == null ? 43 : $introduction.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ZpExpertApplyDescribe(id=" + this.getId() + ", shId=" + this.getShId() + ", deleted=" + this.getDeleted() + ", createTime=" + this.getCreateTime() + ", createUser=" + this.getCreateUser() + ", updateTime=" + this.getUpdateTime() + ", updateUser=" + this.getUpdateUser() + ", applyImg=" + this.getApplyImg() + ", introduction=" + this.getIntroduction() + ", applyUserType=" + this.getApplyUserType() + ", applyClose=" + this.getApplyClose() + ", onlyCompanyMember=" + this.getOnlyCompanyMember() + ", companyMember=" + this.getCompanyMember() + ")";
    }
}
