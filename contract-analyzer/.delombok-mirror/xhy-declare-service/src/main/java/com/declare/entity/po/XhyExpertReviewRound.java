package com.declare.entity.po;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 专家评审轮次（对应流程节点上的一次评审/会签/终评周期）。
 *
 * @see com.shy.common.enums.ExpertReviewRoundStatus 轮次状态
 */
@TableName("xhy_expert_review_round")
public class XhyExpertReviewRound implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 主键（雪花）
     */
    private Long id;
    /**
     * 商会 id
     */
    private Integer shId;
    /**
     * 申报主题 id
     */
    private Long declareId;
    /**
     * 申报记录 id，对应 process.subject_id
     */
    private Long recordId;
    /**
     * 流程实例 id
     */
    private Long processId;
    /**
     * 流程节点 id
     */
    private Long nodeId;
    /**
     * 节点类型：expertComment / expertSign / expertAudit / finalComment
     */
    private String nodeType;
    /**
     * 分配的专家组 id
     */
    private Long groupId;
    /**
     * 节点评审表单 id
     */
    private Long formId;
    /**
     * 轮次状态：0=已分配 1=进行中 2=已结束 3=已取消
     */
    private Integer status;
    /**
     * 轮次汇总分（expertComment/expertSign/expertAudit 有，终评无）
     */
    private BigDecimal summaryScore;
    /**
     * 会审给出的评审结果id
     */
    private Long resultTypeId;
    /**
     * 评审结果展示名
     */
    private String resultLabel;
    /**
     * 分配专家组时间
     */
    private Date assignedAt;
    /**
     * 流程进入该节点、轮次打开时间
     */
    private Date openedAt;
    /**
     * 秘书处结束轮次时间
     */
    private Date closedAt;
    /**
     * 结束操作人 userId
     */
    private Long closedBy;
    /**
     * 结束备注
     */
    private String closeRemark;
    private Date createTime;
    private Date updateTime;
    @TableLogic
    private Boolean deleted;

    /**
     * 主键（雪花）
     */
    public Long getId() {
        return this.id;
    }

    /**
     * 商会 id
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 申报主题 id
     */
    public Long getDeclareId() {
        return this.declareId;
    }

    /**
     * 申报记录 id，对应 process.subject_id
     */
    public Long getRecordId() {
        return this.recordId;
    }

    /**
     * 流程实例 id
     */
    public Long getProcessId() {
        return this.processId;
    }

    /**
     * 流程节点 id
     */
    public Long getNodeId() {
        return this.nodeId;
    }

    /**
     * 节点类型：expertComment / expertSign / expertAudit / finalComment
     */
    public String getNodeType() {
        return this.nodeType;
    }

    /**
     * 分配的专家组 id
     */
    public Long getGroupId() {
        return this.groupId;
    }

    /**
     * 节点评审表单 id
     */
    public Long getFormId() {
        return this.formId;
    }

    /**
     * 轮次状态：0=已分配 1=进行中 2=已结束 3=已取消
     */
    public Integer getStatus() {
        return this.status;
    }

    /**
     * 轮次汇总分（expertComment/expertSign/expertAudit 有，终评无）
     */
    public BigDecimal getSummaryScore() {
        return this.summaryScore;
    }

    /**
     * 会审给出的评审结果id
     */
    public Long getResultTypeId() {
        return this.resultTypeId;
    }

    /**
     * 评审结果展示名
     */
    public String getResultLabel() {
        return this.resultLabel;
    }

    /**
     * 分配专家组时间
     */
    public Date getAssignedAt() {
        return this.assignedAt;
    }

    /**
     * 流程进入该节点、轮次打开时间
     */
    public Date getOpenedAt() {
        return this.openedAt;
    }

    /**
     * 秘书处结束轮次时间
     */
    public Date getClosedAt() {
        return this.closedAt;
    }

    /**
     * 结束操作人 userId
     */
    public Long getClosedBy() {
        return this.closedBy;
    }

    /**
     * 结束备注
     */
    public String getCloseRemark() {
        return this.closeRemark;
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
     * 主键（雪花）
     */
    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 商会 id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 申报主题 id
     */
    public void setDeclareId(final Long declareId) {
        this.declareId = declareId;
    }

    /**
     * 申报记录 id，对应 process.subject_id
     */
    public void setRecordId(final Long recordId) {
        this.recordId = recordId;
    }

    /**
     * 流程实例 id
     */
    public void setProcessId(final Long processId) {
        this.processId = processId;
    }

    /**
     * 流程节点 id
     */
    public void setNodeId(final Long nodeId) {
        this.nodeId = nodeId;
    }

    /**
     * 节点类型：expertComment / expertSign / expertAudit / finalComment
     */
    public void setNodeType(final String nodeType) {
        this.nodeType = nodeType;
    }

    /**
     * 分配的专家组 id
     */
    public void setGroupId(final Long groupId) {
        this.groupId = groupId;
    }

    /**
     * 节点评审表单 id
     */
    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    /**
     * 轮次状态：0=已分配 1=进行中 2=已结束 3=已取消
     */
    public void setStatus(final Integer status) {
        this.status = status;
    }

    /**
     * 轮次汇总分（expertComment/expertSign/expertAudit 有，终评无）
     */
    public void setSummaryScore(final BigDecimal summaryScore) {
        this.summaryScore = summaryScore;
    }

    /**
     * 会审给出的评审结果id
     */
    public void setResultTypeId(final Long resultTypeId) {
        this.resultTypeId = resultTypeId;
    }

    /**
     * 评审结果展示名
     */
    public void setResultLabel(final String resultLabel) {
        this.resultLabel = resultLabel;
    }

    /**
     * 分配专家组时间
     */
    public void setAssignedAt(final Date assignedAt) {
        this.assignedAt = assignedAt;
    }

    /**
     * 流程进入该节点、轮次打开时间
     */
    public void setOpenedAt(final Date openedAt) {
        this.openedAt = openedAt;
    }

    /**
     * 秘书处结束轮次时间
     */
    public void setClosedAt(final Date closedAt) {
        this.closedAt = closedAt;
    }

    /**
     * 结束操作人 userId
     */
    public void setClosedBy(final Long closedBy) {
        this.closedBy = closedBy;
    }

    /**
     * 结束备注
     */
    public void setCloseRemark(final String closeRemark) {
        this.closeRemark = closeRemark;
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
}
