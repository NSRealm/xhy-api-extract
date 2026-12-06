package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.TkUserDepart;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface TkUserDepartMapper extends CustomerMapper<TkUserDepart> {

    /**
     * 查询退会列表
     * @param shId 协会id
     * @param keyword 关键字
     * @param branchId 分会id
     * @return
     */
    List<TkUserDepart> getList(int shId, String keyword, Integer branchId);

}
