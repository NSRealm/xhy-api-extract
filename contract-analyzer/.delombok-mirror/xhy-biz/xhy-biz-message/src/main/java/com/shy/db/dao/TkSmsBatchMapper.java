package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.TkSmsBatch;
import org.apache.ibatis.annotations.Mapper;

/**
 * 短信批次（zp_sms_batch）Mapper。
 * <p>批次的分页列表、按id取单条、落库都走通用 Mapper（ZPExample / insertSelective / updateByPrimaryKeySelective），
 * 无自定义 SQL，故 XML 只保留空的 mapper 骨架以与同域 Mapper 保持一致。</p>
 *
 * @author task4086
 */
@Mapper
public interface TkSmsBatchMapper extends CustomerMapper<TkSmsBatch> {
}
