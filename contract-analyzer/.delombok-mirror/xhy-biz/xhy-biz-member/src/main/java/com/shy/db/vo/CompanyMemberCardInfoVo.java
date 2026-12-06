package com.shy.db.vo;

import java.util.List;

public class CompanyMemberCardInfoVo extends MemberCardInfoVo {
    /**
     * 单位 logo
     */
    private String logoPic;
    /**
     * 单位id
     */
    private Long companyId;
    /**
     * 单位名称
     */
    private String companyName;
    /**
     * 单位会员名片信息下的代表人和联系人信息
     */
    private List<MemberCardInfoUser> userList;


    public static class MemberCardInfoUser {
        private Long id;
        /**
         * 1 代表人 3 联络人
         */
        private Integer userType;
        /**
         * 姓名
         */
        private String username;
        /**
         * 单位职务
         */
        private String companyJob;
        /**
         * 手机号
         */
        private String mobile;

        public void setId(final Long id) {
            this.id = id;
        }

        public void setUserType(final Integer userType) {
            this.userType = userType;
        }

        public void setUsername(final String username) {
            this.username = username;
        }

        public void setCompanyJob(final String companyJob) {
            this.companyJob = companyJob;
        }

        public void setMobile(final String mobile) {
            this.mobile = mobile;
        }

        public Long getId() {
            return this.id;
        }

        public Integer getUserType() {
            return this.userType;
        }

        public String getUsername() {
            return this.username;
        }

        public String getCompanyJob() {
            return this.companyJob;
        }

        public String getMobile() {
            return this.mobile;
        }
    }

    /**
     * 单位 logo
     */
    public void setLogoPic(final String logoPic) {
        this.logoPic = logoPic;
    }

    /**
     * 单位id
     */
    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    /**
     * 单位名称
     */
    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    /**
     * 单位会员名片信息下的代表人和联系人信息
     */
    public void setUserList(final List<MemberCardInfoUser> userList) {
        this.userList = userList;
    }

    /**
     * 单位 logo
     */
    public String getLogoPic() {
        return this.logoPic;
    }

    /**
     * 单位id
     */
    public Long getCompanyId() {
        return this.companyId;
    }

    /**
     * 单位名称
     */
    public String getCompanyName() {
        return this.companyName;
    }

    /**
     * 单位会员名片信息下的代表人和联系人信息
     */
    public List<MemberCardInfoUser> getUserList() {
        return this.userList;
    }
}
