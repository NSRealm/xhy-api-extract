package com.shy.common.mybatis.aspect;

import com.google.common.collect.Maps;
import com.shy.common.mybatis.annotation.DataSource;
import com.shy.common.mybatis.enums.DataSourceType;
import com.shy.common.mybatis.rwdb.DynamicDataSourceHolder;
import com.shy.common.util.CommonUtil;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.Map;

/**
 * 数据库数据源AOP动态设置数据源
 *
 * @author jwb
 * @date 2021-07-07 14:24
 */
@Aspect
@Component
public class DataSourceAspect implements Ordered {

    protected static final Logger logger = LoggerFactory.getLogger(DataSourceAspect.class);

    @Value("${datasource.readMethodStart:find,query,select,get,count,load}")
    private String[] readMethodStart;

    @Value("${datasource.writeMethodStart:insert,update,del,save,modify,add,create,check}")
    private String[] writeMethodStart;

    private static final String[] DEFAULT_READ_METHOD_START = new String[]{"find","assert", "query", "select",
            "check","get","count"};

    private static final String[] DEFAULT_WRITE_METHOD_START = new String[]{"insert", "update", "del", "save",
            "modify", "add", "create"};

    /**
     * 缓存以提高性能
     */
    private static final Map<String, DataSourceType> CACHE_MAP = Maps.newHashMap();

    /**
     * 切点: 所有service方法
     */
    @Pointcut("execution(public * com.shy.*.service.impl.*.*(..)) "

            + "|| execution(public * com.shy..*.service.*.*(..))"

            + "|| execution(public * com.shy..*.service.imp.*.*(..))")
    public void dataSourcePointCut() {
    }

    @Around("dataSourcePointCut()")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        DataSourceType dataSource = DynamicDataSourceHolder.getDataSource();
        //当前线程已经设置了数据源并且是写库就不进行二次切入，以免清空数据源
        boolean isFirst = dataSource == null;
        if (DataSourceType.WRITE.equals(dataSource)) {
            return point.proceed();
        }
        Class<?> target = point.getTarget().getClass();
        MethodSignature signature = (MethodSignature) point.getSignature();
        Method method = signature.getMethod();
        String tmpKey = target.getName();
        if (method != null) {
            tmpKey += "." + method.getName();
        }
        DataSourceType dataSourceType;
        if (CACHE_MAP.containsKey(tmpKey)) {
            dataSourceType = CACHE_MAP.get(tmpKey);
        }else{
            dataSourceType = resolveDataSource(target, method);
            CACHE_MAP.put(tmpKey, dataSourceType);
        }
        if (dataSourceType != DataSourceType.NO) {
            DynamicDataSourceHolder.putDataSource(dataSourceType);
        }
        logger.debug("DataSourceAspect.before:{}=>{}", tmpKey, dataSourceType);
        Object ret = point.proceed();
        //清空数据源
        if(isFirst){
            DynamicDataSourceHolder.clearDataSource();
        }
        return ret;
    }


    @AfterThrowing("dataSourcePointCut()")
    public void afterThrowing() {
        //清空数据源
        DynamicDataSourceHolder.clearDataSource();
    }

//    @After("dataSourcePointCut()")
//    public void after(JoinPoint point) {
//        DynamicDataSourceHolder.clearDataSource();
//    }

    private DataSourceType resolveDataSource(Class<?> clazz, Method method) {
        DataSourceType dataSourceType = DataSourceType.WRITE;
        try {
            Class<?>[] types = method.getParameterTypes();
            // 默认使用类型注解
            if (clazz.isAnnotationPresent(DataSource.class)) {
                DataSource source = clazz.getAnnotation(DataSource.class);
                dataSourceType = source.value();
            }
            //方法注解可以覆盖类型注解
            Method m = clazz.getMethod(method.getName(), types);
            if (m.isAnnotationPresent(DataSource.class)) {
                DataSource source = m.getAnnotation(DataSource.class);
                dataSourceType = source.value();
            }
            //
            else {
                // 根据方法名称读写分离
                String methodName = m.getName();
                // 强制写库
                if (isWrite(methodName)) {
                    dataSourceType = DataSourceType.WRITE;
                }
                // 强制读库
                else if (isRead(methodName)) {
                    dataSourceType = DataSourceType.READ;
                }
            }
        } catch (Exception e) {
            logger.error("clsName:{},methodName:{},error:{}", clazz, method != null ? method.getName() : null,
                    CommonUtil.getStackTraceString(e));
        }
        return dataSourceType;
    }

    private Boolean isWrite(String methodName) {
        return StringUtils.startsWithAny(methodName, getWriteMethodStart());
    }

    private Boolean isRead(String methodName) {
        return StringUtils.startsWithAny(methodName, getReadMethodStart());
    }

    private String[] getWriteMethodStart() {
        if (this.writeMethodStart == null) {
            // 没有指定，使用默认
            return DEFAULT_WRITE_METHOD_START;
        }
        return writeMethodStart;
    }

    private String[] getReadMethodStart() {
        if (this.readMethodStart == null) {
            // 没有指定，使用默认
            return DEFAULT_READ_METHOD_START;
        }
        return readMethodStart;
    }

    @Override
    public int getOrder() {
        return -999;
    }
}
