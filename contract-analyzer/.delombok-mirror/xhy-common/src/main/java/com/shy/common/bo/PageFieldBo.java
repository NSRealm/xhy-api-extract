package com.shy.common.bo;

import com.shy.common.dto.TenantShIdBody;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

public class PageFieldBo implements Serializable, TenantShIdBody {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(PageFieldBo.class);
    /**
     * answerId
     */
    private Long id;
    @NotNull(message = "pageId不能为空")
    private Long pageId;
    @NotNull(message = "shId不能为空")
    private Integer shId;
    private Long userId;
    /**
     * 配置关联主体的id，可能为活动、新闻、培训
     */
    @NotNull(message = "formId不能为空")
    private Long formId;
    @NotNull(message = "recordId不能为空")
    private Long recordId;
    @NotNull(message = "idx不能为空")
    private Integer idx;
    private Integer sortOrder;
    private Integer flag;
    private String pageName;
    @NotEmpty(message = "fields不能为空")
    private List<FormFieldBo> fields;

    /**
     * 3.2.3 兼容
     */
    public void setAnswers(List<FormFieldBo> answers) {
        this.fields = answers;
    }

    public PageFieldBo() {
    }

    /**
     * answerId
     */
    public Long getId() {
        return this.id;
    }

    public Long getPageId() {
        return this.pageId;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getUserId() {
        return this.userId;
    }

    /**
     * 配置关联主体的id，可能为活动、新闻、培训
     */
    public Long getFormId() {
        return this.formId;
    }

    public Long getRecordId() {
        return this.recordId;
    }

    public Integer getIdx() {
        return this.idx;
    }

    public Integer getSortOrder() {
        return this.sortOrder;
    }

    public Integer getFlag() {
        return this.flag;
    }

    public String getPageName() {
        return this.pageName;
    }

    public List<FormFieldBo> getFields() {
        return this.fields;
    }

    /**
     * answerId
     */
    public void setId(final Long id) {
        this.id = id;
    }

    public void setPageId(final Long pageId) {
        this.pageId = pageId;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    /**
     * 配置关联主体的id，可能为活动、新闻、培训
     */
    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    public void setRecordId(final Long recordId) {
        this.recordId = recordId;
    }

    public void setIdx(final Integer idx) {
        this.idx = idx;
    }

    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public void setFlag(final Integer flag) {
        this.flag = flag;
    }

    public void setPageName(final String pageName) {
        this.pageName = pageName;
    }

    public void setFields(final List<FormFieldBo> fields) {
        this.fields = fields;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof PageFieldBo)) return false;
        final PageFieldBo other = (PageFieldBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$pageId = this.getPageId();
        final Object other$pageId = other.getPageId();
        if (this$pageId == null ? other$pageId != null : !this$pageId.equals(other$pageId)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$recordId = this.getRecordId();
        final Object other$recordId = other.getRecordId();
        if (this$recordId == null ? other$recordId != null : !this$recordId.equals(other$recordId)) return false;
        final Object this$idx = this.getIdx();
        final Object other$idx = other.getIdx();
        if (this$idx == null ? other$idx != null : !this$idx.equals(other$idx)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$flag = this.getFlag();
        final Object other$flag = other.getFlag();
        if (this$flag == null ? other$flag != null : !this$flag.equals(other$flag)) return false;
        final Object this$pageName = this.getPageName();
        final Object other$pageName = other.getPageName();
        if (this$pageName == null ? other$pageName != null : !this$pageName.equals(other$pageName)) return false;
        final Object this$fields = this.getFields();
        final Object other$fields = other.getFields();
        if (this$fields == null ? other$fields != null : !this$fields.equals(other$fields)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof PageFieldBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $pageId = this.getPageId();
        result = result * PRIME + ($pageId == null ? 43 : $pageId.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $recordId = this.getRecordId();
        result = result * PRIME + ($recordId == null ? 43 : $recordId.hashCode());
        final Object $idx = this.getIdx();
        result = result * PRIME + ($idx == null ? 43 : $idx.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $flag = this.getFlag();
        result = result * PRIME + ($flag == null ? 43 : $flag.hashCode());
        final Object $pageName = this.getPageName();
        result = result * PRIME + ($pageName == null ? 43 : $pageName.hashCode());
        final Object $fields = this.getFields();
        result = result * PRIME + ($fields == null ? 43 : $fields.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "PageFieldBo(id=" + this.getId() + ", pageId=" + this.getPageId() + ", shId=" + this.getShId() + ", userId=" + this.getUserId() + ", formId=" + this.getFormId() + ", recordId=" + this.getRecordId() + ", idx=" + this.getIdx() + ", sortOrder=" + this.getSortOrder() + ", flag=" + this.getFlag() + ", pageName=" + this.getPageName() + ", fields=" + this.getFields() + ")";
    }
}
