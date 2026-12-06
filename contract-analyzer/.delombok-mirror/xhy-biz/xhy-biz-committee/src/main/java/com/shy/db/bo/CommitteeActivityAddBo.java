package com.shy.db.bo;

import com.shy.common.bo.FormPageBo;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * 发起活动入参（POST /admin/committeeActivity/add，JSON body）：
 * 申请表单（taskId / formId）由服务端按**该主题的阶段配置**取"第一个阶段的第一张任务"，前端只提交答案，
 * 不传 taskId；topicId 必填（决定用哪套阶段配置与申请表单，同时是阶段实例的配置归属）。
 * pages 直接复用表单模块的 {@link FormPageBo}（前端渲染链路与既有表单一致）。
 */
public class CommitteeActivityAddBo implements Serializable {
    /**
     * 所属申报主题id（必填：主题未上线/已过截止时间会被后端拒绝）
     */
    @NotNull(message = "主题不能为空！")
    private Long topicId;
    /**
     * 申请说明（选填；为空时后端使用默认提交说明）
     */
    private String remark;
    /**
     * 申请表单各页答案
     */
    @Valid
    @NotNull(message = "表单答案不能为空！")
    private List<FormPageBo> pages;
    private static final long serialVersionUID = 1L;

    public CommitteeActivityAddBo() {
    }

    /**
     * 所属申报主题id（必填：主题未上线/已过截止时间会被后端拒绝）
     */
    public Long getTopicId() {
        return this.topicId;
    }

    /**
     * 申请说明（选填；为空时后端使用默认提交说明）
     */
    public String getRemark() {
        return this.remark;
    }

    /**
     * 申请表单各页答案
     */
    public List<FormPageBo> getPages() {
        return this.pages;
    }

    /**
     * 所属申报主题id（必填：主题未上线/已过截止时间会被后端拒绝）
     */
    public void setTopicId(final Long topicId) {
        this.topicId = topicId;
    }

    /**
     * 申请说明（选填；为空时后端使用默认提交说明）
     */
    public void setRemark(final String remark) {
        this.remark = remark;
    }

    /**
     * 申请表单各页答案
     */
    public void setPages(final List<FormPageBo> pages) {
        this.pages = pages;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CommitteeActivityAddBo)) return false;
        final CommitteeActivityAddBo other = (CommitteeActivityAddBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$topicId = this.getTopicId();
        final Object other$topicId = other.getTopicId();
        if (this$topicId == null ? other$topicId != null : !this$topicId.equals(other$topicId)) return false;
        final Object this$remark = this.getRemark();
        final Object other$remark = other.getRemark();
        if (this$remark == null ? other$remark != null : !this$remark.equals(other$remark)) return false;
        final Object this$pages = this.getPages();
        final Object other$pages = other.getPages();
        if (this$pages == null ? other$pages != null : !this$pages.equals(other$pages)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CommitteeActivityAddBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $topicId = this.getTopicId();
        result = result * PRIME + ($topicId == null ? 43 : $topicId.hashCode());
        final Object $remark = this.getRemark();
        result = result * PRIME + ($remark == null ? 43 : $remark.hashCode());
        final Object $pages = this.getPages();
        result = result * PRIME + ($pages == null ? 43 : $pages.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CommitteeActivityAddBo(topicId=" + this.getTopicId() + ", remark=" + this.getRemark() + ", pages=" + this.getPages() + ")";
    }
}
