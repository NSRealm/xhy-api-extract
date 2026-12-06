package com.shy.db.dao;

import com.shy.common.bo.FormScoreBo;
import com.shy.common.dto.AutoCalcAggResult;
import com.shy.common.dto.FieldStatAnswer;
import com.shy.common.dto.FieldStatDto;
import com.shy.common.enums.StaticFieldPool;
import com.shy.common.vo.FormAnswerVo;
import com.shy.common.vo.SearchFieldVo;
import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyDeletedFormAnswer;
import com.shy.db.entity.XhyFormAnswer;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface XhyDeletedFormAnswerMapper extends CustomerMapper<XhyDeletedFormAnswer> {

}
