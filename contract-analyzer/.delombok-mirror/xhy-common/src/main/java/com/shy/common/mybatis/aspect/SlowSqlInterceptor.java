package com.shy.common.mybatis.aspect;

import cn.hutool.core.date.DateUtil;
import org.apache.ibatis.cache.CacheKey;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.ParameterMapping;
import org.apache.ibatis.plugin.*;
import org.apache.ibatis.reflection.MetaObject;
import org.apache.ibatis.session.Configuration;
import org.apache.ibatis.session.ResultHandler;
import org.apache.ibatis.session.RowBounds;
import org.apache.ibatis.type.TypeHandlerRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.StopWatch;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Date;
import java.util.List;
import java.util.Properties;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/12/7
 */
@Intercepts(
        {@Signature(type = Executor.class, method = "update", args = {MappedStatement.class, Object.class}),
                @Signature(type = Executor.class, method = "query", args = {MappedStatement.class, Object.class, RowBounds.class, ResultHandler.class, CacheKey.class, BoundSql.class}),
                @Signature(type = Executor.class, method = "query", args = {MappedStatement.class, Object.class, RowBounds.class, ResultHandler.class})}
)
public class SlowSqlInterceptor implements Interceptor {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        Object[] args = invocation.getArgs();
        if (args.length < 2) {
            return invocation.proceed();
        }
        MappedStatement statement = (MappedStatement) args[0];
        Object param = args[1];
        String statementId = statement.getId();
        int nameIdx = statementId.lastIndexOf(".") + 1;
        //不记录批量操作sql
        if (statementId.substring(nameIdx).startsWith("batch")) {
            return invocation.proceed();
        }
        BoundSql boundSql = statement.getBoundSql(param);
        Configuration configuration = statement.getConfiguration();

        Object res;
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        res = invocation.proceed();
        stopWatch.stop();
        long time = stopWatch.getLastTaskTimeMillis();
        if (time > 1000L) {
            String sql = getSql(configuration, boundSql, statementId, time);
            ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (requestAttributes != null) {
                String uri = requestAttributes.getRequest().getRequestURI();
                logger.error("====请求：{},慢sql耗时：{}ms,sql语句：{}", uri, time, sql);
            } else {
                logger.error("====慢sql耗时：{}ms,sql语句：{}", time, sql);
            }
        }
        return res;
    }

    private String getSql(Configuration configuration, BoundSql boundSql, String statementId, long timeNanos) {
        String sql = showSql(configuration, boundSql);
        return statementId + ": " + sql;
    }

    private String showSql(Configuration configuration, BoundSql boundSql) {
        Object param = boundSql.getParameterObject();
        List<ParameterMapping> mappingList = boundSql.getParameterMappings();
        String sql = boundSql.getSql().replaceAll("[\\s]+", " ");
        if (mappingList != null && !mappingList.isEmpty() && param != null) {
            TypeHandlerRegistry typeHandlerRegistry = configuration.getTypeHandlerRegistry();
            if (typeHandlerRegistry.hasTypeHandler(param.getClass())) {
                sql = sql.replaceFirst("\\?", getParamValue(param));
            } else {
                MetaObject metaObject = configuration.newMetaObject(param);
                for (ParameterMapping mapping : mappingList) {
                    String property = mapping.getProperty();
                    if (metaObject.hasGetter(property)) {
                        Object value = metaObject.getValue(property);
                        sql = sql.replaceFirst("\\?", getParamValue(value));
                    } else if (boundSql.hasAdditionalParameter(property)) {
                        Object value = boundSql.getAdditionalParameter(property);
                        sql = sql.replaceFirst("\\?", getParamValue(value));
                    }
                }
            }
        }
        return sql;
    }

    private String getParamValue(Object param) {
        String value = "";
        if (param instanceof String) {
            value = param.toString();
        } else if (param instanceof Date) {
            value = "'" + DateUtil.format(((Date) param), "yyyy-MM-dd HH:mm:ss") + "'";
        } else {
            if (param != null) {
                value = param.toString();
            }
        }
        return value;
    }

    @Override
    public Object plugin(Object target) {
        return Plugin.wrap(target, this);
    }

    @Override
    public void setProperties(Properties properties) {
    }
}
