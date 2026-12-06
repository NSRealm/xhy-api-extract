package com.shy.common.enums;

/**
 * @author lxl
 * @Description 审核记录枚举
 * @createTime 2023年05月08日 17:06:00
 */
public enum AuditSubjectOperateEnum {
    /**
     * 发布新闻
     */
    ARTICLE_ADD(1,1),
    /**
     * 审核新闻
     */
    ARTICLE_AUDIT(1,4),
     /**
     * 上传证书
     */
    CERT_ADD(2,1),
     /**
     * 编辑证书
     */
    CERT_UPDATE(2,2),
     /**
     * 删除证书
     */
    CERT_DELETE(2,3),
     /**
     * 审核证书
     */
    CERT_AUDIT(2,4),
    /**
     * 发布活动
     */
    ACTIVITY_ADD(3,1),
    /**
     * 发布活动
     */
    ACTIVITY_UPDATE(3,2),
    /**
     * 审核活动
     */
    ACTIVITY_AUDIT(3,4);

    private final Integer subjectType;

    /**
     * 操作，0新增 1审核
     */
    private final Integer operate;

    AuditSubjectOperateEnum(Integer subjectType, Integer operate) {
        this.subjectType = subjectType;
        this.operate = operate;
    }

    public Integer getSubjectType() {
        return subjectType;
    }

    public Integer getOperate() {
        return operate;
    }
}
