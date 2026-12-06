package com.shy.db.vo;

import com.shy.common.bo.FormFieldBo;
import com.shy.common.entity.Pair;
import com.shy.common.vo.ActivityResourceVo;
import com.shy.db.dto.SignUserFeeDto;
import com.shy.db.entity.TkActivityPrize;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/12/1
 */
public class ActivityPass {
    private Long id;
    private Long requestId;
    private String username;
    private String ownAvatar;
    private String jobName;
    private String companyName;
    private String companyJob;
    private String activityName;
    private String certLevel;
    private Date startTime;
    private Integer tableNo;
    private Integer drawNo;
    private Integer handSigned;
    private Integer checkStatus;
    /**
     * 签到时间
     */
    private Date checkTime;
    private String tableName;
    private Integer isMember;
    private String wxCode;
    private List<TkActivityPrize> prizeList;
    private Integer tableId;
    private String unallocatedSeat;
    private String scanCodeUrl;
    private String tagName;
    private String feeName;
    private String reminder;
    private String feeDesc;
    private String activityNumber;
    private String meetingSeat;
    private Integer meetingSeatGuideArticleId;
    private List<Long> chosenAgenda;
    private List<Pair<String, String>> signInfo;
    private List<Pair<FormFieldBo, String>> signInfos;
    private List<ActivityResourceVo> resourceInfos;
    private List<SignUserFeeDto> feeList;
    private String signPic;
    //支付信息
    private BigDecimal totalFee;
    private String orderInfo;
    private Integer payStatus;
    private Integer notifyId;
    //是否能微信支付
    private Boolean canWxPay;
    /**
     * 会员已缴费至
     */
    private Date memberPayTo;
    /**
     * 会员是否欠费
     */
    private Boolean memberArrears;

    /**
     * 兼容3.2.2
     */
    public String getPrizeLevel() {
        return prizeList.isEmpty() ? null : prizeList.get(0).getPrizeLevel();
    }

    /**
     * 兼容3.2.2
     */
    public String getPrizeName() {
        return prizeList.isEmpty() ? null : prizeList.get(0).getPrizeName();
    }

    /**
     * 兼容3.2.2
     */
    public Boolean getPrizeStatus() {
        return prizeList.isEmpty() ? null : prizeList.get(0).getReceiveTime() != null;
    }

    public ActivityPass() {
    }

    public Long getId() {
        return this.id;
    }

    public Long getRequestId() {
        return this.requestId;
    }

    public String getUsername() {
        return this.username;
    }

    public String getOwnAvatar() {
        return this.ownAvatar;
    }

    public String getJobName() {
        return this.jobName;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getCompanyJob() {
        return this.companyJob;
    }

    public String getActivityName() {
        return this.activityName;
    }

    public String getCertLevel() {
        return this.certLevel;
    }

    public Date getStartTime() {
        return this.startTime;
    }

    public Integer getTableNo() {
        return this.tableNo;
    }

    public Integer getDrawNo() {
        return this.drawNo;
    }

    public Integer getHandSigned() {
        return this.handSigned;
    }

    public Integer getCheckStatus() {
        return this.checkStatus;
    }

    /**
     * 签到时间
     */
    public Date getCheckTime() {
        return this.checkTime;
    }

    public String getTableName() {
        return this.tableName;
    }

    public Integer getIsMember() {
        return this.isMember;
    }

    public String getWxCode() {
        return this.wxCode;
    }

    public List<TkActivityPrize> getPrizeList() {
        return this.prizeList;
    }

    public Integer getTableId() {
        return this.tableId;
    }

    public String getUnallocatedSeat() {
        return this.unallocatedSeat;
    }

    public String getScanCodeUrl() {
        return this.scanCodeUrl;
    }

    public String getTagName() {
        return this.tagName;
    }

    public String getFeeName() {
        return this.feeName;
    }

    public String getReminder() {
        return this.reminder;
    }

    public String getFeeDesc() {
        return this.feeDesc;
    }

    public String getActivityNumber() {
        return this.activityNumber;
    }

    public String getMeetingSeat() {
        return this.meetingSeat;
    }

    public Integer getMeetingSeatGuideArticleId() {
        return this.meetingSeatGuideArticleId;
    }

    public List<Long> getChosenAgenda() {
        return this.chosenAgenda;
    }

    public List<Pair<String, String>> getSignInfo() {
        return this.signInfo;
    }

    public List<Pair<FormFieldBo, String>> getSignInfos() {
        return this.signInfos;
    }

    public List<ActivityResourceVo> getResourceInfos() {
        return this.resourceInfos;
    }

    public List<SignUserFeeDto> getFeeList() {
        return this.feeList;
    }

    public String getSignPic() {
        return this.signPic;
    }

    public BigDecimal getTotalFee() {
        return this.totalFee;
    }

    public String getOrderInfo() {
        return this.orderInfo;
    }

    public Integer getPayStatus() {
        return this.payStatus;
    }

    public Integer getNotifyId() {
        return this.notifyId;
    }

    public Boolean getCanWxPay() {
        return this.canWxPay;
    }

    /**
     * 会员已缴费至
     */
    public Date getMemberPayTo() {
        return this.memberPayTo;
    }

    /**
     * 会员是否欠费
     */
    public Boolean getMemberArrears() {
        return this.memberArrears;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setRequestId(final Long requestId) {
        this.requestId = requestId;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setOwnAvatar(final String ownAvatar) {
        this.ownAvatar = ownAvatar;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setCompanyJob(final String companyJob) {
        this.companyJob = companyJob;
    }

    public void setActivityName(final String activityName) {
        this.activityName = activityName;
    }

    public void setCertLevel(final String certLevel) {
        this.certLevel = certLevel;
    }

    public void setStartTime(final Date startTime) {
        this.startTime = startTime;
    }

    public void setTableNo(final Integer tableNo) {
        this.tableNo = tableNo;
    }

    public void setDrawNo(final Integer drawNo) {
        this.drawNo = drawNo;
    }

    public void setHandSigned(final Integer handSigned) {
        this.handSigned = handSigned;
    }

    public void setCheckStatus(final Integer checkStatus) {
        this.checkStatus = checkStatus;
    }

    /**
     * 签到时间
     */
    public void setCheckTime(final Date checkTime) {
        this.checkTime = checkTime;
    }

    public void setTableName(final String tableName) {
        this.tableName = tableName;
    }

    public void setIsMember(final Integer isMember) {
        this.isMember = isMember;
    }

    public void setWxCode(final String wxCode) {
        this.wxCode = wxCode;
    }

    public void setPrizeList(final List<TkActivityPrize> prizeList) {
        this.prizeList = prizeList;
    }

    public void setTableId(final Integer tableId) {
        this.tableId = tableId;
    }

    public void setUnallocatedSeat(final String unallocatedSeat) {
        this.unallocatedSeat = unallocatedSeat;
    }

    public void setScanCodeUrl(final String scanCodeUrl) {
        this.scanCodeUrl = scanCodeUrl;
    }

    public void setTagName(final String tagName) {
        this.tagName = tagName;
    }

    public void setFeeName(final String feeName) {
        this.feeName = feeName;
    }

    public void setReminder(final String reminder) {
        this.reminder = reminder;
    }

    public void setFeeDesc(final String feeDesc) {
        this.feeDesc = feeDesc;
    }

    public void setActivityNumber(final String activityNumber) {
        this.activityNumber = activityNumber;
    }

    public void setMeetingSeat(final String meetingSeat) {
        this.meetingSeat = meetingSeat;
    }

    public void setMeetingSeatGuideArticleId(final Integer meetingSeatGuideArticleId) {
        this.meetingSeatGuideArticleId = meetingSeatGuideArticleId;
    }

    public void setChosenAgenda(final List<Long> chosenAgenda) {
        this.chosenAgenda = chosenAgenda;
    }

    public void setSignInfo(final List<Pair<String, String>> signInfo) {
        this.signInfo = signInfo;
    }

    public void setSignInfos(final List<Pair<FormFieldBo, String>> signInfos) {
        this.signInfos = signInfos;
    }

    public void setResourceInfos(final List<ActivityResourceVo> resourceInfos) {
        this.resourceInfos = resourceInfos;
    }

    public void setFeeList(final List<SignUserFeeDto> feeList) {
        this.feeList = feeList;
    }

    public void setSignPic(final String signPic) {
        this.signPic = signPic;
    }

    public void setTotalFee(final BigDecimal totalFee) {
        this.totalFee = totalFee;
    }

    public void setOrderInfo(final String orderInfo) {
        this.orderInfo = orderInfo;
    }

    public void setPayStatus(final Integer payStatus) {
        this.payStatus = payStatus;
    }

    public void setNotifyId(final Integer notifyId) {
        this.notifyId = notifyId;
    }

    public void setCanWxPay(final Boolean canWxPay) {
        this.canWxPay = canWxPay;
    }

    /**
     * 会员已缴费至
     */
    public void setMemberPayTo(final Date memberPayTo) {
        this.memberPayTo = memberPayTo;
    }

    /**
     * 会员是否欠费
     */
    public void setMemberArrears(final Boolean memberArrears) {
        this.memberArrears = memberArrears;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ActivityPass)) return false;
        final ActivityPass other = (ActivityPass) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$requestId = this.getRequestId();
        final Object other$requestId = other.getRequestId();
        if (this$requestId == null ? other$requestId != null : !this$requestId.equals(other$requestId)) return false;
        final Object this$tableNo = this.getTableNo();
        final Object other$tableNo = other.getTableNo();
        if (this$tableNo == null ? other$tableNo != null : !this$tableNo.equals(other$tableNo)) return false;
        final Object this$drawNo = this.getDrawNo();
        final Object other$drawNo = other.getDrawNo();
        if (this$drawNo == null ? other$drawNo != null : !this$drawNo.equals(other$drawNo)) return false;
        final Object this$handSigned = this.getHandSigned();
        final Object other$handSigned = other.getHandSigned();
        if (this$handSigned == null ? other$handSigned != null : !this$handSigned.equals(other$handSigned)) return false;
        final Object this$checkStatus = this.getCheckStatus();
        final Object other$checkStatus = other.getCheckStatus();
        if (this$checkStatus == null ? other$checkStatus != null : !this$checkStatus.equals(other$checkStatus)) return false;
        final Object this$isMember = this.getIsMember();
        final Object other$isMember = other.getIsMember();
        if (this$isMember == null ? other$isMember != null : !this$isMember.equals(other$isMember)) return false;
        final Object this$tableId = this.getTableId();
        final Object other$tableId = other.getTableId();
        if (this$tableId == null ? other$tableId != null : !this$tableId.equals(other$tableId)) return false;
        final Object this$meetingSeatGuideArticleId = this.getMeetingSeatGuideArticleId();
        final Object other$meetingSeatGuideArticleId = other.getMeetingSeatGuideArticleId();
        if (this$meetingSeatGuideArticleId == null ? other$meetingSeatGuideArticleId != null : !this$meetingSeatGuideArticleId.equals(other$meetingSeatGuideArticleId)) return false;
        final Object this$payStatus = this.getPayStatus();
        final Object other$payStatus = other.getPayStatus();
        if (this$payStatus == null ? other$payStatus != null : !this$payStatus.equals(other$payStatus)) return false;
        final Object this$notifyId = this.getNotifyId();
        final Object other$notifyId = other.getNotifyId();
        if (this$notifyId == null ? other$notifyId != null : !this$notifyId.equals(other$notifyId)) return false;
        final Object this$canWxPay = this.getCanWxPay();
        final Object other$canWxPay = other.getCanWxPay();
        if (this$canWxPay == null ? other$canWxPay != null : !this$canWxPay.equals(other$canWxPay)) return false;
        final Object this$memberArrears = this.getMemberArrears();
        final Object other$memberArrears = other.getMemberArrears();
        if (this$memberArrears == null ? other$memberArrears != null : !this$memberArrears.equals(other$memberArrears)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$ownAvatar = this.getOwnAvatar();
        final Object other$ownAvatar = other.getOwnAvatar();
        if (this$ownAvatar == null ? other$ownAvatar != null : !this$ownAvatar.equals(other$ownAvatar)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$companyJob = this.getCompanyJob();
        final Object other$companyJob = other.getCompanyJob();
        if (this$companyJob == null ? other$companyJob != null : !this$companyJob.equals(other$companyJob)) return false;
        final Object this$activityName = this.getActivityName();
        final Object other$activityName = other.getActivityName();
        if (this$activityName == null ? other$activityName != null : !this$activityName.equals(other$activityName)) return false;
        final Object this$certLevel = this.getCertLevel();
        final Object other$certLevel = other.getCertLevel();
        if (this$certLevel == null ? other$certLevel != null : !this$certLevel.equals(other$certLevel)) return false;
        final Object this$startTime = this.getStartTime();
        final Object other$startTime = other.getStartTime();
        if (this$startTime == null ? other$startTime != null : !this$startTime.equals(other$startTime)) return false;
        final Object this$checkTime = this.getCheckTime();
        final Object other$checkTime = other.getCheckTime();
        if (this$checkTime == null ? other$checkTime != null : !this$checkTime.equals(other$checkTime)) return false;
        final Object this$tableName = this.getTableName();
        final Object other$tableName = other.getTableName();
        if (this$tableName == null ? other$tableName != null : !this$tableName.equals(other$tableName)) return false;
        final Object this$wxCode = this.getWxCode();
        final Object other$wxCode = other.getWxCode();
        if (this$wxCode == null ? other$wxCode != null : !this$wxCode.equals(other$wxCode)) return false;
        final Object this$prizeList = this.getPrizeList();
        final Object other$prizeList = other.getPrizeList();
        if (this$prizeList == null ? other$prizeList != null : !this$prizeList.equals(other$prizeList)) return false;
        final Object this$unallocatedSeat = this.getUnallocatedSeat();
        final Object other$unallocatedSeat = other.getUnallocatedSeat();
        if (this$unallocatedSeat == null ? other$unallocatedSeat != null : !this$unallocatedSeat.equals(other$unallocatedSeat)) return false;
        final Object this$scanCodeUrl = this.getScanCodeUrl();
        final Object other$scanCodeUrl = other.getScanCodeUrl();
        if (this$scanCodeUrl == null ? other$scanCodeUrl != null : !this$scanCodeUrl.equals(other$scanCodeUrl)) return false;
        final Object this$tagName = this.getTagName();
        final Object other$tagName = other.getTagName();
        if (this$tagName == null ? other$tagName != null : !this$tagName.equals(other$tagName)) return false;
        final Object this$feeName = this.getFeeName();
        final Object other$feeName = other.getFeeName();
        if (this$feeName == null ? other$feeName != null : !this$feeName.equals(other$feeName)) return false;
        final Object this$reminder = this.getReminder();
        final Object other$reminder = other.getReminder();
        if (this$reminder == null ? other$reminder != null : !this$reminder.equals(other$reminder)) return false;
        final Object this$feeDesc = this.getFeeDesc();
        final Object other$feeDesc = other.getFeeDesc();
        if (this$feeDesc == null ? other$feeDesc != null : !this$feeDesc.equals(other$feeDesc)) return false;
        final Object this$activityNumber = this.getActivityNumber();
        final Object other$activityNumber = other.getActivityNumber();
        if (this$activityNumber == null ? other$activityNumber != null : !this$activityNumber.equals(other$activityNumber)) return false;
        final Object this$meetingSeat = this.getMeetingSeat();
        final Object other$meetingSeat = other.getMeetingSeat();
        if (this$meetingSeat == null ? other$meetingSeat != null : !this$meetingSeat.equals(other$meetingSeat)) return false;
        final Object this$chosenAgenda = this.getChosenAgenda();
        final Object other$chosenAgenda = other.getChosenAgenda();
        if (this$chosenAgenda == null ? other$chosenAgenda != null : !this$chosenAgenda.equals(other$chosenAgenda)) return false;
        final Object this$signInfo = this.getSignInfo();
        final Object other$signInfo = other.getSignInfo();
        if (this$signInfo == null ? other$signInfo != null : !this$signInfo.equals(other$signInfo)) return false;
        final Object this$signInfos = this.getSignInfos();
        final Object other$signInfos = other.getSignInfos();
        if (this$signInfos == null ? other$signInfos != null : !this$signInfos.equals(other$signInfos)) return false;
        final Object this$resourceInfos = this.getResourceInfos();
        final Object other$resourceInfos = other.getResourceInfos();
        if (this$resourceInfos == null ? other$resourceInfos != null : !this$resourceInfos.equals(other$resourceInfos)) return false;
        final Object this$feeList = this.getFeeList();
        final Object other$feeList = other.getFeeList();
        if (this$feeList == null ? other$feeList != null : !this$feeList.equals(other$feeList)) return false;
        final Object this$signPic = this.getSignPic();
        final Object other$signPic = other.getSignPic();
        if (this$signPic == null ? other$signPic != null : !this$signPic.equals(other$signPic)) return false;
        final Object this$totalFee = this.getTotalFee();
        final Object other$totalFee = other.getTotalFee();
        if (this$totalFee == null ? other$totalFee != null : !this$totalFee.equals(other$totalFee)) return false;
        final Object this$orderInfo = this.getOrderInfo();
        final Object other$orderInfo = other.getOrderInfo();
        if (this$orderInfo == null ? other$orderInfo != null : !this$orderInfo.equals(other$orderInfo)) return false;
        final Object this$memberPayTo = this.getMemberPayTo();
        final Object other$memberPayTo = other.getMemberPayTo();
        if (this$memberPayTo == null ? other$memberPayTo != null : !this$memberPayTo.equals(other$memberPayTo)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ActivityPass;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $requestId = this.getRequestId();
        result = result * PRIME + ($requestId == null ? 43 : $requestId.hashCode());
        final Object $tableNo = this.getTableNo();
        result = result * PRIME + ($tableNo == null ? 43 : $tableNo.hashCode());
        final Object $drawNo = this.getDrawNo();
        result = result * PRIME + ($drawNo == null ? 43 : $drawNo.hashCode());
        final Object $handSigned = this.getHandSigned();
        result = result * PRIME + ($handSigned == null ? 43 : $handSigned.hashCode());
        final Object $checkStatus = this.getCheckStatus();
        result = result * PRIME + ($checkStatus == null ? 43 : $checkStatus.hashCode());
        final Object $isMember = this.getIsMember();
        result = result * PRIME + ($isMember == null ? 43 : $isMember.hashCode());
        final Object $tableId = this.getTableId();
        result = result * PRIME + ($tableId == null ? 43 : $tableId.hashCode());
        final Object $meetingSeatGuideArticleId = this.getMeetingSeatGuideArticleId();
        result = result * PRIME + ($meetingSeatGuideArticleId == null ? 43 : $meetingSeatGuideArticleId.hashCode());
        final Object $payStatus = this.getPayStatus();
        result = result * PRIME + ($payStatus == null ? 43 : $payStatus.hashCode());
        final Object $notifyId = this.getNotifyId();
        result = result * PRIME + ($notifyId == null ? 43 : $notifyId.hashCode());
        final Object $canWxPay = this.getCanWxPay();
        result = result * PRIME + ($canWxPay == null ? 43 : $canWxPay.hashCode());
        final Object $memberArrears = this.getMemberArrears();
        result = result * PRIME + ($memberArrears == null ? 43 : $memberArrears.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $ownAvatar = this.getOwnAvatar();
        result = result * PRIME + ($ownAvatar == null ? 43 : $ownAvatar.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $companyJob = this.getCompanyJob();
        result = result * PRIME + ($companyJob == null ? 43 : $companyJob.hashCode());
        final Object $activityName = this.getActivityName();
        result = result * PRIME + ($activityName == null ? 43 : $activityName.hashCode());
        final Object $certLevel = this.getCertLevel();
        result = result * PRIME + ($certLevel == null ? 43 : $certLevel.hashCode());
        final Object $startTime = this.getStartTime();
        result = result * PRIME + ($startTime == null ? 43 : $startTime.hashCode());
        final Object $checkTime = this.getCheckTime();
        result = result * PRIME + ($checkTime == null ? 43 : $checkTime.hashCode());
        final Object $tableName = this.getTableName();
        result = result * PRIME + ($tableName == null ? 43 : $tableName.hashCode());
        final Object $wxCode = this.getWxCode();
        result = result * PRIME + ($wxCode == null ? 43 : $wxCode.hashCode());
        final Object $prizeList = this.getPrizeList();
        result = result * PRIME + ($prizeList == null ? 43 : $prizeList.hashCode());
        final Object $unallocatedSeat = this.getUnallocatedSeat();
        result = result * PRIME + ($unallocatedSeat == null ? 43 : $unallocatedSeat.hashCode());
        final Object $scanCodeUrl = this.getScanCodeUrl();
        result = result * PRIME + ($scanCodeUrl == null ? 43 : $scanCodeUrl.hashCode());
        final Object $tagName = this.getTagName();
        result = result * PRIME + ($tagName == null ? 43 : $tagName.hashCode());
        final Object $feeName = this.getFeeName();
        result = result * PRIME + ($feeName == null ? 43 : $feeName.hashCode());
        final Object $reminder = this.getReminder();
        result = result * PRIME + ($reminder == null ? 43 : $reminder.hashCode());
        final Object $feeDesc = this.getFeeDesc();
        result = result * PRIME + ($feeDesc == null ? 43 : $feeDesc.hashCode());
        final Object $activityNumber = this.getActivityNumber();
        result = result * PRIME + ($activityNumber == null ? 43 : $activityNumber.hashCode());
        final Object $meetingSeat = this.getMeetingSeat();
        result = result * PRIME + ($meetingSeat == null ? 43 : $meetingSeat.hashCode());
        final Object $chosenAgenda = this.getChosenAgenda();
        result = result * PRIME + ($chosenAgenda == null ? 43 : $chosenAgenda.hashCode());
        final Object $signInfo = this.getSignInfo();
        result = result * PRIME + ($signInfo == null ? 43 : $signInfo.hashCode());
        final Object $signInfos = this.getSignInfos();
        result = result * PRIME + ($signInfos == null ? 43 : $signInfos.hashCode());
        final Object $resourceInfos = this.getResourceInfos();
        result = result * PRIME + ($resourceInfos == null ? 43 : $resourceInfos.hashCode());
        final Object $feeList = this.getFeeList();
        result = result * PRIME + ($feeList == null ? 43 : $feeList.hashCode());
        final Object $signPic = this.getSignPic();
        result = result * PRIME + ($signPic == null ? 43 : $signPic.hashCode());
        final Object $totalFee = this.getTotalFee();
        result = result * PRIME + ($totalFee == null ? 43 : $totalFee.hashCode());
        final Object $orderInfo = this.getOrderInfo();
        result = result * PRIME + ($orderInfo == null ? 43 : $orderInfo.hashCode());
        final Object $memberPayTo = this.getMemberPayTo();
        result = result * PRIME + ($memberPayTo == null ? 43 : $memberPayTo.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ActivityPass(id=" + this.getId() + ", requestId=" + this.getRequestId() + ", username=" + this.getUsername() + ", ownAvatar=" + this.getOwnAvatar() + ", jobName=" + this.getJobName() + ", companyName=" + this.getCompanyName() + ", companyJob=" + this.getCompanyJob() + ", activityName=" + this.getActivityName() + ", certLevel=" + this.getCertLevel() + ", startTime=" + this.getStartTime() + ", tableNo=" + this.getTableNo() + ", drawNo=" + this.getDrawNo() + ", handSigned=" + this.getHandSigned() + ", checkStatus=" + this.getCheckStatus() + ", checkTime=" + this.getCheckTime() + ", tableName=" + this.getTableName() + ", isMember=" + this.getIsMember() + ", wxCode=" + this.getWxCode() + ", prizeList=" + this.getPrizeList() + ", tableId=" + this.getTableId() + ", unallocatedSeat=" + this.getUnallocatedSeat() + ", scanCodeUrl=" + this.getScanCodeUrl() + ", tagName=" + this.getTagName() + ", feeName=" + this.getFeeName() + ", reminder=" + this.getReminder() + ", feeDesc=" + this.getFeeDesc() + ", activityNumber=" + this.getActivityNumber() + ", meetingSeat=" + this.getMeetingSeat() + ", meetingSeatGuideArticleId=" + this.getMeetingSeatGuideArticleId() + ", chosenAgenda=" + this.getChosenAgenda() + ", signInfo=" + this.getSignInfo() + ", signInfos=" + this.getSignInfos() + ", resourceInfos=" + this.getResourceInfos() + ", feeList=" + this.getFeeList() + ", signPic=" + this.getSignPic() + ", totalFee=" + this.getTotalFee() + ", orderInfo=" + this.getOrderInfo() + ", payStatus=" + this.getPayStatus() + ", notifyId=" + this.getNotifyId() + ", canWxPay=" + this.getCanWxPay() + ", memberPayTo=" + this.getMemberPayTo() + ", memberArrears=" + this.getMemberArrears() + ")";
    }
}
