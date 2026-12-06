package com.shy.common.dto;

import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.FormPageBo;
import com.shy.common.vo.MemberListItem;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author lxl
 * @Description 会员表单信息
 * @createTime 2024年06月21日 14:07:00
 */
public class OfferFormInfo {
    private Integer shId;
    private Long offerId;
    private Long userId;
    private Long memberId;
    private Long mcId;
    private Integer certId;
    private Integer branchId;
    private String memberNo;
    /**
     * 任职关联会籍类型，与任职列表 offerSource 一致：非会员 / 个人会员 / 单位会员
     */
    private String offerSource;
    private Integer isLunarCalendar;
    @NotNull
    private List<FormPageBo> formPages;

    public Map<String, List<FormAnswerItem>> allAnsMap() {
        return formPages.stream().flatMap(e -> e.getPageFieldAnswers().stream()).flatMap(e -> e.getFields().stream()).collect(Collectors.toMap(FormFieldBo::getAnswerMapKey, FormFieldBo::getAnswerItems, (a, b) -> a));
    }

    public Long getOfferId() {
        return offerId == null ? 0L : offerId;
    }

    public OfferFormInfo() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getUserId() {
        return this.userId;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public Long getMcId() {
        return this.mcId;
    }

    public Integer getCertId() {
        return this.certId;
    }

    public Integer getBranchId() {
        return this.branchId;
    }

    public String getMemberNo() {
        return this.memberNo;
    }

    /**
     * 任职关联会籍类型，与任职列表 offerSource 一致：非会员 / 个人会员 / 单位会员
     */
    public String getOfferSource() {
        return this.offerSource;
    }

    public Integer getIsLunarCalendar() {
        return this.isLunarCalendar;
    }

    public List<FormPageBo> getFormPages() {
        return this.formPages;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setOfferId(final Long offerId) {
        this.offerId = offerId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setMcId(final Long mcId) {
        this.mcId = mcId;
    }

    public void setCertId(final Integer certId) {
        this.certId = certId;
    }

    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    public void setMemberNo(final String memberNo) {
        this.memberNo = memberNo;
    }

    /**
     * 任职关联会籍类型，与任职列表 offerSource 一致：非会员 / 个人会员 / 单位会员
     */
    public void setOfferSource(final String offerSource) {
        this.offerSource = offerSource;
    }

    public void setIsLunarCalendar(final Integer isLunarCalendar) {
        this.isLunarCalendar = isLunarCalendar;
    }

    public void setFormPages(final List<FormPageBo> formPages) {
        this.formPages = formPages;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof OfferFormInfo)) return false;
        final OfferFormInfo other = (OfferFormInfo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$offerId = this.getOfferId();
        final Object other$offerId = other.getOfferId();
        if (this$offerId == null ? other$offerId != null : !this$offerId.equals(other$offerId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$mcId = this.getMcId();
        final Object other$mcId = other.getMcId();
        if (this$mcId == null ? other$mcId != null : !this$mcId.equals(other$mcId)) return false;
        final Object this$certId = this.getCertId();
        final Object other$certId = other.getCertId();
        if (this$certId == null ? other$certId != null : !this$certId.equals(other$certId)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$isLunarCalendar = this.getIsLunarCalendar();
        final Object other$isLunarCalendar = other.getIsLunarCalendar();
        if (this$isLunarCalendar == null ? other$isLunarCalendar != null : !this$isLunarCalendar.equals(other$isLunarCalendar)) return false;
        final Object this$memberNo = this.getMemberNo();
        final Object other$memberNo = other.getMemberNo();
        if (this$memberNo == null ? other$memberNo != null : !this$memberNo.equals(other$memberNo)) return false;
        final Object this$offerSource = this.getOfferSource();
        final Object other$offerSource = other.getOfferSource();
        if (this$offerSource == null ? other$offerSource != null : !this$offerSource.equals(other$offerSource)) return false;
        final Object this$formPages = this.getFormPages();
        final Object other$formPages = other.getFormPages();
        if (this$formPages == null ? other$formPages != null : !this$formPages.equals(other$formPages)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof OfferFormInfo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $offerId = this.getOfferId();
        result = result * PRIME + ($offerId == null ? 43 : $offerId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $mcId = this.getMcId();
        result = result * PRIME + ($mcId == null ? 43 : $mcId.hashCode());
        final Object $certId = this.getCertId();
        result = result * PRIME + ($certId == null ? 43 : $certId.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $isLunarCalendar = this.getIsLunarCalendar();
        result = result * PRIME + ($isLunarCalendar == null ? 43 : $isLunarCalendar.hashCode());
        final Object $memberNo = this.getMemberNo();
        result = result * PRIME + ($memberNo == null ? 43 : $memberNo.hashCode());
        final Object $offerSource = this.getOfferSource();
        result = result * PRIME + ($offerSource == null ? 43 : $offerSource.hashCode());
        final Object $formPages = this.getFormPages();
        result = result * PRIME + ($formPages == null ? 43 : $formPages.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "OfferFormInfo(shId=" + this.getShId() + ", offerId=" + this.getOfferId() + ", userId=" + this.getUserId() + ", memberId=" + this.getMemberId() + ", mcId=" + this.getMcId() + ", certId=" + this.getCertId() + ", branchId=" + this.getBranchId() + ", memberNo=" + this.getMemberNo() + ", offerSource=" + this.getOfferSource() + ", isLunarCalendar=" + this.getIsLunarCalendar() + ", formPages=" + this.getFormPages() + ")";
    }
}
