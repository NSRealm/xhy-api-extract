package com.info.entity.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.util.Date;

/**
 * 文章审校任务。一次审校一行，问题列表在 result_json，列表查询不读该列。
 */
@TableName("xhy_article_proofread_task")
public class XhyArticleProofreadTask implements Serializable {
    private static final long serialVersionUID = 1L;
    @TableId(value = "id", type = IdType.INPUT)
    private Long id;
    private Integer shId;
    private Integer articleId;
    /**
     * 1编辑页同步 2编辑页超长转异步 3列表批量异步
     */
    private Integer triggerType;
    private String vendor;
    private String vendorJobId;
    /**
     * 0待提交 1处理中 2完成 3失败
     */
    private Integer status;
    private Integer pollCount;
    private Date nextPollTime;
    private Integer charCount;
    private Integer itemCount;
    private String resultJson;
    private Long operatorId;
    private String operatorName;
    private String failMessage;
    private Date createTime;
    private Date updateTime;
    @TableLogic
    private Boolean deleted;

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Integer getArticleId() {
        return this.articleId;
    }

    /**
     * 1编辑页同步 2编辑页超长转异步 3列表批量异步
     */
    public Integer getTriggerType() {
        return this.triggerType;
    }

    public String getVendor() {
        return this.vendor;
    }

    public String getVendorJobId() {
        return this.vendorJobId;
    }

    /**
     * 0待提交 1处理中 2完成 3失败
     */
    public Integer getStatus() {
        return this.status;
    }

    public Integer getPollCount() {
        return this.pollCount;
    }

    public Date getNextPollTime() {
        return this.nextPollTime;
    }

    public Integer getCharCount() {
        return this.charCount;
    }

    public Integer getItemCount() {
        return this.itemCount;
    }

    public String getResultJson() {
        return this.resultJson;
    }

    public Long getOperatorId() {
        return this.operatorId;
    }

    public String getOperatorName() {
        return this.operatorName;
    }

    public String getFailMessage() {
        return this.failMessage;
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

    public void setArticleId(final Integer articleId) {
        this.articleId = articleId;
    }

    /**
     * 1编辑页同步 2编辑页超长转异步 3列表批量异步
     */
    public void setTriggerType(final Integer triggerType) {
        this.triggerType = triggerType;
    }

    public void setVendor(final String vendor) {
        this.vendor = vendor;
    }

    public void setVendorJobId(final String vendorJobId) {
        this.vendorJobId = vendorJobId;
    }

    /**
     * 0待提交 1处理中 2完成 3失败
     */
    public void setStatus(final Integer status) {
        this.status = status;
    }

    public void setPollCount(final Integer pollCount) {
        this.pollCount = pollCount;
    }

    public void setNextPollTime(final Date nextPollTime) {
        this.nextPollTime = nextPollTime;
    }

    public void setCharCount(final Integer charCount) {
        this.charCount = charCount;
    }

    public void setItemCount(final Integer itemCount) {
        this.itemCount = itemCount;
    }

    public void setResultJson(final String resultJson) {
        this.resultJson = resultJson;
    }

    public void setOperatorId(final Long operatorId) {
        this.operatorId = operatorId;
    }

    public void setOperatorName(final String operatorName) {
        this.operatorName = operatorName;
    }

    public void setFailMessage(final String failMessage) {
        this.failMessage = failMessage;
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
