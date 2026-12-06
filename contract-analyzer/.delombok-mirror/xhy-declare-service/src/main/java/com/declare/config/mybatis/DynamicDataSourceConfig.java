package com.declare.config.mybatis;

import com.alibaba.druid.spring.boot.autoconfigure.DruidDataSourceBuilder;
import com.shy.common.mybatis.enums.DataSourceType;
import com.shy.common.mybatis.rwdb.DynamicDataSource;
import com.shy.common.mybatis.rwdb.DynamicDataSourceTransactionManager;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.transaction.PlatformTransactionManager;
import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;

/**
 * @author jwb
 * @date 2020/6/23 2:37 下午
 */
@Configuration
@ConditionalOnClass(DruidDataSourceBuilder.class)
public class DynamicDataSourceConfig {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(DynamicDataSourceConfig.class);

    /**
     * 创建 TargetDataSource Bean
     */
    @Bean
    @ConfigurationProperties("spring.datasource.druid")
    public DataSource writeDataSource() {
        return DruidDataSourceBuilder.create().build();
    }

    @Bean
    @ConfigurationProperties("spring.datasource.read")
    public DataSource readDataSource() {
        return DruidDataSourceBuilder.create().build();
    }

    @Bean
    @Primary
    public DataSource dataSource() {
        Map<Object, Object> targetDataSources = new HashMap<>(2);
        DataSource writeDataSource = writeDataSource();
        targetDataSources.put(DataSourceType.WRITE.name(), writeDataSource);
        DataSource readDataSource = readDataSource();
        targetDataSources.put(DataSourceType.READ.name(), readDataSource);
        // 还有数据源,在targetDataSources中继续添加
        log.info("^o^= DataSources:{}", targetDataSources);
        // 默认的数据源是writeDataSource
        return new DynamicDataSource(writeDataSource, targetDataSources);
    }

    @Bean
    public PlatformTransactionManager transactionManager() {
        return new DynamicDataSourceTransactionManager(dataSource());
    }
}
