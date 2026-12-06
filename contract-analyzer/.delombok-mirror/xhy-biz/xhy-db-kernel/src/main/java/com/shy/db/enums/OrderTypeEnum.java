package com.shy.db.enums;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.enums.SystemMessageTypeEnum;

import java.util.Arrays;
import java.util.List;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/8/14
 */
public enum OrderTypeEnum {

    MEMBER_FEE(1, "会费缴纳"),
    DONATE(2, "活动捐款"),
    ACTIVITY_FEE(3, "活动报名"),
    CONSULT_FEE(4, "咨询费用"),
    TRAINING_FEE(5, "培训报名"),
    EXAMINATION_FEE(6, "考试报名"),
    MEMBER_APPLY(7, "入会申请"),
    CERT_APPLY(8, "证书申领"),
    EXHIBITION_FEE(9, "展会报名"),
    SIGN_FEE(10, "统一报名"),
    EXAMINATION_RESIT(11, "考试补考"),
    DECLARE_FEE(12, "项目申报"),
    CONTINUE_EDUCATION(13, "继续教育"),
    MEMBER_CHANGE_FEE(14, "会员变更缴费"),
    /**
     * 活动现场收款：扫活动收款码直接输入金额付款，不创建报名记录、不占票种
     */
    ACTIVITY_COLLECT(15, "活动现场收款");

    private final int orderType;
    private final String desc;

    OrderTypeEnum(int orderType, String desc) {
        this.orderType = orderType;
        this.desc = desc;
    }

    public static OrderTypeEnum getInstance(int orderType) {
        for (OrderTypeEnum value : values()) {
            if (value.getOrderType() == orderType) {
                return value;
            }
        }
        return MEMBER_FEE;
    }

    public static SystemMessageTypeEnum getSignAuditMsgByOrderType(Integer orderType) {
        OrderTypeEnum instance = getInstance(orderType);
        switch (instance) {
            case ACTIVITY_FEE:
                return SystemMessageTypeEnum.ACTIVITY_AUDIT;
            case EXAMINATION_FEE:
                return SystemMessageTypeEnum.EXAMINATION_AUDIT;
            case TRAINING_FEE:
                return SystemMessageTypeEnum.TRAINING_AUDIT;
            case EXHIBITION_FEE:
                return SystemMessageTypeEnum.EXHIBITION_AUDIT;
            default:
                return SystemMessageTypeEnum.EDUCATION_AUDIT;
        }
    }

    public String getDesc() {
        return desc;
    }

    public int getOrderType() {
        return orderType;
    }

    public static List<Integer> signUpOrderTypes() {
        return Arrays.asList(ACTIVITY_FEE.orderType, EXAMINATION_FEE.orderType, TRAINING_FEE.orderType, EXHIBITION_FEE.orderType);
    }

    public static Integer getOrderTypeBySignType(Integer signType) {
        switch (signType) {
            case 1:
                return ACTIVITY_FEE.orderType;
            case 2:
                return TRAINING_FEE.orderType;
            case 3:
                return EXAMINATION_FEE.orderType;
            case 4:
                return EXHIBITION_FEE.orderType;
            default:
                throw new ValidateException("未找到报名订单类型！");
        }
    }

}
