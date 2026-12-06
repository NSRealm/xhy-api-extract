package com.shy.db.entity;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;

@Table(name = "`xhy_branch_progress`")
public class XhyBranchProgress implements Serializable {

    /**
     * 新增历程时的校验组
     */
    public interface AddBranchProgressGroup {
    }


    /**
     * 编辑历程时的校验组
     */
    public interface UpdateBranchProgressGroup {
    }

    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @NotNull(message = "历程id不能为空", groups = UpdateBranchProgressGroup.class)
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    @Column(name = "`branch_id`")
    @NotNull(message = "branchId不能为空", groups = AddBranchProgressGroup.class)
    private Integer branchId;
    @Column(name = "`content`")
    @NotBlank(message = "内容不能为空", groups = {AddBranchProgressGroup.class, UpdateBranchProgressGroup.class})
    private String content;
    @Column(name = "`attachments`")
    private String attachments;
    @Column(name = "`occur_time`")
    @NotNull(message = "发生时间不能为空", groups = {AddBranchProgressGroup.class, UpdateBranchProgressGroup.class})
    private Date occurTime;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    private static final long serialVersionUID = 1L;

    public XhyBranchProgress() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Integer getBranchId() {
        return this.branchId;
    }

    public String getContent() {
        return this.content;
    }

    public String getAttachments() {
        return this.attachments;
    }

    public Date getOccurTime() {
        return this.occurTime;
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

    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    public void setContent(final String content) {
        this.content = content;
    }

    public void setAttachments(final String attachments) {
        this.attachments = attachments;
    }

    public void setOccurTime(final Date occurTime) {
        this.occurTime = occurTime;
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

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyBranchProgress)) return false;
        final XhyBranchProgress other = (XhyBranchProgress) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$content = this.getContent();
        final Object other$content = other.getContent();
        if (this$content == null ? other$content != null : !this$content.equals(other$content)) return false;
        final Object this$attachments = this.getAttachments();
        final Object other$attachments = other.getAttachments();
        if (this$attachments == null ? other$attachments != null : !this$attachments.equals(other$attachments)) return false;
        final Object this$occurTime = this.getOccurTime();
        final Object other$occurTime = other.getOccurTime();
        if (this$occurTime == null ? other$occurTime != null : !this$occurTime.equals(other$occurTime)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyBranchProgress;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $content = this.getContent();
        result = result * PRIME + ($content == null ? 43 : $content.hashCode());
        final Object $attachments = this.getAttachments();
        result = result * PRIME + ($attachments == null ? 43 : $attachments.hashCode());
        final Object $occurTime = this.getOccurTime();
        result = result * PRIME + ($occurTime == null ? 43 : $occurTime.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyBranchProgress(id=" + this.getId() + ", shId=" + this.getShId() + ", branchId=" + this.getBranchId() + ", content=" + this.getContent() + ", attachments=" + this.getAttachments() + ", occurTime=" + this.getOccurTime() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
