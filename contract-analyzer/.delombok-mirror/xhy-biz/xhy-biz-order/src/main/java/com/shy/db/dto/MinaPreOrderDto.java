package com.shy.db.dto;

import cn.hutool.core.collection.CollUtil;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.shy.db.entity.XhyFormAnswer;
import com.shy.db.entity.XhyShipAddress;
import com.shy.db.spi.order.PreOrderSignUpUser;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/8/16
 */
public class MinaPreOrderDto {
    @NotNull(message = "shId can\'t be null!")
    private Integer shId;
    private String openId;
    @NotNull(message = "orderSn can\'t be null!")
    private Long orderSn;
    @NotNull(message = "orderType can\'t be null!")
    private Integer orderType;
    /**
     * 应支付金额
     */
    @NotNull(message = "fee can\'t be null!")
    private BigDecimal fee;
    private String minaVersion;
    /**
     * 报名类型 见 SignUpTypeEnum
     */
    private Integer signType;
    /**
     * 是否本人报名：1-本人报名，0-多人/代人报名，null-旧客户端兼容
     */
    private Integer selfRegister;
    /**
     * 报名事项id
     */
    private Long suId;
    /**
     * 报名请求id
     */
    private Long requestId;
    /**
     * 现场支付
     */
    private boolean livePay;
    /**
     * 报名事项id
     */
    private Long signUserId;
    /**
     * 分享人id
     */
    private Long shareUser;
    /**
     * 多项缴费明细
     */
    private List<MultiFeeDto> multiFees;
    private Long applyId;
    private List<Long> applyIds;
    /**
     * 捐款人信息
     */
    private String username;
    private String companyName;
    private String companyJob;
    private String note;
    /**
     * 发票信息
     */
    private String invoiceHeader;
    /**
     * 开票给 1-个人 2-单位
     */
    private Integer invoicingTo = 1;
    private String taxNumber;
    private String registerPlace;
    private String companyPhone;
    /**
     * 开票人手机号
     */
    private String payerPhone;
    private String contactUser;
    private String contactMobile;
    private String bank;
    private String bankAccount;
    private String email;
    private String invoiceNote;
    private String mailAddress;
    private Boolean invoice = false;
    private Boolean specialTicket = false;
    private Long userId;
    private Long memberId;
    /**
     * 任务ID
     */
    private Long executorId;
    /**
     * 批量缴纳会费的memberId
     */
    private List<Long> multiMemberIds;
    /**
     * 2.8.2开始使用signUpUsers接收报名人员信息（投影 DTO，避免 order 反向依赖 signup 实体）
     */
    private List<PreOrderSignUpUser> signUpUsers;
    /**
     * 2.8.2起下面四个弃用，统一使用signUpUsers接收报名人员信息
     */
    private List<PreOrderSignUpUser> activityUsers;
    private List<PreOrderSignUpUser> trainingUsers;
    private List<PreOrderSignUpUser> examinationUsers;
    private List<PreOrderSignUpUser> exhibitionUsers;
    /**
     * 2.8.2起弃用
     */
    private Long chosenFeeId;
    /**
     * 2.8.2起弃用
     */
    private List<Long> chosenFeeIds;
    private int codeNum;
    private String payTicket;
    private Boolean offline = false;
    private Integer requestVersion;
    private Integer memberFeePricingVersion;
    private String memberFeeOptionKey;
    private String memberFeeTermType;
    private Integer payYear = 1;
    /**
     * 会费套餐能力由服务端按请求来源判定，禁止客户端通过请求体指定。
     */
    @JsonIgnore
    private boolean memberFeePricingV2Supported;
    /**
     * 催缴分支机构
     */
    private Integer urgeBranchId;
    /**
     * 自然年缴费模式下的缴费年份
     */
    private String paymentYear;
    /**
     * 往年会费指定自然年（缴往年，与续费起点无关；非等级变更补差价）
     */
    private Integer backPayYear;
    private XhyShipAddress address;
    private Long mcId;
    /**
     * 分销码 id
     */
    private Long codeId;
    //发票抬头信息
    private XhyFormAnswer invoiceHeaderAnswer;
    //发票接收信息
    private XhyFormAnswer invoiceReceiverAnswer;
    /**
     * 支付类型 1-小程序支付，2-支付宝转账，3-对公转账，4-其他  5-微信转账
     */
    private Integer payType;
    /**
     * 订单关联的业务id（项目申报缴费时这里存缴费节点的id）
     */
    private Long bizId;

    public List<PreOrderSignUpUser> getSignUpUsers() {
        if (CollUtil.isNotEmpty(activityUsers)) {
            return activityUsers;
        }
        if (CollUtil.isNotEmpty(examinationUsers)) {
            return examinationUsers;
        }
        if (CollUtil.isNotEmpty(trainingUsers)) {
            return trainingUsers;
        }
        if (CollUtil.isNotEmpty(exhibitionUsers)) {
            return exhibitionUsers;
        }
        return signUpUsers == null ? new ArrayList<>(0) : signUpUsers;
    }

    public List<Long> getApplyIds() {
        return applyIds == null && applyId != null ? Collections.singletonList(applyId) : applyIds;
    }

    public Long getMemberId() {
        return memberId == null ? 0L : memberId;
    }


    public static class MinaPreOrderDtoBuilder {
        private Integer shId;
        private String openId;
        private Long orderSn;
        private Integer orderType;
        private BigDecimal fee;
        private String minaVersion;
        private Integer signType;
        private Integer selfRegister;
        private Long suId;
        private Long requestId;
        private boolean livePay;
        private Long signUserId;
        private Long shareUser;
        private List<MultiFeeDto> multiFees;
        private Long applyId;
        private List<Long> applyIds;
        private String username;
        private String companyName;
        private String companyJob;
        private String note;
        private String invoiceHeader;
        private Integer invoicingTo;
        private String taxNumber;
        private String registerPlace;
        private String companyPhone;
        private String payerPhone;
        private String contactUser;
        private String contactMobile;
        private String bank;
        private String bankAccount;
        private String email;
        private String invoiceNote;
        private String mailAddress;
        private Boolean invoice;
        private Boolean specialTicket;
        private Long userId;
        private Long memberId;
        private Long executorId;
        private List<Long> multiMemberIds;
        private List<PreOrderSignUpUser> signUpUsers;
        private List<PreOrderSignUpUser> activityUsers;
        private List<PreOrderSignUpUser> trainingUsers;
        private List<PreOrderSignUpUser> examinationUsers;
        private List<PreOrderSignUpUser> exhibitionUsers;
        private Long chosenFeeId;
        private List<Long> chosenFeeIds;
        private int codeNum;
        private String payTicket;
        private Boolean offline;
        private Integer requestVersion;
        private Integer memberFeePricingVersion;
        private String memberFeeOptionKey;
        private String memberFeeTermType;
        private Integer payYear;
        private boolean memberFeePricingV2Supported;
        private Integer urgeBranchId;
        private String paymentYear;
        private Integer backPayYear;
        private XhyShipAddress address;
        private Long mcId;
        private Long codeId;
        private XhyFormAnswer invoiceHeaderAnswer;
        private XhyFormAnswer invoiceReceiverAnswer;
        private Integer payType;
        private Long bizId;

        MinaPreOrderDtoBuilder() {
        }

        /**
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder shId(final Integer shId) {
            this.shId = shId;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder openId(final String openId) {
            this.openId = openId;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder orderSn(final Long orderSn) {
            this.orderSn = orderSn;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder orderType(final Integer orderType) {
            this.orderType = orderType;
            return this;
        }

        /**
         * 应支付金额
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder fee(final BigDecimal fee) {
            this.fee = fee;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder minaVersion(final String minaVersion) {
            this.minaVersion = minaVersion;
            return this;
        }

        /**
         * 报名类型 见 SignUpTypeEnum
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder signType(final Integer signType) {
            this.signType = signType;
            return this;
        }

        /**
         * 是否本人报名：1-本人报名，0-多人/代人报名，null-旧客户端兼容
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder selfRegister(final Integer selfRegister) {
            this.selfRegister = selfRegister;
            return this;
        }

        /**
         * 报名事项id
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder suId(final Long suId) {
            this.suId = suId;
            return this;
        }

        /**
         * 报名请求id
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder requestId(final Long requestId) {
            this.requestId = requestId;
            return this;
        }

        /**
         * 现场支付
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder livePay(final boolean livePay) {
            this.livePay = livePay;
            return this;
        }

        /**
         * 报名事项id
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder signUserId(final Long signUserId) {
            this.signUserId = signUserId;
            return this;
        }

        /**
         * 分享人id
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder shareUser(final Long shareUser) {
            this.shareUser = shareUser;
            return this;
        }

        /**
         * 多项缴费明细
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder multiFees(final List<MultiFeeDto> multiFees) {
            this.multiFees = multiFees;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder applyId(final Long applyId) {
            this.applyId = applyId;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder applyIds(final List<Long> applyIds) {
            this.applyIds = applyIds;
            return this;
        }

        /**
         * 捐款人信息
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder username(final String username) {
            this.username = username;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder companyName(final String companyName) {
            this.companyName = companyName;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder companyJob(final String companyJob) {
            this.companyJob = companyJob;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder note(final String note) {
            this.note = note;
            return this;
        }

        /**
         * 发票信息
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder invoiceHeader(final String invoiceHeader) {
            this.invoiceHeader = invoiceHeader;
            return this;
        }

        /**
         * 开票给 1-个人 2-单位
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder invoicingTo(final Integer invoicingTo) {
            this.invoicingTo = invoicingTo;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder taxNumber(final String taxNumber) {
            this.taxNumber = taxNumber;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder registerPlace(final String registerPlace) {
            this.registerPlace = registerPlace;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder companyPhone(final String companyPhone) {
            this.companyPhone = companyPhone;
            return this;
        }

        /**
         * 开票人手机号
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder payerPhone(final String payerPhone) {
            this.payerPhone = payerPhone;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder contactUser(final String contactUser) {
            this.contactUser = contactUser;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder contactMobile(final String contactMobile) {
            this.contactMobile = contactMobile;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder bank(final String bank) {
            this.bank = bank;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder bankAccount(final String bankAccount) {
            this.bankAccount = bankAccount;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder email(final String email) {
            this.email = email;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder invoiceNote(final String invoiceNote) {
            this.invoiceNote = invoiceNote;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder mailAddress(final String mailAddress) {
            this.mailAddress = mailAddress;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder invoice(final Boolean invoice) {
            this.invoice = invoice;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder specialTicket(final Boolean specialTicket) {
            this.specialTicket = specialTicket;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder userId(final Long userId) {
            this.userId = userId;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder memberId(final Long memberId) {
            this.memberId = memberId;
            return this;
        }

        /**
         * 任务ID
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder executorId(final Long executorId) {
            this.executorId = executorId;
            return this;
        }

        /**
         * 批量缴纳会费的memberId
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder multiMemberIds(final List<Long> multiMemberIds) {
            this.multiMemberIds = multiMemberIds;
            return this;
        }

        /**
         * 2.8.2开始使用signUpUsers接收报名人员信息（投影 DTO，避免 order 反向依赖 signup 实体）
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder signUpUsers(final List<PreOrderSignUpUser> signUpUsers) {
            this.signUpUsers = signUpUsers;
            return this;
        }

        /**
         * 2.8.2起下面四个弃用，统一使用signUpUsers接收报名人员信息
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder activityUsers(final List<PreOrderSignUpUser> activityUsers) {
            this.activityUsers = activityUsers;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder trainingUsers(final List<PreOrderSignUpUser> trainingUsers) {
            this.trainingUsers = trainingUsers;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder examinationUsers(final List<PreOrderSignUpUser> examinationUsers) {
            this.examinationUsers = examinationUsers;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder exhibitionUsers(final List<PreOrderSignUpUser> exhibitionUsers) {
            this.exhibitionUsers = exhibitionUsers;
            return this;
        }

        /**
         * 2.8.2起弃用
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder chosenFeeId(final Long chosenFeeId) {
            this.chosenFeeId = chosenFeeId;
            return this;
        }

        /**
         * 2.8.2起弃用
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder chosenFeeIds(final List<Long> chosenFeeIds) {
            this.chosenFeeIds = chosenFeeIds;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder codeNum(final int codeNum) {
            this.codeNum = codeNum;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder payTicket(final String payTicket) {
            this.payTicket = payTicket;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder offline(final Boolean offline) {
            this.offline = offline;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder requestVersion(final Integer requestVersion) {
            this.requestVersion = requestVersion;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder memberFeePricingVersion(final Integer memberFeePricingVersion) {
            this.memberFeePricingVersion = memberFeePricingVersion;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder memberFeeOptionKey(final String memberFeeOptionKey) {
            this.memberFeeOptionKey = memberFeeOptionKey;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder memberFeeTermType(final String memberFeeTermType) {
            this.memberFeeTermType = memberFeeTermType;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder payYear(final Integer payYear) {
            this.payYear = payYear;
            return this;
        }

        /**
         * 会费套餐能力由服务端按请求来源判定，禁止客户端通过请求体指定。
         * @return {@code this}.
         */
        @JsonIgnore
        public MinaPreOrderDto.MinaPreOrderDtoBuilder memberFeePricingV2Supported(final boolean memberFeePricingV2Supported) {
            this.memberFeePricingV2Supported = memberFeePricingV2Supported;
            return this;
        }

        /**
         * 催缴分支机构
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder urgeBranchId(final Integer urgeBranchId) {
            this.urgeBranchId = urgeBranchId;
            return this;
        }

        /**
         * 自然年缴费模式下的缴费年份
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder paymentYear(final String paymentYear) {
            this.paymentYear = paymentYear;
            return this;
        }

        /**
         * 往年会费指定自然年（缴往年，与续费起点无关；非等级变更补差价）
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder backPayYear(final Integer backPayYear) {
            this.backPayYear = backPayYear;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder address(final XhyShipAddress address) {
            this.address = address;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder mcId(final Long mcId) {
            this.mcId = mcId;
            return this;
        }

        /**
         * 分销码 id
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder codeId(final Long codeId) {
            this.codeId = codeId;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder invoiceHeaderAnswer(final XhyFormAnswer invoiceHeaderAnswer) {
            this.invoiceHeaderAnswer = invoiceHeaderAnswer;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder invoiceReceiverAnswer(final XhyFormAnswer invoiceReceiverAnswer) {
            this.invoiceReceiverAnswer = invoiceReceiverAnswer;
            return this;
        }

        /**
         * 支付类型 1-小程序支付，2-支付宝转账，3-对公转账，4-其他  5-微信转账
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder payType(final Integer payType) {
            this.payType = payType;
            return this;
        }

        /**
         * 订单关联的业务id（项目申报缴费时这里存缴费节点的id）
         * @return {@code this}.
         */
        public MinaPreOrderDto.MinaPreOrderDtoBuilder bizId(final Long bizId) {
            this.bizId = bizId;
            return this;
        }

        public MinaPreOrderDto build() {
            return new MinaPreOrderDto(this.shId, this.openId, this.orderSn, this.orderType, this.fee, this.minaVersion, this.signType, this.selfRegister, this.suId, this.requestId, this.livePay, this.signUserId, this.shareUser, this.multiFees, this.applyId, this.applyIds, this.username, this.companyName, this.companyJob, this.note, this.invoiceHeader, this.invoicingTo, this.taxNumber, this.registerPlace, this.companyPhone, this.payerPhone, this.contactUser, this.contactMobile, this.bank, this.bankAccount, this.email, this.invoiceNote, this.mailAddress, this.invoice, this.specialTicket, this.userId, this.memberId, this.executorId, this.multiMemberIds, this.signUpUsers, this.activityUsers, this.trainingUsers, this.examinationUsers, this.exhibitionUsers, this.chosenFeeId, this.chosenFeeIds, this.codeNum, this.payTicket, this.offline, this.requestVersion, this.memberFeePricingVersion, this.memberFeeOptionKey, this.memberFeeTermType, this.payYear, this.memberFeePricingV2Supported, this.urgeBranchId, this.paymentYear, this.backPayYear, this.address, this.mcId, this.codeId, this.invoiceHeaderAnswer, this.invoiceReceiverAnswer, this.payType, this.bizId);
        }

        @Override
        public String toString() {
            return "MinaPreOrderDto.MinaPreOrderDtoBuilder(shId=" + this.shId + ", openId=" + this.openId + ", orderSn=" + this.orderSn + ", orderType=" + this.orderType + ", fee=" + this.fee + ", minaVersion=" + this.minaVersion + ", signType=" + this.signType + ", selfRegister=" + this.selfRegister + ", suId=" + this.suId + ", requestId=" + this.requestId + ", livePay=" + this.livePay + ", signUserId=" + this.signUserId + ", shareUser=" + this.shareUser + ", multiFees=" + this.multiFees + ", applyId=" + this.applyId + ", applyIds=" + this.applyIds + ", username=" + this.username + ", companyName=" + this.companyName + ", companyJob=" + this.companyJob + ", note=" + this.note + ", invoiceHeader=" + this.invoiceHeader + ", invoicingTo=" + this.invoicingTo + ", taxNumber=" + this.taxNumber + ", registerPlace=" + this.registerPlace + ", companyPhone=" + this.companyPhone + ", payerPhone=" + this.payerPhone + ", contactUser=" + this.contactUser + ", contactMobile=" + this.contactMobile + ", bank=" + this.bank + ", bankAccount=" + this.bankAccount + ", email=" + this.email + ", invoiceNote=" + this.invoiceNote + ", mailAddress=" + this.mailAddress + ", invoice=" + this.invoice + ", specialTicket=" + this.specialTicket + ", userId=" + this.userId + ", memberId=" + this.memberId + ", executorId=" + this.executorId + ", multiMemberIds=" + this.multiMemberIds + ", signUpUsers=" + this.signUpUsers + ", activityUsers=" + this.activityUsers + ", trainingUsers=" + this.trainingUsers + ", examinationUsers=" + this.examinationUsers + ", exhibitionUsers=" + this.exhibitionUsers + ", chosenFeeId=" + this.chosenFeeId + ", chosenFeeIds=" + this.chosenFeeIds + ", codeNum=" + this.codeNum + ", payTicket=" + this.payTicket + ", offline=" + this.offline + ", requestVersion=" + this.requestVersion + ", memberFeePricingVersion=" + this.memberFeePricingVersion + ", memberFeeOptionKey=" + this.memberFeeOptionKey + ", memberFeeTermType=" + this.memberFeeTermType + ", payYear=" + this.payYear + ", memberFeePricingV2Supported=" + this.memberFeePricingV2Supported + ", urgeBranchId=" + this.urgeBranchId + ", paymentYear=" + this.paymentYear + ", backPayYear=" + this.backPayYear + ", address=" + this.address + ", mcId=" + this.mcId + ", codeId=" + this.codeId + ", invoiceHeaderAnswer=" + this.invoiceHeaderAnswer + ", invoiceReceiverAnswer=" + this.invoiceReceiverAnswer + ", payType=" + this.payType + ", bizId=" + this.bizId + ")";
        }
    }

    public static MinaPreOrderDto.MinaPreOrderDtoBuilder builder() {
        return new MinaPreOrderDto.MinaPreOrderDtoBuilder();
    }

    public Integer getShId() {
        return this.shId;
    }

    public String getOpenId() {
        return this.openId;
    }

    public Long getOrderSn() {
        return this.orderSn;
    }

    public Integer getOrderType() {
        return this.orderType;
    }

    /**
     * 应支付金额
     */
    public BigDecimal getFee() {
        return this.fee;
    }

    public String getMinaVersion() {
        return this.minaVersion;
    }

    /**
     * 报名类型 见 SignUpTypeEnum
     */
    public Integer getSignType() {
        return this.signType;
    }

    /**
     * 是否本人报名：1-本人报名，0-多人/代人报名，null-旧客户端兼容
     */
    public Integer getSelfRegister() {
        return this.selfRegister;
    }

    /**
     * 报名事项id
     */
    public Long getSuId() {
        return this.suId;
    }

    /**
     * 报名请求id
     */
    public Long getRequestId() {
        return this.requestId;
    }

    /**
     * 现场支付
     */
    public boolean isLivePay() {
        return this.livePay;
    }

    /**
     * 报名事项id
     */
    public Long getSignUserId() {
        return this.signUserId;
    }

    /**
     * 分享人id
     */
    public Long getShareUser() {
        return this.shareUser;
    }

    /**
     * 多项缴费明细
     */
    public List<MultiFeeDto> getMultiFees() {
        return this.multiFees;
    }

    public Long getApplyId() {
        return this.applyId;
    }

    /**
     * 捐款人信息
     */
    public String getUsername() {
        return this.username;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getCompanyJob() {
        return this.companyJob;
    }

    public String getNote() {
        return this.note;
    }

    /**
     * 发票信息
     */
    public String getInvoiceHeader() {
        return this.invoiceHeader;
    }

    /**
     * 开票给 1-个人 2-单位
     */
    public Integer getInvoicingTo() {
        return this.invoicingTo;
    }

    public String getTaxNumber() {
        return this.taxNumber;
    }

    public String getRegisterPlace() {
        return this.registerPlace;
    }

    public String getCompanyPhone() {
        return this.companyPhone;
    }

    /**
     * 开票人手机号
     */
    public String getPayerPhone() {
        return this.payerPhone;
    }

    public String getContactUser() {
        return this.contactUser;
    }

    public String getContactMobile() {
        return this.contactMobile;
    }

    public String getBank() {
        return this.bank;
    }

    public String getBankAccount() {
        return this.bankAccount;
    }

    public String getEmail() {
        return this.email;
    }

    public String getInvoiceNote() {
        return this.invoiceNote;
    }

    public String getMailAddress() {
        return this.mailAddress;
    }

    public Boolean getInvoice() {
        return this.invoice;
    }

    public Boolean getSpecialTicket() {
        return this.specialTicket;
    }

    public Long getUserId() {
        return this.userId;
    }

    /**
     * 任务ID
     */
    public Long getExecutorId() {
        return this.executorId;
    }

    /**
     * 批量缴纳会费的memberId
     */
    public List<Long> getMultiMemberIds() {
        return this.multiMemberIds;
    }

    /**
     * 2.8.2起下面四个弃用，统一使用signUpUsers接收报名人员信息
     */
    public List<PreOrderSignUpUser> getActivityUsers() {
        return this.activityUsers;
    }

    public List<PreOrderSignUpUser> getTrainingUsers() {
        return this.trainingUsers;
    }

    public List<PreOrderSignUpUser> getExaminationUsers() {
        return this.examinationUsers;
    }

    public List<PreOrderSignUpUser> getExhibitionUsers() {
        return this.exhibitionUsers;
    }

    /**
     * 2.8.2起弃用
     */
    public Long getChosenFeeId() {
        return this.chosenFeeId;
    }

    /**
     * 2.8.2起弃用
     */
    public List<Long> getChosenFeeIds() {
        return this.chosenFeeIds;
    }

    public int getCodeNum() {
        return this.codeNum;
    }

    public String getPayTicket() {
        return this.payTicket;
    }

    public Boolean getOffline() {
        return this.offline;
    }

    public Integer getRequestVersion() {
        return this.requestVersion;
    }

    public Integer getMemberFeePricingVersion() {
        return this.memberFeePricingVersion;
    }

    public String getMemberFeeOptionKey() {
        return this.memberFeeOptionKey;
    }

    public String getMemberFeeTermType() {
        return this.memberFeeTermType;
    }

    public Integer getPayYear() {
        return this.payYear;
    }

    /**
     * 会费套餐能力由服务端按请求来源判定，禁止客户端通过请求体指定。
     */
    public boolean isMemberFeePricingV2Supported() {
        return this.memberFeePricingV2Supported;
    }

    /**
     * 催缴分支机构
     */
    public Integer getUrgeBranchId() {
        return this.urgeBranchId;
    }

    /**
     * 自然年缴费模式下的缴费年份
     */
    public String getPaymentYear() {
        return this.paymentYear;
    }

    /**
     * 往年会费指定自然年（缴往年，与续费起点无关；非等级变更补差价）
     */
    public Integer getBackPayYear() {
        return this.backPayYear;
    }

    public XhyShipAddress getAddress() {
        return this.address;
    }

    public Long getMcId() {
        return this.mcId;
    }

    /**
     * 分销码 id
     */
    public Long getCodeId() {
        return this.codeId;
    }

    public XhyFormAnswer getInvoiceHeaderAnswer() {
        return this.invoiceHeaderAnswer;
    }

    public XhyFormAnswer getInvoiceReceiverAnswer() {
        return this.invoiceReceiverAnswer;
    }

    /**
     * 支付类型 1-小程序支付，2-支付宝转账，3-对公转账，4-其他  5-微信转账
     */
    public Integer getPayType() {
        return this.payType;
    }

    /**
     * 订单关联的业务id（项目申报缴费时这里存缴费节点的id）
     */
    public Long getBizId() {
        return this.bizId;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setOpenId(final String openId) {
        this.openId = openId;
    }

    public void setOrderSn(final Long orderSn) {
        this.orderSn = orderSn;
    }

    public void setOrderType(final Integer orderType) {
        this.orderType = orderType;
    }

    /**
     * 应支付金额
     */
    public void setFee(final BigDecimal fee) {
        this.fee = fee;
    }

    public void setMinaVersion(final String minaVersion) {
        this.minaVersion = minaVersion;
    }

    /**
     * 报名类型 见 SignUpTypeEnum
     */
    public void setSignType(final Integer signType) {
        this.signType = signType;
    }

    /**
     * 是否本人报名：1-本人报名，0-多人/代人报名，null-旧客户端兼容
     */
    public void setSelfRegister(final Integer selfRegister) {
        this.selfRegister = selfRegister;
    }

    /**
     * 报名事项id
     */
    public void setSuId(final Long suId) {
        this.suId = suId;
    }

    /**
     * 报名请求id
     */
    public void setRequestId(final Long requestId) {
        this.requestId = requestId;
    }

    /**
     * 现场支付
     */
    public void setLivePay(final boolean livePay) {
        this.livePay = livePay;
    }

    /**
     * 报名事项id
     */
    public void setSignUserId(final Long signUserId) {
        this.signUserId = signUserId;
    }

    /**
     * 分享人id
     */
    public void setShareUser(final Long shareUser) {
        this.shareUser = shareUser;
    }

    /**
     * 多项缴费明细
     */
    public void setMultiFees(final List<MultiFeeDto> multiFees) {
        this.multiFees = multiFees;
    }

    public void setApplyId(final Long applyId) {
        this.applyId = applyId;
    }

    public void setApplyIds(final List<Long> applyIds) {
        this.applyIds = applyIds;
    }

    /**
     * 捐款人信息
     */
    public void setUsername(final String username) {
        this.username = username;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setCompanyJob(final String companyJob) {
        this.companyJob = companyJob;
    }

    public void setNote(final String note) {
        this.note = note;
    }

    /**
     * 发票信息
     */
    public void setInvoiceHeader(final String invoiceHeader) {
        this.invoiceHeader = invoiceHeader;
    }

    /**
     * 开票给 1-个人 2-单位
     */
    public void setInvoicingTo(final Integer invoicingTo) {
        this.invoicingTo = invoicingTo;
    }

    public void setTaxNumber(final String taxNumber) {
        this.taxNumber = taxNumber;
    }

    public void setRegisterPlace(final String registerPlace) {
        this.registerPlace = registerPlace;
    }

    public void setCompanyPhone(final String companyPhone) {
        this.companyPhone = companyPhone;
    }

    /**
     * 开票人手机号
     */
    public void setPayerPhone(final String payerPhone) {
        this.payerPhone = payerPhone;
    }

    public void setContactUser(final String contactUser) {
        this.contactUser = contactUser;
    }

    public void setContactMobile(final String contactMobile) {
        this.contactMobile = contactMobile;
    }

    public void setBank(final String bank) {
        this.bank = bank;
    }

    public void setBankAccount(final String bankAccount) {
        this.bankAccount = bankAccount;
    }

    public void setEmail(final String email) {
        this.email = email;
    }

    public void setInvoiceNote(final String invoiceNote) {
        this.invoiceNote = invoiceNote;
    }

    public void setMailAddress(final String mailAddress) {
        this.mailAddress = mailAddress;
    }

    public void setInvoice(final Boolean invoice) {
        this.invoice = invoice;
    }

    public void setSpecialTicket(final Boolean specialTicket) {
        this.specialTicket = specialTicket;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    /**
     * 任务ID
     */
    public void setExecutorId(final Long executorId) {
        this.executorId = executorId;
    }

    /**
     * 批量缴纳会费的memberId
     */
    public void setMultiMemberIds(final List<Long> multiMemberIds) {
        this.multiMemberIds = multiMemberIds;
    }

    /**
     * 2.8.2开始使用signUpUsers接收报名人员信息（投影 DTO，避免 order 反向依赖 signup 实体）
     */
    public void setSignUpUsers(final List<PreOrderSignUpUser> signUpUsers) {
        this.signUpUsers = signUpUsers;
    }

    /**
     * 2.8.2起下面四个弃用，统一使用signUpUsers接收报名人员信息
     */
    public void setActivityUsers(final List<PreOrderSignUpUser> activityUsers) {
        this.activityUsers = activityUsers;
    }

    public void setTrainingUsers(final List<PreOrderSignUpUser> trainingUsers) {
        this.trainingUsers = trainingUsers;
    }

    public void setExaminationUsers(final List<PreOrderSignUpUser> examinationUsers) {
        this.examinationUsers = examinationUsers;
    }

    public void setExhibitionUsers(final List<PreOrderSignUpUser> exhibitionUsers) {
        this.exhibitionUsers = exhibitionUsers;
    }

    /**
     * 2.8.2起弃用
     */
    public void setChosenFeeId(final Long chosenFeeId) {
        this.chosenFeeId = chosenFeeId;
    }

    /**
     * 2.8.2起弃用
     */
    public void setChosenFeeIds(final List<Long> chosenFeeIds) {
        this.chosenFeeIds = chosenFeeIds;
    }

    public void setCodeNum(final int codeNum) {
        this.codeNum = codeNum;
    }

    public void setPayTicket(final String payTicket) {
        this.payTicket = payTicket;
    }

    public void setOffline(final Boolean offline) {
        this.offline = offline;
    }

    public void setRequestVersion(final Integer requestVersion) {
        this.requestVersion = requestVersion;
    }

    public void setMemberFeePricingVersion(final Integer memberFeePricingVersion) {
        this.memberFeePricingVersion = memberFeePricingVersion;
    }

    public void setMemberFeeOptionKey(final String memberFeeOptionKey) {
        this.memberFeeOptionKey = memberFeeOptionKey;
    }

    public void setMemberFeeTermType(final String memberFeeTermType) {
        this.memberFeeTermType = memberFeeTermType;
    }

    public void setPayYear(final Integer payYear) {
        this.payYear = payYear;
    }

    /**
     * 会费套餐能力由服务端按请求来源判定，禁止客户端通过请求体指定。
     */
    @JsonIgnore
    public void setMemberFeePricingV2Supported(final boolean memberFeePricingV2Supported) {
        this.memberFeePricingV2Supported = memberFeePricingV2Supported;
    }

    /**
     * 催缴分支机构
     */
    public void setUrgeBranchId(final Integer urgeBranchId) {
        this.urgeBranchId = urgeBranchId;
    }

    /**
     * 自然年缴费模式下的缴费年份
     */
    public void setPaymentYear(final String paymentYear) {
        this.paymentYear = paymentYear;
    }

    /**
     * 往年会费指定自然年（缴往年，与续费起点无关；非等级变更补差价）
     */
    public void setBackPayYear(final Integer backPayYear) {
        this.backPayYear = backPayYear;
    }

    public void setAddress(final XhyShipAddress address) {
        this.address = address;
    }

    public void setMcId(final Long mcId) {
        this.mcId = mcId;
    }

    /**
     * 分销码 id
     */
    public void setCodeId(final Long codeId) {
        this.codeId = codeId;
    }

    public void setInvoiceHeaderAnswer(final XhyFormAnswer invoiceHeaderAnswer) {
        this.invoiceHeaderAnswer = invoiceHeaderAnswer;
    }

    public void setInvoiceReceiverAnswer(final XhyFormAnswer invoiceReceiverAnswer) {
        this.invoiceReceiverAnswer = invoiceReceiverAnswer;
    }

    /**
     * 支付类型 1-小程序支付，2-支付宝转账，3-对公转账，4-其他  5-微信转账
     */
    public void setPayType(final Integer payType) {
        this.payType = payType;
    }

    /**
     * 订单关联的业务id（项目申报缴费时这里存缴费节点的id）
     */
    public void setBizId(final Long bizId) {
        this.bizId = bizId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MinaPreOrderDto)) return false;
        final MinaPreOrderDto other = (MinaPreOrderDto) o;
        if (!other.canEqual((Object) this)) return false;
        if (this.isLivePay() != other.isLivePay()) return false;
        if (this.getCodeNum() != other.getCodeNum()) return false;
        if (this.isMemberFeePricingV2Supported() != other.isMemberFeePricingV2Supported()) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$orderSn = this.getOrderSn();
        final Object other$orderSn = other.getOrderSn();
        if (this$orderSn == null ? other$orderSn != null : !this$orderSn.equals(other$orderSn)) return false;
        final Object this$orderType = this.getOrderType();
        final Object other$orderType = other.getOrderType();
        if (this$orderType == null ? other$orderType != null : !this$orderType.equals(other$orderType)) return false;
        final Object this$signType = this.getSignType();
        final Object other$signType = other.getSignType();
        if (this$signType == null ? other$signType != null : !this$signType.equals(other$signType)) return false;
        final Object this$selfRegister = this.getSelfRegister();
        final Object other$selfRegister = other.getSelfRegister();
        if (this$selfRegister == null ? other$selfRegister != null : !this$selfRegister.equals(other$selfRegister)) return false;
        final Object this$suId = this.getSuId();
        final Object other$suId = other.getSuId();
        if (this$suId == null ? other$suId != null : !this$suId.equals(other$suId)) return false;
        final Object this$requestId = this.getRequestId();
        final Object other$requestId = other.getRequestId();
        if (this$requestId == null ? other$requestId != null : !this$requestId.equals(other$requestId)) return false;
        final Object this$signUserId = this.getSignUserId();
        final Object other$signUserId = other.getSignUserId();
        if (this$signUserId == null ? other$signUserId != null : !this$signUserId.equals(other$signUserId)) return false;
        final Object this$shareUser = this.getShareUser();
        final Object other$shareUser = other.getShareUser();
        if (this$shareUser == null ? other$shareUser != null : !this$shareUser.equals(other$shareUser)) return false;
        final Object this$applyId = this.getApplyId();
        final Object other$applyId = other.getApplyId();
        if (this$applyId == null ? other$applyId != null : !this$applyId.equals(other$applyId)) return false;
        final Object this$invoicingTo = this.getInvoicingTo();
        final Object other$invoicingTo = other.getInvoicingTo();
        if (this$invoicingTo == null ? other$invoicingTo != null : !this$invoicingTo.equals(other$invoicingTo)) return false;
        final Object this$invoice = this.getInvoice();
        final Object other$invoice = other.getInvoice();
        if (this$invoice == null ? other$invoice != null : !this$invoice.equals(other$invoice)) return false;
        final Object this$specialTicket = this.getSpecialTicket();
        final Object other$specialTicket = other.getSpecialTicket();
        if (this$specialTicket == null ? other$specialTicket != null : !this$specialTicket.equals(other$specialTicket)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$executorId = this.getExecutorId();
        final Object other$executorId = other.getExecutorId();
        if (this$executorId == null ? other$executorId != null : !this$executorId.equals(other$executorId)) return false;
        final Object this$chosenFeeId = this.getChosenFeeId();
        final Object other$chosenFeeId = other.getChosenFeeId();
        if (this$chosenFeeId == null ? other$chosenFeeId != null : !this$chosenFeeId.equals(other$chosenFeeId)) return false;
        final Object this$offline = this.getOffline();
        final Object other$offline = other.getOffline();
        if (this$offline == null ? other$offline != null : !this$offline.equals(other$offline)) return false;
        final Object this$requestVersion = this.getRequestVersion();
        final Object other$requestVersion = other.getRequestVersion();
        if (this$requestVersion == null ? other$requestVersion != null : !this$requestVersion.equals(other$requestVersion)) return false;
        final Object this$memberFeePricingVersion = this.getMemberFeePricingVersion();
        final Object other$memberFeePricingVersion = other.getMemberFeePricingVersion();
        if (this$memberFeePricingVersion == null ? other$memberFeePricingVersion != null : !this$memberFeePricingVersion.equals(other$memberFeePricingVersion)) return false;
        final Object this$payYear = this.getPayYear();
        final Object other$payYear = other.getPayYear();
        if (this$payYear == null ? other$payYear != null : !this$payYear.equals(other$payYear)) return false;
        final Object this$urgeBranchId = this.getUrgeBranchId();
        final Object other$urgeBranchId = other.getUrgeBranchId();
        if (this$urgeBranchId == null ? other$urgeBranchId != null : !this$urgeBranchId.equals(other$urgeBranchId)) return false;
        final Object this$backPayYear = this.getBackPayYear();
        final Object other$backPayYear = other.getBackPayYear();
        if (this$backPayYear == null ? other$backPayYear != null : !this$backPayYear.equals(other$backPayYear)) return false;
        final Object this$mcId = this.getMcId();
        final Object other$mcId = other.getMcId();
        if (this$mcId == null ? other$mcId != null : !this$mcId.equals(other$mcId)) return false;
        final Object this$codeId = this.getCodeId();
        final Object other$codeId = other.getCodeId();
        if (this$codeId == null ? other$codeId != null : !this$codeId.equals(other$codeId)) return false;
        final Object this$payType = this.getPayType();
        final Object other$payType = other.getPayType();
        if (this$payType == null ? other$payType != null : !this$payType.equals(other$payType)) return false;
        final Object this$bizId = this.getBizId();
        final Object other$bizId = other.getBizId();
        if (this$bizId == null ? other$bizId != null : !this$bizId.equals(other$bizId)) return false;
        final Object this$openId = this.getOpenId();
        final Object other$openId = other.getOpenId();
        if (this$openId == null ? other$openId != null : !this$openId.equals(other$openId)) return false;
        final Object this$fee = this.getFee();
        final Object other$fee = other.getFee();
        if (this$fee == null ? other$fee != null : !this$fee.equals(other$fee)) return false;
        final Object this$minaVersion = this.getMinaVersion();
        final Object other$minaVersion = other.getMinaVersion();
        if (this$minaVersion == null ? other$minaVersion != null : !this$minaVersion.equals(other$minaVersion)) return false;
        final Object this$multiFees = this.getMultiFees();
        final Object other$multiFees = other.getMultiFees();
        if (this$multiFees == null ? other$multiFees != null : !this$multiFees.equals(other$multiFees)) return false;
        final Object this$applyIds = this.getApplyIds();
        final Object other$applyIds = other.getApplyIds();
        if (this$applyIds == null ? other$applyIds != null : !this$applyIds.equals(other$applyIds)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$companyJob = this.getCompanyJob();
        final Object other$companyJob = other.getCompanyJob();
        if (this$companyJob == null ? other$companyJob != null : !this$companyJob.equals(other$companyJob)) return false;
        final Object this$note = this.getNote();
        final Object other$note = other.getNote();
        if (this$note == null ? other$note != null : !this$note.equals(other$note)) return false;
        final Object this$invoiceHeader = this.getInvoiceHeader();
        final Object other$invoiceHeader = other.getInvoiceHeader();
        if (this$invoiceHeader == null ? other$invoiceHeader != null : !this$invoiceHeader.equals(other$invoiceHeader)) return false;
        final Object this$taxNumber = this.getTaxNumber();
        final Object other$taxNumber = other.getTaxNumber();
        if (this$taxNumber == null ? other$taxNumber != null : !this$taxNumber.equals(other$taxNumber)) return false;
        final Object this$registerPlace = this.getRegisterPlace();
        final Object other$registerPlace = other.getRegisterPlace();
        if (this$registerPlace == null ? other$registerPlace != null : !this$registerPlace.equals(other$registerPlace)) return false;
        final Object this$companyPhone = this.getCompanyPhone();
        final Object other$companyPhone = other.getCompanyPhone();
        if (this$companyPhone == null ? other$companyPhone != null : !this$companyPhone.equals(other$companyPhone)) return false;
        final Object this$payerPhone = this.getPayerPhone();
        final Object other$payerPhone = other.getPayerPhone();
        if (this$payerPhone == null ? other$payerPhone != null : !this$payerPhone.equals(other$payerPhone)) return false;
        final Object this$contactUser = this.getContactUser();
        final Object other$contactUser = other.getContactUser();
        if (this$contactUser == null ? other$contactUser != null : !this$contactUser.equals(other$contactUser)) return false;
        final Object this$contactMobile = this.getContactMobile();
        final Object other$contactMobile = other.getContactMobile();
        if (this$contactMobile == null ? other$contactMobile != null : !this$contactMobile.equals(other$contactMobile)) return false;
        final Object this$bank = this.getBank();
        final Object other$bank = other.getBank();
        if (this$bank == null ? other$bank != null : !this$bank.equals(other$bank)) return false;
        final Object this$bankAccount = this.getBankAccount();
        final Object other$bankAccount = other.getBankAccount();
        if (this$bankAccount == null ? other$bankAccount != null : !this$bankAccount.equals(other$bankAccount)) return false;
        final Object this$email = this.getEmail();
        final Object other$email = other.getEmail();
        if (this$email == null ? other$email != null : !this$email.equals(other$email)) return false;
        final Object this$invoiceNote = this.getInvoiceNote();
        final Object other$invoiceNote = other.getInvoiceNote();
        if (this$invoiceNote == null ? other$invoiceNote != null : !this$invoiceNote.equals(other$invoiceNote)) return false;
        final Object this$mailAddress = this.getMailAddress();
        final Object other$mailAddress = other.getMailAddress();
        if (this$mailAddress == null ? other$mailAddress != null : !this$mailAddress.equals(other$mailAddress)) return false;
        final Object this$multiMemberIds = this.getMultiMemberIds();
        final Object other$multiMemberIds = other.getMultiMemberIds();
        if (this$multiMemberIds == null ? other$multiMemberIds != null : !this$multiMemberIds.equals(other$multiMemberIds)) return false;
        final Object this$signUpUsers = this.getSignUpUsers();
        final Object other$signUpUsers = other.getSignUpUsers();
        if (this$signUpUsers == null ? other$signUpUsers != null : !this$signUpUsers.equals(other$signUpUsers)) return false;
        final Object this$activityUsers = this.getActivityUsers();
        final Object other$activityUsers = other.getActivityUsers();
        if (this$activityUsers == null ? other$activityUsers != null : !this$activityUsers.equals(other$activityUsers)) return false;
        final Object this$trainingUsers = this.getTrainingUsers();
        final Object other$trainingUsers = other.getTrainingUsers();
        if (this$trainingUsers == null ? other$trainingUsers != null : !this$trainingUsers.equals(other$trainingUsers)) return false;
        final Object this$examinationUsers = this.getExaminationUsers();
        final Object other$examinationUsers = other.getExaminationUsers();
        if (this$examinationUsers == null ? other$examinationUsers != null : !this$examinationUsers.equals(other$examinationUsers)) return false;
        final Object this$exhibitionUsers = this.getExhibitionUsers();
        final Object other$exhibitionUsers = other.getExhibitionUsers();
        if (this$exhibitionUsers == null ? other$exhibitionUsers != null : !this$exhibitionUsers.equals(other$exhibitionUsers)) return false;
        final Object this$chosenFeeIds = this.getChosenFeeIds();
        final Object other$chosenFeeIds = other.getChosenFeeIds();
        if (this$chosenFeeIds == null ? other$chosenFeeIds != null : !this$chosenFeeIds.equals(other$chosenFeeIds)) return false;
        final Object this$payTicket = this.getPayTicket();
        final Object other$payTicket = other.getPayTicket();
        if (this$payTicket == null ? other$payTicket != null : !this$payTicket.equals(other$payTicket)) return false;
        final Object this$memberFeeOptionKey = this.getMemberFeeOptionKey();
        final Object other$memberFeeOptionKey = other.getMemberFeeOptionKey();
        if (this$memberFeeOptionKey == null ? other$memberFeeOptionKey != null : !this$memberFeeOptionKey.equals(other$memberFeeOptionKey)) return false;
        final Object this$memberFeeTermType = this.getMemberFeeTermType();
        final Object other$memberFeeTermType = other.getMemberFeeTermType();
        if (this$memberFeeTermType == null ? other$memberFeeTermType != null : !this$memberFeeTermType.equals(other$memberFeeTermType)) return false;
        final Object this$paymentYear = this.getPaymentYear();
        final Object other$paymentYear = other.getPaymentYear();
        if (this$paymentYear == null ? other$paymentYear != null : !this$paymentYear.equals(other$paymentYear)) return false;
        final Object this$address = this.getAddress();
        final Object other$address = other.getAddress();
        if (this$address == null ? other$address != null : !this$address.equals(other$address)) return false;
        final Object this$invoiceHeaderAnswer = this.getInvoiceHeaderAnswer();
        final Object other$invoiceHeaderAnswer = other.getInvoiceHeaderAnswer();
        if (this$invoiceHeaderAnswer == null ? other$invoiceHeaderAnswer != null : !this$invoiceHeaderAnswer.equals(other$invoiceHeaderAnswer)) return false;
        final Object this$invoiceReceiverAnswer = this.getInvoiceReceiverAnswer();
        final Object other$invoiceReceiverAnswer = other.getInvoiceReceiverAnswer();
        if (this$invoiceReceiverAnswer == null ? other$invoiceReceiverAnswer != null : !this$invoiceReceiverAnswer.equals(other$invoiceReceiverAnswer)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MinaPreOrderDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        result = result * PRIME + (this.isLivePay() ? 79 : 97);
        result = result * PRIME + this.getCodeNum();
        result = result * PRIME + (this.isMemberFeePricingV2Supported() ? 79 : 97);
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $orderSn = this.getOrderSn();
        result = result * PRIME + ($orderSn == null ? 43 : $orderSn.hashCode());
        final Object $orderType = this.getOrderType();
        result = result * PRIME + ($orderType == null ? 43 : $orderType.hashCode());
        final Object $signType = this.getSignType();
        result = result * PRIME + ($signType == null ? 43 : $signType.hashCode());
        final Object $selfRegister = this.getSelfRegister();
        result = result * PRIME + ($selfRegister == null ? 43 : $selfRegister.hashCode());
        final Object $suId = this.getSuId();
        result = result * PRIME + ($suId == null ? 43 : $suId.hashCode());
        final Object $requestId = this.getRequestId();
        result = result * PRIME + ($requestId == null ? 43 : $requestId.hashCode());
        final Object $signUserId = this.getSignUserId();
        result = result * PRIME + ($signUserId == null ? 43 : $signUserId.hashCode());
        final Object $shareUser = this.getShareUser();
        result = result * PRIME + ($shareUser == null ? 43 : $shareUser.hashCode());
        final Object $applyId = this.getApplyId();
        result = result * PRIME + ($applyId == null ? 43 : $applyId.hashCode());
        final Object $invoicingTo = this.getInvoicingTo();
        result = result * PRIME + ($invoicingTo == null ? 43 : $invoicingTo.hashCode());
        final Object $invoice = this.getInvoice();
        result = result * PRIME + ($invoice == null ? 43 : $invoice.hashCode());
        final Object $specialTicket = this.getSpecialTicket();
        result = result * PRIME + ($specialTicket == null ? 43 : $specialTicket.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $executorId = this.getExecutorId();
        result = result * PRIME + ($executorId == null ? 43 : $executorId.hashCode());
        final Object $chosenFeeId = this.getChosenFeeId();
        result = result * PRIME + ($chosenFeeId == null ? 43 : $chosenFeeId.hashCode());
        final Object $offline = this.getOffline();
        result = result * PRIME + ($offline == null ? 43 : $offline.hashCode());
        final Object $requestVersion = this.getRequestVersion();
        result = result * PRIME + ($requestVersion == null ? 43 : $requestVersion.hashCode());
        final Object $memberFeePricingVersion = this.getMemberFeePricingVersion();
        result = result * PRIME + ($memberFeePricingVersion == null ? 43 : $memberFeePricingVersion.hashCode());
        final Object $payYear = this.getPayYear();
        result = result * PRIME + ($payYear == null ? 43 : $payYear.hashCode());
        final Object $urgeBranchId = this.getUrgeBranchId();
        result = result * PRIME + ($urgeBranchId == null ? 43 : $urgeBranchId.hashCode());
        final Object $backPayYear = this.getBackPayYear();
        result = result * PRIME + ($backPayYear == null ? 43 : $backPayYear.hashCode());
        final Object $mcId = this.getMcId();
        result = result * PRIME + ($mcId == null ? 43 : $mcId.hashCode());
        final Object $codeId = this.getCodeId();
        result = result * PRIME + ($codeId == null ? 43 : $codeId.hashCode());
        final Object $payType = this.getPayType();
        result = result * PRIME + ($payType == null ? 43 : $payType.hashCode());
        final Object $bizId = this.getBizId();
        result = result * PRIME + ($bizId == null ? 43 : $bizId.hashCode());
        final Object $openId = this.getOpenId();
        result = result * PRIME + ($openId == null ? 43 : $openId.hashCode());
        final Object $fee = this.getFee();
        result = result * PRIME + ($fee == null ? 43 : $fee.hashCode());
        final Object $minaVersion = this.getMinaVersion();
        result = result * PRIME + ($minaVersion == null ? 43 : $minaVersion.hashCode());
        final Object $multiFees = this.getMultiFees();
        result = result * PRIME + ($multiFees == null ? 43 : $multiFees.hashCode());
        final Object $applyIds = this.getApplyIds();
        result = result * PRIME + ($applyIds == null ? 43 : $applyIds.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $companyJob = this.getCompanyJob();
        result = result * PRIME + ($companyJob == null ? 43 : $companyJob.hashCode());
        final Object $note = this.getNote();
        result = result * PRIME + ($note == null ? 43 : $note.hashCode());
        final Object $invoiceHeader = this.getInvoiceHeader();
        result = result * PRIME + ($invoiceHeader == null ? 43 : $invoiceHeader.hashCode());
        final Object $taxNumber = this.getTaxNumber();
        result = result * PRIME + ($taxNumber == null ? 43 : $taxNumber.hashCode());
        final Object $registerPlace = this.getRegisterPlace();
        result = result * PRIME + ($registerPlace == null ? 43 : $registerPlace.hashCode());
        final Object $companyPhone = this.getCompanyPhone();
        result = result * PRIME + ($companyPhone == null ? 43 : $companyPhone.hashCode());
        final Object $payerPhone = this.getPayerPhone();
        result = result * PRIME + ($payerPhone == null ? 43 : $payerPhone.hashCode());
        final Object $contactUser = this.getContactUser();
        result = result * PRIME + ($contactUser == null ? 43 : $contactUser.hashCode());
        final Object $contactMobile = this.getContactMobile();
        result = result * PRIME + ($contactMobile == null ? 43 : $contactMobile.hashCode());
        final Object $bank = this.getBank();
        result = result * PRIME + ($bank == null ? 43 : $bank.hashCode());
        final Object $bankAccount = this.getBankAccount();
        result = result * PRIME + ($bankAccount == null ? 43 : $bankAccount.hashCode());
        final Object $email = this.getEmail();
        result = result * PRIME + ($email == null ? 43 : $email.hashCode());
        final Object $invoiceNote = this.getInvoiceNote();
        result = result * PRIME + ($invoiceNote == null ? 43 : $invoiceNote.hashCode());
        final Object $mailAddress = this.getMailAddress();
        result = result * PRIME + ($mailAddress == null ? 43 : $mailAddress.hashCode());
        final Object $multiMemberIds = this.getMultiMemberIds();
        result = result * PRIME + ($multiMemberIds == null ? 43 : $multiMemberIds.hashCode());
        final Object $signUpUsers = this.getSignUpUsers();
        result = result * PRIME + ($signUpUsers == null ? 43 : $signUpUsers.hashCode());
        final Object $activityUsers = this.getActivityUsers();
        result = result * PRIME + ($activityUsers == null ? 43 : $activityUsers.hashCode());
        final Object $trainingUsers = this.getTrainingUsers();
        result = result * PRIME + ($trainingUsers == null ? 43 : $trainingUsers.hashCode());
        final Object $examinationUsers = this.getExaminationUsers();
        result = result * PRIME + ($examinationUsers == null ? 43 : $examinationUsers.hashCode());
        final Object $exhibitionUsers = this.getExhibitionUsers();
        result = result * PRIME + ($exhibitionUsers == null ? 43 : $exhibitionUsers.hashCode());
        final Object $chosenFeeIds = this.getChosenFeeIds();
        result = result * PRIME + ($chosenFeeIds == null ? 43 : $chosenFeeIds.hashCode());
        final Object $payTicket = this.getPayTicket();
        result = result * PRIME + ($payTicket == null ? 43 : $payTicket.hashCode());
        final Object $memberFeeOptionKey = this.getMemberFeeOptionKey();
        result = result * PRIME + ($memberFeeOptionKey == null ? 43 : $memberFeeOptionKey.hashCode());
        final Object $memberFeeTermType = this.getMemberFeeTermType();
        result = result * PRIME + ($memberFeeTermType == null ? 43 : $memberFeeTermType.hashCode());
        final Object $paymentYear = this.getPaymentYear();
        result = result * PRIME + ($paymentYear == null ? 43 : $paymentYear.hashCode());
        final Object $address = this.getAddress();
        result = result * PRIME + ($address == null ? 43 : $address.hashCode());
        final Object $invoiceHeaderAnswer = this.getInvoiceHeaderAnswer();
        result = result * PRIME + ($invoiceHeaderAnswer == null ? 43 : $invoiceHeaderAnswer.hashCode());
        final Object $invoiceReceiverAnswer = this.getInvoiceReceiverAnswer();
        result = result * PRIME + ($invoiceReceiverAnswer == null ? 43 : $invoiceReceiverAnswer.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MinaPreOrderDto(shId=" + this.getShId() + ", openId=" + this.getOpenId() + ", orderSn=" + this.getOrderSn() + ", orderType=" + this.getOrderType() + ", fee=" + this.getFee() + ", minaVersion=" + this.getMinaVersion() + ", signType=" + this.getSignType() + ", selfRegister=" + this.getSelfRegister() + ", suId=" + this.getSuId() + ", requestId=" + this.getRequestId() + ", livePay=" + this.isLivePay() + ", signUserId=" + this.getSignUserId() + ", shareUser=" + this.getShareUser() + ", multiFees=" + this.getMultiFees() + ", applyId=" + this.getApplyId() + ", applyIds=" + this.getApplyIds() + ", username=" + this.getUsername() + ", companyName=" + this.getCompanyName() + ", companyJob=" + this.getCompanyJob() + ", note=" + this.getNote() + ", invoiceHeader=" + this.getInvoiceHeader() + ", invoicingTo=" + this.getInvoicingTo() + ", taxNumber=" + this.getTaxNumber() + ", registerPlace=" + this.getRegisterPlace() + ", companyPhone=" + this.getCompanyPhone() + ", payerPhone=" + this.getPayerPhone() + ", contactUser=" + this.getContactUser() + ", contactMobile=" + this.getContactMobile() + ", bank=" + this.getBank() + ", bankAccount=" + this.getBankAccount() + ", email=" + this.getEmail() + ", invoiceNote=" + this.getInvoiceNote() + ", mailAddress=" + this.getMailAddress() + ", invoice=" + this.getInvoice() + ", specialTicket=" + this.getSpecialTicket() + ", userId=" + this.getUserId() + ", memberId=" + this.getMemberId() + ", executorId=" + this.getExecutorId() + ", multiMemberIds=" + this.getMultiMemberIds() + ", signUpUsers=" + this.getSignUpUsers() + ", activityUsers=" + this.getActivityUsers() + ", trainingUsers=" + this.getTrainingUsers() + ", examinationUsers=" + this.getExaminationUsers() + ", exhibitionUsers=" + this.getExhibitionUsers() + ", chosenFeeId=" + this.getChosenFeeId() + ", chosenFeeIds=" + this.getChosenFeeIds() + ", codeNum=" + this.getCodeNum() + ", payTicket=" + this.getPayTicket() + ", offline=" + this.getOffline() + ", requestVersion=" + this.getRequestVersion() + ", memberFeePricingVersion=" + this.getMemberFeePricingVersion() + ", memberFeeOptionKey=" + this.getMemberFeeOptionKey() + ", memberFeeTermType=" + this.getMemberFeeTermType() + ", payYear=" + this.getPayYear() + ", memberFeePricingV2Supported=" + this.isMemberFeePricingV2Supported() + ", urgeBranchId=" + this.getUrgeBranchId() + ", paymentYear=" + this.getPaymentYear() + ", backPayYear=" + this.getBackPayYear() + ", address=" + this.getAddress() + ", mcId=" + this.getMcId() + ", codeId=" + this.getCodeId() + ", invoiceHeaderAnswer=" + this.getInvoiceHeaderAnswer() + ", invoiceReceiverAnswer=" + this.getInvoiceReceiverAnswer() + ", payType=" + this.getPayType() + ", bizId=" + this.getBizId() + ")";
    }

    public MinaPreOrderDto(final Integer shId, final String openId, final Long orderSn, final Integer orderType, final BigDecimal fee, final String minaVersion, final Integer signType, final Integer selfRegister, final Long suId, final Long requestId, final boolean livePay, final Long signUserId, final Long shareUser, final List<MultiFeeDto> multiFees, final Long applyId, final List<Long> applyIds, final String username, final String companyName, final String companyJob, final String note, final String invoiceHeader, final Integer invoicingTo, final String taxNumber, final String registerPlace, final String companyPhone, final String payerPhone, final String contactUser, final String contactMobile, final String bank, final String bankAccount, final String email, final String invoiceNote, final String mailAddress, final Boolean invoice, final Boolean specialTicket, final Long userId, final Long memberId, final Long executorId, final List<Long> multiMemberIds, final List<PreOrderSignUpUser> signUpUsers, final List<PreOrderSignUpUser> activityUsers, final List<PreOrderSignUpUser> trainingUsers, final List<PreOrderSignUpUser> examinationUsers, final List<PreOrderSignUpUser> exhibitionUsers, final Long chosenFeeId, final List<Long> chosenFeeIds, final int codeNum, final String payTicket, final Boolean offline, final Integer requestVersion, final Integer memberFeePricingVersion, final String memberFeeOptionKey, final String memberFeeTermType, final Integer payYear, final boolean memberFeePricingV2Supported, final Integer urgeBranchId, final String paymentYear, final Integer backPayYear, final XhyShipAddress address, final Long mcId, final Long codeId, final XhyFormAnswer invoiceHeaderAnswer, final XhyFormAnswer invoiceReceiverAnswer, final Integer payType, final Long bizId) {
        this.shId = shId;
        this.openId = openId;
        this.orderSn = orderSn;
        this.orderType = orderType;
        this.fee = fee;
        this.minaVersion = minaVersion;
        this.signType = signType;
        this.selfRegister = selfRegister;
        this.suId = suId;
        this.requestId = requestId;
        this.livePay = livePay;
        this.signUserId = signUserId;
        this.shareUser = shareUser;
        this.multiFees = multiFees;
        this.applyId = applyId;
        this.applyIds = applyIds;
        this.username = username;
        this.companyName = companyName;
        this.companyJob = companyJob;
        this.note = note;
        this.invoiceHeader = invoiceHeader;
        this.invoicingTo = invoicingTo;
        this.taxNumber = taxNumber;
        this.registerPlace = registerPlace;
        this.companyPhone = companyPhone;
        this.payerPhone = payerPhone;
        this.contactUser = contactUser;
        this.contactMobile = contactMobile;
        this.bank = bank;
        this.bankAccount = bankAccount;
        this.email = email;
        this.invoiceNote = invoiceNote;
        this.mailAddress = mailAddress;
        this.invoice = invoice;
        this.specialTicket = specialTicket;
        this.userId = userId;
        this.memberId = memberId;
        this.executorId = executorId;
        this.multiMemberIds = multiMemberIds;
        this.signUpUsers = signUpUsers;
        this.activityUsers = activityUsers;
        this.trainingUsers = trainingUsers;
        this.examinationUsers = examinationUsers;
        this.exhibitionUsers = exhibitionUsers;
        this.chosenFeeId = chosenFeeId;
        this.chosenFeeIds = chosenFeeIds;
        this.codeNum = codeNum;
        this.payTicket = payTicket;
        this.offline = offline;
        this.requestVersion = requestVersion;
        this.memberFeePricingVersion = memberFeePricingVersion;
        this.memberFeeOptionKey = memberFeeOptionKey;
        this.memberFeeTermType = memberFeeTermType;
        this.payYear = payYear;
        this.memberFeePricingV2Supported = memberFeePricingV2Supported;
        this.urgeBranchId = urgeBranchId;
        this.paymentYear = paymentYear;
        this.backPayYear = backPayYear;
        this.address = address;
        this.mcId = mcId;
        this.codeId = codeId;
        this.invoiceHeaderAnswer = invoiceHeaderAnswer;
        this.invoiceReceiverAnswer = invoiceReceiverAnswer;
        this.payType = payType;
        this.bizId = bizId;
    }

    public MinaPreOrderDto() {
    }
}
