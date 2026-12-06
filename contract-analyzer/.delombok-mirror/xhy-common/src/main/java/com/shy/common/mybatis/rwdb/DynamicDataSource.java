package com.shy.common.mybatis.rwdb;

import com.shy.common.mybatis.enums.DataSourceType;
import org.springframework.jdbc.datasource.lookup.AbstractRoutingDataSource;

import javax.sql.DataSource;
import java.util.Map;

/**
 * 动态数据源实现读写分离
 *
 * @author jwb
 * @date 2021-07-07 14:24
 */
public class DynamicDataSource extends AbstractRoutingDataSource {

    public DynamicDataSource(DataSource writeDataSource, Map<Object, Object> targetDataSources) {
        //设置默认数据源
        super.setDefaultTargetDataSource(writeDataSource);
        //设置数据源列表
        super.setTargetDataSources(targetDataSources);
        super.afterPropertiesSet();
    }

    @Override
    protected Object determineCurrentLookupKey() {
        DataSourceType dynamicDataSourceGlobal = DynamicDataSourceHolder.getDataSource();
        return dynamicDataSourceGlobal != null ? dynamicDataSourceGlobal.name() : DataSourceType.WRITE.name();
    }
}
