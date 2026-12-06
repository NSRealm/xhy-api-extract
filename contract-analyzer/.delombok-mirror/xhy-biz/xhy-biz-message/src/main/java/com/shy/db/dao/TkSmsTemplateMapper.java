package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.TkSmsTemplate;
import com.shy.db.vo.ZpSmsTemplateForClose;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface TkSmsTemplateMapper extends CustomerMapper<TkSmsTemplate> {

    List<ZpSmsTemplateForClose> selectListForClose();
}