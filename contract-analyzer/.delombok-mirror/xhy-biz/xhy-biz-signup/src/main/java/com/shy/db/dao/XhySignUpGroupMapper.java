package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhySignUpGroup;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface XhySignUpGroupMapper extends CustomerMapper<XhySignUpGroup> {
    
    /**
     * 更新报名分组信息，支持空值更新
     * 当startBirthday、endBirthday为空时更新空值，其它不为空时更新
     * @param group 报名分组信息
     */
    void updateByIdWithNull(XhySignUpGroup group);
}