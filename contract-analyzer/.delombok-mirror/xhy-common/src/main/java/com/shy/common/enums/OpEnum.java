package com.shy.common.enums;

import java.util.Arrays;

/**
 * @author lxl
 * @Description 操作人枚举
 * @createTime 2024年03月13日 09:58:00
 */
public enum OpEnum {
    SYSTEM_ADMIN("administrators"), COMPANY_ADMIN("compAdmin"), PERSON("perSelf");
    private final String code;

    OpEnum(String code) {
        this.code = code;
    }

    public static boolean needAudit(String opUser, Integer subjectType) {
        if (subjectType == 1) {
            return PERSON.code.equals(opUser);
        }
        return !SYSTEM_ADMIN.code.equals(opUser);
    }

    public static boolean checkCode(String opUser) {
        String code = Arrays.stream(values()).map(OpEnum::getCode).filter(e -> e.equals(opUser)).findAny().orElse(null);
        return code != null;
    }

    public String getCode() {
        return this.code;
    }
}
