package com.shy.common.util;

import java.util.UUID;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/7/30
 */
public class UUIDGen {

    private UUIDGen() {
    }

    public static String getUUID() {
        return UUID.randomUUID().toString().replaceAll("-", "");
    }
}
