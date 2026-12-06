package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyExpertApplyType;
import org.apache.ibatis.annotations.Mapper;

/**
 * 专家申请类型（xhy_expert_apply_type）。
 * 查询都是 sh_id + deleted（+ enable）的等值条件，统一走 ZPExample，不另写 XML。
 */
@Mapper
public interface XhyExpertApplyTypeMapper extends CustomerMapper<XhyExpertApplyType> {
}
