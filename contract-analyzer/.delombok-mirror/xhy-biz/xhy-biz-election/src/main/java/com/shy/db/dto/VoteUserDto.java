package com.shy.db.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import java.util.Date;

/**
 * @author lxl
 * @Description 表决记录
 * @createTime 2023年03月23日 10:42:00
 */
public class VoteUserDto {
    @ExcelProperty("姓名")
    private String username;
    @ExcelProperty("会员等级")
    private String jobName;
    @ExcelProperty("单位名称")
    private String companyName;
    @ExcelProperty("手机号")
    private String mobile;
    @ExcelProperty("表决时间")
    private Date createTime;
    @ExcelProperty("表决意见")
    private String voteNote;
    @ExcelProperty("表决结果")
    private String voteStatus;
    @ExcelProperty("手签图片")
    private byte[] signPic;

    public VoteUserDto() {
    }

    public String getUsername() {
        return this.username;
    }

    public String getJobName() {
        return this.jobName;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getMobile() {
        return this.mobile;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public String getVoteNote() {
        return this.voteNote;
    }

    public String getVoteStatus() {
        return this.voteStatus;
    }

    public byte[] getSignPic() {
        return this.signPic;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setVoteNote(final String voteNote) {
        this.voteNote = voteNote;
    }

    public void setVoteStatus(final String voteStatus) {
        this.voteStatus = voteStatus;
    }

    public void setSignPic(final byte[] signPic) {
        this.signPic = signPic;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof VoteUserDto)) return false;
        final VoteUserDto other = (VoteUserDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$voteNote = this.getVoteNote();
        final Object other$voteNote = other.getVoteNote();
        if (this$voteNote == null ? other$voteNote != null : !this$voteNote.equals(other$voteNote)) return false;
        final Object this$voteStatus = this.getVoteStatus();
        final Object other$voteStatus = other.getVoteStatus();
        if (this$voteStatus == null ? other$voteStatus != null : !this$voteStatus.equals(other$voteStatus)) return false;
        if (!java.util.Arrays.equals(this.getSignPic(), other.getSignPic())) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof VoteUserDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $voteNote = this.getVoteNote();
        result = result * PRIME + ($voteNote == null ? 43 : $voteNote.hashCode());
        final Object $voteStatus = this.getVoteStatus();
        result = result * PRIME + ($voteStatus == null ? 43 : $voteStatus.hashCode());
        result = result * PRIME + java.util.Arrays.hashCode(this.getSignPic());
        return result;
    }

    @Override
    public String toString() {
        return "VoteUserDto(username=" + this.getUsername() + ", jobName=" + this.getJobName() + ", companyName=" + this.getCompanyName() + ", mobile=" + this.getMobile() + ", createTime=" + this.getCreateTime() + ", voteNote=" + this.getVoteNote() + ", voteStatus=" + this.getVoteStatus() + ", signPic=" + java.util.Arrays.toString(this.getSignPic()) + ")";
    }
}
