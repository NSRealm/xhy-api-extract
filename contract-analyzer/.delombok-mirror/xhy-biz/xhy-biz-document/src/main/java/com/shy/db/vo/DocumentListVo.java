package com.shy.db.vo;

import com.shy.common.bo.ProcessUserInfoBo;
import java.util.Date;

/**
 * 公文列表项（发文列表 / 我的申请记录共用）。
 * <p>
 * 继承 {@link ProcessUserInfoBo} 是为了直接复用
 * {@code ProcessApplicationService#setProcessUser(Integer, List)} 批量灌入 {@code ProcessUserBo}：
 * 「当前环节」取 {@code processUserBo.name}，本表不冗余任何流程状态。
 */
public class DocumentListVo extends ProcessUserInfoBo {
    private Long id;
    private String docNo;
    private String title;
    /**
     * 0草稿 1签发中 2已签发 3已拒绝 4盖章中 5盖章失败
     */
    private Integer status;
    /**
     * 签发时间（status=2 时有值）
     */
    private Date issueTime;
    /**
     * 提交时间口径（申请记录列使用）
     */
    private Date createTime;
    /**
     * 是否已出定稿 PDF：列表据此显示「重新生成」入口
     */
    private Boolean hasPdf;
    /**
     * 盖章件地址：二期列表用它区分「已签发已盖章 / 已签发未盖章」
     */
    private String sealPdfUrl;
    /**
     * 拟稿人用户ID：前端据此判断「编辑/删除（草稿且本人）」是否显示。
     * 列表行必须带上，否则前端只能拿「草稿只有本人可见」间接推断。
     */
    private Long applyUser;

    public DocumentListVo() {
    }

    public Long getId() {
        return this.id;
    }

    public String getDocNo() {
        return this.docNo;
    }

    public String getTitle() {
        return this.title;
    }

    /**
     * 0草稿 1签发中 2已签发 3已拒绝 4盖章中 5盖章失败
     */
    public Integer getStatus() {
        return this.status;
    }

    /**
     * 签发时间（status=2 时有值）
     */
    public Date getIssueTime() {
        return this.issueTime;
    }

    /**
     * 提交时间口径（申请记录列使用）
     */
    public Date getCreateTime() {
        return this.createTime;
    }

    /**
     * 是否已出定稿 PDF：列表据此显示「重新生成」入口
     */
    public Boolean getHasPdf() {
        return this.hasPdf;
    }

    /**
     * 盖章件地址：二期列表用它区分「已签发已盖章 / 已签发未盖章」
     */
    public String getSealPdfUrl() {
        return this.sealPdfUrl;
    }

    /**
     * 拟稿人用户ID：前端据此判断「编辑/删除（草稿且本人）」是否显示。
     * 列表行必须带上，否则前端只能拿「草稿只有本人可见」间接推断。
     */
    public Long getApplyUser() {
        return this.applyUser;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setDocNo(final String docNo) {
        this.docNo = docNo;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    /**
     * 0草稿 1签发中 2已签发 3已拒绝 4盖章中 5盖章失败
     */
    public void setStatus(final Integer status) {
        this.status = status;
    }

    /**
     * 签发时间（status=2 时有值）
     */
    public void setIssueTime(final Date issueTime) {
        this.issueTime = issueTime;
    }

    /**
     * 提交时间口径（申请记录列使用）
     */
    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    /**
     * 是否已出定稿 PDF：列表据此显示「重新生成」入口
     */
    public void setHasPdf(final Boolean hasPdf) {
        this.hasPdf = hasPdf;
    }

    /**
     * 盖章件地址：二期列表用它区分「已签发已盖章 / 已签发未盖章」
     */
    public void setSealPdfUrl(final String sealPdfUrl) {
        this.sealPdfUrl = sealPdfUrl;
    }

    /**
     * 拟稿人用户ID：前端据此判断「编辑/删除（草稿且本人）」是否显示。
     * 列表行必须带上，否则前端只能拿「草稿只有本人可见」间接推断。
     */
    public void setApplyUser(final Long applyUser) {
        this.applyUser = applyUser;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof DocumentListVo)) return false;
        final DocumentListVo other = (DocumentListVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$status = this.getStatus();
        final Object other$status = other.getStatus();
        if (this$status == null ? other$status != null : !this$status.equals(other$status)) return false;
        final Object this$hasPdf = this.getHasPdf();
        final Object other$hasPdf = other.getHasPdf();
        if (this$hasPdf == null ? other$hasPdf != null : !this$hasPdf.equals(other$hasPdf)) return false;
        final Object this$applyUser = this.getApplyUser();
        final Object other$applyUser = other.getApplyUser();
        if (this$applyUser == null ? other$applyUser != null : !this$applyUser.equals(other$applyUser)) return false;
        final Object this$docNo = this.getDocNo();
        final Object other$docNo = other.getDocNo();
        if (this$docNo == null ? other$docNo != null : !this$docNo.equals(other$docNo)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$issueTime = this.getIssueTime();
        final Object other$issueTime = other.getIssueTime();
        if (this$issueTime == null ? other$issueTime != null : !this$issueTime.equals(other$issueTime)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$sealPdfUrl = this.getSealPdfUrl();
        final Object other$sealPdfUrl = other.getSealPdfUrl();
        if (this$sealPdfUrl == null ? other$sealPdfUrl != null : !this$sealPdfUrl.equals(other$sealPdfUrl)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof DocumentListVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $status = this.getStatus();
        result = result * PRIME + ($status == null ? 43 : $status.hashCode());
        final Object $hasPdf = this.getHasPdf();
        result = result * PRIME + ($hasPdf == null ? 43 : $hasPdf.hashCode());
        final Object $applyUser = this.getApplyUser();
        result = result * PRIME + ($applyUser == null ? 43 : $applyUser.hashCode());
        final Object $docNo = this.getDocNo();
        result = result * PRIME + ($docNo == null ? 43 : $docNo.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $issueTime = this.getIssueTime();
        result = result * PRIME + ($issueTime == null ? 43 : $issueTime.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $sealPdfUrl = this.getSealPdfUrl();
        result = result * PRIME + ($sealPdfUrl == null ? 43 : $sealPdfUrl.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "DocumentListVo(id=" + this.getId() + ", docNo=" + this.getDocNo() + ", title=" + this.getTitle() + ", status=" + this.getStatus() + ", issueTime=" + this.getIssueTime() + ", createTime=" + this.getCreateTime() + ", hasPdf=" + this.getHasPdf() + ", sealPdfUrl=" + this.getSealPdfUrl() + ", applyUser=" + this.getApplyUser() + ")";
    }
}
