package com.shy.db.service.impl;

import com.shy.db.context.SubjectSearchContext;
import com.shy.common.vo.AbstractSubject;
import com.shy.common.vo.DataSourceOptionVo;
import com.shy.common.enums.DataSourceTypeEnum;
import com.shy.common.enums.SubjectSearchEnum;
import com.shy.db.service.DataSourceService;
import com.shy.db.spi.handler.SubjectSearchHandler;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DataSourceServiceImpl implements DataSourceService {

    private final SubjectSearchContext subjectSearchContext;

    public DataSourceServiceImpl(SubjectSearchContext subjectSearchContext) {
        this.subjectSearchContext = subjectSearchContext;
    }

    @Override
    public List<DataSourceOptionVo> getDataSourceOptions() {
        return DataSourceTypeEnum.getDataSourceOptionList();
    }

    @Override
    public List<AbstractSubject> getDataListByDataSourceType(Integer shId, Integer dataSourceType, String keyword) {
        SubjectSearchHandler searchHandler = getSearchHandler(dataSourceType);
        return searchHandler.getSubjectList(shId, keyword);
    }

    @Override
    public List<AbstractSubject> getDataListByDataSourceType(Integer shId, Integer dataSourceType, String keyword, Integer subType) {
        SubjectSearchHandler searchHandler = getSearchHandler(dataSourceType);
        return searchHandler.getSubjectList(shId, keyword, subType);
    }

    private SubjectSearchHandler getSearchHandler(Integer dataSourceType) {
        // 获取对应的实现
        return subjectSearchContext.getSubjectSearchHandler(SubjectSearchEnum.getInstance(dataSourceType));
    }

    @Override
    public String getDataById(Integer shId, Integer dataSourceType, Long subjectId) {
        SubjectSearchHandler searchHandler = getSearchHandler(dataSourceType);
        return searchHandler.getDataById(shId, subjectId);
    }

}
