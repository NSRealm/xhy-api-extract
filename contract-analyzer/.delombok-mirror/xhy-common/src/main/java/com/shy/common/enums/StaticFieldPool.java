package com.shy.common.enums;

import cn.hutool.core.util.StrUtil;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author lxl
 * @Description 默认字段池
 * @createTime 2024年08月28日 11:04:00
 */
public enum StaticFieldPool {
    USERNAME(201909180000L, "username", SubjectEnum.PERSON_FIELD_FORM), MOBILE(201909180001L, "mobile", SubjectEnum.PERSON_FIELD_FORM), COMPANY_JOB(201909180003L, "companyJob", SubjectEnum.PERSON_FIELD_FORM), GENDER(201909180004L, "gender", SubjectEnum.PERSON_FIELD_FORM), BIRTHDAY(201909180005L, "birthday", SubjectEnum.PERSON_FIELD_FORM), NATION(201909180006L, "nation", SubjectEnum.PERSON_FIELD_FORM), NATIVE_CODE(201909180007L, "nativeCode", SubjectEnum.PERSON_FIELD_FORM), EDUCATION(201909180008L, "education", SubjectEnum.PERSON_FIELD_FORM), POLITIC_GROUP(201909180009L, "politicGroup", SubjectEnum.PERSON_FIELD_FORM), ID_CARD(201909180010L, "idCard", SubjectEnum.PERSON_FIELD_FORM), SOCIAL_DUTY(201909180011L, "socialDuty", SubjectEnum.PERSON_FIELD_FORM), INTEREST(201909180012L, "interest", SubjectEnum.PERSON_FIELD_FORM), FAX(201909180013L, "fax", SubjectEnum.PERSON_FIELD_FORM), TELEPHONE(201909180014L, "telephone", SubjectEnum.PERSON_FIELD_FORM), EMAIL(201909180015L, "email", SubjectEnum.PERSON_FIELD_FORM), ZIP_CODE(201909180016L, "zipCode", SubjectEnum.PERSON_FIELD_FORM), ADDRESS(201909180017L, "address", SubjectEnum.PERSON_FIELD_FORM), BORN_PLACE(201909180018L, "bornPlace", SubjectEnum.PERSON_FIELD_FORM), COLLEGES(201909180019L, "colleges", SubjectEnum.PERSON_FIELD_FORM), PROFESSIONAL(201909180020L, "professional", SubjectEnum.PERSON_FIELD_FORM), WX_NO(201909180021L, "wxNo", SubjectEnum.PERSON_FIELD_FORM), QQ(201909180022L, "qq", SubjectEnum.PERSON_FIELD_FORM), ID_PHOTO(201909180023L, "idPhoto", SubjectEnum.PERSON_FIELD_FORM), ID_CARD_PIC_FRONT(201909180024L, "idCardPicFront", SubjectEnum.PERSON_FIELD_FORM), ID_CARD_PIC_BACK(201909180025L, "idCardPicBack", SubjectEnum.PERSON_FIELD_FORM), DEGREE(201909180026L, "degree", SubjectEnum.PERSON_FIELD_FORM), GRADUATE_TIME(201909180027L, "graduateTime", SubjectEnum.PERSON_FIELD_FORM), SPECIAL_STUDY(201909180028L, "specialStudy", SubjectEnum.PERSON_FIELD_FORM), ON_JOB(201909180029L, "onJob", SubjectEnum.PERSON_FIELD_FORM), SPECIAL_WORK(201909180030L, "specialWork", SubjectEnum.PERSON_FIELD_FORM), ENGLISH_NAME(201909180031L, "englishName", SubjectEnum.PERSON_FIELD_FORM), POSITIONAL_TITLES(201909180032L, "positionalTitles", SubjectEnum.PERSON_FIELD_FORM), OWN_AVATAR(201909180033L, "ownAvatar", SubjectEnum.PERSON_FIELD_FORM), USER_REGION(201909180034L, "userRegion", SubjectEnum.PERSON_FIELD_FORM), NICKNAME(201909180035L, "nickname", SubjectEnum.PERSON_FIELD_FORM), BANK_NO(201909180036L, "bankNo", SubjectEnum.PERSON_FIELD_FORM), BANK(201909180037L, "bank", SubjectEnum.PERSON_FIELD_FORM), COMPANY_NAME(201909181001L, "companyName", SubjectEnum.COMPANY_FIELD_FORM), COMPANY_TYPE(201909181002L, "companyType", SubjectEnum.COMPANY_FIELD_FORM), REGISTER_TIME(201909181003L, "registerTime", SubjectEnum.COMPANY_FIELD_FORM), LOGO_PIC(201909181004L, "logoPic", SubjectEnum.COMPANY_FIELD_FORM), CORP_NAME(201909181005L, "corpName", SubjectEnum.COMPANY_FIELD_FORM), CORP_MOBILE(201909181006L, "corpMobile", SubjectEnum.COMPANY_FIELD_FORM), CORP_ID_CARD(201909181007L, "corpIdCard", SubjectEnum.COMPANY_FIELD_FORM), CREDIT_CODE(201909181008L, "creditCode", SubjectEnum.COMPANY_FIELD_FORM), COMPANY_PHONE(201909181009L, "companyPhone", SubjectEnum.COMPANY_FIELD_FORM), MAIN_PRODUCT(2019091810010L, "mainProduct", SubjectEnum.COMPANY_FIELD_FORM), COMPANY_WEBSITE(201909181011L, "companyWebsite", SubjectEnum.COMPANY_FIELD_FORM), WX_PUBLIC_ACCOUNT(201909181012L, "wxPublicAccount", SubjectEnum.COMPANY_FIELD_FORM), PUBLIC_CHARITY(201909181013L, "publicCharity", SubjectEnum.COMPANY_FIELD_FORM), LISTED_CODE(201909181014L, "listedCode", SubjectEnum.COMPANY_FIELD_FORM), WORK_PLACE(201909181015L, "workPlace", SubjectEnum.COMPANY_FIELD_FORM), INDUSTRY_IDS(201909181016L, "industryIds", SubjectEnum.COMPANY_FIELD_FORM), TOTAL_ASSETS(201909181017L, "totalAssets", SubjectEnum.COMPANY_FIELD_FORM), YEAR_SALE(201909181018L, "yearSale", SubjectEnum.COMPANY_FIELD_FORM), YEAR_TAXES(201909181019L, "yearTaxes", SubjectEnum.COMPANY_FIELD_FORM), TOTAL_STAFF(201909181020L, "totalStaff", SubjectEnum.COMPANY_FIELD_FORM), BUSINESS_LICENSE(201909181021L, "businessLicense", SubjectEnum.COMPANY_FIELD_FORM), REGISTER_FUND(201909181022L, "registerFund", SubjectEnum.COMPANY_FIELD_FORM), COMPANY_PRODUCT(201909181023L, "companyProduct", SubjectEnum.COMPANY_FIELD_FORM), COMPANY_BRIEF(201909181024L, "companyBrief", SubjectEnum.COMPANY_FIELD_FORM), PUBLICITY_MATERIAL(201909181025L, "publicityMaterial", SubjectEnum.COMPANY_FIELD_FORM), BRANCH_ID(201909182000L, "branchId", SubjectEnum.MEMBER_FIELD_FORM), JOB_ID(201909182001L, "jobId", SubjectEnum.MEMBER_FIELD_FORM), MEMBER_NO(201909182002L, "memberNo", SubjectEnum.MEMBER_FIELD_FORM), JOIN_TIME(201909182003L, "joinTime", SubjectEnum.MEMBER_FIELD_FORM), EXPIRE_TIME(201909182004L, "expireTime", SubjectEnum.MEMBER_FIELD_FORM), COMMITTEES(201909182005L, "committees", SubjectEnum.MEMBER_FIELD_FORM), MEMBER_REGION_CODE(201909182006L, "memberRegionCode", SubjectEnum.MEMBER_FIELD_FORM), APPLY_JOB(201909182007L, "applyJob", SubjectEnum.MEMBER_FIELD_FORM), REFERENCE_NAME(201909182008L, "referenceName", SubjectEnum.MEMBER_FIELD_FORM), REFERENCE_MOBILE(201909182009L, "referenceMobile", SubjectEnum.MEMBER_FIELD_FORM), APPLY_SCAN_RESOURCE(201909182010L, "applyScanResource", SubjectEnum.MEMBER_FIELD_FORM), ATTACHMENT(201909182011L, "attachment", SubjectEnum.MEMBER_FIELD_FORM), NOTE(201909182012L, "note", SubjectEnum.MEMBER_FIELD_FORM), MEMBER_INTRODUCTION(201909182013L, "memberIntroduction", SubjectEnum.MEMBER_FIELD_FORM), PAYED_TO(201909182014L, "payedTo", SubjectEnum.MEMBER_FIELD_FORM), INTERNATIONAL_CODE(201909182015L, "internationalCode", SubjectEnum.MEMBER_FIELD_FORM), OFFER_JOB(201909182016L, "offerJob", SubjectEnum.MEMBER_FIELD_FORM), OFFER_BRANCH(201909182017L, "offerBranch", SubjectEnum.MEMBER_FIELD_FORM), CLASSIFICATION_ID_LIST(201909183001L, "classificationIdList", SubjectEnum.EXPERT_FIELD_FORM), DECLARE_TIME(201909183002L, "declareTime", SubjectEnum.EXPERT_FIELD_FORM), DECLARE_SPECIAL(201909183003L, "declareSpecial", SubjectEnum.EXPERT_FIELD_FORM), SPECIALTY(201909183005L, "specialty", SubjectEnum.EXPERT_FIELD_FORM), WORK_YEARS(201909183006L, "workYears", SubjectEnum.EXPERT_FIELD_FORM), QUALIFICATION(201909183007L, "qualification", SubjectEnum.EXPERT_FIELD_FORM), WORK_EXPERIENCE(201909183008L, "workExperience", SubjectEnum.EXPERT_FIELD_FORM), PERFORMANCE_RESULTS(201909183009L, "performanceResults", SubjectEnum.EXPERT_FIELD_FORM), AWARD_RECORD(201909183010L, "awardRecord", SubjectEnum.EXPERT_FIELD_FORM), TREATISE(201909183011L, "treatise", SubjectEnum.EXPERT_FIELD_FORM), APPENDIX(201909183012L, "appendix", SubjectEnum.EXPERT_FIELD_FORM), EXPERT_NO(201909183013L, "expertNo", SubjectEnum.EXPERT_FIELD_FORM), BRIEF_INTRODUCTION(201909183014L, "briefIntroduction", SubjectEnum.EXPERT_FIELD_FORM), CERT_NO(201909184001L, "certNo", SubjectEnum.CERT), AWARD_SOURCE(201909184002L, "awardSource", SubjectEnum.CERT), AWARD_TIME(201909184003L, "awardTime", SubjectEnum.CERT), CERT_IMG(201909184005L, "certImg", SubjectEnum.CERT), CERT_LEVEL(201909184006L, "certLevel", SubjectEnum.CERT), /**
     * 证书小程序二维码，不在表单字段里，数据来源 zp_member_cert.qr_code
     */
    CERT_QR_CODE(201909184007L, "qrCode", SubjectEnum.CERT), COMPANY_ID(201909185001L, "companyId", SubjectEnum.PRACTITIONER_REGISTRATION), REGISTRATION_NO(201909185002L, "registrationNo", SubjectEnum.PRACTITIONER_REGISTRATION), REGISTRATION_TIME(201909185003L, "registrationTime", SubjectEnum.PRACTITIONER_REGISTRATION), REGISTRATION_TYPE(201909185005L, "registrationType", SubjectEnum.PRACTITIONER_REGISTRATION), DEPART_TIME(201909185006L, "departTime", SubjectEnum.PRACTITIONER_REGISTRATION), /**
     * 产品库固化字段：官网展示依赖的字段落物理列，官网列表/详情直接读列，其余产品字段仍是可配置的表单字段
     */
    PRODUCT_NAME(201909186001L, "productName", SubjectEnum.PRODUCT_LIB), PRODUCT_NO(201909186002L, "productNo", SubjectEnum.PRODUCT_LIB), PRODUCT_IMAGE(201909186003L, "productImage", SubjectEnum.PRODUCT_LIB), PRODUCT_BRIEF(201909186004L, "productBrief", SubjectEnum.PRODUCT_LIB), PRODUCT_DESC(201909186005L, "productDesc", SubjectEnum.PRODUCT_LIB), PRODUCT_CATEGORY(201909186006L, "productCategory", SubjectEnum.PRODUCT_LIB), PRODUCT_INDUSTRY_IDS(201909186007L, "productIndustryIds", SubjectEnum.PRODUCT_LIB), PRODUCT_TECH_IDS(201909186008L, "productTechIds", SubjectEnum.PRODUCT_LIB);
    private final Long id;
    /**
     * 全局唯一不可重复
     */
    private final String fieldProperty;
    /**
     * @see SubjectEnum
     */
    private final SubjectEnum subjectType;
    public static final Map<String, StaticFieldPool> PROPERTY_MAP;
    public static final Map<String, Long> PROPERTY_ID_MAP;
    public static final Map<String, Long> CERT_PROPERTY_ID_MAP;
    public static final Map<Long, String> ID_PROPERTY_MAP;
    public static final List<String> USER_EDIT_FORBIDDEN_FIELD;

    static {
        PROPERTY_MAP = Arrays.stream(values()).collect(Collectors.toMap(StaticFieldPool::getFieldProperty, Function.identity()));
        PROPERTY_ID_MAP = Arrays.stream(values()).collect(Collectors.toMap(StaticFieldPool::getFieldProperty, StaticFieldPool::getId));
        ID_PROPERTY_MAP = Arrays.stream(values()).collect(Collectors.toMap(StaticFieldPool::getId, StaticFieldPool::getFieldProperty));
        USER_EDIT_FORBIDDEN_FIELD = Stream.of(BRANCH_ID, JOB_ID, PAYED_TO, EXPIRE_TIME, JOIN_TIME, APPLY_JOB).map(StaticFieldPool::getFieldProperty).collect(Collectors.toList());
        CERT_PROPERTY_ID_MAP = Stream.of(CERT_NO, AWARD_TIME, AWARD_SOURCE, CERT_LEVEL, USERNAME, COMPANY_NAME, WORK_PLACE, ID_CARD, EXPIRE_TIME).collect(Collectors.toMap(StaticFieldPool::getFieldProperty, StaticFieldPool::getId));
    }

    StaticFieldPool(Long id, String fieldProperty, SubjectEnum subjectType) {
        this.id = id;
        this.fieldProperty = fieldProperty;
        this.subjectType = subjectType;
    }

    public static List<String> statDisableField() {
        return Collections.singletonList(BRANCH_ID.fieldProperty);
    }

    public static boolean userEditForbidden(String fieldProperty) {
        return USER_EDIT_FORBIDDEN_FIELD.contains(fieldProperty);
    }

    /**
     * 敏感字段属性清单（脱敏判定用）：手机号/证件（含照片）/邮箱，以及**电话类**——
     * `telephone`（电话）、`companyPhone`（单位电话）、`fax`（传真）于 2026-09-30 按需求方要求补入，
     * 修掉"手机号已打码、单位电话没打码"的漏点（此前只有 mobile/corpMobile/referenceMobile）。
     */
    public static List<String> sensitiveField() {
        return Stream.of(MOBILE, ID_CARD, ID_CARD_PIC_BACK, ID_CARD_PIC_FRONT, ID_PHOTO, EMAIL, REFERENCE_MOBILE, CORP_MOBILE, TELEPHONE, COMPANY_PHONE, FAX).map(e -> e.fieldProperty).collect(Collectors.toList());
    }

    public String getColumnName() {
        if (Objects.equals(fieldProperty, MEMBER_REGION_CODE.getFieldProperty())) {
            return "region_code";
        }
        return StrUtil.toSymbolCase(fieldProperty, '_');
    }

    public String getTableName() {
        if (subjectType == SubjectEnum.MEMBER_FIELD_FORM) {
            return "xhy_member";
        }
        if (subjectType == SubjectEnum.COMPANY_FIELD_FORM) {
            return secTableField().contains(fieldProperty) ? "zp_company_content" : "xhy_company";
        }
        if (subjectType == SubjectEnum.PERSON_FIELD_FORM) {
            return "xhy_user";
        }
        if (subjectType == SubjectEnum.EXPERT_FIELD_FORM) {
            return "zp_expert_info";
        }
        if (subjectType == SubjectEnum.CERT) {
            return "zp_member_cert";
        }
        if (subjectType == SubjectEnum.PRODUCT_LIB) {
            return "xhy_product_lib";
        }
        return "xhy_practitioner_registration";
    }

    /**
     * 拆分的副表字段
     */
    private Set<String> secTableField() {
        return Stream.of(COMPANY_BRIEF, PUBLICITY_MATERIAL, COMPANY_PRODUCT).map(StaticFieldPool::getFieldProperty).collect(Collectors.toSet());
    }

    /**
     * 无需更新主体表的字段
     */
    public static Set<String> ignoreTableField() {
        return Stream.of(BORN_PLACE, NATION, EDUCATION, COLLEGES, INTEREST, ZIP_CODE, ID_CARD_PIC_FRONT, BANK, BANK_NO, ID_CARD_PIC_BACK, DEGREE, GRADUATE_TIME, SPECIAL_STUDY, ON_JOB, OFFER_JOB, OFFER_BRANCH).map(StaticFieldPool::getFieldProperty).collect(Collectors.toSet());
    }

    public static Set<String> updateBizValue() {
        return Stream.of(REGISTRATION_TYPE, COMPANY_ID, MEMBER_REGION_CODE, BRANCH_ID, NATIVE_CODE, USER_REGION, APPLY_JOB, GENDER, INTERNATIONAL_CODE).map(StaticFieldPool::getFieldProperty).collect(Collectors.toSet());
    }

    public static Long getIdByFieldProperty(String fieldProperty) {
        return PROPERTY_ID_MAP.getOrDefault(fieldProperty, 0L);
    }

    public static String getFieldPropertyById(Long id) {
        return ID_PROPERTY_MAP.get(id);
    }

    public static List<String> bizFields() {
        return Stream.of(COMPANY_NAME, JOB_ID, COMMITTEES, INDUSTRY_IDS, CLASSIFICATION_ID_LIST, WORK_PLACE).map(StaticFieldPool::getFieldProperty).collect(Collectors.toList());
    }

    public static List<String> checkFields() {
        return Stream.of(MOBILE, MEMBER_NO).map(StaticFieldPool::getFieldProperty).collect(Collectors.toList());
    }

    public Long getId() {
        return this.id;
    }

    /**
     * 全局唯一不可重复
     */
    public String getFieldProperty() {
        return this.fieldProperty;
    }

    /**
     * @see SubjectEnum
     */
    public SubjectEnum getSubjectType() {
        return this.subjectType;
    }
}
