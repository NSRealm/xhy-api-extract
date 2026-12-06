package com.shy.db.spi.point;

/**
 * 积分导入时手机号匹配到的用户/会员标识。
 */
public class PointImportUserMatchBo {

    private Long userId;
    private Long memberId;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getMemberId() {
        return memberId;
    }

    public void setMemberId(Long memberId) {
        this.memberId = memberId;
    }
}
