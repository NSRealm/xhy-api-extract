package com.shy.db.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.shy.common.mybatis.annotation.JavaType;
import com.shy.common.mybatis.typeHandler.EntityTypeHandler;
import com.shy.common.mybatis.typeHandler.ListTypeHandler;
import tk.mybatis.mapper.annotation.ColumnType;
import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Table(name = "`xhy_cert_auto_gen_record`")
public class XhyCertAutoGenRecord implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(name = "`sh_id`")
    private Integer shId;
    @Column(name = "`cert_id`")
    private Integer certId;
    @Column(name = "`total_count`")
    private Integer totalCount;
    @Column(name = "`generated_count`")
    private Integer generatedCount;
    @Column(name = "`proceed_status`")
    private Integer proceedStatus;
    /**
     * 任务来源：0人工/即时（默认） 1会员证定时同步
     */
    @Column(name = "`task_source`")
    private Integer taskSource;
    @Column(name = "`mc_ids`")
    @ColumnType(typeHandler = ListTypeHandler.class)
    @JavaType(Long.class)
    private List<Long> mcIds;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Transient
    private String certName;
    @Transient
    private Integer certType;
    private static final long serialVersionUID = 1L;

    public XhyCertAutoGenRecord() {
    }

    public Integer getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Integer getCertId() {
        return this.certId;
    }

    public Integer getTotalCount() {
        return this.totalCount;
    }

    public Integer getGeneratedCount() {
        return this.generatedCount;
    }

    public Integer getProceedStatus() {
        return this.proceedStatus;
    }

    /**
     * 任务来源：0人工/即时（默认） 1会员证定时同步
     */
    public Integer getTaskSource() {
        return this.taskSource;
    }

    public List<Long> getMcIds() {
        return this.mcIds;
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

    public String getCertName() {
        return this.certName;
    }

    public Integer getCertType() {
        return this.certType;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setCertId(final Integer certId) {
        this.certId = certId;
    }

    public void setTotalCount(final Integer totalCount) {
        this.totalCount = totalCount;
    }

    public void setGeneratedCount(final Integer generatedCount) {
        this.generatedCount = generatedCount;
    }

    public void setProceedStatus(final Integer proceedStatus) {
        this.proceedStatus = proceedStatus;
    }

    /**
     * 任务来源：0人工/即时（默认） 1会员证定时同步
     */
    public void setTaskSource(final Integer taskSource) {
        this.taskSource = taskSource;
    }

    public void setMcIds(final List<Long> mcIds) {
        this.mcIds = mcIds;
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

    public void setCertName(final String certName) {
        this.certName = certName;
    }

    public void setCertType(final Integer certType) {
        this.certType = certType;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyCertAutoGenRecord)) return false;
        final XhyCertAutoGenRecord other = (XhyCertAutoGenRecord) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$certId = this.getCertId();
        final Object other$certId = other.getCertId();
        if (this$certId == null ? other$certId != null : !this$certId.equals(other$certId)) return false;
        final Object this$totalCount = this.getTotalCount();
        final Object other$totalCount = other.getTotalCount();
        if (this$totalCount == null ? other$totalCount != null : !this$totalCount.equals(other$totalCount)) return false;
        final Object this$generatedCount = this.getGeneratedCount();
        final Object other$generatedCount = other.getGeneratedCount();
        if (this$generatedCount == null ? other$generatedCount != null : !this$generatedCount.equals(other$generatedCount)) return false;
        final Object this$proceedStatus = this.getProceedStatus();
        final Object other$proceedStatus = other.getProceedStatus();
        if (this$proceedStatus == null ? other$proceedStatus != null : !this$proceedStatus.equals(other$proceedStatus)) return false;
        final Object this$taskSource = this.getTaskSource();
        final Object other$taskSource = other.getTaskSource();
        if (this$taskSource == null ? other$taskSource != null : !this$taskSource.equals(other$taskSource)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$certType = this.getCertType();
        final Object other$certType = other.getCertType();
        if (this$certType == null ? other$certType != null : !this$certType.equals(other$certType)) return false;
        final Object this$mcIds = this.getMcIds();
        final Object other$mcIds = other.getMcIds();
        if (this$mcIds == null ? other$mcIds != null : !this$mcIds.equals(other$mcIds)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$certName = this.getCertName();
        final Object other$certName = other.getCertName();
        if (this$certName == null ? other$certName != null : !this$certName.equals(other$certName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyCertAutoGenRecord;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $certId = this.getCertId();
        result = result * PRIME + ($certId == null ? 43 : $certId.hashCode());
        final Object $totalCount = this.getTotalCount();
        result = result * PRIME + ($totalCount == null ? 43 : $totalCount.hashCode());
        final Object $generatedCount = this.getGeneratedCount();
        result = result * PRIME + ($generatedCount == null ? 43 : $generatedCount.hashCode());
        final Object $proceedStatus = this.getProceedStatus();
        result = result * PRIME + ($proceedStatus == null ? 43 : $proceedStatus.hashCode());
        final Object $taskSource = this.getTaskSource();
        result = result * PRIME + ($taskSource == null ? 43 : $taskSource.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $certType = this.getCertType();
        result = result * PRIME + ($certType == null ? 43 : $certType.hashCode());
        final Object $mcIds = this.getMcIds();
        result = result * PRIME + ($mcIds == null ? 43 : $mcIds.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $certName = this.getCertName();
        result = result * PRIME + ($certName == null ? 43 : $certName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyCertAutoGenRecord(id=" + this.getId() + ", shId=" + this.getShId() + ", certId=" + this.getCertId() + ", totalCount=" + this.getTotalCount() + ", generatedCount=" + this.getGeneratedCount() + ", proceedStatus=" + this.getProceedStatus() + ", taskSource=" + this.getTaskSource() + ", mcIds=" + this.getMcIds() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", certName=" + this.getCertName() + ", certType=" + this.getCertType() + ")";
    }
}
