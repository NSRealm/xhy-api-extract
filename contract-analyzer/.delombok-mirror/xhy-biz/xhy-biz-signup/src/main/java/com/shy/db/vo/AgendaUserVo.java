package com.shy.db.vo;

import com.shy.common.util.JsonUtils;
import com.shy.db.dto.ExtraRaceResultField;
import java.util.Date;
import java.util.List;

/**
 * @author lxl
 * @Description 活动议程/赛事 成绩vo
 * @createTime 2023年05月18日 15:04:00
 */
public class AgendaUserVo {
    private Long id;
    private Long mcId;
    private Long actUserId;
    private Long userId;
    private String agendaName;
    private String companyName;
    private String username;
    private Integer gender;
    private String groupName;
    private String result;
    private String prize;
    /**
     * 赛事排名
     */
    private Integer rankNum;
    private String scanCode;
    private Date checkTime;
    /**
     * 三方赛事活动的用户编号
     */
    private Integer userNo;
    /**
     * 三方赛事活动的额外结果字段
     */
    private String extraRaceResultFieldList;

    public List<ExtraRaceResultField> getExtraRaceResultFieldList() {
        if (extraRaceResultFieldList == null) {
            return null;
        }
        return JsonUtils.jsonToList(extraRaceResultFieldList, ExtraRaceResultField.class);
    }

    public AgendaUserVo() {
    }

    public Long getId() {
        return this.id;
    }

    public Long getMcId() {
        return this.mcId;
    }

    public Long getActUserId() {
        return this.actUserId;
    }

    public Long getUserId() {
        return this.userId;
    }

    public String getAgendaName() {
        return this.agendaName;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getUsername() {
        return this.username;
    }

    public Integer getGender() {
        return this.gender;
    }

    public String getGroupName() {
        return this.groupName;
    }

    public String getResult() {
        return this.result;
    }

    public String getPrize() {
        return this.prize;
    }

    /**
     * 赛事排名
     */
    public Integer getRankNum() {
        return this.rankNum;
    }

    public String getScanCode() {
        return this.scanCode;
    }

    public Date getCheckTime() {
        return this.checkTime;
    }

    /**
     * 三方赛事活动的用户编号
     */
    public Integer getUserNo() {
        return this.userNo;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setMcId(final Long mcId) {
        this.mcId = mcId;
    }

    public void setActUserId(final Long actUserId) {
        this.actUserId = actUserId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setAgendaName(final String agendaName) {
        this.agendaName = agendaName;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setGender(final Integer gender) {
        this.gender = gender;
    }

    public void setGroupName(final String groupName) {
        this.groupName = groupName;
    }

    public void setResult(final String result) {
        this.result = result;
    }

    public void setPrize(final String prize) {
        this.prize = prize;
    }

    /**
     * 赛事排名
     */
    public void setRankNum(final Integer rankNum) {
        this.rankNum = rankNum;
    }

    public void setScanCode(final String scanCode) {
        this.scanCode = scanCode;
    }

    public void setCheckTime(final Date checkTime) {
        this.checkTime = checkTime;
    }

    /**
     * 三方赛事活动的用户编号
     */
    public void setUserNo(final Integer userNo) {
        this.userNo = userNo;
    }

    /**
     * 三方赛事活动的额外结果字段
     */
    public void setExtraRaceResultFieldList(final String extraRaceResultFieldList) {
        this.extraRaceResultFieldList = extraRaceResultFieldList;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof AgendaUserVo)) return false;
        final AgendaUserVo other = (AgendaUserVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$mcId = this.getMcId();
        final Object other$mcId = other.getMcId();
        if (this$mcId == null ? other$mcId != null : !this$mcId.equals(other$mcId)) return false;
        final Object this$actUserId = this.getActUserId();
        final Object other$actUserId = other.getActUserId();
        if (this$actUserId == null ? other$actUserId != null : !this$actUserId.equals(other$actUserId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$gender = this.getGender();
        final Object other$gender = other.getGender();
        if (this$gender == null ? other$gender != null : !this$gender.equals(other$gender)) return false;
        final Object this$rankNum = this.getRankNum();
        final Object other$rankNum = other.getRankNum();
        if (this$rankNum == null ? other$rankNum != null : !this$rankNum.equals(other$rankNum)) return false;
        final Object this$userNo = this.getUserNo();
        final Object other$userNo = other.getUserNo();
        if (this$userNo == null ? other$userNo != null : !this$userNo.equals(other$userNo)) return false;
        final Object this$agendaName = this.getAgendaName();
        final Object other$agendaName = other.getAgendaName();
        if (this$agendaName == null ? other$agendaName != null : !this$agendaName.equals(other$agendaName)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$groupName = this.getGroupName();
        final Object other$groupName = other.getGroupName();
        if (this$groupName == null ? other$groupName != null : !this$groupName.equals(other$groupName)) return false;
        final Object this$result = this.getResult();
        final Object other$result = other.getResult();
        if (this$result == null ? other$result != null : !this$result.equals(other$result)) return false;
        final Object this$prize = this.getPrize();
        final Object other$prize = other.getPrize();
        if (this$prize == null ? other$prize != null : !this$prize.equals(other$prize)) return false;
        final Object this$scanCode = this.getScanCode();
        final Object other$scanCode = other.getScanCode();
        if (this$scanCode == null ? other$scanCode != null : !this$scanCode.equals(other$scanCode)) return false;
        final Object this$checkTime = this.getCheckTime();
        final Object other$checkTime = other.getCheckTime();
        if (this$checkTime == null ? other$checkTime != null : !this$checkTime.equals(other$checkTime)) return false;
        final Object this$extraRaceResultFieldList = this.getExtraRaceResultFieldList();
        final Object other$extraRaceResultFieldList = other.getExtraRaceResultFieldList();
        if (this$extraRaceResultFieldList == null ? other$extraRaceResultFieldList != null : !this$extraRaceResultFieldList.equals(other$extraRaceResultFieldList)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof AgendaUserVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $mcId = this.getMcId();
        result = result * PRIME + ($mcId == null ? 43 : $mcId.hashCode());
        final Object $actUserId = this.getActUserId();
        result = result * PRIME + ($actUserId == null ? 43 : $actUserId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $gender = this.getGender();
        result = result * PRIME + ($gender == null ? 43 : $gender.hashCode());
        final Object $rankNum = this.getRankNum();
        result = result * PRIME + ($rankNum == null ? 43 : $rankNum.hashCode());
        final Object $userNo = this.getUserNo();
        result = result * PRIME + ($userNo == null ? 43 : $userNo.hashCode());
        final Object $agendaName = this.getAgendaName();
        result = result * PRIME + ($agendaName == null ? 43 : $agendaName.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $groupName = this.getGroupName();
        result = result * PRIME + ($groupName == null ? 43 : $groupName.hashCode());
        final Object $result = this.getResult();
        result = result * PRIME + ($result == null ? 43 : $result.hashCode());
        final Object $prize = this.getPrize();
        result = result * PRIME + ($prize == null ? 43 : $prize.hashCode());
        final Object $scanCode = this.getScanCode();
        result = result * PRIME + ($scanCode == null ? 43 : $scanCode.hashCode());
        final Object $checkTime = this.getCheckTime();
        result = result * PRIME + ($checkTime == null ? 43 : $checkTime.hashCode());
        final Object $extraRaceResultFieldList = this.getExtraRaceResultFieldList();
        result = result * PRIME + ($extraRaceResultFieldList == null ? 43 : $extraRaceResultFieldList.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "AgendaUserVo(id=" + this.getId() + ", mcId=" + this.getMcId() + ", actUserId=" + this.getActUserId() + ", userId=" + this.getUserId() + ", agendaName=" + this.getAgendaName() + ", companyName=" + this.getCompanyName() + ", username=" + this.getUsername() + ", gender=" + this.getGender() + ", groupName=" + this.getGroupName() + ", result=" + this.getResult() + ", prize=" + this.getPrize() + ", rankNum=" + this.getRankNum() + ", scanCode=" + this.getScanCode() + ", checkTime=" + this.getCheckTime() + ", userNo=" + this.getUserNo() + ", extraRaceResultFieldList=" + this.getExtraRaceResultFieldList() + ")";
    }
}
