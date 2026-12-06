package com.shy.common.enums;

import cn.hutool.core.exceptions.ValidateException;

/**
 * @apiNote 列表表头类型配置的枚举
 */
public enum ListColumnTypeEnum {
    SIGNUP(1, "报名列表"), MEMBER(2, "会员列表"), USER(3, "用户列表"), EXPERT(4, "专家列表"), COMPANY(5, "单位列表"), PRACTITIONER(6, "从业列表"), COLLECT_INFO(7, "信息收集"), QUESTIONNAIRE(8, "问卷调查"), CERT(9, "证书"), DATA_REPORT(10, "数据上报"), CERT_ALL(11, "证书列表-全部"), DECLARE(12, "项目申报"), PC_WEB_MEMBER(13, "官网会员列表"), MEMBER_OFFER(14, "任职列表"), /**
     * 成绩列表。subType 约定为报名类型 type 值（考试=3 / 培训=2 / 继续教育=5，即 SignUpTypeEnum 的 type），
     * 而非自定义整数：成绩列表每种报名类型的报名表单与列配置相互独立，需按报名类型区分，
     * 由 ExamResultListColumnFormHandler 用 subType 定位报名表单。
     */
    EXAM_RESULT(15, "成绩列表"), DECLARE_MMS(16, "项目申报-MMS"), /**
     * 对公转账、服务订单没有表单字段，列来自静态配置，只控制显隐。
     */
    OFFLINE_PAY(17, "对公转账"), SERVICE_ORDER(18, "服务订单"), PRODUCT_LIB(19, "产品库"), /**
     * 专委会关注列表。字段池与会员列表同一套（subType 1 个人 / 2 单位），
     * 但配置独立存放，不再共用 listType=2 的会员列表配置（bug 8166）。
     */
    COMMITTEE_MEMBER(20, "专委会关注列表"), /**
     * 专家评分列表（console）。静态列独立于项目申报 listType=12，动态列仍取申报表字段，新表单字段默认不显示。
     */
    EXPERT_SCORE(21, "专家评分-管理端"), /**
     * 专家评审列表（MMS）。勾选与 21 分开存，新表单字段默认不显示。
     */
    EXPERT_SCORE_MMS(22, "专家评分-MMS");
    private final Integer type;
    private final String label;

    ListColumnTypeEnum(Integer type, String label) {
        this.type = type;
        this.label = label;
    }

    public static ListColumnTypeEnum getByType(Integer type) {
        for (ListColumnTypeEnum value : values()) {
            if (value.getType().equals(type)) {
                return value;
            }
        }
        throw new ValidateException("列表类型错误");
    }

    public Boolean needReturnFields() {
        // EXPERT：专家库的列池要"专家表单 + 该类型人员类型表单里只属于该类型的字段"，
        // 用表单 id 拼不出来（人员类型表单里与属人池同 key 的字段会和专家表单「个人信息」页上的重复），
        // 所以由 ExpertListColumnFormHandler 直接给字段列表
        return this == MEMBER || this == PC_WEB_MEMBER || this == EXPERT || this == COMMITTEE_MEMBER;
    }

    public Integer getType() {
        return this.type;
    }

    public String getLabel() {
        return this.label;
    }
}
