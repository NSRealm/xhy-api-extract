package com.shy.db.service;

import com.shy.common.vo.AbstractSubject;
import com.shy.common.vo.DataSourceOptionVo;

import java.util.List;

public interface DataSourceService {

    List<DataSourceOptionVo> getDataSourceOptions();

    /**
     * @param dataSourceType 数据类型
     * @see com.shy.common.enums.SubjectSearchEnum
     */
    List<AbstractSubject> getDataListByDataSourceType(Integer shId, Integer dataSourceType, String keyword);

    List<AbstractSubject> getDataListByDataSourceType(Integer shId, Integer dataSourceType, String keyword, Integer subType);

    String getDataById(Integer shId, Integer dataSourceType, Long subjectId);
}
