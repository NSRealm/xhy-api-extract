package com.shy.db.vo;

import java.math.BigDecimal;
import java.util.Date;

public class ActivityExpertContractContextVo {
    private Long id;
    private String activityName;
    private String feeName;
    private String expertTask;
    private String username;
    private BigDecimal amount;
    private String backgroundUrl;
    private String content;
    private Boolean signed;
    private Boolean expertInvoiceEnabled;
    private String signatureUrl;
    private String signedContractUrl;
    private String signedContractHash;
    private Date signedTime;

    public ActivityExpertContractContextVo() {
    }

    public Long getId() {
        return this.id;
    }

    public String getActivityName() {
        return this.activityName;
    }

    public String getFeeName() {
        return this.feeName;
    }

    public String getExpertTask() {
        return this.expertTask;
    }

    public String getUsername() {
        return this.username;
    }

    public BigDecimal getAmount() {
        return this.amount;
    }

    public String getBackgroundUrl() {
        return this.backgroundUrl;
    }

    public String getContent() {
        return this.content;
    }

    public Boolean getSigned() {
        return this.signed;
    }

    public Boolean getExpertInvoiceEnabled() {
        return this.expertInvoiceEnabled;
    }

    public String getSignatureUrl() {
        return this.signatureUrl;
    }

    public String getSignedContractUrl() {
        return this.signedContractUrl;
    }

    public String getSignedContractHash() {
        return this.signedContractHash;
    }

    public Date getSignedTime() {
        return this.signedTime;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setActivityName(final String activityName) {
        this.activityName = activityName;
    }

    public void setFeeName(final String feeName) {
        this.feeName = feeName;
    }

    public void setExpertTask(final String expertTask) {
        this.expertTask = expertTask;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setAmount(final BigDecimal amount) {
        this.amount = amount;
    }

    public void setBackgroundUrl(final String backgroundUrl) {
        this.backgroundUrl = backgroundUrl;
    }

    public void setContent(final String content) {
        this.content = content;
    }

    public void setSigned(final Boolean signed) {
        this.signed = signed;
    }

    public void setExpertInvoiceEnabled(final Boolean expertInvoiceEnabled) {
        this.expertInvoiceEnabled = expertInvoiceEnabled;
    }

    public void setSignatureUrl(final String signatureUrl) {
        this.signatureUrl = signatureUrl;
    }

    public void setSignedContractUrl(final String signedContractUrl) {
        this.signedContractUrl = signedContractUrl;
    }

    public void setSignedContractHash(final String signedContractHash) {
        this.signedContractHash = signedContractHash;
    }

    public void setSignedTime(final Date signedTime) {
        this.signedTime = signedTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ActivityExpertContractContextVo)) return false;
        final ActivityExpertContractContextVo other = (ActivityExpertContractContextVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$signed = this.getSigned();
        final Object other$signed = other.getSigned();
        if (this$signed == null ? other$signed != null : !this$signed.equals(other$signed)) return false;
        final Object this$expertInvoiceEnabled = this.getExpertInvoiceEnabled();
        final Object other$expertInvoiceEnabled = other.getExpertInvoiceEnabled();
        if (this$expertInvoiceEnabled == null ? other$expertInvoiceEnabled != null : !this$expertInvoiceEnabled.equals(other$expertInvoiceEnabled)) return false;
        final Object this$activityName = this.getActivityName();
        final Object other$activityName = other.getActivityName();
        if (this$activityName == null ? other$activityName != null : !this$activityName.equals(other$activityName)) return false;
        final Object this$feeName = this.getFeeName();
        final Object other$feeName = other.getFeeName();
        if (this$feeName == null ? other$feeName != null : !this$feeName.equals(other$feeName)) return false;
        final Object this$expertTask = this.getExpertTask();
        final Object other$expertTask = other.getExpertTask();
        if (this$expertTask == null ? other$expertTask != null : !this$expertTask.equals(other$expertTask)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$amount = this.getAmount();
        final Object other$amount = other.getAmount();
        if (this$amount == null ? other$amount != null : !this$amount.equals(other$amount)) return false;
        final Object this$backgroundUrl = this.getBackgroundUrl();
        final Object other$backgroundUrl = other.getBackgroundUrl();
        if (this$backgroundUrl == null ? other$backgroundUrl != null : !this$backgroundUrl.equals(other$backgroundUrl)) return false;
        final Object this$content = this.getContent();
        final Object other$content = other.getContent();
        if (this$content == null ? other$content != null : !this$content.equals(other$content)) return false;
        final Object this$signatureUrl = this.getSignatureUrl();
        final Object other$signatureUrl = other.getSignatureUrl();
        if (this$signatureUrl == null ? other$signatureUrl != null : !this$signatureUrl.equals(other$signatureUrl)) return false;
        final Object this$signedContractUrl = this.getSignedContractUrl();
        final Object other$signedContractUrl = other.getSignedContractUrl();
        if (this$signedContractUrl == null ? other$signedContractUrl != null : !this$signedContractUrl.equals(other$signedContractUrl)) return false;
        final Object this$signedContractHash = this.getSignedContractHash();
        final Object other$signedContractHash = other.getSignedContractHash();
        if (this$signedContractHash == null ? other$signedContractHash != null : !this$signedContractHash.equals(other$signedContractHash)) return false;
        final Object this$signedTime = this.getSignedTime();
        final Object other$signedTime = other.getSignedTime();
        if (this$signedTime == null ? other$signedTime != null : !this$signedTime.equals(other$signedTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ActivityExpertContractContextVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $signed = this.getSigned();
        result = result * PRIME + ($signed == null ? 43 : $signed.hashCode());
        final Object $expertInvoiceEnabled = this.getExpertInvoiceEnabled();
        result = result * PRIME + ($expertInvoiceEnabled == null ? 43 : $expertInvoiceEnabled.hashCode());
        final Object $activityName = this.getActivityName();
        result = result * PRIME + ($activityName == null ? 43 : $activityName.hashCode());
        final Object $feeName = this.getFeeName();
        result = result * PRIME + ($feeName == null ? 43 : $feeName.hashCode());
        final Object $expertTask = this.getExpertTask();
        result = result * PRIME + ($expertTask == null ? 43 : $expertTask.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $amount = this.getAmount();
        result = result * PRIME + ($amount == null ? 43 : $amount.hashCode());
        final Object $backgroundUrl = this.getBackgroundUrl();
        result = result * PRIME + ($backgroundUrl == null ? 43 : $backgroundUrl.hashCode());
        final Object $content = this.getContent();
        result = result * PRIME + ($content == null ? 43 : $content.hashCode());
        final Object $signatureUrl = this.getSignatureUrl();
        result = result * PRIME + ($signatureUrl == null ? 43 : $signatureUrl.hashCode());
        final Object $signedContractUrl = this.getSignedContractUrl();
        result = result * PRIME + ($signedContractUrl == null ? 43 : $signedContractUrl.hashCode());
        final Object $signedContractHash = this.getSignedContractHash();
        result = result * PRIME + ($signedContractHash == null ? 43 : $signedContractHash.hashCode());
        final Object $signedTime = this.getSignedTime();
        result = result * PRIME + ($signedTime == null ? 43 : $signedTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ActivityExpertContractContextVo(id=" + this.getId() + ", activityName=" + this.getActivityName() + ", feeName=" + this.getFeeName() + ", expertTask=" + this.getExpertTask() + ", username=" + this.getUsername() + ", amount=" + this.getAmount() + ", backgroundUrl=" + this.getBackgroundUrl() + ", content=" + this.getContent() + ", signed=" + this.getSigned() + ", expertInvoiceEnabled=" + this.getExpertInvoiceEnabled() + ", signatureUrl=" + this.getSignatureUrl() + ", signedContractUrl=" + this.getSignedContractUrl() + ", signedContractHash=" + this.getSignedContractHash() + ", signedTime=" + this.getSignedTime() + ")";
    }
}
