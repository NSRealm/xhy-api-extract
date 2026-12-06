package com.info.proofread;

public class ProofreadOperator {
    private Integer shId;
    private Long userId;
    private int adminBranch;
    private String operatorName;

    public Integer getShId() {
        return this.shId;
    }

    public Long getUserId() {
        return this.userId;
    }

    public int getAdminBranch() {
        return this.adminBranch;
    }

    public String getOperatorName() {
        return this.operatorName;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setAdminBranch(final int adminBranch) {
        this.adminBranch = adminBranch;
    }

    public void setOperatorName(final String operatorName) {
        this.operatorName = operatorName;
    }
}
