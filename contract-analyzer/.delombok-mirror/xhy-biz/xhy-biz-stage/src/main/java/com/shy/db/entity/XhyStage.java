package com.shy.db.entity;

import javax.persistence.Column;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;
import java.util.Date;

/**
 * 通用阶段任务-阶段定义（xhy_stage）：按 shId + bizType + 配置归属 分组，sort 决定阶段推进顺序。
 * 属配置态数据；创建实例时会被快照到 xhy_stage_instance_stage_snapshot，配置改动只对新实例生效。
 * <p>
 * {@code configOwnerId} 是**中性的"配置归属"维度**（0 = 未分归属的兼容值）：通用侧不认识任何业务，
 * 由接入方传入自己的配置归属 id（专委会活动 = 申报主题 id），从而支持"同一 bizType 下多套阶段配置"。
 */
@Table(name = "`xhy_stage`")
public class XhyStage implements Serializable {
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
     * 业务类型（StageBizTypeEnum）：1 专委会活动
     */
    @Column(name = "`biz_type`")
    private Integer bizType;
    /**
     * 配置归属id（通用引擎中性维度：接入方自定义；专委会活动 = 申报主题 id；0 = 未分归属）
     */
    @Column(name = "`config_owner_id`")
    private Long configOwnerId;
    /**
     * 阶段名称（如：申请中）
     */
    @Column(name = "`stage_name`")
    private String stageName;
    /**
     * 排序号，越小越靠前，决定推进顺序
     */
    @Column(name = "`sort`")
    private Integer sort;
    /**
     * 逻辑删除
     */
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    private static final long serialVersionUID = 1L;

    public XhyStage() {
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
     * 业务类型（StageBizTypeEnum）：1 专委会活动
     */
    public Integer getBizType() {
        return this.bizType;
    }

    /**
     * 配置归属id（通用引擎中性维度：接入方自定义；专委会活动 = 申报主题 id；0 = 未分归属）
     */
    public Long getConfigOwnerId() {
        return this.configOwnerId;
    }

    /**
     * 阶段名称（如：申请中）
     */
    public String getStageName() {
        return this.stageName;
    }

    /**
     * 排序号，越小越靠前，决定推进顺序
     */
    public Integer getSort() {
        return this.sort;
    }

    /**
     * 逻辑删除
     */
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
     * 协会id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 业务类型（StageBizTypeEnum）：1 专委会活动
     */
    public void setBizType(final Integer bizType) {
        this.bizType = bizType;
    }

    /**
     * 配置归属id（通用引擎中性维度：接入方自定义；专委会活动 = 申报主题 id；0 = 未分归属）
     */
    public void setConfigOwnerId(final Long configOwnerId) {
        this.configOwnerId = configOwnerId;
    }

    /**
     * 阶段名称（如：申请中）
     */
    public void setStageName(final String stageName) {
        this.stageName = stageName;
    }

    /**
     * 排序号，越小越靠前，决定推进顺序
     */
    public void setSort(final Integer sort) {
        this.sort = sort;
    }

    /**
     * 逻辑删除
     */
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
        if (!(o instanceof XhyStage)) return false;
        final XhyStage other = (XhyStage) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$bizType = this.getBizType();
        final Object other$bizType = other.getBizType();
        if (this$bizType == null ? other$bizType != null : !this$bizType.equals(other$bizType)) return false;
        final Object this$configOwnerId = this.getConfigOwnerId();
        final Object other$configOwnerId = other.getConfigOwnerId();
        if (this$configOwnerId == null ? other$configOwnerId != null : !this$configOwnerId.equals(other$configOwnerId)) return false;
        final Object this$sort = this.getSort();
        final Object other$sort = other.getSort();
        if (this$sort == null ? other$sort != null : !this$sort.equals(other$sort)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$stageName = this.getStageName();
        final Object other$stageName = other.getStageName();
        if (this$stageName == null ? other$stageName != null : !this$stageName.equals(other$stageName)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyStage;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $bizType = this.getBizType();
        result = result * PRIME + ($bizType == null ? 43 : $bizType.hashCode());
        final Object $configOwnerId = this.getConfigOwnerId();
        result = result * PRIME + ($configOwnerId == null ? 43 : $configOwnerId.hashCode());
        final Object $sort = this.getSort();
        result = result * PRIME + ($sort == null ? 43 : $sort.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $stageName = this.getStageName();
        result = result * PRIME + ($stageName == null ? 43 : $stageName.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyStage(id=" + this.getId() + ", shId=" + this.getShId() + ", bizType=" + this.getBizType() + ", configOwnerId=" + this.getConfigOwnerId() + ", stageName=" + this.getStageName() + ", sort=" + this.getSort() + ", deleted=" + this.getDeleted() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ")";
    }
}
