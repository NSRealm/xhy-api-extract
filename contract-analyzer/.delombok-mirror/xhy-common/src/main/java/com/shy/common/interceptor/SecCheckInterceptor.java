package com.shy.common.interceptor;

import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.util.ReflectUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.shy.common.annotation.SecCheck;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.bo.ChamberBo;
import com.shy.common.bo.LoginBo;
import com.shy.common.client.ChamberClient;
import com.shy.common.client.UserClient;
import com.shy.common.itfc.SecContextQuery;
import com.shy.common.enums.Constants;
import com.shy.common.util.COSClientUtils;
import com.shy.common.util.HtmlUtils;
import com.shy.common.util.RedisUtil;
import com.shy.common.util.TokenUtils;
import com.shy.common.util.WxQrCodeUtil;
import com.shy.common.wechat.XhyWxOpenService;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

@Aspect
@Component
public class SecCheckInterceptor {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private static final String CONTENT_CHECK = "https://api.weixin.qq.com/wxa/msg_sec_check?access_token=";

    private static final String MEDIA_CHECK = "https://api.weixin.qq.com/wxa/media_check_async?access_token=";

    @Autowired
    private WxQrCodeUtil qrCodeUtil;
    @Value("${mina.admin.appId}")
    private String appId;
    @Value("${mina.admin.appSecret}")
    private String appKey;
    @Autowired
    private ChamberClient chamberClient;
    @Autowired
    private UserClient userClient;
    /**
     * 本地查询扩展：xhy-api 注入了本地实现时直接查本地库，其他服务没有实现，回落为 Feign。
     */
    @Autowired(required = false)
    private SecContextQuery secContextQuery;
    @Autowired
    private TokenUtils tokenUtils;
    @Autowired
    private XhyWxOpenService wxOpenService;
    @Autowired
    private RestTemplate restTemplate;
    @Autowired
    private RedisUtil redisUtil;

    @Pointcut("@annotation(com.shy.common.annotation.NeedSecCheck)")
    public void secCheck() {
    }

    @Before("secCheck()")
    public void secCheckIntercept(JoinPoint jp) {
        logger.info("=========secCheck============");
        ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder
                .getRequestAttributes();
        if (requestAttributes == null) {
            return;
        }

        HttpServletRequest request = requestAttributes.getRequest();
        boolean isMinaAdmin = request.getRequestURI().contains("/minaAdmin/");
        boolean isMms = request.getRequestURI().contains("/mms/");
        String openId;
        String accessToken;
        if (isMinaAdmin) {
            openId = request.getParameter("admin_openId");
            accessToken = qrCodeUtil.getAccessToken(appId, appKey);
        } else if (isMms) {
            try {
                XhyPrincipal principal = tokenUtils.getPrincipalWithOutCheck(request);
                Long userId = principal.getUserId();
                Integer shId = principal.getShId();
                if (userId == null || userId == 0L || shId == null) {
                    return;
                }
                LoginBo login = secContextQuery != null ? secContextQuery.findLogin(userId)
                        : userClient.findLoginByUserId(userId);
                if (login == null || StringUtils.isBlank(login.getWxOpenId())) {
                    return;
                }
                openId = login.getWxOpenId();
                ChamberBo chamberBo = secContextQuery != null ? secContextQuery.getChamber(shId)
                        : chamberClient.getById(shId);
                accessToken = wxOpenService.getWxOpenComponentService().getAuthorizerAccessToken(chamberBo.getAppid(), false);
            } catch (Exception e) {
                return;
            }
        }else{
            openId = request.getParameter("wx_user_openid");
            String xhId = request.getParameter("xh_id");
            try {
                Integer shId = Integer.parseInt(xhId);
                ChamberBo chamberBo = secContextQuery != null ? secContextQuery.getChamber(shId)
                        : chamberClient.getById(shId);
                accessToken = wxOpenService.getWxOpenComponentService().getAuthorizerAccessToken(chamberBo.getAppid(), false);
            }catch (Exception e){
                return;
            }
        }
        if (openId == null) {
            return;
        }
        Object[] args = jp.getArgs();
        List<String> collectedTexts = new ArrayList<>();
        List<String> collectedImg = new ArrayList<>();
        try {
            MethodSignature methodSignature = (MethodSignature) jp.getSignature();
            Method method = methodSignature.getMethod();
            Annotation[][] parameterAnnotations = method.getParameterAnnotations();
            // 1) Parameter-level @SecCheck (String only)
            for (int i = 0; i < args.length; i++) {
                Object arg = args[i];
                if (arg == null) {
                    continue;
                }
                for (Annotation annotation : parameterAnnotations.length > i ? parameterAnnotations[i] : new Annotation[0]) {
                    if (annotation instanceof SecCheck) {
                        SecCheck secCheck = (SecCheck) annotation;
                        if (secCheck.value() == SecCheck.ContentType.TEXT && arg instanceof String) {
                            collectedTexts.add((String) arg);
                        }
                        if (secCheck.value() == SecCheck.ContentType.IMG && arg instanceof String) {
                            collectedImg.add((String) arg);
                        }
                    }
                }
            }
            // 2) Field-level @SecCheck on DTOs (String fields only)
            for (Object arg : args) {
                if (arg == null) {
                    continue;
                }
                collectAnnotatedFields(arg, collectedTexts, collectedImg);
            }
        } catch (Exception ignore) {
            // 保底不影响主流程
        }
        // 统一拼接并规整文本
        StringBuilder content = new StringBuilder();
        for (String t : collectedTexts) {
            if (t == null) { continue; }
            String source = t;
            if (isMms && source.startsWith("http") && source.contains("/fullInput/")) {
                String contentFromCos = COSClientUtils.getContentByUrl(source);
                if (StringUtils.isBlank(contentFromCos)) {
                    throw new ValidateException("供求内容读取失败，无法进行内容安全检测！");
                }
                source = contentFromCos;
            }
            String normalized = HtmlUtils.html2Text(source).trim();
            if (!normalized.isEmpty()) {
                content.append(normalized).append('\n');
            }
        }
        if (StringUtils.isNotBlank(content)) {
            checkContent(content, accessToken, openId);
        }
        if (!collectedImg.isEmpty()) {
            checkImg(collectedImg, accessToken, openId);
        }
    }

    private void checkImg(List<String> collectedImg, String accessToken, String openId) {
        for (String img : collectedImg) {
            HttpHeaders headers = new HttpHeaders();

            JSONObject param = new JSONObject();
            param.put("version", "2");
            param.put("openid", openId);
            param.put("scene", 3);
            param.put("media_url", img);
            param.put("media_type", 2);
            headers.setContentType(Constants.APPLICATION_JSON_UTF8);
            HttpEntity<String> entity = new HttpEntity<>(param.toJSONString(), headers);

            ResponseEntity<String> responseEntity = restTemplate.postForEntity(MEDIA_CHECK + accessToken, entity, String.class);
            logger.info("========腾讯安全内容检测图片：{}", img);
            logger.info("========腾讯安全内容检测图片返回结果：{}", responseEntity.getBody());
            if (responseEntity.getBody() != null) {
                JSONObject jsonObject = JSON.parseObject(responseEntity.getBody());
                if (jsonObject.getInteger("errcode") == 0) {
                    String traceId = jsonObject.getString("trace_id");
                    redisUtil.set(Constants.MINA_SEC_CHECK + traceId, img, 30 * 60);
                }
            }
        }
    }

    private void checkContent(StringBuilder content, String accessToken, String openId) {
        HttpHeaders headers = new HttpHeaders();

        JSONObject param = new JSONObject();
        param.put("version", "2");
        param.put("openid", openId);
        param.put("scene", 3);
        param.put("content", content.toString());
        headers.setContentType(Constants.APPLICATION_JSON_UTF8);
        HttpEntity<String> entity = new HttpEntity<>(param.toJSONString(), headers);

        ResponseEntity<String> responseEntity = restTemplate.postForEntity(CONTENT_CHECK + accessToken, entity, String.class);
        logger.info("========腾讯安全内容检测文本：{}", content);
        logger.info("========腾讯安全内容检测返回结果：{}", responseEntity.getBody());
        if (responseEntity.getBody() != null) {
            JSONObject jsonObject = JSON.parseObject(responseEntity.getBody());
            if (jsonObject.getInteger("errcode") == 0) {
                JSONObject result = jsonObject.getJSONObject("result");
                if (!"100".equals(result.getString("label"))) {
                    throw new ValidateException(getSecCheckResult(result.getString("label")));
                }
            }
        }
    }

    private void collectAnnotatedFields(Object arg, List<String> out, List<String> collectedImg) {
        Field[] fields = ReflectUtil.getFields(arg.getClass());
        for (Field field : fields) {
			SecCheck annotation = field.getAnnotation(SecCheck.class);
			if (annotation == null) { continue; }
			try {
				field.setAccessible(true);
				if (field.getType() == String.class) {
					Object value = field.get(arg);
                    if (value == null) {
                        continue;
                    }
                    if (annotation.value() == SecCheck.ContentType.TEXT) {
                        out.add((String) value);
                    } else {
                        collectedImg.add((String) value);
                    }
				}
			} catch (IllegalAccessException ignore) {
			}
		}
	}

    private String getSecCheckResult(String label) {
        String reason;
        switch (label) {
            case "10001":
                reason = "广告";
                break;
            case "20001":
                reason = "时政";
                break;
            case "20002":
                reason = "色情";
                break;
            case "20003":
                reason = "辱骂";
                break;
            case "20006":
                reason = "违法犯罪";
                break;
            case "20008":
                reason = "欺诈";
                break;
            case "20012":
                reason = "低俗";
                break;
            case "20013":
                reason = "版权";
                break;
            default:
                reason = "其他";
        }
        return "发布内容未通过内容安全检测，含有违法信息：" + reason;
    }


}
