package com.shy.admin.aop;

import com.shy.common.annotation.OpLogAnnotation;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.util.TokenUtils;
import com.shy.common.util.RequestContextUtil;
import com.shy.db.service.impl.UserLogAsyncService;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;

/**
 * @author lxl
 * @desc 用户信息修改日志拦截器
 */
@Aspect
@Component
public class OpLogInterceptor {

    @Autowired
    private UserLogAsyncService logAsyncService;
    @Autowired
    private TokenUtils tokenUtils;

    @Pointcut("@annotation(com.shy.common.annotation.OpLogAnnotation)")
    public void opLog() {
    }

    @Around("opLog()")
    @Transactional(rollbackFor = Exception.class)
    public Object opLogIntercept(ProceedingJoinPoint jp) throws Throwable {
        HttpServletRequest request = RequestContextUtil.getRequest();
        if (request != null) {
            Object[] args = jp.getArgs();
            String req = request.getRequestURI() + request.getQueryString();
            XhyPrincipal principal;
            try {
                principal = tokenUtils.getPrincipal(request);
            } catch (Exception ignored) {
                principal = new XhyPrincipal();
            }

            MethodSignature signature = (MethodSignature) jp.getSignature();
            Method method = signature.getMethod();
            OpLogAnnotation opLog = method.getAnnotation(OpLogAnnotation.class);
            if (opLog == null) {
                return jp.proceed();
            }
            String opName = principal.getUsername();
            switch (opLog.value()) {
                case EDIT_MEMBER_INFO:
                    logAsyncService.editMemberInfo(args, opName);
                    break;
                case CHANGE_DELEGATE:
                    logAsyncService.changeDelegate(args, opName);
                    break;
                case CHANGE_OFFER_USER:
                    logAsyncService.changeOfferUser(args, opName);
                    break;
                case DELETE_CONTACT:
                    logAsyncService.deleteContact(args, opName);
                    break;
                case ADD_CONTACT:
                    logAsyncService.addContact(args, opName);
                    break;
                case EDIT_PERSON_INFO:
                    logAsyncService.updatePersonInfoNew(args, opName,req);
                    break;
                case EDIT_COMPANY_INFO:
                    logAsyncService.updateCompanyInfo(args, opName);
                    break;
                default:
                    logAsyncService.updateFieldAnswer(args, principal, opLog.value());
                    break;
            }
        }
        return jp.proceed();
    }

}
