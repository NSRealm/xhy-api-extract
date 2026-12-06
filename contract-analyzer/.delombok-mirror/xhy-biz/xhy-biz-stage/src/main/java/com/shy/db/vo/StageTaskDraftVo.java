package com.shy.db.vo;

import java.io.Serializable;
import java.util.Date;

/**
 * 阶段任务草稿 VO（GET /admin/stage/instance/task/draft，以及任务清单里每个任务的 draft 字段）。
 * <p>
 * 只带回"草稿是谁、什么时候存的、提交说明是什么"这三类轻量信息；**答案结构由前端按
 * `formId + draftId` 走既有 `pageWithAnswer` 取**，与查看正式提交记录完全同一条链路。
 */
public class StageTaskDraftVo implements Serializable {
    /**
     * 草稿记录id（xhy_stage_task_submit.id，status=-1；也是表单答案的 recordId）
     */
    private Long draftId;
    /**
     * 提交说明（草稿里暂存的，提交时可沿用）
     */
    private String remark;
    /**
     * 保存人姓名快照
     */
    private String saveUserName;
    /**
     * 保存时间（取 update_time：每次覆盖保存都会刷新）
     */
    private Date saveTime;
    private static final long serialVersionUID = 1L;

    public StageTaskDraftVo() {
    }

    /**
     * 草稿记录id（xhy_stage_task_submit.id，status=-1；也是表单答案的 recordId）
     */
    public Long getDraftId() {
        return this.draftId;
    }

    /**
     * 提交说明（草稿里暂存的，提交时可沿用）
     */
    public String getRemark() {
        return this.remark;
    }

    /**
     * 保存人姓名快照
     */
    public String getSaveUserName() {
        return this.saveUserName;
    }

    /**
     * 保存时间（取 update_time：每次覆盖保存都会刷新）
     */
    public Date getSaveTime() {
        return this.saveTime;
    }

    /**
     * 草稿记录id（xhy_stage_task_submit.id，status=-1；也是表单答案的 recordId）
     */
    public void setDraftId(final Long draftId) {
        this.draftId = draftId;
    }

    /**
     * 提交说明（草稿里暂存的，提交时可沿用）
     */
    public void setRemark(final String remark) {
        this.remark = remark;
    }

    /**
     * 保存人姓名快照
     */
    public void setSaveUserName(final String saveUserName) {
        this.saveUserName = saveUserName;
    }

    /**
     * 保存时间（取 update_time：每次覆盖保存都会刷新）
     */
    public void setSaveTime(final Date saveTime) {
        this.saveTime = saveTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof StageTaskDraftVo)) return false;
        final StageTaskDraftVo other = (StageTaskDraftVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$draftId = this.getDraftId();
        final Object other$draftId = other.getDraftId();
        if (this$draftId == null ? other$draftId != null : !this$draftId.equals(other$draftId)) return false;
        final Object this$remark = this.getRemark();
        final Object other$remark = other.getRemark();
        if (this$remark == null ? other$remark != null : !this$remark.equals(other$remark)) return false;
        final Object this$saveUserName = this.getSaveUserName();
        final Object other$saveUserName = other.getSaveUserName();
        if (this$saveUserName == null ? other$saveUserName != null : !this$saveUserName.equals(other$saveUserName)) return false;
        final Object this$saveTime = this.getSaveTime();
        final Object other$saveTime = other.getSaveTime();
        if (this$saveTime == null ? other$saveTime != null : !this$saveTime.equals(other$saveTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof StageTaskDraftVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $draftId = this.getDraftId();
        result = result * PRIME + ($draftId == null ? 43 : $draftId.hashCode());
        final Object $remark = this.getRemark();
        result = result * PRIME + ($remark == null ? 43 : $remark.hashCode());
        final Object $saveUserName = this.getSaveUserName();
        result = result * PRIME + ($saveUserName == null ? 43 : $saveUserName.hashCode());
        final Object $saveTime = this.getSaveTime();
        result = result * PRIME + ($saveTime == null ? 43 : $saveTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "StageTaskDraftVo(draftId=" + this.getDraftId() + ", remark=" + this.getRemark() + ", saveUserName=" + this.getSaveUserName() + ", saveTime=" + this.getSaveTime() + ")";
    }
}
