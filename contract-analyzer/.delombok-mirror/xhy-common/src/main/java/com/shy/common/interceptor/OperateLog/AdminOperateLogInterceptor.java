package com.shy.common.interceptor.OperateLog;

import com.shy.common.annotation.AdminOperateLog;
import com.shy.common.annotation.OperateLogParam;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.enums.AdminOperateEnum;
import com.shy.common.itfc.OperateLogContentExtractor;
import com.shy.common.util.IpUtil;
import com.shy.common.util.TokenUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.AnnotationAwareOrderComparator;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Parameter;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * 管理员操作日志拦截器
 * <p>
 * 按 operate 直连 extractor，无需遍历。每个方法仅支持一个 @OperateLogParam。
 * </p>
 *
 * @author : lxl
 */
@Component
@Aspect
public class AdminOperateLogInterceptor {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private TokenUtils tokenUtils;
    /** 日志写入放到业务执行之后异步进行，不占用业务线程 */
    @Autowired
    private AdminOpLogAsyncWriter adminOpLogAsyncWriter;

    private final Map<AdminOperateEnum, OperateLogContentExtractor<?>> extractorByOperate;
    private final OperateLogContentExtractor<Object> defaultExtractor;

    @Autowired
    public AdminOperateLogInterceptor(List<OperateLogContentExtractor<?>> contentExtractors) {
        AnnotationAwareOrderComparator.sort(contentExtractors);
        this.extractorByOperate = new EnumMap<>(AdminOperateEnum.class);
        for (OperateLogContentExtractor<?> ex : contentExtractors) {
            for (AdminOperateEnum op : ex.supportedOperates()) {
                extractorByOperate.putIfAbsent(op, ex);
            }
        }
        this.defaultExtractor = (operate, param) -> operate.getDesc() + "----";
    }

    @Pointcut("@annotation(com.shy.common.annotation.AdminOperateLog)")
    public void point() {
    }

    @Around("point()")
    public Object adminOperate(ProceedingJoinPoint jp) throws Throwable {
        ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (requestAttributes == null) {
            return jp.proceed();
        }
        HttpServletRequest request = requestAttributes.getRequest();
        XhyPrincipal principal = null;
        try {
            principal = tokenUtils.getPrincipal(request);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }

        // 日志内容必须在业务执行前解析：业务方法可能修改入参对象
        AdminOperateEnum operate = null;
        String opContent = null;
        if (principal != null) {
            MethodSignature signature = (MethodSignature) jp.getSignature();
            AdminOperateLog operateLog = signature.getMethod().getAnnotation(AdminOperateLog.class);
            if (operateLog != null) {
                operate = operateLog.value();
                try {
                    Object param = resolveParam(signature, jp.getArgs());
                    opContent = resolveOpContent(operate, param);
                } catch (Exception e) {
                    logger.error("解析操作日志内容异常", e);
                }
            }
        }

        try {
            return jp.proceed();
        } finally {
            // 业务执行完再异步落日志：队列满/写入失败都不影响业务结果
            if (principal != null && operate != null && opContent != null) {
                try {
                    adminOpLogAsyncWriter.write(principal.getUsername(), opContent, principal.getShId(),
                            operate.getType(), IpUtil.getClientIp());
                } catch (Exception e) {
                    logger.error("提交操作日志异步任务失败", e);
                }
            }
        }
    }

    private Object resolveParam(MethodSignature signature, Object[] args) {
        Parameter[] parameters = signature.getMethod().getParameters();
        for (int i = 0; i < parameters.length && i < args.length; i++) {
            if (parameters[i].getAnnotation(OperateLogParam.class) != null) {
                return args[i];
            }
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    private String resolveOpContent(AdminOperateEnum operate, Object param) {
        OperateLogContentExtractor<?> extractor = extractorByOperate.get(operate);
        if (extractor != null && param != null) {
            return ((OperateLogContentExtractor<Object>) extractor).extract(operate, param);
        }
        return defaultExtractor.extract(operate, null);
    }
}
