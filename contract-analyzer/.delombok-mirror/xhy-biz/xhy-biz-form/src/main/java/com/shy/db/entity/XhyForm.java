package com.shy.db.entity;

import com.shy.common.util.Valid;
import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Table(name = "`xhy_form`")
public class XhyForm implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @NotNull(groups = Valid.Update.class, message = "id can\'t be null!")
    private Long id;
    // 管理端入口统一从登录令牌覆盖，不再要求请求体传 shId
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 1 动态表单 2流程表单 3打分表单
     */
    @Column(name = "`use_to`")
    private Integer useTo;
    @Column(name = "`title`")
    @NotBlank(message = "title can\'t be null!", groups = {Valid.Create.class, Valid.Update.class})
    private String title;
    @Column(name = "`doc_template`")
    private String docTemplate;
    /**
     * 表单页展现形式 1 分页 2 分栏
     */
    @Column(name = "`page_show_style`")
    private Integer pageShowStyle;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    private static final long serialVersionUID = 1L;

    public XhyForm() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 1 动态表单 2流程表单 3打分表单
     */
    public Integer getUseTo() {
        return this.useTo;
    }

    public String getTitle() {
        return this.title;
    }

    public String getDocTemplate() {
        return this.docTemplate;
    }

    /**
     * 表单页展现形式 1 分页 2 分栏
     */
    public Integer getPageShowStyle() {
        return this.pageShowStyle;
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

    /**
     * 1 动态表单 2流程表单 3打分表单
     */
    public void setUseTo(final Integer useTo) {
        this.useTo = useTo;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    public void setDocTemplate(final String docTemplate) {
        this.docTemplate = docTemplate;
    }

    /**
     * 表单页展现形式 1 分页 2 分栏
     */
    public void setPageShowStyle(final Integer pageShowStyle) {
        this.pageShowStyle = pageShowStyle;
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
        if (!(o instanceof XhyForm)) return false;
        final XhyForm other = (XhyForm) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$useTo = this.getUseTo();
        final Object other$useTo = other.getUseTo();
        if (this$useTo == null ? other$useTo != null : !this$useTo.equals(other$useTo)) return false;
        final Object this$pageShowStyle = this.getPageShowStyle();
        final Object other$pageShowStyle = other.getPageShowStyle();
        if (this$pageShowStyle == null ? other$pageShowStyle != null : !this$pageShowStyle.equals(other$pageShowStyle)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$docTemplate = this.getDocTemplate();
        final Object other$docTemplate = other.getDocTemplate();
        if (this$docTemplate == null ? other$docTemplate != null : !this$docTemplate.equals(other$docTemplate)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyForm;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $useTo = this.getUseTo();
        result = result * PRIME + ($useTo == null ? 43 : $useTo.hashCode());
        final Object $pageShowStyle = this.getPageShowStyle();
        result = result * PRIME + ($pageShowStyle == null ? 43 : $pageShowStyle.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $docTemplate = this.getDocTemplate();
        result = result * PRIME + ($docTemplate == null ? 43 : $docTemplate.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyForm(id=" + this.getId() + ", shId=" + this.getShId() + ", useTo=" + this.getUseTo() + ", title=" + this.getTitle() + ", docTemplate=" + this.getDocTemplate() + ", pageShowStyle=" + this.getPageShowStyle() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
