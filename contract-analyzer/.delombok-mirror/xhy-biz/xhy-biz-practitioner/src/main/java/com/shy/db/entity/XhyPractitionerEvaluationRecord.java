package com.shy.db.entity;

import com.shy.common.util.CommonUtil;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Table(name = "`xhy_practitioner_evaluation_record`")
public class XhyPractitionerEvaluationRecord implements Serializable {
    /**
     * 主键
     */
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY, generator = "SELECT LAST_INSERT_ID()")
    private Long id;

    /**
     * 商会id
     */
    @Column(name = "`sh_id`")
    private Integer shId;

    /**
     * 从业人员表id
     */
    @Column(name = "`practitioner_id`")
    private Long practitionerId;

    /**
     * 从业类型表id
     */
    @Column(name = "`practitioner_type_id`")
    private Long practitionerTypeId;

    /**
     * 单位id
     */
    @Column(name = "`company_id`")
    private Long companyId;

    /**
     * 综合得分
     */
    @Column(name = "`point`")
    private Double point;

    /**
     * 评价说明
     */
    @Column(name = "`evaluation_description`")
    private String evaluationDescription;

    /**
     * 创建时间
     */
    @Column(name = "`create_time`")
    private Date createTime;

    /**
     * 更新时间
     */
    @Column(name = "`update_time`")
    private Date updateTime;

    /**
     * 逻辑删除
     */
    @Column(name = "`deleted`")
    private Boolean deleted;


    @Transient
    private String companyName;

    @Transient
    private String levelShow;

    public String getLevelShow() {
        return levelShow;
    }

    public void setLevelShow(List<XhyPractitionerEvaluationLevel> levelList) {
        if(CommonUtil.collectionIsNotNull(levelList) && point != null){
            for(XhyPractitionerEvaluationLevel item : levelList){
                if(point >= item.getMinPoint() && point <= item.getMaxPoint()){
                    this.levelShow = item.getLevelName();
                    return;
                }
            }
        }
    }

    private static final long serialVersionUID = 1L;

    /**
     * 获取主键
     *
     * @return id - 主键
     */
    public Long getId() {
        return id;
    }

    /**
     * 设置主键
     *
     * @param id 主键
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * 获取商会id
     *
     * @return sh_id - 商会id
     */
    public Integer getShId() {
        return shId;
    }

    /**
     * 设置商会id
     *
     * @param shId 商会id
     */
    public void setShId(Integer shId) {
        this.shId = shId;
    }

    /**
     * 获取从业人员表id
     *
     * @return practitioner_id - 从业人员表id
     */
    public Long getPractitionerId() {
        return practitionerId;
    }

    /**
     * 设置从业人员表id
     *
     * @param practitionerId 从业人员表id
     */
    public void setPractitionerId(Long practitionerId) {
        this.practitionerId = practitionerId;
    }

    /**
     * 获取从业类型表id
     *
     * @return practitioner_type_id - 从业类型表id
     */
    public Long getPractitionerTypeId() {
        return practitionerTypeId;
    }

    /**
     * 设置从业类型表id
     *
     * @param practitionerTypeId 从业类型表id
     */
    public void setPractitionerTypeId(Long practitionerTypeId) {
        this.practitionerTypeId = practitionerTypeId;
    }

    public Long getCompanyId() {
        return companyId;
    }

    public void setCompanyId(Long companyId) {
        this.companyId = companyId;
    }

    /**
     * 获取综合得分
     *
     * @return point - 综合得分
     */
    public Double getPoint() {
        return point;
    }

    /**
     * 设置综合得分
     *
     * @param point 综合得分
     */
    public void setPoint(Double point) {
        this.point = point;
    }

    /**
     * 获取评价说明
     *
     * @return evaluation_description - 评价说明
     */
    public String getEvaluationDescription() {
        return evaluationDescription;
    }

    /**
     * 设置评价说明
     *
     * @param evaluationDescription 评价说明
     */
    public void setEvaluationDescription(String evaluationDescription) {
        this.evaluationDescription = evaluationDescription;
    }

    /**
     * 获取创建时间
     *
     * @return create_time - 创建时间
     */
    public Date getCreateTime() {
        return createTime;
    }

    /**
     * 设置创建时间
     *
     * @param createTime 创建时间
     */
    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    /**
     * 获取更新时间
     *
     * @return update_time - 更新时间
     */
    public Date getUpdateTime() {
        return updateTime;
    }

    /**
     * 设置更新时间
     *
     * @param updateTime 更新时间
     */
    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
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

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", id=").append(id);
        sb.append(", shId=").append(shId);
        sb.append(", practitionerId=").append(practitionerId);
        sb.append(", practitionerTypeId=").append(practitionerTypeId);
        sb.append(", point=").append(point);
        sb.append(", evaluationDescription=").append(evaluationDescription);
        sb.append(", createTime=").append(createTime);
        sb.append(", updateTime=").append(updateTime);
        sb.append(", deleted=").append(deleted);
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
        XhyPractitionerEvaluationRecord other = (XhyPractitionerEvaluationRecord) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
            && (this.getShId() == null ? other.getShId() == null : this.getShId().equals(other.getShId()))
            && (this.getPractitionerId() == null ? other.getPractitionerId() == null : this.getPractitionerId().equals(other.getPractitionerId()))
            && (this.getPractitionerTypeId() == null ? other.getPractitionerTypeId() == null : this.getPractitionerTypeId().equals(other.getPractitionerTypeId()))
            && (this.getPoint() == null ? other.getPoint() == null : this.getPoint().equals(other.getPoint()))
            && (this.getEvaluationDescription() == null ? other.getEvaluationDescription() == null : this.getEvaluationDescription().equals(other.getEvaluationDescription()))
            && (this.getCreateTime() == null ? other.getCreateTime() == null : this.getCreateTime().equals(other.getCreateTime()))
            && (this.getUpdateTime() == null ? other.getUpdateTime() == null : this.getUpdateTime().equals(other.getUpdateTime()))
            && (this.getDeleted() == null ? other.getDeleted() == null : this.getDeleted().equals(other.getDeleted()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getShId() == null) ? 0 : getShId().hashCode());
        result = prime * result + ((getPractitionerId() == null) ? 0 : getPractitionerId().hashCode());
        result = prime * result + ((getPractitionerTypeId() == null) ? 0 : getPractitionerTypeId().hashCode());
        result = prime * result + ((getPoint() == null) ? 0 : getPoint().hashCode());
        result = prime * result + ((getEvaluationDescription() == null) ? 0 : getEvaluationDescription().hashCode());
        result = prime * result + ((getCreateTime() == null) ? 0 : getCreateTime().hashCode());
        result = prime * result + ((getUpdateTime() == null) ? 0 : getUpdateTime().hashCode());
        result = prime * result + ((getDeleted() == null) ? 0 : getDeleted().hashCode());
        return result;
    }
}