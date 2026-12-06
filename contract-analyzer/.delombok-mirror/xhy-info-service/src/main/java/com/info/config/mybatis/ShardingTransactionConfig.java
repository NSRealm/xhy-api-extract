package com.info.config.mybatis;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;

@Configuration
@EnableTransactionManagement
public class ShardingTransactionConfig {
    
    @Bean
    public PlatformTransactionManager transactionManager(DataSource shardingSphereDataSource) {
        return new DataSourceTransactionManager(shardingSphereDataSource);
    }
}