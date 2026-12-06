package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyApplyTemplate;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface XhyApplyTemplateMapper extends CustomerMapper<XhyApplyTemplate> {

    Integer getMaxSort(@Param("shId") Integer shId);

    /**
     * 清空业务关联 id
     * @param id 模板 id
     * @apiNote updateByPrimaryKeySelective 不会更新 null 字段，故当前端清空下拉时需显式清空
     */
    void cleanBizRefId(@Param("id") Long id);

    /**
     * 清空绑定的流程模板 id
     * @param id 模板 id
     * @apiNote updateByPrimaryKeySelective 不会更新 null 字段，切换非绑定类流程类型时需显式清空
     */
    void cleanProcessTemplateId(@Param("id") Long id);

}
