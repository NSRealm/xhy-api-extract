package com.shy.common.mybatis.config;

import com.shy.common.mybatis.aspect.SlowSqlInterceptor;
import com.shy.common.mybatis.aspect.UpdateTimeInterceptor;
import org.apache.ibatis.plugin.Interceptor;
import org.apache.ibatis.session.SqlSessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

import javax.annotation.PostConstruct;
import java.util.List;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/12/7
 */
@Configuration
@Order
@ConditionalOnClass(Interceptor.class)
public class MybatisConfig {

    @Autowired(required = false)
    private List<SqlSessionFactory> sqlSessionFactoryList;

    @PostConstruct
    public void addPageInterceptor() {
        if (sqlSessionFactoryList == null || sqlSessionFactoryList.isEmpty()) return;
        SlowSqlInterceptor interceptor = new SlowSqlInterceptor();
        for (SqlSessionFactory sqlSessionFactory : sqlSessionFactoryList) {
            org.apache.ibatis.session.Configuration configuration = sqlSessionFactory.getConfiguration();
            configuration.addInterceptor(new UpdateTimeInterceptor());
            configuration.addInterceptor(interceptor);
            try {
                Class<?> jsonTypeHandlerClass = Class.forName("com.shy.common.mybatis.typeHandler.JsonTypeHandler");
                configuration.getTypeHandlerRegistry().register(jsonTypeHandlerClass);
            } catch (ClassNotFoundException ignored) {
            }
        }
    }
}
