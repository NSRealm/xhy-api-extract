package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpMemberService;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ZpMemberServiceMapper extends CustomerMapper<ZpMemberService> {

    int getMaxSort(@Param("shId") Integer shId);

    void updateSortByDelete(@Param("shId") Integer shId, @Param("sortOrder") Integer sortOrder);

    /**
     * 更新会员服务信息，支持空值更新
     * 当adminId、receptionistGroupId为空时更新空值，其它不为空时更新
     * @param service 会员服务信息
     */
    void updateByIdWithNull(ZpMemberService service);
}
