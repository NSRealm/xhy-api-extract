package com.shy.common.util;

/**
 * 版本号比较工具类
 *
 * @author jwb
 * @date 2022/8/9 12:11
 */
public final class VersionUtil {

    /**
     * 判断两个版本号的大小
     *
     * @param ver1 版本号1，例:2.5.6
     * @param ver2 版本号2，例：2.5.5.1
     * @return ver1大于ver2，返回1<br/>
     * ver1小于ver2，返回-1<br/>
     * ver1和ver2相等，返回0<br/>
     * 无法判断大小，返回-2
     */
    public static int compareVersion(String ver1, String ver2) {
        //无法判断版本号
        if (CommonUtil.isBlank(ver1) || CommonUtil.isBlank(ver2)) {
            return -2;
        }
        //版本号一样
        if (ver1.equals(ver2)) {
            return 0;
        }
        String[] versions1 = ver1.split("\\.");
        String[] versions2 = ver2.split("\\.");
        int length1 = versions1.length;
        int length2 = versions2.length;
        int length = Math.min(length1, length2);
        for (int i = 0; i < length; i++) {
            if (versions1[i].compareTo(versions2[i]) > 0) {
                return 1;
            } else if (versions1[i].compareTo(versions2[i]) < 0) {
                return -1;
            }
        }
        return length1 > length2 ? 1 : -1;
    }
}
