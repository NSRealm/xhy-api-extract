package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyActivityInfo;
import org.apache.ibatis.annotations.Param;

import java.util.Date;

public interface XhyActivityInfoMapper extends CustomerMapper<XhyActivityInfo> {

    /**
     * 更新免责声明、报名通告与取消报名须知（含置空）
     * @apiNote updateByPrimaryKeySelective 不会更新 null 字段，故当前端清空富文本时需显式写入 null
     */
    void updateDisclaimerAndNotice(@Param("id") Integer id,
                                   @Param("disclaimer") String disclaimer,
                                   @Param("registrationNotice") String registrationNotice,
                                   @Param("cancelNotice") String cancelNotice,
                                   @Param("updateTime") Date updateTime);
}