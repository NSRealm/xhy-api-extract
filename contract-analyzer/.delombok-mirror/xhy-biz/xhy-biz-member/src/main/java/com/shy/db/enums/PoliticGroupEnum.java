package com.shy.db.enums;

import java.util.ArrayList;
import java.util.List;

public enum PoliticGroupEnum {

    ZGDY("中共党员"),
    GQTU("共青团员"),
    MGHY("民革会员"),
    MMHY("民盟会员"),
    MJHY("民进会员"),
    MJHY2("民建会员"),
    NGMZDDY("农工民主党党员"),
    ZGDDY("致公党党员"),
    JSXSHY("九三学社会员"),
    TWMZZZTMMY("台湾民主自治同盟盟员"),
    QZ("群众"),
    OTHER("其他");


    private final String politicGroup;

    PoliticGroupEnum(String politicGroup) {
        this.politicGroup = politicGroup;
    }

    public static List<String> getAllPoliticGroup() {
        List<String> list = new ArrayList<>();
        for (PoliticGroupEnum value : values()) {
            list.add(value.politicGroup);
        }
        return list;
    }

    public String getPoliticGroup() {
        return politicGroup;
    }
}
