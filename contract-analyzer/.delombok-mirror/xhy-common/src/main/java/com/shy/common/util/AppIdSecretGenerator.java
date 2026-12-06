package com.shy.common.util;

import cn.hutool.core.util.RandomUtil;

/**
 * @author lxl
 * @Description appId/secret生成器
 * @createTime 2023年12月22日 12:07:00
 */
public class AppIdSecretGenerator {

    public static String genAppId() {
        return "xhy" + RandomUtil.randomString(15);
    }

    public static String genSecret() {
        return RandomUtil.randomString(32);
    }

}
