package com.shy.db.entity;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`zp_subscribe_template`")
public class TkSubscribeTemplate implements Serializable {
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
    @NotNull(message = "商会id必传")
    private Integer shId;

    /**
     * 1-申请结果通知，2-活动报名结果通知，3-会员名片发消息
     */
    @Column(name = "`scenario_id`")
    @NotNull(message = "scenarioId必传")
    private Integer scenarioId;

    /**
     * 应用场景名称
     */
    @Column(name = "`scenairo_name`")
    private String scenairoName;

    /**
     * 订阅推送消息模板id
     */
    @Column(name = "`template_id`")
    @NotBlank(message = "模板消息id必传")
    private String templateId;

    /**
     * 1-一次性订阅消息，2-长期性订阅消息
     */
    @Column(name = "`template_type`")
    private Integer templateType;

    /**
     * 模板详情内容参数
     */
    @Column(name = "`template_params`")
    private String templateParams;

    /**
     * 模板编号
     */
    @Column(name = "`template_no`")
    private String templateNo;

    /**
     * 模板标题
     */
    @Column(name = "`template_title`")
    private String templateTitle;

    /**
     * 模板类目
     */
    @Column(name = "`template_category`")
    private String templateCategory;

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
     * 跳转页面路径
     */
    @Column(name = "`page`")
    private String page;

    private static final long serialVersionUID = 1L;

    /**
     * 获取主键
     *
     * @return id - 主键
     */
    public Integer getId() {
        return id;
    }

    /**
     * 设置主键
     *
     * @param id 主键
     */
    public void setId(Integer id) {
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
     * 获取1-申请结果通知，2-活动报名结果通知，3-会员名片发消息
     *
     * @return scenario_id - 1-申请结果通知，2-活动报名结果通知，3-会员名片发消息
     */
    public Integer getScenarioId() {
        return scenarioId;
    }

    /**
     * 设置1-申请结果通知，2-活动报名结果通知，3-会员名片发消息
     *
     * @param scenarioId 1-申请结果通知，2-活动报名结果通知，3-会员名片发消息
     */
    public void setScenarioId(Integer scenarioId) {
        this.scenarioId = scenarioId;
    }

    /**
     * 获取应用场景名称
     *
     * @return scenairo_name - 应用场景名称
     */
    public String getScenairoName() {
        return scenairoName;
    }

    /**
     * 设置应用场景名称
     *
     * @param scenairoName 应用场景名称
     */
    public void setScenairoName(String scenairoName) {
        this.scenairoName = scenairoName;
    }

    /**
     * 获取订阅推送消息模板id
     *
     * @return template_id - 订阅推送消息模板id
     */
    public String getTemplateId() {
        return templateId;
    }

    /**
     * 设置订阅推送消息模板id
     *
     * @param templateId 订阅推送消息模板id
     */
    public void setTemplateId(String templateId) {
        this.templateId = templateId;
    }

    /**
     * 获取1-一次性订阅消息，2-长期性订阅消息
     *
     * @return template_type - 1-一次性订阅消息，2-长期性订阅消息
     */
    public Integer getTemplateType() {
        return templateType;
    }

    /**
     * 设置1-一次性订阅消息，2-长期性订阅消息
     *
     * @param templateType 1-一次性订阅消息，2-长期性订阅消息
     */
    public void setTemplateType(Integer templateType) {
        this.templateType = templateType;
    }

    /**
     * 获取模板详情内容参数
     *
     * @return template_params - 模板详情内容参数
     */
    public String getTemplateParams() {
        return templateParams;
    }

    /**
     * 设置模板详情内容参数
     *
     * @param templateParams 模板详情内容参数
     */
    public void setTemplateParams(String templateParams) {
        this.templateParams = templateParams;
    }

    /**
     * 获取模板编号
     *
     * @return template_no - 模板编号
     */
    public String getTemplateNo() {
        return templateNo;
    }

    /**
     * 设置模板编号
     *
     * @param templateNo 模板编号
     */
    public void setTemplateNo(String templateNo) {
        this.templateNo = templateNo;
    }

    /**
     * 获取模板标题
     *
     * @return template_title - 模板标题
     */
    public String getTemplateTitle() {
        return templateTitle;
    }

    /**
     * 设置模板标题
     *
     * @param templateTitle 模板标题
     */
    public void setTemplateTitle(String templateTitle) {
        this.templateTitle = templateTitle;
    }

    /**
     * 获取模板类目
     *
     * @return template_category - 模板类目
     */
    public String getTemplateCategory() {
        return templateCategory;
    }

    /**
     * 设置模板类目
     *
     * @param templateCategory 模板类目
     */
    public void setTemplateCategory(String templateCategory) {
        this.templateCategory = templateCategory;
    }

    /**
     * 获取是否软删除1表示删除
     *
     * @return deleted - 是否软删除1表示删除
     */
    public Integer getDeleted() {
        return deleted;
    }

    /**
     * 设置是否软删除1表示删除
     *
     * @param deleted 是否软删除1表示删除
     */
    public void setDeleted(Integer deleted) {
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
     * @return create_user
     */
    public String getCreateUser() {
        return createUser;
    }

    /**
     * @param createUser
     */
    public void setCreateUser(String createUser) {
        this.createUser = createUser;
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

    /**
     * @return update_user
     */
    public String getUpdateUser() {
        return updateUser;
    }

    /**
     * @param updateUser
     */
    public void setUpdateUser(String updateUser) {
        this.updateUser = updateUser;
    }

    /**
     * 获取跳转页面路径
     *
     * @return page - 跳转页面路径
     */
    public String getPage() {
        return page;
    }

    /**
     * 设置跳转页面路径
     *
     * @param page 跳转页面路径
     */
    public void setPage(String page) {
        this.page = page;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", id=").append(id);
        sb.append(", shId=").append(shId);
        sb.append(", scenarioId=").append(scenarioId);
        sb.append(", scenairoName=").append(scenairoName);
        sb.append(", templateId=").append(templateId);
        sb.append(", templateType=").append(templateType);
        sb.append(", templateParams=").append(templateParams);
        sb.append(", templateNo=").append(templateNo);
        sb.append(", templateTitle=").append(templateTitle);
        sb.append(", templateCategory=").append(templateCategory);
        sb.append(", deleted=").append(deleted);
        sb.append(", createTime=").append(createTime);
        sb.append(", createUser=").append(createUser);
        sb.append(", updateTime=").append(updateTime);
        sb.append(", updateUser=").append(updateUser);
        sb.append(", page=").append(page);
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
        TkSubscribeTemplate other = (TkSubscribeTemplate) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
                && (this.getShId() == null ? other.getShId() == null : this.getShId().equals(other.getShId()))
                && (this.getScenarioId() == null ? other.getScenarioId() == null : this.getScenarioId().equals(other.getScenarioId()))
                && (this.getScenairoName() == null ? other.getScenairoName() == null : this.getScenairoName().equals(other.getScenairoName()))
                && (this.getTemplateId() == null ? other.getTemplateId() == null : this.getTemplateId().equals(other.getTemplateId()))
                && (this.getTemplateType() == null ? other.getTemplateType() == null : this.getTemplateType().equals(other.getTemplateType()))
                && (this.getTemplateParams() == null ? other.getTemplateParams() == null : this.getTemplateParams().equals(other.getTemplateParams()))
                && (this.getTemplateNo() == null ? other.getTemplateNo() == null : this.getTemplateNo().equals(other.getTemplateNo()))
                && (this.getTemplateTitle() == null ? other.getTemplateTitle() == null : this.getTemplateTitle().equals(other.getTemplateTitle()))
                && (this.getTemplateCategory() == null ? other.getTemplateCategory() == null : this.getTemplateCategory().equals(other.getTemplateCategory()))
                && (this.getDeleted() == null ? other.getDeleted() == null : this.getDeleted().equals(other.getDeleted()))
                && (this.getCreateTime() == null ? other.getCreateTime() == null : this.getCreateTime().equals(other.getCreateTime()))
                && (this.getCreateUser() == null ? other.getCreateUser() == null : this.getCreateUser().equals(other.getCreateUser()))
                && (this.getUpdateTime() == null ? other.getUpdateTime() == null : this.getUpdateTime().equals(other.getUpdateTime()))
                && (this.getUpdateUser() == null ? other.getUpdateUser() == null : this.getUpdateUser().equals(other.getUpdateUser()))
                && (this.getPage() == null ? other.getPage() == null : this.getPage().equals(other.getPage()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getShId() == null) ? 0 : getShId().hashCode());
        result = prime * result + ((getScenarioId() == null) ? 0 : getScenarioId().hashCode());
        result = prime * result + ((getScenairoName() == null) ? 0 : getScenairoName().hashCode());
        result = prime * result + ((getTemplateId() == null) ? 0 : getTemplateId().hashCode());
        result = prime * result + ((getTemplateType() == null) ? 0 : getTemplateType().hashCode());
        result = prime * result + ((getTemplateParams() == null) ? 0 : getTemplateParams().hashCode());
        result = prime * result + ((getTemplateNo() == null) ? 0 : getTemplateNo().hashCode());
        result = prime * result + ((getTemplateTitle() == null) ? 0 : getTemplateTitle().hashCode());
        result = prime * result + ((getTemplateCategory() == null) ? 0 : getTemplateCategory().hashCode());
        result = prime * result + ((getDeleted() == null) ? 0 : getDeleted().hashCode());
        result = prime * result + ((getCreateTime() == null) ? 0 : getCreateTime().hashCode());
        result = prime * result + ((getCreateUser() == null) ? 0 : getCreateUser().hashCode());
        result = prime * result + ((getUpdateTime() == null) ? 0 : getUpdateTime().hashCode());
        result = prime * result + ((getUpdateUser() == null) ? 0 : getUpdateUser().hashCode());
        result = prime * result + ((getPage() == null) ? 0 : getPage().hashCode());
        return result;
    }
}