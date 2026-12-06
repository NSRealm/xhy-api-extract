package com.shy.db.customMapper;

import com.shy.db.customMapper.provider.CustomerInsertProvider;
import org.apache.ibatis.annotations.InsertProvider;
import org.apache.ibatis.annotations.Options;
import tk.mybatis.mapper.annotation.RegisterMapper;

import java.util.List;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/31
 */
@RegisterMapper
public interface CustomerInsertMapper<T> {

    /**
     * 批量插入非空字段,主键自增,不返回自增主键
     *
     * @param list
     * @return
     */
    @Options(useGeneratedKeys = true,keyProperty = "list.id")
    @InsertProvider(type = CustomerInsertProvider.class, method = "dynamicSQL")
    int batchInsertSelective(List<T> list);

    /**
     * 批量插入非空字段,返回自增主键
     *
     * @param list
     * @return
     */
    @Options(useGeneratedKeys = true,keyProperty = "list.id")
    @InsertProvider(type = CustomerInsertProvider.class, method = "dynamicSQL")
    int batchInsertSelectiveWithReturnId(List<T> list);

    /**
     * 批量插入非空字段,自定义主键
     *
     * @param list
     * @return
     */
    @Options()
    @InsertProvider(type = CustomerInsertProvider.class, method = "dynamicSQL")
    int batchInsertSelectiveWithoutGeneratedKeys(List<T> list);

}
