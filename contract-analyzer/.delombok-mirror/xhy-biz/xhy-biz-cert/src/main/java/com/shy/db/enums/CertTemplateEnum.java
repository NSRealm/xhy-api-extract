package com.shy.db.enums;

/**
 * @author lxl
 * @date 2022/9/6
 * @desc
 */
public enum CertTemplateEnum {

    /**
     * 竖版会员证书
     */
    MEMBER_CERT_HORIZONTAL(-1, "https://cdn.xiehuiyi.com/shy/mina/cert-temp/user_cert_temp_1.jpg"),
    /**
     * 普通证书，无模板
     */
    NORMAL_CERT(0, ""),
    /**
     * 横版会员证书
     */
    MEMBER_CERT_VERTICAL(1, "https://cdn.xiehuiyi.com/shy/mina/cert-temp/user_cert_temp_3.png"),
    /**
     * 职业技能证书
     */
    PROFESSIONAL_SKILLS(2, "https://cdn.xiehuiyi.com/shy/mina/cert-temp/user_cert_temp_2.png");

    private final Integer templateId;

    private final String templateUrl;

    CertTemplateEnum(Integer templateId, String templateUrl) {
        this.templateId = templateId;
        this.templateUrl = templateUrl;
    }

    /**
     * 返回给前端的templateId需要区分横版还是竖版
     *
     * @param type               证书类型 1企业证书 2人员证书
     * @param memberCertTemplate 协会设置的使用证书底版
     * @return
     */
    public static Integer getTemplateIdByCertType(Integer type, Integer memberCertTemplate) {
        Integer offset = type - 1;
        return ((memberCertTemplate >> offset) & 1) == 1 ? 1 : -1;
    }

    /**
     * 根据前端设置的值返回数据库保存的值
     *
     * @param memberCertTemplate 数据库保存的值
     * @param type               证书类型 1企业证书 2人员证书
     * @param template           前端设置的值 -1竖版 1横版
     * @return
     */
    public static Integer getMemberCertTemplate(Integer memberCertTemplate, Integer type, Integer template) {
        if (getTemplateIdByCertType(type, memberCertTemplate).equals(template)) {
            return memberCertTemplate;
        }
        int bit = template == 1 ? 1 : 0;
        int val = 1 << (type - 1);

        return bit == 0 ? memberCertTemplate - val : memberCertTemplate + val;
    }

    public static String getTemplateUrl(Integer templateId) {
        for (CertTemplateEnum value : values()) {
            if (value.templateId.equals(templateId)) {
                return value.templateUrl;
            }
        }
        return "";
    }

    public Integer getTemplateId() {
        return templateId;
    }

    public String getTemplateUrl() {
        return templateUrl;
    }

}
