package com.shy.db.enums;

import java.util.ArrayList;
import java.util.List;

public enum MmsRoutePathEnum {

    HOME("/home", 3, "首页", null),

    NEW("/new", 3, "信息发布", null),
    SPECIAL_FILE("/new/specialFile", 3, "文件库", "/new"),
    SUPPLY_DEMAND("/new/supplyDemand", 3, "供求信息", "/new"),

    INFO("/info", 3, "我的信息", null),
    PERSON_INFO("/info/managerInfo", 1, "个人信息", "/info"),
    MEMBER_SHIP("/info/memberShip", 3, "会费缴纳", "/info"),
    COMPANY_INFO("/info/companyInfo", 2, "单位信息", "/info"),
    MANAGER_INFO("/info/managerInfo", 2, "负责人信息", "/info"),
    CONTACT_INFO("/info/contactInfo", 2, "联系人信息", "/info"),

    COMPANY("/company",2, "我的单位", null),
    COMPANY_STAFF("/company/staff",2, "单位员工", "/company"),
//    COMPANY_PRODUCT("/company/product",2),

    CERT("/cert", 3, "我的证书", null),
    COMPANY_CERT("/cert/companyCert", 3, "单位证书", "/cert"),
    MEMBER_CERT("/cert/memberCert", 3, "个人证书", "/cert"),

    TRAIN("/train", 3, "在线培训", null),
    MY_COURSE("/train/mycourse", 3, "我的课程", "/train"),
    MT_EXAM("/train/myexam", 3, "我的考试", "/train"),

    PROJECT("/project", 3, "项目管理", null),

    /**
     * 项目申报记录
     */
    DECLARATION_LIST("/project/declarationList", 3, "项目申报", "/project"),

    /**
     * 专家评审
     */
    EXPERT_VIEW_LIST("/project/expertView", 3, "专家评审", "/project"),


    /**
     * 会员投稿
     */
    SUBMISSION("/submission", 3, "会员投稿", null);

    private final String path;

    private final Integer type;

    private final String name;

    private final String parentRoute;

    MmsRoutePathEnum(String path, Integer type, String name, String parentMenu) {
        this.path = path;
        this.type = type;
        this.name = name;
        this.parentRoute = parentMenu;
    }

    public static List<String> getAllPath() {
        List<String> list = new ArrayList<>();
        for (MmsRoutePathEnum value : values()) {
            list.add(value.path);
        }
        return list;
    }

    public static List<Integer> getTypeByPath(String path) {
        List<Integer> list = new ArrayList<>();
        for (MmsRoutePathEnum value : values()) {
            if (value.path.equals(path)) {
                list.add(value.type);
            }
        }
        return list;
    }

    public String getPath() {
        return path;
    }

    public Integer getType() {
        return type;
    }

    public String getName() {
        return name;
    }

    public String getParentRoute() {
        return parentRoute;
    }
}
