package com.shy.db.vo.setupAcceptance;

import java.util.List;

public class ChamberSetupAcceptanceProcessFlowVo {
    private String flowKey;
    private String flowName;
    private Integer templateId;
    private String templateName;
    private Boolean configured;
    private List<ChamberSetupAcceptanceProcessNodeVo> nodes;

    public ChamberSetupAcceptanceProcessFlowVo() {
    }

    public String getFlowKey() {
        return this.flowKey;
    }

    public String getFlowName() {
        return this.flowName;
    }

    public Integer getTemplateId() {
        return this.templateId;
    }

    public String getTemplateName() {
        return this.templateName;
    }

    public Boolean getConfigured() {
        return this.configured;
    }

    public List<ChamberSetupAcceptanceProcessNodeVo> getNodes() {
        return this.nodes;
    }

    public void setFlowKey(final String flowKey) {
        this.flowKey = flowKey;
    }

    public void setFlowName(final String flowName) {
        this.flowName = flowName;
    }

    public void setTemplateId(final Integer templateId) {
        this.templateId = templateId;
    }

    public void setTemplateName(final String templateName) {
        this.templateName = templateName;
    }

    public void setConfigured(final Boolean configured) {
        this.configured = configured;
    }

    public void setNodes(final List<ChamberSetupAcceptanceProcessNodeVo> nodes) {
        this.nodes = nodes;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ChamberSetupAcceptanceProcessFlowVo)) return false;
        final ChamberSetupAcceptanceProcessFlowVo other = (ChamberSetupAcceptanceProcessFlowVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$templateId = this.getTemplateId();
        final Object other$templateId = other.getTemplateId();
        if (this$templateId == null ? other$templateId != null : !this$templateId.equals(other$templateId)) return false;
        final Object this$configured = this.getConfigured();
        final Object other$configured = other.getConfigured();
        if (this$configured == null ? other$configured != null : !this$configured.equals(other$configured)) return false;
        final Object this$flowKey = this.getFlowKey();
        final Object other$flowKey = other.getFlowKey();
        if (this$flowKey == null ? other$flowKey != null : !this$flowKey.equals(other$flowKey)) return false;
        final Object this$flowName = this.getFlowName();
        final Object other$flowName = other.getFlowName();
        if (this$flowName == null ? other$flowName != null : !this$flowName.equals(other$flowName)) return false;
        final Object this$templateName = this.getTemplateName();
        final Object other$templateName = other.getTemplateName();
        if (this$templateName == null ? other$templateName != null : !this$templateName.equals(other$templateName)) return false;
        final Object this$nodes = this.getNodes();
        final Object other$nodes = other.getNodes();
        if (this$nodes == null ? other$nodes != null : !this$nodes.equals(other$nodes)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ChamberSetupAcceptanceProcessFlowVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $templateId = this.getTemplateId();
        result = result * PRIME + ($templateId == null ? 43 : $templateId.hashCode());
        final Object $configured = this.getConfigured();
        result = result * PRIME + ($configured == null ? 43 : $configured.hashCode());
        final Object $flowKey = this.getFlowKey();
        result = result * PRIME + ($flowKey == null ? 43 : $flowKey.hashCode());
        final Object $flowName = this.getFlowName();
        result = result * PRIME + ($flowName == null ? 43 : $flowName.hashCode());
        final Object $templateName = this.getTemplateName();
        result = result * PRIME + ($templateName == null ? 43 : $templateName.hashCode());
        final Object $nodes = this.getNodes();
        result = result * PRIME + ($nodes == null ? 43 : $nodes.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ChamberSetupAcceptanceProcessFlowVo(flowKey=" + this.getFlowKey() + ", flowName=" + this.getFlowName() + ", templateId=" + this.getTemplateId() + ", templateName=" + this.getTemplateName() + ", configured=" + this.getConfigured() + ", nodes=" + this.getNodes() + ")";
    }
}
