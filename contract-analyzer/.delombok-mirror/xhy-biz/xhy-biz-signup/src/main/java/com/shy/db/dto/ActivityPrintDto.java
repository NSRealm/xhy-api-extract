package com.shy.db.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 活动打印流程单数据
 *
 * @author liujinhua
 * @since 2.8.4
 */
public class ActivityPrintDto {
    /**
     * 活动名
     */
    private String activityName;
    /**
     * 人员信息
     */
    private List<UserInfo> userInfoList;
    /**
     * 性别信息
     */
    private String gender;
    /**
     * 房间信息
     */
    private List<RoomInfo> roomInfoList;
    /**
     * 纳税人识别号
     */
    private String taxNo;
    /**
     * 备注
     */
    private String note;
    /**
     * 备注（数组形式，客户要求的）
     */
    private List<String> notes;
    /**
     * 费用信息
     */
    private List<FeeInfo> feeInfoList;
    /**
     * 费用总计
     */
    private BigDecimal sumFee;
    /**
     * 打印需要携带的字段 Map<字段id，答案>
     */
    private Map<Long, String> answerMap;


    public static class UserInfo {
        private String companyName;
        private String username;
        private String mobile;

        public UserInfo() {
        }

        public String getCompanyName() {
            return this.companyName;
        }

        public String getUsername() {
            return this.username;
        }

        public String getMobile() {
            return this.mobile;
        }

        public void setCompanyName(final String companyName) {
            this.companyName = companyName;
        }

        public void setUsername(final String username) {
            this.username = username;
        }

        public void setMobile(final String mobile) {
            this.mobile = mobile;
        }

        @Override
        public boolean equals(final Object o) {
            if (o == this) return true;
            if (!(o instanceof ActivityPrintDto.UserInfo)) return false;
            final ActivityPrintDto.UserInfo other = (ActivityPrintDto.UserInfo) o;
            if (!other.canEqual((Object) this)) return false;
            final Object this$companyName = this.getCompanyName();
            final Object other$companyName = other.getCompanyName();
            if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
            final Object this$username = this.getUsername();
            final Object other$username = other.getUsername();
            if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
            final Object this$mobile = this.getMobile();
            final Object other$mobile = other.getMobile();
            if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
            return true;
        }

        protected boolean canEqual(final Object other) {
            return other instanceof ActivityPrintDto.UserInfo;
        }

        @Override
        public int hashCode() {
            final int PRIME = 59;
            int result = 1;
            final Object $companyName = this.getCompanyName();
            result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
            final Object $username = this.getUsername();
            result = result * PRIME + ($username == null ? 43 : $username.hashCode());
            final Object $mobile = this.getMobile();
            result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
            return result;
        }

        @Override
        public String toString() {
            return "ActivityPrintDto.UserInfo(companyName=" + this.getCompanyName() + ", username=" + this.getUsername() + ", mobile=" + this.getMobile() + ")";
        }
    }


    public static class RoomInfo {
        private String roomName;
        private Integer roomNum;

        public RoomInfo() {
        }

        public String getRoomName() {
            return this.roomName;
        }

        public Integer getRoomNum() {
            return this.roomNum;
        }

        public void setRoomName(final String roomName) {
            this.roomName = roomName;
        }

        public void setRoomNum(final Integer roomNum) {
            this.roomNum = roomNum;
        }

        @Override
        public boolean equals(final Object o) {
            if (o == this) return true;
            if (!(o instanceof ActivityPrintDto.RoomInfo)) return false;
            final ActivityPrintDto.RoomInfo other = (ActivityPrintDto.RoomInfo) o;
            if (!other.canEqual((Object) this)) return false;
            final Object this$roomNum = this.getRoomNum();
            final Object other$roomNum = other.getRoomNum();
            if (this$roomNum == null ? other$roomNum != null : !this$roomNum.equals(other$roomNum)) return false;
            final Object this$roomName = this.getRoomName();
            final Object other$roomName = other.getRoomName();
            if (this$roomName == null ? other$roomName != null : !this$roomName.equals(other$roomName)) return false;
            return true;
        }

        protected boolean canEqual(final Object other) {
            return other instanceof ActivityPrintDto.RoomInfo;
        }

        @Override
        public int hashCode() {
            final int PRIME = 59;
            int result = 1;
            final Object $roomNum = this.getRoomNum();
            result = result * PRIME + ($roomNum == null ? 43 : $roomNum.hashCode());
            final Object $roomName = this.getRoomName();
            result = result * PRIME + ($roomName == null ? 43 : $roomName.hashCode());
            return result;
        }

        @Override
        public String toString() {
            return "ActivityPrintDto.RoomInfo(roomName=" + this.getRoomName() + ", roomNum=" + this.getRoomNum() + ")";
        }
    }


    public static class FeeInfo {
        private String feeName;
        private String feeDesc;
        private BigDecimal totalFee;

        public FeeInfo() {
        }

        public String getFeeName() {
            return this.feeName;
        }

        public String getFeeDesc() {
            return this.feeDesc;
        }

        public BigDecimal getTotalFee() {
            return this.totalFee;
        }

        public void setFeeName(final String feeName) {
            this.feeName = feeName;
        }

        public void setFeeDesc(final String feeDesc) {
            this.feeDesc = feeDesc;
        }

        public void setTotalFee(final BigDecimal totalFee) {
            this.totalFee = totalFee;
        }

        @Override
        public boolean equals(final Object o) {
            if (o == this) return true;
            if (!(o instanceof ActivityPrintDto.FeeInfo)) return false;
            final ActivityPrintDto.FeeInfo other = (ActivityPrintDto.FeeInfo) o;
            if (!other.canEqual((Object) this)) return false;
            final Object this$feeName = this.getFeeName();
            final Object other$feeName = other.getFeeName();
            if (this$feeName == null ? other$feeName != null : !this$feeName.equals(other$feeName)) return false;
            final Object this$feeDesc = this.getFeeDesc();
            final Object other$feeDesc = other.getFeeDesc();
            if (this$feeDesc == null ? other$feeDesc != null : !this$feeDesc.equals(other$feeDesc)) return false;
            final Object this$totalFee = this.getTotalFee();
            final Object other$totalFee = other.getTotalFee();
            if (this$totalFee == null ? other$totalFee != null : !this$totalFee.equals(other$totalFee)) return false;
            return true;
        }

        protected boolean canEqual(final Object other) {
            return other instanceof ActivityPrintDto.FeeInfo;
        }

        @Override
        public int hashCode() {
            final int PRIME = 59;
            int result = 1;
            final Object $feeName = this.getFeeName();
            result = result * PRIME + ($feeName == null ? 43 : $feeName.hashCode());
            final Object $feeDesc = this.getFeeDesc();
            result = result * PRIME + ($feeDesc == null ? 43 : $feeDesc.hashCode());
            final Object $totalFee = this.getTotalFee();
            result = result * PRIME + ($totalFee == null ? 43 : $totalFee.hashCode());
            return result;
        }

        @Override
        public String toString() {
            return "ActivityPrintDto.FeeInfo(feeName=" + this.getFeeName() + ", feeDesc=" + this.getFeeDesc() + ", totalFee=" + this.getTotalFee() + ")";
        }
    }

    public static UserInfo getUserInfoInstance() {
        return new UserInfo();
    }

    public static FeeInfo getFeeInfoInstance() {
        return new FeeInfo();
    }

    public ActivityPrintDto() {
    }

    /**
     * 活动名
     */
    public String getActivityName() {
        return this.activityName;
    }

    /**
     * 人员信息
     */
    public List<UserInfo> getUserInfoList() {
        return this.userInfoList;
    }

    /**
     * 性别信息
     */
    public String getGender() {
        return this.gender;
    }

    /**
     * 房间信息
     */
    public List<RoomInfo> getRoomInfoList() {
        return this.roomInfoList;
    }

    /**
     * 纳税人识别号
     */
    public String getTaxNo() {
        return this.taxNo;
    }

    /**
     * 备注
     */
    public String getNote() {
        return this.note;
    }

    /**
     * 备注（数组形式，客户要求的）
     */
    public List<String> getNotes() {
        return this.notes;
    }

    /**
     * 费用信息
     */
    public List<FeeInfo> getFeeInfoList() {
        return this.feeInfoList;
    }

    /**
     * 费用总计
     */
    public BigDecimal getSumFee() {
        return this.sumFee;
    }

    /**
     * 打印需要携带的字段 Map<字段id，答案>
     */
    public Map<Long, String> getAnswerMap() {
        return this.answerMap;
    }

    /**
     * 活动名
     */
    public void setActivityName(final String activityName) {
        this.activityName = activityName;
    }

    /**
     * 人员信息
     */
    public void setUserInfoList(final List<UserInfo> userInfoList) {
        this.userInfoList = userInfoList;
    }

    /**
     * 性别信息
     */
    public void setGender(final String gender) {
        this.gender = gender;
    }

    /**
     * 房间信息
     */
    public void setRoomInfoList(final List<RoomInfo> roomInfoList) {
        this.roomInfoList = roomInfoList;
    }

    /**
     * 纳税人识别号
     */
    public void setTaxNo(final String taxNo) {
        this.taxNo = taxNo;
    }

    /**
     * 备注
     */
    public void setNote(final String note) {
        this.note = note;
    }

    /**
     * 备注（数组形式，客户要求的）
     */
    public void setNotes(final List<String> notes) {
        this.notes = notes;
    }

    /**
     * 费用信息
     */
    public void setFeeInfoList(final List<FeeInfo> feeInfoList) {
        this.feeInfoList = feeInfoList;
    }

    /**
     * 费用总计
     */
    public void setSumFee(final BigDecimal sumFee) {
        this.sumFee = sumFee;
    }

    /**
     * 打印需要携带的字段 Map<字段id，答案>
     */
    public void setAnswerMap(final Map<Long, String> answerMap) {
        this.answerMap = answerMap;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ActivityPrintDto)) return false;
        final ActivityPrintDto other = (ActivityPrintDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$activityName = this.getActivityName();
        final Object other$activityName = other.getActivityName();
        if (this$activityName == null ? other$activityName != null : !this$activityName.equals(other$activityName)) return false;
        final Object this$userInfoList = this.getUserInfoList();
        final Object other$userInfoList = other.getUserInfoList();
        if (this$userInfoList == null ? other$userInfoList != null : !this$userInfoList.equals(other$userInfoList)) return false;
        final Object this$gender = this.getGender();
        final Object other$gender = other.getGender();
        if (this$gender == null ? other$gender != null : !this$gender.equals(other$gender)) return false;
        final Object this$roomInfoList = this.getRoomInfoList();
        final Object other$roomInfoList = other.getRoomInfoList();
        if (this$roomInfoList == null ? other$roomInfoList != null : !this$roomInfoList.equals(other$roomInfoList)) return false;
        final Object this$taxNo = this.getTaxNo();
        final Object other$taxNo = other.getTaxNo();
        if (this$taxNo == null ? other$taxNo != null : !this$taxNo.equals(other$taxNo)) return false;
        final Object this$note = this.getNote();
        final Object other$note = other.getNote();
        if (this$note == null ? other$note != null : !this$note.equals(other$note)) return false;
        final Object this$notes = this.getNotes();
        final Object other$notes = other.getNotes();
        if (this$notes == null ? other$notes != null : !this$notes.equals(other$notes)) return false;
        final Object this$feeInfoList = this.getFeeInfoList();
        final Object other$feeInfoList = other.getFeeInfoList();
        if (this$feeInfoList == null ? other$feeInfoList != null : !this$feeInfoList.equals(other$feeInfoList)) return false;
        final Object this$sumFee = this.getSumFee();
        final Object other$sumFee = other.getSumFee();
        if (this$sumFee == null ? other$sumFee != null : !this$sumFee.equals(other$sumFee)) return false;
        final Object this$answerMap = this.getAnswerMap();
        final Object other$answerMap = other.getAnswerMap();
        if (this$answerMap == null ? other$answerMap != null : !this$answerMap.equals(other$answerMap)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ActivityPrintDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $activityName = this.getActivityName();
        result = result * PRIME + ($activityName == null ? 43 : $activityName.hashCode());
        final Object $userInfoList = this.getUserInfoList();
        result = result * PRIME + ($userInfoList == null ? 43 : $userInfoList.hashCode());
        final Object $gender = this.getGender();
        result = result * PRIME + ($gender == null ? 43 : $gender.hashCode());
        final Object $roomInfoList = this.getRoomInfoList();
        result = result * PRIME + ($roomInfoList == null ? 43 : $roomInfoList.hashCode());
        final Object $taxNo = this.getTaxNo();
        result = result * PRIME + ($taxNo == null ? 43 : $taxNo.hashCode());
        final Object $note = this.getNote();
        result = result * PRIME + ($note == null ? 43 : $note.hashCode());
        final Object $notes = this.getNotes();
        result = result * PRIME + ($notes == null ? 43 : $notes.hashCode());
        final Object $feeInfoList = this.getFeeInfoList();
        result = result * PRIME + ($feeInfoList == null ? 43 : $feeInfoList.hashCode());
        final Object $sumFee = this.getSumFee();
        result = result * PRIME + ($sumFee == null ? 43 : $sumFee.hashCode());
        final Object $answerMap = this.getAnswerMap();
        result = result * PRIME + ($answerMap == null ? 43 : $answerMap.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ActivityPrintDto(activityName=" + this.getActivityName() + ", userInfoList=" + this.getUserInfoList() + ", gender=" + this.getGender() + ", roomInfoList=" + this.getRoomInfoList() + ", taxNo=" + this.getTaxNo() + ", note=" + this.getNote() + ", notes=" + this.getNotes() + ", feeInfoList=" + this.getFeeInfoList() + ", sumFee=" + this.getSumFee() + ", answerMap=" + this.getAnswerMap() + ")";
    }
}
