package com.shy.common.enums;

import cn.hutool.core.exceptions.ValidateException;

/**
 * @desc 系统功能主体枚举
 */
public enum SubjectEnum {
    ACTIVITY(1, "其他活动报名表单"), ACTIVITY_LIVE(2, "现场活动报名表单"), TRAINING_EXAM(3, "考试培训报名表单"), SIGN_UP(4, "考试培训报名表单"), QUESTIONNAIRE_NORMAL(7, "普通问卷"), QUESTIONNAIRE_VISIT(8, "走访问卷"), INFORMATION_COLLECT(9, "信息收集"), EXPERT_APPLY(10, "专家申请"), MEMBER_SERVICE(12, "服务窗口"), SUBMISSION_WORKS(13, "作品投稿"), EXHIBITION(15, "展会申请表单"), CERT(16, "证书"), INFO_QUERY(17, "信息查询"), OA_PROCESS_FORM(18, "oa流程表单"), INVOICE_COMPANY_NORMAL(19, "单位普票"), INVOICE_COMPANY_SPECIAL(20, "单位专票"), INVOICE_PERSON_NORMAL(21, "个人普票"), INVOICE_RECEIVER(22, "发票接收"), MEMBER_FIELD_FORM(24, "会员信息"), MEMBER_OFFER_FORM(24, "任职信息"), COMPANY_FIELD_FORM(25, "单位信息"), PERSON_FIELD_FORM(26, "个人信息"), DELEGATE_FIELD_FORM(26, "代表人信息"), CONTACT_FIELD_FORM(27, "联络人信息"), EXPERT_FIELD_FORM(28, "专家信息"), 
    //----------------项目申报表单--------------------
    PROJECT_DECL_COMPANY(4, "申报单位"), PROJECT_DECL_PERSON(5, "申报人员"), 
    //项目类型的申报信息
    PROJECT_DECL_MATERIAL(6, "申报信息"), 
    //人才类型的申报信息
    DECLARE_PERSON_FORM(29, "申报信息"), 
    //团体类型的申报信息
    DECLARE_COMPANY_FORM(30, "申报信息"), USER_IMPROVE_FORM(31, "完善个人信息"), FOLLOW_FORM(32, "跟进信息"), ACTIVITY_DOC(33, "活动文档"), CLASSIFICATION(34, "分类"), CERT_COMPANY(35, "单位证书"), CERT_PERSONAL(36, "个人证书"), CERT_CREDIT(37, "学分证书"), PRACTITIONER_USER(38, "从业人员"), PRACTITIONER_COMPANY(39, "执业机构"), PRACTITIONER_REGISTRATION(40, "执业登记"), PRACTITIONER_EVALUATION(41, "从业评价"), DATA_REPORT(42, "数据上报"), PRACTITIONER_AUDIT(43, "机构年审"), ACTIVITY_OFFLINE_TRAIN(44, "线下培训报名表单"), SKILL_CERTIFICATION(45, "职业技能认定报名表单"), PRODUCT_LIB(46, "产品库");
    private final int subjectType;
    private final String desc;

    SubjectEnum(int subjectType, String desc) {
        this.subjectType = subjectType;
        this.desc = desc;
    }

    public static SubjectEnum getByDesc(String desc) {
        SubjectEnum[] enums = values();
        for (SubjectEnum subjectEnum : enums) {
            if (subjectEnum.getDesc().equals(desc)) {
                return subjectEnum;
            }
        }
        throw new ValidateException("未知主体类型{}", desc);
    }

    public static Integer getTypeByDesc(String desc) {
        SubjectEnum[] enums = values();
        for (SubjectEnum subjectEnum : enums) {
            if (subjectEnum.getDesc().equals(desc)) {
                return subjectEnum.subjectType;
            }
        }
        return null;
    }

    public static SubjectEnum getByType(int type) {
        SubjectEnum[] enums = values();
        for (SubjectEnum subjectEnum : enums) {
            if (subjectEnum.getSubjectType() == (type)) {
                return subjectEnum;
            }
        }
        throw new ValidateException("未知主体类型{}", type);
    }

    public int getSubjectType() {
        return this.subjectType;
    }

    public String getDesc() {
        return this.desc;
    }
}
