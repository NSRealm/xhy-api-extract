package com.shy.common.dto;

import cn.hutool.core.util.StrUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 会员名片设置dto
 * @author ：ZhaoYuhao
 * @date   ：2025/4/29 12:35
 */
public class BusinessCardConfigDto implements Serializable {
    /**
     * 个人名片关联证书 （证书id ,隔开）
     */
    @Schema(description = "个人名片关联证书 （证书id ,隔开）")
    private String personalRelativeCert;
    /**
     * 单位名片关联证书 （证书id ,隔开）
     */
    @Schema(description = "单位名片关联证书 （证书id ,隔开）")
    private String companyRelativeCert;
    /**
     * 任职名片关联证书 （证书id ,隔开）
     */
    @Schema(description = "任职名片关联证书 （证书id ,隔开）")
    private String offerRelativeCert;

    /**
     * 获取个人名片关联证书idList
     * @return
     */
    public List<Integer> getpersonalRelativeCertList() {
        List<Integer> list = new ArrayList<>();
        if (StrUtil.isBlank(personalRelativeCert)) {
            return list;
        }
        return Arrays.stream(personalRelativeCert.split(",")).map(Integer::valueOf).collect(Collectors.toList());
    }

    /**
     * 获取单位名片关联证书idList
     * @return
     */
    public List<Integer> getcompanyRelativeCertList() {
        List<Integer> list = new ArrayList<>();
        if (StrUtil.isBlank(companyRelativeCert)) {
            return list;
        }
        return Arrays.stream(companyRelativeCert.split(",")).map(Integer::valueOf).collect(Collectors.toList());
    }

    /**
     * 获取任职名片关联证书idList
     * @return
     */
    public List<Integer> getofferRelativeCertList() {
        List<Integer> list = new ArrayList<>();
        if (StrUtil.isBlank(offerRelativeCert)) {
            return list;
        }
        return Arrays.stream(offerRelativeCert.split(",")).map(Integer::valueOf).collect(Collectors.toList());
    }

    /**
     * 个人名片关联证书 （证书id ,隔开）
     */
    public String getPersonalRelativeCert() {
        return this.personalRelativeCert;
    }

    /**
     * 单位名片关联证书 （证书id ,隔开）
     */
    public String getCompanyRelativeCert() {
        return this.companyRelativeCert;
    }

    /**
     * 任职名片关联证书 （证书id ,隔开）
     */
    public String getOfferRelativeCert() {
        return this.offerRelativeCert;
    }

    /**
     * 个人名片关联证书 （证书id ,隔开）
     */
    public void setPersonalRelativeCert(final String personalRelativeCert) {
        this.personalRelativeCert = personalRelativeCert;
    }

    /**
     * 单位名片关联证书 （证书id ,隔开）
     */
    public void setCompanyRelativeCert(final String companyRelativeCert) {
        this.companyRelativeCert = companyRelativeCert;
    }

    /**
     * 任职名片关联证书 （证书id ,隔开）
     */
    public void setOfferRelativeCert(final String offerRelativeCert) {
        this.offerRelativeCert = offerRelativeCert;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof BusinessCardConfigDto)) return false;
        final BusinessCardConfigDto other = (BusinessCardConfigDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$personalRelativeCert = this.getPersonalRelativeCert();
        final Object other$personalRelativeCert = other.getPersonalRelativeCert();
        if (this$personalRelativeCert == null ? other$personalRelativeCert != null : !this$personalRelativeCert.equals(other$personalRelativeCert)) return false;
        final Object this$companyRelativeCert = this.getCompanyRelativeCert();
        final Object other$companyRelativeCert = other.getCompanyRelativeCert();
        if (this$companyRelativeCert == null ? other$companyRelativeCert != null : !this$companyRelativeCert.equals(other$companyRelativeCert)) return false;
        final Object this$offerRelativeCert = this.getOfferRelativeCert();
        final Object other$offerRelativeCert = other.getOfferRelativeCert();
        if (this$offerRelativeCert == null ? other$offerRelativeCert != null : !this$offerRelativeCert.equals(other$offerRelativeCert)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof BusinessCardConfigDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $personalRelativeCert = this.getPersonalRelativeCert();
        result = result * PRIME + ($personalRelativeCert == null ? 43 : $personalRelativeCert.hashCode());
        final Object $companyRelativeCert = this.getCompanyRelativeCert();
        result = result * PRIME + ($companyRelativeCert == null ? 43 : $companyRelativeCert.hashCode());
        final Object $offerRelativeCert = this.getOfferRelativeCert();
        result = result * PRIME + ($offerRelativeCert == null ? 43 : $offerRelativeCert.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "BusinessCardConfigDto(personalRelativeCert=" + this.getPersonalRelativeCert() + ", companyRelativeCert=" + this.getCompanyRelativeCert() + ", offerRelativeCert=" + this.getOfferRelativeCert() + ")";
    }

    public BusinessCardConfigDto() {
    }
}
