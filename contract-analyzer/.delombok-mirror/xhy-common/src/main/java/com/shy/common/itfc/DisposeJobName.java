package com.shy.common.itfc;

/**
 * 需统一处理会员职务名的实体类需要实现此接口
 */
public interface DisposeJobName {

    Long getUserId();

    String getJobName();

    void setJobName(String jobName);

    String getMemberName();

    void setMemberName(String memberName);

    void setUsername(String username);

    void setMobile(String mobile);

    default void setIdCard(String idCard) {
    }

    void setCompanyName(String companyName);

    String getCompanyName();

    default Long getMemberId() {
        return null;
    }
}
