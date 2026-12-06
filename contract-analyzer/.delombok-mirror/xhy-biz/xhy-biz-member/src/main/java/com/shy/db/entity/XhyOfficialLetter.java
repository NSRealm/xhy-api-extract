package com.shy.db.entity;

import com.shy.common.util.ArticleContentUtil;
import com.shy.common.util.Valid;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`xhy_official_letter`")
public class XhyOfficialLetter implements Serializable {
    private static final long serialVersionUID = 1L;
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 公函类型： 1 会费公函
     */
    @Column(name = "`type`")
    @NotNull(groups = Valid.Create.class, message = "type can\'t be null!")
    private Integer type;
    /**
     * 公函图片
     */
    @Column(name = "`pic_url`")
    @NotNull(groups = Valid.Create.class, message = "picUrl can\'t be null!")
    private String picUrl;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    /**
     * 公函内容
     */
    @Column(name = "`content`")
    @NotNull(groups = Valid.Create.class, message = "content can\'t be null!")
    private String content;
    /**
     * 缴费时显示公函的会员类型（1 个人、2 单位），逗号分隔，空表示都不显示；仅供前端展示判断，接口不据此拦截
     */
    @Column(name = "`show_member_types`")
    private String showMemberTypes;
    /**
     * 入会申请的会员类型（1 个人、2 单位、4 任职），仅 findByMemberApply 返回，供前端匹配 showMemberTypes，不落库
     */
    @Transient
    private Integer memberType;
    /**
     * 入会申请状态，仅 findByMemberApply 返回，供前端判断是否展示公函下载入口，不落库
     */
    @Transient
    private Integer applyStatus;
    /**
     * 入会申请审核状态，仅 findByMemberApply 返回，不落库。
     * applyStatus=99 同时覆盖完成、拒绝、撤回和关闭，放行下载时需结合该值判断是否为审核通过。
     */
    @Transient
    private Integer auditStatus;

    public String getContent() {
        return ArticleContentUtil.getContent(content);
    }

    public XhyOfficialLetter() {
    }

    public Integer getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 公函类型： 1 会费公函
     */
    public Integer getType() {
        return this.type;
    }

    /**
     * 公函图片
     */
    public String getPicUrl() {
        return this.picUrl;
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
     * 缴费时显示公函的会员类型（1 个人、2 单位），逗号分隔，空表示都不显示；仅供前端展示判断，接口不据此拦截
     */
    public String getShowMemberTypes() {
        return this.showMemberTypes;
    }

    /**
     * 入会申请的会员类型（1 个人、2 单位、4 任职），仅 findByMemberApply 返回，供前端匹配 showMemberTypes，不落库
     */
    public Integer getMemberType() {
        return this.memberType;
    }

    /**
     * 入会申请状态，仅 findByMemberApply 返回，供前端判断是否展示公函下载入口，不落库
     */
    public Integer getApplyStatus() {
        return this.applyStatus;
    }

    /**
     * 入会申请审核状态，仅 findByMemberApply 返回，不落库。
     * applyStatus=99 同时覆盖完成、拒绝、撤回和关闭，放行下载时需结合该值判断是否为审核通过。
     */
    public Integer getAuditStatus() {
        return this.auditStatus;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 公函类型： 1 会费公函
     */
    public void setType(final Integer type) {
        this.type = type;
    }

    /**
     * 公函图片
     */
    public void setPicUrl(final String picUrl) {
        this.picUrl = picUrl;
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
     * 公函内容
     */
    public void setContent(final String content) {
        this.content = content;
    }

    /**
     * 缴费时显示公函的会员类型（1 个人、2 单位），逗号分隔，空表示都不显示；仅供前端展示判断，接口不据此拦截
     */
    public void setShowMemberTypes(final String showMemberTypes) {
        this.showMemberTypes = showMemberTypes;
    }

    /**
     * 入会申请的会员类型（1 个人、2 单位、4 任职），仅 findByMemberApply 返回，供前端匹配 showMemberTypes，不落库
     */
    public void setMemberType(final Integer memberType) {
        this.memberType = memberType;
    }

    /**
     * 入会申请状态，仅 findByMemberApply 返回，供前端判断是否展示公函下载入口，不落库
     */
    public void setApplyStatus(final Integer applyStatus) {
        this.applyStatus = applyStatus;
    }

    /**
     * 入会申请审核状态，仅 findByMemberApply 返回，不落库。
     * applyStatus=99 同时覆盖完成、拒绝、撤回和关闭，放行下载时需结合该值判断是否为审核通过。
     */
    public void setAuditStatus(final Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyOfficialLetter)) return false;
        final XhyOfficialLetter other = (XhyOfficialLetter) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$memberType = this.getMemberType();
        final Object other$memberType = other.getMemberType();
        if (this$memberType == null ? other$memberType != null : !this$memberType.equals(other$memberType)) return false;
        final Object this$applyStatus = this.getApplyStatus();
        final Object other$applyStatus = other.getApplyStatus();
        if (this$applyStatus == null ? other$applyStatus != null : !this$applyStatus.equals(other$applyStatus)) return false;
        final Object this$auditStatus = this.getAuditStatus();
        final Object other$auditStatus = other.getAuditStatus();
        if (this$auditStatus == null ? other$auditStatus != null : !this$auditStatus.equals(other$auditStatus)) return false;
        final Object this$picUrl = this.getPicUrl();
        final Object other$picUrl = other.getPicUrl();
        if (this$picUrl == null ? other$picUrl != null : !this$picUrl.equals(other$picUrl)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$content = this.getContent();
        final Object other$content = other.getContent();
        if (this$content == null ? other$content != null : !this$content.equals(other$content)) return false;
        final Object this$showMemberTypes = this.getShowMemberTypes();
        final Object other$showMemberTypes = other.getShowMemberTypes();
        if (this$showMemberTypes == null ? other$showMemberTypes != null : !this$showMemberTypes.equals(other$showMemberTypes)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyOfficialLetter;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $memberType = this.getMemberType();
        result = result * PRIME + ($memberType == null ? 43 : $memberType.hashCode());
        final Object $applyStatus = this.getApplyStatus();
        result = result * PRIME + ($applyStatus == null ? 43 : $applyStatus.hashCode());
        final Object $auditStatus = this.getAuditStatus();
        result = result * PRIME + ($auditStatus == null ? 43 : $auditStatus.hashCode());
        final Object $picUrl = this.getPicUrl();
        result = result * PRIME + ($picUrl == null ? 43 : $picUrl.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $content = this.getContent();
        result = result * PRIME + ($content == null ? 43 : $content.hashCode());
        final Object $showMemberTypes = this.getShowMemberTypes();
        result = result * PRIME + ($showMemberTypes == null ? 43 : $showMemberTypes.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyOfficialLetter(id=" + this.getId() + ", shId=" + this.getShId() + ", type=" + this.getType() + ", picUrl=" + this.getPicUrl() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", content=" + this.getContent() + ", showMemberTypes=" + this.getShowMemberTypes() + ", memberType=" + this.getMemberType() + ", applyStatus=" + this.getApplyStatus() + ", auditStatus=" + this.getAuditStatus() + ")";
    }
}
