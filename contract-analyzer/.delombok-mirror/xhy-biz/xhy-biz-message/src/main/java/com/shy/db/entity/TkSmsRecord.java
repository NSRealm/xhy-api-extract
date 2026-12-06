package com.shy.db.entity;

import com.shy.common.itfc.DisposeJobName;
import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`zp_sms_record`")
public class TkSmsRecord implements Serializable, DisposeJobName {
    /**
     * 主键
     */
    @Id
    @Column(name = "`id`")
    private Long id;
    /**
     * 商会id
     */
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * uid查看详情时可以连表
     */
    @Column(name = "`user_id`")
    private Long userId;
    /**
     * 手机号
     */
    @Column(name = "`mobile`")
    private String mobile;
    /**
     * 短信内容
     */
    @Column(name = "`content`")
    private String content;
    /**
     * 短信模板id（认领，催缴，活动，生日）
     */
    @Column(name = "`type`")
    private Integer type;
    /**
     * 所属短信批次id（zp_sms_batch.id）。
     * <p>仅「消息发送页手动群发」落批次；自动下发、秘信回落、通讯录单人发送、密码短信为空。</p>
     */
    @Column(name = "`batch_id`")
    private Long batchId;
    /**
     * 是否软删除1表示删除
     */
    @Column(name = "`deleted`")
    private Integer deleted;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`cost_count`")
    private Integer costCount;
    @Column(name = "`msg_id`")
    private String msgId;
    @Column(name = "`description`")
    private String description;
    /**
     * 短信发送状态  -1 推送中 0失败 1成功
     */
    @Column(name = "`result`")
    private Integer result;
    @Column(name = "`pop_notify`")
    private Boolean popNotify;
    @Transient
    private String typeName;
    @Transient
    private String jobName;
    @Transient
    private String companyJob;
    @Transient
    private String companyName;
    @Transient
    private String username;
    @Transient
    private String memberName;
    private static final long serialVersionUID = 1L;

    public TkSmsRecord() {
    }

    /**
     * 主键
     */
    public Long getId() {
        return this.id;
    }

    /**
     * 商会id
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * uid查看详情时可以连表
     */
    public Long getUserId() {
        return this.userId;
    }

    /**
     * 手机号
     */
    public String getMobile() {
        return this.mobile;
    }

    /**
     * 短信内容
     */
    public String getContent() {
        return this.content;
    }

    /**
     * 短信模板id（认领，催缴，活动，生日）
     */
    public Integer getType() {
        return this.type;
    }

    /**
     * 所属短信批次id（zp_sms_batch.id）。
     * <p>仅「消息发送页手动群发」落批次；自动下发、秘信回落、通讯录单人发送、密码短信为空。</p>
     */
    public Long getBatchId() {
        return this.batchId;
    }

    /**
     * 是否软删除1表示删除
     */
    public Integer getDeleted() {
        return this.deleted;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public Integer getCostCount() {
        return this.costCount;
    }

    public String getMsgId() {
        return this.msgId;
    }

    public String getDescription() {
        return this.description;
    }

    /**
     * 短信发送状态  -1 推送中 0失败 1成功
     */
    public Integer getResult() {
        return this.result;
    }

    public Boolean getPopNotify() {
        return this.popNotify;
    }

    public String getTypeName() {
        return this.typeName;
    }

    public String getJobName() {
        return this.jobName;
    }

    public String getCompanyJob() {
        return this.companyJob;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getUsername() {
        return this.username;
    }

    public String getMemberName() {
        return this.memberName;
    }

    /**
     * 主键
     */
    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 商会id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * uid查看详情时可以连表
     */
    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    /**
     * 手机号
     */
    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    /**
     * 短信内容
     */
    public void setContent(final String content) {
        this.content = content;
    }

    /**
     * 短信模板id（认领，催缴，活动，生日）
     */
    public void setType(final Integer type) {
        this.type = type;
    }

    /**
     * 所属短信批次id（zp_sms_batch.id）。
     * <p>仅「消息发送页手动群发」落批次；自动下发、秘信回落、通讯录单人发送、密码短信为空。</p>
     */
    public void setBatchId(final Long batchId) {
        this.batchId = batchId;
    }

    /**
     * 是否软删除1表示删除
     */
    public void setDeleted(final Integer deleted) {
        this.deleted = deleted;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setCostCount(final Integer costCount) {
        this.costCount = costCount;
    }

    public void setMsgId(final String msgId) {
        this.msgId = msgId;
    }

    public void setDescription(final String description) {
        this.description = description;
    }

    /**
     * 短信发送状态  -1 推送中 0失败 1成功
     */
    public void setResult(final Integer result) {
        this.result = result;
    }

    public void setPopNotify(final Boolean popNotify) {
        this.popNotify = popNotify;
    }

    public void setTypeName(final String typeName) {
        this.typeName = typeName;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setCompanyJob(final String companyJob) {
        this.companyJob = companyJob;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setMemberName(final String memberName) {
        this.memberName = memberName;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof TkSmsRecord)) return false;
        final TkSmsRecord other = (TkSmsRecord) o;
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
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$batchId = this.getBatchId();
        final Object other$batchId = other.getBatchId();
        if (this$batchId == null ? other$batchId != null : !this$batchId.equals(other$batchId)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$costCount = this.getCostCount();
        final Object other$costCount = other.getCostCount();
        if (this$costCount == null ? other$costCount != null : !this$costCount.equals(other$costCount)) return false;
        final Object this$result = this.getResult();
        final Object other$result = other.getResult();
        if (this$result == null ? other$result != null : !this$result.equals(other$result)) return false;
        final Object this$popNotify = this.getPopNotify();
        final Object other$popNotify = other.getPopNotify();
        if (this$popNotify == null ? other$popNotify != null : !this$popNotify.equals(other$popNotify)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$content = this.getContent();
        final Object other$content = other.getContent();
        if (this$content == null ? other$content != null : !this$content.equals(other$content)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$msgId = this.getMsgId();
        final Object other$msgId = other.getMsgId();
        if (this$msgId == null ? other$msgId != null : !this$msgId.equals(other$msgId)) return false;
        final Object this$description = this.getDescription();
        final Object other$description = other.getDescription();
        if (this$description == null ? other$description != null : !this$description.equals(other$description)) return false;
        final Object this$typeName = this.getTypeName();
        final Object other$typeName = other.getTypeName();
        if (this$typeName == null ? other$typeName != null : !this$typeName.equals(other$typeName)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$companyJob = this.getCompanyJob();
        final Object other$companyJob = other.getCompanyJob();
        if (this$companyJob == null ? other$companyJob != null : !this$companyJob.equals(other$companyJob)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$memberName = this.getMemberName();
        final Object other$memberName = other.getMemberName();
        if (this$memberName == null ? other$memberName != null : !this$memberName.equals(other$memberName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof TkSmsRecord;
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
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $batchId = this.getBatchId();
        result = result * PRIME + ($batchId == null ? 43 : $batchId.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $costCount = this.getCostCount();
        result = result * PRIME + ($costCount == null ? 43 : $costCount.hashCode());
        final Object $result = this.getResult();
        result = result * PRIME + ($result == null ? 43 : $result.hashCode());
        final Object $popNotify = this.getPopNotify();
        result = result * PRIME + ($popNotify == null ? 43 : $popNotify.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $content = this.getContent();
        result = result * PRIME + ($content == null ? 43 : $content.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $msgId = this.getMsgId();
        result = result * PRIME + ($msgId == null ? 43 : $msgId.hashCode());
        final Object $description = this.getDescription();
        result = result * PRIME + ($description == null ? 43 : $description.hashCode());
        final Object $typeName = this.getTypeName();
        result = result * PRIME + ($typeName == null ? 43 : $typeName.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $companyJob = this.getCompanyJob();
        result = result * PRIME + ($companyJob == null ? 43 : $companyJob.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $memberName = this.getMemberName();
        result = result * PRIME + ($memberName == null ? 43 : $memberName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "TkSmsRecord(id=" + this.getId() + ", shId=" + this.getShId() + ", userId=" + this.getUserId() + ", mobile=" + this.getMobile() + ", content=" + this.getContent() + ", type=" + this.getType() + ", batchId=" + this.getBatchId() + ", deleted=" + this.getDeleted() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", costCount=" + this.getCostCount() + ", msgId=" + this.getMsgId() + ", description=" + this.getDescription() + ", result=" + this.getResult() + ", popNotify=" + this.getPopNotify() + ", typeName=" + this.getTypeName() + ", jobName=" + this.getJobName() + ", companyJob=" + this.getCompanyJob() + ", companyName=" + this.getCompanyName() + ", username=" + this.getUsername() + ", memberName=" + this.getMemberName() + ")";
    }
}
