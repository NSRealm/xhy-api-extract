package com.shy.common.bo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.shy.common.process.enums.ProcessLogStatusEnum;
import com.shy.common.vo.ProcessLogVo;
import org.apache.commons.lang3.StringUtils;
import java.io.Serializable;
import java.util.Date;

/**
 * 流程审批记录导出excel bo
 */
public class ProcessLogExcelBo implements Serializable {
    @ExcelProperty("流程节点名称")
    private String nodeName;
    @ExcelProperty("操作人")
    private String operateUserName;
    @ExcelProperty("操作单位")
    private String operateCompanyName;
    @ExcelProperty("操作状态")
    private String operateStatus;
    @ExcelProperty("手写签名")
    private String signUrl;
    @ExcelProperty("审核人备注")
    private String remark;
    @ExcelProperty("分数")
    private Double score;
    @ExcelProperty("审批时间")
    private Date createTime;

    public ProcessLogExcelBo(ProcessLogVo processLogVo) {
        this.nodeName = processLogVo.getNodeName();
        this.operateUserName = StringUtils.isNotBlank(processLogVo.getOperateUserName()) ? processLogVo.getOperateUserName() : processLogVo.getOperateUserMobile();
        this.operateCompanyName = processLogVo.getOperateCompanyName();
        this.operateStatus = ProcessLogStatusEnum.getByType(processLogVo.getOperateStatus(), processLogVo.getAuditResultType());
        this.signUrl = processLogVo.getSignUrl();
        this.remark = processLogVo.getRemark();
        this.score = processLogVo.getScore();
        this.createTime = processLogVo.getCreateTime();
    }

    public String getNodeName() {
        return this.nodeName;
    }

    public String getOperateUserName() {
        return this.operateUserName;
    }

    public String getOperateCompanyName() {
        return this.operateCompanyName;
    }

    public String getOperateStatus() {
        return this.operateStatus;
    }

    public String getSignUrl() {
        return this.signUrl;
    }

    public String getRemark() {
        return this.remark;
    }

    public Double getScore() {
        return this.score;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public void setNodeName(final String nodeName) {
        this.nodeName = nodeName;
    }

    public void setOperateUserName(final String operateUserName) {
        this.operateUserName = operateUserName;
    }

    public void setOperateCompanyName(final String operateCompanyName) {
        this.operateCompanyName = operateCompanyName;
    }

    public void setOperateStatus(final String operateStatus) {
        this.operateStatus = operateStatus;
    }

    public void setSignUrl(final String signUrl) {
        this.signUrl = signUrl;
    }

    public void setRemark(final String remark) {
        this.remark = remark;
    }

    public void setScore(final Double score) {
        this.score = score;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ProcessLogExcelBo)) return false;
        final ProcessLogExcelBo other = (ProcessLogExcelBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$score = this.getScore();
        final Object other$score = other.getScore();
        if (this$score == null ? other$score != null : !this$score.equals(other$score)) return false;
        final Object this$nodeName = this.getNodeName();
        final Object other$nodeName = other.getNodeName();
        if (this$nodeName == null ? other$nodeName != null : !this$nodeName.equals(other$nodeName)) return false;
        final Object this$operateUserName = this.getOperateUserName();
        final Object other$operateUserName = other.getOperateUserName();
        if (this$operateUserName == null ? other$operateUserName != null : !this$operateUserName.equals(other$operateUserName)) return false;
        final Object this$operateCompanyName = this.getOperateCompanyName();
        final Object other$operateCompanyName = other.getOperateCompanyName();
        if (this$operateCompanyName == null ? other$operateCompanyName != null : !this$operateCompanyName.equals(other$operateCompanyName)) return false;
        final Object this$operateStatus = this.getOperateStatus();
        final Object other$operateStatus = other.getOperateStatus();
        if (this$operateStatus == null ? other$operateStatus != null : !this$operateStatus.equals(other$operateStatus)) return false;
        final Object this$signUrl = this.getSignUrl();
        final Object other$signUrl = other.getSignUrl();
        if (this$signUrl == null ? other$signUrl != null : !this$signUrl.equals(other$signUrl)) return false;
        final Object this$remark = this.getRemark();
        final Object other$remark = other.getRemark();
        if (this$remark == null ? other$remark != null : !this$remark.equals(other$remark)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ProcessLogExcelBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $score = this.getScore();
        result = result * PRIME + ($score == null ? 43 : $score.hashCode());
        final Object $nodeName = this.getNodeName();
        result = result * PRIME + ($nodeName == null ? 43 : $nodeName.hashCode());
        final Object $operateUserName = this.getOperateUserName();
        result = result * PRIME + ($operateUserName == null ? 43 : $operateUserName.hashCode());
        final Object $operateCompanyName = this.getOperateCompanyName();
        result = result * PRIME + ($operateCompanyName == null ? 43 : $operateCompanyName.hashCode());
        final Object $operateStatus = this.getOperateStatus();
        result = result * PRIME + ($operateStatus == null ? 43 : $operateStatus.hashCode());
        final Object $signUrl = this.getSignUrl();
        result = result * PRIME + ($signUrl == null ? 43 : $signUrl.hashCode());
        final Object $remark = this.getRemark();
        result = result * PRIME + ($remark == null ? 43 : $remark.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ProcessLogExcelBo(nodeName=" + this.getNodeName() + ", operateUserName=" + this.getOperateUserName() + ", operateCompanyName=" + this.getOperateCompanyName() + ", operateStatus=" + this.getOperateStatus() + ", signUrl=" + this.getSignUrl() + ", remark=" + this.getRemark() + ", score=" + this.getScore() + ", createTime=" + this.getCreateTime() + ")";
    }

    public ProcessLogExcelBo() {
    }
}
