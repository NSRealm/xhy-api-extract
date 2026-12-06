package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpCosInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface ZpCosInfoMapper extends CustomerMapper<ZpCosInfo> {

    @Select("SELECT COALESCE(sum(storage_size),0) FROM zp_cos_info WHERE sh_id = #{shId}")
    Float getCosFileSizeByShId(Integer shId);

    void batchUpdateCommonlyUsedFile(@Param("shId") Integer shId, @Param("ids") List<Integer> ids);

    @Update("UPDATE zp_cos_info SET remark = #{remark}, update_time = now() WHERE id = #{id}")
    void updateRemark(Integer id, String remark);

}
