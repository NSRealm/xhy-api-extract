package com.shy.db.vo;

import com.shy.common.bo.UserBo;
import java.util.HashMap;

/**
 * 发送消息功能中，用 Excel 消息模板发送时解析 Excel 用到的对象。
 */
public class MessageExcelTemplateVo {
    /**
     * 查询到的系统用户信息
     */
    private UserBo userInfo;
    /**
     * 从 Excel 表中读取的映射字段信息：表头 -&gt; 值
     */
    private HashMap<String, String> excelUserInfo;

    /**
     * 查询到的系统用户信息
     */
    public UserBo getUserInfo() {
        return this.userInfo;
    }

    /**
     * 从 Excel 表中读取的映射字段信息：表头 -&gt; 值
     */
    public HashMap<String, String> getExcelUserInfo() {
        return this.excelUserInfo;
    }

    /**
     * 查询到的系统用户信息
     */
    public void setUserInfo(final UserBo userInfo) {
        this.userInfo = userInfo;
    }

    /**
     * 从 Excel 表中读取的映射字段信息：表头 -&gt; 值
     */
    public void setExcelUserInfo(final HashMap<String, String> excelUserInfo) {
        this.excelUserInfo = excelUserInfo;
    }
}
