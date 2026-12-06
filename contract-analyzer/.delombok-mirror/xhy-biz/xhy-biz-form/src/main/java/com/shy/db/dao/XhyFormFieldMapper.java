package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyFormField;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface XhyFormFieldMapper extends CustomerMapper<XhyFormField> {
    Integer getMaxSortOrder(@Param("shId") Integer shId, @Param("formId") Long formId, @Param("pageId") Long pageId);

    List<XhyFormField> getFieldsByFormIdsWithoutMultiPageField(@Param("shId") Integer shId, @Param("formIds") List<Long> formIds, @Param("onlyShow") Boolean onlyShow);

}
