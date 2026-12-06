package com.shy.db.customMapper;

import com.shy.db.customMapper.provider.CustomerUpdateProvider;
import org.apache.ibatis.annotations.UpdateProvider;
import tk.mybatis.mapper.annotation.RegisterMapper;

import java.util.List;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/31
 */
@RegisterMapper
public interface CustomerUpdateMapper<T> {

    /**
     * 批量更新非null字段
     *
     * @param list
     * @return
     */
    @UpdateProvider(type = CustomerUpdateProvider.class, method = "dynamicSQL")
    void batchUpdateSelective(List<T> list);

    /**
     * 批量更新字段,会更新null
     *
     * @param list
     */
    @UpdateProvider(type = CustomerUpdateProvider.class, method = "dynamicSQL")
    void batchUpdate(List<T> list);

    /**
     * 根据主键逻辑删除
     *
     * @param id
     * @return
     */
    @UpdateProvider(type = CustomerUpdateProvider.class, method = "dynamicSQL")
    Integer logicDeleteById(Object id);

    /**
     * 根据主键逻辑删除
     *
     * @param ids
     * @return
     */
    @UpdateProvider(type = CustomerUpdateProvider.class, method = "dynamicSQL")
    Integer batchLogicDeleteByIds(Object[] ids);

    /**
     * 根据主键逻辑删除
     *
     * @param id
     * @return
     */
    @UpdateProvider(type = CustomerUpdateProvider.class, method = "dynamicSQL")
    void updateById(Object id, String colName, Object result);
}
