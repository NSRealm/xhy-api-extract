package com.shy.db.bo;

import cn.hutool.core.map.BiMap;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * @author lxl
 * @date 2022/8/11
 * @desc
 */
public class MemberExportBo {

    private static final Map<String, String> DEFAULT_FIELDS = new LinkedHashMap<>();

    static {
        DEFAULT_FIELDS.put("会员类型", "memberType");
        DEFAULT_FIELDS.put("会员编号", "memberNo");
        DEFAULT_FIELDS.put("会员等级", "jobName");
        DEFAULT_FIELDS.put("入会时间", "joinTime");
        DEFAULT_FIELDS.put("有效期至", "expireTime");
        DEFAULT_FIELDS.put("已缴费至", "payedTo");
        DEFAULT_FIELDS.put("会员区域", "memberRegionCode");
        DEFAULT_FIELDS.put("备注信息", "note");
        DEFAULT_FIELDS.put("感兴趣的专委会", "committees");
        DEFAULT_FIELDS.put("单位名称", "companyName");
        DEFAULT_FIELDS.put("单位性质", "companyType");
        DEFAULT_FIELDS.put("单位LOGO", "logoPic");
        DEFAULT_FIELDS.put("法人姓名", "corpName");
        DEFAULT_FIELDS.put("法人身份证号", "corpIdCard");
        DEFAULT_FIELDS.put("法人手机", "corpMobile");
        DEFAULT_FIELDS.put("注册时间", "registerTime");
        DEFAULT_FIELDS.put("注册资金", "registerFund");
        DEFAULT_FIELDS.put("单位地址", "workPlace");
        DEFAULT_FIELDS.put("单位电话", "companyPhone");
        DEFAULT_FIELDS.put("所属行业", "industryTag");
        DEFAULT_FIELDS.put("产品品牌", "mainProduct");
        DEFAULT_FIELDS.put("总资产额", "totalAssets");
        DEFAULT_FIELDS.put("年营业额", "yearSale");
        DEFAULT_FIELDS.put("年纳税额", "yearTaxes");
        DEFAULT_FIELDS.put("单位网址", "companyWebsite");
        DEFAULT_FIELDS.put("公众号", "wxPublicAccount");
        DEFAULT_FIELDS.put("公益事业", "publicCharity");
        DEFAULT_FIELDS.put("统一社会信用代码", "creditCode");
        DEFAULT_FIELDS.put("上市代码", "listedCode");
        DEFAULT_FIELDS.put("代表人姓名", "username");
        DEFAULT_FIELDS.put("代表人性别", "gender");
        DEFAULT_FIELDS.put("代表人生日", "birthday");
        DEFAULT_FIELDS.put("代表人民族", "nation");
        DEFAULT_FIELDS.put("代表人籍贯", "nativePlace");
        DEFAULT_FIELDS.put("代表人出生地", "bornPlace");
        DEFAULT_FIELDS.put("代表人毕业院校", "colleges");
        DEFAULT_FIELDS.put("代表人学历", "education");
        DEFAULT_FIELDS.put("代表人专业方向", "professional");
        DEFAULT_FIELDS.put("代表人政治面貌", "politicGroup");
        DEFAULT_FIELDS.put("代表人社会职务", "socialDuty");
        DEFAULT_FIELDS.put("代表人身份证号", "idCard");
        DEFAULT_FIELDS.put("代表人单位职务", "companyJob");
        DEFAULT_FIELDS.put("代表人业余爱好", "interest");
        DEFAULT_FIELDS.put("代表人手机", "mobile");
        DEFAULT_FIELDS.put("代表人座机", "telephone");
        DEFAULT_FIELDS.put("代表人传真", "fax");
        DEFAULT_FIELDS.put("代表人E-mail", "email");
        DEFAULT_FIELDS.put("联系地址", "address");
        DEFAULT_FIELDS.put("代表人邮编", "zipCode");
        DEFAULT_FIELDS.put("申请职务", "applyJob");
        DEFAULT_FIELDS.put("主营业务", "companyProduct");
        DEFAULT_FIELDS.put("单位简介", "companyBrief");
//        DEFAULT_FIELDS.put("会员简介", "memberIntroduction");
        DEFAULT_FIELDS.put("推荐人", "referenceName");
        DEFAULT_FIELDS.put("推荐人电话", "referenceMobile");
        DEFAULT_FIELDS.put("申请表扫描件", "applyScanResource");
        DEFAULT_FIELDS.put("身份证照正面", "idCardPicFront");
        DEFAULT_FIELDS.put("身份证照反面", "idCardPicBack");
        DEFAULT_FIELDS.put("免冠寸照", "idPhoto");
        DEFAULT_FIELDS.put("营业执照", "businessLicense");
        DEFAULT_FIELDS.put("秘书处管理员", "adminName");
        DEFAULT_FIELDS.put("联系人", "contactName");
        DEFAULT_FIELDS.put("联系人职务", "contactJob");
        DEFAULT_FIELDS.put("联系人手机号", "contactMobile");
    }

    public static Map<String, String> getDefaultFields() {
        return new LinkedHashMap<>(DEFAULT_FIELDS);
    }

    public static BiMap<String, String> getBiMap() {
        return new BiMap<>(DEFAULT_FIELDS);
    }

    public static boolean hasCommitteesField(List<String> headers) {
        return headers.contains("感兴趣的专委会");
    }

    public static boolean hasCompanyContentField(List<String> headers) {
        return headers.contains("主营业务") || headers.contains("单位简介");
    }

    public static boolean hasExtendField(List<String> fields) {
        for (String field : fields) {
            if (!DEFAULT_FIELDS.containsKey(field)) {
                return true;
            }
        }
        return false;
    }

}
