package com.shy.db.dto;

import com.shy.db.entity.XhySignUpUser;
import javax.persistence.Column;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;

/**
 * @author lxl
 * @Description 报名提交数据传输类
 * @createTime 2024年06月04日 09:56:00
 */
public class SignUpCommitDto {
    @NotNull(message = "shId不能为空")
    private Integer shId;
    @NotNull(message = "suId不能为空")
    private Long suId;
    private List<XhySignUpUser> signUpUsers;
    private List<MultiFeeDto> multiFees;
    private int codeNum;
    private int isLive;
    /**
     * 是否本人报名：1-本人报名，0-多人/代人报名，null-旧客户端兼容
     */
    private Integer selfRegister;
    private Long codeId;
    private Long shareUser;
    /**
     * MMS 站内报名入口标记，由 MMS Controller 设置；旧 WX/旧 mina 不传，用于兼容旧客户端的校验口径。
     */
    private Boolean mmsSelfService;

    public List<XhySignUpUser> getSignUpUsers() {
        return signUpUsers == null ? new ArrayList<>(0) : signUpUsers;
    }

    public List<MultiFeeDto> getMultiFees() {
        return multiFees == null ? new ArrayList<>(0) : multiFees;
    }

    public SignUpCommitDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getSuId() {
        return this.suId;
    }

    public int getCodeNum() {
        return this.codeNum;
    }

    public int getIsLive() {
        return this.isLive;
    }

    /**
     * 是否本人报名：1-本人报名，0-多人/代人报名，null-旧客户端兼容
     */
    public Integer getSelfRegister() {
        return this.selfRegister;
    }

    public Long getCodeId() {
        return this.codeId;
    }

    public Long getShareUser() {
        return this.shareUser;
    }

    /**
     * MMS 站内报名入口标记，由 MMS Controller 设置；旧 WX/旧 mina 不传，用于兼容旧客户端的校验口径。
     */
    public Boolean getMmsSelfService() {
        return this.mmsSelfService;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setSuId(final Long suId) {
        this.suId = suId;
    }

    public void setSignUpUsers(final List<XhySignUpUser> signUpUsers) {
        this.signUpUsers = signUpUsers;
    }

    public void setMultiFees(final List<MultiFeeDto> multiFees) {
        this.multiFees = multiFees;
    }

    public void setCodeNum(final int codeNum) {
        this.codeNum = codeNum;
    }

    public void setIsLive(final int isLive) {
        this.isLive = isLive;
    }

    /**
     * 是否本人报名：1-本人报名，0-多人/代人报名，null-旧客户端兼容
     */
    public void setSelfRegister(final Integer selfRegister) {
        this.selfRegister = selfRegister;
    }

    public void setCodeId(final Long codeId) {
        this.codeId = codeId;
    }

    public void setShareUser(final Long shareUser) {
        this.shareUser = shareUser;
    }

    /**
     * MMS 站内报名入口标记，由 MMS Controller 设置；旧 WX/旧 mina 不传，用于兼容旧客户端的校验口径。
     */
    public void setMmsSelfService(final Boolean mmsSelfService) {
        this.mmsSelfService = mmsSelfService;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SignUpCommitDto)) return false;
        final SignUpCommitDto other = (SignUpCommitDto) o;
        if (!other.canEqual((Object) this)) return false;
        if (this.getCodeNum() != other.getCodeNum()) return false;
        if (this.getIsLive() != other.getIsLive()) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$suId = this.getSuId();
        final Object other$suId = other.getSuId();
        if (this$suId == null ? other$suId != null : !this$suId.equals(other$suId)) return false;
        final Object this$selfRegister = this.getSelfRegister();
        final Object other$selfRegister = other.getSelfRegister();
        if (this$selfRegister == null ? other$selfRegister != null : !this$selfRegister.equals(other$selfRegister)) return false;
        final Object this$codeId = this.getCodeId();
        final Object other$codeId = other.getCodeId();
        if (this$codeId == null ? other$codeId != null : !this$codeId.equals(other$codeId)) return false;
        final Object this$shareUser = this.getShareUser();
        final Object other$shareUser = other.getShareUser();
        if (this$shareUser == null ? other$shareUser != null : !this$shareUser.equals(other$shareUser)) return false;
        final Object this$mmsSelfService = this.getMmsSelfService();
        final Object other$mmsSelfService = other.getMmsSelfService();
        if (this$mmsSelfService == null ? other$mmsSelfService != null : !this$mmsSelfService.equals(other$mmsSelfService)) return false;
        final Object this$signUpUsers = this.getSignUpUsers();
        final Object other$signUpUsers = other.getSignUpUsers();
        if (this$signUpUsers == null ? other$signUpUsers != null : !this$signUpUsers.equals(other$signUpUsers)) return false;
        final Object this$multiFees = this.getMultiFees();
        final Object other$multiFees = other.getMultiFees();
        if (this$multiFees == null ? other$multiFees != null : !this$multiFees.equals(other$multiFees)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SignUpCommitDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        result = result * PRIME + this.getCodeNum();
        result = result * PRIME + this.getIsLive();
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $suId = this.getSuId();
        result = result * PRIME + ($suId == null ? 43 : $suId.hashCode());
        final Object $selfRegister = this.getSelfRegister();
        result = result * PRIME + ($selfRegister == null ? 43 : $selfRegister.hashCode());
        final Object $codeId = this.getCodeId();
        result = result * PRIME + ($codeId == null ? 43 : $codeId.hashCode());
        final Object $shareUser = this.getShareUser();
        result = result * PRIME + ($shareUser == null ? 43 : $shareUser.hashCode());
        final Object $mmsSelfService = this.getMmsSelfService();
        result = result * PRIME + ($mmsSelfService == null ? 43 : $mmsSelfService.hashCode());
        final Object $signUpUsers = this.getSignUpUsers();
        result = result * PRIME + ($signUpUsers == null ? 43 : $signUpUsers.hashCode());
        final Object $multiFees = this.getMultiFees();
        result = result * PRIME + ($multiFees == null ? 43 : $multiFees.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SignUpCommitDto(shId=" + this.getShId() + ", suId=" + this.getSuId() + ", signUpUsers=" + this.getSignUpUsers() + ", multiFees=" + this.getMultiFees() + ", codeNum=" + this.getCodeNum() + ", isLive=" + this.getIsLive() + ", selfRegister=" + this.getSelfRegister() + ", codeId=" + this.getCodeId() + ", shareUser=" + this.getShareUser() + ", mmsSelfService=" + this.getMmsSelfService() + ")";
    }
}
