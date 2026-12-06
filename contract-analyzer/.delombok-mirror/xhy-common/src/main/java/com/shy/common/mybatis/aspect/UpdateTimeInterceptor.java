package com.shy.common.mybatis.aspect;

import com.shy.common.util.ReflectUtils;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.SqlCommandType;
import org.apache.ibatis.plugin.*;
import java.util.Date;
import java.util.Properties;

/**
 * 执行update语句时，将updateTime字段自动更新为当前时间
 *
 * @author zhaoli
 * @date 2023/6/15
 */
@Intercepts({@Signature(type = Executor.class, method = "update", args = {MappedStatement.class, Object.class})})
public class UpdateTimeInterceptor implements Interceptor {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(UpdateTimeInterceptor.class);

    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        try {
            MappedStatement mappedStatement = (MappedStatement) invocation.getArgs()[0];
            //防止文章浏览数自增导致article表的updateTime更新，导致文章内容的cdn缓存失效
            if (!mappedStatement.getId().contains("TkArticleMapper.updateArticleViews")) {
                SqlCommandType commandType = mappedStatement.getSqlCommandType();
                if (commandType == SqlCommandType.UPDATE) {
                    Object parameter = invocation.getArgs()[1];
                    //将updateTime设置为当前时间
                    ReflectUtils.callMethod(parameter, "setUpdateTime", new Date());
                }
            }
        } catch (Exception e) {
        }
        return invocation.proceed();
    }

    @Override
    public Object plugin(Object o) {
        return Plugin.wrap(o, this);
    }

    @Override
    public void setProperties(Properties properties) {
    }
}
