package com.shy.common.process;

public class ProcessBo {
    private Long id;
    private Integer shId;
    private Long subjectId;
    private Integer processType;
    private Long applyUser;
    private Integer processTemplateId;
    private Boolean firstNode;
    private ProcessNodeBo currentNode;

    public ProcessBo() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getSubjectId() {
        return this.subjectId;
    }

    public Integer getProcessType() {
        return this.processType;
    }

    public Long getApplyUser() {
        return this.applyUser;
    }

    public Integer getProcessTemplateId() {
        return this.processTemplateId;
    }

    public Boolean getFirstNode() {
        return this.firstNode;
    }

    public ProcessNodeBo getCurrentNode() {
        return this.currentNode;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
    }

    public void setProcessType(final Integer processType) {
        this.processType = processType;
    }

    public void setApplyUser(final Long applyUser) {
        this.applyUser = applyUser;
    }

    public void setProcessTemplateId(final Integer processTemplateId) {
        this.processTemplateId = processTemplateId;
    }

    public void setFirstNode(final Boolean firstNode) {
        this.firstNode = firstNode;
    }

    public void setCurrentNode(final ProcessNodeBo currentNode) {
        this.currentNode = currentNode;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ProcessBo)) return false;
        final ProcessBo other = (ProcessBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$subjectId = this.getSubjectId();
        final Object other$subjectId = other.getSubjectId();
        if (this$subjectId == null ? other$subjectId != null : !this$subjectId.equals(other$subjectId)) return false;
        final Object this$processType = this.getProcessType();
        final Object other$processType = other.getProcessType();
        if (this$processType == null ? other$processType != null : !this$processType.equals(other$processType)) return false;
        final Object this$applyUser = this.getApplyUser();
        final Object other$applyUser = other.getApplyUser();
        if (this$applyUser == null ? other$applyUser != null : !this$applyUser.equals(other$applyUser)) return false;
        final Object this$processTemplateId = this.getProcessTemplateId();
        final Object other$processTemplateId = other.getProcessTemplateId();
        if (this$processTemplateId == null ? other$processTemplateId != null : !this$processTemplateId.equals(other$processTemplateId)) return false;
        final Object this$firstNode = this.getFirstNode();
        final Object other$firstNode = other.getFirstNode();
        if (this$firstNode == null ? other$firstNode != null : !this$firstNode.equals(other$firstNode)) return false;
        final Object this$currentNode = this.getCurrentNode();
        final Object other$currentNode = other.getCurrentNode();
        if (this$currentNode == null ? other$currentNode != null : !this$currentNode.equals(other$currentNode)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ProcessBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $subjectId = this.getSubjectId();
        result = result * PRIME + ($subjectId == null ? 43 : $subjectId.hashCode());
        final Object $processType = this.getProcessType();
        result = result * PRIME + ($processType == null ? 43 : $processType.hashCode());
        final Object $applyUser = this.getApplyUser();
        result = result * PRIME + ($applyUser == null ? 43 : $applyUser.hashCode());
        final Object $processTemplateId = this.getProcessTemplateId();
        result = result * PRIME + ($processTemplateId == null ? 43 : $processTemplateId.hashCode());
        final Object $firstNode = this.getFirstNode();
        result = result * PRIME + ($firstNode == null ? 43 : $firstNode.hashCode());
        final Object $currentNode = this.getCurrentNode();
        result = result * PRIME + ($currentNode == null ? 43 : $currentNode.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ProcessBo(id=" + this.getId() + ", shId=" + this.getShId() + ", subjectId=" + this.getSubjectId() + ", processType=" + this.getProcessType() + ", applyUser=" + this.getApplyUser() + ", processTemplateId=" + this.getProcessTemplateId() + ", firstNode=" + this.getFirstNode() + ", currentNode=" + this.getCurrentNode() + ")";
    }
}
