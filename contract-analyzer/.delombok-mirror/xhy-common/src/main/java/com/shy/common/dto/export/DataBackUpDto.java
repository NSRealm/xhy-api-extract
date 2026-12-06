package com.shy.common.dto.export;

import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.media.Schema;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

/**
 * 数据备份请求dto
 * @author ：ZhaoYuhao
 * @date   ：2025/4/2 14:56
 */
@Schema(description = "数据备份dto")
public class DataBackUpDto implements Serializable {
    @NotNull
    @Schema(description = "协会id")
    private Integer shId;
    @Schema(description = "开始时间")
    private Date startTime;
    @Schema(description = "结束时间")
    private Date endTime;
    /**
     * 信息发布
     */
    @Schema(description = "是否导出新闻动态")
    private Boolean isExportArticle;
    @Schema(description = "是否导出信息收集")
    private Boolean isExportCollectInfo;
    @Schema(description = "是否导出问卷调查")
    private Boolean isExportQuestions;
    /**
     * 用户数据
     */
    @Schema(description = "是否导出会员列表")
    private Boolean isExportMember;
    @Schema(description = "是否导出入会申请")
    private Boolean isExportApplyUser;
    @Schema(description = "是否导出专家列表")
    private Boolean isExportExpert;
    @Schema(description = "是否导出专家申请")
    private Boolean isExportExpertApply;
    @Schema(description = "是否导出从业人员")
    private Boolean isExportPractitioner;
    @Schema(description = "是否导出从业机构")
    private Boolean isExportPracticalCompany;
    @Schema(description = "是否导出用户列表")
    private Boolean isExportUser;
    @Schema(description = "是否导出单位列表")
    private Boolean isExportCompany;
    /**
     * 活动数据
     */
    @Schema(description = "是否导出活动列表")
    private Boolean isExportActivity;
    @Schema(description = "是否导出报名列表")
    private Boolean isExportActivitySignUp;
    /**
     * 财务数据
     */
    @Schema(description = "是否导出对公转账")
    private Boolean isExportOfflinePay;
    @Schema(description = "是否导出会费缴纳")
    private Boolean isExportMemberShip;
    @Schema(description = "是否导出服务订单")
    private Boolean isExportOrderList;

    public DataBackUpDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Date getStartTime() {
        return this.startTime;
    }

    public Date getEndTime() {
        return this.endTime;
    }

    /**
     * 信息发布
     */
    public Boolean getIsExportArticle() {
        return this.isExportArticle;
    }

    public Boolean getIsExportCollectInfo() {
        return this.isExportCollectInfo;
    }

    public Boolean getIsExportQuestions() {
        return this.isExportQuestions;
    }

    /**
     * 用户数据
     */
    public Boolean getIsExportMember() {
        return this.isExportMember;
    }

    public Boolean getIsExportApplyUser() {
        return this.isExportApplyUser;
    }

    public Boolean getIsExportExpert() {
        return this.isExportExpert;
    }

    public Boolean getIsExportExpertApply() {
        return this.isExportExpertApply;
    }

    public Boolean getIsExportPractitioner() {
        return this.isExportPractitioner;
    }

    public Boolean getIsExportPracticalCompany() {
        return this.isExportPracticalCompany;
    }

    public Boolean getIsExportUser() {
        return this.isExportUser;
    }

    public Boolean getIsExportCompany() {
        return this.isExportCompany;
    }

    /**
     * 活动数据
     */
    public Boolean getIsExportActivity() {
        return this.isExportActivity;
    }

    public Boolean getIsExportActivitySignUp() {
        return this.isExportActivitySignUp;
    }

    /**
     * 财务数据
     */
    public Boolean getIsExportOfflinePay() {
        return this.isExportOfflinePay;
    }

    public Boolean getIsExportMemberShip() {
        return this.isExportMemberShip;
    }

    public Boolean getIsExportOrderList() {
        return this.isExportOrderList;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setStartTime(final Date startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(final Date endTime) {
        this.endTime = endTime;
    }

    /**
     * 信息发布
     */
    public void setIsExportArticle(final Boolean isExportArticle) {
        this.isExportArticle = isExportArticle;
    }

    public void setIsExportCollectInfo(final Boolean isExportCollectInfo) {
        this.isExportCollectInfo = isExportCollectInfo;
    }

    public void setIsExportQuestions(final Boolean isExportQuestions) {
        this.isExportQuestions = isExportQuestions;
    }

    /**
     * 用户数据
     */
    public void setIsExportMember(final Boolean isExportMember) {
        this.isExportMember = isExportMember;
    }

    public void setIsExportApplyUser(final Boolean isExportApplyUser) {
        this.isExportApplyUser = isExportApplyUser;
    }

    public void setIsExportExpert(final Boolean isExportExpert) {
        this.isExportExpert = isExportExpert;
    }

    public void setIsExportExpertApply(final Boolean isExportExpertApply) {
        this.isExportExpertApply = isExportExpertApply;
    }

    public void setIsExportPractitioner(final Boolean isExportPractitioner) {
        this.isExportPractitioner = isExportPractitioner;
    }

    public void setIsExportPracticalCompany(final Boolean isExportPracticalCompany) {
        this.isExportPracticalCompany = isExportPracticalCompany;
    }

    public void setIsExportUser(final Boolean isExportUser) {
        this.isExportUser = isExportUser;
    }

    public void setIsExportCompany(final Boolean isExportCompany) {
        this.isExportCompany = isExportCompany;
    }

    /**
     * 活动数据
     */
    public void setIsExportActivity(final Boolean isExportActivity) {
        this.isExportActivity = isExportActivity;
    }

    public void setIsExportActivitySignUp(final Boolean isExportActivitySignUp) {
        this.isExportActivitySignUp = isExportActivitySignUp;
    }

    /**
     * 财务数据
     */
    public void setIsExportOfflinePay(final Boolean isExportOfflinePay) {
        this.isExportOfflinePay = isExportOfflinePay;
    }

    public void setIsExportMemberShip(final Boolean isExportMemberShip) {
        this.isExportMemberShip = isExportMemberShip;
    }

    public void setIsExportOrderList(final Boolean isExportOrderList) {
        this.isExportOrderList = isExportOrderList;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof DataBackUpDto)) return false;
        final DataBackUpDto other = (DataBackUpDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$isExportArticle = this.getIsExportArticle();
        final Object other$isExportArticle = other.getIsExportArticle();
        if (this$isExportArticle == null ? other$isExportArticle != null : !this$isExportArticle.equals(other$isExportArticle)) return false;
        final Object this$isExportCollectInfo = this.getIsExportCollectInfo();
        final Object other$isExportCollectInfo = other.getIsExportCollectInfo();
        if (this$isExportCollectInfo == null ? other$isExportCollectInfo != null : !this$isExportCollectInfo.equals(other$isExportCollectInfo)) return false;
        final Object this$isExportQuestions = this.getIsExportQuestions();
        final Object other$isExportQuestions = other.getIsExportQuestions();
        if (this$isExportQuestions == null ? other$isExportQuestions != null : !this$isExportQuestions.equals(other$isExportQuestions)) return false;
        final Object this$isExportMember = this.getIsExportMember();
        final Object other$isExportMember = other.getIsExportMember();
        if (this$isExportMember == null ? other$isExportMember != null : !this$isExportMember.equals(other$isExportMember)) return false;
        final Object this$isExportApplyUser = this.getIsExportApplyUser();
        final Object other$isExportApplyUser = other.getIsExportApplyUser();
        if (this$isExportApplyUser == null ? other$isExportApplyUser != null : !this$isExportApplyUser.equals(other$isExportApplyUser)) return false;
        final Object this$isExportExpert = this.getIsExportExpert();
        final Object other$isExportExpert = other.getIsExportExpert();
        if (this$isExportExpert == null ? other$isExportExpert != null : !this$isExportExpert.equals(other$isExportExpert)) return false;
        final Object this$isExportExpertApply = this.getIsExportExpertApply();
        final Object other$isExportExpertApply = other.getIsExportExpertApply();
        if (this$isExportExpertApply == null ? other$isExportExpertApply != null : !this$isExportExpertApply.equals(other$isExportExpertApply)) return false;
        final Object this$isExportPractitioner = this.getIsExportPractitioner();
        final Object other$isExportPractitioner = other.getIsExportPractitioner();
        if (this$isExportPractitioner == null ? other$isExportPractitioner != null : !this$isExportPractitioner.equals(other$isExportPractitioner)) return false;
        final Object this$isExportPracticalCompany = this.getIsExportPracticalCompany();
        final Object other$isExportPracticalCompany = other.getIsExportPracticalCompany();
        if (this$isExportPracticalCompany == null ? other$isExportPracticalCompany != null : !this$isExportPracticalCompany.equals(other$isExportPracticalCompany)) return false;
        final Object this$isExportUser = this.getIsExportUser();
        final Object other$isExportUser = other.getIsExportUser();
        if (this$isExportUser == null ? other$isExportUser != null : !this$isExportUser.equals(other$isExportUser)) return false;
        final Object this$isExportCompany = this.getIsExportCompany();
        final Object other$isExportCompany = other.getIsExportCompany();
        if (this$isExportCompany == null ? other$isExportCompany != null : !this$isExportCompany.equals(other$isExportCompany)) return false;
        final Object this$isExportActivity = this.getIsExportActivity();
        final Object other$isExportActivity = other.getIsExportActivity();
        if (this$isExportActivity == null ? other$isExportActivity != null : !this$isExportActivity.equals(other$isExportActivity)) return false;
        final Object this$isExportActivitySignUp = this.getIsExportActivitySignUp();
        final Object other$isExportActivitySignUp = other.getIsExportActivitySignUp();
        if (this$isExportActivitySignUp == null ? other$isExportActivitySignUp != null : !this$isExportActivitySignUp.equals(other$isExportActivitySignUp)) return false;
        final Object this$isExportOfflinePay = this.getIsExportOfflinePay();
        final Object other$isExportOfflinePay = other.getIsExportOfflinePay();
        if (this$isExportOfflinePay == null ? other$isExportOfflinePay != null : !this$isExportOfflinePay.equals(other$isExportOfflinePay)) return false;
        final Object this$isExportMemberShip = this.getIsExportMemberShip();
        final Object other$isExportMemberShip = other.getIsExportMemberShip();
        if (this$isExportMemberShip == null ? other$isExportMemberShip != null : !this$isExportMemberShip.equals(other$isExportMemberShip)) return false;
        final Object this$isExportOrderList = this.getIsExportOrderList();
        final Object other$isExportOrderList = other.getIsExportOrderList();
        if (this$isExportOrderList == null ? other$isExportOrderList != null : !this$isExportOrderList.equals(other$isExportOrderList)) return false;
        final Object this$startTime = this.getStartTime();
        final Object other$startTime = other.getStartTime();
        if (this$startTime == null ? other$startTime != null : !this$startTime.equals(other$startTime)) return false;
        final Object this$endTime = this.getEndTime();
        final Object other$endTime = other.getEndTime();
        if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof DataBackUpDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $isExportArticle = this.getIsExportArticle();
        result = result * PRIME + ($isExportArticle == null ? 43 : $isExportArticle.hashCode());
        final Object $isExportCollectInfo = this.getIsExportCollectInfo();
        result = result * PRIME + ($isExportCollectInfo == null ? 43 : $isExportCollectInfo.hashCode());
        final Object $isExportQuestions = this.getIsExportQuestions();
        result = result * PRIME + ($isExportQuestions == null ? 43 : $isExportQuestions.hashCode());
        final Object $isExportMember = this.getIsExportMember();
        result = result * PRIME + ($isExportMember == null ? 43 : $isExportMember.hashCode());
        final Object $isExportApplyUser = this.getIsExportApplyUser();
        result = result * PRIME + ($isExportApplyUser == null ? 43 : $isExportApplyUser.hashCode());
        final Object $isExportExpert = this.getIsExportExpert();
        result = result * PRIME + ($isExportExpert == null ? 43 : $isExportExpert.hashCode());
        final Object $isExportExpertApply = this.getIsExportExpertApply();
        result = result * PRIME + ($isExportExpertApply == null ? 43 : $isExportExpertApply.hashCode());
        final Object $isExportPractitioner = this.getIsExportPractitioner();
        result = result * PRIME + ($isExportPractitioner == null ? 43 : $isExportPractitioner.hashCode());
        final Object $isExportPracticalCompany = this.getIsExportPracticalCompany();
        result = result * PRIME + ($isExportPracticalCompany == null ? 43 : $isExportPracticalCompany.hashCode());
        final Object $isExportUser = this.getIsExportUser();
        result = result * PRIME + ($isExportUser == null ? 43 : $isExportUser.hashCode());
        final Object $isExportCompany = this.getIsExportCompany();
        result = result * PRIME + ($isExportCompany == null ? 43 : $isExportCompany.hashCode());
        final Object $isExportActivity = this.getIsExportActivity();
        result = result * PRIME + ($isExportActivity == null ? 43 : $isExportActivity.hashCode());
        final Object $isExportActivitySignUp = this.getIsExportActivitySignUp();
        result = result * PRIME + ($isExportActivitySignUp == null ? 43 : $isExportActivitySignUp.hashCode());
        final Object $isExportOfflinePay = this.getIsExportOfflinePay();
        result = result * PRIME + ($isExportOfflinePay == null ? 43 : $isExportOfflinePay.hashCode());
        final Object $isExportMemberShip = this.getIsExportMemberShip();
        result = result * PRIME + ($isExportMemberShip == null ? 43 : $isExportMemberShip.hashCode());
        final Object $isExportOrderList = this.getIsExportOrderList();
        result = result * PRIME + ($isExportOrderList == null ? 43 : $isExportOrderList.hashCode());
        final Object $startTime = this.getStartTime();
        result = result * PRIME + ($startTime == null ? 43 : $startTime.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "DataBackUpDto(shId=" + this.getShId() + ", startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ", isExportArticle=" + this.getIsExportArticle() + ", isExportCollectInfo=" + this.getIsExportCollectInfo() + ", isExportQuestions=" + this.getIsExportQuestions() + ", isExportMember=" + this.getIsExportMember() + ", isExportApplyUser=" + this.getIsExportApplyUser() + ", isExportExpert=" + this.getIsExportExpert() + ", isExportExpertApply=" + this.getIsExportExpertApply() + ", isExportPractitioner=" + this.getIsExportPractitioner() + ", isExportPracticalCompany=" + this.getIsExportPracticalCompany() + ", isExportUser=" + this.getIsExportUser() + ", isExportCompany=" + this.getIsExportCompany() + ", isExportActivity=" + this.getIsExportActivity() + ", isExportActivitySignUp=" + this.getIsExportActivitySignUp() + ", isExportOfflinePay=" + this.getIsExportOfflinePay() + ", isExportMemberShip=" + this.getIsExportMemberShip() + ", isExportOrderList=" + this.getIsExportOrderList() + ")";
    }
}
