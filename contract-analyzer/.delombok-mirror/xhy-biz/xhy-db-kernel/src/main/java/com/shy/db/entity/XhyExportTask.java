package com.shy.db.entity;

import com.alibaba.fastjson.JSONObject;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.bo.ExportTaskBo;
import com.shy.common.mybatis.typeHandler.EntityTypeHandler;
import com.shy.common.mybatis.typeHandler.JsonTypeHandler;
import org.springframework.beans.BeanUtils;
import tk.mybatis.mapper.annotation.ColumnType;
import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`xhy_export_task`")
public class XhyExportTask implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 操作人
     */
    @Column(name = "`user_id`")
    private Long userId;
    /**
     * 任务类型
     */
    @Column(name = "`type`")
    private String type;
    @Column(name = "`export_title`")
    private String exportTitle;
    /**
     * 任务状态： 0 待处理 1 处理中 2 成功 -1 失败
     */
    @Column(name = "`task_status`")
    private Integer taskStatus;
    @Column(name = "`export_type`")
    private Integer exportType;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Column(name = "`result`")
    private String result;
    @Column(name = "`error_msg`")
    private String errorMsg;
    @Column(name = "`attachment_size`")
    private Long attachmentSize;
    @Column(name = "`upload_size`")
    private Long uploadSize;
    /**
     * 请求参数
     */
    @Column(name = "`req_params`")
    private String reqParams;
    private static final long serialVersionUID = 1L;

    public ExportTaskBo trans2Bo() {
        ExportTaskBo bo = new ExportTaskBo();
        BeanUtils.copyProperties(this, bo);
        return bo;
    }

    public XhyExportTask() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 操作人
     */
    public Long getUserId() {
        return this.userId;
    }

    /**
     * 任务类型
     */
    public String getType() {
        return this.type;
    }

    public String getExportTitle() {
        return this.exportTitle;
    }

    /**
     * 任务状态： 0 待处理 1 处理中 2 成功 -1 失败
     */
    public Integer getTaskStatus() {
        return this.taskStatus;
    }

    public Integer getExportType() {
        return this.exportType;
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

    public String getResult() {
        return this.result;
    }

    public String getErrorMsg() {
        return this.errorMsg;
    }

    public Long getAttachmentSize() {
        return this.attachmentSize;
    }

    public Long getUploadSize() {
        return this.uploadSize;
    }

    /**
     * 请求参数
     */
    public String getReqParams() {
        return this.reqParams;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 操作人
     */
    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    /**
     * 任务类型
     */
    public void setType(final String type) {
        this.type = type;
    }

    public void setExportTitle(final String exportTitle) {
        this.exportTitle = exportTitle;
    }

    /**
     * 任务状态： 0 待处理 1 处理中 2 成功 -1 失败
     */
    public void setTaskStatus(final Integer taskStatus) {
        this.taskStatus = taskStatus;
    }

    public void setExportType(final Integer exportType) {
        this.exportType = exportType;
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

    public void setResult(final String result) {
        this.result = result;
    }

    public void setErrorMsg(final String errorMsg) {
        this.errorMsg = errorMsg;
    }

    public void setAttachmentSize(final Long attachmentSize) {
        this.attachmentSize = attachmentSize;
    }

    public void setUploadSize(final Long uploadSize) {
        this.uploadSize = uploadSize;
    }

    /**
     * 请求参数
     */
    public void setReqParams(final String reqParams) {
        this.reqParams = reqParams;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyExportTask)) return false;
        final XhyExportTask other = (XhyExportTask) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$taskStatus = this.getTaskStatus();
        final Object other$taskStatus = other.getTaskStatus();
        if (this$taskStatus == null ? other$taskStatus != null : !this$taskStatus.equals(other$taskStatus)) return false;
        final Object this$exportType = this.getExportType();
        final Object other$exportType = other.getExportType();
        if (this$exportType == null ? other$exportType != null : !this$exportType.equals(other$exportType)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$attachmentSize = this.getAttachmentSize();
        final Object other$attachmentSize = other.getAttachmentSize();
        if (this$attachmentSize == null ? other$attachmentSize != null : !this$attachmentSize.equals(other$attachmentSize)) return false;
        final Object this$uploadSize = this.getUploadSize();
        final Object other$uploadSize = other.getUploadSize();
        if (this$uploadSize == null ? other$uploadSize != null : !this$uploadSize.equals(other$uploadSize)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$exportTitle = this.getExportTitle();
        final Object other$exportTitle = other.getExportTitle();
        if (this$exportTitle == null ? other$exportTitle != null : !this$exportTitle.equals(other$exportTitle)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$result = this.getResult();
        final Object other$result = other.getResult();
        if (this$result == null ? other$result != null : !this$result.equals(other$result)) return false;
        final Object this$errorMsg = this.getErrorMsg();
        final Object other$errorMsg = other.getErrorMsg();
        if (this$errorMsg == null ? other$errorMsg != null : !this$errorMsg.equals(other$errorMsg)) return false;
        final Object this$reqParams = this.getReqParams();
        final Object other$reqParams = other.getReqParams();
        if (this$reqParams == null ? other$reqParams != null : !this$reqParams.equals(other$reqParams)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyExportTask;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $taskStatus = this.getTaskStatus();
        result = result * PRIME + ($taskStatus == null ? 43 : $taskStatus.hashCode());
        final Object $exportType = this.getExportType();
        result = result * PRIME + ($exportType == null ? 43 : $exportType.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $attachmentSize = this.getAttachmentSize();
        result = result * PRIME + ($attachmentSize == null ? 43 : $attachmentSize.hashCode());
        final Object $uploadSize = this.getUploadSize();
        result = result * PRIME + ($uploadSize == null ? 43 : $uploadSize.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $exportTitle = this.getExportTitle();
        result = result * PRIME + ($exportTitle == null ? 43 : $exportTitle.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $result = this.getResult();
        result = result * PRIME + ($result == null ? 43 : $result.hashCode());
        final Object $errorMsg = this.getErrorMsg();
        result = result * PRIME + ($errorMsg == null ? 43 : $errorMsg.hashCode());
        final Object $reqParams = this.getReqParams();
        result = result * PRIME + ($reqParams == null ? 43 : $reqParams.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyExportTask(id=" + this.getId() + ", shId=" + this.getShId() + ", userId=" + this.getUserId() + ", type=" + this.getType() + ", exportTitle=" + this.getExportTitle() + ", taskStatus=" + this.getTaskStatus() + ", exportType=" + this.getExportType() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", result=" + this.getResult() + ", errorMsg=" + this.getErrorMsg() + ", attachmentSize=" + this.getAttachmentSize() + ", uploadSize=" + this.getUploadSize() + ", reqParams=" + this.getReqParams() + ")";
    }
}
