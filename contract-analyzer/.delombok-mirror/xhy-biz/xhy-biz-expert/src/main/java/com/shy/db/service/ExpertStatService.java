package com.shy.db.service;

import com.shy.common.vo.FieldStatVo;
import com.shy.common.vo.SearchFieldVo;
import com.shy.db.entity.XhyFormField;

import java.util.List;

/**
 * 专家统计与搜索字段配置
 */
public interface ExpertStatService {

    List<XhyFormField> getStatFields(Integer shId);

    List<FieldStatVo> fieldStat(Integer shId, Long fieldId);

    List<SearchFieldVo> getSearchField(Integer shId);
}
