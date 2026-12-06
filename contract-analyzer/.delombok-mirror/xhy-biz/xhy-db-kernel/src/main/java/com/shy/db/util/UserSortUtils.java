package com.shy.db.util;

/**
 * 用于用户排序，解决嘉宾无排序号，老乡排序号为0，他们的排序在会员之上
 *
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/11/25
 */
public class UserSortUtils {

    public static int userSort(Integer thisSort, Integer otherSort) {
        if (thisSort != null && otherSort == null) {
            return -1;
        }
        if (thisSort == null && otherSort != null) {
            return 1;
        }
        if (thisSort == null) {
            return 0;
        }
        if (thisSort == 0) {
            return otherSort;
        }
        if (otherSort == 0) {
            return -thisSort;
        }
        return thisSort - otherSort;
    }
}
