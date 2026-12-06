package com.shy.db.enums;

public enum SetupAcceptanceItemEnum {
    SITE_DATA_MIGRATION("site_data_migration", "原网站数据迁移", SetupAcceptanceCategoryEnum.SITE, "搭建时对栏目和文章数量进行检查"), DOMAIN_TRANSFER("domain_transfer", "域名是否需要转移", SetupAcceptanceCategoryEnum.SITE, "域名备案和域名解析平台不一致时，需要重新备案"), SSL_CERT("ssl_cert", "SSL证书配置", SetupAcceptanceCategoryEnum.SITE, "建议客户将域名托管到我们这里"), SITE_PAGE_CONFIG("site_page_config", "网站页面配置", SetupAcceptanceCategoryEnum.SITE, ""), SITE_CATEGORY("site_category", "网站栏目创建", SetupAcceptanceCategoryEnum.SITE, "注意如果是学会，那所有的栏目都改成学会动态之类的，注意命名"), BAIDU_STAT("baidu_stat", "百度统计", SetupAcceptanceCategoryEnum.SITE, "有网站提醒客户"), MINA_REGISTER_FILING("mina_register_filing", "小程序注册和备案", SetupAcceptanceCategoryEnum.MINA, "注意协会之前是否已经注册过小程序了，如果已经注册了就直接用以前的，否则会浪费300块钱的认证费"), WX_PAY("wx_pay", "微信支付开通", SetupAcceptanceCategoryEnum.MINA, "注意开通线下场景，并且开通native支付（用于mms支付）"), MINA_MINE_PAGE("mina_mine_page", "小程序我的页面配置", SetupAcceptanceCategoryEnum.MINA, "我的会员，我的发票，联系我们，我的参与，我的单位，我的订单，我的证书"), MINA_GZH_AUTH("mina_gzh_auth", "小程序授权和公众号授权", SetupAcceptanceCategoryEnum.MINA, ""), GZH_MENU("gzh_menu", "公众号菜单配置", SetupAcceptanceCategoryEnum.MINA, ""), BASIC_INFO("basic_info", "协会基本信息", SetupAcceptanceCategoryEnum.CONSOLE, "（名称、Logo、简介、一届多少年）"), ADMIN_ACCOUNT("admin_account", "管理员账号创建", SetupAcceptanceCategoryEnum.CONSOLE, ""), MEMBER_LEVEL_FEE("member_level_fee", "会员等级和会费标准设置", SetupAcceptanceCategoryEnum.CONSOLE, ""), OFFER_JOB("offer_job", "任职职务配置", SetupAcceptanceCategoryEnum.CONSOLE, ""), FIELD_CONFIG("field_config", "字段配置", SetupAcceptanceCategoryEnum.CONSOLE, "超管字段池配置，用户字段（个人，单位），会员字段（个人，单位），任职字段\n注意事项：\n1，姓名，手机号放最前面，任职统一叫任职机构和任职职务\n2，用户不能修改会员信息（譬如有效期，会员编号，会员等级等）\n3，用户默认不能修改自己的手机号\n4，单位会员默认不能修改负责人和代表人的手机号"), PERSONAL_MEMBER_APPLY_CONFIG("personal_member_apply_config", "个人入会申请配置", SetupAcceptanceCategoryEnum.CONSOLE, "个人入会申请表单字段数量大于0视为已配置"), COMPANY_MEMBER_APPLY_CONFIG("company_member_apply_config", "单位入会申请配置", SetupAcceptanceCategoryEnum.CONSOLE, "单位入会申请表单字段数量大于0视为已配置"), OFFER_APPLY_CONFIG("offer_apply_config", "任职申请配置", SetupAcceptanceCategoryEnum.CONSOLE, "任职申请表单字段数量大于0视为已配置"), OFFER_APPLY_ACCESS_TYPE("offer_apply_access_type", "任职申请类型与协会类型匹配", SetupAcceptanceCategoryEnum.CONSOLE, "学会默认只配置个人会员任职，行业协会默认只配置单位会员任职"), FEE_MODE("fee_mode", "缴费模式配置", SetupAcceptanceCategoryEnum.CONSOLE, "行业协会一般都是固定模式或者自然年模式，学会都是动态模式"), ORG_STRUCTURE("org_structure", "组织架构配置", SetupAcceptanceCategoryEnum.CONSOLE, ""), COUNCIL_CONFIG("council_config", "理事会配置", SetupAcceptanceCategoryEnum.CONSOLE, ""), PROCESS_CONFIG("process_config", "流程配置", SetupAcceptanceCategoryEnum.CONSOLE, "入会流程，任职申请流程（缴费节点必须设置成一次性节点）"), MEMBER_CERT_NO("member_cert_no", "会员编号和会员证书配置", SetupAcceptanceCategoryEnum.CONSOLE, ""), MEMBER_DATA_IMPORT("member_data_import", "会员数据导入", SetupAcceptanceCategoryEnum.CONSOLE, ""), MEMBER_TYPE_EXIST("member_type_exist", "协会会员类型", SetupAcceptanceCategoryEnum.CONSOLE, "");
    private final String code;
    private final String itemName;
    private final SetupAcceptanceCategoryEnum category;
    private final String note;

    SetupAcceptanceItemEnum(String code, String itemName, SetupAcceptanceCategoryEnum category, String note) {
        this.code = code;
        this.itemName = itemName;
        this.category = category;
        this.note = note;
    }

    public String getCode() {
        return this.code;
    }

    public String getItemName() {
        return this.itemName;
    }

    public SetupAcceptanceCategoryEnum getCategory() {
        return this.category;
    }

    public String getNote() {
        return this.note;
    }
}
