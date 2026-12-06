package com.shy.db.entity;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`zp_honesty_assess_indicator`")
public class ZpHonestyAssessIndicator implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "`sh_id`")
    private Integer shId;

    /**
     * 指标
     */
    @Column(name = "`indicator`")
    private String indicator;

    /**
     * 指标等级 1,2,3
     */
    @Column(name = "`level`")
    private Integer level;

    @Column(name = "`template_id`")
    private Integer templateId;

    /**
     * 上级指标id
     */
    @Column(name = "`parent_id`")
    private Integer parentId;

    /**
     * 权重
     */
    @Column(name = "`weight`")
    private Integer weight;

    /**
     * 一票否决
     */
    @Column(name = "`veto_power`")
    private Boolean vetoPower;

    /**
     * 附加项
     */
    @Column(name = "`additional`")
    private Boolean additional;

    /**
     * 是否启用
     */
    @Column(name = "`enabled`")
    private Boolean enabled;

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

    public Integer getTemplateId() {
        return templateId;
    }

    public void setTemplateId(Integer templateId) {
        this.templateId = templateId;
    }

    /**
     * @return id
     */
    public Integer getId() {
        return id;
    }

    /**
     * @param id
     */
    public void setId(Integer id) {
        this.id = id;
    }

    /**
     * @return sh_id
     */
    public Integer getShId() {
        return shId;
    }

    /**
     * @param shId
     */
    public void setShId(Integer shId) {
        this.shId = shId;
    }

    /**
     * 获取指标
     *
     * @return indicator - 指标
     */
    public String getIndicator() {
        return indicator;
    }

    /**
     * 设置指标
     *
     * @param indicator 指标
     */
    public void setIndicator(String indicator) {
        this.indicator = indicator;
    }

    /**
     * 获取指标等级 1,2,3
     *
     * @return level - 指标等级 1,2,3
     */
    public Integer getLevel() {
        return level;
    }

    /**
     * 设置指标等级 1,2,3
     *
     * @param level 指标等级 1,2,3
     */
    public void setLevel(Integer level) {
        this.level = level;
    }

    /**
     * 获取上级指标id
     *
     * @return parent_id - 上级指标id
     */
    public Integer getParentId() {
        return parentId;
    }

    /**
     * 设置上级指标id
     *
     * @param parentId 上级指标id
     */
    public void setParentId(Integer parentId) {
        this.parentId = parentId;
    }

    /**
     * 获取权重
     *
     * @return weight - 权重
     */
    public Integer getWeight() {
        return weight;
    }

    /**
     * 设置权重
     *
     * @param weight 权重
     */
    public void setWeight(Integer weight) {
        this.weight = weight;
    }

    /**
     * 获取一票否决
     *
     * @return veto_power - 一票否决
     */
    public Boolean getVetoPower() {
        return vetoPower;
    }

    /**
     * 设置一票否决
     *
     * @param vetoPower 一票否决
     */
    public void setVetoPower(Boolean vetoPower) {
        this.vetoPower = vetoPower;
    }

    /**
     * 获取附加项
     *
     * @return additional - 附加项
     */
    public Boolean getAdditional() {
        return additional;
    }

    /**
     * 设置附加项
     *
     * @param additional 附加项
     */
    public void setAdditional(Boolean additional) {
        this.additional = additional;
    }

    /**
     * 获取是否启用
     *
     * @return enabled - 是否启用
     */
    public Boolean getEnabled() {
        return enabled;
    }

    /**
     * 设置是否启用
     *
     * @param enabled 是否启用
     */
    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    /**
     * 获取逻辑删除
     *
     * @return deleted - 逻辑删除
     */
    public Boolean getDeleted() {
        return deleted;
    }

    /**
     * 设置逻辑删除
     *
     * @param deleted 逻辑删除
     */
    public void setDeleted(Boolean deleted) {
        this.deleted = deleted;
    }

    /**
     * @return create_time
     */
    public Date getCreateTime() {
        return createTime;
    }

    /**
     * @param createTime
     */
    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    /**
     * @return update_time
     */
    public Date getUpdateTime() {
        return updateTime;
    }

    /**
     * @param updateTime
     */
    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", id=").append(id);
        sb.append(", shId=").append(shId);
        sb.append(", indicator=").append(indicator);
        sb.append(", level=").append(level);
        sb.append(", parentId=").append(parentId);
        sb.append(", weight=").append(weight);
        sb.append(", vetoPower=").append(vetoPower);
        sb.append(", additional=").append(additional);
        sb.append(", enabled=").append(enabled);
        sb.append(", deleted=").append(deleted);
        sb.append(", createTime=").append(createTime);
        sb.append(", updateTime=").append(updateTime);
        sb.append(", serialVersionUID=").append(serialVersionUID);
        sb.append("]");
        return sb.toString();
    }

    @Override
    public boolean equals(Object that) {
        if (this == that) {
            return true;
        }
        if (that == null) {
            return false;
        }
        if (getClass() != that.getClass()) {
            return false;
        }
        ZpHonestyAssessIndicator other = (ZpHonestyAssessIndicator) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
                && (this.getShId() == null ? other.getShId() == null : this.getShId().equals(other.getShId()))
                && (this.getIndicator() == null ? other.getIndicator() == null : this.getIndicator().equals(other.getIndicator()))
                && (this.getLevel() == null ? other.getLevel() == null : this.getLevel().equals(other.getLevel()))
                && (this.getParentId() == null ? other.getParentId() == null : this.getParentId().equals(other.getParentId()))
                && (this.getWeight() == null ? other.getWeight() == null : this.getWeight().equals(other.getWeight()))
                && (this.getVetoPower() == null ? other.getVetoPower() == null : this.getVetoPower().equals(other.getVetoPower()))
                && (this.getAdditional() == null ? other.getAdditional() == null : this.getAdditional().equals(other.getAdditional()))
                && (this.getEnabled() == null ? other.getEnabled() == null : this.getEnabled().equals(other.getEnabled()))
                && (this.getDeleted() == null ? other.getDeleted() == null : this.getDeleted().equals(other.getDeleted()))
                && (this.getCreateTime() == null ? other.getCreateTime() == null : this.getCreateTime().equals(other.getCreateTime()))
                && (this.getUpdateTime() == null ? other.getUpdateTime() == null : this.getUpdateTime().equals(other.getUpdateTime()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getShId() == null) ? 0 : getShId().hashCode());
        result = prime * result + ((getIndicator() == null) ? 0 : getIndicator().hashCode());
        result = prime * result + ((getLevel() == null) ? 0 : getLevel().hashCode());
        result = prime * result + ((getParentId() == null) ? 0 : getParentId().hashCode());
        result = prime * result + ((getWeight() == null) ? 0 : getWeight().hashCode());
        result = prime * result + ((getVetoPower() == null) ? 0 : getVetoPower().hashCode());
        result = prime * result + ((getAdditional() == null) ? 0 : getAdditional().hashCode());
        result = prime * result + ((getEnabled() == null) ? 0 : getEnabled().hashCode());
        result = prime * result + ((getDeleted() == null) ? 0 : getDeleted().hashCode());
        result = prime * result + ((getCreateTime() == null) ? 0 : getCreateTime().hashCode());
        result = prime * result + ((getUpdateTime() == null) ? 0 : getUpdateTime().hashCode());
        return result;
    }
}