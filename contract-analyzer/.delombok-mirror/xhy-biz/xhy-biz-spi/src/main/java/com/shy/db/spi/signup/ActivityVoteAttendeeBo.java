package com.shy.db.spi.signup;

import java.util.Date;

/**
 * 活动参会代表行 BO —— 报名域返回给表决/活动域的最小字段子集。
 * <p>dedupeKey 由报名域按会员口径算好：个人会员=会员，单位会员=单位会员身份（缺失退化为报名单位）。</p>
 */
public class ActivityVoteAttendeeBo {

    /** 报名行主键（xhy_sign_up_user.id），排查数据/关联其他报名表时用 */
    private Long signUserId;

    /** 代表本人用户 ID（表决人） */
    private Long userId;

    /** 去重键：同一会员只能产生一张票 */
    private String dedupeKey;

    /** 是否单位指定的参会代表（true=单位代表；false=个人会员本人） */
    private Boolean companyDelegate;

    /** 报名时间（同一会员多条时取最近一条作为保留依据） */
    private Date registrationTime;

    /** 报名人姓名（快照） */
    private String userName;

    /** 报名人手机号（快照） */
    private String mobile;

    /** 报名单位名称（快照，单位代表时有值） */
    private String companyName;

    /** 会员等级名称（按报名行 member_id 取，为空按 company_id 兜底，来自 xhy_member.job_name） */
    private String memberLevelName;

    public Long getSignUserId() {
        return signUserId;
    }

    public ActivityVoteAttendeeBo signUserId(Long signUserId) {
        this.signUserId = signUserId;
        return this;
    }

    public Long getUserId() {
        return userId;
    }

    public ActivityVoteAttendeeBo userId(Long userId) {
        this.userId = userId;
        return this;
    }

    public String getDedupeKey() {
        return dedupeKey;
    }

    public ActivityVoteAttendeeBo dedupeKey(String dedupeKey) {
        this.dedupeKey = dedupeKey;
        return this;
    }

    public Boolean getCompanyDelegate() {
        return companyDelegate;
    }

    public ActivityVoteAttendeeBo companyDelegate(Boolean companyDelegate) {
        this.companyDelegate = companyDelegate;
        return this;
    }

    public Date getRegistrationTime() {
        return registrationTime;
    }

    public ActivityVoteAttendeeBo registrationTime(Date registrationTime) {
        this.registrationTime = registrationTime;
        return this;
    }

    public String getUserName() {
        return userName;
    }

    public ActivityVoteAttendeeBo userName(String userName) {
        this.userName = userName;
        return this;
    }

    public String getMobile() {
        return mobile;
    }

    public ActivityVoteAttendeeBo mobile(String mobile) {
        this.mobile = mobile;
        return this;
    }

    public String getCompanyName() {
        return companyName;
    }

    public ActivityVoteAttendeeBo companyName(String companyName) {
        this.companyName = companyName;
        return this;
    }

    public String getMemberLevelName() {
        return memberLevelName;
    }

    public ActivityVoteAttendeeBo memberLevelName(String memberLevelName) {
        this.memberLevelName = memberLevelName;
        return this;
    }
}
