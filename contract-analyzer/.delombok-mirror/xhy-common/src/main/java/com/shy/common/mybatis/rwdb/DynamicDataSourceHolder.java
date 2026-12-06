package com.shy.common.mybatis.rwdb;


import com.shy.common.mybatis.enums.DataSourceType;

/**
 * 动态数据源实现读写分离
 *
 * @author jwb
 * @date 2021-07-07 14:24
 */
public final class DynamicDataSourceHolder {

    private static final ThreadLocal<DataSourceType> HOLDER = new ThreadLocal<>();

    private DynamicDataSourceHolder() {
        //
    }

    public static void putDataSource(DataSourceType dataSource) {
        HOLDER.set(dataSource);
    }

    public static DataSourceType getDataSource() {
        return HOLDER.get();
    }

    public static void clearDataSource() {
        HOLDER.remove();
    }

}
