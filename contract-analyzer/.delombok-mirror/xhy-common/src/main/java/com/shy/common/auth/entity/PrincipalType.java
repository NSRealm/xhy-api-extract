package com.shy.common.auth.entity;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author lxl
 * @Description TODO
 * @createTime 2025年09月10日 10:31:00
 */
public enum PrincipalType {
    ADMIN(1), USER(2), LOGIN(3), COMPANY(5);
    private final Integer type;

    PrincipalType(Integer type) {
        this.type = type;
    }

    private static final Map<Integer, PrincipalType> map;

    static {
        map = Arrays.stream(values()).collect(Collectors.toMap(PrincipalType::getType, v -> v));
    }

    public static PrincipalType getByType(Integer principalType) {
        return map.get(principalType);
    }

    public Integer getType() {
        return this.type;
    }
}
