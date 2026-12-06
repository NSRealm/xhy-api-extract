package com.shy.db.vo;

import com.shy.common.util.COSClientUtils;
import java.util.Date;

/**
 * @author zhaoli
 */
public class ExportTaskVo {
    private Long id;
    private Integer shId;
    /**
     * 操作人
     */
    private Long userId;
    /**
     * 任务类型
     */
    private String type;
    private String exportTitle;
    private String operator;
    private Long attachmentSize;
    private Long uploadSize;
    private String attachmentSizeShow;
    private String uploadSizeShow;
    /**
     * 任务状态： 0 待处理 1 成功 -1 失败
     */
    private Integer taskStatus;
    private String result;
    private String errorMsg;
    private Date createTime;
    private Date updateTime;

    public String getAttachmentSizeShow() {
        return COSClientUtils.getFileSizeShow(attachmentSize);
    }

    public String getUploadSizeShow() {
        return COSClientUtils.getFileSizeShow(uploadSize);
    }

    public ExportTaskVo() {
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

    public String getOperator() {
        return this.operator;
    }

    public Long getAttachmentSize() {
        return this.attachmentSize;
    }

    public Long getUploadSize() {
        return this.uploadSize;
    }

    /**
     * 任务状态： 0 待处理 1 成功 -1 失败
     */
    public Integer getTaskStatus() {
        return this.taskStatus;
    }

    public String getResult() {
        return this.result;
    }

    public String getErrorMsg() {
        return this.errorMsg;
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

    public void setOperator(final String operator) {
        this.operator = operator;
    }

    public void setAttachmentSize(final Long attachmentSize) {
        this.attachmentSize = attachmentSize;
    }

    public void setUploadSize(final Long uploadSize) {
        this.uploadSize = uploadSize;
    }

    public void setAttachmentSizeShow(final String attachmentSizeShow) {
        this.attachmentSizeShow = attachmentSizeShow;
    }

    public void setUploadSizeShow(final String uploadSizeShow) {
        this.uploadSizeShow = uploadSizeShow;
    }

    /**
     * 任务状态： 0 待处理 1 成功 -1 失败
     */
    public void setTaskStatus(final Integer taskStatus) {
        this.taskStatus = taskStatus;
    }

    public void setResult(final String result) {
        this.result = result;
    }

    public void setErrorMsg(final String errorMsg) {
        this.errorMsg = errorMsg;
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
        if (!(o instanceof ExportTaskVo)) return false;
        final ExportTaskVo other = (ExportTaskVo) o;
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
        final Object this$attachmentSize = this.getAttachmentSize();
        final Object other$attachmentSize = other.getAttachmentSize();
        if (this$attachmentSize == null ? other$attachmentSize != null : !this$attachmentSize.equals(other$attachmentSize)) return false;
        final Object this$uploadSize = this.getUploadSize();
        final Object other$uploadSize = other.getUploadSize();
        if (this$uploadSize == null ? other$uploadSize != null : !this$uploadSize.equals(other$uploadSize)) return false;
        final Object this$taskStatus = this.getTaskStatus();
        final Object other$taskStatus = other.getTaskStatus();
        if (this$taskStatus == null ? other$taskStatus != null : !this$taskStatus.equals(other$taskStatus)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$exportTitle = this.getExportTitle();
        final Object other$exportTitle = other.getExportTitle();
        if (this$exportTitle == null ? other$exportTitle != null : !this$exportTitle.equals(other$exportTitle)) return false;
        final Object this$operator = this.getOperator();
        final Object other$operator = other.getOperator();
        if (this$operator == null ? other$operator != null : !this$operator.equals(other$operator)) return false;
        final Object this$attachmentSizeShow = this.getAttachmentSizeShow();
        final Object other$attachmentSizeShow = other.getAttachmentSizeShow();
        if (this$attachmentSizeShow == null ? other$attachmentSizeShow != null : !this$attachmentSizeShow.equals(other$attachmentSizeShow)) return false;
        final Object this$uploadSizeShow = this.getUploadSizeShow();
        final Object other$uploadSizeShow = other.getUploadSizeShow();
        if (this$uploadSizeShow == null ? other$uploadSizeShow != null : !this$uploadSizeShow.equals(other$uploadSizeShow)) return false;
        final Object this$result = this.getResult();
        final Object other$result = other.getResult();
        if (this$result == null ? other$result != null : !this$result.equals(other$result)) return false;
        final Object this$errorMsg = this.getErrorMsg();
        final Object other$errorMsg = other.getErrorMsg();
        if (this$errorMsg == null ? other$errorMsg != null : !this$errorMsg.equals(other$errorMsg)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ExportTaskVo;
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
        final Object $attachmentSize = this.getAttachmentSize();
        result = result * PRIME + ($attachmentSize == null ? 43 : $attachmentSize.hashCode());
        final Object $uploadSize = this.getUploadSize();
        result = result * PRIME + ($uploadSize == null ? 43 : $uploadSize.hashCode());
        final Object $taskStatus = this.getTaskStatus();
        result = result * PRIME + ($taskStatus == null ? 43 : $taskStatus.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $exportTitle = this.getExportTitle();
        result = result * PRIME + ($exportTitle == null ? 43 : $exportTitle.hashCode());
        final Object $operator = this.getOperator();
        result = result * PRIME + ($operator == null ? 43 : $operator.hashCode());
        final Object $attachmentSizeShow = this.getAttachmentSizeShow();
        result = result * PRIME + ($attachmentSizeShow == null ? 43 : $attachmentSizeShow.hashCode());
        final Object $uploadSizeShow = this.getUploadSizeShow();
        result = result * PRIME + ($uploadSizeShow == null ? 43 : $uploadSizeShow.hashCode());
        final Object $result = this.getResult();
        result = result * PRIME + ($result == null ? 43 : $result.hashCode());
        final Object $errorMsg = this.getErrorMsg();
        result = result * PRIME + ($errorMsg == null ? 43 : $errorMsg.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ExportTaskVo(id=" + this.getId() + ", shId=" + this.getShId() + ", userId=" + this.getUserId() + ", type=" + this.getType() + ", exportTitle=" + this.getExportTitle() + ", operator=" + this.getOperator() + ", attachmentSize=" + this.getAttachmentSize() + ", uploadSize=" + this.getUploadSize() + ", attachmentSizeShow=" + this.getAttachmentSizeShow() + ", uploadSizeShow=" + this.getUploadSizeShow() + ", taskStatus=" + this.getTaskStatus() + ", result=" + this.getResult() + ", errorMsg=" + this.getErrorMsg() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ")";
    }
}
