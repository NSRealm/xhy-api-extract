package com.shy.db.enums;

public enum SetupAcceptanceStatusEnum {
    PASS("PASS"), FAIL("FAIL"), WARN("WARN"), MANUAL("MANUAL"), CONFIGURED("CONFIGURED"), NOT_CONFIGURED("NOT_CONFIGURED");
    private final String code;

    SetupAcceptanceStatusEnum(String code) {
        this.code = code;
    }

    public String getCode() {
        return this.code;
    }
}
