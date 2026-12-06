package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpChamberSessionSetting;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author jwb
 */
@Mapper
public interface ZpChamberSessionSettingMapper extends CustomerMapper<ZpChamberSessionSetting> {
}