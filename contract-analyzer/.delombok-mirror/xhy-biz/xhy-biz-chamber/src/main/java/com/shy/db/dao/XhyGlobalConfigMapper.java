package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyGlobalConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import tk.mybatis.mapper.additional.update.force.UpdateByPrimaryKeySelectiveForceMapper;

import java.util.Date;

@Mapper
public interface XhyGlobalConfigMapper extends CustomerMapper<XhyGlobalConfig>,
        UpdateByPrimaryKeySelectiveForceMapper<XhyGlobalConfig> {
    /**
     * 通用更新排除此字段，避免其他配置的整行更新覆盖常用清单（SQL 见 XhyGlobalConfigMapper.xml）。
     */
    int updateCommonMenuRouteIds(@Param("shId") Integer shId, @Param("routeIdsJson") String routeIdsJson);

    /**
     * 单独更新「任职申请的会籍缴费限制」，payedTo 传 null 表示清除限制；
     * 不走 updateByPrimaryKeySelective（null 写不进去），也不整行更新其它配置（SQL 见 XML）。
     */
    int updateOfferApplyPayedTo(@Param("shId") Integer shId, @Param("payedTo") Date payedTo);
}
