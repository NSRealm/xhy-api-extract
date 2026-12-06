package com.shy.db.bo;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.shy.common.dto.TenantShIdBody;
import org.apache.commons.lang3.StringUtils;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * @author lxl
 * @Description 订单搜索
 * @createTime 2025年12月11日 11:34:00
 */
public class OrderSearchBo implements TenantShIdBody {
    private Long subjectId;
    private Integer orderType;
    private String keyword;
    private Integer shId;
    private Long adminId;
    private Long feeId;
    private Integer branchId;
    private Integer checkStatus;
    private Integer page;
    private Integer size;
    private Boolean multiInvoice;
    private Integer invoiceStatus;
    //收票方类型 1 个人 2 单位
    private Integer invoiceTo;
    //发票信息搜索关键字 抬头或税号
    private String invoiceKeyword;
    private Integer payStatus;
    private Integer orderStatus;
    private Date startTime;
    private Date endTime;
    private String memberName;
    /**
     * 被支付对象名称（展示列 paySubject 的关键字搜索；会费/入会=会员姓名或单位名，报名类=报名人姓名）
     */
    private String paySubjectName;
    private Integer payType;
    //搜索订单编号或备注
    private String outTradeNo;
    private String sortBy;
    private String sortType;
    @JsonIgnore
    private List<Long> userIds;
    @JsonIgnore
    private List<Integer> payIds;

    public void checkSort() {
        //校验排序是否支持
        if (StrUtil.isNotBlank(sortBy) && !Arrays.asList(new String[] {"companyName"}).contains(sortBy)) {
            throw new ValidateException("排序方式不支持，请检查提交参数！");
        }
        if (StrUtil.isNotBlank(sortType) && !Arrays.asList(new String[] {"asc", "desc"}).contains(sortType)) {
            throw new ValidateException("排序类型不支持，请检查提交参数！");
        }
    }

    public void resetTime() {
        if (startTime != null) {
            startTime = DateUtil.beginOfDay(startTime);
            endTime = DateUtil.endOfDay(endTime);
        }
    }

    public String getInvoiceKeyword() {
        if (StringUtils.isBlank(invoiceKeyword)) {
            return null;
        }
        return "%" + invoiceKeyword + "%";
    }

    public String getOutTradeNo() {
        if (StringUtils.isBlank(outTradeNo)) {
            return null;
        }
        return "%" + outTradeNo + "%";
    }

    /**
     * 被支付对象名称：空白统一转 null，避免反查 SQL 拼出 LIKE '%%' 把全部数据捞出来
     */
    public String getPaySubjectName() {
        if (StringUtils.isBlank(paySubjectName)) {
            return null;
        }
        return paySubjectName.trim();
    }

    public OrderSearchBo() {
    }

    public Long getSubjectId() {
        return this.subjectId;
    }

    public Integer getOrderType() {
        return this.orderType;
    }

    public String getKeyword() {
        return this.keyword;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getAdminId() {
        return this.adminId;
    }

    public Long getFeeId() {
        return this.feeId;
    }

    public Integer getBranchId() {
        return this.branchId;
    }

    public Integer getCheckStatus() {
        return this.checkStatus;
    }

    public Integer getPage() {
        return this.page;
    }

    public Integer getSize() {
        return this.size;
    }

    public Boolean getMultiInvoice() {
        return this.multiInvoice;
    }

    public Integer getInvoiceStatus() {
        return this.invoiceStatus;
    }

    public Integer getInvoiceTo() {
        return this.invoiceTo;
    }

    public Integer getPayStatus() {
        return this.payStatus;
    }

    public Integer getOrderStatus() {
        return this.orderStatus;
    }

    public Date getStartTime() {
        return this.startTime;
    }

    public Date getEndTime() {
        return this.endTime;
    }

    public String getMemberName() {
        return this.memberName;
    }

    public Integer getPayType() {
        return this.payType;
    }

    public String getSortBy() {
        return this.sortBy;
    }

    public String getSortType() {
        return this.sortType;
    }

    public List<Long> getUserIds() {
        return this.userIds;
    }

    public List<Integer> getPayIds() {
        return this.payIds;
    }

    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
    }

    public void setOrderType(final Integer orderType) {
        this.orderType = orderType;
    }

    public void setKeyword(final String keyword) {
        this.keyword = keyword;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setAdminId(final Long adminId) {
        this.adminId = adminId;
    }

    public void setFeeId(final Long feeId) {
        this.feeId = feeId;
    }

    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    public void setCheckStatus(final Integer checkStatus) {
        this.checkStatus = checkStatus;
    }

    public void setPage(final Integer page) {
        this.page = page;
    }

    public void setSize(final Integer size) {
        this.size = size;
    }

    public void setMultiInvoice(final Boolean multiInvoice) {
        this.multiInvoice = multiInvoice;
    }

    public void setInvoiceStatus(final Integer invoiceStatus) {
        this.invoiceStatus = invoiceStatus;
    }

    public void setInvoiceTo(final Integer invoiceTo) {
        this.invoiceTo = invoiceTo;
    }

    public void setInvoiceKeyword(final String invoiceKeyword) {
        this.invoiceKeyword = invoiceKeyword;
    }

    public void setPayStatus(final Integer payStatus) {
        this.payStatus = payStatus;
    }

    public void setOrderStatus(final Integer orderStatus) {
        this.orderStatus = orderStatus;
    }

    public void setStartTime(final Date startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(final Date endTime) {
        this.endTime = endTime;
    }

    public void setMemberName(final String memberName) {
        this.memberName = memberName;
    }

    /**
     * 被支付对象名称（展示列 paySubject 的关键字搜索；会费/入会=会员姓名或单位名，报名类=报名人姓名）
     */
    public void setPaySubjectName(final String paySubjectName) {
        this.paySubjectName = paySubjectName;
    }

    public void setPayType(final Integer payType) {
        this.payType = payType;
    }

    public void setOutTradeNo(final String outTradeNo) {
        this.outTradeNo = outTradeNo;
    }

    public void setSortBy(final String sortBy) {
        this.sortBy = sortBy;
    }

    public void setSortType(final String sortType) {
        this.sortType = sortType;
    }

    @JsonIgnore
    public void setUserIds(final List<Long> userIds) {
        this.userIds = userIds;
    }

    @JsonIgnore
    public void setPayIds(final List<Integer> payIds) {
        this.payIds = payIds;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof OrderSearchBo)) return false;
        final OrderSearchBo other = (OrderSearchBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$subjectId = this.getSubjectId();
        final Object other$subjectId = other.getSubjectId();
        if (this$subjectId == null ? other$subjectId != null : !this$subjectId.equals(other$subjectId)) return false;
        final Object this$orderType = this.getOrderType();
        final Object other$orderType = other.getOrderType();
        if (this$orderType == null ? other$orderType != null : !this$orderType.equals(other$orderType)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$adminId = this.getAdminId();
        final Object other$adminId = other.getAdminId();
        if (this$adminId == null ? other$adminId != null : !this$adminId.equals(other$adminId)) return false;
        final Object this$feeId = this.getFeeId();
        final Object other$feeId = other.getFeeId();
        if (this$feeId == null ? other$feeId != null : !this$feeId.equals(other$feeId)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$checkStatus = this.getCheckStatus();
        final Object other$checkStatus = other.getCheckStatus();
        if (this$checkStatus == null ? other$checkStatus != null : !this$checkStatus.equals(other$checkStatus)) return false;
        final Object this$page = this.getPage();
        final Object other$page = other.getPage();
        if (this$page == null ? other$page != null : !this$page.equals(other$page)) return false;
        final Object this$size = this.getSize();
        final Object other$size = other.getSize();
        if (this$size == null ? other$size != null : !this$size.equals(other$size)) return false;
        final Object this$multiInvoice = this.getMultiInvoice();
        final Object other$multiInvoice = other.getMultiInvoice();
        if (this$multiInvoice == null ? other$multiInvoice != null : !this$multiInvoice.equals(other$multiInvoice)) return false;
        final Object this$invoiceStatus = this.getInvoiceStatus();
        final Object other$invoiceStatus = other.getInvoiceStatus();
        if (this$invoiceStatus == null ? other$invoiceStatus != null : !this$invoiceStatus.equals(other$invoiceStatus)) return false;
        final Object this$invoiceTo = this.getInvoiceTo();
        final Object other$invoiceTo = other.getInvoiceTo();
        if (this$invoiceTo == null ? other$invoiceTo != null : !this$invoiceTo.equals(other$invoiceTo)) return false;
        final Object this$payStatus = this.getPayStatus();
        final Object other$payStatus = other.getPayStatus();
        if (this$payStatus == null ? other$payStatus != null : !this$payStatus.equals(other$payStatus)) return false;
        final Object this$orderStatus = this.getOrderStatus();
        final Object other$orderStatus = other.getOrderStatus();
        if (this$orderStatus == null ? other$orderStatus != null : !this$orderStatus.equals(other$orderStatus)) return false;
        final Object this$payType = this.getPayType();
        final Object other$payType = other.getPayType();
        if (this$payType == null ? other$payType != null : !this$payType.equals(other$payType)) return false;
        final Object this$keyword = this.getKeyword();
        final Object other$keyword = other.getKeyword();
        if (this$keyword == null ? other$keyword != null : !this$keyword.equals(other$keyword)) return false;
        final Object this$invoiceKeyword = this.getInvoiceKeyword();
        final Object other$invoiceKeyword = other.getInvoiceKeyword();
        if (this$invoiceKeyword == null ? other$invoiceKeyword != null : !this$invoiceKeyword.equals(other$invoiceKeyword)) return false;
        final Object this$startTime = this.getStartTime();
        final Object other$startTime = other.getStartTime();
        if (this$startTime == null ? other$startTime != null : !this$startTime.equals(other$startTime)) return false;
        final Object this$endTime = this.getEndTime();
        final Object other$endTime = other.getEndTime();
        if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
        final Object this$memberName = this.getMemberName();
        final Object other$memberName = other.getMemberName();
        if (this$memberName == null ? other$memberName != null : !this$memberName.equals(other$memberName)) return false;
        final Object this$paySubjectName = this.getPaySubjectName();
        final Object other$paySubjectName = other.getPaySubjectName();
        if (this$paySubjectName == null ? other$paySubjectName != null : !this$paySubjectName.equals(other$paySubjectName)) return false;
        final Object this$outTradeNo = this.getOutTradeNo();
        final Object other$outTradeNo = other.getOutTradeNo();
        if (this$outTradeNo == null ? other$outTradeNo != null : !this$outTradeNo.equals(other$outTradeNo)) return false;
        final Object this$sortBy = this.getSortBy();
        final Object other$sortBy = other.getSortBy();
        if (this$sortBy == null ? other$sortBy != null : !this$sortBy.equals(other$sortBy)) return false;
        final Object this$sortType = this.getSortType();
        final Object other$sortType = other.getSortType();
        if (this$sortType == null ? other$sortType != null : !this$sortType.equals(other$sortType)) return false;
        final Object this$userIds = this.getUserIds();
        final Object other$userIds = other.getUserIds();
        if (this$userIds == null ? other$userIds != null : !this$userIds.equals(other$userIds)) return false;
        final Object this$payIds = this.getPayIds();
        final Object other$payIds = other.getPayIds();
        if (this$payIds == null ? other$payIds != null : !this$payIds.equals(other$payIds)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof OrderSearchBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $subjectId = this.getSubjectId();
        result = result * PRIME + ($subjectId == null ? 43 : $subjectId.hashCode());
        final Object $orderType = this.getOrderType();
        result = result * PRIME + ($orderType == null ? 43 : $orderType.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $adminId = this.getAdminId();
        result = result * PRIME + ($adminId == null ? 43 : $adminId.hashCode());
        final Object $feeId = this.getFeeId();
        result = result * PRIME + ($feeId == null ? 43 : $feeId.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $checkStatus = this.getCheckStatus();
        result = result * PRIME + ($checkStatus == null ? 43 : $checkStatus.hashCode());
        final Object $page = this.getPage();
        result = result * PRIME + ($page == null ? 43 : $page.hashCode());
        final Object $size = this.getSize();
        result = result * PRIME + ($size == null ? 43 : $size.hashCode());
        final Object $multiInvoice = this.getMultiInvoice();
        result = result * PRIME + ($multiInvoice == null ? 43 : $multiInvoice.hashCode());
        final Object $invoiceStatus = this.getInvoiceStatus();
        result = result * PRIME + ($invoiceStatus == null ? 43 : $invoiceStatus.hashCode());
        final Object $invoiceTo = this.getInvoiceTo();
        result = result * PRIME + ($invoiceTo == null ? 43 : $invoiceTo.hashCode());
        final Object $payStatus = this.getPayStatus();
        result = result * PRIME + ($payStatus == null ? 43 : $payStatus.hashCode());
        final Object $orderStatus = this.getOrderStatus();
        result = result * PRIME + ($orderStatus == null ? 43 : $orderStatus.hashCode());
        final Object $payType = this.getPayType();
        result = result * PRIME + ($payType == null ? 43 : $payType.hashCode());
        final Object $keyword = this.getKeyword();
        result = result * PRIME + ($keyword == null ? 43 : $keyword.hashCode());
        final Object $invoiceKeyword = this.getInvoiceKeyword();
        result = result * PRIME + ($invoiceKeyword == null ? 43 : $invoiceKeyword.hashCode());
        final Object $startTime = this.getStartTime();
        result = result * PRIME + ($startTime == null ? 43 : $startTime.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        final Object $memberName = this.getMemberName();
        result = result * PRIME + ($memberName == null ? 43 : $memberName.hashCode());
        final Object $paySubjectName = this.getPaySubjectName();
        result = result * PRIME + ($paySubjectName == null ? 43 : $paySubjectName.hashCode());
        final Object $outTradeNo = this.getOutTradeNo();
        result = result * PRIME + ($outTradeNo == null ? 43 : $outTradeNo.hashCode());
        final Object $sortBy = this.getSortBy();
        result = result * PRIME + ($sortBy == null ? 43 : $sortBy.hashCode());
        final Object $sortType = this.getSortType();
        result = result * PRIME + ($sortType == null ? 43 : $sortType.hashCode());
        final Object $userIds = this.getUserIds();
        result = result * PRIME + ($userIds == null ? 43 : $userIds.hashCode());
        final Object $payIds = this.getPayIds();
        result = result * PRIME + ($payIds == null ? 43 : $payIds.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "OrderSearchBo(subjectId=" + this.getSubjectId() + ", orderType=" + this.getOrderType() + ", keyword=" + this.getKeyword() + ", shId=" + this.getShId() + ", adminId=" + this.getAdminId() + ", feeId=" + this.getFeeId() + ", branchId=" + this.getBranchId() + ", checkStatus=" + this.getCheckStatus() + ", page=" + this.getPage() + ", size=" + this.getSize() + ", multiInvoice=" + this.getMultiInvoice() + ", invoiceStatus=" + this.getInvoiceStatus() + ", invoiceTo=" + this.getInvoiceTo() + ", invoiceKeyword=" + this.getInvoiceKeyword() + ", payStatus=" + this.getPayStatus() + ", orderStatus=" + this.getOrderStatus() + ", startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ", memberName=" + this.getMemberName() + ", paySubjectName=" + this.getPaySubjectName() + ", payType=" + this.getPayType() + ", outTradeNo=" + this.getOutTradeNo() + ", sortBy=" + this.getSortBy() + ", sortType=" + this.getSortType() + ", userIds=" + this.getUserIds() + ", payIds=" + this.getPayIds() + ")";
    }
}
