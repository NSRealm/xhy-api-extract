package com.shy.common.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;

/**
 * 数据备份数量vo
 * @author ：ZhaoYuhao
 * @date   ：2025/4/11 15:07
 */
public class DataBackUpNumRespVo implements Serializable {
    /**
     * 信息发布
     */
    @Schema(description = "导出新闻动态数量")
    private Integer exportArticleNum;
    @Schema(description = "导出信息收集数量")
    private Integer exportCollectInfoNum;
    @Schema(description = "导出问卷调查数量")
    private Integer exportQuestionsNum;
    /**
     * 用户数据
     */
    @Schema(description = "导出会员列表数量")
    private Integer exportMemberNum;
    @Schema(description = "导出入会申请数量")
    private Integer exportApplyUserNum;
    @Schema(description = "导出专家列表数量")
    private Integer exportExpertNum;
    @Schema(description = "导出专家申请数量")
    private Integer exportExpertApplyNum;
    @Schema(description = "导出从业人员数量")
    private Integer exportPractitionerNum;
    @Schema(description = "导出从业机构数量")
    private Integer exportPracticalCompanyNum;
    @Schema(description = "导出用户列表数量")
    private Integer exportUserNum;
    @Schema(description = "导出单位列表数量")
    private Integer exportCompanyNum;
    /**
     * 活动数据
     */
    @Schema(description = "导出活动列表数量")
    private Integer exportActivityNum;
    @Schema(description = "导出报名列表数量")
    private Integer exportActivitySignUpNum;
    /**
     * 财务数据
     */
    @Schema(description = "导出对公转账数量")
    private Integer exportOfflinePayNum;
    @Schema(description = "导出会费缴纳数量")
    private Integer exportMemberShipNum;
    @Schema(description = "导出服务订单数量")
    private Integer exportOrderListNum;

    public DataBackUpNumRespVo() {
    }

    /**
     * 信息发布
     */
    public Integer getExportArticleNum() {
        return this.exportArticleNum;
    }

    public Integer getExportCollectInfoNum() {
        return this.exportCollectInfoNum;
    }

    public Integer getExportQuestionsNum() {
        return this.exportQuestionsNum;
    }

    /**
     * 用户数据
     */
    public Integer getExportMemberNum() {
        return this.exportMemberNum;
    }

    public Integer getExportApplyUserNum() {
        return this.exportApplyUserNum;
    }

    public Integer getExportExpertNum() {
        return this.exportExpertNum;
    }

    public Integer getExportExpertApplyNum() {
        return this.exportExpertApplyNum;
    }

    public Integer getExportPractitionerNum() {
        return this.exportPractitionerNum;
    }

    public Integer getExportPracticalCompanyNum() {
        return this.exportPracticalCompanyNum;
    }

    public Integer getExportUserNum() {
        return this.exportUserNum;
    }

    public Integer getExportCompanyNum() {
        return this.exportCompanyNum;
    }

    /**
     * 活动数据
     */
    public Integer getExportActivityNum() {
        return this.exportActivityNum;
    }

    public Integer getExportActivitySignUpNum() {
        return this.exportActivitySignUpNum;
    }

    /**
     * 财务数据
     */
    public Integer getExportOfflinePayNum() {
        return this.exportOfflinePayNum;
    }

    public Integer getExportMemberShipNum() {
        return this.exportMemberShipNum;
    }

    public Integer getExportOrderListNum() {
        return this.exportOrderListNum;
    }

    /**
     * 信息发布
     */
    public void setExportArticleNum(final Integer exportArticleNum) {
        this.exportArticleNum = exportArticleNum;
    }

    public void setExportCollectInfoNum(final Integer exportCollectInfoNum) {
        this.exportCollectInfoNum = exportCollectInfoNum;
    }

    public void setExportQuestionsNum(final Integer exportQuestionsNum) {
        this.exportQuestionsNum = exportQuestionsNum;
    }

    /**
     * 用户数据
     */
    public void setExportMemberNum(final Integer exportMemberNum) {
        this.exportMemberNum = exportMemberNum;
    }

    public void setExportApplyUserNum(final Integer exportApplyUserNum) {
        this.exportApplyUserNum = exportApplyUserNum;
    }

    public void setExportExpertNum(final Integer exportExpertNum) {
        this.exportExpertNum = exportExpertNum;
    }

    public void setExportExpertApplyNum(final Integer exportExpertApplyNum) {
        this.exportExpertApplyNum = exportExpertApplyNum;
    }

    public void setExportPractitionerNum(final Integer exportPractitionerNum) {
        this.exportPractitionerNum = exportPractitionerNum;
    }

    public void setExportPracticalCompanyNum(final Integer exportPracticalCompanyNum) {
        this.exportPracticalCompanyNum = exportPracticalCompanyNum;
    }

    public void setExportUserNum(final Integer exportUserNum) {
        this.exportUserNum = exportUserNum;
    }

    public void setExportCompanyNum(final Integer exportCompanyNum) {
        this.exportCompanyNum = exportCompanyNum;
    }

    /**
     * 活动数据
     */
    public void setExportActivityNum(final Integer exportActivityNum) {
        this.exportActivityNum = exportActivityNum;
    }

    public void setExportActivitySignUpNum(final Integer exportActivitySignUpNum) {
        this.exportActivitySignUpNum = exportActivitySignUpNum;
    }

    /**
     * 财务数据
     */
    public void setExportOfflinePayNum(final Integer exportOfflinePayNum) {
        this.exportOfflinePayNum = exportOfflinePayNum;
    }

    public void setExportMemberShipNum(final Integer exportMemberShipNum) {
        this.exportMemberShipNum = exportMemberShipNum;
    }

    public void setExportOrderListNum(final Integer exportOrderListNum) {
        this.exportOrderListNum = exportOrderListNum;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof DataBackUpNumRespVo)) return false;
        final DataBackUpNumRespVo other = (DataBackUpNumRespVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$exportArticleNum = this.getExportArticleNum();
        final Object other$exportArticleNum = other.getExportArticleNum();
        if (this$exportArticleNum == null ? other$exportArticleNum != null : !this$exportArticleNum.equals(other$exportArticleNum)) return false;
        final Object this$exportCollectInfoNum = this.getExportCollectInfoNum();
        final Object other$exportCollectInfoNum = other.getExportCollectInfoNum();
        if (this$exportCollectInfoNum == null ? other$exportCollectInfoNum != null : !this$exportCollectInfoNum.equals(other$exportCollectInfoNum)) return false;
        final Object this$exportQuestionsNum = this.getExportQuestionsNum();
        final Object other$exportQuestionsNum = other.getExportQuestionsNum();
        if (this$exportQuestionsNum == null ? other$exportQuestionsNum != null : !this$exportQuestionsNum.equals(other$exportQuestionsNum)) return false;
        final Object this$exportMemberNum = this.getExportMemberNum();
        final Object other$exportMemberNum = other.getExportMemberNum();
        if (this$exportMemberNum == null ? other$exportMemberNum != null : !this$exportMemberNum.equals(other$exportMemberNum)) return false;
        final Object this$exportApplyUserNum = this.getExportApplyUserNum();
        final Object other$exportApplyUserNum = other.getExportApplyUserNum();
        if (this$exportApplyUserNum == null ? other$exportApplyUserNum != null : !this$exportApplyUserNum.equals(other$exportApplyUserNum)) return false;
        final Object this$exportExpertNum = this.getExportExpertNum();
        final Object other$exportExpertNum = other.getExportExpertNum();
        if (this$exportExpertNum == null ? other$exportExpertNum != null : !this$exportExpertNum.equals(other$exportExpertNum)) return false;
        final Object this$exportExpertApplyNum = this.getExportExpertApplyNum();
        final Object other$exportExpertApplyNum = other.getExportExpertApplyNum();
        if (this$exportExpertApplyNum == null ? other$exportExpertApplyNum != null : !this$exportExpertApplyNum.equals(other$exportExpertApplyNum)) return false;
        final Object this$exportPractitionerNum = this.getExportPractitionerNum();
        final Object other$exportPractitionerNum = other.getExportPractitionerNum();
        if (this$exportPractitionerNum == null ? other$exportPractitionerNum != null : !this$exportPractitionerNum.equals(other$exportPractitionerNum)) return false;
        final Object this$exportPracticalCompanyNum = this.getExportPracticalCompanyNum();
        final Object other$exportPracticalCompanyNum = other.getExportPracticalCompanyNum();
        if (this$exportPracticalCompanyNum == null ? other$exportPracticalCompanyNum != null : !this$exportPracticalCompanyNum.equals(other$exportPracticalCompanyNum)) return false;
        final Object this$exportUserNum = this.getExportUserNum();
        final Object other$exportUserNum = other.getExportUserNum();
        if (this$exportUserNum == null ? other$exportUserNum != null : !this$exportUserNum.equals(other$exportUserNum)) return false;
        final Object this$exportCompanyNum = this.getExportCompanyNum();
        final Object other$exportCompanyNum = other.getExportCompanyNum();
        if (this$exportCompanyNum == null ? other$exportCompanyNum != null : !this$exportCompanyNum.equals(other$exportCompanyNum)) return false;
        final Object this$exportActivityNum = this.getExportActivityNum();
        final Object other$exportActivityNum = other.getExportActivityNum();
        if (this$exportActivityNum == null ? other$exportActivityNum != null : !this$exportActivityNum.equals(other$exportActivityNum)) return false;
        final Object this$exportActivitySignUpNum = this.getExportActivitySignUpNum();
        final Object other$exportActivitySignUpNum = other.getExportActivitySignUpNum();
        if (this$exportActivitySignUpNum == null ? other$exportActivitySignUpNum != null : !this$exportActivitySignUpNum.equals(other$exportActivitySignUpNum)) return false;
        final Object this$exportOfflinePayNum = this.getExportOfflinePayNum();
        final Object other$exportOfflinePayNum = other.getExportOfflinePayNum();
        if (this$exportOfflinePayNum == null ? other$exportOfflinePayNum != null : !this$exportOfflinePayNum.equals(other$exportOfflinePayNum)) return false;
        final Object this$exportMemberShipNum = this.getExportMemberShipNum();
        final Object other$exportMemberShipNum = other.getExportMemberShipNum();
        if (this$exportMemberShipNum == null ? other$exportMemberShipNum != null : !this$exportMemberShipNum.equals(other$exportMemberShipNum)) return false;
        final Object this$exportOrderListNum = this.getExportOrderListNum();
        final Object other$exportOrderListNum = other.getExportOrderListNum();
        if (this$exportOrderListNum == null ? other$exportOrderListNum != null : !this$exportOrderListNum.equals(other$exportOrderListNum)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof DataBackUpNumRespVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $exportArticleNum = this.getExportArticleNum();
        result = result * PRIME + ($exportArticleNum == null ? 43 : $exportArticleNum.hashCode());
        final Object $exportCollectInfoNum = this.getExportCollectInfoNum();
        result = result * PRIME + ($exportCollectInfoNum == null ? 43 : $exportCollectInfoNum.hashCode());
        final Object $exportQuestionsNum = this.getExportQuestionsNum();
        result = result * PRIME + ($exportQuestionsNum == null ? 43 : $exportQuestionsNum.hashCode());
        final Object $exportMemberNum = this.getExportMemberNum();
        result = result * PRIME + ($exportMemberNum == null ? 43 : $exportMemberNum.hashCode());
        final Object $exportApplyUserNum = this.getExportApplyUserNum();
        result = result * PRIME + ($exportApplyUserNum == null ? 43 : $exportApplyUserNum.hashCode());
        final Object $exportExpertNum = this.getExportExpertNum();
        result = result * PRIME + ($exportExpertNum == null ? 43 : $exportExpertNum.hashCode());
        final Object $exportExpertApplyNum = this.getExportExpertApplyNum();
        result = result * PRIME + ($exportExpertApplyNum == null ? 43 : $exportExpertApplyNum.hashCode());
        final Object $exportPractitionerNum = this.getExportPractitionerNum();
        result = result * PRIME + ($exportPractitionerNum == null ? 43 : $exportPractitionerNum.hashCode());
        final Object $exportPracticalCompanyNum = this.getExportPracticalCompanyNum();
        result = result * PRIME + ($exportPracticalCompanyNum == null ? 43 : $exportPracticalCompanyNum.hashCode());
        final Object $exportUserNum = this.getExportUserNum();
        result = result * PRIME + ($exportUserNum == null ? 43 : $exportUserNum.hashCode());
        final Object $exportCompanyNum = this.getExportCompanyNum();
        result = result * PRIME + ($exportCompanyNum == null ? 43 : $exportCompanyNum.hashCode());
        final Object $exportActivityNum = this.getExportActivityNum();
        result = result * PRIME + ($exportActivityNum == null ? 43 : $exportActivityNum.hashCode());
        final Object $exportActivitySignUpNum = this.getExportActivitySignUpNum();
        result = result * PRIME + ($exportActivitySignUpNum == null ? 43 : $exportActivitySignUpNum.hashCode());
        final Object $exportOfflinePayNum = this.getExportOfflinePayNum();
        result = result * PRIME + ($exportOfflinePayNum == null ? 43 : $exportOfflinePayNum.hashCode());
        final Object $exportMemberShipNum = this.getExportMemberShipNum();
        result = result * PRIME + ($exportMemberShipNum == null ? 43 : $exportMemberShipNum.hashCode());
        final Object $exportOrderListNum = this.getExportOrderListNum();
        result = result * PRIME + ($exportOrderListNum == null ? 43 : $exportOrderListNum.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "DataBackUpNumRespVo(exportArticleNum=" + this.getExportArticleNum() + ", exportCollectInfoNum=" + this.getExportCollectInfoNum() + ", exportQuestionsNum=" + this.getExportQuestionsNum() + ", exportMemberNum=" + this.getExportMemberNum() + ", exportApplyUserNum=" + this.getExportApplyUserNum() + ", exportExpertNum=" + this.getExportExpertNum() + ", exportExpertApplyNum=" + this.getExportExpertApplyNum() + ", exportPractitionerNum=" + this.getExportPractitionerNum() + ", exportPracticalCompanyNum=" + this.getExportPracticalCompanyNum() + ", exportUserNum=" + this.getExportUserNum() + ", exportCompanyNum=" + this.getExportCompanyNum() + ", exportActivityNum=" + this.getExportActivityNum() + ", exportActivitySignUpNum=" + this.getExportActivitySignUpNum() + ", exportOfflinePayNum=" + this.getExportOfflinePayNum() + ", exportMemberShipNum=" + this.getExportMemberShipNum() + ", exportOrderListNum=" + this.getExportOrderListNum() + ")";
    }
}
