package com.shy.common.mybatis.enums;

/**
 * <pre>
 * User: jwb
 * Date: 2021-07-07 14:24
 * Desc:数据库数据源枚举类
 * </pre>
 *
 * @author jwb
 */
public enum DataSourceType {
    /**
     * 只读库
     */
    READ,
    /**
     * 读写库
     */
    WRITE,
    /**
     * 不需要数据库操作
     */
    NO
}
